package com.example.model

data class Ayah(
    val numberInSurah: Int,
    val text: String,
    val juz: Int,
    val page: Int
)

data class Surah(
    val number: Int,
    val name: String,
    val englishName: String,
    val revelationType: String,
    val ayahs: List<Ayah>
) {
    val ayahCount: Int get() = ayahs.size
    val revelationTypeArabic: String
        get() = if (revelationType.equals("Meccan", ignoreCase = true)) "مكية" else "مدنية"
    val cleanDisplayName: String
        get() = name.removePrefix("سُورَةُ ").removePrefix("سورة ").trim()
}

data class Reciter(
    val id: String,
    val nameAr: String,
    val styleAr: String,
    val baseUrl: String
) {
    fun urlForSurah(surahNumber: Int): String {
        val padded = surahNumber.toString().padStart(3, '0')
        return "$baseUrl$padded.mp3"
    }
}

data class QuranSearchHit(
    val surah: Surah,
    val ayah: Ayah
)
