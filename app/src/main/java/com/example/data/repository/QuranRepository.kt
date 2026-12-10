package com.example.data.repository

import android.content.Context
import com.example.data.local.BookmarkDao
import com.example.data.local.BookmarkEntity
import com.example.model.Ayah
import com.example.model.QuranSearchHit
import com.example.model.Surah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray

class QuranRepository(
    private val context: Context,
    private val bookmarkDao: BookmarkDao
) {
    private val loadMutex = Mutex()
    @Volatile
    private var cachedSurahs: List<Surah>? = null

    val bookmarks: Flow<List<BookmarkEntity>> = bookmarkDao.observeBookmarks()

    suspend fun getAllSurahs(): List<Surah> {
        cachedSurahs?.let { return it }
        return loadMutex.withLock {
            cachedSurahs?.let { return@withLock it }
            withContext(Dispatchers.IO) {
                val jsonText = context.assets.open("quran_uthmani.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val root = JSONArray(jsonText)
                val list = ArrayList<Surah>(root.length())
                for (i in 0 until root.length()) {
                    val sObj = root.getJSONObject(i)
                    val ayahsArr = sObj.getJSONArray("ayahs")
                    val ayahs = ArrayList<Ayah>(ayahsArr.length())
                    for (j in 0 until ayahsArr.length()) {
                        val aObj = ayahsArr.getJSONObject(j)
                        ayahs.add(
                            Ayah(
                                numberInSurah = aObj.getInt("n"),
                                text = aObj.getString("t"),
                                juz = aObj.getInt("j"),
                                page = aObj.getInt("p")
                            )
                        )
                    }
                    list.add(
                        Surah(
                            number = sObj.getInt("n"),
                            name = sObj.getString("name"),
                            englishName = sObj.getString("en"),
                            revelationType = sObj.getString("type"),
                            ayahs = ayahs
                        )
                    )
                }
                cachedSurahs = list
                list
            }
        }
    }

    suspend fun getSurah(number: Int): Surah? {
        return getAllSurahs().firstOrNull { it.number == number }
    }

    suspend fun searchAyahs(query: String, limit: Int = 40): List<QuranSearchHit> {
        val cleanQuery = normalizeArabic(query)
        if (cleanQuery.length < 2) return emptyList()
        val surahs = getAllSurahs()
        return withContext(Dispatchers.Default) {
            val hits = mutableListOf<QuranSearchHit>()
            for (surah in surahs) {
                for (ayah in surah.ayahs) {
                    if (normalizeArabic(ayah.text).contains(cleanQuery)) {
                        hits.add(QuranSearchHit(surah, ayah))
                        if (hits.size >= limit) return@withContext hits
                    }
                }
            }
            hits
        }
    }

    suspend fun addBookmark(surah: Surah, ayah: Ayah) {
        bookmarkDao.insertBookmark(
            BookmarkEntity(
                id = "${surah.number}:${ayah.numberInSurah}",
                surahNumber = surah.number,
                surahName = surah.cleanDisplayName,
                ayahNumber = ayah.numberInSurah,
                ayahText = ayah.text
            )
        )
    }

    suspend fun removeBookmark(id: String) {
        bookmarkDao.deleteBookmarkById(id)
    }

    companion object {
        private val DIACRITICS_REGEX = Regex("[\u064B-\u065F\u0670\u06D6-\u06ED\u0640]")

        fun normalizeArabic(input: String): String {
            return input
                .replace(DIACRITICS_REGEX, "")
                .replace('أ', 'ا')
                .replace('إ', 'ا')
                .replace('آ', 'ا')
                .replace('ٱ', 'ا')
                .replace('ى', 'ي')
                .replace('ة', 'ه')
                .trim()
                .lowercase()
        }

        fun toArabicDigits(number: Int): String {
            val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
            return number.toString().map { ch ->
                if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
            }.joinToString("")
        }
    }
}
