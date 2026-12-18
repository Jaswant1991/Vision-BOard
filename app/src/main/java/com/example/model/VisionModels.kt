package com.example.model

import androidx.annotation.Keep
import com.example.core.FormatUtils
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class VisionBoardLayout(val labelEn: String, val labelHi: String) {
    CENTER_FOCUS("Center Focus", "सेंटर फोकस"),
    CLASSIC_GRID("Classic Grid", "क्लासिक ग्रिड"),
    LUXURY_LIFESTYLE("Luxury Lifestyle", "लक्ज़री लाइफस्टाइल"),
    MINIMALIST("Minimalist", "मिनिमलिस्ट"),
    COLLAGE("Collage", "कोलाज")
}

object VisionConstants {
    val VISION_CATEGORIES = listOf(
        "Health & Fitness",
        "Family & Relationships",
        "Career & Business",
        "Money & Financial Freedom",
        "Dream House",
        "Dream Car",
        "Travel & Experiences",
        "Personal Growth",
        "Spiritual Growth",
        "Lifestyle"
    )

    val PRIORITIES = listOf("High", "Medium", "Low")
    val DREAM_STATUSES = listOf("Visualizing", "In Progress", "Achieved")
    val GOAL_STATUSES = listOf("Not Started", "In Progress", "On Hold", "Completed", "Overdue")
    val ACTION_FREQUENCIES = listOf("Daily", "Weekly", "Monthly", "Quarterly", "Annual")
    val FINANCE_TX_TYPES = listOf("Income", "Expense", "Saving", "Investment", "Debt Payment")

    val DEFAULT_HABITS = listOf(
        "Wake Up on Time" to "Discipline",
        "Exercise" to "Health",
        "Meditation" to "Mindfulness",
        "Read 10 Pages" to "Learning",
        "Learn a New Skill" to "Career",
        "Review Vision Board" to "Visualization",
        "Read Personal Manifesto" to "Visualization",
        "Complete Top 3 Tasks" to "Productivity",
        "Track Expenses" to "Finance",
        "Spend Quality Time with Family" to "Family",
        "Practice Gratitude" to "Mindfulness",
        "Sleep on Time" to "Health"
    )
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val preferredLanguage: String = "en",
    val darkTheme: Boolean = false,
    val remindersEnabled: Boolean = true,
    val seededStarterData: Boolean = false,
    val activeYear: Long = FormatUtils.currentYear().toLong(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VisionDream(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "Lifestyle",
    val imageUri: String = "",
    val whyImportant: String = "",
    val affirmation: String = "",
    val targetDate: String = FormatUtils.yearEndDisplayDate(),
    val estimatedAmountInr: Long = 0L,
    val priority: String = "High",
    val status: String = "Visualizing",
    val progressPercent: Long = 0L,
    val centerFocus: Boolean = false,
    val sortOrder: Long = 0L,
    val cardTintHex: String = "#1E294D",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PersonalManifesto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val year: Long = FormatUtils.currentYear().toLong(),
    val whoAmI: String = "",
    val personToBecome: String = "",
    val lifePurpose: String = "",
    val coreValues: String = "",
    val familyVision: String = "",
    val careerVision: String = "",
    val financialDefinition: String = "",
    val habitsToQuit: String = "",
    val habitsToBuild: String = "",
    val yearEndVision: String = "",
    val manifestoText: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SmartGoal(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dreamId: String = "",
    val goalName: String = "",
    val category: String = "Personal Growth",
    val startValue: Double = 0.0,
    val targetValue: Double = 100.0,
    val currentValue: Double = 0.0,
    val unit: String = "%",
    val startDate: String = FormatUtils.yearStartDisplayDate(),
    val targetDate: String = FormatUtils.yearEndDisplayDate(),
    val priority: String = "High",
    val whyMatters: String = "",
    val challenges: String = "",
    val resources: String = "",
    val actionPlan: String = "",
    val remarks: String = "",
    val status: String = "Not Started",
    val progressPercent: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ActionStep(
    @DocumentId val id: String = "",
    val userId: String = "",
    val goalId: String = "",
    val title: String = "",
    val frequency: String = "Daily",
    val dueDate: String = FormatUtils.yearEndDisplayDate(),
    val priority: String = "Medium",
    val completed: Boolean = false,
    val notes: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HabitItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val category: String = "Discipline",
    val targetDaysPerWeek: Long = 6L,
    val completedDates: List<String> = emptyList(),
    val active: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyRoutine(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val morningVisionViewed: Boolean = false,
    val manifestoRead: Boolean = false,
    val affirmationsRead: Boolean = false,
    val gratitudePracticed: Boolean = false,
    val actionCommitted: Boolean = false,
    val topPriorities: String = "",
    val eveningReviewed: Boolean = false,
    val lessonsLearned: String = "",
    val tomorrowPlan: String = "",
    val completionPercent: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FinanceProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val monthlyIncomeInr: Long = 0L,
    val additionalIncomeInr: Long = 0L,
    val monthlyExpensesInr: Long = 0L,
    val emiInr: Long = 0L,
    val totalDebtInr: Long = 0L,
    val debtPaidInr: Long = 0L,
    val monthlySavingsInr: Long = 0L,
    val emergencyFundInr: Long = 0L,
    val investmentContribInr: Long = 0L,
    val annualSavingsTargetInr: Long = 0L,
    val dreamHouseBudgetInr: Long = 0L,
    val dreamCarBudgetInr: Long = 0L,
    val travelBudgetInr: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FinanceTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateStr: String = "",
    val monthKey: String = "",
    val txType: String = "Saving",
    val category: String = "Savings",
    val amountInr: Long = 0L,
    val remarks: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AffirmationItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val text: String = "",
    val category: String = "Discipline",
    val language: String = "en",
    val favorite: Boolean = false,
    val selectedToday: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GratitudeEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val gratitude1: String = "",
    val gratitude2: String = "",
    val gratitude3: String = "",
    val goodDoneToday: String = "",
    val learnedToday: String = "",
    val biggestWin: String = "",
    val betterTomorrow: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WheelSnapshot(
    @DocumentId val id: String = "",
    val userId: String = "",
    val monthKey: String = "${FormatUtils.currentYear()}-01",
    val health: Long = 6L,
    val family: Long = 7L,
    val relationships: Long = 6L,
    val career: Long = 7L,
    val finance: Long = 5L,
    val personalGrowth: Long = 7L,
    val spirituality: Long = 6L,
    val recreation: Long = 5L,
    val desiredHealth: Long = 9L,
    val desiredFamily: Long = 9L,
    val desiredRelationships: Long = 9L,
    val desiredCareer: Long = 9L,
    val desiredFinance: Long = 9L,
    val desiredPersonalGrowth: Long = 9L,
    val desiredSpirituality: Long = 8L,
    val desiredRecreation: Long = 8L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MonthlyReview(
    @DocumentId val id: String = "",
    val userId: String = "",
    val monthKey: String = "${FormatUtils.currentYear()}-01",
    val achievements: String = "",
    val goalsCompleted: String = "",
    val goalsMissed: String = "",
    val newSkillLearned: String = "",
    val biggestChallenge: String = "",
    val keyLearning: String = "",
    val nextMonthPriorities: String = "",
    val savingsAmountInr: Long = 0L,
    val performanceScore: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class DashboardKpis(
    val totalDreams: Int = 0,
    val totalGoals: Int = 0,
    val completedGoals: Int = 0,
    val inProgressGoals: Int = 0,
    val pendingGoals: Int = 0,
    val annualProgressPercent: Int = 0,
    val dailyHabitCompletionPercent: Int = 0,
    val totalSavingsInr: Long = 0L,
    val financialGoalProgressPercent: Int = 0,
    val daysRemaining2027: Int = 365,
    val currentConsistencyStreak: Int = 0,
    val completedActionsCount: Int = 0,
    val totalActionsCount: Int = 0
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String
)
