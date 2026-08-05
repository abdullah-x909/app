package com.checkresultbd.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.checkresultbd.app.ui.components.ConfettiEffect
import com.checkresultbd.app.ui.theme.PrimaryGreen
import java.util.Locale

data class Subject(
    val id: String,
    val label: String,
    val isOptional: Boolean = false
)

data class StreamConfig(
    val groups: List<String>,
    val divisor: (String) -> Int,
    val subjects: (String) -> List<Subject>
)

data class CalculationResult(
    val gpa: String,
    val grade: String,
    val summary: String,
    val isPass: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(navController: NavController) {
    val streams = remember { listOf("ssc", "hsc", "dakhil", "alim", "vocational") }
    val streamLabels = remember {
        mapOf(
            "ssc" to "SSC",
            "hsc" to "HSC",
            "dakhil" to "Dakhil",
            "alim" to "Alim",
            "vocational" to "Vocational"
        )
    }

    var selectedStream by remember { mutableStateOf("ssc") }

    val configs = remember {
        mapOf(
            "ssc" to StreamConfig(
                groups = listOf("Science", "Commerce", "Humanities"),
                divisor = { 9 },
                subjects = { group ->
                    val list = mutableListOf(
                        Subject("b1", "Bangla"),
                        Subject("e1", "English"),
                        Subject("m1", "Mathematics"),
                        Subject("r1", "Religion"),
                        Subject("ict", "ICT"),
                        Subject("bgs", "BGS")
                    )
                    when (group) {
                        "Science" -> list.addAll(listOf(Subject("p1", "Physics"), Subject("c1", "Chemistry"), Subject("b2", "Biology / H.Math")))
                        "Commerce" -> list.addAll(listOf(Subject("ac1", "Accounting"), Subject("bs1", "Business Ent."), Subject("f1", "Finance")))
                        else -> list.addAll(listOf(Subject("civ", "Civics"), Subject("geo", "Geography"), Subject("his", "History")))
                    }
                    list.add(Subject("opt", "Optional Subject", isOptional = true))
                    list
                }
            ),
            "hsc" to StreamConfig(
                groups = listOf("Science", "Business", "Humanities"),
                divisor = { 6 },
                subjects = { group ->
                    val list = mutableListOf(
                        Subject("b1", "Bangla"),
                        Subject("e1", "English"),
                        Subject("ict", "ICT")
                    )
                    when (group) {
                        "Science" -> list.addAll(listOf(Subject("p1", "Physics"), Subject("c1", "Chemistry"), Subject("e3", "Biology / H.Math")))
                        "Business" -> list.addAll(listOf(Subject("ac1", "Accounting"), Subject("bom", "Business Org."), Subject("f1", "Finance / Production")))
                        else -> list.addAll(listOf(Subject("civ", "Civics"), Subject("sw1", "Social Work"), Subject("his", "History")))
                    }
                    list.add(Subject("opt", "Optional Subject", isOptional = true))
                    list
                }
            ),
            "dakhil" to StreamConfig(
                groups = listOf("General", "Science", "Mujabbid"),
                divisor = { 10 },
                subjects = { group ->
                    val list = mutableListOf(
                        Subject("q1", "Quran Majid"),
                        Subject("h1", "Hadith Sharif"),
                        Subject("f1", "Al-Fiqh"),
                        Subject("a1", "Arabic"),
                        Subject("ict", "ICT"),
                        Subject("m1", "Mathematics"),
                        Subject("b1", "Bangla"),
                        Subject("e1", "English")
                    )
                    when (group) {
                        "Science" -> list.addAll(listOf(Subject("p1", "Physics"), Subject("c1", "Chemistry")))
                        "General" -> list.addAll(listOf(Subject("ih", "Islamic History"), Subject("man1", "Mantiq")))
                        else -> list.addAll(listOf(Subject("taj1", "Tajweed 1"), Subject("taj2", "Tajweed 2")))
                    }
                    list.add(Subject("opt", "Optional Subject", isOptional = true))
                    list
                }
            ),
            "alim" to StreamConfig(
                groups = listOf("General", "Science", "Mujabbid"),
                divisor = { group -> if (group == "Science") 14 else 13 },
                subjects = { group ->
                    val list = mutableListOf(
                        Subject("q1", "Quran Majid"),
                        Subject("h1", "Hadith Sharif"),
                        Subject("f1", "Fiqh 1st"),
                        Subject("b1", "Bangla 1st"),
                        Subject("b2", "Bangla 2nd"),
                        Subject("e1", "English 1st"),
                        Subject("e2", "English 2nd"),
                        Subject("ict", "ICT")
                    )
                    when (group) {
                        "Science" -> list.addAll(
                            listOf(
                                Subject("a1", "Arabic (Single)"),
                                Subject("p1", "Physics 1st"),
                                Subject("p2", "Physics 2nd"),
                                Subject("c1", "Chemistry 1st"),
                                Subject("c2", "Chemistry 2nd"),
                                Subject("elec", "Elective (Bio/Math)")
                            )
                        )
                        "General" -> list.addAll(
                            listOf(
                                Subject("f2", "Fiqh 2nd"),
                                Subject("ar1", "Arabic 1st"),
                                Subject("ar2", "Arabic 2nd"),
                                Subject("ih", "Islamic History"),
                                Subject("bm", "Balaghah & Mantiq")
                            )
                        )
                        else -> list.addAll(
                            listOf(
                                Subject("ar1", "Arabic 1st"),
                                Subject("ar2", "Arabic 2nd"),
                                Subject("tj1", "Tajwid 1st"),
                                Subject("tj2", "Tajwid 2nd"),
                                Subject("qr1", "Qiraat")
                            )
                        )
                    }
                    list.add(Subject("opt", "Optional Subject", isOptional = true))
                    list
                }
            ),
            "vocational" to StreamConfig(
                groups = listOf("General Trade", "Specialized"),
                divisor = { 10 },
                subjects = {
                    listOf(
                        Subject("b1", "Bangla"),
                        Subject("e1", "English"),
                        Subject("m1", "Mathematics"),
                        Subject("r1", "Religion & Moral Edu."),
                        Subject("ict", "ICT"),
                        Subject("ss", "Social Science"),
                        Subject("p1", "Physics"),
                        Subject("c1", "Chemistry"),
                        Subject("t1", "Trade-1 (Paper 1 & 2)"),
                        Subject("t2", "Trade-2 (Paper 1 & 2)"),
                        Subject("opt", "Optional Subject", isOptional = true)
                    )
                }
            )
        )
    }

    val currentConfig = configs[selectedStream]!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "GPA Calculator", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = "ACADEMIC TOOLS", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen, letterSpacing = 2.sp)
            }
            Box(modifier = Modifier.size(48.dp))
        }

        // Stream Selector Horizontal Scroll
        ScrollableTabRow(
            selectedTabIndex = streams.indexOf(selectedStream),
            edgePadding = 0.dp,
            indicator = {},
            divider = {},
            containerColor = Color.Transparent,
            modifier = Modifier.fillMaxWidth()
        ) {
            streams.forEach { stream ->
                val selected = selectedStream == stream
                Tab(
                    selected = selected,
                    onClick = { selectedStream = stream },
                    text = {
                        Text(
                            text = streamLabels[stream] ?: stream.uppercase(Locale.ROOT),
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )
                    },
                    selectedContentColor = Color.White,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) PrimaryGreen else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .height(36.dp)
                )
            }
        }

        // Calculator Component
        CalculatorModuleView(
            streamKey = selectedStream,
            config = currentConfig
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorModuleView(streamKey: String, config: StreamConfig) {
    var selectedGroup by remember(streamKey) { mutableStateOf(config.groups[0]) }
    var inputType by remember { mutableStateOf("grade") } // grade or point
    val grades = remember(streamKey, selectedGroup) { mutableStateMapOf<String, String>() }
    var result by remember { mutableStateOf<CalculationResult?>(null) }
    var showConfetti by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val subjects = remember(streamKey, selectedGroup) { config.subjects(selectedGroup) }

    val gradeToPoint = remember {
        mapOf(
            "A+" to 5.0,
            "A" to 4.0,
            "A-" to 3.5,
            "B" to 3.0,
            "C" to 2.0,
            "D" to 1.0,
            "F" to 0.0
        )
    }

    if (showConfetti) {
        ConfettiEffect(onFinished = { showConfetti = false })
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Title & Input type switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(PrimaryGreen.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Menu, contentDescription = "Tool", tint = PrimaryGreen, modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text(text = "${streamKey.uppercase(Locale.ROOT)} Tool", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(text = "Enter results for calculation", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // Switch
                Row(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (inputType == "grade") MaterialTheme.colorScheme.surface else Color.Transparent)
                            .clickable {
                                inputType = "grade"
                                grades.clear()
                                result = null
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Grade", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (inputType == "grade") PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (inputType == "point") MaterialTheme.colorScheme.surface else Color.Transparent)
                            .clickable {
                                inputType = "point"
                                grades.clear()
                                result = null
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Point", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (inputType == "point") PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Group Choose
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("CHOOSE GROUP", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    config.groups.forEach { group ->
                        val selected = selectedGroup == group
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) PrimaryGreen else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .clickable {
                                    selectedGroup = group
                                    result = null
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = group,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Subject inputs list
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("SUBJECT VALUES", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen, letterSpacing = 1.sp)
                subjects.forEach { subject ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (subject.isOptional) PrimaryGreen.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surfaceVariant.copy(
                                    alpha = 0.3f
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        if (subject.isOptional) PrimaryGreen else MaterialTheme.colorScheme.outline.copy(
                                            alpha = 0.2f
                                        ), RoundedCornerShape(6.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (subject.isOptional) "O" else "C",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (subject.isOptional) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = subject.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Input Selector or Textfield
                        if (inputType == "grade") {
                            var expanded by remember { mutableStateOf(false) }
                            val currentVal = grades[subject.id] ?: ""
                            Box {
                                OutlinedButton(
                                    onClick = { expanded = true },
                                    modifier = Modifier.width(110.dp).height(36.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(currentVal.ifEmpty { "Grade" }, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Down", modifier = Modifier.size(14.dp))
                                    }
                                }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    gradeToPoint.keys.forEach { g ->
                                        DropdownMenuItem(
                                            text = { Text(g, fontSize = 12.sp) },
                                            onClick = {
                                                grades[subject.id] = g
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        } else {
                            val currentVal = grades[subject.id] ?: ""
                            OutlinedTextField(
                                value = currentVal,
                                onValueChange = {
                                    var valText = it
                                    val floatVal = valText.toFloatOrNull()
                                    if (floatVal != null && floatVal > 5f) valText = "5.0"
                                    grades[subject.id] = valText
                                },
                                placeholder = { Text("0.00", fontSize = 11.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.width(100.dp).height(46.dp),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                }
            }

            // Calculate Button
            Button(
                onClick = {
                    val compulsory = subjects.filter { !it.isOptional }
                    val optional = subjects.firstOrNull { it.isOptional }

                    // Validate
                    for (sub in compulsory) {
                        val v = grades[sub.id] ?: ""
                        if (v.isEmpty()) {
                            Toast.makeText(context, "Please enter value for ${sub.label}", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                    }

                    var hasFailed = false
                    var compulsoryPoints = 0.0

                    compulsory.forEach { sub ->
                        val v = grades[sub.id] ?: "F"
                        val pt = if (inputType == "grade") {
                            gradeToPoint[v] ?: 0.0
                        } else {
                            v.toDoubleOrNull() ?: 0.0
                        }
                        if (pt == 0.0) hasFailed = true
                        compulsoryPoints += pt
                    }

                    val optVal = optional?.let { grades[it.id] } ?: ""
                    val optPoint = if (inputType == "grade") {
                        gradeToPoint[optVal] ?: 0.0
                    } else {
                        optVal.toDoubleOrNull() ?: 0.0
                    }

                    val bonus = Math.max(0.0, optPoint - 2.0)
                    val div = config.divisor(selectedGroup).toDouble()
                    var calculatedGpa = (compulsoryPoints + bonus) / div

                    // Special Alim/Dakhil correction (3.75 adjustment to 3.50)
                    val rawGpaRounded = String.format(Locale.ROOT, "%.2f", calculatedGpa).toDouble()
                    if ((streamKey == "dakhil" || streamKey == "alim") && rawGpaRounded == 3.75) {
                        calculatedGpa = 3.50
                    }

                    val finalGpa = if (hasFailed) 0.0 else Math.min(5.0, calculatedGpa)

                    // Determine Grade
                    val gradeText = when {
                        finalGpa >= 5.0 -> "A+"
                        finalGpa >= 4.0 -> "A"
                        finalGpa >= 3.5 -> "A-"
                        finalGpa >= 3.0 -> "B"
                        finalGpa >= 2.0 -> "C"
                        finalGpa >= 1.0 -> "D"
                        else -> "F"
                    }

                    val summaryText = if (finalGpa > 0.0) {
                        when (gradeText) {
                            "A+" -> "অসাধারণ ফলাফল! অভিনন্দন!"
                            "A" -> "চমৎকার ফলাফল! খুব ভালো করেছ।"
                            "A-" -> "ভালো ফলাফল! আরও উন্নতির চেষ্টা কর।"
                            else -> "মোটামুটি ভালো ফলাফল।"
                        }
                    } else {
                        "দুঃখিত, আপনি এক বা একাধিক বিষয়ে অকৃতকার্য হয়েছেন।"
                    }

                    result = CalculationResult(
                        gpa = String.format(Locale.ROOT, "%.2f", finalGpa),
                        grade = gradeText,
                        summary = summaryText,
                        isPass = finalGpa > 0.0
                    )
                    
                    if (finalGpa > 0.0) {
                        showConfetti = true
                    }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text("Calculate Result", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }

    // Results Summary Overlay
    result?.let { res ->
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
                ) {
                    ResultCircle(label = "Grade", value = res.grade, color = if (res.isPass) PrimaryGreen else Color(0xFFEF4444))
                    ResultCircle(label = "GPA", value = res.gpa, color = if (res.isPass) PrimaryGreen else Color(0xFFEF4444))
                }

                Text(
                    text = "RESULT BREAKDOWN",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen,
                    letterSpacing = 2.sp
                )

                Text(
                    text = res.summary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )

                TextButton(
                    onClick = {
                        grades.clear()
                        result = null
                    }
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Start Over", fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                }
            }
        }
    }
}

@Composable
fun ResultCircle(label: String, value: String, color: Color) {
    Box(
        modifier = Modifier
            .size(96.dp)
            .clip(RoundedCornerShape(48.dp))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = label.uppercase(Locale.ROOT), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.8f))
            Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White)
        }
    }
}
