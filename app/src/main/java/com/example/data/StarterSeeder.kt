package com.example.data

import com.example.core.FormatUtils
import com.example.model.VisionConstants
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object StarterSeeder {
    suspend fun seedAll(
        db: FirebaseFirestore,
        uid: String,
        userName: String,
        year: Int = FormatUtils.currentYear()
    ) {
        val userRef = db.collection("users").document(uid)
        val batch = db.batch()
        val ts = FieldValue.serverTimestamp()
        val yearStart = FormatUtils.yearStartDisplayDate(year)
        val yearEnd = FormatUtils.yearEndDisplayDate(year)

        // 1. Starter Vision Board Dreams
        val dreams = listOf(
            mapOf(
                "userId" to uid,
                "title" to "Dream Family Villa",
                "category" to "Dream House",
                "imageUri" to "preset:house",
                "whyImportant" to "A peaceful, sunlit home for my parents and family.",
                "affirmation" to "I build steady financial strength every single month.",
                "targetDate" to yearEnd,
                "estimatedAmountInr" to 7500000L,
                "priority" to "High",
                "status" to "In Progress",
                "progressPercent" to 28L,
                "centerFocus" to true,
                "sortOrder" to 0L,
                "cardTintHex" to "#1E294D",
                "createdAt" to ts,
                "updatedAt" to ts
            ),
            mapOf(
                "userId" to uid,
                "title" to "International Alpine Retreat",
                "category" to "Travel & Experiences",
                "imageUri" to "preset:travel",
                "whyImportant" to "Broaden my perspective and create unforgettable family memories.",
                "affirmation" to "I plan intentionally and travel debt-free.",
                "targetDate" to "15-10-$year",
                "estimatedAmountInr" to 250000L,
                "priority" to "Medium",
                "status" to "Visualizing",
                "progressPercent" to 35L,
                "centerFocus" to false,
                "sortOrder" to 1L,
                "cardTintHex" to "#3B1B7A",
                "createdAt" to ts,
                "updatedAt" to ts
            ),
            mapOf(
                "userId" to uid,
                "title" to "Peak Energy & Marathon Health",
                "category" to "Health & Fitness",
                "imageUri" to "preset:hero",
                "whyImportant" to "Vibrant physical health fuels every other $year milestone.",
                "affirmation" to "I honor my body with daily movement, sleep, and clean food.",
                "targetDate" to "30-09-$year",
                "estimatedAmountInr" to 35000L,
                "priority" to "High",
                "status" to "In Progress",
                "progressPercent" to 45L,
                "centerFocus" to false,
                "sortOrder" to 2L,
                "cardTintHex" to "#064E3B",
                "createdAt" to ts,
                "updatedAt" to ts
            )
        )
        dreams.forEachIndexed { idx, payload ->
            batch.set(userRef.collection("dreams").document("starter_dream_${idx + 1}"), payload)
        }

        // 2. Starter Personal Manifesto for active year
        batch.set(
            userRef.collection("manifestos").document(year.toString()),
            mapOf(
                "userId" to uid,
                "year" to year.toLong(),
                "whoAmI" to "I am $userName, a focused builder of my own life.",
                "personToBecome" to "Calm, disciplined, financially wise, and deeply present for my family.",
                "lifePurpose" to "To grow every day, serve others with excellence, and live with integrity.",
                "coreValues" to "Discipline, Honesty, Health, Family, Continuous Learning",
                "familyVision" to "Uninterrupted quality dinners, health care, and joyful memories.",
                "careerVision" to "Deliver high-impact work and master one high-value skill.",
                "financialDefinition" to "Zero high-interest debt, strong emergency fund, and steady monthly savings.",
                "habitsToQuit" to "Late-night doomscrolling and impulse spending",
                "habitsToBuild" to "5:30 AM wake-up, 30-min exercise, expense tracking",
                "yearEndVision" to "By 31 December $year, I look back with pride at consistent daily action.",
                "manifestoText" to "मैं अपने जीवन की जिम्मेदारी स्वयं लेता हूं।\nमैं हर दिन अपने स्वास्थ्य, परिवार, करियर और आर्थिक स्थिति को बेहतर बनाने के लिए प्रयास करता हूं।\nमैं अनुशासन, ईमानदारी और निरंतर सीखने को प्राथमिकता देता हूं।\nमैं अपने सपनों को स्पष्ट लक्ष्यों और नियमित प्रयासों में बदलता हूं।\n$year मेरे विकास, अनुशासन और सकारात्मक बदलाव का साल है।",
                "createdAt" to ts,
                "updatedAt" to ts
            )
        )

        // 3. Starter SMART Goals
        val goals = listOf(
            mapOf(
                "userId" to uid,
                "dreamId" to "starter_dream_1",
                "goalName" to "Save ₹3,00,000 in $year",
                "category" to "Money & Financial Freedom",
                "startValue" to 0.0,
                "targetValue" to 300000.0,
                "currentValue" to 85000.0,
                "unit" to "INR",
                "startDate" to yearStart,
                "targetDate" to yearEnd,
                "priority" to "High",
                "whyMatters" to "Builds down-payment & emergency resilience.",
                "challenges" to "Festival and impulse expenses",
                "resources" to "Automated monthly SIP & expense tracking",
                "actionPlan" to "Save ₹25,000/month and review budget every Sunday",
                "remarks" to "On track",
                "status" to "In Progress",
                "progressPercent" to 28L,
                "createdAt" to ts,
                "updatedAt" to ts
            ),
            mapOf(
                "userId" to uid,
                "dreamId" to "starter_dream_3",
                "goalName" to "Complete 200 Workouts in $year",
                "category" to "Health & Fitness",
                "startValue" to 0.0,
                "targetValue" to 200.0,
                "currentValue" to 42.0,
                "unit" to "Sessions",
                "startDate" to yearStart,
                "targetDate" to yearEnd,
                "priority" to "High",
                "whyMatters" to "High energy improves focus and mood.",
                "challenges" to "Busy workdays",
                "resources" to "Morning 30-min workout slot",
                "actionPlan" to "4 workouts/week minimum",
                "remarks" to "Strong momentum",
                "status" to "In Progress",
                "progressPercent" to 21L,
                "createdAt" to ts,
                "updatedAt" to ts
            )
        )
        goals.forEachIndexed { idx, payload ->
            batch.set(userRef.collection("goals").document("starter_goal_${idx + 1}"), payload)
        }

        // 4. Starter Actions
        val actions = listOf(
            Triple("Annual", "Save ₹3,00,000 across dedicated buckets", "starter_goal_1"),
            Triple("Monthly", "Transfer ₹25,000 on salary day", "starter_goal_1"),
            Triple("Weekly", "Sunday expense & savings audit", "starter_goal_1"),
            Triple("Daily", "Record expenses and avoid impulse buys", "starter_goal_1"),
            Triple("Daily", "30-minute morning walk or strength session", "starter_goal_2")
        )
        actions.forEachIndexed { idx, (freq, title, goalId) ->
            batch.set(
                userRef.collection("actions").document("starter_act_${idx + 1}"),
                mapOf(
                    "userId" to uid,
                    "goalId" to goalId,
                    "title" to title,
                    "frequency" to freq,
                    "dueDate" to yearEnd,
                    "priority" to "High",
                    "completed" to (idx == 4),
                    "notes" to "Part of $year Dream-to-Action blueprint",
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )
        }

        // 5. Default 12 Habits
        val today = FormatUtils.todayDateKey()
        VisionConstants.DEFAULT_HABITS.forEachIndexed { idx, (name, cat) ->
            val seededDates = if (idx < 5) listOf(today) else emptyList()
            batch.set(
                userRef.collection("habits").document("habit_${idx + 1}"),
                mapOf(
                    "userId" to uid,
                    "name" to name,
                    "category" to cat,
                    "targetDaysPerWeek" to 6L,
                    "completedDates" to seededDates,
                    "active" to true,
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )
        }

        // 6. Starter Finance Profile for active year
        batch.set(
            userRef.collection("finance_profile").document(year.toString()),
            mapOf(
                "userId" to uid,
                "monthlyIncomeInr" to 95000L,
                "additionalIncomeInr" to 15000L,
                "monthlyExpensesInr" to 45000L,
                "emiInr" to 12000L,
                "totalDebtInr" to 240000L,
                "debtPaidInr" to 60000L,
                "monthlySavingsInr" to 30000L,
                "emergencyFundInr" to 180000L,
                "investmentContribInr" to 18000L,
                "annualSavingsTargetInr" to 360000L,
                "dreamHouseBudgetInr" to 7500000L,
                "dreamCarBudgetInr" to 1400000L,
                "travelBudgetInr" to 250000L,
                "createdAt" to ts,
                "updatedAt" to ts
            )
        )

        // 7. Starter Bilingual Affirmations
        val affirmations = listOf(
            Triple("मैं हर दिन अपने लक्ष्यों की दिशा में आगे बढ़ रहा हूं।", "Discipline", "hi"),
            Triple("मैं अनुशासित हूं और अपने समय का सही उपयोग करता हूं।", "Productivity", "hi"),
            Triple("मैं अपनी आर्थिक स्थिति बेहतर बनाने के लिए सही निर्णय लेता हूं।", "Finance", "hi"),
            Triple("मैं अपने परिवार और स्वास्थ्य को प्राथमिकता देता हूं।", "Family", "hi"),
            Triple("I am committed to consistent action every single day.", "Discipline", "en"),
            Triple("I am becoming a calmer, wiser, and stronger version of myself in $year.", "Personal Growth", "en")
        )
        affirmations.forEachIndexed { idx, (text, cat, lang) ->
            batch.set(
                userRef.collection("affirmations").document("aff_${idx + 1}"),
                mapOf(
                    "userId" to uid,
                    "text" to text,
                    "category" to cat,
                    "language" to lang,
                    "favorite" to (idx == 0 || idx == 4),
                    "selectedToday" to (idx == 0 || idx == 4),
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )
        }

        // 8. Starter Wheel of Life
        val monthKey = FormatUtils.currentMonthKey(year)
        batch.set(
            userRef.collection("wheel").document(monthKey),
            mapOf(
                "userId" to uid,
                "monthKey" to monthKey,
                "health" to 7L,
                "family" to 8L,
                "relationships" to 7L,
                "career" to 7L,
                "finance" to 6L,
                "personalGrowth" to 8L,
                "spirituality" to 6L,
                "recreation" to 5L,
                "desiredHealth" to 9L,
                "desiredFamily" to 9L,
                "desiredRelationships" to 9L,
                "desiredCareer" to 9L,
                "desiredFinance" to 9L,
                "desiredPersonalGrowth" to 9L,
                "desiredSpirituality" to 8L,
                "desiredRecreation" to 8L,
                "createdAt" to ts,
                "updatedAt" to ts
            )
        )

        batch.commit().await()
    }
}
