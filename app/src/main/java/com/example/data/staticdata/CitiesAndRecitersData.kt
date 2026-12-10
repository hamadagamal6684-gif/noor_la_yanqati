package com.example.data.staticdata

import com.example.model.CalculationMethod
import com.example.model.CityLocation
import com.example.model.DhikrCategory
import com.example.model.Reciter

object CitiesData {
    val cities: List<CityLocation> = listOf(
        CityLocation("cairo", "القاهرة", "مصر", 30.0444, 31.2357, "Africa/Cairo", CalculationMethod.EGYPT),
        CityLocation("alexandria", "الإسكندرية", "مصر", 31.2001, 29.9187, "Africa/Cairo", CalculationMethod.EGYPT),
        CityLocation("giza", "الجيزة", "مصر", 30.0131, 31.2089, "Africa/Cairo", CalculationMethod.EGYPT),
        CityLocation("mansoura", "المنصورة", "مصر", 31.0409, 31.3785, "Africa/Cairo", CalculationMethod.EGYPT),
        CityLocation("tanta", "طنطا", "مصر", 30.7865, 31.0004, "Africa/Cairo", CalculationMethod.EGYPT),
        CityLocation("aswan", "أسوان", "مصر", 24.0889, 32.8998, "Africa/Cairo", CalculationMethod.EGYPT),
        CityLocation("makkah", "مكة المكرمة", "السعودية", 21.4225, 39.8262, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityLocation("madinah", "المدينة المنورة", "السعودية", 24.5247, 39.5692, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityLocation("riyadh", "الرياض", "السعودية", 24.7136, 46.6753, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityLocation("jeddah", "جدة", "السعودية", 21.4858, 39.1925, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityLocation("dubai", "دبي", "الإمارات", 25.2048, 55.2708, "Asia/Dubai", CalculationMethod.UMM_AL_QURA),
        CityLocation("doha", "الدوحة", "قطر", 25.2854, 51.5310, "Asia/Qatar", CalculationMethod.UMM_AL_QURA),
        CityLocation("kuwait", "الكويت", "الكويت", 29.3759, 47.9774, "Asia/Kuwait", CalculationMethod.UMM_AL_QURA),
        CityLocation("amman", "عمّان", "الأردن", 31.9454, 35.9284, "Asia/Amman", CalculationMethod.MWL),
        CityLocation("jerusalem", "القدس", "فلسطين", 31.7683, 35.2137, "Asia/Jerusalem", CalculationMethod.MWL),
        CityLocation("baghdad", "بغداد", "العراق", 33.3152, 44.3661, "Asia/Baghdad", CalculationMethod.MWL),
        CityLocation("beirut", "بيروت", "لبنان", 33.8938, 35.5018, "Asia/Beirut", CalculationMethod.MWL),
        CityLocation("tunis", "تونس", "تونس", 36.8065, 10.1815, "Africa/Tunis", CalculationMethod.MWL),
        CityLocation("algiers", "الجزائر", "الجزائر", 36.7538, 3.0588, "Africa/Algiers", CalculationMethod.MWL),
        CityLocation("rabat", "الرباط", "المغرب", 34.0209, -6.8416, "Africa/Casablanca", CalculationMethod.MWL),
        CityLocation("istanbul", "إسطنبول", "تركيا", 41.0082, 28.9784, "Europe/Istanbul", CalculationMethod.MWL),
        CityLocation("london", "لندن", "المملكة المتحدة", 51.5074, -0.1278, "Europe/London", CalculationMethod.ISNA)
    )

    val defaultCity: CityLocation = cities.first()
}

object RecitersData {
    val reciters: List<Reciter> = listOf(
        Reciter(
            id = "fares_abbad",
            nameAr = "الشيخ فارس عباد",
            styleAr = "مرتل — حفص عن عاصم",
            baseUrl = "https://cdn.mp3quran.net/audio/fares-abbad/r1/"
        ),
        Reciter(
            id = "alafasy",
            nameAr = "الشيخ مشاري راشد العفاسي",
            styleAr = "مرتل — حفص عن عاصم",
            baseUrl = "https://server8.mp3quran.net/afs/"
        ),
        Reciter(
            id = "husary",
            nameAr = "الشيخ محمود خليل الحصري",
            styleAr = "مرتل — حفص عن عاصم",
            baseUrl = "https://server13.mp3quran.net/husr/"
        ),
        Reciter(
            id = "basit",
            nameAr = "الشيخ عبد الباسط عبد الصمد",
            styleAr = "مرتل — حفص عن عاصم",
            baseUrl = "https://server7.mp3quran.net/basit/"
        ),
        Reciter(
            id = "minshawi",
            nameAr = "الشيخ محمد صديق المنشاوي",
            styleAr = "مرتل — حفص عن عاصم",
            baseUrl = "https://server10.mp3quran.net/minsh/"
        )
    )

    val defaultReciter: Reciter = reciters.first()
}

data class FaresAbbadAudioTrack(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val url: String
)

object FaresAbbadAudioCatalog {

    const val RECITER_LABEL = "بصوت الشيخ فارس عباد"

    val adhkarTracks: Map<DhikrCategory, FaresAbbadAudioTrack> = mapOf(
        DhikrCategory.MORNING to FaresAbbadAudioTrack(
            id = "fares_adhkar_morning",
            titleAr = "أذكار الصباح",
            subtitleAr = RECITER_LABEL,
            url = "https://archive.org/download/adhkar-alsabah-walmasa-faris-abaad/%D8%A3%D8%B0%D9%83%D8%A7%D8%B1%20%D8%A7%D9%84%D8%B5%D8%A8%D8%A7%D8%AD.mp3"
        ),
        DhikrCategory.EVENING to FaresAbbadAudioTrack(
            id = "fares_adhkar_evening",
            titleAr = "أذكار المساء",
            subtitleAr = RECITER_LABEL,
            url = "https://archive.org/download/adhkar-alsabah-walmasa-faris-abaad/%D8%A3%D8%B0%D9%83%D8%A7%D8%B1%20%D8%A7%D9%84%D9%85%D8%B3%D8%A7%D8%A1.mp3"
        ),
        DhikrCategory.AFTER_PRAYER to FaresAbbadAudioTrack(
            id = "fares_adhkar_fortress",
            titleAr = "الأذكار الجامعة والتحصين",
            subtitleAr = RECITER_LABEL,
            url = "https://archive.org/download/fares-athkar/9ba7.mp3"
        ),
        DhikrCategory.SLEEP to FaresAbbadAudioTrack(
            id = "fares_adhkar_ruqyah",
            titleAr = "الرقية الشرعية والتحصين قبل النوم",
            subtitleAr = RECITER_LABEL,
            url = "https://archive.org/download/xboxgamer-4138/roqia.mp3"
        )
    )

    val deceasedDuaTracks: List<FaresAbbadAudioTrack> = listOf(
        FaresAbbadAudioTrack(
            id = "fares_dua_maghfirah",
            titleAr = "دعاء المغفرة والرحمة للمتوفين",
            subtitleAr = "الشيخ فارس عباد — اللهم اغفر لنا وارحمنا",
            url = "https://archive.org/download/20230916_20230916_0207/002%20%20%D8%A7%D9%84%D9%84%D9%87%D9%85%20%D8%A7%D8%BA%D9%81%D8%B1%20%D9%84%D9%86%D8%A7%20%D8%A7%D9%84%D8%B0%D9%86%D9%88%D8%A8%20%D8%A7%D9%84%D8%AA%D9%8A%20%D8%AA%D8%AD%D9%84%20%D8%A8%D9%87%D8%A7%20%D8%A7%D9%84%D9%86%D9%82%D9%85%20%20%D9%88%D8%A7%D8%BA%D9%81%D8%B1%20%D9%84%D9%86%D8%A7%20%D8%A7%D9%84%D8%B0%D9%86%D9%88%D8%A8%20%D8%A7%D9%84%D8%AA%D9%8A%20%D8%AA%D8%BA%D9%8A%D8%B1%20%D8%A7%D9%84%D9%86%D8%B9%D9%85%20%20%D8%AF%D8%B9%D8%A7%D8%A1%20%D9%81%D9%8A%20%D9%82%D9%85%D8%A9%20%D8%A7%D9%84%D8%B1%D9%88%D8%B9%D8%A9.mp3"
        ),
        FaresAbbadAudioTrack(
            id = "fares_dua_khashi",
            titleAr = "دعاء خاشع ومؤثر بالرحمة",
            subtitleAr = RECITER_LABEL,
            url = "https://archive.org/download/20230916_20230916_0207/010%20%20%D8%AF%D8%B9%D8%A7%D8%A1%20%D9%85%D8%A8%D9%83%D9%8A%20%D8%AC%D8%AF%D8%A7%D8%A7%D8%A7%D8%A7%D8%A7%D8%A7%20%D9%84%D9%84%D8%B4%D9%8A%D8%AE%20%D9%81%D8%A7%D8%B1%D8%B3%20%D8%B9%D8%A8%D8%A7%D8%AF.mp3"
        ),
        FaresAbbadAudioTrack(
            id = "fares_dua_munajah",
            titleAr = "مناجاة ودعاء للفقيدين",
            subtitleAr = RECITER_LABEL,
            url = "https://archive.org/download/20230916_20230916_0207/011%20%20%D9%85%D9%86%D8%A7%D8%AC%D8%A7%D8%A9%20-%20%D8%AF%D8%B9%D8%A7%D8%A1%20-%20%D9%81%D8%A7%D8%B1%D8%B3%20%D8%B9%D8%A8%D8%A7%D8%AF.mp3"
        ),
        FaresAbbadAudioTrack(
            id = "fares_dua_qonoot",
            titleAr = "دعاء القنوت الخاشع",
            subtitleAr = RECITER_LABEL,
            url = "https://archive.org/download/20230916_20230916_0207/007%20%20%D8%AF%D8%B9%D8%A7%D8%A1%20%D8%A7%D9%84%D9%82%D9%86%D9%88%D8%AA%20%D9%84%D9%84%D8%B4%D9%8A%D8%AE%20%D9%81%D8%A7%D8%B1%D8%B3%20%D8%B9%D8%A8%D8%A7%D8%AF%20-%2015%20%D8%B1%D9%85%D8%B6%D8%A7%D9%86%201433%20%D9%87%D9%80.mp3"
        ),
        FaresAbbadAudioTrack(
            id = "fares_dua_selected",
            titleAr = "أجمل الأدعية المختارة",
            subtitleAr = RECITER_LABEL,
            url = "https://archive.org/download/20230916_20230916_0207/008%20%20%D8%AF%D8%B9%D8%A7%D8%A1%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%AC%D9%85%D9%8A%D9%84%20%D8%AC%D8%AF%D8%A7%20%D8%AC%D8%AF%D8%A7%20%F0%9F%A4%B2%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%81%D8%A7%D8%B1%D8%B3%20%D8%B9%D8%A8%D8%A7%D8%AF%20%F0%9F%92%9C.mp3"
        )
    )
}
