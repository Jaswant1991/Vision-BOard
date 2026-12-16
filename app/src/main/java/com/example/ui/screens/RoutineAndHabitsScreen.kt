package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.FormatUtils
import com.example.model.DailyRoutine
import com.example.model.HabitItem
import com.example.ui.components.EmptyStateBanner
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@Composable
fun RoutineAndHabitsScreen(
    isHindi: Boolean,
    initialTab: Int = 0,
    routines: List<DailyRoutine>,
    habits: List<HabitItem>,
    onSaveRoutine: (DailyRoutine) -> Unit,
    onToggleHabitDate: (HabitItem, String) -> Unit,
    onSaveHabit: (HabitItem) -> Unit,
    onDeleteHabit: (String) -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("routine_habits_screen")
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(if (isHindi) "दैनिक आदतें (${habits.size})" else "Habit Tracker (${habits.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(if (isHindi) "विज़ुअलाइज़ेशन रूटीन" else "Daily Routine") }
            )
        }

        if (selectedTab == 0) {
            HabitTrackerTab(
                isHindi = isHindi,
                habits = habits,
                onToggleHabitDate = onToggleHabitDate,
                onSaveHabit = onSaveHabit,
                onDeleteHabit = onDeleteHabit
            )
        } else {
            DailyRoutineTab(
                isHindi = isHindi,
                routines = routines,
                onSaveRoutine = onSaveRoutine
            )
        }
    }
}

@Composable
private fun HabitTrackerTab(
    isHindi: Boolean,
    habits: List<HabitItem>,
    onToggleHabitDate: (HabitItem, String) -> Unit,
    onSaveHabit: (HabitItem) -> Unit,
    onDeleteHabit: (String) -> Unit
) {
    val todayKey = FormatUtils.todayDateKey()
    var showAddDialog by remember { mutableStateOf(false) }

    val ist = TimeZone.getTimeZone("Asia/Kolkata")
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = ist }
    val cal = Calendar.getInstance(ist)
    val currentDayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val monthDateKeys = (1..daysInMonth).map { day ->
        val c = Calendar.getInstance(ist).apply { set(Calendar.DAY_OF_MONTH, day) }
        day to sdf.format(c.time)
    }

    val activeHabits = habits.filter { it.active }
    val completedToday = activeHabits.count { it.completedDates.contains(todayKey) }
    val todayPct = if (activeHabits.isEmpty()) 0 else (completedToday * 100) / activeHabits.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DeepNavy, contentColor = SoftWhite)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(if (isHindi) "आज की अनुशासन प्रगति" else "Today's Habit Completion", style = MaterialTheme.typography.titleMedium, color = LuxuryGoldBright)
                        Text("$completedToday / ${activeHabits.size} ${if (isHindi) "आदतें पूर्ण" else "habits completed"}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
                    }
                    Text("$todayPct%", style = MaterialTheme.typography.headlineLarge, color = EmeraldBright)
                }
            }
        }

        item {
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("add_habit_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isHindi) "+ नई आदत जोड़ें" else "+ Create Custom Habit")
            }
        }

        item {
            // Monthly Heatmap Legend (Green = completed, Red = missed, Grey = future)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(if (isHindi) "मासिक अनुशासन हीटमैप" else "Monthly Discipline Calendar", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        HeatmapLegendItem(EmeraldBright, if (isHindi) "पूर्ण" else "Completed")
                        HeatmapLegendItem(CoralRed, if (isHindi) "छूटा" else "Missed")
                        HeatmapLegendItem(Color.Gray.copy(alpha = 0.4f), if (isHindi) "आगामी" else "Future")
                    }
                    monthDateKeys.chunked(7).forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            week.forEach { (dayNum, dateKey) ->
                                val anyCompleted = activeHabits.any { it.completedDates.contains(dateKey) }
                                val cellColor = when {
                                    dayNum > currentDayOfMonth -> Color.Gray.copy(alpha = 0.25f)
                                    anyCompleted -> EmeraldBright
                                    else -> CoralRed.copy(alpha = 0.75f)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(cellColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "$dayNum",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (dayNum > currentDayOfMonth) MaterialTheme.colorScheme.onSurface else Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }

        if (habits.isEmpty()) {
            item {
                EmptyStateBanner(
                    icon = Icons.Default.LocalFireDepartment,
                    title = "No Habits Configured",
                    description = "Add daily discipline habits to track streaks."
                )
            }
        } else {
            items(habits, key = { it.id }) { habit ->
                val doneToday = habit.completedDates.contains(todayKey)
                val (currentStreak, longestStreak) = FormatUtils.computeHabitStreak(habit.completedDates)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleHabitDate(habit, todayKey) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = doneToday,
                            onCheckedChange = { onToggleHabitDate(habit, todayKey) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(habit.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${habit.category} • Streak: ${currentStreak}d (Best: ${longestStreak}d) • Total: ${habit.completedDates.size}d",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteHabit(habit.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete habit", tint = CoralRed, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Discipline") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Create Habit") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Habit Name *") }, singleLine = true)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSaveHabit(HabitItem(name = name.trim(), category = category.trim().ifBlank { "Discipline" }))
                            showAddDialog = false
                        }
                    },
                    enabled = name.isNotBlank()
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun HeatmapLegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun DailyRoutineTab(
    isHindi: Boolean,
    routines: List<DailyRoutine>,
    onSaveRoutine: (DailyRoutine) -> Unit
) {
    val todayKey = FormatUtils.todayDateKey()
    val todayRoutine = routines.firstOrNull { it.dateKey == todayKey } ?: DailyRoutine(dateKey = todayKey)

    var morningVision by remember(todayRoutine) { mutableStateOf(todayRoutine.morningVisionViewed) }
    var manifestoRead by remember(todayRoutine) { mutableStateOf(todayRoutine.manifestoRead) }
    var affirmationsRead by remember(todayRoutine) { mutableStateOf(todayRoutine.affirmationsRead) }
    var gratitudePracticed by remember(todayRoutine) { mutableStateOf(todayRoutine.gratitudePracticed) }
    var actionCommitted by remember(todayRoutine) { mutableStateOf(todayRoutine.actionCommitted) }
    var topPriorities by remember(todayRoutine) { mutableStateOf(todayRoutine.topPriorities) }
    var eveningReviewed by remember(todayRoutine) { mutableStateOf(todayRoutine.eveningReviewed) }
    var lessonsLearned by remember(todayRoutine) { mutableStateOf(todayRoutine.lessonsLearned) }
    var tomorrowPlan by remember(todayRoutine) { mutableStateOf(todayRoutine.tomorrowPlan) }

    val checks = listOf(morningVision, manifestoRead, affirmationsRead, gratitudePracticed, actionCommitted, eveningReviewed)
    val pct = (checks.count { it } * 100) / checks.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(if (isHindi) "आज का रूटीन (${FormatUtils.todayDisplayDate()})" else "Today's Routine (${FormatUtils.todayDisplayDate()})", style = MaterialTheme.typography.titleMedium)
                        Text("${routines.size} ${if (isHindi) "दिन लॉग किए गए" else "days logged"}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("$pct%", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(if (isHindi) "☀️ मॉर्निंग विज़ुअलाइज़ेशन रूटीन" else "☀️ Morning Visualization Routine", style = MaterialTheme.typography.titleMedium)
                    RoutineCheckRow(if (isHindi) "Vision Board देखा" else "View My Vision Board", morningVision) { morningVision = it }
                    RoutineCheckRow(if (isHindi) "Personal Manifesto पढ़ा" else "Read My Personal Manifesto", manifestoRead) { manifestoRead = it }
                    RoutineCheckRow(if (isHindi) "Daily Affirmations पढ़ीं" else "Read Daily Affirmations", affirmationsRead) { affirmationsRead = it }
                    RoutineCheckRow(if (isHindi) "Gratitude का अभ्यास किया" else "Practice Gratitude", gratitudePracticed) { gratitudePracticed = it }
                    RoutineCheckRow(if (isHindi) "आज के कार्यों का संकल्प लिया" else "Commit to Today's Actions", actionCommitted) { actionCommitted = it }
                    OutlinedTextField(
                        value = topPriorities,
                        onValueChange = { topPriorities = it },
                        label = { Text(if (isHindi) "आज की Top 3 Priorities" else "Today's Top 3 Priorities") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (isHindi) "🌙 इवनिंग रिव्यू रूटीन" else "🌙 Evening Reflection Routine", style = MaterialTheme.typography.titleMedium)
                    RoutineCheckRow(if (isHindi) "आज की उपलब्धियां और कार्य समीक्षा" else "Review Today's Achievements & Actions", eveningReviewed) { eveningReviewed = it }
                    OutlinedTextField(
                        value = lessonsLearned,
                        onValueChange = { lessonsLearned = it },
                        label = { Text(if (isHindi) "आज क्या सीखा?" else "Lessons Learned Today") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tomorrowPlan,
                        onValueChange = { tomorrowPlan = it },
                        label = { Text(if (isHindi) "कल की योजना" else "Plan for Tomorrow") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    onSaveRoutine(
                        todayRoutine.copy(
                            dateKey = todayKey,
                            morningVisionViewed = morningVision,
                            manifestoRead = manifestoRead,
                            affirmationsRead = affirmationsRead,
                            gratitudePracticed = gratitudePracticed,
                            actionCommitted = actionCommitted,
                            topPriorities = topPriorities,
                            eveningReviewed = eveningReviewed,
                            lessonsLearned = lessonsLearned,
                            tomorrowPlan = tomorrowPlan
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("save_routine_btn")
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isHindi) "दैनिक रूटीन सहेजें" else "Save Today's Routine")
            }
        }
    }
}

@Composable
private fun RoutineCheckRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}
