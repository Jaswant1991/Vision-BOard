package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.FormatUtils
import com.example.data.AiCoachRepository
import com.example.data.VisionRepository
import com.example.model.*
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class VisionViewModel(
    private val repository: VisionRepository,
    private val aiRepository: AiCoachRepository,
    val currentUserId: String,
    private val initialDisplayName: String,
    private val initialYear: Int = FormatUtils.currentYear()
) : ViewModel() {

    private fun <T> Flow<T>.toUiStateFlow(initial: UiState<T> = UiState.Loading, label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing $label", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = initial
            )

    private fun <T> Flow<T>.safeStateIn(defaultValue: T, label: String): StateFlow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Stream warning ($label)", firestoreError ?: error)
            emit(defaultValue)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), defaultValue)

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId).toUiStateFlow(label = "profile")

    val activeYear: StateFlow<Int> = profileState
        .map { state ->
            val yr = (state as? UiState.Success)?.data?.activeYear?.toInt() ?: initialYear
            yr.coerceIn(2020, 2050)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), initialYear.coerceIn(2020, 2050))

    val dreams: StateFlow<List<VisionDream>> =
        repository.observeDreams(currentUserId).safeStateIn(emptyList(), "dreams")

    val manifesto: StateFlow<PersonalManifesto?> = activeYear
        .flatMapLatest { yr -> repository.observeManifesto(currentUserId, yr) }
        .safeStateIn(null, "manifesto")

    val goals: StateFlow<List<SmartGoal>> =
        repository.observeGoals(currentUserId).safeStateIn(emptyList(), "goals")

    val actions: StateFlow<List<ActionStep>> =
        repository.observeActions(currentUserId).safeStateIn(emptyList(), "actions")

    val habits: StateFlow<List<HabitItem>> =
        repository.observeHabits(currentUserId).safeStateIn(emptyList(), "habits")

    val routines: StateFlow<List<DailyRoutine>> =
        repository.observeRoutines(currentUserId).safeStateIn(emptyList(), "routines")

    val financeProfile: StateFlow<FinanceProfile?> = activeYear
        .flatMapLatest { yr -> repository.observeFinanceProfile(currentUserId, yr) }
        .safeStateIn(null, "finance_profile")

    val financeTransactions: StateFlow<List<FinanceTransaction>> =
        repository.observeFinanceTransactions(currentUserId).safeStateIn(emptyList(), "finance_transactions")

    val affirmations: StateFlow<List<AffirmationItem>> =
        repository.observeAffirmations(currentUserId).safeStateIn(emptyList(), "affirmations")

    val journals: StateFlow<List<GratitudeEntry>> =
        repository.observeJournals(currentUserId).safeStateIn(emptyList(), "journals")

    val wheelSnapshots: StateFlow<List<WheelSnapshot>> =
        repository.observeWheelSnapshots(currentUserId).safeStateIn(emptyList(), "wheel")

    val reviews: StateFlow<List<MonthlyReview>> =
        repository.observeReviews(currentUserId).safeStateIn(emptyList(), "reviews")

    val isHindi: StateFlow<Boolean> = profileState
        .map { state -> (state as? UiState.Success)?.data?.preferredLanguage == "hi" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), false)

    val isDarkTheme: StateFlow<Boolean?> = profileState
        .map { state -> (state as? UiState.Success)?.data?.darkTheme }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), null)

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val kpis: StateFlow<DashboardKpis> = combine(
        dreams,
        goals,
        actions,
        habits,
        financeProfile,
        activeYear
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val dreamList = arr[0] as List<VisionDream>
        @Suppress("UNCHECKED_CAST")
        val goalList = arr[1] as List<SmartGoal>
        @Suppress("UNCHECKED_CAST")
        val actionList = arr[2] as List<ActionStep>
        @Suppress("UNCHECKED_CAST")
        val habitList = arr[3] as List<HabitItem>
        val finance = arr[4] as FinanceProfile?
        val year = arr[5] as Int

        val todayKey = FormatUtils.todayDateKey()
        val completedGoals = goalList.count { it.status == "Completed" || it.progressPercent >= 100L }
        val inProgressGoals = goalList.count { it.status == "In Progress" && it.progressPercent < 100L }
        val pendingGoals = (goalList.size - completedGoals - inProgressGoals).coerceAtLeast(0)
        val avgGoalProgress = if (goalList.isEmpty()) 0 else goalList.map { it.progressPercent.toInt() }.average().toInt()
        val activeHabits = habitList.filter { it.active }
        val todayCompletedHabits = activeHabits.count { it.completedDates.contains(todayKey) }
        val habitPct = if (activeHabits.isEmpty()) 0 else (todayCompletedHabits * 100) / activeHabits.size
        val maxStreak = activeHabits.maxOfOrNull { FormatUtils.computeHabitStreak(it.completedDates).first } ?: 0

        val totalSavings = (finance?.emergencyFundInr ?: 0L) +
            ((finance?.monthlySavingsInr ?: 0L) + (finance?.investmentContribInr ?: 0L))
        val annualTarget = finance?.annualSavingsTargetInr ?: 0L
        val finProgress = if (annualTarget <= 0L) 0 else ((totalSavings * 100L) / annualTarget).toInt().coerceIn(0, 100)

        DashboardKpis(
            totalDreams = dreamList.size,
            totalGoals = goalList.size,
            completedGoals = completedGoals,
            inProgressGoals = inProgressGoals,
            pendingGoals = pendingGoals,
            annualProgressPercent = avgGoalProgress,
            dailyHabitCompletionPercent = habitPct,
            totalSavingsInr = totalSavings,
            financialGoalProgressPercent = finProgress,
            daysRemaining2027 = FormatUtils.daysRemainingInYear(year),
            currentConsistencyStreak = maxStreak,
            completedActionsCount = actionList.count { it.completed },
            totalActionsCount = actionList.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), DashboardKpis())

    // AI Coach State
    private val aiHistory = mutableListOf<Content>()
    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome",
                isUser = false,
                text = "Namaste! I am your My Dream Life AI Coach. Ask me to craft your Personal Manifesto, build a ₹ savings plan, create SMART goals, or review your consistency."
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _coachStreamingText = MutableStateFlow<String?>(null)
    val coachStreamingText: StateFlow<String?> = _coachStreamingText.asStateFlow()

    private val _coachLoading = MutableStateFlow(false)
    val coachLoading: StateFlow<Boolean> = _coachLoading.asStateFlow()

    private val _coachError = MutableStateFlow<String?>(null)
    val coachError: StateFlow<String?> = _coachError.asStateFlow()

    private val _aiManifestoLoading = MutableStateFlow(false)
    val aiManifestoLoading: StateFlow<Boolean> = _aiManifestoLoading.asStateFlow()

    private val _aiGoalLoading = MutableStateFlow(false)
    val aiGoalLoading: StateFlow<Boolean> = _aiGoalLoading.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureProfileAndSeedStarter(currentUserId, initialDisplayName, initialYear)
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not initialize profile." }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    private fun handleWriteResult(res: Result<Unit>, successMsg: String) {
        res.onSuccess { _toastMessage.value = successMsg }
            .onFailure { _toastMessage.value = it.localizedMessage ?: "Action failed. Please check connection." }
    }

    fun updateActiveYear(year: Int) {
        val safeYear = year.coerceIn(2020, 2050)
        viewModelScope.launch {
            handleWriteResult(
                repository.updateActiveYear(currentUserId, safeYear),
                if (isHindi.value) "विज़न वर्ष $safeYear पर अपडेट किया गया" else "Vision Board year updated to $safeYear"
            )
        }
    }

    fun updatePreferences(
        fullName: String,
        lang: String,
        dark: Boolean,
        reminders: Boolean,
        year: Int = activeYear.value
    ) {
        viewModelScope.launch {
            handleWriteResult(
                repository.updateUserPreferences(currentUserId, fullName, lang, dark, reminders, year),
                if (lang == "hi") "सेटिंग्स सहेजी गईं" else "Preferences saved"
            )
        }
    }

    fun toggleLanguage() {
        val currentProfile = (profileState.value as? UiState.Success)?.data
        val nextLang = if (currentProfile?.preferredLanguage == "hi") "en" else "hi"
        updatePreferences(
            fullName = currentProfile?.fullName ?: initialDisplayName,
            lang = nextLang,
            dark = currentProfile?.darkTheme ?: false,
            reminders = currentProfile?.remindersEnabled ?: true,
            year = activeYear.value
        )
    }

    fun toggleDarkMode(systemDark: Boolean) {
        val currentProfile = (profileState.value as? UiState.Success)?.data
        val currentDark = currentProfile?.darkTheme ?: systemDark
        updatePreferences(
            fullName = currentProfile?.fullName ?: initialDisplayName,
            lang = currentProfile?.preferredLanguage ?: "en",
            dark = !currentDark,
            reminders = currentProfile?.remindersEnabled ?: true,
            year = activeYear.value
        )
    }

    // Vision Board CRUD
    fun saveDream(dream: VisionDream) {
        viewModelScope.launch {
            if (dream.centerFocus) {
                dreams.value.filter { it.centerFocus && it.id != dream.id }.forEach { other ->
                    repository.saveDream(currentUserId, other.copy(centerFocus = false))
                }
            }
            handleWriteResult(repository.saveDream(currentUserId, dream), "Dream saved")
        }
    }

    fun setCenterDream(dream: VisionDream) {
        viewModelScope.launch {
            dreams.value.filter { it.centerFocus && it.id != dream.id }.forEach { other ->
                repository.saveDream(currentUserId, other.copy(centerFocus = false))
            }
            handleWriteResult(repository.saveDream(currentUserId, dream.copy(centerFocus = true)), "Center dream updated")
        }
    }

    fun moveDreamOrder(dream: VisionDream, delta: Int) {
        val list = dreams.value
        val idx = list.indexOfFirst { it.id == dream.id }
        val targetIdx = idx + delta
        if (idx < 0 || targetIdx !in list.indices) return
        val other = list[targetIdx]
        viewModelScope.launch {
            repository.saveDream(currentUserId, dream.copy(sortOrder = targetIdx.toLong()))
            repository.saveDream(currentUserId, other.copy(sortOrder = idx.toLong()))
        }
    }

    fun deleteDream(dreamId: String) {
        viewModelScope.launch {
            handleWriteResult(repository.deleteDream(currentUserId, dreamId), "Dream removed")
        }
    }

    // Manifesto
    fun saveManifesto(m: PersonalManifesto) {
        viewModelScope.launch {
            handleWriteResult(repository.saveManifesto(currentUserId, m), "Personal Manifesto saved")
        }
    }

    fun generateAiManifesto(current: PersonalManifesto, onResult: (String) -> Unit) {
        viewModelScope.launch {
            _aiManifestoLoading.value = true
            try {
                val yr = activeYear.value
                val text = aiRepository.streamManifestoDraft(current, isHindi.value, yr) { partial ->
                    onResult(partial)
                }
                if (text.isNotBlank()) {
                    onResult(text)
                    repository.saveManifesto(currentUserId, current.copy(year = yr.toLong(), manifestoText = text))
                    _toastMessage.value = "AI Manifesto generated & saved"
                } else {
                    _toastMessage.value = "AI returned an empty manifesto."
                }
            } catch (e: TimeoutCancellationException) {
                _toastMessage.value = "AI Manifesto request timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI manifesto generation failed", e)
                _toastMessage.value = e.localizedMessage ?: "AI Manifesto generation failed."
            } finally {
                _aiManifestoLoading.value = false
            }
        }
    }

    // Goals & Actions
    fun saveGoal(goal: SmartGoal) {
        viewModelScope.launch {
            handleWriteResult(repository.saveGoal(currentUserId, goal), "SMART Goal saved")
        }
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            handleWriteResult(repository.deleteGoal(currentUserId, goalId), "Goal deleted")
        }
    }

    fun generateAiSmartGoal(dreamId: String, dreamTitle: String, idea: String) {
        viewModelScope.launch {
            _aiGoalLoading.value = true
            try {
                val generated = aiRepository.generateStructuredSmartGoal(dreamTitle, idea, isHindi.value, activeYear.value)
                repository.saveGoal(currentUserId, generated.copy(dreamId = dreamId))
                _toastMessage.value = "AI SMART Goal created!"
            } catch (e: TimeoutCancellationException) {
                _toastMessage.value = "AI SMART Goal timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI goal generation failed", e)
                _toastMessage.value = e.localizedMessage ?: "AI Goal generation failed."
            } finally {
                _aiGoalLoading.value = false
            }
        }
    }

    fun saveAction(action: ActionStep) {
        viewModelScope.launch {
            handleWriteResult(repository.saveAction(currentUserId, action), "Action step saved")
        }
    }

    fun toggleAction(action: ActionStep) {
        viewModelScope.launch {
            repository.toggleActionCompleted(currentUserId, action.id, !action.completed)
        }
    }

    fun deleteAction(actionId: String) {
        viewModelScope.launch {
            handleWriteResult(repository.deleteAction(currentUserId, actionId), "Action removed")
        }
    }

    // Habits & Daily Routine
    fun saveHabit(habit: HabitItem) {
        viewModelScope.launch {
            handleWriteResult(repository.saveHabit(currentUserId, habit), "Habit saved")
        }
    }

    fun toggleHabitDate(habit: HabitItem, dateKey: String) {
        viewModelScope.launch {
            repository.toggleHabitDate(currentUserId, habit, dateKey)
        }
    }

    fun deleteHabit(habitId: String) {
        viewModelScope.launch {
            handleWriteResult(repository.deleteHabit(currentUserId, habitId), "Habit deleted")
        }
    }

    fun saveRoutine(routine: DailyRoutine) {
        viewModelScope.launch {
            handleWriteResult(repository.saveRoutine(currentUserId, routine), "Daily Routine saved")
        }
    }

    // Finance
    fun saveFinanceProfile(fp: FinanceProfile) {
        viewModelScope.launch {
            handleWriteResult(repository.saveFinanceProfile(currentUserId, fp, activeYear.value), "Financial plan updated")
        }
    }

    fun addFinanceTx(tx: FinanceTransaction) {
        viewModelScope.launch {
            handleWriteResult(repository.addFinanceTransaction(currentUserId, tx), "Transaction logged")
        }
    }

    fun deleteFinanceTx(txId: String) {
        viewModelScope.launch {
            handleWriteResult(repository.deleteFinanceTransaction(currentUserId, txId), "Transaction deleted")
        }
    }

    // Affirmations & Journal
    fun saveAffirmation(item: AffirmationItem) {
        viewModelScope.launch {
            handleWriteResult(repository.saveAffirmation(currentUserId, item), "Affirmation saved")
        }
    }

    fun deleteAffirmation(affId: String) {
        viewModelScope.launch {
            handleWriteResult(repository.deleteAffirmation(currentUserId, affId), "Affirmation deleted")
        }
    }

    fun saveJournal(entry: GratitudeEntry) {
        viewModelScope.launch {
            handleWriteResult(repository.saveJournal(currentUserId, entry), "Gratitude entry saved")
        }
    }

    // Wheel of Life & Monthly Review
    fun saveWheel(wheel: WheelSnapshot) {
        viewModelScope.launch {
            handleWriteResult(repository.saveWheel(currentUserId, wheel), "Wheel of Life updated")
        }
    }

    fun saveReview(review: MonthlyReview) {
        viewModelScope.launch {
            handleWriteResult(repository.saveReview(currentUserId, review), "Monthly Review saved")
        }
    }

    // AI Coach Chat
    fun sendCoachMessage(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _coachLoading.value) return

        _coachError.value = null
        _coachLoading.value = true
        _coachStreamingText.value = ""
        val userMsg = ChatMessage(id = "u_${System.currentTimeMillis()}", isUser = true, text = clean)
        _chatMessages.value = _chatMessages.value + userMsg

        val kpi = kpis.value
        val yr = activeYear.value
        val pendingGoalsList = goals.value.filter { it.progressPercent < 100L }.take(5).joinToString("; ") { "${it.goalName} (${it.progressPercent}%)" }
        val contextSummary = buildString {
            appendLine("Active Vision Board Year: $yr")
            appendLine("Total Dreams: ${kpi.totalDreams}, Total Goals: ${kpi.totalGoals}, Completed: ${kpi.completedGoals}")
            appendLine("Annual Progress: ${kpi.annualProgressPercent}%, Habit Completion Today: ${kpi.dailyHabitCompletionPercent}%, Streak: ${kpi.currentConsistencyStreak}d")
            appendLine("Savings: ${FormatUtils.formatInr(kpi.totalSavingsInr)} (${kpi.financialGoalProgressPercent}% of target)")
            appendLine("Pending Goals: ${pendingGoalsList.ifBlank { "None" }}")
        }

        viewModelScope.launch {
            try {
                val reply = aiRepository.streamCoachReply(
                    history = aiHistory.toList(),
                    userMessage = clean,
                    userContextSummary = contextSummary
                ) { partial ->
                    _coachStreamingText.value = partial
                }
                if (reply.isNotBlank()) {
                    aiHistory.add(content("user") { text(clean) })
                    aiHistory.add(content("model") { text(reply) })
                    _chatMessages.value = _chatMessages.value + ChatMessage(
                        id = "m_${System.currentTimeMillis()}",
                        isUser = false,
                        text = reply
                    )
                } else {
                    _coachError.value = "AI Coach returned an empty response."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Coach timed out", e)
                _coachError.value = "Request timed out. Please try a shorter prompt or retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Coach failed", e)
                _coachError.value = e.localizedMessage ?: "AI Coach failed to respond."
            } finally {
                _coachStreamingText.value = null
                _coachLoading.value = false
            }
        }
    }

    private companion object {
        const val TAG = "VisionVM"
    }
}
