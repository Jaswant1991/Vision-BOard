package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.ExportUtils
import com.example.core.FormatUtils
import com.example.model.*

@Composable
fun LearningCenterScreen(isHindi: Boolean) {
    var expandedChapter by remember { mutableIntStateOf(1) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("learning_center_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                if (isHindi) "विज़न बोर्ड लर्निंग सेंटर (14 अध्याय)" else "Vision Board Learning Center",
                style = MaterialTheme.typography.headlineLarge
            )
            Text(
                if (isHindi) "वैज्ञानिक और कार्य-आधारित मार्गदर्शिका" else "14-Chapter Interactive eBook — Scientifically Grounded & Action-Oriented",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(LearningContent.chapters, key = { it.number }) { ch ->
            val isOpen = expandedChapter == ch.number
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedChapter = if (isOpen) -1 else ch.number }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isHindi) ch.titleHi else ch.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (isOpen) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Toggle chapter"
                        )
                    }
                    AnimatedVisibility(visible = isOpen) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(if (isHindi) ch.summaryHi else ch.summaryEn, style = MaterialTheme.typography.bodyMedium)
                            val takeaways = if (isHindi) ch.keyTakeawaysHi else ch.keyTakeawaysEn
                            takeaways.forEach { tip ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.tertiary)
                                    Spacer(Modifier.width(6.dp))
                                    Text(tip, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrintableTemplatesScreen(
    userName: String,
    isHindi: Boolean,
    activeYear: Int = FormatUtils.currentYear(),
    dreams: List<VisionDream>,
    manifesto: PersonalManifesto?,
    goals: List<SmartGoal>,
    actions: List<ActionStep>,
    habits: List<HabitItem>,
    finance: FinanceProfile?,
    journals: List<GratitudeEntry>,
    wheelSnapshots: List<WheelSnapshot>,
    reviews: List<MonthlyReview>,
    kpis: DashboardKpis,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val templates = listOf(
        "Vision Board $activeYear" to (dreams.map { it.title to listOf("${it.category} | Target: ${it.targetDate} | ${it.progressPercent}%", it.affirmation) }.ifEmpty { listOf("Dream" to listOf("Title / Category / Target Date / Affirmation")) }),
        "Personal Manifesto $activeYear" to listOf(
            "Core Identity & Purpose" to listOf(manifesto?.whoAmI ?: "Who am I?", manifesto?.lifePurpose ?: "Life purpose"),
            "Manifesto Declaration" to (manifesto?.manifestoText?.split("\n")?.filter { it.isNotBlank() }?.take(8) ?: listOf("Write your $activeYear declaration"))
        ),
        "Annual Goal Planner" to (goals.map { it.goalName to listOf("${it.currentValue}/${it.targetValue} ${it.unit} (${it.progressPercent}%)", it.actionPlan) }.ifEmpty { listOf("Annual Goals" to listOf("Goal / Metric / Deadline / Action")) }),
        "Monthly Goal Planner" to listOf("Monthly Focus" to goals.take(5).map { "${it.goalName} — ${it.progressPercent}%" }.ifEmpty { listOf("Top Monthly Milestones") }),
        "Weekly Action Planner" to listOf("Weekly Actions" to actions.filter { it.frequency == "Weekly" || it.frequency == "Daily" }.take(8).map { "[${if (it.completed) "x" else " "}] ${it.title}" }.ifEmpty { listOf("[ ] Weekly review & top priorities") }),
        "Daily Routine Planner" to listOf("Morning & Evening Routine" to listOf("[ ] View Vision Board", "[ ] Read Manifesto & Affirmations", "[ ] Top 3 Priorities", "[ ] Evening Reflection & Gratitude")),
        "Habit Tracker" to listOf("Daily Habits (${habits.size})" to habits.take(12).map { "${it.name} — Total: ${it.completedDates.size} days" }.ifEmpty { listOf("Wake Up on Time", "Exercise", "Meditation") }),
        "Financial Freedom Planner" to listOf(
            "$activeYear Cashflow & Targets" to listOf(
                "Monthly Income: ${FormatUtils.formatInr((finance?.monthlyIncomeInr ?: 0L) + (finance?.additionalIncomeInr ?: 0L))}",
                "Monthly Expenses + EMI: ${FormatUtils.formatInr((finance?.monthlyExpensesInr ?: 0L) + (finance?.emiInr ?: 0L))}",
                "Emergency Fund: ${FormatUtils.formatInr(finance?.emergencyFundInr ?: 0L)}",
                "Annual Target: ${FormatUtils.formatInr(finance?.annualSavingsTargetInr ?: 0L)}"
            )
        ),
        "Gratitude Journal" to listOf("Daily Reflections" to (journals.take(4).map { "${it.dateKey}: ${it.gratitude1} | Win: ${it.biggestWin}" }.ifEmpty { listOf("1. Grateful for...", "2. Today's Win...", "3. Lesson Learned...") })),
        "Wheel of Life" to listOf("Current Scores (1-10)" to listOf(wheelSnapshots.lastOrNull()?.let { "Health ${it.health}, Family ${it.family}, Career ${it.career}, Finance ${it.finance}, Growth ${it.personalGrowth}" } ?: "Rate Health, Family, Career, Finance, Growth (1-10)")),
        "Monthly Review" to listOf("$activeYear Reviews (${reviews.size}/12)" to (reviews.take(4).map { "${it.monthKey} (${it.performanceScore}%): ${it.achievements}" }.ifEmpty { listOf("Achievements", "Goals Completed", "Savings", "Next Month Top 5") })),
        "Annual Achievement Report" to listOf(
            "$activeYear Summary for $userName" to listOf(
                "Total Dreams: ${kpis.totalDreams} | Total Goals: ${kpis.totalGoals} (${kpis.completedGoals} completed)",
                "Annual Goal Progress: ${kpis.annualProgressPercent}% | Habit Streak: ${kpis.currentConsistencyStreak} days",
                "Total Savings: ${FormatUtils.formatInr(kpis.totalSavingsInr)} (${kpis.financialGoalProgressPercent}% of target)"
            )
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("templates_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                if (isHindi) "प्रिंटेबल A4 टेम्पलेट्स (12 PDF)" else "Printable A4 Templates",
                style = MaterialTheme.typography.headlineLarge
            )
            Text(
                if (isHindi) "अपने डेटा के साथ तुरंत A4 PDF प्रिंट या शेयर करें" else "Download or print clean A4 worksheets pre-filled with your $activeYear data",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(templates) { (title, sections) ->
            Card(shape = RoundedCornerShape(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(title, style = MaterialTheme.typography.titleSmall)
                            Text("A4 Print PDF", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Button(
                        onClick = {
                            ExportUtils.exportPrintableA4Template(context, title, sections, year = activeYear)
                                .onFailure { onShowMessage(it.localizedMessage ?: "PDF failed") }
                        }
                    ) {
                        Text(if (isHindi) "PDF बनाएं" else "Export A4")
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    userEmail: String,
    profile: UserProfile?,
    activeYear: Int = FormatUtils.currentYear(),
    effectiveDarkTheme: Boolean,
    onSavePreferences: (String, String, Boolean, Boolean, Int) -> Unit,
    onSignOut: () -> Unit
) {
    var fullName by remember(profile) { mutableStateOf(profile?.fullName ?: "Dreamer") }
    var lang by remember(profile) { mutableStateOf(profile?.preferredLanguage ?: "en") }
    var dark by remember(profile, effectiveDarkTheme) { mutableStateOf(profile?.darkTheme ?: effectiveDarkTheme) }
    var reminders by remember(profile) { mutableStateOf(profile?.remindersEnabled ?: true) }
    var yearText by remember(profile, activeYear) {
        mutableStateOf((profile?.activeYear?.toInt()?.coerceIn(2020, 2050) ?: activeYear).toString())
    }
    val parsedYear = yearText.toIntOrNull()
    val validYear = parsedYear != null && parsedYear in 2020..2050
    val currentSysYear = FormatUtils.currentYear()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(if (lang == "hi") "सेटिंग्स और प्रोफ़ाइल" else "Settings & Preferences", style = MaterialTheme.typography.headlineLarge)
            Text("Signed in as $userEmail", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text(if (lang == "hi") "पूरा नाम" else "Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(if (lang == "hi") "सक्रिय विज़न बोर्ड वर्ष" else "Vision Board Year", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalIconButton(
                            onClick = {
                                val next = ((parsedYear ?: activeYear) - 1).coerceIn(2020, 2050)
                                yearText = next.toString()
                            },
                            enabled = (parsedYear ?: activeYear) > 2020,
                            modifier = Modifier.size(48.dp).testTag("settings_year_dec")
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Previous year")
                        }
                        OutlinedTextField(
                            value = yearText,
                            onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                            label = { Text(if (lang == "hi") "वर्ष (2020–2050)" else "Year (2020–2050)") },
                            singleLine = true,
                            isError = yearText.isNotEmpty() && !validYear,
                            modifier = Modifier.weight(1f).testTag("settings_year_input")
                        )
                        FilledTonalIconButton(
                            onClick = {
                                val next = ((parsedYear ?: activeYear) + 1).coerceIn(2020, 2050)
                                yearText = next.toString()
                            },
                            enabled = (parsedYear ?: activeYear) < 2050,
                            modifier = Modifier.size(48.dp).testTag("settings_year_inc")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Next year")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(currentSysYear - 1, currentSysYear, currentSysYear + 1, currentSysYear + 2).forEach { yr ->
                            FilterChip(
                                selected = parsedYear == yr,
                                onClick = { yearText = yr.toString() },
                                label = { Text("$yr") }
                            )
                        }
                    }

                    Text(if (lang == "hi") "भाषा (Language)" else "Language", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = lang == "en", onClick = { lang = "en" }, label = { Text("English") })
                        FilterChip(selected = lang == "hi", onClick = { lang = "hi" }, label = { Text("हिन्दी") })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (lang == "hi") "डार्क मोड" else "Dark Mode")
                        Switch(checked = dark, onCheckedChange = { dark = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (lang == "hi") "दैनिक रिमाइंडर प्राथमिकता" else "Daily Visualization & Review Reminders")
                            Text("Morning, Evening & Monthly Review", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = reminders, onCheckedChange = { reminders = it })
                    }
                    Button(
                        onClick = {
                            val yr = (parsedYear ?: activeYear).coerceIn(2020, 2050)
                            onSavePreferences(fullName, lang, dark, reminders, yr)
                        },
                        enabled = validYear,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_save_btn")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (lang == "hi") "सेटिंग्स सहेजें" else "Save Preferences")
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("settings_sign_out_btn"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (lang == "hi") "लॉगआउट (Sign Out)" else "Sign Out")
            }
        }
    }
}
