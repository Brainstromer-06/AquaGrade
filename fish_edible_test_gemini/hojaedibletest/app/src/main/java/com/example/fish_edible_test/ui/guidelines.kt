package com.example.fish_edible_test

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fish_edible_test.rememberTranslator

private enum class GuideType { FISH, PRAWN }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuidelinesScreen(
    onBack: () -> Unit,
    onStartNewAssessment: () -> Unit,
    onStartPrawnAssessment: () -> Unit
) {
    val scrollState = rememberScrollState()
    var selectedGuide by remember { mutableStateOf(GuideType.FISH) }
    val tr = rememberTranslator()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tr("Assessment Guidelines", "मूल्यांकन दिशानिर्देश", "मूल्यमापन मार्गदर्शक")) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = tr("Back", "वापस", "मागे"))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F7FB))
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            Text(
                text = tr("Organoleptic Testing", "ऑर्गनोलेप्टिक परीक्षण", "ऑर्गॅनोलेप्टिक परीक्षण"),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = tr(
                    "Organoleptic (sensory) checks help evaluate both fish and prawns using sight, smell, and touch. Follow the guide below to apply consistent scoring and handling practices for each species.",
                    "दृश्य, गंध और स्पर्श का उपयोग करके ऑर्गनोलेप्टिक (संवेदी) जांच मछली और झींगों दोनों का मूल्यांकन करने में मदद करती है। प्रत्येक प्रजाति के लिए समान स्कोरिंग और संभालने की प्रक्रिया अपनाने हेतु नीचे दिए गए मार्गदर्शक का पालन करें।",
                    "दृष्टी, वास आणि स्पर्श वापरून ऑर्गॅनोलेप्टिक (संवेदनशील) तपासणी मासे आणि कोळंबी दोन्हीचे मूल्यमापन करण्यात मदत करते. प्रत्येक प्रजातीसाठी सुसंगत गुणांकन व हाताळणी लागू करण्यासाठी खालील मार्गदर्शकाचे पालन करा."
                ),
                color = Color.Gray,
            )

            Spacer(Modifier.height(16.dp))

            GuideToggleRow(
                selectedGuide = selectedGuide,
                onSelectFish = { selectedGuide = GuideType.FISH },
                onSelectPrawn = { selectedGuide = GuideType.PRAWN },
                fishLabel = tr("Fish Guide", "मछली गाइड", "मास मार्गदर्शक"),
                prawnLabel = tr("Prawns Guide", "झींगा गाइड", "कोळंबी मार्गदर्शक")
            )

            Spacer(Modifier.height(16.dp))

            when (selectedGuide) {
                GuideType.FISH -> FishGuideContent(onStartNewAssessment)
                GuideType.PRAWN -> PrawnGuideContent(onStartPrawnAssessment)
            }
        }
    }
}

@Composable
private fun GuideToggleRow(
    selectedGuide: GuideType,
    onSelectFish: () -> Unit,
    onSelectPrawn: () -> Unit,
    fishLabel: String,
    prawnLabel: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GuideToggleButton(
            label = fishLabel,
            selected = selectedGuide == GuideType.FISH,
            modifier = Modifier.weight(1f),
            onClick = onSelectFish
        )
        GuideToggleButton(
            label = prawnLabel,
            selected = selectedGuide == GuideType.PRAWN,
            modifier = Modifier.weight(1f),
            onClick = onSelectPrawn
        )
    }
}

@Composable
private fun GuideToggleButton(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = if (selected) {
        ButtonDefaults.buttonColors()
    } else {
        ButtonDefaults.outlinedButtonColors()
    }
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = colors,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Text(label)
    }
}

@Composable
private fun FishGuideContent(onStartNewAssessment: () -> Unit) {
    val tr = rememberTranslator()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(tr("Scoring System", "स्कोरिंग प्रणाली", "गुणांकन प्रणाली"), fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(tr("Total Score Range: 0 - 20 points", "कुल स्कोर सीमा: 0 - 20 अंक", "एकूण गुण श्रेणी: 0 - 20 गुण"), color = Color.Gray, fontSize = 13.sp)
            Text(tr("Freshness Threshold: ≤ 10 points", "ताजगी की सीमा: ≤ 10 अंक", "ताजेपणा मर्यादा: ≤ 10 गुण"), color = Color.Gray, fontSize = 13.sp)
        }
    }

    Spacer(Modifier.height(10.dp))

    StatusRow(
        iconTint = Color(0xFF2E7D32),
        bg = Color(0xFF2E7D32).copy(alpha = 0.1f),
        text = tr("Score ≤ 10: Fish is fresh and safe to consume", "स्कोर ≤ 10: मछली ताज़ा और खाने योग्य है", "गुण ≤ 10: मास ताजा व खाण्यास सुरक्षित आहे")
    )
    Spacer(Modifier.height(6.dp))
    StatusRow(
        iconTint = Color(0xFFC62828),
        bg = Color(0xFFC62828).copy(alpha = 0.1f),
        text = tr("Score > 10: Fish is not fresh and should not be consumed", "स्कोर > 10: मछली ताज़ा नहीं है और नहीं खानी चाहिए", "गुण > 10: मास ताजे नाही आणि खाऊ नये")
    )

    Spacer(Modifier.height(16.dp))

    Text(tr("Assessment Parameters", "मूल्यांकन मापदंड", "मूल्यमापन निकष"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
    Spacer(Modifier.height(8.dp))

    val parameters = remember {
        listOf(
            Triple(1, tr("General Appearance (Skin)", "सामान्य रूप (त्वचा)", "सामान्य स्वरूप (त्वचा)"), tr("Assess the shine and brightness of the fish skin", "मछली की त्वचा की चमक और उज्ज्वलता का मूल्यांकन करें", "माशाच्या त्वचेचा चमक आणि उजळपणा तपासा")) to listOf(
                0 to tr("Bright, shining", "उज्ज्वल, चमकदार", "तेजस्वी, चमकदार"),
                1 to tr("Bright", "उज्ज्वल", "तेजस्वी"),
                2 to tr("Dull", "मंद", "निस्तेज")
            ),
            Triple(2, tr("Bloodspot on gill cover", "गिल कवर पर रक्त धब्बा", "गिल आवरणावरील रक्ताचा डाग"), tr("Check for blood spots on the gill cover", "गिल कवर पर रक्त धब्बों की जांच करें", "गिल आवरणावर रक्ताचे डाग तपासा")) to listOf(
                0 to tr("None", "कुछ नहीं", "काहीही नाही"),
                1 to tr("Small, 10–30%", "छोटा, 10–30%", "लहान, 10–30%"),
                2 to tr("Big, 30–50%", "बड़ा, 30–50%", "मोठा, 30–50%"),
                3 to tr("Very big, 50–100%", "बहुत बड़ा, 50–100%", "फार मोठा, 50–100%")
            ),
            Triple(3, tr("Stiffness", "कठोरता", "कडकपणा"), tr("Test the firmness and stiffness of the fish body", "मछली के शरीर की कठोरता और दृढ़ता जाँचें", "माशाच्या शरीराचा कडकपणा व घट्टपणा तपासा")) to listOf(
                0 to tr("Stiff, in rigor mortis", "कठोर, रिगर मोरटिस में", "कडक, मृत्युपश्चात अवस्थेत"),
                1 to tr("Elastic", "लोचदार", "लोचदार"),
                2 to tr("Firm", "मजबूत", "घट्ट"),
                3 to tr("Soft", "नरम", "मऊ")
            ),
            Triple(4, tr("Belly", "पेट", "पोट"), tr("Examine the condition of the fish belly", "मछली के पेट की स्थिति देखें", "माशाच्या पोटाची अवस्था तपासा")) to listOf(
                0 to tr("Firm", "मजबूत", "घट्ट"),
                1 to tr("Soft", "नरम", "मऊ"),
                2 to tr("Belly burst", "पेट फट गया", "पोट फुटले")
            ),
            Triple(5, tr("Smell", "गंध", "वास"), tr("General smell of the fish", "मछली की सामान्य गंध", "माशाचा सर्वसाधारण वास")) to listOf(
                0 to tr("Fresh, seaweed/metallic", "ताजा, समुद्री शैवाल/धातुमय", "ताजा, समुद्री शैवाल/धातूचा वास"),
                1 to tr("Neutral", "तटस्थ", "तटस्थ"),
                2 to tr("Musty/sour", "सीलन/खट्टा", "बुरशीचा/आंबट"),
                3 to tr("Stale meat/rancid", "बासी मांस/सड़ा", "शिळे मांस/कुजका")
            ),
            Triple(6, tr("Eyes Clarity", "आंखों की पारदर्शिता", "डोळ्यांची स्वच्छता"), tr("Check the clarity of fish eyes", "मछली की आंखों की पारदर्शिता देखें", "माशाच्या डोळ्यांची पारदर्शकता तपासा")) to listOf(
                0 to tr("Clear", "साफ", "स्वच्छ"),
                1 to tr("Cloudy", "धुंधला", "ढगाळ")
            ),
            Triple(7, tr("Eyes Shape", "आंखों का आकार", "डोळ्यांचा आकार"), tr("Examine the shape of fish eyes", "मछली की आंखों का आकार देखें", "माशाच्या डोळ्यांचा आकार पाहा")) to listOf(
                0 to tr("Normal", "सामान्य", "सामान्य"),
                1 to tr("Plain", "सपाट", "सपाट"),
                2 to tr("Sunken", "धंसा हुआ", "खोल गेलेला")
            ),
            Triple(8, tr("Gills Colour", "गलफड़ों का रंग", "गलफडांचा रंग"), tr("Check the color of fish gills", "मछली के गलफड़ों का रंग देखें", "माशाच्या गलफडांचा रंग पाहा")) to listOf(
                0 to tr("Characteristic, red", "विशिष्ट, लाल", "विशिष्ट, लाल"),
                1 to tr("Faded, discoloured", "फीका, बदरंग", "फिका, वर्णहीन")
            ),
            Triple(9, tr("Gills Smell", "गलफड़ों की गंध", "गलफडांचा वास"), tr("Smell the fish gills", "मछली के गलफड़ों की गंध सूंघें", "माशाच्या गलफडांचा वास घ्या")) to listOf(
                0 to tr("Fresh, seaweed/metallic", "ताजा, समुद्री शैवाल/धातुमय", "ताजा, समुद्री शैवाल/धातूचा वास"),
                1 to tr("Neutral", "तटस्थ", "तटस्थ"),
                2 to tr("Sweaty/slightly rancid", "पसीने जैसा/थोड़ा दुर्गंधयुक्त", "घामट/थोडा कुजका"),
                3 to tr("Sour stink/stale, rancid", "खट्टा बदबू/बासी, बदबूदार", "आंबट दुर्गंध/शिळे, कुजका")
            )
        )
    }

    parameters.forEach { (triple, options) ->
        ExpandableParameterCard(
            index = triple.first,
            title = triple.second,
            description = triple.third,
            options = options
        )
        Spacer(Modifier.height(8.dp))
    }

    Spacer(Modifier.height(12.dp))
    Text(tr("Assessment Tips", "मूल्यांकन टिप्स", "मूल्यमापन टिप्स"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
    Spacer(Modifier.height(8.dp))

    TipCard(tr("Ensure proper lighting when examining fish appearance and color", "मछली की रूप और रंग जांचते समय पर्याप्त प्रकाश सुनिश्चित करें", "माशाचे स्वरूप व रंग तपासताना पुरेसे प्रकाश सुनिश्चित करा"))
    TipCard(tr("Take multiple smell tests from different areas (general body and gills)", "विभिन्न भागों (सामान्य शरीर और गलफड़े) से कई बार गंध परीक्षण करें", "विविध भागांमधून (शरीर व गलफडे) अनेक वास चाचण्या घ्या"))
    TipCard(tr("Gently press the fish to test firmness - fresh fish should feel firm and elastic", "मछली को हल्के से दबाकर दृढ़ता जांचें - ताजा मछली कठोर और लोचदार महसूस होती है", "माशावर हलके दाब देऊन घट्टपणा तपासा - ताजा मास घट्ट व लोचदार वाटतो"))
    TipCard(tr("Check eyes from different angles - fresh fish eyes should be clear and prominent", "आंखों को अलग-अलग कोण से देखें - ताजा मछली की आंखें साफ और उभरी हुई होनी चाहिए", "डोळे विविध कोनातून तपासा - ताज्या माशांचे डोळे स्वच्छ व उठावदार असतात"))

    Spacer(Modifier.height(16.dp))
    Button(
        onClick = onStartNewAssessment,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(tr("Start Fish Assessment", "मछली मूल्यांकन शुरू करें", "मास मूल्यमापन सुरू करा"))
    }
}

@Composable
private fun PrawnGuideContent(onStartPrawnAssessment: () -> Unit) {
    val tr = rememberTranslator()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(tr("Scoring System", "स्कोरिंग प्रणाली", "गुणांकन प्रणाली"), fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(tr("Total Score Range: 0 - 13 points", "कुल स्कोर सीमा: 0 - 13 अंक", "एकूण गुण श्रेणी: 0 - 13 गुण"), color = Color.Gray, fontSize = 13.sp)
            Text(tr("Freshness Threshold: ≤ 10 points", "ताजगी सीमा: ≤ 10 अंक", "ताजेपणा मर्यादा: ≤ 10 गुण"), color = Color.Gray, fontSize = 13.sp)
        }
    }

    Spacer(Modifier.height(10.dp))

    StatusRow(
        iconTint = Color(0xFF2E7D32),
        bg = Color(0xFF2E7D32).copy(alpha = 0.1f),
        text = tr("Score ≤ 10: Prawns are edible and safe to distribute", "स्कोर ≤ 10: झींगे खाने योग्य और वितरित करने सुरक्षित हैं", "गुण ≤ 10: कोळंबी खाण्यास व वितरित करण्यास सुरक्षित आहे")
    )
    Spacer(Modifier.height(6.dp))
    StatusRow(
        iconTint = Color(0xFFC62828),
        bg = Color(0xFFC62828).copy(alpha = 0.1f),
        text = tr("Score > 10: Prawns are not edible and should be held back", "स्कोर > 10: झींगे खाने योग्य नहीं हैं और रोकने चाहिए", "गुण > 10: कोळंबी खाण्यास योग्य नाही आणि थांबवावी")
    )

    Spacer(Modifier.height(16.dp))

    Text(tr("Assessment Parameters", "मूल्यांकन पैरामीटर", "मूल्यमापन मापदंड"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
    Spacer(Modifier.height(8.dp))

    val prawnParameters = remember {
        listOf(
            Triple(1, tr("Stiffness", "कठोरता", "कडकपणा"), tr("Press the body to gauge firmness and muscle tone", "मांसपेशियों की टोन और कठोरता जांचने के लिए शरीर दबाएं", "मांसपेसींचा टोन व कडकपणा तपासण्यासाठी शरीर दाबा")) to listOf(
                0 to tr("Stiff", "कठोर", "कडक"),
                1 to tr("Elastic", "लोचदार", "लोचदार"),
                2 to tr("Soft", "मुलायम", "मऊ"),
                3 to tr("Very soft", "बहुत मुलायम", "फार मऊ")
            ),
            Triple(2, tr("Exoskeleton", "बाह्य कंकाल", "बाह्य कंकाल"), tr("Inspect shell pigmentation and structure", "कवच की रंगत और संरचना का निरीक्षण करें", "कवचाची रंगत व रचना तपासा")) to listOf(
                0 to tr("Hard", "कठोर", "कडक"),
                1 to tr("Soft, normal pigmentation", "मुलायम, सामान्य रंग", "मऊ, सामान्य रंग"),
                2 to tr("Blackened exoskeleton and very soft", "काला पड़ा बाह्य कंकाल और बहुत मुलायम", "काळवंडलेला बाह्य कंकाल आणि फार मऊ"),
                3 to tr("Broken carapace and blackened body", "टूटा खोल और काला पड़ा शरीर", "तुटलेला कवच आणि काळवंडलेले शरीर")
            ),
            Triple(3, tr("Smell", "गंध", "वास"), tr("Assess odour near the head and gills", "सिर और गलफड़ों के पास गंध जांचें", "डोके व गलफडे जवळील वास तपासा")) to listOf(
                0 to tr("Fresh seaweed", "ताजा समुद्री शैवाल", "ताजी समुद्री गवत"),
                1 to tr("Neutral", "तटस्थ", "तटस्थ"),
                2 to tr("Musky", "मस्की", "मस्की"),
                3 to tr("Stale meat", "बासी मांस", "शिळे मांस")
            ),
            Triple(4, tr("Gills Colour", "गलफड़ों का रंग", "गलफडांचा रंग"), tr("Check gill tissue for discoloration", "गलफड़ों के ऊतकों में रंग बदलना देखें", "गलफडांच्या ऊतींमध्ये वर्ण बदल तपासा")) to listOf(
                0 to tr("Whitish cream", "सफेद-सा क्रीम", "पांढरट क्रीम"),
                2 to tr("Light brown", "हल्का भूरा", "फिकट तपकिरी"),
                3 to tr("Blackened", "काला पड़ा", "काळवंडलेला")
            ),
            Triple(5, tr("Eyes Colour", "आंखों का रंग", "डोळ्यांचा रंग"), tr("Observe the clarity of the eyes", "आंखों की स्पष्टता देखें", "डोळ्यांची स्वच्छता पाहा")) to listOf(
                0 to tr("Clear", "साफ", "स्वच्छ"),
                1 to tr("Blackened", "काला पड़ा", "काळवंडलेला")
            )
        )
    }

    prawnParameters.forEach { (triple, options) ->
        ExpandableParameterCard(
            index = triple.first,
            title = triple.second,
            description = triple.third,
            options = options
        )
        Spacer(Modifier.height(8.dp))
    }

    Spacer(Modifier.height(12.dp))
    Text(tr("Handling Tips", "हैंडलिंग टिप्स", "हँडलिंग टिप्स"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
    Spacer(Modifier.height(8.dp))

    TipCard(tr("Keep prawns on ice and assess stiffness immediately after off-loading", "झींगों को बर्फ पर रखें और उतारते ही कठोरता जांचें", "कोळंबी बर्फावर ठेवा आणि उतरल्याबरोबर कडकपणा तपासा"))
    TipCard(tr("Inspect joints for shell darkening—an early indicator of spoilage", "जोड़े पर खोल का काला पड़ना देखें—यह खराबी का प्रारंभिक संकेत है", "जोडांवरील कवच काळवंडले आहे का तपासा—हे खराब होण्याचे प्रारंभीचं लक्षण आहे"))
    TipCard(tr("Wipe excess slime before checking gill colour for a clear reading", "गलफड़ों का रंग जांचने से पहले अतिरिक्त चिपचिपाहट पोंछें ताकि रीडिंग साफ मिले", "गलफडांचा रंग पाहण्यापूर्वी अतिरिक्त चिकटपणा पुसा जेणेकरून स्पष्ट वाचन मिळेल"))
    TipCard(tr("Record borderline batches and repeat checks within an hour", "सीमा पर आने वाले बैच दर्ज करें और एक घंटे के भीतर दोबारा जांचें", "सीमेलगत बॅच नोंदवा व एका तासात पुनः तपासा"))

    Spacer(Modifier.height(16.dp))
    Button(
        onClick = onStartPrawnAssessment,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(tr("Start Prawn Assessment", "झींगा मूल्यांकन शुरू करें", "कोळंबी मूल्यमापन सुरू करा"))
    }
}

@Composable
private fun StatusRow(iconTint: Color, bg: Color, text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = bg,
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = iconTint
            )
            Spacer(Modifier.width(8.dp))
            Text(text)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpandableParameterCard(
    index: Int,
    title: String,
    description: String,
    options: List<Pair<Int, String>>
) {
    var expanded by remember { mutableStateOf(false) }
    val tr = rememberTranslator()
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        onClick = { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "$index", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Text(title, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            if (expanded) {
                Spacer(Modifier.height(6.dp))
                Text(description, color = Color.Gray, fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
                Divider()
                Spacer(Modifier.height(10.dp))
                Text(tr("Scoring Criteria:", "स्कोरिंग मानदंड:", "गुणांकन निकष:"), fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                options.forEach { (score, label) ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(score.toString(), color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(label)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun TipCard(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFFA000))
            Spacer(Modifier.width(8.dp))
            Text(text)
        }
    }
}
