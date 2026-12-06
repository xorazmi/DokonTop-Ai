package uz.dokontop.app.data

import uz.dokontop.app.ui.components.ProductVisualType

object SampleData {

    val tashkentDistricts = listOf(
        "Toshkent · Yunusobod",
        "Toshkent · Chilonzor",
        "Toshkent · Mirzo Ulug'bek",
        "Toshkent · Shayxontohur",
        "Toshkent · Yakkasaroy",
        "Toshkent · Mirobod"
    )

    val initialStores: List<Store> = listOf(
        Store(
            id = "havas_yunusobod",
            name = "Havas",
            branch = "Yunusobod",
            district = "Toshkent · Yunusobod",
            lat = 41.3512,
            lng = 69.2868,
            baseQualityRating = 4.8,
            basePriceRating = 4.7,
            qualityVotesCount = 148,
            priceVotesCount = 162,
            fastControlCount = 9,
            qualityRatingDelta = 0.2,
            priceRatingDelta = 0.1,
            storeType = "Minimarket",
            workingHours = "08:00 – 23:00",
            phone = "+998 71 205-95-95",
            avgResponseHours = 1.6
        ),
        Store(
            id = "baraka_chilonzor",
            name = "Baraka Market",
            branch = "Chilonzor",
            district = "Toshkent · Chilonzor",
            lat = 41.3418,
            lng = 69.2762,
            baseQualityRating = 4.5,
            basePriceRating = 4.6,
            qualityVotesCount = 94,
            priceVotesCount = 112,
            fastControlCount = 6,
            qualityRatingDelta = -0.2,
            priceRatingDelta = 0.1,
            storeType = "Supermarket",
            workingHours = "08:00 – 23:00",
            phone = "+998 78 140-14-14",
            avgResponseHours = 2.1
        ),
        Store(
            id = "korzinka_yunusobod",
            name = "Korzinka",
            branch = "Yunusobod",
            district = "Toshkent · Yunusobod",
            lat = 41.3474,
            lng = 69.2932,
            baseQualityRating = 4.6,
            basePriceRating = 4.2,
            qualityVotesCount = 215,
            priceVotesCount = 198,
            fastControlCount = 5,
            hasFakeDiscountFlag = true,
            qualityRatingDelta = 0.0,
            priceRatingDelta = -0.1,
            storeType = "Supermarket",
            workingHours = "08:00 – 00:00",
            phone = "+998 78 140-14-14",
            avgResponseHours = 2.8
        ),
        Store(
            id = "smart_market_minor",
            name = "Smart Market",
            branch = "Minor",
            district = "Toshkent · Yunusobod",
            lat = 41.3375,
            lng = 69.2896,
            baseQualityRating = 3.9,
            basePriceRating = 3.4,
            qualityVotesCount = 46,
            priceVotesCount = 52,
            fastControlCount = 1,
            hasFakeDiscountFlag = true,
            qualityRatingDelta = -1.0,
            priceRatingDelta = -0.3,
            storeType = "Oziq-ovqat do'koni",
            workingHours = "08:30 – 22:30",
            phone = "+998 71 234-56-78",
            avgResponseHours = 6.2
        ),
        Store(
            id = "makro_c1",
            name = "Makro",
            branch = "Markaz-1",
            district = "Toshkent · Mirzo Ulug'bek",
            lat = 41.3145,
            lng = 69.2862,
            baseQualityRating = 4.6,
            basePriceRating = 4.5,
            qualityVotesCount = 132,
            priceVotesCount = 128,
            fastControlCount = 7,
            storeType = "Gipermarket",
            workingHours = "08:00 – 23:00",
            phone = "+998 71 205-12-05",
            avgResponseHours = 2.3
        ),
        Store(
            id = "havas_bodomzor",
            name = "Havas",
            branch = "Bodomzor",
            district = "Toshkent · Yunusobod",
            lat = 41.3440,
            lng = 69.2815,
            baseQualityRating = 4.7,
            basePriceRating = 4.6,
            qualityVotesCount = 118,
            priceVotesCount = 125,
            fastControlCount = 8,
            storeType = "Minimarket",
            workingHours = "08:00 – 23:00",
            phone = "+998 71 205-95-90",
            avgResponseHours = 1.9
        ),
        Store(
            id = "baraka_oybek",
            name = "Baraka Market",
            branch = "Oybek",
            district = "Toshkent · Mirobod",
            lat = 41.2980,
            lng = 69.2742,
            baseQualityRating = 4.6,
            basePriceRating = 4.6,
            qualityVotesCount = 87,
            priceVotesCount = 91,
            fastControlCount = 4,
            storeType = "Supermarket",
            workingHours = "08:00 – 23:00",
            phone = "+998 71 255-41-10",
            avgResponseHours = 2.5
        ),
        Store(
            id = "korzinka_qoratosh",
            name = "Korzinka",
            branch = "Qoratosh",
            district = "Toshkent · Shayxontohur",
            lat = 41.3172,
            lng = 69.2430,
            baseQualityRating = 4.7,
            basePriceRating = 4.3,
            qualityVotesCount = 184,
            priceVotesCount = 171,
            fastControlCount = 6,
            storeType = "Supermarket",
            workingHours = "08:00 – 00:00",
            phone = "+998 78 140-14-20",
            avgResponseHours = 2.0
        ),
        Store(
            id = "makro_novza",
            name = "Makro",
            branch = "Novza",
            district = "Toshkent · Chilonzor",
            lat = 41.2935,
            lng = 69.2285,
            baseQualityRating = 4.2,
            basePriceRating = 4.1,
            qualityVotesCount = 79,
            priceVotesCount = 84,
            fastControlCount = 2,
            storeType = "Supermarket",
            workingHours = "08:00 – 23:00",
            phone = "+998 71 273-22-11",
            avgResponseHours = 3.4
        ),
        Store(
            id = "bi1_mirzo",
            name = "BI1",
            branch = "Buyuk Ipak Yo'li",
            district = "Toshkent · Mirzo Ulug'bek",
            lat = 41.3282,
            lng = 69.3264,
            baseQualityRating = 4.7,
            basePriceRating = 4.7,
            qualityVotesCount = 104,
            priceVotesCount = 110,
            fastControlCount = 5,
            storeType = "Minimarket",
            workingHours = "08:00 – 23:00",
            phone = "+998 71 268-11-20",
            avgResponseHours = 1.7
        ),
        Store(
            id = "andalus_shahriston",
            name = "Andalus",
            branch = "Shahriston",
            district = "Toshkent · Yunusobod",
            lat = 41.3556,
            lng = 69.2889,
            baseQualityRating = 4.4,
            basePriceRating = 4.3,
            qualityVotesCount = 63,
            priceVotesCount = 68,
            fastControlCount = 3,
            storeType = "Minimarket",
            workingHours = "08:00 – 22:30",
            phone = "+998 71 224-88-33",
            avgResponseHours = 2.9
        ),
        Store(
            id = "magnum_chilonzor",
            name = "Magnum",
            branch = "Bunyodkor",
            district = "Toshkent · Chilonzor",
            lat = 41.2810,
            lng = 69.2115,
            baseQualityRating = 4.6,
            basePriceRating = 4.5,
            qualityVotesCount = 141,
            priceVotesCount = 136,
            fastControlCount = 5,
            storeType = "Gipermarket",
            workingHours = "08:00 – 23:30",
            phone = "+998 71 203-77-00",
            avgResponseHours = 2.2
        )
    )

    // Balanced realistic retail prices across multiple Uzbekistan chains (Havas, Baraka Market, Korzinka, Makro, BI1, Magnum, Andalus)
    val initialProducts: List<Product> = listOf(
        Product(
            id = "oleyna_oil",
            name = "Kungaboqar yog'i Oleyna",
            unitLabel = "1L",
            category = ProductCategory.YOG,
            visualType = ProductVisualType.OIL,
            barcode = "4820024700016",
            discountStatus = DiscountStatus.REAL_DISCOUNT,
            discountPercent = 12,
            discountExplanation = "Oxirgi 30 kunlik o'rtacha narx 20 700 so'm edi. Hozir Baraka Market'da haqiqiy -12% halol chegirma bilan sotilmoqda.",
            sizeVariants = listOf(
                SizeVariant("0.5L", 0.5, "L", 10_000),
                SizeVariant("0.9L", 0.9, "L", 17_500, isDecoy = true),
                SizeVariant("1.0L", 1.0, "L", 18_200)
            ),
            priceByStore = mapOf(
                "baraka_chilonzor" to 18_200,
                "baraka_oybek" to 18_400,
                "havas_yunusobod" to 18_600,
                "havas_bodomzor" to 18_700,
                "bi1_mirzo" to 18_500,
                "korzinka_yunusobod" to 20_900,
                "korzinka_qoratosh" to 19_900,
                "makro_c1" to 19_400,
                "makro_novza" to 19_800,
                "smart_market_minor" to 21_500,
                "andalus_shahriston" to 19_500,
                "magnum_chilonzor" to 19_100
            ),
            history7d = listOf(19_800f, 19_500f, 19_200f, 18_900f, 18_600f, 18_400f, 18_200f),
            history30d = listOf(20_900f, 20_700f, 20_500f, 19_900f, 19_600f, 18_900f, 18_500f, 18_200f),
            historySeasonal = listOf(21_800f, 21_200f, 20_600f, 19_800f, 19_100f, 18_200f),
            isDefaultStaple = true,
            hasActiveHonestPromo = true,
            healthInfo = ProductHealthInfo(
                sugarGramsPerServing = 0,
                hasHighCaffeine = false,
                eCodes = emptyList(),
                gmoRisk = false,
                containsLactose = false,
                childFriendly = true,
                halalCertified = true,
                ingredientsShort = "100% tozalangan kungaboqar yog'i, konservant va E-qo'shimchasiz."
            )
        ),
        Product(
            id = "musaffo_milk",
            name = "Sut Musaffo 3.2%",
            unitLabel = "1L",
            category = ProductCategory.SUT,
            visualType = ProductVisualType.MILK,
            barcode = "4780012400112",
            discountStatus = DiscountStatus.REAL_DISCOUNT,
            discountPercent = 6,
            discountExplanation = "30 kunlik narx barqaror bo'lib, hozir Havas'da 6% arzonroq sotilmoqda.",
            sizeVariants = listOf(
                SizeVariant("0.5L", 0.5, "L", 6_500),
                SizeVariant("0.9L", 0.9, "L", 11_200, isDecoy = true),
                SizeVariant("1.0L", 1.0, "L", 11_500)
            ),
            priceByStore = mapOf(
                "havas_yunusobod" to 11_500,
                "havas_bodomzor" to 11_600,
                "baraka_chilonzor" to 12_100,
                "baraka_oybek" to 11_900,
                "bi1_mirzo" to 11_700,
                "korzinka_yunusobod" to 12_900,
                "korzinka_qoratosh" to 12_800,
                "makro_c1" to 12_400,
                "makro_novza" to 12_600,
                "smart_market_minor" to 13_500,
                "andalus_shahriston" to 12_500,
                "magnum_chilonzor" to 12_200
            ),
            history7d = listOf(12_200f, 12_100f, 12_000f, 11_900f, 11_800f, 11_600f, 11_500f),
            history30d = listOf(12_400f, 12_500f, 12_200f, 12_100f, 12_000f, 11_800f, 11_500f),
            historySeasonal = listOf(12_800f, 12_600f, 12_300f, 12_100f, 11_800f, 11_500f),
            isDefaultStaple = true,
            healthInfo = ProductHealthInfo(
                sugarGramsPerServing = 5,
                hasHighCaffeine = false,
                eCodes = emptyList(),
                gmoRisk = false,
                containsLactose = true,
                childFriendly = true,
                halalCertified = true,
                ingredientsShort = "100% tabiiy pasterizatsiyalangan sigir suti 3.2%, konservantsiz."
            )
        ),
        Product(
            id = "flash_energy",
            name = "Energetik ichimlik Flash",
            unitLabel = "0.5L",
            category = ProductCategory.ICHIMLIK,
            visualType = ProductVisualType.ENERGY_DRINK,
            barcode = "4600682401552",
            discountStatus = DiscountStatus.NORMAL,
            discountPercent = 0,
            discountExplanation = "Diqqat: 0.5L hajm marketing tuzog'i (decoy) sifatida qo'yilgan — 0.75L litriga 20% arzonroq.",
            sizeVariants = listOf(
                SizeVariant("0.25L", 0.25, "L", 8_000),
                SizeVariant("0.5L", 0.5, "L", 10_000, isDecoy = true),
                SizeVariant("0.75L", 0.75, "L", 12_000)
            ),
            priceByStore = mapOf(
                "bi1_mirzo" to 9_400,
                "havas_yunusobod" to 9_700,
                "havas_bodomzor" to 9_800,
                "baraka_chilonzor" to 10_100,
                "baraka_oybek" to 10_000,
                "korzinka_yunusobod" to 10_900,
                "korzinka_qoratosh" to 10_800,
                "makro_c1" to 10_200,
                "makro_novza" to 10_500,
                "smart_market_minor" to 11_500,
                "andalus_shahriston" to 10_400,
                "magnum_chilonzor" to 9_900
            ),
            history7d = listOf(10_000f, 10_000f, 9_900f, 9_900f, 9_700f, 9_600f, 9_400f),
            history30d = listOf(10_500f, 10_200f, 10_100f, 10_000f, 9_800f, 9_600f, 9_400f),
            historySeasonal = listOf(9_200f, 9_500f, 9_800f, 10_000f, 9_700f, 9_400f),
            isDefaultStaple = false,
            healthInfo = ProductHealthInfo(
                sugarGramsPerServing = 55,
                hasHighCaffeine = true,
                eCodes = listOf("E211", "E330", "E150d"),
                gmoRisk = false,
                containsLactose = false,
                childFriendly = false,
                halalCertified = false,
                ingredientsShort = "Gazlangan suv, shakar (55 g), taurin, kofein (32 mg/100ml), natriy benzoat (E211), limon kislotasi (E330), karamel bo'yog'i (E150d)."
            )
        ),
        Product(
            id = "white_sugar",
            name = "Shakar oq",
            unitLabel = "1 kg",
            category = ProductCategory.ASOSIY,
            visualType = ProductVisualType.SUGAR,
            barcode = "4780005110921",
            discountStatus = DiscountStatus.REAL_DISCOUNT,
            discountPercent = 5,
            discountExplanation = "850g qadoq 1kg ga qaraganda kilogrammiga 1 176 so'm qimmatroq tushadi. Makro'da eng arzon.",
            sizeVariants = listOf(
                SizeVariant("850g", 0.85, "kg", 12_900, isDecoy = true),
                SizeVariant("1.0 kg", 1.0, "kg", 13_900),
                SizeVariant("2.0 kg", 2.0, "kg", 27_200)
            ),
            priceByStore = mapOf(
                "makro_c1" to 13_900,
                "makro_novza" to 14_300,
                "havas_yunusobod" to 14_200,
                "havas_bodomzor" to 14_300,
                "baraka_chilonzor" to 14_700,
                "baraka_oybek" to 14_500,
                "bi1_mirzo" to 14_400,
                "korzinka_yunusobod" to 15_500,
                "korzinka_qoratosh" to 15_400,
                "smart_market_minor" to 16_000,
                "andalus_shahriston" to 14_900,
                "magnum_chilonzor" to 14_100
            ),
            history7d = listOf(14_600f, 14_500f, 14_400f, 14_300f, 14_200f, 14_100f, 13_900f),
            history30d = listOf(15_100f, 14_900f, 14_800f, 14_600f, 14_400f, 14_200f, 13_900f),
            historySeasonal = listOf(15_600f, 15_200f, 14_900f, 14_500f, 14_200f, 13_900f),
            isDefaultStaple = true,
            healthInfo = ProductHealthInfo(
                sugarGramsPerServing = 40,
                hasHighCaffeine = false,
                eCodes = emptyList(),
                gmoRisk = false,
                containsLactose = false,
                childFriendly = true,
                halalCertified = true,
                ingredientsShort = "100% tozalangan oq qand lavlagi shakari (yuqori glikemik indeks)."
            )
        ),
        Product(
            id = "president_butter",
            name = "Saryog' President 82%",
            unitLabel = "200g",
            category = ProductCategory.SUT,
            visualType = ProductVisualType.BUTTER,
            barcode = "3228021170042",
            discountStatus = DiscountStatus.FAKE_DISCOUNT,
            discountPercent = 15,
            discountExplanation = "Soxta chegirma: 5 kun oldin narx 31 000 dan 36 500 so'mga sun'iy oshirilib, so'ng -15% chegirma yozilgan.",
            sizeVariants = listOf(
                SizeVariant("180g", 0.18, "kg", 29_900, isDecoy = true),
                SizeVariant("200g", 0.20, "kg", 30_900),
                SizeVariant("400g", 0.40, "kg", 59_800)
            ),
            priceByStore = mapOf(
                "korzinka_qoratosh" to 30_900,
                "korzinka_yunusobod" to 34_900,
                "havas_yunusobod" to 31_500,
                "havas_bodomzor" to 31_700,
                "baraka_chilonzor" to 33_200,
                "baraka_oybek" to 32_200,
                "bi1_mirzo" to 31_800,
                "makro_c1" to 33_400,
                "makro_novza" to 33_900,
                "smart_market_minor" to 36_500,
                "andalus_shahriston" to 33_500,
                "magnum_chilonzor" to 31_900
            ),
            history7d = listOf(31_000f, 31_200f, 36_500f, 36_500f, 34_900f, 33_500f, 30_900f),
            history30d = listOf(30_800f, 31_000f, 31_100f, 36_500f, 35_000f, 32_500f, 30_900f),
            historySeasonal = listOf(29_500f, 30_200f, 30_900f, 31_500f, 32_800f, 30_900f),
            isDefaultStaple = true,
            healthInfo = ProductHealthInfo(
                sugarGramsPerServing = 1,
                hasHighCaffeine = false,
                eCodes = emptyList(),
                gmoRisk = false,
                containsLactose = true,
                childFriendly = true,
                halalCertified = true,
                ingredientsShort = "Pasterizatsiyalangan qaymoq 82%, tabiiy sut yog'i, palma yog'isiz."
            )
        ),
        Product(
            id = "beef_boneless",
            name = "Mol go'shti (suyaksiz)",
            unitLabel = "1 kg",
            category = ProductCategory.GOSHT,
            visualType = ProductVisualType.MEAT,
            barcode = "2100000089104",
            discountStatus = DiscountStatus.NORMAL,
            discountPercent = 0,
            discountExplanation = "Yangi so'yilgan kunlik partiya. Magnum'da sifat nazorati har kuni tekshiriladi va eng qulay narx.",
            sizeVariants = listOf(
                SizeVariant("0.5 kg", 0.5, "kg", 50_500),
                SizeVariant("1.0 kg", 1.0, "kg", 96_500)
            ),
            priceByStore = mapOf(
                "magnum_chilonzor" to 96_500,
                "havas_yunusobod" to 98_500,
                "havas_bodomzor" to 99_000,
                "baraka_chilonzor" to 104_500,
                "baraka_oybek" to 100_000,
                "bi1_mirzo" to 99_200,
                "korzinka_yunusobod" to 108_000,
                "korzinka_qoratosh" to 106_000,
                "makro_c1" to 102_000,
                "makro_novza" to 105_000,
                "smart_market_minor" to 112_000,
                "andalus_shahriston" to 101_000
            ),
            history7d = listOf(99_000f, 99_000f, 98_500f, 98_000f, 97_500f, 97_000f, 96_500f),
            history30d = listOf(96_000f, 96_500f, 97_000f, 97_800f, 98_500f, 98_200f, 96_500f),
            historySeasonal = listOf(91_000f, 93_000f, 95_000f, 96_500f, 97_800f, 96_500f),
            isDefaultStaple = true,
            healthInfo = ProductHealthInfo(
                sugarGramsPerServing = 0,
                hasHighCaffeine = false,
                eCodes = emptyList(),
                gmoRisk = false,
                containsLactose = false,
                childFriendly = true,
                halalCertified = true,
                ingredientsShort = "100% halol so'yilgan yangi mol go'shti (suyaksiz), qo'shimchasiz."
            )
        ),
        Product(
            id = "eggs_10",
            name = "Tuxum 10 dona · C1",
            unitLabel = "10 dona",
            category = ProductCategory.ASOSIY,
            visualType = ProductVisualType.EGGS,
            barcode = "4780019002104",
            discountStatus = DiscountStatus.REAL_DISCOUNT,
            discountPercent = 8,
            discountExplanation = "Mavsumiy taklif oshishi hisobiga oxirgi 2 haftada 8% arzonlashdi. Baraka Market'da eng yaxshi taklif.",
            sizeVariants = listOf(
                SizeVariant("10 dona", 1.0, "quti", 15_200),
                SizeVariant("30 dona", 3.0, "quti", 43_500)
            ),
            priceByStore = mapOf(
                "baraka_oybek" to 15_200,
                "baraka_chilonzor" to 15_500,
                "havas_yunusobod" to 15_700,
                "havas_bodomzor" to 15_800,
                "bi1_mirzo" to 15_800,
                "korzinka_yunusobod" to 17_500,
                "korzinka_qoratosh" to 17_200,
                "makro_c1" to 16_800,
                "makro_novza" to 17_000,
                "smart_market_minor" to 18_000,
                "andalus_shahriston" to 16_400,
                "magnum_chilonzor" to 16_200
            ),
            history7d = listOf(16_800f, 16_500f, 16_200f, 16_000f, 15_800f, 15_500f, 15_200f),
            history30d = listOf(17_200f, 17_000f, 16_800f, 16_400f, 16_000f, 15_700f, 15_200f),
            historySeasonal = listOf(18_500f, 17_900f, 17_200f, 16_600f, 16_000f, 15_200f),
            isDefaultStaple = true,
            healthInfo = ProductHealthInfo(
                sugarGramsPerServing = 0,
                hasHighCaffeine = false,
                eCodes = emptyList(),
                gmoRisk = false,
                containsLactose = false,
                childFriendly = true,
                halalCertified = true,
                ingredientsShort = "Tabiiy tovuq tuxumi (C1 toifa), tabiiy oqsil manbai."
            )
        ),
        Product(
            id = "makfa_pasta",
            name = "Makaron Makfa",
            unitLabel = "400g",
            category = ProductCategory.ASOSIY,
            visualType = ProductVisualType.PASTA,
            barcode = "4601780003125",
            discountStatus = DiscountStatus.FAKE_DISCOUNT,
            discountPercent = 10,
            discountExplanation = "Soxta chegirma: 450g o'rniga 400g qadoq chiqarilib, eski narxda aksiya qilingan.",
            sizeVariants = listOf(
                SizeVariant("400g", 0.40, "kg", 11_800, isDecoy = true),
                SizeVariant("450g", 0.45, "kg", 12_600),
                SizeVariant("1.0 kg", 1.0, "kg", 25_500)
            ),
            priceByStore = mapOf(
                "bi1_mirzo" to 11_800,
                "havas_yunusobod" to 12_000,
                "havas_bodomzor" to 12_100,
                "baraka_chilonzor" to 12_900,
                "baraka_oybek" to 12_400,
                "korzinka_yunusobod" to 13_800,
                "korzinka_qoratosh" to 13_500,
                "makro_c1" to 12_600,
                "makro_novza" to 13_200,
                "smart_market_minor" to 14_200,
                "andalus_shahriston" to 13_000,
                "magnum_chilonzor" to 12_500
            ),
            history7d = listOf(11_800f, 11_900f, 13_800f, 13_500f, 12_800f, 12_200f, 11_800f),
            history30d = listOf(11_600f, 11_800f, 12_000f, 13_800f, 13_200f, 12_400f, 11_800f),
            historySeasonal = listOf(11_200f, 11_500f, 11_900f, 12_300f, 12_100f, 11_800f),
            isDefaultStaple = true,
            healthInfo = ProductHealthInfo(
                sugarGramsPerServing = 2,
                hasHighCaffeine = false,
                eCodes = emptyList(),
                gmoRisk = false,
                containsLactose = false,
                childFriendly = true,
                halalCertified = true,
                ingredientsShort = "Qattiq navli bug'doy uni (durum) va tozalangan suv, bo'yoqlarsiz."
            )
        ),
        Product(
            id = "alpen_gold",
            name = "Shokolad Alpen Gold",
            unitLabel = "85g",
            category = ProductCategory.SHIRINLIK,
            visualType = ProductVisualType.SWEETS,
            barcode = "7622210100917",
            discountStatus = DiscountStatus.REAL_DISCOUNT,
            discountPercent = 11,
            discountExplanation = "Diqqat: Vazni 100g emas 85g (shrinkflation), ammo 1kg narxi Makro'da hozir haqiqatan arzon.",
            sizeVariants = listOf(
                SizeVariant("85g", 0.085, "kg", 11_200, isDecoy = true),
                SizeVariant("150g", 0.150, "kg", 18_500)
            ),
            priceByStore = mapOf(
                "makro_c1" to 11_200,
                "havas_yunusobod" to 11_500,
                "havas_bodomzor" to 11_600,
                "baraka_chilonzor" to 12_100,
                "baraka_oybek" to 11_900,
                "bi1_mirzo" to 11_600,
                "korzinka_yunusobod" to 13_200,
                "korzinka_qoratosh" to 13_000,
                "makro_novza" to 12_400,
                "smart_market_minor" to 13_900,
                "andalus_shahriston" to 12_500,
                "magnum_chilonzor" to 11_900
            ),
            history7d = listOf(12_800f, 12_600f, 12_200f, 12_000f, 11_800f, 11_500f, 11_200f),
            history30d = listOf(13_000f, 12_900f, 12_700f, 12_400f, 12_000f, 11_700f, 11_200f),
            historySeasonal = listOf(11_800f, 12_100f, 12_500f, 12_800f, 12_000f, 11_200f),
            isDefaultStaple = true,
            healthInfo = ProductHealthInfo(
                sugarGramsPerServing = 46,
                hasHighCaffeine = false,
                eCodes = listOf("E476"),
                gmoRisk = false,
                containsLactose = true,
                childFriendly = false,
                halalCertified = true,
                ingredientsShort = "Shakar (46 g), kakao moyi, quruq sut, sut zardobi, emulgator (E476), vanilin."
            )
        ),
        Product(
            id = "tandir_non",
            name = "Issiq Tandir non",
            unitLabel = "1 dona",
            category = ProductCategory.ASOSIY,
            visualType = ProductVisualType.BREAD,
            barcode = "2000000004501",
            discountStatus = DiscountStatus.NORMAL,
            discountPercent = 0,
            discountExplanation = "Kundalik yangi yopilgan mahsulot. Andalus'da ertalabdan issiq holda chiqadi.",
            sizeVariants = listOf(
                SizeVariant("1 dona (350g)", 0.35, "kg", 4_300),
                SizeVariant("Patir (500g)", 0.50, "kg", 7_000)
            ),
            priceByStore = mapOf(
                "andalus_shahriston" to 4_300,
                "havas_yunusobod" to 4_500,
                "havas_bodomzor" to 4_500,
                "baraka_chilonzor" to 4_800,
                "baraka_oybek" to 4_800,
                "bi1_mirzo" to 4_600,
                "korzinka_yunusobod" to 5_500,
                "korzinka_qoratosh" to 5_500,
                "makro_c1" to 5_000,
                "makro_novza" to 5_200,
                "smart_market_minor" to 5_500,
                "magnum_chilonzor" to 4_900
            ),
            history7d = listOf(4_500f, 4_500f, 4_500f, 4_500f, 4_400f, 4_300f, 4_300f),
            history30d = listOf(4_500f, 4_500f, 4_500f, 4_500f, 4_500f, 4_400f, 4_300f),
            historySeasonal = listOf(4_000f, 4_200f, 4_500f, 4_500f, 4_500f, 4_300f),
            isDefaultStaple = true,
            healthInfo = ProductHealthInfo(
                sugarGramsPerServing = 3,
                hasHighCaffeine = false,
                eCodes = emptyList(),
                gmoRisk = false,
                containsLactose = false,
                childFriendly = true,
                halalCertified = true,
                ingredientsShort = "1-nav bug'doy uni, suv, xamirturush, osh tuzi, kunjut."
            )
        ),
        Product(
            id = "green_tea_95",
            name = "Ko'k choy 95",
            unitLabel = "100g",
            category = ProductCategory.ICHIMLIK,
            visualType = ProductVisualType.TEA,
            barcode = "4780008300195",
            discountStatus = DiscountStatus.REAL_DISCOUNT,
            discountPercent = 7,
            discountExplanation = "200g qadoq olish 100g ga nisbatan 11% foydaliroq. Havas'da eng qulay narx.",
            sizeVariants = listOf(
                SizeVariant("100g", 0.1, "kg", 9_100),
                SizeVariant("200g", 0.2, "kg", 16_400)
            ),
            priceByStore = mapOf(
                "havas_bodomzor" to 9_100,
                "havas_yunusobod" to 9_200,
                "baraka_chilonzor" to 9_800,
                "baraka_oybek" to 9_600,
                "bi1_mirzo" to 9_400,
                "korzinka_yunusobod" to 10_500,
                "korzinka_qoratosh" to 10_400,
                "makro_c1" to 9_900,
                "makro_novza" to 10_100,
                "smart_market_minor" to 10_900,
                "andalus_shahriston" to 9_900,
                "magnum_chilonzor" to 9_700
            ),
            history7d = listOf(9_800f, 9_700f, 9_600f, 9_500f, 9_400f, 9_300f, 9_100f),
            history30d = listOf(9_900f, 9_800f, 9_700f, 9_600f, 9_400f, 9_300f, 9_100f),
            historySeasonal = listOf(9_000f, 9_200f, 9_500f, 9_700f, 9_400f, 9_100f),
            isDefaultStaple = true,
            healthInfo = ProductHealthInfo(
                sugarGramsPerServing = 0,
                hasHighCaffeine = false,
                eCodes = emptyList(),
                gmoRisk = false,
                containsLactose = false,
                childFriendly = true,
                halalCertified = true,
                ingredientsShort = "100% tabiiy yirik bargli ko'k choy, sun'iy hid beruvchilarsiz."
            )
        ),
        Product(
            id = "red_apples",
            name = "Qizil olma (Farg'ona)",
            unitLabel = "1 kg",
            category = ProductCategory.ASOSIY,
            visualType = ProductVisualType.APPLES,
            barcode = "2100000014209",
            discountStatus = DiscountStatus.REAL_DISCOUNT,
            discountPercent = 9,
            discountExplanation = "Yangi hosil hisobiga narxlar pasaymoqda. Korzinka Qoratosh'da saralangan eng arzon partiya.",
            sizeVariants = listOf(
                SizeVariant("1.0 kg", 1.0, "kg", 14_200),
                SizeVariant("2.0 kg", 2.0, "kg", 27_400)
            ),
            priceByStore = mapOf(
                "korzinka_qoratosh" to 14_200,
                "havas_yunusobod" to 14_600,
                "havas_bodomzor" to 14_800,
                "baraka_chilonzor" to 15_400,
                "baraka_oybek" to 15_100,
                "bi1_mirzo" to 14_900,
                "korzinka_yunusobod" to 16_200,
                "makro_c1" to 15_500,
                "makro_novza" to 16_000,
                "smart_market_minor" to 17_500,
                "andalus_shahriston" to 15_300,
                "magnum_chilonzor" to 14_700
            ),
            history7d = listOf(15_900f, 15_600f, 15_400f, 15_000f, 14_800f, 14_500f, 14_200f),
            history30d = listOf(16_500f, 16_200f, 15_800f, 15_400f, 15_000f, 14_700f, 14_200f),
            historySeasonal = listOf(18_000f, 17_200f, 16_400f, 15_600f, 14_900f, 14_200f),
            isDefaultStaple = true,
            healthInfo = ProductHealthInfo(
                sugarGramsPerServing = 10,
                hasHighCaffeine = false,
                eCodes = emptyList(),
                gmoRisk = false,
                containsLactose = false,
                childFriendly = true,
                halalCertified = true,
                ingredientsShort = "Yangi uzilgan tabiiy Farg'ona qizil olmasi (tabiiy fruktoza)."
            )
        )
    )

    fun initialAlerts(nowEpochSec: Long): List<QualityAlert> = listOf(
        QualityAlert(
            id = "alert_baraka_milk",
            storeId = "baraka_chilonzor",
            productName = "Sut Musaffo 3.2% · 1L",
            visualType = ProductVisualType.MILK,
            alertType = AlertType.EXPIRED_PRODUCT,
            note = "Rastada yaroqlilik muddati 2 kun oldin tugagan 3 ta quti sovutgich old qatorida qolib ketgan.",
            createdEpochSec = nowEpochSec - (17 * 3600 + 14 * 60 + 48),
            deadlineEpochSec = nowEpochSec + (6 * 3600 + 45 * 60 + 12),
            status = AlertStatus.PRIVATE_24H,
            submittedByCurrentUser = true
        ),
        QualityAlert(
            id = "alert_baraka_eggs",
            storeId = "baraka_chilonzor",
            productName = "Tuxum 10 dona · C1",
            visualType = ProductVisualType.EGGS,
            alertType = AlertType.EXPIRED_PRODUCT,
            note = "Eski partiya qutilari pastki qatorda qolib ketgan, sana belgisida muddati o'tgan.",
            createdEpochSec = nowEpochSec - 42 * 3600,
            deadlineEpochSec = nowEpochSec - 18 * 3600,
            status = AlertStatus.RESOLVED_IN_24H,
            ownerExplanation = "Eski partiya darhol rastadan olindi va bugungi yangi tuxumlar joylandi. Nazoratchi tekshirdi.",
            resolvedEpochSec = nowEpochSec - 38 * 3600,
            penaltyApplied = 0.0,
            submittedByCurrentUser = true
        ),
        QualityAlert(
            id = "alert_havas_milk",
            storeId = "havas_yunusobod",
            productName = "Saryog' President · 200g",
            visualType = ProductVisualType.BUTTER,
            alertType = AlertType.EXPIRED_PRODUCT,
            note = "Sovutgich chetida muddati bugun tugaydigan 1 dona qolib ketgan.",
            createdEpochSec = nowEpochSec - 72 * 3600,
            deadlineEpochSec = nowEpochSec - 48 * 3600,
            status = AlertStatus.RESOLVED_IN_24H,
            ownerExplanation = "Tezkor tekshiruv o'tkazildi, mahsulot olib tashlandi va yangi partiya qo'yildi.",
            resolvedEpochSec = nowEpochSec - 70 * 3600,
            penaltyApplied = 0.0,
            submittedByCurrentUser = true
        ),
        QualityAlert(
            id = "alert_smart_overdue",
            storeId = "smart_market_minor",
            productName = "Sut Musaffo 3.2% · 1L",
            visualType = ProductVisualType.MILK,
            alertType = AlertType.EXPIRED_PRODUCT,
            note = "Yaroqlilik muddati 4 kun o'tgan sut rastada sotuvda turibdi. 24 soat ichida javob berilmadi.",
            createdEpochSec = nowEpochSec - 31 * 3600,
            deadlineEpochSec = nowEpochSec - 7 * 3600,
            status = AlertStatus.PUBLIC_OVERDUE,
            penaltyApplied = 1.0,
            submittedByCurrentUser = true
        ),
        QualityAlert(
            id = "alert_korzinka_after",
            storeId = "korzinka_yunusobod",
            productName = "Shokolad Alpen Gold · 85g",
            visualType = ProductVisualType.SWEETS,
            alertType = AlertType.EXPIRED_PRODUCT,
            note = "Kassa oldidagi qatorda muddati o'tgan shokolad topildi.",
            createdEpochSec = nowEpochSec - 96 * 3600,
            deadlineEpochSec = nowEpochSec - 72 * 3600,
            status = AlertStatus.RESOLVED_AFTER_24H,
            ownerExplanation = "Kechikish uchun uzr so'raymiz. Barcha partiya yangilandi va xodimlar ogohlantirildi.",
            resolvedEpochSec = nowEpochSec - 65 * 3600,
            penaltyApplied = 0.4,
            submittedByCurrentUser = false
        )
    )

    val initialPromotions: List<StorePromotion> = listOf(
        StorePromotion(
            id = "promo_1",
            storeId = "baraka_chilonzor",
            title = "Oleyna 1L — Halol hafta narxi",
            subtitle = "30 kunlik o'rtacha 20 700 so'mdan haqiqiy arzonlashtirilgan, cheklovsiz halol taklif.",
            discountTag = "-12%",
            validUntil = "7 kun davomida",
            productId = "oleyna_oil",
            promoPriceUzs = 18_200,
            durationDays = 7,
            viewsCount = 412,
            cartAddsCount = 67,
            isActive = true
        ),
        StorePromotion(
            id = "promo_2",
            storeId = "havas_yunusobod",
            title = "Ertalabki yangi sut va non",
            subtitle = "Soat 08:00–11:00 oralig'ida yangi yetkazib berilgan sut mahsulotlari uchun halol narx.",
            discountTag = "-6%",
            validUntil = "7 kun davomida",
            productId = "musaffo_milk",
            promoPriceUzs = 11_500,
            durationDays = 7,
            viewsCount = 298,
            cartAddsCount = 43,
            isActive = true
        )
    )

    val initialExpiryDeals: List<ExpiryDeal> = listOf(
        ExpiryDeal(
            id = "deal_havas_milk",
            storeId = "havas_yunusobod",
            storeName = "Havas · Yunusobod",
            productId = "musaffo_milk",
            productName = "Sut Musaffo 3.2%",
            category = ProductCategory.SUT,
            visualType = ProductVisualType.MILK,
            unit = "1L",
            originalPrice = 11_500,
            discountPrice = 6_900,
            discountPercent = 40,
            daysLeft = 3,
            expiryDateLabel = "8-dekabrgacha",
            totalQty = 12,
            remainingQty = 6,
            viewsCount = 164,
            reservedCount = 6,
            isActive = true,
            isExpirySoon = true
        ),
        ExpiryDeal(
            id = "deal_baraka_milk",
            storeId = "baraka_chilonzor",
            storeName = "Baraka Market · Chilonzor",
            productId = "musaffo_milk",
            productName = "Sut Musaffo 3.2%",
            category = ProductCategory.SUT,
            visualType = ProductVisualType.MILK,
            unit = "1L",
            originalPrice = 12_100,
            discountPrice = 7_300,
            discountPercent = 40,
            daysLeft = 3,
            expiryDateLabel = "8-dekabrgacha",
            totalQty = 14,
            remainingQty = 6,
            viewsCount = 142,
            reservedCount = 8,
            isActive = true,
            isExpirySoon = true
        ),
        ExpiryDeal(
            id = "deal_baraka_butter",
            storeId = "baraka_chilonzor",
            storeName = "Baraka Market · Chilonzor",
            productId = "president_butter",
            productName = "Saryog' President 82%",
            category = ProductCategory.SUT,
            visualType = ProductVisualType.BUTTER,
            unit = "200g",
            originalPrice = 33_200,
            discountPrice = 21_500,
            discountPercent = 35,
            daysLeft = 4,
            expiryDateLabel = "9-dekabrgacha",
            totalQty = 10,
            remainingQty = 4,
            viewsCount = 118,
            reservedCount = 6,
            isActive = true,
            isExpirySoon = true
        ),
        ExpiryDeal(
            id = "deal_baraka_eggs",
            storeId = "baraka_chilonzor",
            storeName = "Baraka Market · Chilonzor",
            productId = "eggs_10",
            productName = "Tuxum 10 dona · C1",
            category = ProductCategory.ASOSIY,
            visualType = ProductVisualType.EGGS,
            unit = "10 dona",
            originalPrice = 15_500,
            discountPrice = 10_800,
            discountPercent = 30,
            daysLeft = 5,
            expiryDateLabel = "10-dekabrgacha",
            totalQty = 14,
            remainingQty = 8,
            viewsCount = 96,
            reservedCount = 6,
            isActive = true,
            isExpirySoon = true
        ),
        ExpiryDeal(
            id = "deal_korzinka_bread",
            storeId = "korzinka_yunusobod",
            storeName = "Korzinka · Yunusobod",
            productId = "tandir_non",
            productName = "Issiq Tandir non",
            category = ProductCategory.ASOSIY,
            visualType = ProductVisualType.BREAD,
            unit = "1 dona",
            originalPrice = 5_500,
            discountPrice = 3_000,
            discountPercent = 45,
            daysLeft = 2,
            expiryDateLabel = "7-dekabrgacha",
            totalQty = 10,
            remainingQty = 5,
            viewsCount = 88,
            reservedCount = 5,
            isActive = true,
            isExpirySoon = true
        )
    )

    fun initialDealReservations(nowEpochSec: Long): List<DealReservation> = listOf(
        DealReservation(
            code = "DT-418",
            dealId = "deal_baraka_butter",
            storeId = "baraka_chilonzor",
            storeName = "Baraka Market · Chilonzor",
            productName = "Saryog' President 82%",
            visualType = ProductVisualType.BUTTER,
            unit = "200g",
            expiryDateLabel = "9-dekabrgacha",
            quantity = 1,
            totalPrice = 21_500,
            savedAmount = 11_700,
            timestamp = nowEpochSec - 1800L,
            status = "Kutilmoqda"
        )
    )

    val initialCart: List<CartItem> = listOf(
        CartItem(productId = "oleyna_oil", quantity = 1, isChecked = true),
        CartItem(productId = "musaffo_milk", quantity = 1, isChecked = true),
        CartItem(productId = "white_sugar", quantity = 1, isChecked = true),
        CartItem(productId = "beef_boneless", quantity = 1, isChecked = true),
        CartItem(productId = "eggs_10", quantity = 1, isChecked = true)
    )

    val initialFavorites: Set<String> = initialProducts
        .filter { it.isDefaultStaple }
        .map { it.id }
        .toSet()

    val initialPriceAlerts: List<PriceAlertRule> = listOf(
        PriceAlertRule("oleyna_oil", 18_000, true),
        PriceAlertRule("musaffo_milk", 11_000, true),
        PriceAlertRule("beef_boneless", 95_000, true),
        PriceAlertRule("president_butter", 30_000, true)
    )

    val initialFamilyMembers: List<FamilyMember> = listOf(
        FamilyMember("fam_1", "Eldor (Siz)", "Boshqaruvchi"),
        FamilyMember("fam_2", "Madina", "Oila a'zosi"),
        FamilyMember("fam_3", "Sardor", "Oila a'zosi")
    )

    val initialNasiyaRecords: List<NasiyaRecord> = listOf(
        NasiyaRecord(
            id = "nasiya_eldor_1",
            storeId = "baraka_chilonzor",
            storeName = "Baraka Market · Chilonzor",
            customerName = "Eldor (Siz)",
            customerPhone = "+998 90 123-45-67",
            isCurrentShopper = true,
            itemsSummary = "Non, sut, shakar",
            amount = 45_000,
            createdDateLabel = "Bugun 10:15",
            dueDateLabel = "Ertaga",
            daysUntilDue = 1,
            status = NasiyaStatus.PENDING_CONFIRMATION,
            reminderSent = false,
            trustScore = 94
        ),
        NasiyaRecord(
            id = "nasiya_dilshod_2",
            storeId = "baraka_chilonzor",
            storeName = "Baraka Market · Chilonzor",
            customerName = "Dilshod aka",
            customerPhone = "+998 93 512-08-40",
            isCurrentShopper = false,
            itemsSummary = "Yog' 1L, makaron, choy",
            amount = 68_000,
            createdDateLabel = "3 kun oldin",
            dueDateLabel = "3 kun qoldi",
            daysUntilDue = 3,
            status = NasiyaStatus.ACTIVE,
            reminderSent = false,
            trustScore = 96
        ),
        NasiyaRecord(
            id = "nasiya_malika_3",
            storeId = "baraka_chilonzor",
            storeName = "Baraka Market · Chilonzor",
            customerName = "Malika opa",
            customerPhone = "+998 97 704-19-22",
            isCurrentShopper = false,
            itemsSummary = "Go'sht 1 kg, tuxum",
            amount = 113_500,
            createdDateLabel = "8 kun oldin",
            dueDateLabel = "1 kun o'tdi",
            daysUntilDue = -1,
            status = NasiyaStatus.OVERDUE,
            reminderSent = true,
            trustScore = 82
        )
    )

    val initialScannedReceipts: List<ScannedReceipt> = listOf(
        ScannedReceipt(
            id = "rcpt_havas_1",
            fiscalId = "FM-2026-88412",
            storeId = "havas_yunusobod",
            storeName = "Havas · Yunusobod",
            dateLabel = "Bugun · 11:20",
            totalAmount = 64_200,
            savedAmount = 8_900,
            healthWarningCount = 0,
            items = listOf(
                ReceiptLineItem("oleyna_oil", "Kungaboqar yog'i Oleyna 1L", ProductCategory.YOG, 1, 18_600),
                ReceiptLineItem("musaffo_milk", "Sut Musaffo 3.2% 1L", ProductCategory.SUT, 2, 23_000),
                ReceiptLineItem("eggs_10", "Tuxum 10 dona · C1", ProductCategory.ASOSIY, 1, 15_700),
                ReceiptLineItem("tandir_non", "Issiq Tandir non", ProductCategory.ASOSIY, 1, 6_900)
            )
        ),
        ScannedReceipt(
            id = "rcpt_korzinka_2",
            fiscalId = "FM-2026-77205",
            storeId = "korzinka_yunusobod",
            storeName = "Korzinka · Yunusobod",
            dateLabel = "2 kun oldin · 18:45",
            totalAmount = 118_500,
            savedAmount = 14_200,
            healthWarningCount = 1,
            items = listOf(
                ReceiptLineItem("beef_boneless", "Mol go'shti (suyaksiz) 1 kg", ProductCategory.GOSHT, 1, 98_500),
                ReceiptLineItem("flash_energy", "Energetik ichimlik Flash 0.5L", ProductCategory.ICHIMLIK, 1, 10_900),
                ReceiptLineItem("green_tea_95", "Ko'k choy 95 100g", ProductCategory.ICHIMLIK, 1, 9_100)
            )
        ),
        ScannedReceipt(
            id = "rcpt_baraka_3",
            fiscalId = "FM-2026-64918",
            storeId = "baraka_chilonzor",
            storeName = "Baraka Market · Chilonzor",
            dateLabel = "4 kun oldin · 15:10",
            totalAmount = 41_000,
            savedAmount = 11_700,
            healthWarningCount = 0,
            items = listOf(
                ReceiptLineItem("president_butter", "Saryog' President 82% 200g", ProductCategory.SUT, 1, 21_500),
                ReceiptLineItem("white_sugar", "Shakar oq 1 kg", ProductCategory.ASOSIY, 1, 14_700),
                ReceiptLineItem("tandir_non", "Issiq Tandir non", ProductCategory.ASOSIY, 1, 4_800)
            )
        )
    )

    val initialWatchedProducts: Set<String> = setOf("oleyna_oil", "musaffo_milk", "beef_boneless")

    val initialSmartNotifications: List<SmartNotification> = listOf(
        SmartNotification(
            id = "notif_nasiya_init",
            type = SmartNotifType.NASIYA_CONFIRM,
            title = "Yangi nasiya tasdiqlash kutilmoqda",
            body = "Baraka Market · Chilonzor: Non, sut, shakar — 45 000 so'm (Ertaga). Tasdiqlang.",
            timeLabel = "Hozirgina",
            isUnread = true,
            relatedId = "nasiya_eldor_1"
        ),
        SmartNotification(
            id = "notif_deal_init",
            type = SmartNotifType.EXPIRY_DEAL,
            title = "Yaroqli chegirma -40% · Havas",
            body = "Sut Musaffo 3.2% 1L — 6 900 so'm (3 kun muddati bor). Yaqin atrofda 6 dona qoldi.",
            timeLabel = "25 daq oldin",
            isUnread = true,
            relatedId = "deal_havas_milk"
        ),
        SmartNotification(
            id = "notif_price_init",
            type = SmartNotifType.PRICE_WATCH,
            title = "Kuzatilayotgan tovar arzonlashdi",
            body = "Kungaboqar yog'i Oleyna 1L — Baraka Market'da 18 200 so'mga tushdi (-12%).",
            timeLabel = "2 soat oldin",
            isUnread = false,
            relatedId = "oleyna_oil"
        )
    )

    val dehqonMarkets: List<DehqonMarketStat> = listOf(
        DehqonMarketStat(
            id = "chorsu",
            name = "Chorsu dehqon bozori",
            district = "Shayxontohur tumani",
            updatedLabel = "Bugun 09:00 · Rasmiy statistika",
            items = listOf(
                BazaarItemPrice("Kartoshka (yangi)", "1 kg", 5_500, 7_000, -4.2),
                BazaarItemPrice("Piyoz (sariq)", "1 kg", 2_800, 3_500, -2.5),
                BazaarItemPrice("Sabzi (qizil)", "1 kg", 3_500, 4_800, 1.2),
                BazaarItemPrice("Mol go'shti (suyakli)", "1 kg", 82_000, 92_000, 0.5),
                BazaarItemPrice("Pomidor (issiqxona)", "1 kg", 14_000, 18_000, -8.0)
            )
        ),
        DehqonMarketStat(
            id = "yunusobod",
            name = "Yunusobod dehqon bozori",
            district = "Yunusobod tumani",
            updatedLabel = "Bugun 09:00 · Rasmiy statistika",
            items = listOf(
                BazaarItemPrice("Kartoshka (yangi)", "1 kg", 6_000, 7_500, -3.1),
                BazaarItemPrice("Piyoz (sariq)", "1 kg", 3_000, 3_800, -1.8),
                BazaarItemPrice("Olma (Qizil)", "1 kg", 12_000, 16_000, -5.5),
                BazaarItemPrice("Tuxum (uy)", "10 dona", 14_500, 16_000, -3.0)
            )
        ),
        DehqonMarketStat(
            id = "qoyliq",
            name = "Qo'yliq dehqon bozori",
            district = "Bektemir tumani",
            updatedLabel = "Bugun 08:30 · Rasmiy statistika",
            items = listOf(
                BazaarItemPrice("Kartoshka (ulgurji)", "1 kg", 4_800, 6_000, -6.0),
                BazaarItemPrice("Piyoz (ulgurji)", "1 kg", 2_400, 3_000, -4.5),
                BazaarItemPrice("Guruch (Lazer)", "1 kg", 22_000, 26_000, 0.0),
                BazaarItemPrice("Bodom (mahalliy)", "1 kg", 85_000, 105_000, 1.8)
            )
        ),
        DehqonMarketStat(
            id = "farhod",
            name = "Farhod dehqon bozori",
            district = "Uchtepa tumani",
            updatedLabel = "Bugun 09:15 · Rasmiy statistika",
            items = listOf(
                BazaarItemPrice("Kartoshka", "1 kg", 5_800, 7_200, -2.8),
                BazaarItemPrice("Sabzi (sariq)", "1 kg", 4_000, 5_000, 0.8),
                BazaarItemPrice("Bodring", "1 kg", 9_000, 12_500, -9.4),
                BazaarItemPrice("Mol go'shti", "1 kg", 84_000, 94_000, 0.0)
            )
        )
    )
}
