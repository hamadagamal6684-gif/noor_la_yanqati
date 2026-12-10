package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.QuranAudioState
import com.example.audio.TtsPlaybackState
import com.example.data.local.DeceasedPersonEntity
import com.example.data.staticdata.DeceasedDuasData
import com.example.data.staticdata.FaresAbbadAudioCatalog
import com.example.data.staticdata.FaresAbbadAudioTrack
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.GoldLuminous

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeceasedDuasScreen(
    customPeople: List<DeceasedPersonEntity>,
    ttsState: TtsPlaybackState,
    audioState: QuranAudioState,
    onAddPerson: (String) -> Unit,
    onRemovePerson: (Long) -> Unit,
    onSpeakDua: (String, String) -> Unit,
    onPlayAllDuasTts: () -> Unit,
    onPlayFaresTrack: (FaresAbbadAudioTrack) -> Unit,
    onDownloadFaresTrack: (FaresAbbadAudioTrack) -> Unit,
    onDeleteFaresTrack: (String) -> Unit,
    onShareText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddPersonDialog by remember { mutableStateOf(false) }
    var selectedTrackId by remember { mutableStateOf(FaresAbbadAudioCatalog.deceasedDuaTracks.first().id) }
    val selectedTrack = FaresAbbadAudioCatalog.deceasedDuaTracks.firstOrNull { it.id == selectedTrackId }
        ?: FaresAbbadAudioCatalog.deceasedDuaTracks.first()

    val isTrackPlaying = audioState.activeTrackId == selectedTrack.id && audioState.isPlaying
    val isTrackBuffering = audioState.activeTrackId == selectedTrack.id && audioState.isBuffering
    val isTrackDownloaded = audioState.downloadedKeys.contains(selectedTrack.id)
    val trackDownloadProgress = audioState.downloadingSurahs[selectedTrack.id]

    val extraNames = customPeople.map { it.fullName }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Memorial Banner for Omar Ramadan & Amr El-Gohary
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(EmeraldMidnight, EmeraldDeep)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = GoldLuminous,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "أدعية للمتوفين",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "صدقة جارية عن روح عمر رمضان وعمرو الجوهري",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldLuminous,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "«إذا مات ابن آدم انقطع عمله إلا من ثلاث: صدقة جارية، أو علم ينتفع به، أو ولد صالح يدعو له»",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AmiriFontFamily, fontSize = 16.sp),
                                color = Color.White.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilledTonalButton(
                                    onClick = onPlayAllDuasTts,
                                    modifier = Modifier.testTag("duas_play_all_button")
                                ) {
                                    Icon(
                                        imageVector = if (ttsState.isQueuePlaying) Icons.Rounded.StopCircle else Icons.Rounded.RecordVoiceOver,
                                        contentDescription = null
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (ttsState.isQueuePlaying) "إيقاف القراءة" else "قراءة الأدعية بالأسماء")
                                }
                                OutlinedButton(
                                    onClick = { showAddPersonDialog = true },
                                    modifier = Modifier.testTag("duas_add_person_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = GoldLuminous)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("إضافة اسم", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // Sheikh Fares Abbad Deceased & Mercy Duas Audio Player
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "أدعية خاشعة بصوت الشيخ فارس عباد",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(FaresAbbadAudioCatalog.deceasedDuaTracks, key = { it.id }) { track ->
                                FilterChip(
                                    selected = track.id == selectedTrack.id,
                                    onClick = { selectedTrackId = track.id },
                                    label = { Text(track.titleAr) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onPlayFaresTrack(selectedTrack) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("duas_fares_play_button")
                            ) {
                                if (isTrackBuffering) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isTrackPlaying) Icons.Rounded.PauseCircle else Icons.Rounded.PlayCircle,
                                        contentDescription = null
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isTrackPlaying) "إيقاف مؤقت" else "استماع بصوت فارس عباد")
                            }

                            if (trackDownloadProgress != null) {
                                CircularProgressIndicator(
                                    progress = { trackDownloadProgress },
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(26.dp)
                                )
                            } else if (isTrackDownloaded) {
                                OutlinedButton(
                                    onClick = { onDeleteFaresTrack(selectedTrack.id) },
                                    modifier = Modifier.testTag("duas_fares_offline_ready")
                                ) {
                                    Icon(Icons.Rounded.CloudDone, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("محفوظ")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { onDownloadFaresTrack(selectedTrack) },
                                    modifier = Modifier.testTag("duas_fares_download_button")
                                ) {
                                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("حفظ")
                                }
                            }
                        }
                    }
                }
            }

            // Custom Deceased Loved Ones Chips
            if (customPeople.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "أسماء مضافة للدعاء لهم مع الفقيدين:",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                customPeople.forEach { person ->
                                    AssistChip(
                                        onClick = { },
                                        label = { Text(person.fullName) },
                                        trailingIcon = {
                                            IconButton(
                                                onClick = { onRemovePerson(person.id) },
                                                modifier = Modifier.size(20.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "إزالة الاسم",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Authentic Duas list
            items(DeceasedDuasData.duas, key = { it.id }) { dua ->
                val fullText = DeceasedDuasData.formatForNames(dua, extraNames)
                val isSpeaking = ttsState.activeItemId == dua.id

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dua.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            Row {
                                IconButton(
                                    onClick = { onSpeakDua(dua.id, fullText) },
                                    modifier = Modifier.testTag("dua_speak_${dua.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isSpeaking) Icons.Rounded.StopCircle else Icons.Rounded.VolumeUp,
                                        contentDescription = "استماع للدعاء",
                                        tint = if (isSpeaking) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = { onShareText(fullText) },
                                    modifier = Modifier.testTag("dua_share_${dua.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = "مشاركة الدعاء",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = fullText,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                lineHeight = 34.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = dua.source,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddPersonDialog) {
        var nameInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddPersonDialog = false },
            title = { Text("إضافة اسم متوفى للدعاء") },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("الاسم الكامل") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("duas_person_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddPerson(nameInput)
                        showAddPersonDialog = false
                    },
                    enabled = nameInput.isNotBlank()
                ) {
                    Text("إضافة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddPersonDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
