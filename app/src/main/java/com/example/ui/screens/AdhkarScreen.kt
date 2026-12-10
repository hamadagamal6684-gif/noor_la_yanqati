package com.example.ui.screens

import android.app.TimePickerDialog
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.QuranAudioState
import com.example.audio.TtsPlaybackState
import com.example.data.local.UserPrefsState
import com.example.data.repository.QuranRepository
import com.example.data.staticdata.AdhkarData
import com.example.data.staticdata.FaresAbbadAudioCatalog
import com.example.data.staticdata.FaresAbbadAudioTrack
import com.example.model.DhikrCategory
import com.example.model.DhikrItem
import com.example.ui.theme.AmiriFontFamily

@Composable
fun AdhkarScreen(
    selectedCategory: DhikrCategory,
    remainingMap: Map<String, Int>,
    ttsState: TtsPlaybackState,
    audioState: QuranAudioState,
    prefs: UserPrefsState,
    onSelectCategory: (DhikrCategory) -> Unit,
    onDecrementDhikr: (DhikrItem) -> Unit,
    onResetDhikr: (DhikrItem) -> Unit,
    onResetCategory: (DhikrCategory) -> Unit,
    onSpeakSingle: (DhikrItem) -> Unit,
    onPlayAllCategoryTts: (DhikrCategory) -> Unit,
    onPlayFaresTrack: (FaresAbbadAudioTrack) -> Unit,
    onDownloadFaresTrack: (FaresAbbadAudioTrack) -> Unit,
    onDeleteFaresTrack: (String) -> Unit,
    onSetMorningReminder: (Boolean, Int?, Int?) -> Unit,
    onSetEveningReminder: (Boolean, Int?, Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val items = AdhkarData.byCategory(selectedCategory)
    val completedCount = items.count { (remainingMap[it.id] ?: it.targetCount) == 0 }
    val progress = if (items.isEmpty()) 0f else completedCount.toFloat() / items.size.toFloat()

    val faresTrack = FaresAbbadAudioCatalog.adhkarTracks[selectedCategory]
    val isFaresPlaying = faresTrack != null &&
        audioState.activeTrackId == faresTrack.id &&
        audioState.isPlaying
    val isFaresBuffering = faresTrack != null &&
        audioState.activeTrackId == faresTrack.id &&
        audioState.isBuffering
    val isFaresDownloaded = faresTrack != null && audioState.downloadedKeys.contains(faresTrack.id)
    val faresDownloadProgress = faresTrack?.let { audioState.downloadingSurahs[it.id] }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "الأذكار اليومية",
                    style = MaterialTheme.typography.headlineMedium
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DhikrCategory.entries) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { onSelectCategory(category) },
                            label = { Text(category.titleAr) },
                            modifier = Modifier.testTag("adhkar_tab_${category.name}")
                        )
                    }
                }

                // Category Summary + Sheikh Fares Abbad Audio Player Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedCategory.titleAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "${selectedCategory.subtitleAr} • المنجز ${QuranRepository.toArabicDigits(completedCount)} من ${QuranRepository.toArabicDigits(items.size)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                                )
                            }
                            IconButton(
                                onClick = { onResetCategory(selectedCategory) },
                                modifier = Modifier.testTag("adhkar_reset_all")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "إعادة تعيين الكل",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        if (faresTrack != null) {
                            Text(
                                text = "${faresTrack.titleAr} — ${faresTrack.subtitleAr}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { onPlayFaresTrack(faresTrack) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("adhkar_fares_play_button")
                                ) {
                                    if (isFaresBuffering) {
                                        CircularProgressIndicator(
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isFaresPlaying) Icons.Rounded.PauseCircle else Icons.Rounded.PlayCircle,
                                            contentDescription = null
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isFaresPlaying) "إيقاف مؤقت" else "تشغيل بصوت فارس عباد")
                                }

                                if (faresDownloadProgress != null) {
                                    CircularProgressIndicator(
                                        progress = { faresDownloadProgress },
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(26.dp)
                                    )
                                } else if (isFaresDownloaded) {
                                    OutlinedButton(
                                        onClick = { onDeleteFaresTrack(faresTrack.id) },
                                        modifier = Modifier.testTag("adhkar_fares_offline_ready")
                                    ) {
                                        Icon(Icons.Rounded.CloudDone, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("محفوظ")
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { onDownloadFaresTrack(faresTrack) },
                                        modifier = Modifier.testTag("adhkar_fares_download_button")
                                    ) {
                                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("حفظ")
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            FilledTonalButton(
                                onClick = { onPlayAllCategoryTts(selectedCategory) },
                                modifier = Modifier.testTag("adhkar_play_all_button")
                            ) {
                                Icon(
                                    imageVector = if (ttsState.isQueuePlaying) Icons.Rounded.StopCircle else Icons.Rounded.RecordVoiceOver,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (ttsState.isQueuePlaying) "إيقاف القراءة النصية" else "قراءة نصية متسلسلة دون نت")
                            }
                        }

                        if (selectedCategory == DhikrCategory.MORNING || selectedCategory == DhikrCategory.EVENING) {
                            val isMorning = selectedCategory == DhikrCategory.MORNING
                            val enabled = if (isMorning) prefs.morningAdhkarReminderEnabled else prefs.eveningAdhkarReminderEnabled
                            val hour = if (isMorning) prefs.morningAdhkarHour else prefs.eveningAdhkarHour
                            val minute = if (isMorning) prefs.morningAdhkarMinute else prefs.eveningAdhkarMinute

                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilterChip(
                                    selected = enabled,
                                    onClick = {
                                        if (isMorning) {
                                            onSetMorningReminder(!enabled, null, null)
                                        } else {
                                            onSetEveningReminder(!enabled, null, null)
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Alarm, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    label = {
                                        Text(
                                            if (enabled) {
                                                "التذكير اليومي: ${formatArabicHourMinute(hour, minute)}"
                                            } else {
                                                "تفعيل التذكير اليومي"
                                            }
                                        )
                                    },
                                    modifier = Modifier.testTag("adhkar_daily_reminder_chip")
                                )
                                if (enabled) {
                                    OutlinedButton(
                                        onClick = {
                                            TimePickerDialog(
                                                context,
                                                { _, h, m ->
                                                    if (isMorning) {
                                                        onSetMorningReminder(true, h, m)
                                                    } else {
                                                        onSetEveningReminder(true, h, m)
                                                    }
                                                },
                                                hour,
                                                minute,
                                                false
                                            ).show()
                                        }
                                    ) {
                                        Text("تغيير الوقت")
                                    }
                                }
                            }
                        }

                        ttsState.statusMessage?.let { msg ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    val remaining = remainingMap[item.id] ?: item.targetCount
                    val isDone = remaining == 0
                    val isSpeaking = ttsState.activeItemId == item.id
                    val cardColor by animateColorAsState(
                        targetValue = if (isDone) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        label = "dhikrCardBg"
                    )

                    Card(
                        onClick = {
                            if (!isDone) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDecrementDhikr(item)
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = cardColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isDone) 0.dp else 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dhikr_card_${item.id}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onSpeakSingle(item) },
                                        modifier = Modifier.testTag("dhikr_speak_${item.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (isSpeaking) Icons.Rounded.StopCircle else Icons.Rounded.VolumeUp,
                                            contentDescription = "استماع للذكر",
                                            tint = if (isSpeaking) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (isDone) {
                                        IconButton(onClick = { onResetDhikr(item) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = "إعادة",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = item.text,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    lineHeight = 34.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = item.virtue,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "التكرار: ${QuranRepository.toArabicDigits(item.targetCount)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }

                                if (isDone) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "تم بحمد الله",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onDecrementDhikr(item)
                                        },
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text("المتبقي: ${QuranRepository.toArabicDigits(remaining)}")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
