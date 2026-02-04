package com.example.fish_edible_test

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
import kotlinx.coroutines.launch

private data class PrawnOption(val score: Int, val label: String)

private data class PrawnAssessmentItem(
    val id: Int,
    val title: String,
    val description: String,
    val options: List<PrawnOption>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrawnAssessmentScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit = {}
) {
    val context = LocalContext.current
    val repository = remember { AssessmentRepository(context) }
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var batchInfo by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    val selections = remember { mutableStateMapOf<Int, Int>() }

    val tr = rememberTranslator()

    val parameters = remember(tr) {
        listOf(
            PrawnAssessmentItem(
                id = 1,
                title = tr("Stiffness", "कठोरता", "कडकपणा"),
                description = tr("Press the body to gauge stiffness", "कठोरता मापने के लिए शरीर दबाएं", "कडकपणा तपासण्यासाठी शरीर दाबा"),
                options = listOf(
                    PrawnOption(0, tr("Stiff", "कठोर", "कडक")),
                    PrawnOption(1, tr("Elastic", "लोचदार", "लोचदार")),
                    PrawnOption(2, tr("Soft", "मुलायम", "मऊ")),
                    PrawnOption(3, tr("Very soft", "बहुत मुलायम", "फार मऊ"))
                )
            ),
            PrawnAssessmentItem(
                id = 2,
                title = tr("Exoskeleton", "बाह्य कंकाल", "बाह्य कंकाल"),
                description = tr("Observe shell integrity and pigmentation", "खोल की मजबूती और रंग देखें", "कवचाची मजबुती व रंग पाहा"),
                options = listOf(
                    PrawnOption(0, tr("Hard", "कठोर", "कडक")),
                    PrawnOption(1, tr("Soft (normal pigmentation)", "मुलायम (सामान्य रंगत)", "मऊ (सामान्य रंग)")),
                    PrawnOption(2, tr("Blackened & very soft", "काला पड़ा और बहुत मुलायम", "काळवंडलेला आणि खूप मऊ")),
                    PrawnOption(3, tr("Broken carapace & blackened body", "टूटा खोल और काला पड़ा शरीर", "तुटलेला कवच आणि काळवंडलेले शरीर"))
                )
            ),
            PrawnAssessmentItem(
                id = 3,
                title = tr("Smell", "गंध", "वास"),
                description = tr("Assess general odour", "सामान्य गंध जांचें", "सामान्य वास तपासा"),
                options = listOf(
                    PrawnOption(0, tr("Fresh seaweed", "ताजा समुद्री शैवाल", "ताजी समुद्री गवत")),
                    PrawnOption(1, tr("Neutral", "तटस्थ", "तटस्थ")),
                    PrawnOption(2, tr("Musky", "मस्की", "मस्की")),
                    PrawnOption(3, tr("Stale meat", "बासी मांस", "शिळे मांस"))
                )
            ),
            PrawnAssessmentItem(
                id = 4,
                title = tr("Gills Colour", "गलफड़ों का रंग", "गलफडांचा रंग"),
                description = tr("Inspect gill coloration", "गलफड़ों का रंग जांचें", "गलफडांचा रंग तपासा"),
                options = listOf(
                    PrawnOption(0, tr("Whitish cream", "सफेद-सा क्रीम", "पांढरट क्रीम")),
                    PrawnOption(2, tr("Light brown", "हल्का भूरा", "फिकट तपकिरी")),
                    PrawnOption(3, tr("Blackened", "काला पड़ा", "काळवंडलेला"))
                )
            ),
            PrawnAssessmentItem(
                id = 5,
                title = tr("Eyes Colour", "आंखों का रंग", "डोळ्यांचा रंग"),
                description = tr("Check the colour clarity of the eyes", "आंखों की रंगत की स्पष्टता जांचें", "डोळ्यांच्या रंगाची स्पष्टता तपासा"),
                options = listOf(
                    PrawnOption(0, tr("Clear", "साफ", "स्वच्छ")),
                    PrawnOption(2, tr("Blackened", "काला पड़ा", "काळवंडलेला"))
                )
            )
        )
    }

    val totalScore = selections.values.sum()
    val completed = selections.size
    val isEdible = totalScore <= 7

    var showResult by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }

    fun saveAssessment() {
        if (selections.isEmpty()) return
        saving = true
        scope.launch {
            try {

                repository.insertAssessment(
                    fishType = batchInfo.ifBlank { tr("Prawn batch", "झींगा बैच", "कोळंबी बॅच") },
                    totalScore = totalScore,
                    isEdible = isEdible,
                    notes = notes,
                    selections = selections.toMap(),
                    imageUri = null


                )
                saved = true
                saving = false
                onSaved()
            } catch (e: Exception) {
                e.printStackTrace()
                saving = false
            }
        }
    }

    fun resetAssessment() {
        selections.clear()
        batchInfo = ""
        notes = ""
        showResult = false
        saved = false
        saving = false
    }

    if (showResult) {
        AlertDialog(
            onDismissRequest = { showResult = false },
            title = { Text(if (isEdible) tr("Prawns are Edible", "झींगे खाने योग्य हैं", "कोळंबी खाण्यास योग्य आहे") else tr("Prawns are Not Edible", "झींगे खाने योग्य नहीं हैं", "कोळंबी खाण्यास योग्य नाही")) },
            text = {
                Text(
                    text = tr("Total Score: %d/14\nThreshold: ≤7 is edible", "कुल स्कोर: %d/13\nसीमा: ≤7 खाने योग्य है", "एकूण गुण: %d/7\nमर्यादा: ≤7 खाण्यास योग्य").format(totalScore),
                    color = if (isEdible) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
            },
            confirmButton = {
                Button(
                    onClick = { if (!saved && !saving) saveAssessment() },
                    enabled = !saved && !saving
                ) { Text(if (saving) tr("Saving...", "सहेजा जा रहा है...", "जतन होत आहे...") else tr("Save", "सहेजें", "जतन करा")) }
            },
            dismissButton = {
                TextButton(onClick = { resetAssessment() }) {
                    Text(tr("Prawn Assessment", "झींगा मूल्यमापन", "कोळंबी मूल्यमापन"))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tr("Prawn Assessment", "झींगा मूल्यमापन", "कोळंबी मूल्यमापन")) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = tr("Back", "वापस", "मागे"))
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$completed/5",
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
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = batchInfo,
                onValueChange = { batchInfo = it },
                placeholder = { Text(tr("Enter prawn batch or species", "झींगा बैच या प्रजाति दर्ज करें", "कोळंबी बॅच किंवा प्रजाती लिहा")) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(tr("Current Score", "वर्तमान स्कोर", "सध्याचा गुण"), color = Color.Gray, fontSize = 14.sp)
                    Text(
                        text = "$totalScore/14",
                        fontSize = 26.sp,
                        color = if (isEdible) Color(0xFF2E7D32) else Color(0xFFC62828),
                        fontWeight = FontWeight.Bold
                    )
                    if (completed == parameters.size) {
                        Text(
                            text = if (isEdible)
                                tr("Batch looks fresh", "बैच ताज़ा दिख रहा है", "बॅच ताजा दिसत आहे")
                            else
                                tr("Batch not edible", "बैच खाने योग्य नहीं", "बॅच खाण्यास योग्य नाही"),
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }

                }
            }

            Spacer(Modifier.height(16.dp))
            Text(tr("Assessment Parameters", "मूल्यांकन पैरामीटर", "मूल्यमापन मापदंड"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))

            parameters.forEach { item ->
                PrawnParameterCard(
                    item = item,
                    selectedScore = selections[item.id],
                    onSelect = { selections[item.id] = it }
                )
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(8.dp))
            Text(tr("Additional Notes (Optional)", "अतिरिक्त नोट्स (वैकल्पिक)", "अतिरिक्त नोंदी (पर्यायी)"), fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                placeholder = { Text(tr("Add any additional observations...", "कोई अतिरिक्त अवलोकन जोड़ें...", "अतिरिक्त निरीक्षणे जोडा...")) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))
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
private fun PrawnParameterCard(
    item: PrawnAssessmentItem,
    selectedScore: Int?,
    onSelect: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // ⭐ ID + title in same line
            Text(
                text = "${item.id}. ${item.title}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = item.description,
                color = Color.Gray,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(8.dp))

            // Options list
            item.options.forEach { option ->
                val isSelected = selectedScore == option.score

                Card(
                    onClick = { onSelect(option.score) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor =
                        if (isSelected)
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                        else
                            MaterialTheme.colorScheme.surface
                    ),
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

                        Spacer(Modifier.width(12.dp))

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
