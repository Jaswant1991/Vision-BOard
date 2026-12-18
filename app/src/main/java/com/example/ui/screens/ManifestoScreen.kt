package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.ExportUtils
import com.example.core.FormatUtils
import com.example.model.PersonalManifesto

@Composable
fun ManifestoScreen(
    userName: String,
    isHindi: Boolean,
    activeYear: Int = FormatUtils.currentYear(),
    manifesto: PersonalManifesto?,
    aiLoading: Boolean,
    onSaveManifesto: (PersonalManifesto) -> Unit,
    onGenerateAiManifesto: (PersonalManifesto, (String) -> Unit) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val base = manifesto ?: PersonalManifesto(year = activeYear.toLong())

    var whoAmI by remember(manifesto, activeYear) { mutableStateOf(base.whoAmI) }
    var personToBecome by remember(manifesto, activeYear) { mutableStateOf(base.personToBecome) }
    var lifePurpose by remember(manifesto, activeYear) { mutableStateOf(base.lifePurpose) }
    var coreValues by remember(manifesto, activeYear) { mutableStateOf(base.coreValues) }
    var familyVision by remember(manifesto, activeYear) { mutableStateOf(base.familyVision) }
    var careerVision by remember(manifesto, activeYear) { mutableStateOf(base.careerVision) }
    var financialDefinition by remember(manifesto, activeYear) { mutableStateOf(base.financialDefinition) }
    var habitsToQuit by remember(manifesto, activeYear) { mutableStateOf(base.habitsToQuit) }
    var habitsToBuild by remember(manifesto, activeYear) { mutableStateOf(base.habitsToBuild) }
    var yearEndVision by remember(manifesto, activeYear) { mutableStateOf(base.yearEndVision) }
    var manifestoText by remember(manifesto, activeYear) { mutableStateOf(base.manifestoText) }

    fun currentModel() = base.copy(
        year = activeYear.toLong(),
        whoAmI = whoAmI,
        personToBecome = personToBecome,
        lifePurpose = lifePurpose,
        coreValues = coreValues,
        familyVision = familyVision,
        careerVision = careerVision,
        financialDefinition = financialDefinition,
        habitsToQuit = habitsToQuit,
        habitsToBuild = habitsToBuild,
        yearEndVision = yearEndVision,
        manifestoText = manifestoText
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("manifesto_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (isHindi) "पर्सनल मेनिफेस्टो $activeYear" else "Personal Manifesto $activeYear",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        if (isHindi) "अपने जीवन के सिद्धांत और $activeYear का संकल्प लिखें" else "Answer 10 guided questions to craft your $activeYear commitment",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = {
                        ExportUtils.exportManifestoPdf(context, currentModel(), userName)
                            .onFailure { onShowMessage(it.localizedMessage ?: "PDF export failed") }
                    },
                    modifier = Modifier.testTag("manifesto_export_pdf")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "Export Manifesto PDF")
                }
            }
        }

        val prompts = listOf(
            Triple(if (isHindi) "1. मैं कौन हूं?" else "1. Who am I?", whoAmI) { v: String -> whoAmI = v },
            Triple(if (isHindi) "2. मैं किस तरह का इंसान बनना चाहता हूं?" else "2. What kind of person do I want to become?", personToBecome) { v: String -> personToBecome = v },
            Triple(if (isHindi) "3. मेरे जीवन का उद्देश्य क्या है?" else "3. What is my life purpose?", lifePurpose) { v: String -> lifePurpose = v },
            Triple(if (isHindi) "4. मेरी सबसे महत्वपूर्ण Values क्या हैं?" else "4. What are my core values?", coreValues) { v: String -> coreValues = v },
            Triple(if (isHindi) "5. मैं अपने परिवार के लिए क्या करना चाहता हूं?" else "5. What do I want to do for my family?", familyVision) { v: String -> familyVision = v },
            Triple(if (isHindi) "6. मैं अपने Career में कहां पहुंचना चाहता हूं?" else "6. Where do I want to reach in my career?", careerVision) { v: String -> careerVision = v },
            Triple(if (isHindi) "7. मेरी Financial Freedom की परिभाषा क्या है?" else "7. What is my definition of Financial Freedom?", financialDefinition) { v: String -> financialDefinition = v },
            Triple(if (isHindi) "8. मैं किन गलत आदतों को छोड़ना चाहता हूं?" else "8. Which bad habits will I quit?", habitsToQuit) { v: String -> habitsToQuit = v },
            Triple(if (isHindi) "9. मैं कौन-सी नई आदतें अपनाना चाहता हूं?" else "9. Which new habits will I build?", habitsToBuild) { v: String -> habitsToBuild = v },
            Triple(if (isHindi) "10. 31 December $activeYear को मैं अपनी जिंदगी कैसी देखना चाहता हूं?" else "10. How do I see my life on 31 Dec $activeYear?", yearEndVision) { v: String -> yearEndVision = v }
        )

        prompts.forEach { (label, value, setter) ->
            item {
                OutlinedTextField(
                    value = value,
                    onValueChange = setter,
                    label = { Text(label) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        manifestoText = buildTemplateManifesto(currentModel(), isHindi, activeYear)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("manifesto_template_btn")
                ) {
                    Icon(Icons.Default.AutoFixNormal, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isHindi) "टेम्पलेट बनाएं" else "Use Template")
                }
                Button(
                    onClick = {
                        onGenerateAiManifesto(currentModel()) { streamed ->
                            manifestoText = streamed
                        }
                    },
                    enabled = !aiLoading,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("manifesto_ai_btn")
                ) {
                    if (aiLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isHindi) "AI से बनाएं" else "AI Generate")
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        if (isHindi) "मेरा अंतिम Personal Manifesto $activeYear" else "Your Personal Manifesto $activeYear",
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedTextField(
                        value = manifestoText,
                        onValueChange = { manifestoText = it },
                        minLines = 7,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onSaveManifesto(currentModel()) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("manifesto_save_btn")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (isHindi) "मेनिफेस्टो सहेजें" else "Save Personal Manifesto")
                    }
                }
            }
        }
    }
}

private fun buildTemplateManifesto(m: PersonalManifesto, isHindi: Boolean, activeYear: Int): String {
    return if (isHindi) {
        """
        मैं अपने जीवन की जिम्मेदारी स्वयं लेता हूं। ${m.whoAmI}
        
        मैं ${m.personToBecome.ifBlank { "अनुशासित, शांत और सकारात्मक इंसान" }} बनने के लिए हर दिन प्रयास करता हूं। मेरे जीवन के मुख्य मूल्य ${m.coreValues.ifBlank { "अनुशासन, ईमानदारी और स्वास्थ्य" }} हैं।
        
        परिवार और करियर के प्रति मेरी प्रतिबद्धता: ${m.familyVision} | ${m.careerVision}
        आर्थिक स्वतंत्रता की मेरी परिभाषा: ${m.financialDefinition}
        
        मैं ${m.habitsToQuit.ifBlank { "समय की बर्बादी" }} छोड़कर ${m.habitsToBuild.ifBlank { "नियमित व्यायाम और सीखना" }} अपनाता हूं।
        31 दिसंबर $activeYear तक: ${m.yearEndVision.ifBlank { "$activeYear मेरे विकास, अनुशासन और सकारात्मक बदलाव का साल है।" }}
        """.trimIndent()
    } else {
        """
        I take full ownership of my life and my $activeYear choices. ${m.whoAmI}
        
        Every day I practice becoming ${m.personToBecome.ifBlank { "calm, disciplined, and purposeful" }}, anchored in my core values: ${m.coreValues.ifBlank { "Integrity, Health, and Consistency" }}.
        
        My Life Purpose: ${m.lifePurpose}
        Family & Career Vision: ${m.familyVision} • ${m.careerVision}
        Financial Freedom to Me: ${m.financialDefinition}
        
        I am letting go of ${m.habitsToQuit.ifBlank { "distractions and impulse habits" }} and committing daily to ${m.habitsToBuild.ifBlank { "morning planning, exercise, and skill growth" }}.
        
        On 31 December $activeYear: ${m.yearEndVision.ifBlank { "$activeYear is my year of disciplined execution and meaningful progress." }}
        """.trimIndent()
    }
}
