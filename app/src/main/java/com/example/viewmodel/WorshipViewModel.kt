package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.ArabicTtsManager
import com.example.audio.TtsPlaybackState
import com.example.data.local.DeceasedPersonDao
import com.example.data.local.DeceasedPersonEntity
import com.example.data.local.TasbihDao
import com.example.data.local.TasbihPresetEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserPrefsState
import com.example.data.staticdata.AdhkarData
import com.example.data.staticdata.DeceasedDuasData
import com.example.model.DhikrCategory
import com.example.model.DhikrItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WorshipViewModel(
    private val tasbihDao: TasbihDao,
    private val deceasedDao: DeceasedPersonDao,
    private val prefsRepo: UserPreferencesRepository,
    val ttsManager: ArabicTtsManager
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow(DhikrCategory.MORNING)
    val selectedCategory: StateFlow<DhikrCategory> = _selectedCategory.asStateFlow()

    // Map of DhikrItem.id -> remaining count
    private val _adhkarRemaining = MutableStateFlow(
        AdhkarData.allAdhkar.associate { it.id to it.targetCount }
    )
    val adhkarRemaining: StateFlow<Map<String, Int>> = _adhkarRemaining.asStateFlow()

    val tasbihPresets: StateFlow<List<TasbihPresetEntity>> = tasbihDao.observePresets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedPresetId = MutableStateFlow<Long?>(null)
    val selectedPresetId: StateFlow<Long?> = _selectedPresetId.asStateFlow()

    val deceasedPeople: StateFlow<List<DeceasedPersonEntity>> = deceasedDao.observePeople()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val prefs: StateFlow<UserPrefsState> = prefsRepo.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPrefsState())

    val ttsState: StateFlow<TtsPlaybackState> = ttsManager.state

    fun selectAdhkarCategory(category: DhikrCategory) {
        _selectedCategory.value = category
    }

    fun decrementDhikr(item: DhikrItem) {
        _adhkarRemaining.update { map ->
            val current = map[item.id] ?: item.targetCount
            if (current > 0) map + (item.id to (current - 1)) else map
        }
    }

    fun resetDhikr(item: DhikrItem) {
        _adhkarRemaining.update { map -> map + (item.id to item.targetCount) }
    }

    fun resetCategoryAdhkar(category: DhikrCategory) {
        val items = AdhkarData.byCategory(category)
        _adhkarRemaining.update { map ->
            val mutable = map.toMutableMap()
            items.forEach { mutable[it.id] = it.targetCount }
            mutable
        }
    }

    fun playAllAdhkarInCategory(category: DhikrCategory) {
        val pairs = AdhkarData.byCategory(category).map { it.id to "${it.title}. ${it.text}" }
        ttsManager.speakQueue(pairs)
    }

    fun selectTasbihPreset(id: Long) {
        _selectedPresetId.value = id
    }

    fun incrementTasbih(preset: TasbihPresetEntity) {
        viewModelScope.launch {
            val nextCount = preset.currentCount + 1
            tasbihDao.updatePreset(
                preset.copy(
                    currentCount = nextCount,
                    totalCount = preset.totalCount + 1
                )
            )
            prefsRepo.incrementTasbihLifetime(1L)
        }
    }

    fun resetTasbihCurrent(preset: TasbihPresetEntity) {
        viewModelScope.launch {
            tasbihDao.updatePreset(preset.copy(currentCount = 0))
        }
    }

    fun addCustomTasbih(phrase: String, target: Int) {
        val trimmed = phrase.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val newId = tasbihDao.insertPreset(
                TasbihPresetEntity(
                    phrase = trimmed,
                    targetCount = target.coerceAtLeast(1),
                    isDefault = false
                )
            )
            _selectedPresetId.value = newId
        }
    }

    fun deleteCustomTasbih(id: Long) {
        viewModelScope.launch {
            tasbihDao.deleteCustomPreset(id)
            if (_selectedPresetId.value == id) {
                _selectedPresetId.value = null
            }
        }
    }

    fun toggleHaptic(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.updateTasbihHaptic(enabled)
        }
    }

    fun addDeceasedPerson(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            deceasedDao.insertPerson(DeceasedPersonEntity(fullName = clean))
        }
    }

    fun removeDeceasedPerson(id: Long) {
        viewModelScope.launch {
            deceasedDao.deletePersonById(id)
        }
    }

    fun playAllDeceasedDuas() {
        val extraNames = deceasedPeople.value.map { it.fullName }
        val pairs = DeceasedDuasData.duas.map { dua ->
            dua.id to DeceasedDuasData.formatForNames(dua, extraNames)
        }
        ttsManager.speakQueue(pairs)
    }

    class Factory(
        private val tasbihDao: TasbihDao,
        private val deceasedDao: DeceasedPersonDao,
        private val prefsRepo: UserPreferencesRepository,
        private val ttsManager: ArabicTtsManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WorshipViewModel(tasbihDao, deceasedDao, prefsRepo, ttsManager) as T
        }
    }
}
