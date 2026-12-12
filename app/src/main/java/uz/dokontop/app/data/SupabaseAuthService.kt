package uz.dokontop.app.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class SupabaseAuthResult(
    val profile: UserProfile? = null,
    val isSuccess: Boolean,
    val requiresEmailConfirmation: Boolean = false,
    val message: String? = null
)

object SupabaseAuthService {

    private const val TAG = "SupabaseAuthService"
    private const val PREFS_NAME = "dokontop_auth_session_v1"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_EMAIL = "email"
    private const val KEY_FULL_NAME = "full_name"
    private const val KEY_PHONE = "phone"
    private const val KEY_LAST_BUYER_PHONE = "last_buyer_phone"
    private const val KEY_ROLE = "role"
    private const val KEY_MANAGED_STORE_ID = "managed_store_id"

    @Volatile
    private var prefs: SharedPreferences? = null

    @Volatile
    var currentAccessToken: String? = null
        private set

    @Volatile
    var currentUserId: String? = null
        private set

    fun init(context: Context) {
        if (prefs == null) {
            val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs = sp
            currentAccessToken = sp.getString(KEY_ACCESS_TOKEN, null)?.takeIf { it.isNotBlank() }
            currentUserId = sp.getString(KEY_USER_ID, null)?.takeIf { it.isNotBlank() }
        }
    }

    fun getCachedProfile(): UserProfile? {
        val sp = prefs ?: return null
        val token = sp.getString(KEY_ACCESS_TOKEN, null)?.takeIf { it.isNotBlank() } ?: return null
        val userId = sp.getString(KEY_USER_ID, null)?.takeIf { it.isNotBlank() } ?: return null
        currentAccessToken = token
        currentUserId = userId
        val cachedPhone = normalizeUzPhoneNumber(sp.getString(KEY_PHONE, "").orEmpty())
        val fallbackBuyerPhone = normalizeUzPhoneNumber(sp.getString(KEY_LAST_BUYER_PHONE, "").orEmpty())
        return UserProfile(
            userId = userId,
            email = sp.getString(KEY_EMAIL, "").orEmpty(),
            fullName = sp.getString(KEY_FULL_NAME, "").orEmpty(),
            phone = cachedPhone.ifBlank { fallbackBuyerPhone },
            role = sp.getString(KEY_ROLE, "buyer").orEmpty().ifBlank { "buyer" },
            managedStoreId = sp.getString(KEY_MANAGED_STORE_ID, null)?.takeIf { it.isNotBlank() }
        )
    }

    fun getLastBuyerPhone(): String {
        val sp = prefs ?: return ""
        val fromProfile = normalizeUzPhoneNumber(sp.getString(KEY_PHONE, "").orEmpty())
        if (fromProfile.length >= 10) return fromProfile
        return normalizeUzPhoneNumber(sp.getString(KEY_LAST_BUYER_PHONE, "").orEmpty())
    }

    suspend fun saveBuyerPhoneToLocalAndProfile(rawPhone: String): UserProfile? = withContext(Dispatchers.IO) {
        val normalized = normalizeUzPhoneNumber(rawPhone)
        if (normalized.filter { it.isDigit() }.length < 7) return@withContext getCachedProfile()

        prefs?.edit()?.putString(KEY_LAST_BUYER_PHONE, normalized)?.apply()

        val current = getCachedProfile() ?: return@withContext null
        val currentNormalized = normalizeUzPhoneNumber(current.phone)
        if (currentNormalized.filter { it.isDigit() }.length >= 7) {
            return@withContext if (current.phone != currentNormalized) {
                val fixed = current.copy(phone = currentNormalized)
                prefs?.edit()?.putString(KEY_PHONE, currentNormalized)?.apply()
                fixed
            } else {
                current
            }
        }

        val updated = current.copy(phone = normalized)
        prefs?.edit()?.putString(KEY_PHONE, normalized)?.apply()

        val creds = configuredCredentials()
        val token = currentAccessToken
        if (creds != null && !token.isNullOrBlank()) {
            val (baseUrl, apiKey) = creds
            val patched = patchUserProfileFields(
                baseUrl = baseUrl,
                apiKey = apiKey,
                accessToken = token,
                userId = current.userId,
                fields = JSONObject().put("phone", normalized)
            )
            if (!patched) {
                upsertUserProfile(baseUrl, apiKey, token, updated)
            }
        }
        updated
    }

    private fun configuredCredentials(): Pair<String, String>? {
        val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
        val apiKey = BuildConfig.SUPABASE_KEY.trim()
        if (baseUrl.isBlank() || apiKey.isBlank() || baseUrl.contains("your_supabase")) {
            return null
        }
        return baseUrl to apiKey
    }

    suspend fun signUp(
        fullName: String,
        phone: String,
        email: String,
        password: String,
        role: String
    ): SupabaseAuthResult = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext SupabaseAuthResult(
                isSuccess = false,
                message = "Server sozlamalari topilmadi."
            )

        val cleanName = fullName.trim()
        val cleanPhone = normalizeUzPhoneNumber(phone)
        val cleanEmail = email.trim().lowercase()
        val cleanRole = if (role.equals("seller", ignoreCase = true)) "seller" else "buyer"

        if (cleanName.length < 2) {
            return@withContext SupabaseAuthResult(isSuccess = false, message = "Ism-familiyangizni kiriting.")
        }
        if (cleanPhone.filter { it.isDigit() }.length < 7) {
            return@withContext SupabaseAuthResult(isSuccess = false, message = "To'g'ri telefon raqamini kiriting.")
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return@withContext SupabaseAuthResult(isSuccess = false, message = "To'g'ri email manzilini kiriting.")
        }
        if (password.length < 6) {
            return@withContext SupabaseAuthResult(isSuccess = false, message = "Parol kamida 6 ta belgidan iborat bo'lsin.")
        }

        val payload = JSONObject().apply {
            put("email", cleanEmail)
            put("password", password)
            put(
                "data",
                JSONObject().apply {
                    put("full_name", cleanName)
                    put("phone", cleanPhone)
                    put("role", cleanRole)
                }
            )
        }

        val resp = sendAuthPost("$baseUrl/auth/v1/signup", apiKey, payload)
        if (resp.httpCode !in 200..299) {
            Log.w(TAG, "SignUp HTTP ${resp.httpCode}: ${resp.body.take(300)}")
            return@withContext SupabaseAuthResult(
                isSuccess = false,
                message = mapAuthErrorToUzbek(resp.httpCode, resp.body, isSignUp = true)
            )
        }

        val root = runCatching { JSONObject(resp.body) }.getOrNull()
        val sessionObj = root?.optJSONObject("session")
        val userObj = root?.optJSONObject("user") ?: sessionObj?.optJSONObject("user") ?: root
        var accessToken = root?.optCleanString("access_token") ?: sessionObj?.optCleanString("access_token")
        var refreshToken = root?.optCleanString("refresh_token") ?: sessionObj?.optCleanString("refresh_token")
        var userId = userObj?.optCleanString("id")

        // If signup did not return a session directly, try password token exchange immediately
        if (accessToken.isNullOrBlank()) {
            val loginAttempt = requestPasswordToken(baseUrl, apiKey, cleanEmail, password)
            if (loginAttempt != null) {
                accessToken = loginAttempt.accessToken
                refreshToken = loginAttempt.refreshToken
                userId = loginAttempt.userId.ifBlank { userId.orEmpty() }
            }
        }

        if (accessToken.isNullOrBlank() || userId.isNullOrBlank()) {
            return@withContext SupabaseAuthResult(
                isSuccess = true,
                requiresEmailConfirmation = true,
                message = "Ro'yxatdan o'tildi! Email manzilingizni tasdiqlab, tizimga kiring."
            )
        }

        val initialProfile = UserProfile(
            userId = userId,
            email = cleanEmail,
            fullName = cleanName,
            phone = cleanPhone,
            role = cleanRole,
            managedStoreId = null
        )

        saveSession(accessToken, refreshToken, initialProfile)
        val savedProfile = upsertUserProfile(baseUrl, apiKey, accessToken, initialProfile) ?: initialProfile
        saveSession(accessToken, refreshToken, savedProfile)

        SupabaseAuthResult(
            profile = savedProfile,
            isSuccess = true,
            message = "Hisob yaratildi! Xush kelibsiz, ${savedProfile.fullName}."
        )
    }

    suspend fun signIn(
        email: String,
        password: String
    ): SupabaseAuthResult = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext SupabaseAuthResult(
                isSuccess = false,
                message = "Server sozlamalari topilmadi."
            )

        val cleanEmail = email.trim().lowercase()
        if (!cleanEmail.contains("@")) {
            return@withContext SupabaseAuthResult(isSuccess = false, message = "To'g'ri email manzilini kiriting.")
        }
        if (password.isBlank()) {
            return@withContext SupabaseAuthResult(isSuccess = false, message = "Parolni kiriting.")
        }

        val payload = JSONObject().apply {
            put("email", cleanEmail)
            put("password", password)
        }

        val resp = sendAuthPost("$baseUrl/auth/v1/token?grant_type=password", apiKey, payload)
        if (resp.httpCode !in 200..299) {
            Log.w(TAG, "SignIn HTTP ${resp.httpCode}: ${resp.body.take(300)}")
            return@withContext SupabaseAuthResult(
                isSuccess = false,
                message = mapAuthErrorToUzbek(resp.httpCode, resp.body, isSignUp = false)
            )
        }

        val root = runCatching { JSONObject(resp.body) }.getOrNull()
        val accessToken = root?.optCleanString("access_token")
        val refreshToken = root?.optCleanString("refresh_token")
        val userObj = root?.optJSONObject("user")
        val userId = userObj?.optCleanString("id")

        if (accessToken.isNullOrBlank() || userId.isNullOrBlank()) {
            return@withContext SupabaseAuthResult(
                isSuccess = false,
                message = "Kirish ma'lumotlarini o'qib bo'lmadi. Qayta urinib ko'ring."
            )
        }

        val metadata = userObj.optJSONObject("user_metadata")
        val metaName = metadata?.optCleanString("full_name") ?: cleanEmail.substringBefore("@")
        val metaPhone = metadata?.optCleanString("phone").orEmpty()
        val metaRole = metadata?.optCleanString("role")?.takeIf {
            it.equals("seller", ignoreCase = true) || it.equals("buyer", ignoreCase = true)
        } ?: "buyer"

        val fallbackProfile = UserProfile(
            userId = userId,
            email = userObj.optCleanString("email") ?: cleanEmail,
            fullName = metaName,
            phone = metaPhone,
            role = metaRole,
            managedStoreId = null
        )

        saveSession(accessToken, refreshToken, fallbackProfile)

        val remoteProfile = fetchUserProfile(baseUrl, apiKey, accessToken, userId)
            ?: upsertUserProfile(baseUrl, apiKey, accessToken, fallbackProfile)
            ?: fallbackProfile

        saveSession(accessToken, refreshToken, remoteProfile)

        SupabaseAuthResult(
            profile = remoteProfile,
            isSuccess = true,
            message = "Tizimga kirdingiz!"
        )
    }

    suspend fun restoreAndSyncSession(): UserProfile? = withContext(Dispatchers.IO) {
        val cached = getCachedProfile() ?: return@withContext null
        val (baseUrl, apiKey) = configuredCredentials() ?: return@withContext cached
        val token = currentAccessToken ?: return@withContext cached

        val fresh = fetchUserProfile(baseUrl, apiKey, token, cached.userId)
        if (fresh != null) {
            val localFallbackPhone = getLastBuyerPhone()
            val merged = fresh.copy(
                email = fresh.email.ifBlank { cached.email },
                fullName = fresh.fullName.ifBlank { cached.fullName },
                phone = normalizeUzPhoneNumber(fresh.phone)
                    .ifBlank { normalizeUzPhoneNumber(cached.phone) }
                    .ifBlank { localFallbackPhone }
            )
            saveSession(token, prefs?.getString(KEY_REFRESH_TOKEN, null), merged)
            return@withContext merged
        }

        // Attempt silent token refresh if stored refresh_token is available
        val refreshToken = prefs?.getString(KEY_REFRESH_TOKEN, null)?.takeIf { it.isNotBlank() }
        if (refreshToken != null) {
            val refreshed = refreshAccessToken(baseUrl, apiKey, refreshToken)
            if (refreshed != null) {
                val afterRefresh = fetchUserProfile(baseUrl, apiKey, refreshed.accessToken, cached.userId) ?: cached
                saveSession(refreshed.accessToken, refreshed.refreshToken, afterRefresh)
                return@withContext afterRefresh
            }
        }
        cached
    }

    suspend fun updateUserRole(newRole: String): SupabaseAuthResult = withContext(Dispatchers.IO) {
        val current = getCachedProfile()
            ?: return@withContext SupabaseAuthResult(isSuccess = false, message = "Avval tizimga kiring.")
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext SupabaseAuthResult(isSuccess = false, message = "Server sozlamalari topilmadi.")
        val token = currentAccessToken ?: apiKey
        val cleanRole = if (newRole.equals("seller", ignoreCase = true)) "seller" else "buyer"

        val updatedLocal = current.copy(role = cleanRole)
        val ok = patchUserProfileFields(
            baseUrl = baseUrl,
            apiKey = apiKey,
            accessToken = token,
            userId = current.userId,
            fields = JSONObject().put("role", cleanRole)
        ) || (upsertUserProfile(baseUrl, apiKey, token, updatedLocal) != null)

        if (!ok) {
            return@withContext SupabaseAuthResult(
                profile = current,
                isSuccess = false,
                message = "Rolni yangilab bo'lmadi. Qayta urinib ko'ring."
            )
        }

        saveSession(token, prefs?.getString(KEY_REFRESH_TOKEN, null), updatedLocal)
        SupabaseAuthResult(
            profile = updatedLocal,
            isSuccess = true,
            message = if (cleanRole == "seller") {
                "Do'kon egasi rejimi yoqildi."
            } else {
                "Xaridor rejimiga o'tildi."
            }
        )
    }

    suspend fun updateManagedStoreId(storeId: String?): Boolean = withContext(Dispatchers.IO) {
        val current = getCachedProfile() ?: return@withContext false
        val (baseUrl, apiKey) = configuredCredentials() ?: return@withContext false
        val token = currentAccessToken ?: apiKey

        val updatedProfile = current.copy(
            managedStoreId = storeId?.trim()?.takeIf { it.isNotBlank() },
            role = "seller"
        )
        val fields = JSONObject().apply {
            if (updatedProfile.managedStoreId != null) {
                put("managed_store_id", updatedProfile.managedStoreId)
            } else {
                put("managed_store_id", JSONObject.NULL)
            }
            put("role", "seller")
        }

        val ok = patchUserProfileFields(baseUrl, apiKey, token, current.userId, fields) ||
            (upsertUserProfile(baseUrl, apiKey, token, updatedProfile) != null)

        if (ok) {
            saveSession(token, prefs?.getString(KEY_REFRESH_TOKEN, null), updatedProfile)
        }
        ok
    }

    suspend fun updateUserPhone(rawPhone: String): SupabaseAuthResult = withContext(Dispatchers.IO) {
        val current = getCachedProfile()
            ?: return@withContext SupabaseAuthResult(isSuccess = false, message = "Avval tizimga kiring.")
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext SupabaseAuthResult(isSuccess = false, message = "Server sozlamalari topilmadi.")
        val token = currentAccessToken ?: apiKey

        val normalized = normalizeUzPhoneNumber(rawPhone)
        if (normalized.filter { it.isDigit() }.length < 7) {
            return@withContext SupabaseAuthResult(
                profile = current,
                isSuccess = false,
                message = "To'g'ri telefon raqamini kiriting (+998...)."
            )
        }

        val updatedProfile = current.copy(phone = normalized)
        val ok = patchUserProfileFields(
            baseUrl = baseUrl,
            apiKey = apiKey,
            accessToken = token,
            userId = current.userId,
            fields = JSONObject().put("phone", normalized)
        ) || (upsertUserProfile(baseUrl, apiKey, token, updatedProfile) != null)

        if (!ok) {
            return@withContext SupabaseAuthResult(
                profile = current,
                isSuccess = false,
                message = "Telefon raqamini saqlab bo'lmadi. Qayta urinib ko'ring."
            )
        }

        saveSession(token, prefs?.getString(KEY_REFRESH_TOKEN, null), updatedProfile)
        SupabaseAuthResult(
            profile = updatedProfile,
            isSuccess = true,
            message = "Telefon raqamingiz yangilandi ✓"
        )
    }

    suspend fun signOut() = withContext(Dispatchers.IO) {
        val token = currentAccessToken
        val creds = configuredCredentials()
        if (token != null && creds != null) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL("${creds.first}/auth/v1/logout").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 5000
                    readTimeout = 5000
                    setRequestProperty("apikey", creds.second)
                    setRequestProperty("Authorization", "Bearer $token")
                }
                conn.responseCode
            } catch (_: Exception) {
                // Best-effort remote revoke
            } finally {
                conn?.disconnect()
            }
        }
        clearSession()
    }

    // ---------- INTERNAL HELPERS ----------

    private data class RawHttpResponse(val httpCode: Int, val body: String)
    private data class TokenBundle(val accessToken: String, val refreshToken: String?, val userId: String)

    private fun saveSession(accessToken: String, refreshToken: String?, profile: UserProfile) {
        currentAccessToken = accessToken
        currentUserId = profile.userId
        val normalizedPhone = normalizeUzPhoneNumber(profile.phone)
        prefs?.edit()?.apply {
            putString(KEY_ACCESS_TOKEN, accessToken)
            if (!refreshToken.isNullOrBlank()) putString(KEY_REFRESH_TOKEN, refreshToken)
            putString(KEY_USER_ID, profile.userId)
            putString(KEY_EMAIL, profile.email)
            putString(KEY_FULL_NAME, profile.fullName)
            putString(KEY_PHONE, normalizedPhone)
            if (normalizedPhone.length >= 10) {
                putString(KEY_LAST_BUYER_PHONE, normalizedPhone)
            }
            putString(KEY_ROLE, profile.role)
            if (profile.managedStoreId != null) {
                putString(KEY_MANAGED_STORE_ID, profile.managedStoreId)
            } else {
                remove(KEY_MANAGED_STORE_ID)
            }
            apply()
        }
    }

    private fun clearSession() {
        currentAccessToken = null
        currentUserId = null
        prefs?.edit()?.clear()?.apply()
    }

    private fun sendAuthPost(endpoint: String, apiKey: String, payload: JSONObject): RawHttpResponse {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 9000
                readTimeout = 12000
                doOutput = true
                setRequestProperty("apikey", apiKey)
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.let { s ->
                BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
            }.orEmpty()
            RawHttpResponse(code, body)
        } catch (e: Exception) {
            Log.e(TAG, "Auth POST error", e)
            RawHttpResponse(0, "")
        } finally {
            conn?.disconnect()
        }
    }

    private fun requestPasswordToken(
        baseUrl: String,
        apiKey: String,
        email: String,
        password: String
    ): TokenBundle? {
        val resp = sendAuthPost(
            "$baseUrl/auth/v1/token?grant_type=password",
            apiKey,
            JSONObject().put("email", email).put("password", password)
        )
        if (resp.httpCode !in 200..299) return null
        val root = runCatching { JSONObject(resp.body) }.getOrNull() ?: return null
        val access = root.optCleanString("access_token") ?: return null
        val refresh = root.optCleanString("refresh_token")
        val uid = root.optJSONObject("user")?.optCleanString("id").orEmpty()
        return TokenBundle(access, refresh, uid)
    }

    private fun refreshAccessToken(
        baseUrl: String,
        apiKey: String,
        refreshToken: String
    ): TokenBundle? {
        val resp = sendAuthPost(
            "$baseUrl/auth/v1/token?grant_type=refresh_token",
            apiKey,
            JSONObject().put("refresh_token", refreshToken)
        )
        if (resp.httpCode !in 200..299) return null
        val root = runCatching { JSONObject(resp.body) }.getOrNull() ?: return null
        val access = root.optCleanString("access_token") ?: return null
        val nextRefresh = root.optCleanString("refresh_token") ?: refreshToken
        val uid = root.optJSONObject("user")?.optCleanString("id").orEmpty()
        return TokenBundle(access, nextRefresh, uid)
    }

    private fun fetchUserProfile(
        baseUrl: String,
        apiKey: String,
        accessToken: String,
        userId: String
    ): UserProfile? {
        val encodedId = URLEncoder.encode(userId, "UTF-8")
        val candidateUrls = listOf(
            "$baseUrl/rest/v1/user_profiles?id=eq.$encodedId&limit=1",
            "$baseUrl/rest/v1/user_profiles?user_id=eq.$encodedId&limit=1"
        )
        for (endpoint in candidateUrls) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 7000
                    readTimeout = 9000
                    setRequestProperty("apikey", apiKey)
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    setRequestProperty("Accept", "application/json")
                }
                if (conn.responseCode !in 200..299) continue
                val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                val arr = JSONArray(body)
                val obj = arr.optJSONObject(0) ?: continue
                return parseUserProfile(obj, userId)
            } catch (e: Exception) {
                Log.w(TAG, "fetchUserProfile attempt failed: ${e.message}")
            } finally {
                conn?.disconnect()
            }
        }
        return null
    }

    private fun upsertUserProfile(
        baseUrl: String,
        apiKey: String,
        accessToken: String,
        profile: UserProfile
    ): UserProfile? {
        val primaryPayload = JSONObject().apply {
            put("id", profile.userId)
            put("full_name", profile.fullName)
            put("phone", profile.phone)
            put("email", profile.email)
            put("role", profile.role)
            if (profile.managedStoreId != null) put("managed_store_id", profile.managedStoreId)
        }
        val withoutEmailPayload = JSONObject().apply {
            put("id", profile.userId)
            put("full_name", profile.fullName)
            put("phone", profile.phone)
            put("role", profile.role)
            if (profile.managedStoreId != null) put("managed_store_id", profile.managedStoreId)
        }
        val userIdColPayload = JSONObject().apply {
            put("user_id", profile.userId)
            put("full_name", profile.fullName)
            put("phone", profile.phone)
            put("role", profile.role)
            if (profile.managedStoreId != null) put("managed_store_id", profile.managedStoreId)
        }

        val attempts = listOf(
            "$baseUrl/rest/v1/user_profiles?on_conflict=id" to primaryPayload,
            "$baseUrl/rest/v1/user_profiles?on_conflict=id" to withoutEmailPayload,
            "$baseUrl/rest/v1/user_profiles?on_conflict=user_id" to userIdColPayload
        )

        for ((endpoint, payload) in attempts) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 8000
                    readTimeout = 10000
                    doOutput = true
                    setRequestProperty("apikey", apiKey)
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("Prefer", "resolution=merge-duplicates,return=representation")
                }
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(payload.toString())
                    writer.flush()
                }
                val code = conn.responseCode
                if (code in 200..299) {
                    val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                    val obj = runCatching { JSONArray(body).optJSONObject(0) }.getOrNull()
                    return if (obj != null) parseUserProfile(obj, profile.userId, profile.email) else profile
                } else {
                    val err = conn.errorStream?.let { s ->
                        BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
                    }.orEmpty()
                    Log.w(TAG, "upsertUserProfile HTTP $code: ${err.take(250)}")
                }
            } catch (e: Exception) {
                Log.w(TAG, "upsertUserProfile error: ${e.message}")
            } finally {
                conn?.disconnect()
            }
        }
        return null
    }

    private fun patchUserProfileFields(
        baseUrl: String,
        apiKey: String,
        accessToken: String,
        userId: String,
        fields: JSONObject
    ): Boolean {
        val encodedId = URLEncoder.encode(userId, "UTF-8")
        val endpoints = listOf(
            "$baseUrl/rest/v1/user_profiles?id=eq.$encodedId",
            "$baseUrl/rest/v1/user_profiles?user_id=eq.$encodedId"
        )
        for (endpoint in endpoints) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "PATCH"
                    connectTimeout = 7000
                    readTimeout = 9000
                    doOutput = true
                    setRequestProperty("apikey", apiKey)
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("Prefer", "return=representation")
                }
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(fields.toString())
                    writer.flush()
                }
                val code = conn.responseCode
                if (code in 200..299) {
                    val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                    val arr = runCatching { JSONArray(body) }.getOrNull()
                    if (arr != null && arr.length() > 0) return true
                }
            } catch (e: Exception) {
                Log.w(TAG, "patchUserProfileFields failed: ${e.message}")
            } finally {
                conn?.disconnect()
            }
        }
        return false
    }

    private fun parseUserProfile(obj: JSONObject, fallbackUserId: String, fallbackEmail: String = ""): UserProfile {
        val id = obj.optCleanString("id") ?: obj.optCleanString("user_id") ?: fallbackUserId
        return UserProfile(
            userId = id,
            email = obj.optCleanString("email") ?: fallbackEmail,
            fullName = obj.optCleanString("full_name") ?: obj.optCleanString("name").orEmpty(),
            phone = normalizeUzPhoneNumber(obj.optCleanString("phone").orEmpty()),
            role = obj.optCleanString("role")?.lowercase()?.takeIf { it == "seller" || it == "buyer" } ?: "buyer",
            managedStoreId = obj.optCleanString("managed_store_id")
        )
    }

    private fun mapAuthErrorToUzbek(httpCode: Int, rawBody: String, isSignUp: Boolean): String {
        val lower = rawBody.lowercase()
        return when {
            httpCode == 0 -> "Internet aloqasini tekshiring va qayta urinib ko'ring."
            lower.contains("invalid login credentials") || lower.contains("invalid_grant") ->
                "Email yoki parol noto'g'ri."
            lower.contains("user already registered") || lower.contains("already been registered") ->
                "Bu email allaqachon ro'yxatdan o'tgan. Kirish bo'limidan foydalaning."
            lower.contains("email not confirmed") ->
                "Email manzilingiz hali tasdiqlanmagan. Pochtangizni tekshiring."
            lower.contains("password") && (lower.contains("short") || lower.contains("6")) ->
                "Parol kamida 6 ta belgidan iborat bo'lishi kerak."
            lower.contains("valid email") || lower.contains("invalid email") ->
                "To'g'ri email manzilini kiriting."
            httpCode == 429 || lower.contains("rate limit") ->
                "Juda ko'p urinish bo'ldi. Bir ozdan so'ng qayta urinib ko'ring."
            isSignUp -> "Ro'yxatdan o'tishda xatolik yuz berdi. Ma'lumotlarni tekshiring."
            else -> "Tizimga kirishda xatolik yuz berdi. Qayta urinib ko'ring."
        }
    }

    private fun JSONObject.optCleanString(key: String): String? {
        if (!has(key) || isNull(key)) return null
        return optString(key, "").trim().ifBlank { null }
    }
}
