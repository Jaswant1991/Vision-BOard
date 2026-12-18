package com.example.data

import android.content.Context
import com.example.R
import com.example.core.FormatUtils
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.model.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class VisionRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireVerifiedUid(expectedUid: String): String {
        val uid = auth.currentUser?.uid
            ?: error("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUid) { "Signed-in user changed; refusing cross-user write." }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeProfile(uid: String): Flow<UserProfile?> =
        userDoc(uid).snapshots()
            .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeDreams(uid: String): Flow<List<VisionDream>> =
        userDoc(uid).collection("dreams").snapshots()
            .map { snap ->
                snap.toObjects(VisionDream::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareByDescending<VisionDream> { it.centerFocus }.thenBy { it.sortOrder })
            }

    fun observeManifesto(uid: String, year: Int): Flow<PersonalManifesto?> =
        userDoc(uid).collection("manifestos").document(year.toString()).snapshots()
            .map { it.toObject(PersonalManifesto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeGoals(uid: String): Flow<List<SmartGoal>> =
        userDoc(uid).collection("goals").snapshots()
            .map { snap ->
                snap.toObjects(SmartGoal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.progressPercent }
            }

    fun observeActions(uid: String): Flow<List<ActionStep>> =
        userDoc(uid).collection("actions").snapshots()
            .map { snap ->
                snap.toObjects(ActionStep::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.completed }
            }

    fun observeHabits(uid: String): Flow<List<HabitItem>> =
        userDoc(uid).collection("habits").snapshots()
            .map { snap ->
                snap.toObjects(HabitItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeRoutines(uid: String): Flow<List<DailyRoutine>> =
        userDoc(uid).collection("routines").snapshots()
            .map { snap ->
                snap.toObjects(DailyRoutine::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.dateKey }
            }

    fun observeFinanceProfile(uid: String, year: Int): Flow<FinanceProfile?> =
        userDoc(uid).collection("finance_profile").document(year.toString()).snapshots()
            .map { it.toObject(FinanceProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeFinanceTransactions(uid: String): Flow<List<FinanceTransaction>> =
        userDoc(uid).collection("finance_transactions").snapshots()
            .map { snap ->
                snap.toObjects(FinanceTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.dateStr }
            }

    fun observeAffirmations(uid: String): Flow<List<AffirmationItem>> =
        userDoc(uid).collection("affirmations").snapshots()
            .map { snap ->
                snap.toObjects(AffirmationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeJournals(uid: String): Flow<List<GratitudeEntry>> =
        userDoc(uid).collection("journals").snapshots()
            .map { snap ->
                snap.toObjects(GratitudeEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.dateKey }
            }

    fun observeWheelSnapshots(uid: String): Flow<List<WheelSnapshot>> =
        userDoc(uid).collection("wheel").snapshots()
            .map { snap ->
                snap.toObjects(WheelSnapshot::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.monthKey }
            }

    fun observeReviews(uid: String): Flow<List<MonthlyReview>> =
        userDoc(uid).collection("reviews").snapshots()
            .map { snap ->
                snap.toObjects(MonthlyReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.monthKey }
            }

    suspend fun ensureProfileAndSeedStarter(
        uid: String,
        displayName: String,
        initialYear: Int = FormatUtils.currentYear()
    ): Result<Unit> =
        safeWrite(OperationType.WRITE, "users/$uid") {
            val verifiedUid = requireVerifiedUid(uid)
            val safeYear = initialYear.coerceIn(2020, 2050).toLong()
            val snap = userDoc(verifiedUid).get().await()
            if (!snap.exists()) {
                val cleanName = displayName.ifBlank { "Dreamer" }.take(100)
                val profilePayload = mapOf(
                    "userId" to verifiedUid,
                    "fullName" to cleanName,
                    "preferredLanguage" to "en",
                    "darkTheme" to false,
                    "remindersEnabled" to true,
                    "seededStarterData" to true,
                    "activeYear" to safeYear,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userDoc(verifiedUid).set(profilePayload).await()
                StarterSeeder.seedAll(db, verifiedUid, cleanName, safeYear.toInt())
            } else {
                val seeded = snap.getBoolean("seededStarterData") ?: false
                val hasActiveYear = snap.getLong("activeYear") != null
                val targetYear = (snap.getLong("activeYear") ?: safeYear).coerceIn(2020L, 2050L)
                if (!seeded) {
                    val cleanName = snap.getString("fullName")?.ifBlank { displayName } ?: displayName
                    StarterSeeder.seedAll(db, verifiedUid, cleanName.ifBlank { "Dreamer" }, targetYear.toInt())
                    userDoc(verifiedUid).update(
                        mapOf(
                            "seededStarterData" to true,
                            "activeYear" to targetYear,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else if (!hasActiveYear) {
                    userDoc(verifiedUid).update(
                        mapOf(
                            "activeYear" to targetYear,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
        }

    suspend fun updateActiveYear(uid: String, year: Int): Result<Unit> =
        safeWrite(OperationType.UPDATE, "users/$uid") {
            val verifiedUid = requireVerifiedUid(uid)
            val safeYear = year.coerceIn(2020, 2050).toLong()
            userDoc(verifiedUid).update(
                mapOf(
                    "activeYear" to safeYear,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun updateUserPreferences(
        uid: String,
        fullName: String,
        preferredLanguage: String,
        darkTheme: Boolean,
        remindersEnabled: Boolean,
        activeYear: Int = FormatUtils.currentYear()
    ): Result<Unit> = safeWrite(OperationType.UPDATE, "users/$uid") {
        val verifiedUid = requireVerifiedUid(uid)
        val lang = if (preferredLanguage == "hi") "hi" else "en"
        userDoc(verifiedUid).update(
            mapOf(
                "fullName" to fullName.trim().ifBlank { "Dreamer" }.take(100),
                "preferredLanguage" to lang,
                "darkTheme" to darkTheme,
                "remindersEnabled" to remindersEnabled,
                "activeYear" to activeYear.coerceIn(2020, 2050).toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun saveDream(uid: String, dream: VisionDream): Result<Unit> {
        val isNew = dream.id.isBlank()
        val col = userDoc(uid).collection("dreams")
        val docRef = if (isNew) col.document() else col.document(dream.id)
        return safeWrite(if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path) {
            val verifiedUid = requireVerifiedUid(uid)
            val title = dream.title.trim().take(120)
            require(title.isNotEmpty()) { "Dream title is required." }
            val priority = if (dream.priority in VisionConstants.PRIORITIES) dream.priority else "High"
            val status = if (dream.status in VisionConstants.DREAM_STATUSES) dream.status else "Visualizing"
            val progress = dream.progressPercent.coerceIn(0L, 100L)

            if (isNew) {
                docRef.set(
                    mapOf(
                        "userId" to verifiedUid,
                        "title" to title,
                        "category" to dream.category.take(60).ifBlank { "Lifestyle" },
                        "imageUri" to dream.imageUri.take(1500),
                        "whyImportant" to dream.whyImportant.take(600),
                        "affirmation" to dream.affirmation.take(300),
                        "targetDate" to dream.targetDate.take(30),
                        "estimatedAmountInr" to dream.estimatedAmountInr.coerceIn(0L, 10_000_000_000L),
                        "priority" to priority,
                        "status" to status,
                        "progressPercent" to progress,
                        "centerFocus" to dream.centerFocus,
                        "sortOrder" to dream.sortOrder.coerceIn(0L, 10_000L),
                        "cardTintHex" to dream.cardTintHex.take(16),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to title,
                        "category" to dream.category.take(60).ifBlank { "Lifestyle" },
                        "imageUri" to dream.imageUri.take(1500),
                        "whyImportant" to dream.whyImportant.take(600),
                        "affirmation" to dream.affirmation.take(300),
                        "targetDate" to dream.targetDate.take(30),
                        "estimatedAmountInr" to dream.estimatedAmountInr.coerceIn(0L, 10_000_000_000L),
                        "priority" to priority,
                        "status" to status,
                        "progressPercent" to progress,
                        "centerFocus" to dream.centerFocus,
                        "sortOrder" to dream.sortOrder.coerceIn(0L, 10_000L),
                        "cardTintHex" to dream.cardTintHex.take(16),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    suspend fun deleteDream(uid: String, dreamId: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "users/$uid/dreams/$dreamId") {
            val verifiedUid = requireVerifiedUid(uid)
            require(dreamId.isNotBlank())
            userDoc(verifiedUid).collection("dreams").document(dreamId).delete().await()
        }

    suspend fun saveManifesto(uid: String, manifesto: PersonalManifesto): Result<Unit> {
        val safeYear = manifesto.year.coerceIn(2020L, 2050L)
        val docRef = userDoc(uid).collection("manifestos").document(safeYear.toString())
        return safeWrite(OperationType.WRITE, docRef.path) {
            val verifiedUid = requireVerifiedUid(uid)
            val snap = docRef.get().await()
            val fields = mapOf(
                "year" to safeYear,
                "whoAmI" to manifesto.whoAmI.take(1000),
                "personToBecome" to manifesto.personToBecome.take(1000),
                "lifePurpose" to manifesto.lifePurpose.take(1000),
                "coreValues" to manifesto.coreValues.take(1000),
                "familyVision" to manifesto.familyVision.take(1000),
                "careerVision" to manifesto.careerVision.take(1000),
                "financialDefinition" to manifesto.financialDefinition.take(1000),
                "habitsToQuit" to manifesto.habitsToQuit.take(1000),
                "habitsToBuild" to manifesto.habitsToBuild.take(1000),
                "yearEndVision" to manifesto.yearEndVision.take(1000),
                "manifestoText" to manifesto.manifestoText.take(6000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                docRef.update(fields).await()
            } else {
                docRef.set(fields + mapOf("userId" to verifiedUid, "createdAt" to FieldValue.serverTimestamp())).await()
            }
        }
    }

    suspend fun saveGoal(uid: String, goal: SmartGoal): Result<Unit> {
        val isNew = goal.id.isBlank()
        val col = userDoc(uid).collection("goals")
        val docRef = if (isNew) col.document() else col.document(goal.id)
        return safeWrite(if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path) {
            val verifiedUid = requireVerifiedUid(uid)
            val name = goal.goalName.trim().take(140)
            require(name.isNotEmpty()) { "Goal name is required." }
            val computedPct = FormatUtils.calculateSmartProgress(goal.startValue, goal.targetValue, goal.currentValue).toLong()
            val status = if (computedPct >= 100L) "Completed" else if (goal.status in VisionConstants.GOAL_STATUSES) goal.status else "In Progress"
            val common = mapOf(
                "dreamId" to goal.dreamId.take(128),
                "goalName" to name,
                "category" to goal.category.take(60).ifBlank { "Personal Growth" },
                "startValue" to goal.startValue,
                "targetValue" to goal.targetValue,
                "currentValue" to goal.currentValue,
                "unit" to goal.unit.take(40),
                "startDate" to goal.startDate.take(30),
                "targetDate" to goal.targetDate.take(30),
                "priority" to (if (goal.priority in VisionConstants.PRIORITIES) goal.priority else "High"),
                "whyMatters" to goal.whyMatters.take(800),
                "challenges" to goal.challenges.take(800),
                "resources" to goal.resources.take(800),
                "actionPlan" to goal.actionPlan.take(1200),
                "remarks" to goal.remarks.take(600),
                "status" to status,
                "progressPercent" to computedPct,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                docRef.set(common + mapOf("userId" to verifiedUid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                docRef.update(common).await()
            }
        }
    }

    suspend fun deleteGoal(uid: String, goalId: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "users/$uid/goals/$goalId") {
            val verifiedUid = requireVerifiedUid(uid)
            require(goalId.isNotBlank())
            userDoc(verifiedUid).collection("goals").document(goalId).delete().await()
        }

    suspend fun saveAction(uid: String, action: ActionStep): Result<Unit> {
        val isNew = action.id.isBlank()
        val col = userDoc(uid).collection("actions")
        val docRef = if (isNew) col.document() else col.document(action.id)
        return safeWrite(if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path) {
            val verifiedUid = requireVerifiedUid(uid)
            val title = action.title.trim().take(160)
            require(title.isNotEmpty()) { "Action title is required." }
            val common = mapOf(
                "goalId" to action.goalId.take(128),
                "title" to title,
                "frequency" to (if (action.frequency in VisionConstants.ACTION_FREQUENCIES) action.frequency else "Daily"),
                "dueDate" to action.dueDate.take(30),
                "priority" to (if (action.priority in VisionConstants.PRIORITIES) action.priority else "Medium"),
                "completed" to action.completed,
                "notes" to action.notes.take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                docRef.set(common + mapOf("userId" to verifiedUid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                docRef.update(common).await()
            }
        }
    }

    suspend fun toggleActionCompleted(uid: String, actionId: String, completed: Boolean): Result<Unit> =
        safeWrite(OperationType.UPDATE, "users/$uid/actions/$actionId") {
            val verifiedUid = requireVerifiedUid(uid)
            require(actionId.isNotBlank())
            userDoc(verifiedUid).collection("actions").document(actionId).update(
                mapOf("completed" to completed, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }

    suspend fun deleteAction(uid: String, actionId: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "users/$uid/actions/$actionId") {
            val verifiedUid = requireVerifiedUid(uid)
            require(actionId.isNotBlank())
            userDoc(verifiedUid).collection("actions").document(actionId).delete().await()
        }

    suspend fun saveHabit(uid: String, habit: HabitItem): Result<Unit> {
        val isNew = habit.id.isBlank()
        val col = userDoc(uid).collection("habits")
        val docRef = if (isNew) col.document() else col.document(habit.id)
        return safeWrite(if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path) {
            val verifiedUid = requireVerifiedUid(uid)
            val name = habit.name.trim().take(120)
            require(name.isNotEmpty()) { "Habit name is required." }
            val dates = habit.completedDates.distinct().takeLast(400)
            val common = mapOf(
                "name" to name,
                "category" to habit.category.take(60).ifBlank { "Discipline" },
                "targetDaysPerWeek" to habit.targetDaysPerWeek.coerceIn(1L, 7L),
                "completedDates" to dates,
                "active" to habit.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                docRef.set(common + mapOf("userId" to verifiedUid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                docRef.update(common).await()
            }
        }
    }

    suspend fun toggleHabitDate(uid: String, habit: HabitItem, dateKey: String): Result<Unit> {
        val updatedDates = if (habit.completedDates.contains(dateKey)) {
            habit.completedDates - dateKey
        } else {
            (habit.completedDates + dateKey).distinct().takeLast(400)
        }
        return saveHabit(uid, habit.copy(completedDates = updatedDates))
    }

    suspend fun deleteHabit(uid: String, habitId: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "users/$uid/habits/$habitId") {
            val verifiedUid = requireVerifiedUid(uid)
            require(habitId.isNotBlank())
            userDoc(verifiedUid).collection("habits").document(habitId).delete().await()
        }

    suspend fun saveRoutine(uid: String, routine: DailyRoutine): Result<Unit> {
        val key = routine.dateKey.ifBlank { FormatUtils.todayDateKey() }
        val docRef = userDoc(uid).collection("routines").document(key)
        return safeWrite(OperationType.WRITE, docRef.path) {
            val verifiedUid = requireVerifiedUid(uid)
            val checks = listOf(
                routine.morningVisionViewed,
                routine.manifestoRead,
                routine.affirmationsRead,
                routine.gratitudePracticed,
                routine.actionCommitted,
                routine.eveningReviewed
            )
            val pct = (checks.count { it } * 100 / checks.size).toLong()
            val snap = docRef.get().await()
            val mutableFields = mapOf(
                "morningVisionViewed" to routine.morningVisionViewed,
                "manifestoRead" to routine.manifestoRead,
                "affirmationsRead" to routine.affirmationsRead,
                "gratitudePracticed" to routine.gratitudePracticed,
                "actionCommitted" to routine.actionCommitted,
                "topPriorities" to routine.topPriorities.take(500),
                "eveningReviewed" to routine.eveningReviewed,
                "lessonsLearned" to routine.lessonsLearned.take(800),
                "tomorrowPlan" to routine.tomorrowPlan.take(800),
                "completionPercent" to pct,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                docRef.update(mutableFields).await()
            } else {
                docRef.set(
                    mutableFields + mapOf(
                        "userId" to verifiedUid,
                        "dateKey" to key,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    suspend fun saveFinanceProfile(uid: String, fp: FinanceProfile, year: Int = FormatUtils.currentYear()): Result<Unit> {
        val safeYear = year.coerceIn(2020, 2050)
        val docRef = userDoc(uid).collection("finance_profile").document(safeYear.toString())
        return safeWrite(OperationType.WRITE, docRef.path) {
            val verifiedUid = requireVerifiedUid(uid)
            val snap = docRef.get().await()
            val clamp: (Long) -> Long = { it.coerceIn(0L, 10_000_000_000L) }
            val fields = mapOf(
                "monthlyIncomeInr" to clamp(fp.monthlyIncomeInr),
                "additionalIncomeInr" to clamp(fp.additionalIncomeInr),
                "monthlyExpensesInr" to clamp(fp.monthlyExpensesInr),
                "emiInr" to clamp(fp.emiInr),
                "totalDebtInr" to clamp(fp.totalDebtInr),
                "debtPaidInr" to clamp(fp.debtPaidInr),
                "monthlySavingsInr" to clamp(fp.monthlySavingsInr),
                "emergencyFundInr" to clamp(fp.emergencyFundInr),
                "investmentContribInr" to clamp(fp.investmentContribInr),
                "annualSavingsTargetInr" to clamp(fp.annualSavingsTargetInr),
                "dreamHouseBudgetInr" to clamp(fp.dreamHouseBudgetInr),
                "dreamCarBudgetInr" to clamp(fp.dreamCarBudgetInr),
                "travelBudgetInr" to clamp(fp.travelBudgetInr),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                docRef.update(fields).await()
            } else {
                docRef.set(fields + mapOf("userId" to verifiedUid, "createdAt" to FieldValue.serverTimestamp())).await()
            }
        }
    }

    suspend fun addFinanceTransaction(uid: String, tx: FinanceTransaction): Result<Unit> {
        val docRef = userDoc(uid).collection("finance_transactions").document()
        return safeWrite(OperationType.CREATE, docRef.path) {
            val verifiedUid = requireVerifiedUid(uid)
            val type = if (tx.txType in VisionConstants.FINANCE_TX_TYPES) tx.txType else "Saving"
            docRef.set(
                mapOf(
                    "userId" to verifiedUid,
                    "dateStr" to tx.dateStr.ifBlank { FormatUtils.todayDisplayDate() }.take(30),
                    "monthKey" to tx.monthKey.ifBlank { FormatUtils.currentMonthKey() }.take(20),
                    "txType" to type,
                    "category" to tx.category.ifBlank { "General" }.take(60),
                    "amountInr" to tx.amountInr.coerceIn(0L, 10_000_000_000L),
                    "remarks" to tx.remarks.take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun deleteFinanceTransaction(uid: String, txId: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "users/$uid/finance_transactions/$txId") {
            val verifiedUid = requireVerifiedUid(uid)
            require(txId.isNotBlank())
            userDoc(verifiedUid).collection("finance_transactions").document(txId).delete().await()
        }

    suspend fun saveAffirmation(uid: String, item: AffirmationItem): Result<Unit> {
        val isNew = item.id.isBlank()
        val col = userDoc(uid).collection("affirmations")
        val docRef = if (isNew) col.document() else col.document(item.id)
        return safeWrite(if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path) {
            val verifiedUid = requireVerifiedUid(uid)
            val txt = item.text.trim().take(400)
            require(txt.isNotEmpty()) { "Affirmation text is required." }
            val common = mapOf(
                "text" to txt,
                "category" to item.category.take(50).ifBlank { "Discipline" },
                "language" to (if (item.language == "hi") "hi" else "en"),
                "favorite" to item.favorite,
                "selectedToday" to item.selectedToday,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                docRef.set(common + mapOf("userId" to verifiedUid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                docRef.update(common).await()
            }
        }
    }

    suspend fun deleteAffirmation(uid: String, affId: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "users/$uid/affirmations/$affId") {
            val verifiedUid = requireVerifiedUid(uid)
            require(affId.isNotBlank())
            userDoc(verifiedUid).collection("affirmations").document(affId).delete().await()
        }

    suspend fun saveJournal(uid: String, entry: GratitudeEntry): Result<Unit> {
        val key = entry.dateKey.ifBlank { FormatUtils.todayDateKey() }
        val docRef = userDoc(uid).collection("journals").document(key)
        return safeWrite(OperationType.WRITE, docRef.path) {
            val verifiedUid = requireVerifiedUid(uid)
            val snap = docRef.get().await()
            val fields = mapOf(
                "gratitude1" to entry.gratitude1.take(600),
                "gratitude2" to entry.gratitude2.take(600),
                "gratitude3" to entry.gratitude3.take(600),
                "goodDoneToday" to entry.goodDoneToday.take(600),
                "learnedToday" to entry.learnedToday.take(600),
                "biggestWin" to entry.biggestWin.take(600),
                "betterTomorrow" to entry.betterTomorrow.take(600),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                docRef.update(fields).await()
            } else {
                docRef.set(fields + mapOf("userId" to verifiedUid, "dateKey" to key, "createdAt" to FieldValue.serverTimestamp())).await()
            }
        }
    }

    suspend fun saveWheel(uid: String, wheel: WheelSnapshot): Result<Unit> {
        val key = wheel.monthKey.ifBlank { FormatUtils.currentMonthKey() }
        val docRef = userDoc(uid).collection("wheel").document(key)
        return safeWrite(OperationType.WRITE, docRef.path) {
            val verifiedUid = requireVerifiedUid(uid)
            val snap = docRef.get().await()
            val s: (Long) -> Long = { it.coerceIn(1L, 10L) }
            val fields = mapOf(
                "health" to s(wheel.health),
                "family" to s(wheel.family),
                "relationships" to s(wheel.relationships),
                "career" to s(wheel.career),
                "finance" to s(wheel.finance),
                "personalGrowth" to s(wheel.personalGrowth),
                "spirituality" to s(wheel.spirituality),
                "recreation" to s(wheel.recreation),
                "desiredHealth" to s(wheel.desiredHealth),
                "desiredFamily" to s(wheel.desiredFamily),
                "desiredRelationships" to s(wheel.desiredRelationships),
                "desiredCareer" to s(wheel.desiredCareer),
                "desiredFinance" to s(wheel.desiredFinance),
                "desiredPersonalGrowth" to s(wheel.desiredPersonalGrowth),
                "desiredSpirituality" to s(wheel.desiredSpirituality),
                "desiredRecreation" to s(wheel.desiredRecreation),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                docRef.update(fields).await()
            } else {
                docRef.set(fields + mapOf("userId" to verifiedUid, "monthKey" to key, "createdAt" to FieldValue.serverTimestamp())).await()
            }
        }
    }

    suspend fun saveReview(uid: String, review: MonthlyReview): Result<Unit> {
        val key = review.monthKey.ifBlank { FormatUtils.currentMonthKey() }
        val docRef = userDoc(uid).collection("reviews").document(key)
        return safeWrite(OperationType.WRITE, docRef.path) {
            val verifiedUid = requireVerifiedUid(uid)
            val snap = docRef.get().await()
            val fields = mapOf(
                "achievements" to review.achievements.take(1000),
                "goalsCompleted" to review.goalsCompleted.take(1000),
                "goalsMissed" to review.goalsMissed.take(1000),
                "newSkillLearned" to review.newSkillLearned.take(1000),
                "biggestChallenge" to review.biggestChallenge.take(1000),
                "keyLearning" to review.keyLearning.take(1000),
                "nextMonthPriorities" to review.nextMonthPriorities.take(1000),
                "savingsAmountInr" to review.savingsAmountInr.coerceIn(0L, 10_000_000_000L),
                "performanceScore" to review.performanceScore.coerceIn(0L, 100L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                docRef.update(fields).await()
            } else {
                docRef.set(fields + mapOf("userId" to verifiedUid, "monthKey" to key, "createdAt" to FieldValue.serverTimestamp())).await()
            }
        }
    }

    private suspend inline fun safeWrite(
        op: OperationType,
        path: String,
        crossinline block: suspend () -> Unit
    ): Result<Unit> = try {
        block()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, op, path)
        Result.failure(e)
    }
}
