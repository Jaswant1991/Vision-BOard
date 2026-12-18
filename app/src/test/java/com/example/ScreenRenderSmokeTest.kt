package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.auth.AuthLandingScreen
import com.example.core.FormatUtils
import com.example.model.*
import com.example.ui.components.YearPickerDialog
import com.example.ui.screens.*
import com.example.ui.theme.Vision2027Theme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ScreenRenderSmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `all major screens render cleanly without exceptions`() {
        val currentYear = FormatUtils.currentYear()
        val sampleDreams = listOf(
            VisionDream(id = "d1", title = "Dream House", category = "Dream House", imageUri = "preset:house", centerFocus = true),
            VisionDream(id = "d2", title = "Travel", category = "Travel & Experiences", imageUri = "preset:travel")
        )
        val sampleGoals = listOf(
            SmartGoal(id = "g1", dreamId = "d1", goalName = "Save ₹3L", targetValue = 300000.0, currentValue = 90000.0, progressPercent = 30L)
        )
        val sampleActions = listOf(ActionStep(id = "a1", goalId = "g1", title = "Save ₹25k"))
        val sampleHabits = listOf(HabitItem(id = "h1", name = "Exercise"))
        val sampleRoutines = listOf(DailyRoutine(id = "r1", dateKey = "$currentYear-01-01"))
        val sampleAffirmations = listOf(AffirmationItem(id = "af1", text = "I am consistent"))
        val sampleJournals = listOf(GratitudeEntry(id = "j1", dateKey = "$currentYear-01-01", gratitude1 = "Health"))
        val sampleWheel = listOf(WheelSnapshot(id = "w1", monthKey = "$currentYear-01"))
        val sampleReviews = listOf(MonthlyReview(id = "rv1", monthKey = "$currentYear-01", performanceScore = 80L))

        var screenIdx by mutableIntStateOf(0)
        var landingYear by mutableIntStateOf(currentYear)
        var dialogSavedYear = currentYear

        composeRule.setContent {
            Vision2027Theme(darkTheme = screenIdx % 2 == 1) {
                when (screenIdx) {
                    0 -> DashboardScreen(
                        userName = "Aarav",
                        isHindi = false,
                        activeYear = currentYear,
                        kpis = DashboardKpis(totalDreams = 2, totalGoals = 1, annualProgressPercent = 30),
                        dreams = sampleDreams,
                        goals = sampleGoals,
                        habits = sampleHabits,
                        reviews = sampleReviews,
                        onNavigateRoute = {},
                        onOpenAiCoach = {},
                        onEditYear = {}
                    )
                    1 -> VisionBoardScreen(
                        userName = "Aarav",
                        isHindi = true,
                        activeYear = currentYear,
                        dreams = sampleDreams,
                        onSaveDream = {},
                        onSetCenterDream = {},
                        onMoveOrder = { _, _ -> },
                        onDeleteDream = {},
                        onEditYear = {},
                        onShowMessage = {}
                    )
                    2 -> ManifestoScreen(
                        userName = "Aarav",
                        isHindi = true,
                        activeYear = currentYear,
                        manifesto = PersonalManifesto(year = currentYear.toLong()),
                        aiLoading = false,
                        onSaveManifesto = {},
                        onGenerateAiManifesto = { _, _ -> },
                        onShowMessage = {}
                    )
                    3 -> GoalsAndActionsScreen(
                        isHindi = false,
                        activeYear = currentYear,
                        dreams = sampleDreams,
                        goals = sampleGoals,
                        actions = sampleActions,
                        aiGoalLoading = false,
                        onSaveGoal = {},
                        onDeleteGoal = {},
                        onGenerateAiGoal = { _, _, _ -> },
                        onSaveAction = {},
                        onToggleAction = {},
                        onDeleteAction = {}
                    )
                    4 -> RoutineAndHabitsScreen(
                        isHindi = false,
                        routines = sampleRoutines,
                        habits = sampleHabits,
                        onSaveRoutine = {},
                        onToggleHabitDate = { _, _ -> },
                        onSaveHabit = {},
                        onDeleteHabit = {}
                    )
                    5 -> FinancePlannerScreen(
                        isHindi = false,
                        activeYear = currentYear,
                        financeProfile = FinanceProfile(monthlyIncomeInr = 100000L),
                        transactions = listOf(FinanceTransaction(id = "t1", amountInr = 5000L)),
                        onSaveFinanceProfile = {},
                        onAddTransaction = {},
                        onDeleteTransaction = {}
                    )
                    6 -> AffirmationsAndJournalScreen(
                        isHindi = false,
                        activeYear = currentYear,
                        affirmations = sampleAffirmations,
                        journals = sampleJournals,
                        onSaveAffirmation = {},
                        onDeleteAffirmation = {},
                        onSaveJournal = {},
                        onShowMessage = {}
                    )
                    7 -> WheelAndReviewScreen(
                        isHindi = false,
                        activeYear = currentYear,
                        wheelSnapshots = sampleWheel,
                        reviews = sampleReviews,
                        onSaveWheel = {},
                        onSaveReview = {}
                    )
                    8 -> AiCoachScreen(
                        isHindi = false,
                        activeYear = currentYear,
                        messages = listOf(ChatMessage("1", false, "Hi")),
                        streamingText = null,
                        isLoading = false,
                        errorMessage = null,
                        onSendMessage = {}
                    )
                    9 -> LearningCenterScreen(isHindi = true)
                    10 -> PrintableTemplatesScreen(
                        userName = "Aarav",
                        isHindi = false,
                        activeYear = currentYear,
                        dreams = sampleDreams,
                        manifesto = PersonalManifesto(year = currentYear.toLong()),
                        goals = sampleGoals,
                        actions = sampleActions,
                        habits = sampleHabits,
                        finance = FinanceProfile(),
                        journals = sampleJournals,
                        wheelSnapshots = sampleWheel,
                        reviews = sampleReviews,
                        kpis = DashboardKpis(),
                        onShowMessage = {}
                    )
                    11 -> SettingsScreen(
                        userEmail = "user@example.com",
                        profile = UserProfile(fullName = "Aarav", activeYear = currentYear.toLong()),
                        activeYear = currentYear,
                        effectiveDarkTheme = false,
                        onSavePreferences = { _, _, _, _, _ -> },
                        onSignOut = {}
                    )
                    12 -> AuthLandingScreen(
                        selectedYear = landingYear,
                        onYearChange = { landingYear = it },
                        isDarkTheme = false,
                        onToggleTheme = {},
                        onAuthSuccess = {}
                    )
                    13 -> YearPickerDialog(
                        currentYear = currentYear,
                        isHindi = false,
                        onDismiss = {},
                        onSave = { dialogSavedYear = it }
                    )
                }
            }
        }

        val expectedTags = listOf(
            "dashboard_screen",
            "vision_board_screen",
            "manifesto_screen",
            "goals_actions_screen",
            "routine_habits_screen",
            "finance_screen",
            "affirmations_journal_screen",
            "wheel_review_screen",
            "ai_coach_screen",
            "learning_center_screen",
            "templates_screen",
            "settings_screen",
            "auth_landing_screen",
            "year_editor_dialog"
        )

        expectedTags.forEachIndexed { idx, tag ->
            composeRule.runOnUiThread { screenIdx = idx }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag(tag).assertExists()
        }

        // Verify AuthLandingScreen displays currentYear and supports editing year
        composeRule.runOnUiThread { screenIdx = 12 }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("VISION BOARD $currentYear").assertIsDisplayed()
        composeRule.onNodeWithTag("landing_year_inc").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(currentYear + 1, landingYear)

        // Verify YearPickerDialog increments and applies year
        composeRule.runOnUiThread { screenIdx = 13 }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("year_editor_inc").performClick()
        composeRule.onNodeWithTag("year_editor_save").performClick()
        composeRule.waitForIdle()
        assertEquals(currentYear + 1, dialogSavedYear)
    }
}
