package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.QuranAudioState
import com.example.data.local.BookmarkEntity
import com.example.data.repository.QuranRepository
import com.example.data.staticdata.RecitersData
import com.example.model.Reciter
import com.example.model.Surah
import com.example.ui.components.IslamicStarBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.viewmodel.QuranUiState
import com.example.viewmodel.SurahFilter

@Composable
fun QuranListScreen(
    uiState: QuranUiState,
    bookmarks: List<BookmarkEntity>,
    audioState: QuranAudioState,
    selectedReciter: Reciter,
    onSearchQueryChange: (String) -> Unit,
    onFilterChange: (SurahFilter) -> Unit,
    onSelectReciter: (Reciter) -> Unit,
    onOpenSurah: (Int) -> Unit,
    onPlaySurah: (Surah) -> Unit,
    onDownloadSurah: (Int) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    modifier: Modifier = Modifier
) {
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
                    text = "القرآن الكريم",
                    style = MaterialTheme.typography.headlineMedium
                )

                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("ابحث عن سورة أو آية...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "مسح البحث")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_search_input")
                )

                // Reciter selector
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RecitersData.reciters, key = { it.id }) { reciter ->
                        FilterChip(
                            selected = reciter.id == selectedReciter.id,
                            onClick = { onSelectReciter(reciter) },
                            label = { Text(reciter.nameAr.removePrefix("الشيخ ")) }
                        )
                    }
                }

                // Filter chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SurahFilter.entries) { filter ->
                        FilterChip(
                            selected = uiState.selectedFilter == filter,
                            onClick = { onFilterChange(filter) },
                            label = { Text(filter.titleAr) }
                        )
                    }
                }
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.selectedFilter == SurahFilter.BOOKMARKS) {
                if (bookmarks.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "لا توجد آيات محفوظة بعد",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "اضغط على أي آية أثناء القراءة لحفظها هنا والعودة إليها سريعًا.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 110.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(bookmarks, key = { it.id }) { bm ->
                            Card(
                                onClick = { onOpenSurah(bm.surahNumber) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "سورة ${bm.surahName} — الآية ${QuranRepository.toArabicDigits(bm.ayahNumber)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        IconButton(onClick = { onRemoveBookmark(bm.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "حذف من المحفوظات"
                                            )
                                        }
                                    }
                                    Text(
                                        text = bm.ayahText,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 19.sp,
                                            lineHeight = 32.sp
                                        ),
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (uiState.ayahSearchHits.isNotEmpty()) {
                        item {
                            Text(
                                text = "نتائج البحث في الآيات (${QuranRepository.toArabicDigits(uiState.ayahSearchHits.size)})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                        items(uiState.ayahSearchHits, key = { "${it.surah.number}:${it.ayah.numberInSurah}" }) { hit ->
                            Card(
                                onClick = { onOpenSurah(hit.surah.number) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "سورة ${hit.surah.cleanDisplayName} • آية ${QuranRepository.toArabicDigits(hit.ayah.numberInSurah)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = hit.ayah.text,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 18.sp,
                                            lineHeight = 30.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    items(uiState.filteredSurahs, key = { it.number }) { surah ->
                        val key = "${selectedReciter.id}_${surah.number}"
                        val isDownloaded = audioState.downloadedKeys.contains(key)
                        val downloadProgress = audioState.downloadingSurahs[key]
                        val isCurrentlyPlaying = audioState.surahNumber == surah.number &&
                            audioState.reciter.id == selectedReciter.id &&
                            audioState.isPlaying

                        Card(
                            onClick = { onOpenSurah(surah.number) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("surah_card_${surah.number}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IslamicStarBadge(number = surah.number)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = surah.name,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "${surah.revelationTypeArabic} • ${QuranRepository.toArabicDigits(surah.ayahCount)} آية",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (isDownloaded) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    text = "دون إنترنت",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (downloadProgress != null) {
                                    CircularProgressIndicator(
                                        progress = { downloadProgress },
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(28.dp)
                                    )
                                } else if (!isDownloaded) {
                                    IconButton(
                                        onClick = { onDownloadSurah(surah.number) },
                                        modifier = Modifier.testTag("download_surah_${surah.number}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CloudDownload,
                                            contentDescription = "تحميل السورة للاستماع دون إنترنت",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "محملة محليًا",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(end = 4.dp).size(20.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { onPlaySurah(surah) },
                                    modifier = Modifier.testTag("play_surah_${surah.number}")
                                ) {
                                    Icon(
                                        imageVector = if (isCurrentlyPlaying) {
                                            Icons.Rounded.PauseCircle
                                        } else {
                                            Icons.Rounded.PlayCircle
                                        },
                                        contentDescription = "تشغيل السورة",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
