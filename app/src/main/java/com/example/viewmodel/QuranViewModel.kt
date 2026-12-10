package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.QuranAudioManager
import com.example.audio.QuranAudioState
import com.example.data.local.BookmarkEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserPrefsState
import com.example.data.repository.QuranRepository
import com.example.data.staticdata.RecitersData
import com.example.model.Ayah
import com.example.model.QuranSearchHit
import com.example.model.Reciter
import com.example.model.Surah
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SurahFilter(val titleAr: String) {
    ALL("الكل (١١٤)"),
    MECCAN("مكية"),
    MEDINAN("مدنية"),
    BOOKMARKS("المحفوظات")
}

data class QuranUiState(
    val isLoading: Boolean = true,
    val allSurahs: List<Surah> = emptyList(),
    val filteredSurahs: List<Surah> = emptyList(),
    val searchQuery: String = "",
    val ayahSearchHits: List<QuranSearchHit> = emptyList(),
    val selectedFilter: SurahFilter = SurahFilter.ALL,
    val activeSurah: Surah? = null
)

class QuranViewModel(
    private val quranRepo: QuranRepository,
    private val prefsRepo: UserPreferencesRepository,
    val audioManager: QuranAudioManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuranUiState())
    val uiState: StateFlow<QuranUiState> = _uiState.asStateFlow()

    val prefs: StateFlow<UserPrefsState> = prefsRepo.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPrefsState())

    val bookmarks: StateFlow<List<BookmarkEntity>> = quranRepo.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audioState: StateFlow<QuranAudioState> = audioManager.state

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            val surahs = quranRepo.getAllSurahs()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    allSurahs = surahs,
                    filteredSurahs = surahs
                )
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilters()

        searchJob?.cancel()
        if (QuranRepository.normalizeArabic(query).length >= 2) {
            searchJob = viewModelScope.launch {
                delay(220)
                val hits = quranRepo.searchAyahs(query)
                _uiState.update { it.copy(ayahSearchHits = hits) }
            }
        } else {
            _uiState.update { it.copy(ayahSearchHits = emptyList()) }
        }
    }

    fun onFilterChange(filter: SurahFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
        applyFilters()
    }

    private fun applyFilters() {
        val state = _uiState.value
        val normQuery = QuranRepository.normalizeArabic(state.searchQuery)
        val filtered = state.allSurahs.filter { surah ->
            val matchesFilter = when (state.selectedFilter) {
                SurahFilter.ALL -> true
                SurahFilter.MECCAN -> surah.revelationType.equals("Meccan", ignoreCase = true)
                SurahFilter.MEDINAN -> surah.revelationType.equals("Medinan", ignoreCase = true)
                SurahFilter.BOOKMARKS -> true
            }
            val matchesQuery = if (normQuery.isEmpty()) {
                true
            } else {
                QuranRepository.normalizeArabic(surah.name).contains(normQuery) ||
                    surah.englishName.contains(state.searchQuery.trim(), ignoreCase = true) ||
                    surah.number.toString() == state.searchQuery.trim()
            }
            matchesFilter && matchesQuery
        }
        _uiState.update { it.copy(filteredSurahs = filtered) }
    }

    fun openSurah(surahNumber: Int) {
        viewModelScope.launch {
            val surah = quranRepo.getSurah(surahNumber)
            _uiState.update { it.copy(activeSurah = surah) }
        }
    }

    fun saveLastRead(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            prefsRepo.updateLastRead(surahNumber, ayahNumber)
        }
    }

    fun changeFontSize(delta: Float) {
        viewModelScope.launch {
            prefsRepo.updateQuranFontSize(prefs.value.quranFontSizeSp + delta)
        }
    }

    fun selectReciter(reciter: Reciter) {
        viewModelScope.launch {
            prefsRepo.updateReciter(reciter.id)
        }
    }

    fun currentReciter(): Reciter {
        val id = prefs.value.selectedReciterId
        return RecitersData.reciters.firstOrNull { it.id == id } ?: RecitersData.defaultReciter
    }

    fun playSurah(surah: Surah) {
        audioManager.playSurah(surah.number, surah.cleanDisplayName, currentReciter())
    }

    fun downloadSurah(surahNumber: Int) {
        audioManager.downloadSurah(surahNumber, currentReciter())
    }

    fun removeDownloadedSurah(surahNumber: Int) {
        audioManager.deleteDownloadedSurah(surahNumber, currentReciter())
    }

    fun toggleBookmark(surah: Surah, ayah: Ayah) {
        viewModelScope.launch {
            val key = "${surah.number}:${ayah.numberInSurah}"
            val exists = bookmarks.value.any { it.id == key }
            if (exists) {
                quranRepo.removeBookmark(key)
            } else {
                quranRepo.addBookmark(surah, ayah)
            }
        }
    }

    fun removeBookmarkById(id: String) {
        viewModelScope.launch {
            quranRepo.removeBookmark(id)
        }
    }

    class Factory(
        private val quranRepo: QuranRepository,
        private val prefsRepo: UserPreferencesRepository,
        private val audioManager: QuranAudioManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return QuranViewModel(quranRepo, prefsRepo, audioManager) as T
        }
    }
}
