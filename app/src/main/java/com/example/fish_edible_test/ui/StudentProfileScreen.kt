package com.example.fish_edible_test.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import android.content.SharedPreferences
import com.example.fish_edible_test.rememberTranslator
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
 

// Data class for student profile
data class StudentProfile(
    val fullName: String = "",
    val rollNumber: String = "",
    val studentClass: String = "",
    val course: String = ""
)

// SharedPreferences keys
private const val PREFS_NAME = "student_profile_prefs"
private const val KEY_FULL_NAME = "full_name"
private const val KEY_ROLL_NUMBER = "roll_number"
private const val KEY_CLASS = "class"
private const val KEY_COURSE = "course"

// Helper functions for SharedPreferences
fun saveStudentProfile(context: Context, profile: StudentProfile) {
    val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().apply {
        putString(KEY_FULL_NAME, profile.fullName)
        putString(KEY_ROLL_NUMBER, profile.rollNumber)
        putString(KEY_CLASS, profile.studentClass)
        putString(KEY_COURSE, profile.course)
        apply()
    }
}

fun loadStudentProfile(context: Context): StudentProfile {
    val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return StudentProfile(
        fullName = prefs.getString(KEY_FULL_NAME, "") ?: "",
        rollNumber = prefs.getString(KEY_ROLL_NUMBER, "") ?: "",
        studentClass = prefs.getString(KEY_CLASS, "") ?: "",
        course = prefs.getString(KEY_COURSE, "") ?: ""
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentProfileScreen(
    onBack: () -> Unit,
    context: Context,
    onCompleted: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    // Prefill fields from saved data
    var fullName by remember { mutableStateOf("") }
    var rollNumber by remember { mutableStateOf("") }
    var studentClass by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val saved = loadStudentProfile(context)
        fullName = saved.fullName
        rollNumber = saved.rollNumber
        studentClass = saved.studentClass
        course = saved.course

        // Also hydrate from UserProfile if present (used by Dashboard header)
        val navPrefs = context.getSharedPreferences("UserProfile", Context.MODE_PRIVATE)
        if (fullName.isBlank()) fullName = navPrefs.getString("name", "") ?: ""
        if (studentClass.isBlank()) studentClass = navPrefs.getString("division", "") ?: ""
        if (rollNumber.isBlank()) rollNumber = navPrefs.getString("roll", "") ?: ""
    }
    
    // State for save feedback
    var showSaveSuccess by remember { mutableStateOf(false) }
    var showFullNameError by remember { mutableStateOf(false) }
    var showRollNumberError by remember { mutableStateOf(false) }
    var showStudentClassError by remember { mutableStateOf(false) }
    var showCourseError by remember { mutableStateOf(false) }
    val tr = rememberTranslator()
    
    Scaffold(
        topBar = {
            Surface(
                color = Color(0xFF67E8F9),
                modifier = Modifier.fillMaxWidth()
            ) {
                TopAppBar(
                    title = { 
                        Text(
                            tr("Profile", "प्रोफ़ाइल", "प्रोफाइल"),
                            color = Color(0xFF0C1445),
                            fontWeight = FontWeight.Bold
                        ) 
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = tr("Back", "वापस", "मागे"),
                                tint = Color(0xFF0C1445)
                            )
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFE0F7FA),
                            Color(0xFFB2EBF2)
                        )
                    )
                )
                .padding(paddingValues)
        ) {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Student Profile Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Removed duplicate 'Profile' header row below the navigation bar
                        Divider(color = Color(0xFFE0E0E0))
                        
                        // Full Name Field
                        ProfileTextField(
                            label = tr("Full Name *", "पूरा नाम *", "पूर्ण नाव *"),
                            value = fullName,
                            onValueChange = { fullName = it },
                            placeholder = tr("Enter your full name", "अपना पूरा नाम दर्ज करें", "आपले पूर्ण नाव भरा"),
                            icon = Icons.Default.Person,
                            keyboardType = KeyboardType.Text
                        )
                        
                        // Roll Number Field
                        ProfileTextField(
                            label = tr("Roll Number *", "रोल नंबर *", "रोल नंबर *"),
                            value = rollNumber,
                            onValueChange = { rollNumber = it },
                            placeholder = tr("Enter your roll number", "अपना रोल नंबर दर्ज करें", "आपला रोल नंबर भरा"),
                            icon = Icons.Default.Info,
                            keyboardType = KeyboardType.Text
                        )
                        
                        // Class Field
                        ProfileTextField(
                            label = tr("Class *", "कक्षा *", "इयत्ता *"),
                            value = studentClass,
                            onValueChange = { studentClass = it },
                            placeholder = tr("e.g., Final Year, Semester 7", "उदा., अंतिम वर्ष, सेमेस्टर 7", "उदा., अंतिम वर्ष, सेमेस्टर 7"),
                            icon = Icons.Default.Person,
                            keyboardType = KeyboardType.Text
                        )
                        
                        // Course Field
                        ProfileTextField(
                            label = tr("Course *", "कोर्स *", "पाठ्यक्रम *"),
                            value = course,
                            onValueChange = { course = it },
                            placeholder = tr("e.g., B.Tech Computer Science, Marine Biology", "उदा., बी.टेक कंप्यूटर साइंस, मरीन बायोलॉजी", "उदा., बी.टेक कंप्युटर सायन्स, मरीन बायोलॉजी"),
                            icon = Icons.Default.Person,
                            keyboardType = KeyboardType.Text
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Save Button
                        val allValid = fullName.isNotBlank() && rollNumber.isNotBlank() && studentClass.isNotBlank() && course.isNotBlank()
                        Button(
                            onClick = {
                                val profile = StudentProfile(
                                    fullName = fullName.trim(),
                                    rollNumber = rollNumber.trim(),
                                    studentClass = studentClass.trim(),
                                    course = course.trim()
                                )
                                if (!allValid) return@Button
                                saveStudentProfile(context, profile)
                                showSaveSuccess = true
                                // Also save to required SharedPreferences for navigation flow
                                val navPrefs = context.getSharedPreferences("UserProfile", Context.MODE_PRIVATE)
                                navPrefs.edit().apply {
                                    putString("name", fullName.trim())
                                    putString("division", studentClass.trim())
                                    putString("roll", rollNumber.trim())
                                    apply()
                                }
                                // Navigate to Welcome after completion
                                onCompleted()
                                
                                // Hide success message after 2 seconds
                                coroutineScope.launch {
                                    delay(2000)
                                    showSaveSuccess = false
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFF67E8F9),
                                                Color(0xFF0891B2)
                                            )
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (allValid) tr("Save Profile", "प्रोफ़ाइल सहेजें", "प्रोफाइल जतन करा") else tr("Complete required fields", "आवश्यक फ़ील्ड पूरा करें", "आवश्यक फील्ड पूर्ण करा"),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        if (!allValid) {
                            Text(
                                text = tr("All fields marked * are required", "* चिह्नित सभी फ़ील्ड आवश्यक हैं", "* चिन्हांकित सर्व फील्ड आवश्यक आहेत"),
                                color = Color(0xFFF44336),
                                fontWeight = FontWeight.Medium
                            )
                        }
                        
                        // Success Message
                        if (showSaveSuccess) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFF4CAF50).copy(alpha = 0.1f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = tr("Success", "सफलता", "यश"),
                                        tint = Color(0xFF4CAF50),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = tr("Profile saved successfully!", "प्रोफ़ाइल सफलतापूर्वक सहेजी गई!", "प्रोफाइल यशस्वीपणे जतन झाली!"),
                                        color = Color(0xFF4CAF50),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
                
                // About Fish Testing Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF67E8F9),
                                        Color(0xFF0891B2)
                                    )
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(20.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = tr("Info", "जानकारी", "माहिती"),
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = tr("About Fish Testing", "मछली परीक्षण के बारे में", "मासा चाचणी बद्दल"),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            
                            Text(
                                text = tr(
                                    "This profile is linked to our fish edibility analysis system. Use this app to test fish samples and determine if they're safe for consumption using advanced testing methods.",
                                    "यह प्रोफ़ाइल हमारे मछली खाने-योग्यता विश्लेषण प्रणाली से जुड़ी है। उन्नत परीक्षण विधियों का उपयोग करके मछली नमूनों की जांच और उपभोग के लिए उनकी सुरक्षा तय करने हेतु इस ऐप का उपयोग करें।",
                                    "ही प्रोफाइल आमच्या मास खाण्यायोग्य विश्लेषण प्रणालीशी जोडलेली आहे. प्रगत चाचणी पद्धतींचा वापर करून मास नमुने तपासण्यासाठी आणि ते खाण्यास योग्य आहेत का हे ठरवण्यासाठी या अॅपचा वापर करा."
                                ),
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.95f),
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF67E8F9),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF0C1445)
            )
        }
        
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = Color(0xFF9E9E9E)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = Color(0xFF67E8F9),
                unfocusedBorderColor = Color(0xFFE0E0E0)
            ),
            textStyle = androidx.compose.ui.text.TextStyle(
                color = Color(0xFF0C1445)
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true
        )
    }
}

