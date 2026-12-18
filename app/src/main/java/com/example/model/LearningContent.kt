package com.example.model

data class LearningChapter(
    val number: Int,
    val titleEn: String,
    val titleHi: String,
    val summaryEn: String,
    val summaryHi: String,
    val keyTakeawaysEn: List<String>,
    val keyTakeawaysHi: List<String>
)

object LearningContent {
    val chapters: List<LearningChapter> = listOf(
        LearningChapter(
            number = 1,
            titleEn = "Chapter 1 – What is a Vision Board?",
            titleHi = "अध्याय 1 – Vision Board क्या है?",
            summaryEn = "A Vision Board is a focused visual representation of your meaningful life goals across health, family, career, and finances. Rather than magical thinking, it acts as a daily cognitive anchor that keeps long-term priorities visible above short-term distractions.",
            summaryHi = "Vision Board आपके स्वास्थ्य, परिवार, करियर और आर्थिक लक्ष्यों का एक स्पष्ट दृश्य मानचित्र है। यह कोई जादू नहीं है, बल्कि एक दैनिक मानसिक अनुस्मारक है जो आपकी प्राथमिकताओं को भटकाव से ऊपर रखता है।",
            keyTakeawaysEn = listOf(
                "Connects abstract aspirations to concrete visual cues.",
                "Works best when paired with written SMART goals.",
                "Acts as a daily compass for morning decision-making."
            ),
            keyTakeawaysHi = listOf(
                "अमूर्त सपनों को स्पष्ट तस्वीरों से जोड़ता है।",
                "SMART Goals के साथ जुड़ने पर सर्वोत्तम परिणाम देता है।",
                "हर सुबह सही निर्णय लेने में दिशा दिखाता है।"
            )
        ),
        LearningChapter(
            number = 2,
            titleEn = "Chapter 2 – How Our Brain Processes Images",
            titleHi = "अध्याय 2 – हमारा दिमाग तस्वीरों को कैसे Process करता है?",
            summaryEn = "Visual cues engage the brain's Reticular Activating System (RAS) and memory circuits far faster than plain text. When you repeatedly observe specific goals, your attention naturally notices relevant opportunities, skills, and conversations.",
            summaryHi = "हमारा दिमाग शब्दों की तुलना में तस्वीरों को बहुत तेजी से पहचानता और याद रखता है। जब आप अपने लक्ष्यों की तस्वीरें नियमित देखते हैं, तो आपका ध्यान उनसे जुड़े अवसरों और योजनाओं पर स्वाभाविक रूप से जाने लगता है।",
            keyTakeawaysEn = listOf(
                "Visual priming sharpens selective attention toward opportunities.",
                "Emotional clarity strengthens habit follow-through.",
                "Seeing goals daily reduces decision fatigue."
            ),
            keyTakeawaysHi = listOf(
                "नियमित दृश्य अभ्यास अवसरों की पहचान तेज करता है।",
                "भावनात्मक स्पष्टता अनुशासन को मजबूत करती है।",
                "रोज देखने से भटकाव और निर्णय की थकान कम होती है।"
            )
        ),
        LearningChapter(
            number = 3,
            titleEn = "Chapter 3 – Visualization and Goal Setting",
            titleHi = "अध्याय 3 – Visualization और Goal Setting",
            summaryEn = "Mental rehearsal is valuable when you visualize both the desired milestone and the daily effort required to reach it. Research shows process visualization—imagining yourself executing the workout, budget, or study block—beats outcome-only daydreaming.",
            summaryHi = "केवल परिणाम की कल्पना करने के बजाय उस तक पहुंचने की दैनिक मेहनत की कल्पना करना अधिक प्रभावी होता है। Visualization के साथ स्पष्ट समय-सीमा और मापने योग्य लक्ष्य जोड़ना आवश्यक है।",
            keyTakeawaysEn = listOf(
                "Pair every dream image with a specific target date and metric.",
                "Visualize obstacles and how you will respond calmly.",
                "Convert inspiration into next-24-hour action."
            ),
            keyTakeawaysHi = listOf(
                "हर तस्वीर के साथ एक Target Date और संख्या जोड़ें।",
                "संभावित चुनौतियों और उनके समाधान की पहले से योजना बनाएं।",
                "प्रेरणा को अगले 24 घंटों के कार्य में बदलें।"
            )
        ),
        LearningChapter(
            number = 4,
            titleEn = "Chapter 4 – Health, Relationships, Career & Money",
            titleHi = "अध्याय 4 – Health, Relationships, Career and Money",
            summaryEn = "Sustainable success requires balance across all core life pillars. Neglecting health or family while chasing income leads to burnout; use the Wheel of Life monthly to keep growth holistic.",
            summaryHi = "सच्ची सफलता तभी टिकाऊ होती है जब स्वास्थ्य, रिश्ते, करियर और पैसा चारों संतुलन में हों। केवल एक क्षेत्र के पीछे भागने से थकान आती है; हर महीने Wheel of Life से संतुलन जांचें।",
            keyTakeawaysEn = listOf(
                "Anchor at least one dream in Health and Family.",
                "Avoid over-indexing on material goals alone.",
                "Review quarterly balance scores to course-correct early."
            ),
            keyTakeawaysHi = listOf(
                "कम से कम एक बड़ा लक्ष्य स्वास्थ्य और परिवार के लिए रखें।",
                "केवल भौतिक लक्ष्यों तक सीमित न रहें।",
                "हर तिमाही संतुलन स्कोर की समीक्षा करें।"
            )
        ),
        LearningChapter(
            number = 5,
            titleEn = "Chapter 5 – Dream House, Dream Car & Dream Tour Planning",
            titleHi = "अध्याय 5 – Dream House, Dream Car and Dream Tour Planning",
            summaryEn = "Lifestyle dreams become achievable when translated into ₹ budgets, down-payment timelines, and monthly SIP or savings milestones inside your Financial Freedom Planner.",
            summaryHi = "Dream House, Dream Car या विदेश यात्रा तभी हकीकत बनती है जब आप उसका सही ₹ बजट, डाउन पेमेंट और मासिक बचत योजना तैयार करते हैं।",
            keyTakeawaysEn = listOf(
                "Estimate realistic ₹ cost including taxes and upkeep.",
                "Avoid high-interest lifestyle debt traps.",
                "Fund major purchases through dedicated savings buckets."
            ),
            keyTakeawaysHi = listOf(
                "हर बड़े सपने का वास्तविक ₹ बजट तय करें।",
                "अनावश्यक EMI और कर्ज के जाल से बचें।",
                "अलग-अलग लक्ष्य के लिए समर्पित बचत फंड बनाएं।"
            )
        ),
        LearningChapter(
            number = 6,
            titleEn = "Chapter 6 – How to Choose the Right Dream Images",
            titleHi = "अध्याय 6 – सही Dream Images कैसे चुनें?",
            summaryEn = "Choose clear, authentic images that resonate with your personal values rather than someone else's status symbol. Personal photos, architectural styles you genuinely love, and clutter-free visuals work best.",
            summaryHi = "दूसरों को दिखाने के लिए नहीं, बल्कि ऐसी स्पष्ट और वास्तविक तस्वीरें चुनें जो आपके दिल से जुड़ी हों। अपनी निजी तस्वीरें या शांत, प्रेरक दृश्य चुनना सबसे बेहतर होता है।",
            keyTakeawaysEn = listOf(
                "Pick high-clarity visuals with a single clear subject.",
                "Write a personal 'Why This Matters' note for each card.",
                "Limit your board to 6–10 focused dreams per year."
            ),
            keyTakeawaysHi = listOf(
                "साफ और एक स्पष्ट विषय वाली तस्वीर चुनें।",
                "हर तस्वीर के नीचे 'यह सपना क्यों जरूरी है' लिखें।",
                "साल में 6 से 10 मुख्य सपनों पर ध्यान केंद्रित रखें।"
            )
        ),
        LearningChapter(
            number = 7,
            titleEn = "Chapter 7 – Placing Your Biggest Dream in the Center",
            titleHi = "अध्याय 7 – Biggest Dream को Center में कैसे रखें?",
            summaryEn = "Your Center Focus dream represents your #1 breakthrough for the year. Placing it visually at the center reinforces priority alignment when competing tasks ask for your time.",
            summaryHi = "आपका सबसे बड़ा सपना इस वर्ष की मुख्य प्राथमिकता है। इसे Vision Board के केंद्र (Center Focus) में रखने से हर दिन आपको अपनी मुख्य दिशा याद रहती है।",
            keyTakeawaysEn = listOf(
                "Choose one flagship annual goal as Center Focus.",
                "Link at least 2 SMART goals directly to it.",
                "Check progress on your center dream every Sunday."
            ),
            keyTakeawaysHi = listOf(
                "इस वर्ष के लिए एक मुख्य सपना Center Focus चुनें।",
                "उससे कम से कम 2 SMART Goals जोड़ें।",
                "हर रविवार उसकी प्रगति की समीक्षा करें।"
            )
        ),
        LearningChapter(
            number = 8,
            titleEn = "Chapter 8 – Sourcing Inspiring Visuals Responsibly",
            titleHi = "अध्याय 8 – प्रेरणादायक और सही Images कैसे खोजें?",
            summaryEn = "Use your own camera photos, original artwork, or appropriately licensed photography. In this app you can pick photos directly from your gallery or use curated built-in artwork.",
            summaryHi = "अपनी खुद की तस्वीरें, पारिवारिक फोटो या सही लाइसेंस वाली तस्वीरें चुनें। इस ऐप में आप अपनी गैलरी से फोटो चुन सकते हैं या इनबिल्ट आर्टवर्क का उपयोग कर सकते हैं।",
            keyTakeawaysEn = listOf(
                "Personal photos create stronger emotional commitment.",
                "Use respectful, watermark-free visuals.",
                "Update images whenever a milestone evolves."
            ),
            keyTakeawaysHi = listOf(
                "अपनी निजी तस्वीरें भावनात्मक जुड़ाव बढ़ाती हैं।",
                "साफ और बिना वॉटरमार्क वाली तस्वीरें चुनें।",
                "लक्ष्य पूरा होने पर नई तस्वीर अपडेट करें।"
            )
        ),
        LearningChapter(
            number = 9,
            titleEn = "Chapter 9 – Building Digital & Physical Vision Boards",
            titleHi = "अध्याय 9 – Digital और Physical Vision Board कैसे बनाएं?",
            summaryEn = "Combine a digital board on your phone (for daily morning check-ins) with an A4 printed sheet placed near your study desk or wardrobe.",
            summaryHi = "फोन में डिजिटल Vision Board और अपनी स्टडी टेबल या अलमारी के पास उसका A4 प्रिंट—दोनों का मेल सबसे असरदार होता है।",
            keyTakeawaysEn = listOf(
                "Export your board as PNG for mobile wallpaper.",
                "Print the A4 PDF template for physical visibility.",
                "Keep the board uncluttered and readable."
            ),
            keyTakeawaysHi = listOf(
                "मोबाइल वॉलपेपर के लिए PNG एक्सपोर्ट करें।",
                "डेस्क के लिए A4 PDF प्रिंट निकालें।",
                "बोर्ड को साफ और पढ़ने में आसान रखें।"
            )
        ),
        LearningChapter(
            number = 10,
            titleEn = "Chapter 10 – Daily Visualization & Action Routine",
            titleHi = "अध्याय 10 – Daily Visualization and Action Routine",
            summaryEn = "Spend 5 calm minutes each morning viewing your board, reading your manifesto, and committing to your Top 3 priorities. Close the evening by reviewing what actually got done.",
            summaryHi = "हर सुबह केवल 5 मिनट अपने Vision Board, Manifesto और दिन की Top 3 Priorities को दें। शाम को ईमानदारी से अपने कार्यों की समीक्षा करें।",
            keyTakeawaysEn = listOf(
                "Morning clarity prevents reactive busyness.",
                "Evening reflection builds self-awareness without guilt.",
                "Consistency beats occasional bursts of intensity."
            ),
            keyTakeawaysHi = listOf(
                "सुबह की स्पष्टता दिन भर की भागदौड़ को नियंत्रित करती है।",
                "शाम की समीक्षा अगले दिन को बेहतर बनाती है।",
                "निरंतरता कभी-कभार की तेजी से ज्यादा ताकतवर है।"
            )
        ),
        LearningChapter(
            number = 11,
            titleEn = "Chapter 11 – Personal Manifesto",
            titleHi = "अध्याय 11 – Personal Manifesto",
            summaryEn = "A Personal Manifesto defines your identity, non-negotiable values, and standards of behavior. When motivation dips, your manifesto reminds you who you chose to become this year.",
            summaryHi = "Personal Manifesto आपके चरित्र, मूल्यों और जीवन के सिद्धांतों का घोषणापत्र है। जब उत्साह कम हो, तब यह आपको याद दिलाता है कि आप इस साल क्या बनना चाहते हैं।",
            keyTakeawaysEn = listOf(
                "Identity-based habits outlast temporary willpower.",
                "Write in the present tense with calm ownership.",
                "Revisit and refine quarterly."
            ),
            keyTakeawaysHi = listOf(
                "पहचान-आधारित आदतें लंबे समय तक टिकती हैं।",
                "जिम्मेदारी और वर्तमान काल में लिखें।",
                "हर तीन महीने में इसे पढ़ें और सुधारें।"
            )
        ),
        LearningChapter(
            number = 12,
            titleEn = "Chapter 12 – Discipline & Consistency",
            titleHi = "अध्याय 12 – Discipline and Consistency",
            summaryEn = "Remember: viewing pictures alone never fulfills a dream. Small daily habits—waking up on time, exercising, tracking expenses, learning a skill—compound quietly into extraordinary annual progress.",
            summaryHi = "याद रखिए: सिर्फ तस्वीर देखने से कोई सपना पूरा नहीं होता। समय पर उठना, व्यायाम, खर्च लिखना और रोज कुछ सीखना—यही छोटी आदतें साल के अंत में बड़ा परिणाम देती हैं।",
            keyTakeawaysEn = listOf(
                "Never miss twice on a core habit.",
                "Track streaks visually to protect momentum.",
                "Shrink habits on busy days rather than skipping completely."
            ),
            keyTakeawaysHi = listOf(
                "किसी मुख्य आदत को लगातार दो दिन न छोड़ें।",
                "Streak ट्रैक करने से गति बनी रहती है।",
                "व्यस्त दिन पर छोटा अभ्यास करें, पर छोड़ें नहीं।"
            )
        ),
        LearningChapter(
            number = 13,
            titleEn = "Chapter 13 – Monthly Goal Review",
            titleHi = "अध्याय 13 – Monthly Goal Review",
            summaryEn = "At the end of every month, review completed goals, missed targets, actual ₹ savings, and lessons learned. Honest monthly course correction turns an average year into a breakthrough year.",
            summaryHi = "हर महीने के अंत में अपने पूरे हुए लक्ष्य, अधूरे काम, वास्तविक ₹ बचत और सीखे गए सबक लिखें। समय पर सुधार ही पूरे साल को सफल बनाता है।",
            keyTakeawaysEn = listOf(
                "Measure progress objectively, not emotionally.",
                "Identify root bottlenecks behind missed actions.",
                "Set Top 5 Priorities for the upcoming month."
            ),
            keyTakeawaysHi = listOf(
                "भावनाओं के बजाय आंकड़ों से प्रगति नापें।",
                "अधूरे लक्ष्यों का वास्तविक कारण पहचानें।",
                "अगले महीने की Top 5 Priorities तय करें।"
            )
        ),
        LearningChapter(
            number = 14,
            titleEn = "Chapter 14 – Dream Achievement Planning",
            titleHi = "अध्याय 14 – Dream Achievement Planning",
            summaryEn = "Every big annual vision is built bottom-up: Annual Goal → Quarterly Milestone → Monthly Target → Weekly Review → Daily Action. Focus on winning today's checklist.",
            summaryHi = "हर बड़ा सपना नीचे से ऊपर बनता है: वार्षिक लक्ष्य → तिमाही पड़ाव → मासिक लक्ष्य → साप्ताहिक समीक्षा → दैनिक कार्य। आज के छोटे कदम को जीतें।",
            keyTakeawaysEn = listOf(
                "Break intimidating goals into 15-minute daily actions.",
                "Celebrate small wins via your Gratitude Journal.",
                "Keep moving forward one honest step at a time."
            ),
            keyTakeawaysHi = listOf(
                "बड़े लक्ष्य को 15 मिनट के दैनिक कार्य में तोड़ें।",
                "छोटी जीत का आभार Gratitude Journal में लिखें।",
                "हर दिन एक ईमानदार कदम आगे बढ़ाएं।"
            )
        )
    )
}
