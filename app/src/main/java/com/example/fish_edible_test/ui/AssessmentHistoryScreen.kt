package com.example.fish_edible_test

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.fish_edible_test.data.AssessmentEntity
import com.example.fish_edible_test.data.AssessmentRepository
import java.text.SimpleDateFormat
import java.util.*
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch

@Composable
fun loadImagePainter(uriString: String): AsyncImagePainter {
    return rememberAsyncImagePainter(model = uriString)
}





@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssessmentHistoryScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { AssessmentRepository(context) }
    var assessments by remember { mutableStateOf<List<AssessmentEntity>>(emptyList()) }
    val tr = rememberTranslator()



    LaunchedEffect(Unit) {
        repository.getAllAssessments().collect { assessmentList ->
            assessments = assessmentList
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tr("Assessment History", "मूल्यांकन इतिहास", "मूल्यमापन इतिहास")) },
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (assessments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Simple placeholder icon circle
                        Surface(
                            modifier = Modifier.size(96.dp),
                            color = Color(0xFFE3F2FD),
                            shape = RoundedCornerShape(48.dp)
                        ) {}
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = tr("No assessments yet", "अभी तक कोई मूल्यांकन नहीं", "अजून कोणतेही मूल्यमापन नाही"),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF374151)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = tr("Complete your first assessment to see it here", "अपना पहला मूल्यांकन पूरा करें ताकि यहाँ दिखाई दे", "पहिले मूल्यमापन पूर्ण करा आणि ते येथे पाहा"),
                            color = Color(0xFF6B7280),
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                Text(
                    text = tr("All Assessments (%d)", "सभी मूल्यांकन (%d)", "सर्व मूल्यमापन (%d)").format(assessments.size),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                assessments.forEach { assessment ->
                    AssessmentHistoryCard(assessment, repository, tr)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AssessmentHistoryCard(
    assessment: AssessmentEntity,
    repository: AssessmentRepository,
    tr: (String, String, String) -> String
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault())
    val formattedDate = dateFormat.format(Date(assessment.timestampMs))
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {

        Column(modifier = Modifier.padding(16.dp)) {

            // ---------------- TOP ROW ----------------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(modifier = Modifier.weight(1f)) {
                    Text(assessment.fishType, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(formattedDate, color = Color.Gray, fontSize = 12.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = if (assessment.isEdible) Color(0xFF4CAF50) else Color(0xFFF44336),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (assessment.isEdible) tr("Fresh", "ताज़ा", "ताजा")
                            else tr("Not Fresh", "ताज़ा नहीं", "ताजे नाही"),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(onClick = {
                        scope.launch { repository.deleteAssessment(assessment.id) }
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ---------------- SCORE + IMAGE ----------------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                // SCORE + NOTES COLUMN
                Column(modifier = Modifier.weight(1f)) {
                    Text(tr("Total Score", "कुल स्कोर", "एकूण गुण"), color = Color.Gray, fontSize = 12.sp)
                    Text(
                        "${assessment.totalScore}/20",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = if (assessment.isEdible) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )

                    // NOTES (VISIBLE AGAIN)
                    if (assessment.notes.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(tr("Notes", "नोट्स", "नोट्स"), color = Color.Gray, fontSize = 12.sp)
                        Text(
                            assessment.notes,
                            fontSize = 13.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // IMAGE ON RIGHT
                var showFullImage by remember { mutableStateOf(false) }

                assessment.imageUri?.let { uriString ->
                    Card(
                        modifier = Modifier
                            .size(80.dp)
                            .padding(start = 12.dp)
                            .clickable { showFullImage = true },
                        shape = RoundedCornerShape(8.dp),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Image(
                            painter = loadImagePainter(uriString),
                            contentDescription = "Assessment Image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // FULLSCREEN IMAGE DIALOG
                if (showFullImage && assessment.imageUri != null) {
                    Dialog(onDismissRequest = { showFullImage = false }) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Image(
                                painter = loadImagePainter(assessment.imageUri),
                                contentDescription = "Full Size Image",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clickable { showFullImage = false }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ---------------- DOWNLOAD PDF ----------------
            Button(
                onClick = {
                    generateAssessmentPDF(
                        context = context,
                        type = if (assessment.fishType.lowercase().contains("prawn")) "prawn" else "fish",
                        name = assessment.fishType,
                        date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(assessment.timestampMs)),
                        day = SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(assessment.timestampMs)),
                        time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(assessment.timestampMs)),
                        totalScore = assessment.totalScore.toString(),
                        statement = if (assessment.notes.isBlank()) "No notes" else assessment.notes,
                        result = if (assessment.isEdible) "Fresh" else "Not Fresh",
                        selections = assessment.selections,
                        imageUri = assessment.imageUri
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Download PDF")
            }
        }
    }
}

