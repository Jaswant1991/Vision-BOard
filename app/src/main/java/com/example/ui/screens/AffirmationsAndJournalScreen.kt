package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.ExportUtils
import com.example.core.FormatUtils
import com.example.model.AffirmationItem
import com.example.model.GratitudeEntry
import com.example.ui.components.EmptyStateBanner
import com.example.ui.theme.*

@Composable
fun AffirmationsAndJournalScreen(
    isHindi: Boolean,
    activeYear: Int = FormatUtils.currentYear(),
    initialTab: Int = 0,
    affirmations: List<AffirmationItem>,
    journals: List<GratitudeEntry>,
    onSaveAffirmation: (AffirmationItem) -> Unit,
    onDeleteAffirmation: (String) -> Unit,
    onSaveJournal: (GratitudeEntry) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("affirmations_journal_screen")
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(if (isHindi) "Affirmations (${affirmations.size})" else "Affirmations (${affirmations.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(if (isHindi) "आभार डायरी (${journals.size})" else "Gratitude Journal (${journals.size})") }
            )
        }

        if (selectedTab == 0) {
            AffirmationsTab(
                isHindi = isHindi,
                activeYear = activeYear,
                affirmations = affirmations,
                onSaveAffirmation = onSaveAffirmation,
                onDeleteAffirmation = onDeleteAffirmation,
                onShowMessage = onShowMessage
            )
        } else {
            GratitudeJournalTab(
                isHindi = isHindi,
                activeYear = activeYear,
                journals = journals,
                onSaveJournal = onSaveJournal
            )
        }
    }
}

@Composable
private fun AffirmationsTab(
    isHindi: Boolean,
    activeYear: Int,
    affirmations: List<AffirmationItem>,
    onSaveAffirmation: (AffirmationItem) -> Unit,
    onDeleteAffirmation: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var showOnlyFavorites by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<AffirmationItem?>(null) }
    var randomSpotlightIndex by remember { mutableIntStateOf(0) }

    val list = remember(affirmations, showOnlyFavorites) {
        if (showOnlyFavorites) affirmations.filter { it.favorite } else affirmations
    }
    val spotlight = affirmations.getOrNull(randomSpotlightIndex % affirmations.size.coerceAtLeast(1))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (spotlight != null) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepNavy, contentColor = SoftWhite)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("✨ DAILY SPOTLIGHT AFFIRMATION", style = MaterialTheme.typography.labelSmall, color = LuxuryGoldBright)
                        Text("“${spotlight.text}”", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { randomSpotlightIndex++ },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = LuxuryGoldBright)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isHindi) "अगली बदलें" else "Next Random")
                            }
                            Button(
                                onClick = {
                                    ExportUtils.exportAffirmationWallpaperPng(context, spotlight.text, spotlight.category, year = activeYear)
                                        .onFailure { onShowMessage(it.localizedMessage ?: "Wallpaper failed") }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = DeepNavy)
                            ) {
                                Icon(Icons.Default.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Wallpaper PNG")
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = showOnlyFavorites,
                    onClick = { showOnlyFavorites = !showOnlyFavorites },
                    label = { Text(if (isHindi) "पसंदीदा" else "Favorites Only") }
                )
                Button(onClick = { editing = AffirmationItem(language = if (isHindi) "hi" else "en") }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isHindi) "नया जोड़ें" else "Add Custom")
                }
            }
        }

        items(list, key = { it.id }) { item ->
            Card(shape = RoundedCornerShape(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.text, style = MaterialTheme.typography.bodyLarge)
                        Text("${item.category} • ${item.language.uppercase()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { onSaveAffirmation(item.copy(favorite = !item.favorite)) }) {
                        Icon(
                            imageVector = if (item.favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (item.favorite) CoralRed else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { editing = item }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit affirmation", modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = { onDeleteAffirmation(item.id) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete affirmation", tint = CoralRed, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }

    if (editing != null) {
        var text by remember { mutableStateOf(editing!!.text) }
        var category by remember { mutableStateOf(editing!!.category) }
        var lang by remember { mutableStateOf(editing!!.language) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("Affirmation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Affirmation *") }, minLines = 2)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = lang == "en", onClick = { lang = "en" }, label = { Text("English") })
                        FilterChip(selected = lang == "hi", onClick = { lang = "hi" }, label = { Text("हिन्दी") })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (text.isNotBlank()) {
                            onSaveAffirmation(editing!!.copy(text = text.trim(), category = category.trim().ifBlank { "Discipline" }, language = lang))
                            editing = null
                        }
                    },
                    enabled = text.isNotBlank()
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun GratitudeJournalTab(
    isHindi: Boolean,
    activeYear: Int,
    journals: List<GratitudeEntry>,
    onSaveJournal: (GratitudeEntry) -> Unit
) {
    val todayKey = FormatUtils.todayDateKey()
    val todayEntry = journals.firstOrNull { it.dateKey == todayKey } ?: GratitudeEntry(dateKey = todayKey)

    var g1 by remember(todayEntry) { mutableStateOf(todayEntry.gratitude1) }
    var g2 by remember(todayEntry) { mutableStateOf(todayEntry.gratitude2) }
    var g3 by remember(todayEntry) { mutableStateOf(todayEntry.gratitude3) }
    var goodDone by remember(todayEntry) { mutableStateOf(todayEntry.goodDoneToday) }
    var learned by remember(todayEntry) { mutableStateOf(todayEntry.learnedToday) }
    var biggestWin by remember(todayEntry) { mutableStateOf(todayEntry.biggestWin) }
    var betterTomorrow by remember(todayEntry) { mutableStateOf(todayEntry.betterTomorrow) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredHistory = remember(journals, searchQuery) {
        if (searchQuery.isBlank()) journals
        else journals.filter {
            listOf(it.dateKey, it.gratitude1, it.gratitude2, it.gratitude3, it.biggestWin, it.learnedToday)
                .any { field -> field.contains(searchQuery, ignoreCase = true) }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (isHindi) "🙏 आज का आभार (${FormatUtils.todayDisplayDate()})" else "🙏 Today's Gratitude Journal (${FormatUtils.todayDisplayDate()})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedTextField(value = g1, onValueChange = { g1 = it }, label = { Text(if (isHindi) "1. आज मैं किस चीज के लिए आभारी हूं?" else "1. Grateful for...") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = g2, onValueChange = { g2 = it }, label = { Text(if (isHindi) "2. दूसरी आभार बात" else "2. Second gratitude") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = g3, onValueChange = { g3 = it }, label = { Text(if (isHindi) "3. तीसरी आभार बात" else "3. Third gratitude") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = goodDone, onValueChange = { goodDone = it }, label = { Text(if (isHindi) "आज मैंने क्या अच्छा किया?" else "What good did I do today?") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = learned, onValueChange = { learned = it }, label = { Text(if (isHindi) "आज मैंने क्या सीखा?" else "What did I learn today?") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = biggestWin, onValueChange = { biggestWin = it }, label = { Text(if (isHindi) "आज मेरी सबसे बड़ी उपलब्धि" else "Today's biggest win") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = betterTomorrow, onValueChange = { betterTomorrow = it }, label = { Text(if (isHindi) "कल मैं क्या बेहतर करूंगा?" else "What will I improve tomorrow?") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onSaveJournal(
                                todayEntry.copy(
                                    dateKey = todayKey,
                                    gratitude1 = g1,
                                    gratitude2 = g2,
                                    gratitude3 = g3,
                                    goodDoneToday = goodDone,
                                    learnedToday = learned,
                                    biggestWin = biggestWin,
                                    betterTomorrow = betterTomorrow
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (isHindi) "डायरी सहेजें" else "Save Journal Entry")
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text(if (isHindi) "पुरानी डायरी खोजें..." else "Search past journal entries...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (filteredHistory.isEmpty()) {
            item {
                EmptyStateBanner(
                    icon = Icons.Default.MenuBook,
                    title = "No Journal Entries Found",
                    description = "Save today's gratitude reflection to start building your $activeYear archive."
                )
            }
        } else {
            items(filteredHistory, key = { it.dateKey }) { entry ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(entry.dateKey, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        if (entry.gratitude1.isNotBlank()) Text("• ${entry.gratitude1}", style = MaterialTheme.typography.bodySmall)
                        if (entry.biggestWin.isNotBlank()) Text("🏆 Win: ${entry.biggestWin}", style = MaterialTheme.typography.bodySmall)
                        if (entry.learnedToday.isNotBlank()) Text("💡 Learned: ${entry.learnedToday}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
