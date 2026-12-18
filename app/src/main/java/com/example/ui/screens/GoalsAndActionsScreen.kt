package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.core.FormatUtils
import com.example.model.*
import com.example.ui.components.EmptyStateBanner
import com.example.ui.theme.*

@Composable
fun GoalsAndActionsScreen(
    isHindi: Boolean,
    activeYear: Int = FormatUtils.currentYear(),
    initialTab: Int = 0,
    dreams: List<VisionDream>,
    goals: List<SmartGoal>,
    actions: List<ActionStep>,
    aiGoalLoading: Boolean,
    onSaveGoal: (SmartGoal) -> Unit,
    onDeleteGoal: (String) -> Unit,
    onGenerateAiGoal: (String, String, String) -> Unit,
    onSaveAction: (ActionStep) -> Unit,
    onToggleAction: (ActionStep) -> Unit,
    onDeleteAction: (String) -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var editingGoal by remember { mutableStateOf<SmartGoal?>(null) }
    var showAiGoalDialog by remember { mutableStateOf(false) }
    var editingAction by remember { mutableStateOf<ActionStep?>(null) }
    var selectedFrequencyFilter by remember { mutableStateOf("All") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("goals_actions_screen")
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(if (isHindi) "SMART लक्ष्य (${goals.size})" else "SMART Goals (${goals.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(if (isHindi) "एक्शन प्लानर (${actions.size})" else "Action Planner (${actions.size})") }
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                editingGoal = SmartGoal(
                                    startDate = FormatUtils.yearStartDisplayDate(activeYear),
                                    targetDate = FormatUtils.yearEndDisplayDate(activeYear)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("add_smart_goal_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (isHindi) "नया लक्ष्य" else "New SMART Goal")
                        }
                        OutlinedButton(
                            onClick = { showAiGoalDialog = true },
                            enabled = !aiGoalLoading,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ai_smart_goal_btn")
                        ) {
                            if (aiGoalLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(if (isHindi) "AI लक्ष्य" else "AI SMART Goal")
                            }
                        }
                    }
                }

                if (goals.isEmpty()) {
                    item {
                        EmptyStateBanner(
                            icon = Icons.Default.Flag,
                            title = if (isHindi) "अभी कोई SMART Goal नहीं है" else "No SMART Goals Yet",
                            description = if (isHindi) "हर बड़े सपने को मापने योग्य और समयबद्ध लक्ष्य में बदलें।" else "Convert a dream into a measurable $activeYear milestone."
                        )
                    }
                } else {
                    items(goals, key = { it.id }) { goal ->
                        val linkedDream = dreams.firstOrNull { it.id == goal.dreamId }?.title
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(goal.goalName, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "${goal.category} • ${goal.priority}" + (if (linkedDream != null) " • $linkedDream" else ""),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    AssistChip(onClick = { editingGoal = goal }, label = { Text("${goal.progressPercent}%") })
                                }

                                Text(
                                    "${goal.currentValue} / ${goal.targetValue} ${goal.unit}  •  Target: ${goal.targetDate}  •  ${goal.status}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LinearProgressIndicator(
                                    progress = { (goal.progressPercent.toInt().coerceIn(0, 100)) / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = if (goal.progressPercent >= 100L) EmeraldBright else RoyalPurpleLight
                                )
                                if (goal.actionPlan.isNotBlank()) {
                                    Text(goal.actionPlan, style = MaterialTheme.typography.bodySmall)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = {
                                        editingAction = ActionStep(
                                            goalId = goal.id,
                                            frequency = "Weekly",
                                            dueDate = FormatUtils.yearEndDisplayDate(activeYear)
                                        )
                                        selectedTab = 1
                                    }) {
                                        Text("+ Action")
                                    }
                                    IconButton(onClick = { editingGoal = goal }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit goal", modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { onDeleteGoal(goal.id) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete goal", tint = CoralRed, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedFrequencyFilter == "All",
                            onClick = { selectedFrequencyFilter = "All" },
                            label = { Text("All") }
                        )
                        VisionConstants.ACTION_FREQUENCIES.forEach { freq ->
                            FilterChip(
                                selected = selectedFrequencyFilter == freq,
                                onClick = { selectedFrequencyFilter = freq },
                                label = { Text(freq) }
                            )
                        }
                    }
                }
                item {
                    Button(
                        onClick = { editingAction = ActionStep(dueDate = FormatUtils.yearEndDisplayDate(activeYear)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("add_action_step_btn")
                    ) {
                        Icon(Icons.Default.AddTask, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (isHindi) "+ नया कार्य जोड़ें" else "+ Add Dream-to-Action Step")
                    }
                }
                val filteredActions = if (selectedFrequencyFilter == "All") actions
                else actions.filter { it.frequency == selectedFrequencyFilter }

                if (filteredActions.isEmpty()) {
                    item {
                        EmptyStateBanner(
                            icon = Icons.Default.Checklist,
                            title = if (isHindi) "कोई कार्य नहीं मिला" else "No Actions Yet",
                            description = if (isHindi) "वार्षिक से दैनिक कार्यों में अपने लक्ष्य विभाजित करें।" else "Break goals into Annual, Quarterly, Monthly, Weekly, and Daily steps."
                        )
                    }
                } else {
                    items(filteredActions, key = { it.id }) { action ->
                        val goalTitle = goals.firstOrNull { it.id == action.goalId }?.goalName
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = action.completed,
                                    onCheckedChange = { onToggleAction(action) }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = action.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        textDecoration = if (action.completed) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Text(
                                        text = "${action.frequency} • ${action.priority} • Due: ${action.dueDate}" +
                                            (if (goalTitle != null) " • $goalTitle" else ""),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteAction(action.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete action", tint = CoralRed, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingGoal != null) {
        SmartGoalEditorDialog(
            initial = editingGoal!!,
            dreams = dreams,
            onDismiss = { editingGoal = null },
            onSave = { updated ->
                onSaveGoal(updated)
                editingGoal = null
            }
        )
    }

    if (showAiGoalDialog) {
        AiSmartGoalDialog(
            activeYear = activeYear,
            dreams = dreams,
            onDismiss = { showAiGoalDialog = false },
            onGenerate = { dreamId, dreamTitle, idea ->
                onGenerateAiGoal(dreamId, dreamTitle, idea)
                showAiGoalDialog = false
            }
        )
    }

    if (editingAction != null) {
        ActionEditorDialog(
            initial = editingAction!!,
            goals = goals,
            onDismiss = { editingAction = null },
            onSave = { updated ->
                onSaveAction(updated)
                editingAction = null
            }
        )
    }
}

@Composable
private fun SmartGoalEditorDialog(
    initial: SmartGoal,
    dreams: List<VisionDream>,
    onDismiss: () -> Unit,
    onSave: (SmartGoal) -> Unit
) {
    var goalName by remember { mutableStateOf(initial.goalName) }
    var dreamId by remember { mutableStateOf(initial.dreamId) }
    var category by remember { mutableStateOf(initial.category) }
    var startStr by remember { mutableStateOf(initial.startValue.toString()) }
    var targetStr by remember { mutableStateOf(initial.targetValue.toString()) }
    var currentStr by remember { mutableStateOf(initial.currentValue.toString()) }
    var unit by remember { mutableStateOf(initial.unit) }
    var startDate by remember { mutableStateOf(initial.startDate) }
    var targetDate by remember { mutableStateOf(initial.targetDate) }
    var priority by remember { mutableStateOf(initial.priority) }
    var status by remember { mutableStateOf(initial.status) }
    var whyMatters by remember { mutableStateOf(initial.whyMatters) }
    var challenges by remember { mutableStateOf(initial.challenges) }
    var resources by remember { mutableStateOf(initial.resources) }
    var actionPlan by remember { mutableStateOf(initial.actionPlan) }

    val startVal = startStr.toDoubleOrNull() ?: 0.0
    val targetVal = targetStr.toDoubleOrNull() ?: 100.0
    val currVal = currentStr.toDoubleOrNull() ?: 0.0
    val previewPct = FormatUtils.calculateSmartProgress(startVal, targetVal, currVal)

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp)) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { Text("SMART Goal (${previewPct}% auto)", style = MaterialTheme.typography.titleLarge) }
                item {
                    OutlinedTextField(
                        value = goalName,
                        onValueChange = { goalName = it },
                        label = { Text("Goal Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (dreams.isNotEmpty()) {
                    item {
                        Text("Linked Dream", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            dreams.forEach { d ->
                                FilterChip(selected = dreamId == d.id, onClick = { dreamId = d.id }, label = { Text(d.title) })
                            }
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = startStr, onValueChange = { startStr = it }, label = { Text("Start") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = currentStr, onValueChange = { currentStr = it }, label = { Text("Current") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = targetStr, onValueChange = { targetStr = it }, label = { Text("Target") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = targetDate, onValueChange = { targetDate = it }, label = { Text("Target Date") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                }
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VisionConstants.GOAL_STATUSES.forEach { s ->
                            FilterChip(selected = status == s, onClick = { status = s }, label = { Text(s) })
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VisionConstants.VISION_CATEGORIES.forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                }
                item {
                    OutlinedTextField(value = whyMatters, onValueChange = { whyMatters = it }, label = { Text("Why This Goal Matters") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = challenges, onValueChange = { challenges = it }, label = { Text("Possible Challenges") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = resources, onValueChange = { resources = it }, label = { Text("Required Resources") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = actionPlan, onValueChange = { actionPlan = it }, label = { Text("Action Plan") }, modifier = Modifier.fillMaxWidth())
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onDismiss) { Text("Cancel") }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (goalName.isNotBlank()) {
                                    onSave(
                                        initial.copy(
                                            dreamId = dreamId,
                                            goalName = goalName.trim(),
                                            category = category,
                                            startValue = startVal,
                                            targetValue = targetVal,
                                            currentValue = currVal,
                                            unit = unit,
                                            startDate = startDate,
                                            targetDate = targetDate,
                                            priority = priority,
                                            whyMatters = whyMatters,
                                            challenges = challenges,
                                            resources = resources,
                                            actionPlan = actionPlan,
                                            status = status
                                        )
                                    )
                                }
                            },
                            enabled = goalName.isNotBlank()
                        ) { Text("Save Goal") }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiSmartGoalDialog(
    activeYear: Int,
    dreams: List<VisionDream>,
    onDismiss: () -> Unit,
    onGenerate: (String, String, String) -> Unit
) {
    var selectedDream by remember { mutableStateOf(dreams.firstOrNull()) }
    var idea by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("AI SMART Goal Builder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (dreams.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        dreams.forEach { d ->
                            FilterChip(
                                selected = selectedDream?.id == d.id,
                                onClick = { selectedDream = d },
                                label = { Text(d.title) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = idea,
                    onValueChange = { idea = it },
                    label = { Text("Describe your $activeYear goal idea") },
                    placeholder = { Text("e.g., Save ₹5L for emergency fund or run 10K") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onGenerate(selectedDream?.id ?: "", selectedDream?.title ?: "$activeYear Growth", idea) },
                enabled = idea.isNotBlank()
            ) { Text("Generate") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ActionEditorDialog(
    initial: ActionStep,
    goals: List<SmartGoal>,
    onDismiss: () -> Unit,
    onSave: (ActionStep) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var goalId by remember { mutableStateOf(initial.goalId) }
    var frequency by remember { mutableStateOf(initial.frequency) }
    var dueDate by remember { mutableStateOf(initial.dueDate) }
    var priority by remember { mutableStateOf(initial.priority) }
    var notes by remember { mutableStateOf(initial.notes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Dream-to-Action Step") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Action Step *") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VisionConstants.ACTION_FREQUENCIES.forEach { f ->
                        FilterChip(selected = frequency == f, onClick = { frequency = f }, label = { Text(f) })
                    }
                }
                if (goals.isNotEmpty()) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        goals.forEach { g ->
                            FilterChip(selected = goalId == g.id, onClick = { goalId = g.id }, label = { Text(g.goalName) })
                        }
                    }
                }
                OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due Date (DD-MM-YYYY)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes / Reminder") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(initial.copy(title = title.trim(), goalId = goalId, frequency = frequency, dueDate = dueDate, priority = priority, notes = notes))
                    }
                },
                enabled = title.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
