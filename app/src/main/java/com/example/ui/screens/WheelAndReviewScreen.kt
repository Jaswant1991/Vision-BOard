package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.FormatUtils
import com.example.model.MonthlyReview
import com.example.model.WheelSnapshot
import com.example.ui.components.RadarWheelChart
import kotlin.math.roundToInt

@Composable
fun WheelAndReviewScreen(
    isHindi: Boolean,
    activeYear: Int = FormatUtils.currentYear(),
    initialTab: Int = 0,
    wheelSnapshots: List<WheelSnapshot>,
    reviews: List<MonthlyReview>,
    onSaveWheel: (WheelSnapshot) -> Unit,
    onSaveReview: (MonthlyReview) -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("wheel_review_screen")
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(if (isHindi) "व्हील ऑफ लाइफ" else "Wheel of Life") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(if (isHindi) "मासिक समीक्षा" else "Monthly Review") }
            )
        }

        if (selectedTab == 0) {
            WheelOfLifeTab(
                isHindi = isHindi,
                activeYear = activeYear,
                wheelSnapshots = wheelSnapshots,
                onSaveWheel = onSaveWheel
            )
        } else {
            MonthlyReviewTab(
                isHindi = isHindi,
                activeYear = activeYear,
                reviews = reviews,
                onSaveReview = onSaveReview
            )
        }
    }
}

@Composable
private fun WheelOfLifeTab(
    isHindi: Boolean,
    activeYear: Int,
    wheelSnapshots: List<WheelSnapshot>,
    onSaveWheel: (WheelSnapshot) -> Unit
) {
    val months = remember(activeYear) { FormatUtils.monthsOfYear(activeYear) }
    var selectedMonth by remember(activeYear) { mutableStateOf(FormatUtils.currentMonthKey(activeYear)) }
    val snap = wheelSnapshots.firstOrNull { it.monthKey == selectedMonth } ?: WheelSnapshot(monthKey = selectedMonth)
    val prevSnap = wheelSnapshots.lastOrNull { it.monthKey < selectedMonth }

    var health by remember(snap) { mutableIntStateOf(snap.health.toInt()) }
    var family by remember(snap) { mutableIntStateOf(snap.family.toInt()) }
    var relationships by remember(snap) { mutableIntStateOf(snap.relationships.toInt()) }
    var career by remember(snap) { mutableIntStateOf(snap.career.toInt()) }
    var finance by remember(snap) { mutableIntStateOf(snap.finance.toInt()) }
    var growth by remember(snap) { mutableIntStateOf(snap.personalGrowth.toInt()) }
    var spiritual by remember(snap) { mutableIntStateOf(snap.spirituality.toInt()) }
    var recreation by remember(snap) { mutableIntStateOf(snap.recreation.toInt()) }

    val labels = listOf("Health", "Family", "Relations", "Career", "Finance", "Growth", "Spirit", "Fun")
    val currentScores = listOf(health, family, relationships, career, finance, growth, spiritual, recreation)
    val desiredScores = listOf(
        snap.desiredHealth.toInt(), snap.desiredFamily.toInt(), snap.desiredRelationships.toInt(),
        snap.desiredCareer.toInt(), snap.desiredFinance.toInt(), snap.desiredPersonalGrowth.toInt(),
        snap.desiredSpirituality.toInt(), snap.desiredRecreation.toInt()
    )
    val prevScores = prevSnap?.let {
        listOf(
            it.health.toInt(), it.family.toInt(), it.relationships.toInt(), it.career.toInt(),
            it.finance.toInt(), it.personalGrowth.toInt(), it.spirituality.toInt(), it.recreation.toInt()
        )
    }

    val lowestAreas = labels.zip(currentScores).sortedBy { it.second }.take(2)
    val avg = ((currentScores.sum().toFloat() / 8f) * 10f).roundToInt() / 10f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                months.forEach { (key, label) ->
                    FilterChip(selected = selectedMonth == key, onClick = { selectedMonth = key }, label = { Text(label) })
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (isHindi) "जीवन संतुलन चक्र (औसत: $avg/10)" else "Life Balance Radar (Avg: $avg/10)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    RadarWheelChart(
                        labels = labels,
                        currentScores = currentScores,
                        desiredScores = desiredScores,
                        previousScores = prevScores
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        if (isHindi) "सुझाए गए फोकस क्षेत्र" else "Recommended Focus Areas",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        lowestAreas.joinToString(" • ") { "${it.first} (${it.second}/10)" },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        if (isHindi) "इन 2 क्षेत्रों के लिए अगले 30 दिनों में 1-1 छोटा दैनिक कदम जोड़ें।"
                        else "Schedule one weekly SMART action in these two lowest-scored areas this month.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        val sliders = listOf(
            Triple("Health", health) { v: Int -> health = v },
            Triple("Family", family) { v: Int -> family = v },
            Triple("Relationships", relationships) { v: Int -> relationships = v },
            Triple("Career", career) { v: Int -> career = v },
            Triple("Finance", finance) { v: Int -> finance = v },
            Triple("Personal Growth", growth) { v: Int -> growth = v },
            Triple("Spirituality", spiritual) { v: Int -> spiritual = v },
            Triple("Fun & Recreation", recreation) { v: Int -> recreation = v }
        )
        sliders.forEach { (label, score, setter) ->
            item {
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(label, style = MaterialTheme.typography.labelLarge)
                        Text("$score / 10", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = score.toFloat(),
                        onValueChange = { setter(it.roundToInt().coerceIn(1, 10)) },
                        valueRange = 1f..10f,
                        steps = 8
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    onSaveWheel(
                        snap.copy(
                            monthKey = selectedMonth,
                            health = health.toLong(),
                            family = family.toLong(),
                            relationships = relationships.toLong(),
                            career = career.toLong(),
                            finance = finance.toLong(),
                            personalGrowth = growth.toLong(),
                            spirituality = spiritual.toLong(),
                            recreation = recreation.toLong()
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isHindi) "व्हील स्कोर सहेजें" else "Save Wheel Assessment")
            }
        }
    }
}

@Composable
private fun MonthlyReviewTab(
    isHindi: Boolean,
    activeYear: Int,
    reviews: List<MonthlyReview>,
    onSaveReview: (MonthlyReview) -> Unit
) {
    val months = remember(activeYear) { FormatUtils.monthsOfYear(activeYear) }
    var selectedMonth by remember(activeYear) { mutableStateOf(FormatUtils.currentMonthKey(activeYear)) }
    val current = reviews.firstOrNull { it.monthKey == selectedMonth } ?: MonthlyReview(monthKey = selectedMonth)

    var achievements by remember(current) { mutableStateOf(current.achievements) }
    var goalsCompleted by remember(current) { mutableStateOf(current.goalsCompleted) }
    var goalsMissed by remember(current) { mutableStateOf(current.goalsMissed) }
    var savingsStr by remember(current) { mutableStateOf(if (current.savingsAmountInr > 0) current.savingsAmountInr.toString() else "") }
    var newSkill by remember(current) { mutableStateOf(current.newSkillLearned) }
    var challenge by remember(current) { mutableStateOf(current.biggestChallenge) }
    var keyLearning by remember(current) { mutableStateOf(current.keyLearning) }
    var nextPriorities by remember(current) { mutableStateOf(current.nextMonthPriorities) }
    var score by remember(current) { mutableFloatStateOf(current.performanceScore.toFloat().coerceIn(0f, 100f)) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                months.forEach { (key, label) ->
                    FilterChip(selected = selectedMonth == key, onClick = { selectedMonth = key }, label = { Text(label) })
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Monthly Self Review • $selectedMonth", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (reviews.isEmpty()) "Complete your first monthly reflection to build your $activeYear Quarterly & Annual Report."
                        else "${reviews.size} / 12 months reviewed in $activeYear • Avg Score: ${reviews.map { it.performanceScore }.average().toInt()}%",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item {
            OutlinedTextField(value = achievements, onValueChange = { achievements = it }, label = { Text(if (isHindi) "इस महीने मैंने क्या हासिल किया?" else "What did I achieve this month?") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = goalsCompleted, onValueChange = { goalsCompleted = it }, label = { Text(if (isHindi) "कौन-से लक्ष्य पूरे हुए?" else "Which goals were completed?") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = goalsMissed, onValueChange = { goalsMissed = it }, label = { Text(if (isHindi) "कौन-से लक्ष्य पूरे नहीं हुए?" else "Which goals were missed?") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = savingsStr, onValueChange = { savingsStr = it.filter(Char::isDigit) }, label = { Text(if (isHindi) "मैंने कितनी Saving की (₹)?" else "Savings achieved this month (₹)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = newSkill, onValueChange = { newSkill = it }, label = { Text(if (isHindi) "मैंने कौन-सी नई Skill सीखी?" else "New skill learned") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = challenge, onValueChange = { challenge = it }, label = { Text(if (isHindi) "मेरी सबसे बड़ी चुनौती क्या रही?" else "Biggest challenge faced") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = keyLearning, onValueChange = { keyLearning = it }, label = { Text(if (isHindi) "मैंने इस महीने क्या सीखा?" else "Key lesson learned") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = nextPriorities, onValueChange = { nextPriorities = it }, label = { Text(if (isHindi) "अगले महीने की Top 5 Priorities" else "Next month's Top 5 Priorities") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        }

        item {
            Text("Self-Evaluated Performance Score: ${score.toInt()}%", style = MaterialTheme.typography.labelLarge)
            Slider(value = score, onValueChange = { score = it }, valueRange = 0f..100f)
            Button(
                onClick = {
                    onSaveReview(
                        current.copy(
                            monthKey = selectedMonth,
                            achievements = achievements,
                            goalsCompleted = goalsCompleted,
                            goalsMissed = goalsMissed,
                            savingsAmountInr = savingsStr.toLongOrNull() ?: 0L,
                            newSkillLearned = newSkill,
                            biggestChallenge = challenge,
                            keyLearning = keyLearning,
                            nextMonthPriorities = nextPriorities,
                            performanceScore = score.toLong()
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isHindi) "मासिक समीक्षा सहेजें" else "Save Monthly Review")
            }
        }
    }
}
