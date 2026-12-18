package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.FormatUtils
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    userName: String,
    isHindi: Boolean,
    activeYear: Int = FormatUtils.currentYear(),
    kpis: DashboardKpis,
    dreams: List<VisionDream>,
    goals: List<SmartGoal>,
    habits: List<HabitItem>,
    reviews: List<MonthlyReview>,
    onNavigateRoute: (String) -> Unit,
    onOpenAiCoach: () -> Unit,
    onEditYear: () -> Unit = {}
) {
    val greeting = FormatUtils.greetingForCurrentHour(isHindi)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Personalized Greeting Banner
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(DeepNavy, RoyalPurpleContainerDark)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onEditYear,
                                color = LuxuryGold.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("dash_edit_year_chip")
                            ) {
                                Text(
                                    text = "MY DREAM LIFE $activeYear ✎",
                                    color = LuxuryGoldBright,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                color = EmeraldGreen.copy(alpha = 0.28f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "${kpis.daysRemaining2027} ${if (isHindi) "दिन शेष" else "days left"}",
                                    color = EmeraldSoft,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "$greeting, $userName!",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                        Text(
                            text = if (isHindi) {
                                "आज का एक छोटा कदम आपके बड़े सपने को पूरा करने की दिशा में महत्वपूर्ण हो सकता है।"
                            } else {
                                "One honest step today can bring your biggest $activeYear dream closer to reality."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFE2E8F0)
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onNavigateRoute("vision_board") },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LuxuryGold,
                                    contentColor = DeepNavy
                                ),
                                modifier = Modifier.testTag("dash_open_vision_board")
                            ) {
                                Icon(Icons.Default.GridView, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isHindi) "Vision Board" else "Vision Board")
                            }
                            OutlinedButton(
                                onClick = onOpenAiCoach,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = LuxuryGoldBright)
                            ) {
                                Icon(Icons.Default.SmartToy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isHindi) "AI Coach" else "AI Coach")
                            }
                        }
                    }
                }
            }
        }

        item {
            // Overall Rings Row
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ProgressRing(
                        progressPercent = kpis.annualProgressPercent,
                        label = if (isHindi) "वार्षिक लक्ष्य" else "Annual Goals",
                        ringColor = RoyalPurpleLight
                    )
                    ProgressRing(
                        progressPercent = kpis.dailyHabitCompletionPercent,
                        label = if (isHindi) "आज की आदतें" else "Today Habits",
                        ringColor = EmeraldBright
                    )
                    ProgressRing(
                        progressPercent = kpis.financialGoalProgressPercent,
                        label = if (isHindi) "आर्थिक लक्ष्य" else "Finance Plan",
                        ringColor = LuxuryGold
                    )
                }
            }
        }

        item {
            // Dynamic KPI Grid (All 11 requested KPIs covered cleanly)
            SectionHeader(
                title = if (isHindi) "$activeYear प्रगति डैशबोर्ड" else "$activeYear Growth KPIs",
                subtitle = if (isHindi) "लाइव क्लाउड डेटा से अपडेटेड" else "Live synced from your Vision $activeYear workspace"
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiMetricCard(
                        title = if (isHindi) "कुल सपने" else "Total Dreams",
                        value = "${kpis.totalDreams}",
                        subtitle = "${dreams.count { it.centerFocus }} Center Focus",
                        icon = Icons.Default.AutoAwesome,
                        accentColor = LuxuryGold,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        title = if (isHindi) "कुल लक्ष्य" else "Total Goals",
                        value = "${kpis.totalGoals}",
                        subtitle = "${kpis.completedGoals} done • ${kpis.inProgressGoals} active",
                        icon = Icons.Default.Flag,
                        accentColor = RoyalPurpleLight,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiMetricCard(
                        title = if (isHindi) "लंबित लक्ष्य" else "Pending Goals",
                        value = "${kpis.pendingGoals}",
                        subtitle = "${kpis.completedActionsCount}/${kpis.totalActionsCount} actions done",
                        icon = Icons.Default.PendingActions,
                        accentColor = AmberWarn,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        title = if (isHindi) "निरंतरता स्ट्रीक" else "Consistency Streak",
                        value = "${kpis.currentConsistencyStreak}d",
                        subtitle = "${habits.count { it.active }} tracked habits",
                        icon = Icons.Default.LocalFireDepartment,
                        accentColor = EmeraldBright,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiMetricCard(
                        title = if (isHindi) "कुल बचत (₹)" else "Total Savings",
                        value = FormatUtils.formatInrCompact(kpis.totalSavingsInr),
                        subtitle = "${kpis.financialGoalProgressPercent}% of annual target",
                        icon = Icons.Default.Savings,
                        accentColor = EmeraldGreen,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        title = if (isHindi) "$activeYear में शेष दिन" else "Days Left in $activeYear",
                        value = "${kpis.daysRemaining2027}",
                        subtitle = "Overall Progress ${kpis.annualProgressPercent}%",
                        icon = Icons.Default.CalendarMonth,
                        accentColor = RoyalPurple,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            // Interactive Charts Card: Category-wise Goal Progress & Planned vs Completed Actions
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        title = if (isHindi) "श्रेणी-वार लक्ष्य प्रगति" else "Category-Wise Goal Progress",
                        actionLabel = if (isHindi) "लक्ष्य देखें" else "View Goals",
                        onActionClick = { onNavigateRoute("goals") }
                    )
                    val categoryBars = if (goals.isEmpty()) {
                        listOf("Financial Freedom" to 0, "Health & Fitness" to 0)
                    } else {
                        goals.groupBy { it.category }
                            .map { (cat, list) -> cat to list.map { it.progressPercent.toInt() }.average().toInt() }
                            .take(5)
                    }
                    HorizontalBarChart(items = categoryBars, barColor = RoyalPurpleLight)

                    HorizontalDivider()

                    val actionPct = if (kpis.totalActionsCount == 0) 0 else (kpis.completedActionsCount * 100) / kpis.totalActionsCount
                    HorizontalBarChart(
                        items = listOf(
                            (if (isHindi) "पूर्ण बनाम नियोजित कार्य" else "Planned vs Completed Actions") to actionPct,
                            (if (isHindi) "वित्तीय लक्ष्य प्रगति" else "Financial Goal Progress") to kpis.financialGoalProgressPercent,
                            (if (isHindi) "आदत निरंतरता" else "Habit Consistency Today") to kpis.dailyHabitCompletionPercent
                        ),
                        barColor = EmeraldBright
                    )
                }
            }
        }

        item {
            // Monthly Achievement Trend Chart
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(
                        title = if (isHindi) "मासिक प्रदर्शन ट्रेंड" else "Monthly Achievement Trend",
                        actionLabel = if (isHindi) "समीक्षा" else "Reviews",
                        onActionClick = { onNavigateRoute("reviews") }
                    )
                    val trendPoints = if (reviews.isNotEmpty()) {
                        reviews.takeLast(6).map { it.monthKey.takeLast(2) to it.performanceScore.toInt() }
                    } else {
                        listOf(
                            "Jan" to kpis.annualProgressPercent.coerceAtLeast(15),
                            "Feb" to (kpis.annualProgressPercent + 8).coerceIn(0, 100),
                            "Mar" to (kpis.dailyHabitCompletionPercent).coerceAtLeast(20),
                            "Apr" to kpis.financialGoalProgressPercent.coerceAtLeast(25)
                        )
                    }
                    TrendLineChart(values = trendPoints, lineColor = LuxuryGold)
                }
            }
        }

        item {
            // Quick Access Modules Grid
            SectionHeader(
                title = if (isHindi) "मुख्य मॉड्यूल" else "Core Planning Modules"
            )
            Spacer(Modifier.height(8.dp))
            val quickLinks = listOf(
                Triple("manifesto", if (isHindi) "Personal Manifesto" else "Manifesto", Icons.Default.Description),
                Triple("routine", if (isHindi) "Daily Routine" else "Daily Routine", Icons.Default.WbSunny),
                Triple("finance", if (isHindi) "Financial Freedom" else "Finance ₹", Icons.Default.AccountBalanceWallet),
                Triple("journal", if (isHindi) "Gratitude Journal" else "Gratitude", Icons.Default.Favorite),
                Triple("wheel", if (isHindi) "Wheel of Life" else "Wheel of Life", Icons.Default.DonutLarge),
                Triple("learning", if (isHindi) "Learning Center" else "eBook (14 Ch)", Icons.Default.MenuBook),
                Triple("templates", if (isHindi) "Printable A4" else "A4 Templates", Icons.Default.PictureAsPdf),
                Triple("affirmations", if (isHindi) "Affirmations" else "Affirmations", Icons.Default.Spa)
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                quickLinks.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { (route, label, icon) ->
                            OutlinedButton(
                                onClick = { onNavigateRoute(route) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("quick_nav_$route"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(label, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        item {
            // Section 26 Final Motivational Message
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = DeepNavy,
                    contentColor = SoftWhite
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "आपका सपना कितना बड़ा है, यह महत्वपूर्ण है। लेकिन उस सपने के लिए आपका अगला कदम उससे भी ज्यादा महत्वपूर्ण है।",
                        style = MaterialTheme.typography.titleMedium,
                        color = LuxuryGoldBright
                    )
                    Text(
                        text = "$activeYear को सिर्फ सपने देखने का साल नहीं, बल्कि अपने लक्ष्यों पर काम करने का साल बनाइए।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE2E8F0)
                    )
                    HorizontalDivider(color = NavyOutline)
                    Text(
                        text = "DREAM IT. VISUALIZE IT. PLAN IT. ACHIEVE IT.",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldBright
                    )
                    Text(
                        text = "Start Your Journey Towards a Better You.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1)
                    )
                }
            }
        }
    }
}
