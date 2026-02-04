package com.example.fish_edible_test

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fish_edible_test.data.AssessmentRepository
import com.example.fish_edible_test.rememberTranslator
import com.example.fish_edible_test.data.AssessmentEntity
import com.example.fish_edible_test.utils.ImageUtils
import android.util.Log
import kotlinx.coroutines.launch

private data class OptionScore(val score: Int, val label: String)
private data class AssessmentItem(
    val id: Int,
    val title: String,
    val description: String,
    val options: List<OptionScore>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FishAssessmentScreen(
    onBack: () -> Unit,
    onFishSelected: (Int) -> Unit,
    onSaved: () -> Unit = {}
) {
    val context = LocalContext.current
    val repository = remember { AssessmentRepository(context) }
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()
    val language = LocalAppLanguage.current
    val tr = rememberTranslator()

    var fishType by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    // ---- IMAGE PICKER STATE ----
    var imageUri by remember { mutableStateOf<String?>(null) }

// Launcher for picking an image from gallery
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            imageUri = uri.toString()  // Save URI string
        }
    }


    // Selection state: parameterId -> selected score
    val selections = remember { mutableStateMapOf<Int, Int>() }

    val items = remember(language) {
        listOf(
            AssessmentItem(
                id = 1,
                title = tr("General Appearance (Skin)", "सामान्य रूप (त्वचा)", "सामान्य स्वरूप (त्वचा)"),
                description = tr("Assess the shine and brightness of the fish skin", "मछली की त्वचा की चमक और उज्ज्वलता का मूल्यांकन करें", "माशांच्या त्वचेचा चमक आणि उजळपणा तपासा"),
                options = listOf(
                    OptionScore(0, tr("Bright, shining", "उज्ज्वल, चमकदार", "चमकदार, तेजस्वी")),
                    OptionScore(1, tr("Bright", "उज्ज्वल", "तेजस्वी")),
                    OptionScore(2, tr("Dull", "मंद", "निस्तेज"))
                )
            ),
            AssessmentItem(
                id = 2,
                title = tr("Bloodspot on gill cover", "गिल कवर पर रक्त के धब्बे", "गिल आवरणावरील रक्ताचे डाग"),
                description = tr("Check for blood spots on the gill cover", "गिल कवर पर रक्त के धब्बों की जांच करें", "गिल आवरणावर रक्ताचे डाग आहेत का हे तपासा"),
                options = listOf(
                    OptionScore(0, tr("None", "कुछ नहीं", "काहीही नाही")),
                    OptionScore(1, tr("Small, 10–30%", "छोटा, 10–30%", "लहान, 10–30%")),
                    OptionScore(2, tr("Big, 30–50%", "बड़ा, 30–50%", "मोठा, 30–50%")),
                    OptionScore(3, tr("Very big, 50–100%", "बहुत बड़ा, 50–100%", "फार मोठा, 50–100%"))
                )
            ),
            AssessmentItem(
                id = 3,
                title = tr("Stiffness", "कठोरता", "कडकपणा"),
                description = tr("Test the firmness and stiffness of the fish body", "मछली के शरीर की कठोरता और दृढ़ता जांचें", "माशाच्या शरीराचा कडकपणा व घट्टपणा तपासा"),
                options = listOf(
                    OptionScore(0, tr("Stiff, in rigor mortis", "कठोर, रिगर मोरटिस में", "कडक, मृत्युपश्चात अवस्थेत")),
                    OptionScore(1, tr("Elastic", "लोचदार", "लोचदार")),
                    OptionScore(2, tr("Firm", "मजबूत", "घट्ट")),
                    OptionScore(3, tr("Soft", "नरम", "मऊ"))
                )
            ),
            AssessmentItem(
                id = 4,
                title = tr("Belly", "पेट", "पोट"),
                description = tr("Examine the condition of the fish belly", "मछली के पेट की स्थिति जांचें", "माशाच्या पोटाची अवस्था पाहा"),
                options = listOf(
                    OptionScore(0, tr("Firm", "मजबूत", "घट्ट")),
                    OptionScore(1, tr("Soft", "नरम", "मऊ")),
                    OptionScore(2, tr("Belly burst", "पेट फटा", "पोट फुटले"))
                )
            ),
            AssessmentItem(
                id = 5,
                title = tr("Smell", "गंध", "वास"),
                description = tr("General smell of the fish", "मछली की सामान्य गंध", "माशाचा सर्वसाधारण वास"),
                options = listOf(
                    OptionScore(0, tr("Fresh, seaweed/metallic", "ताजा, समुद्री शैवाल/धातुमय", "ताजा, समुद्री शैवाल/धातूचा सुगंध")),
                    OptionScore(1, tr("Neutral", "सामान्य", "तटस्थ")),
                    OptionScore(2, tr("Musty/sour", "सीलन/खट्टा", "बुरशीदार/आंबट")),
                    OptionScore(3, tr("Stale meat/rancid", "बासी मांस/सड़ा हुआ", "शिळे मांस/दुर्गंधीयुक्त"))
                )
            ),
            AssessmentItem(
                id = 6,
                title = tr("Eyes Clarity", "आँखों की पारदर्शिता", "डोळ्यांची स्वच्छता"),
                description = tr("Check the clarity of fish eyes", "मछली की आँखों की पारदर्शिता जांचें", "माशाच्या डोळ्यांची पारदर्शकता तपासा"),
                options = listOf(
                    OptionScore(0, tr("Clear", "साफ", "स्वच्छ")),
                    OptionScore(1, tr("Cloudy", "धुंधला", "ढगाळ"))
                )
            ),
            AssessmentItem(
                id = 7,
                title = tr("Eyes Shape", "आँखों का आकार", "डोळ्यांचा आकार"),
                description = tr("Examine the shape of fish eyes", "मछली की आँखों का आकार देखें", "माशाच्या डोळ्यांचा आकार तपासा"),
                options = listOf(
                    OptionScore(0, tr("Normal", "सामान्य", "सामान्य")),
                    OptionScore(1, tr("Plain", "सपाट", "सपाट")),
                    OptionScore(2, tr("Sunken", "धंसा हुआ", "खोल गेलेला"))
                )
            ),
            AssessmentItem(
                id = 8,
                title = tr("Gills Colour", "गलफड़ों का रंग", "गलफडांचा रंग"),
                description = tr("Check the color of fish gills", "मछली के गलफड़ों का रंग जांचें", "माशाच्या गलफडांचा रंग पाहा"),
                options = listOf(
                    OptionScore(0, tr("Characteristic, red", "विशिष्ट, लाल", "विशिष्ट, लाल")),
                    OptionScore(1, tr("Faded, discoloured", "फीका, बदरंग", "फिका, वर्णहीन"))
                )
            ),
            AssessmentItem(
                id = 9,
                title = tr("Gills Smell", "गलफड़ा गंध", "गलफडांचा वास"),
                description = tr("Smell the fish gills", "मछली के गलफड़ों की गंध सूंघें", "माशाच्या गलफडांचा वास घ्या"),
                options = listOf(
                    OptionScore(0, tr("Fresh, seaweed/metallic", "ताजा, समुद्री शैवाल/धातुमय", "ताजा, समुद्री शैवाल/धातू")),
                    OptionScore(1, tr("Neutral", "तटस्थ", "तटस्थ")),
                    OptionScore(2, tr("Sweaty/slightly rancid", "पसीने जैसा/हल्का बदबूदार", "घामट/थोडा कुजका")),
                    OptionScore(3, tr("Sour stink/stale, rancid", "खट्टा बदबू/बासी, सड़ा", "आंबट दुर्गंध/शिळे, दुर्गंधी"))
                )
            )
        )
    }

    val totalScore = selections.values.sum()
    val completedCount = selections.size

    var showResult by remember { mutableStateOf(false) }
    var savedSuccessfully by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    val isEdible = totalScore <= 10

    // Function to save assessment
    fun saveAssessment() {
        if (selections.isNotEmpty()) {
            isSaving = true
            scope.launch {
                try {
                    // Save the image to internal storage if an image was selected
                    val savedImagePath = imageUri?.let { uriString ->
                        try {
                            // Save the image and get the file path
                            ImageUtils.saveImageToInternalStorage(context, uriString)
                        } catch (e: Exception) {
                            Log.e("FishAssessment", "Error saving image", e)
                            null
                        }
                    }

                    repository.insertAssessment(
                        fishType = fishType.ifBlank { "Unknown" },
                        totalScore = totalScore,
                        isEdible = isEdible,
                        notes = notes,
                        selections = selections.toMap(),
                        imageUri = savedImagePath
                    )
                    savedSuccessfully = true
                    isSaving = false
                    // Navigate back to Welcome/Dashboard after successful save
                    onSaved()
                } catch (e: Exception) {
                    e.printStackTrace()
                    isSaving = false
                }
            }
        }
    }

    // Function to reset for new assessment
    fun resetAssessment() {
        selections.clear()
        fishType = ""
        notes = ""
        showResult = false
        savedSuccessfully = false
        isSaving = false
    }

    if (showResult) {
        AlertDialog(
            onDismissRequest = { showResult = false },
            title = { Text(if (isEdible) tr("Fish is Edible", "मछली खाने योग्य है", "मास खाण्यास योग्य आहे") else tr("Fish is Not Edible", "मछली खाने योग्य नहीं है", "मास खाण्यास योग्य नाही")) },
            text = {
                Column {
                    Text(
                        text = tr("Total Score: %d/20\nThreshold: ≤10 is edible", "कुल स्कोर: %d/20\nसीमा: ≤10 खाने योग्य है", "एकूण गुण: %d/20\nमर्यादा: ≤10 खाण्यास योग्य") .format(totalScore),
                        color = if (isEdible) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                    if (savedSuccessfully) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = tr("✓ Assessment saved to history", "✓ मूल्यांकन इतिहास में सहेजा गया", "✓ मूल्यमापन इतिहासात जतन केले"),
                            color = Color(0xFF2E7D32),
                            fontSize = 12.sp
                        )
                    }
                    if (isSaving) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = tr("Saving...", "सहेज रहा है...", "जतन करत आहे..."),
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!savedSuccessfully && !isSaving) {
                            saveAssessment()
                        }
                    },
                    enabled = !savedSuccessfully && !isSaving
                ) {
                    Text(if (isSaving) tr("Saving...", "सहेजा जा रहा है...", "जतन होत आहे...") else tr("Save", "सहेजें", "जतन करा"))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { resetAssessment() }
                ) {
                    Text(tr("Fish Assessment", "मछली मूल्यांकन", "माशांचे मूल्यमापन"))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tr("Fish Assessment", "मछली मूल्यांकन", "माशांचे मूल्यमापन")) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = tr("Back", "वापस", "मागे"))
                    }
                },
                actions = {
                    // Progress badge like 0/9
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$completedCount/9",
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center
                        )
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
                .verticalScroll(scroll)
                .padding(16.dp)
        ) {
            // Fish info input
            OutlinedTextField(
                value = fishType,
                onValueChange = { fishType = it },
                placeholder = { Text(tr("Enter fish name (e.g., Salmon, Tuna)", "मछली का नाम दर्ज करें (जैसे, सालमन, टूना)", "माशाचे नाव लिहा (उदा., सॅल्मन, ट्यूना)"), textAlign = TextAlign.Start) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Score Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {Text(
                    text = tr("Current Score", "वर्तमान स्कोर", "सध्याचा गुण"),
                    color = Color.Gray,
                    fontSize = 14.sp
                )

                    Text(
                        text = "$totalScore/20",
                        fontSize = 26.sp,
                        color = if (isEdible) Color(0xFF2E7D32) else Color(0xFFC62828),
                        fontWeight = FontWeight.Bold
                    )

// ⭐ ONLY show message AFTER assessment is done
                    if (totalScore > 0) {
                        Text(
                            text = if (isEdible)
                                tr("Looking Fresh!", "ताजा दिख रहा है!", "ताजा दिसत आहे!")
                            else
                                tr("Not Fresh", "ताजा नहीं है", "ताजा नाही"),
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }

                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(tr("Assessment Parameters", "मूल्यांकन पैरामीटर", "मूल्यमापन मापदंड"), fontWeight = FontWeight.Bold, fontSize = 18.sp)

            Spacer(modifier = Modifier.height(8.dp))

            items.forEach { item ->
                ParameterCard(
                    index = item.id,
                    title = item.title,
                    description = item.description,
                    options = item.options,
                    selectedScore = selections[item.id],
                    onSelect = { score -> selections[item.id] = score }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(tr("Additional Notes (Optional)", "अतिरिक्त नोट्स (वैकल्पिक)", "अतिरिक्त नोंदी (पर्यायी)"), fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                placeholder = { Text(tr("Add any additional observations...", "कोई अतिरिक्त अवलोकन जोड़ें...", "अतिरिक्त निरीक्षणे जोडा...")) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))
            // Upload Image Button
            Button(
                onClick = { imagePicker.launch("image/*") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(tr("Upload Fish Image", "मछली की छवि अपलोड करें", "माशाचे चित्र अपलोड करा"))
            }


            Button(
                onClick = { showResult = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(tr("Complete Assessment", "मूल्यांकन पूरा करें", "मूल्यमापन पूर्ण करा"))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ParameterCard(
    index: Int,
    title: String,
    description: String,
    options: List<OptionScore>,
    selectedScore: Int?,
    onSelect: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // ----- TITLE IN ONE LINE (WHAT YOU WANT) -----
            Text(
                text = "$index. $title",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = description,
                color = Color.Gray,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Options
            options.forEach { option ->
                val isSelected = selectedScore == option.score

                Card(
                    onClick = { onSelect(option.score) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (isSelected) 2.dp else 1.dp
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected)
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    else
                                        MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option.score.toString(),
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = option.label,
                            color = if (isSelected)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
