package com.example.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.YearPickerDialog
import com.example.ui.theme.*

@Composable
fun AuthLandingScreen(
    selectedYear: Int,
    onYearChange: (Int) -> Unit,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    var isHindi by remember { mutableStateOf(true) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showYearDialog by remember { mutableStateOf(false) }

    val dreamCards = listOf(
        "🏡" to "Dream House",
        "🚘" to "Dream Car",
        "💰" to "Financial Freedom",
        "✈️" to "International Travel",
        "❤️" to "Happy Family",
        "🚀" to "Successful Career",
        "💪" to "Good Health",
        "🧘" to "Peaceful Life"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("auth_landing_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Top Bar with Language & Theme toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(DeepNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = LuxuryGoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "VISION BOARD $selectedYear",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "DREAM IT • PLAN IT • ACHIEVE IT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilterChip(
                            selected = isHindi,
                            onClick = { isHindi = !isHindi },
                            label = { Text(if (isHindi) "हिन्दी / EN" else "EN / हिं") },
                            modifier = Modifier.testTag("landing_language_toggle")
                        )
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("landing_theme_toggle")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle theme",
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            item {
                // Hero Visual Card
                Card(
                    shape = RoundedCornerShape(26.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_vision_hero),
                            contentDescription = "Vision Board $selectedYear Hero Banner",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            DeepNavy.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp)
                        ) {
                            Surface(
                                color = LuxuryGold.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "VISION BOARD $selectedYear – DESIGN YOUR DREAM LIFE",
                                    color = LuxuryGoldBright,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = if (isHindi) "$selectedYear को बनाएं अपनी Dream Life का साल!" else "Make $selectedYear the Year You Design Your Dream Life!",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            item {
                // Google Sign-In CTA Card with Editable Planning Year
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = DeepNavy,
                        contentColor = SoftWhite
                    ),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isHindi) "अपना निजी $selectedYear Vision Board शुरू करें" else "Launch Your Private $selectedYear Workspace",
                            style = MaterialTheme.typography.titleLarge,
                            color = LuxuryGoldBright
                        )
                        Text(
                            text = if (isHindi) {
                                "Google से साइन इन करें ताकि आपके सपने, SMART Goals, Habits, Financial Plan और Gratitude Journal सुरक्षित रूप से सिंक रहें।"
                            } else {
                                "Sign in with Google to securely save your Vision Board, Personal Manifesto, SMART Goals, Habits, Financial Plan, and AI Life Coach."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1)
                        )

                        // Editable Year Bar on Login Card
                        Surface(
                            color = Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isHindi) "सक्रिय विज़न वर्ष" else "Vision Board Year",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFCBD5E1)
                                    )
                                    Text(
                                        text = "$selectedYear",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = LuxuryGoldBright
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onYearChange((selectedYear - 1).coerceIn(2020, 2050)) },
                                        enabled = selectedYear > 2020,
                                        modifier = Modifier.testTag("landing_year_dec")
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Previous year", tint = SoftWhite)
                                    }
                                    AssistChip(
                                        onClick = { showYearDialog = true },
                                        label = { Text(if (isHindi) "बदलें ✎" else "Edit ✎", color = LuxuryGoldBright) },
                                        modifier = Modifier.testTag("landing_year_edit")
                                    )
                                    IconButton(
                                        onClick = { onYearChange((selectedYear + 1).coerceIn(2020, 2050)) },
                                        enabled = selectedYear < 2050,
                                        modifier = Modifier.testTag("landing_year_inc")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Next year", tint = SoftWhite)
                                    }
                                }
                            }
                        }

                        GoogleSignInButton(
                            label = if (isHindi) "Google से साइन इन करें (Continue)" else "Sign in with Google",
                            onAuthSuccess = {
                                authError = null
                                onAuthSuccess()
                            },
                            onAuthError = { msg -> authError = msg }
                        )
                        if (authError != null) {
                            Text(
                                text = authError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFCA5A5)
                            )
                        }
                    }
                }
            }

            item {
                // Neuroscience Educational Card (Hindi + English)
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isHindi) {
                                "🧠 क्या आप जानते हैं? आपका दिमाग तस्वीरों से कितनी तेजी से जुड़ सकता है?"
                            } else {
                                "🧠 Did You Know? How Fast Your Brain Connects With Visual Goals"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isHindi) {
                                "हमारा दिमाग हर दिन हजारों तरह की जानकारियां प्राप्त करता है, लेकिन तस्वीरें हमारी जानकारी को समझने, पहचानने और याद रखने में महत्वपूर्ण भूमिका निभाती हैं।\n\nअगर आप रोज अपने Dream House, Dream Car, विदेश यात्रा, Financial Freedom और Successful Career की तस्वीरें देखते हैं, तो ये तस्वीरें आपके सपनों और लक्ष्यों की बार-बार याद दिलाती हैं। धीरे-धीरे आपका ध्यान उन चीजों से जुड़े अवसरों, योजनाओं और छोटे-छोटे कदमों पर जाने लग सकता है।\n\nयही है Vision Board की असली ताकत! जब Visualization के साथ सही Planning और Action जुड़ता है, तो आप अपने सपनों को हकीकत में बदलने की दिशा में आगे बढ़ सकते हैं।"
                            } else {
                                "Your brain receives thousands of pieces of information daily, yet clear images dramatically strengthen recall and selective attention.\n\nWhen you review your Dream House, Career, Health, and Financial Freedom goals daily, your attention naturally notices relevant opportunities and next steps.\n\nWhen Visualization combines with structured Planning and consistent Action, dreams become measurable milestones."
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isHindi) {
                                        "याद रखिए, सिर्फ तस्वीर देखने से कोई सपना अपने आप पूरा नहीं होता। स्पष्ट लक्ष्य, सही योजना, अनुशासन और लगातार प्रयास जरूरी हैं।"
                                    } else {
                                        "Remember: Looking at images alone never fulfills a dream. Clear SMART goals, a realistic plan, discipline, and consistent effort are essential."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = if (isHindi) "अपने $selectedYear Dream Life स्तंभ चुनें" else "Design Every Pillar of Your $selectedYear Dream Life",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    dreamCards.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { (emoji, title) ->
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 2.dp,
                                    border = ButtonDefaults.outlinedButtonBorder(enabled = true)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(emoji, style = MaterialTheme.typography.titleLarge)
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            title,
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showYearDialog) {
        YearPickerDialog(
            currentYear = selectedYear,
            isHindi = isHindi,
            onDismiss = { showYearDialog = false },
            onSave = { yr ->
                onYearChange(yr)
                showYearDialog = false
            }
        )
    }
}
