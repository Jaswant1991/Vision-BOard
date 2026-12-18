package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.ExportUtils
import com.example.core.FormatUtils
import com.example.model.*
import com.example.ui.components.DreamArtwork
import com.example.ui.components.EmptyStateBanner
import com.example.ui.theme.*

@Composable
fun VisionBoardScreen(
    userName: String,
    isHindi: Boolean,
    activeYear: Int = FormatUtils.currentYear(),
    dreams: List<VisionDream>,
    onSaveDream: (VisionDream) -> Unit,
    onSetCenterDream: (VisionDream) -> Unit,
    onMoveOrder: (VisionDream, Int) -> Unit,
    onDeleteDream: (String) -> Unit,
    onEditYear: () -> Unit = {},
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedLayout by remember { mutableStateOf(VisionBoardLayout.CENTER_FOCUS) }
    var selectedCategory by remember { mutableStateOf("All") }
    var editingDream by remember { mutableStateOf<VisionDream?>(null) }
    var fullScreenPreview by remember { mutableStateOf(false) }

    val filteredDreams = remember(dreams, selectedCategory) {
        if (selectedCategory == "All") dreams else dreams.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("vision_board_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            // Header Actions: Fullscreen, Export PNG, Export A4 PDF, Add Dream
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (isHindi) "माई विज़न बोर्ड $activeYear" else "My Vision Board $activeYear",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        if (isHindi) "अपने सबसे बड़े सपने को सेंटर में रखें" else "Place your #1 dream in Center Focus",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AssistChip(
                        onClick = onEditYear,
                        label = { Text("$activeYear ✎") },
                        modifier = Modifier.testTag("vb_edit_year_chip")
                    )
                    IconButton(
                        onClick = { fullScreenPreview = true },
                        modifier = Modifier.testTag("vb_fullscreen_button")
                    ) {
                        Icon(Icons.Default.Fullscreen, contentDescription = "Fullscreen Preview")
                    }
                    IconButton(
                        onClick = {
                            ExportUtils.exportVisionBoardPng(context, dreams, userName, year = activeYear)
                                .onFailure { onShowMessage(it.localizedMessage ?: "Export failed") }
                        },
                        modifier = Modifier.testTag("vb_export_png_button")
                    ) {
                        Icon(Icons.Default.Image, contentDescription = "Export PNG")
                    }
                    IconButton(
                        onClick = {
                            val sections = dreams.map { d ->
                                d.title to listOf(
                                    "Category: ${d.category} | Priority: ${d.priority} | Target: ${d.targetDate}",
                                    "Why: ${d.whyImportant}",
                                    "Affirmation: ${d.affirmation}",
                                    "Est: ${FormatUtils.formatInr(d.estimatedAmountInr)} | Progress: ${d.progressPercent}%"
                                )
                            }
                            ExportUtils.exportPrintableA4Template(context, "Vision Board $activeYear", sections, year = activeYear)
                                .onFailure { onShowMessage(it.localizedMessage ?: "PDF export failed") }
                        },
                        modifier = Modifier.testTag("vb_export_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF")
                    }
                }
            }
        }

        item {
            // Template / Layout Picker
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VisionBoardLayout.entries.forEach { layout ->
                    FilterChip(
                        selected = selectedLayout == layout,
                        onClick = { selectedLayout = layout },
                        label = { Text(if (isHindi) layout.labelHi else layout.labelEn) }
                    )
                }
            }
        }

        item {
            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == "All",
                    onClick = { selectedCategory = "All" },
                    label = { Text(if (isHindi) "सभी" else "All (${dreams.size})") }
                )
                VisionConstants.VISION_CATEGORIES.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    editingDream = VisionDream(
                        sortOrder = dreams.size.toLong(),
                        targetDate = FormatUtils.yearEndDisplayDate(activeYear),
                        imageUri = "preset:hero"
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("vb_add_dream_button")
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isHindi) "+ नया सपना जोड़ें" else "+ Add Dream to Vision Board")
            }
        }

        if (filteredDreams.isEmpty()) {
            item {
                EmptyStateBanner(
                    icon = Icons.Default.AutoAwesome,
                    title = if (isHindi) "कोई सपना नहीं मिला" else "No Dreams in This Category Yet",
                    description = if (isHindi) "अपना पहला $activeYear सपना जोड़ें और उसे SMART Goal से जोड़ें।" else "Add your first $activeYear dream image, target date, and affirmation."
                )
            }
        } else {
            val ordered = if (selectedLayout == VisionBoardLayout.CENTER_FOCUS) {
                filteredDreams.sortedByDescending { it.centerFocus }
            } else {
                filteredDreams
            }

            if (selectedLayout == VisionBoardLayout.CLASSIC_GRID || selectedLayout == VisionBoardLayout.COLLAGE) {
                items(ordered.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { dream ->
                            DreamCard(
                                dream = dream,
                                layout = selectedLayout,
                                onEdit = { editingDream = dream },
                                onSetCenter = { onSetCenterDream(dream) },
                                onMoveUp = { onMoveOrder(dream, -1) },
                                onMoveDown = { onMoveOrder(dream, 1) },
                                onDelete = { onDeleteDream(dream.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                items(ordered, key = { it.id }) { dream ->
                    DreamCard(
                        dream = dream,
                        layout = selectedLayout,
                        onEdit = { editingDream = dream },
                        onSetCenter = { onSetCenterDream(dream) },
                        onMoveUp = { onMoveOrder(dream, -1) },
                        onMoveDown = { onMoveOrder(dream, 1) },
                        onDelete = { onDeleteDream(dream.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (editingDream != null) {
        DreamEditorDialog(
            initial = editingDream!!,
            isHindi = isHindi,
            onDismiss = { editingDream = null },
            onSave = { updated ->
                onSaveDream(updated)
                editingDream = null
            }
        )
    }

    if (fullScreenPreview) {
        FullScreenVisionDialog(
            dreams = dreams,
            userName = userName,
            activeYear = activeYear,
            onClose = { fullScreenPreview = false }
        )
    }
}

@Composable
private fun DreamCard(
    dream: VisionDream,
    layout: VisionBoardLayout,
    onEdit: () -> Unit,
    onSetCenter: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHeroCard = dream.centerFocus && layout == VisionBoardLayout.CENTER_FOCUS
    val imgHeight = when {
        isHeroCard -> 210.dp
        layout == VisionBoardLayout.CLASSIC_GRID -> 130.dp
        else -> 165.dp
    }
    val defaultSurface = MaterialTheme.colorScheme.surface
    val tintColor = runCatching {
        if (dream.cardTintHex.startsWith("#")) Color(android.graphics.Color.parseColor(dream.cardTintHex))
        else defaultSurface
    }.getOrDefault(defaultSurface)

    val useDarkCard = layout == VisionBoardLayout.LUXURY_LIFESTYLE || isHeroCard
    val containerColor = if (useDarkCard) tintColor else MaterialTheme.colorScheme.surface
    val textColor = if (useDarkCard) Color.White else MaterialTheme.colorScheme.onSurface
    val subTextColor = if (useDarkCard) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = modifier
            .then(
                if (dream.centerFocus) Modifier.border(2.dp, LuxuryGold, RoundedCornerShape(20.dp))
                else Modifier
            )
            .clickable(onClick = onEdit),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (dream.centerFocus) 6.dp else 2.dp)
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth()) {
                DreamArtwork(
                    imageUri = dream.imageUri,
                    contentDescription = dream.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(imgHeight)
                )
                if (dream.centerFocus) {
                    Surface(
                        color = LuxuryGold,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            "★ CENTER FOCUS",
                            color = DeepNavy,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Surface(
                    color = DeepNavy.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        "${dream.progressPercent}%",
                        color = LuxuryGoldBright,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    dream.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${dream.category} • ${dream.priority}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (useDarkCard) LuxuryGoldBright else MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (layout != VisionBoardLayout.MINIMALIST && dream.affirmation.isNotBlank()) {
                    Text(
                        "“${dream.affirmation}”",
                        style = MaterialTheme.typography.bodySmall,
                        color = subTextColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (dream.estimatedAmountInr > 0L) {
                    Text(
                        "${FormatUtils.formatInr(dream.estimatedAmountInr)} • ${dream.targetDate}",
                        style = MaterialTheme.typography.labelSmall,
                        color = subTextColor
                    )
                }

                LinearProgressIndicator(
                    progress = { (dream.progressPercent.toInt().coerceIn(0, 100)) / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = EmeraldBright,
                    trackColor = subTextColor.copy(alpha = 0.2f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onSetCenter) {
                        Icon(
                            imageVector = if (dream.centerFocus) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Set Center Focus",
                            tint = LuxuryGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onMoveUp) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up", tint = subTextColor, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onMoveDown) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down", tint = subTextColor, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Dream", tint = CoralRed, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DreamEditorDialog(
    initial: VisionDream,
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onSave: (VisionDream) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var category by remember { mutableStateOf(initial.category) }
    var imageUri by remember { mutableStateOf(initial.imageUri) }
    var whyImportant by remember { mutableStateOf(initial.whyImportant) }
    var affirmation by remember { mutableStateOf(initial.affirmation) }
    var targetDate by remember { mutableStateOf(initial.targetDate) }
    var amountText by remember { mutableStateOf(if (initial.estimatedAmountInr > 0) initial.estimatedAmountInr.toString() else "") }
    var priority by remember { mutableStateOf(initial.priority) }
    var status by remember { mutableStateOf(initial.status) }
    var progress by remember { mutableFloatStateOf(initial.progressPercent.toFloat()) }
    var centerFocus by remember { mutableStateOf(initial.centerFocus) }
    var tintHex by remember { mutableStateOf(initial.cardTintHex.ifBlank { "#1E294D" }) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) imageUri = uri.toString()
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        if (initial.id.isBlank()) (if (isHindi) "नया सपना जोड़ें" else "Add Dream")
                        else (if (isHindi) "सपना संपादित करें" else "Edit Dream"),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(if (isHindi) "सपने का नाम *" else "Dream Title *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    // Photo Picker & Presets
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Gallery Photo", maxLines = 1)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("preset:hero" to "Sunrise", "preset:house" to "Villa", "preset:travel" to "Travel").forEach { (key, label) ->
                            FilterChip(
                                selected = imageUri == key,
                                onClick = { imageUri = key },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = imageUri,
                        onValueChange = { imageUri = it },
                        label = { Text("Image URL or Preset") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Text("Category", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VisionConstants.VISION_CATEGORIES.forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = whyImportant,
                        onValueChange = { whyImportant = it },
                        label = { Text(if (isHindi) "यह सपना क्यों जरूरी है?" else "Why This Dream Matters") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = affirmation,
                        onValueChange = { affirmation = it },
                        label = { Text(if (isHindi) "व्यक्तिगत Affirmation" else "Personal Affirmation") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = targetDate,
                            onValueChange = { targetDate = it },
                            label = { Text("Target (DD-MM-YYYY)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = it.filter(Char::isDigit) },
                            label = { Text("Est. ₹") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VisionConstants.PRIORITIES.forEach { p ->
                            FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VisionConstants.DREAM_STATUSES.forEach { s ->
                            FilterChip(selected = status == s, onClick = { status = s }, label = { Text(s) })
                        }
                    }
                }
                item {
                    Text("Progress: ${progress.toInt()}%", style = MaterialTheme.typography.labelMedium)
                    Slider(value = progress, onValueChange = { progress = it }, valueRange = 0f..100f)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = centerFocus, onCheckedChange = { centerFocus = it })
                        Text("Set as Center Focus Dream")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("#1E294D" to "Navy", "#3B1B7A" to "Purple", "#064E3B" to "Emerald", "#47370A" to "Gold").forEach { (hex, lbl) ->
                            FilterChip(selected = tintHex == hex, onClick = { tintHex = hex }, label = { Text(lbl) })
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) { Text("Cancel") }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (title.isNotBlank()) {
                                    onSave(
                                        initial.copy(
                                            title = title.trim(),
                                            category = category,
                                            imageUri = imageUri.trim(),
                                            whyImportant = whyImportant.trim(),
                                            affirmation = affirmation.trim(),
                                            targetDate = targetDate.trim(),
                                            estimatedAmountInr = amountText.toLongOrNull() ?: 0L,
                                            priority = priority,
                                            status = status,
                                            progressPercent = progress.toLong(),
                                            centerFocus = centerFocus,
                                            cardTintHex = tintHex
                                        )
                                    )
                                }
                            },
                            enabled = title.isNotBlank()
                        ) {
                            Text(if (isHindi) "सहेजें" else "Save Dream")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FullScreenVisionDialog(
    dreams: List<VisionDream>,
    userName: String,
    activeYear: Int,
    onClose: () -> Unit
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            containerColor = DeepNavy,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("VISION BOARD $activeYear", style = MaterialTheme.typography.headlineLarge, color = LuxuryGoldBright)
                            Text("$userName • DREAM IT. VISUALIZE IT. PLAN IT. ACHIEVE IT.", style = MaterialTheme.typography.labelSmall, color = SoftWhite)
                        }
                        IconButton(onClick = onClose) {
                            Icon(Icons.Default.Close, contentDescription = "Close fullscreen", tint = Color.White)
                        }
                    }
                }
                items(dreams.sortedByDescending { it.centerFocus }) { dream ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = NavyCard)
                    ) {
                        Column {
                            DreamArtwork(
                                imageUri = dream.imageUri,
                                contentDescription = dream.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                            )
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = if (dream.centerFocus) "★ ${dream.title}" else dream.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = LuxuryGoldBright
                                )
                                Text(dream.affirmation.ifBlank { dream.whyImportant }, style = MaterialTheme.typography.bodyMedium, color = SoftWhite)
                            }
                        }
                    }
                }
            }
        }
    }
}
