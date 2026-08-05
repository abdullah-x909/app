package com.checkresultbd.app.ui.screens

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.os.Build
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import android.webkit.PrintDocumentAdapter
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.checkresultbd.app.R
import com.checkresultbd.app.ui.theme.PrimaryGreen
import java.io.OutputStream
import java.util.*

data class FakeFormData(
    val examType: String = "SSC OR EQUIVALENT",
    val year: String = "2026",
    val roll: String = "113474",
    val reg: String = "2xxxxx",
    val name: String = "NAME OF STUDENT",
    val fatherName: String = "FATHER'S NAME",
    val motherName: String = "MOTHER'S NAME",
    val board: String = "RAJSHAHI",
    val session: String = "2025-26",
    val group: String = "SCIENCE",
    val type: String = "REGULAR",
    val gender: String = "Male",
    val dob: String = "01-01-2010",
    val resultGpa: String = "5.00",
    val institute: String = "NAME OF INSTITUTION"
)

data class FakeSubject(
    var code: String,
    var name: String,
    var grade: String,
    val isContinuous: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FakeResultScreen(navController: NavController) {
    val context = LocalContext.current
    var formData by remember { mutableStateOf(FakeFormData()) }

    var subjectsList = remember {
        mutableStateListOf(
            FakeSubject("101", "BANGLA", "A+"),
            FakeSubject("107", "ENGLISH", "A+"),
            FakeSubject("109", "MATHEMATICS", "A+"),
            FakeSubject("150", "BANGLADESH AND GLOBAL STUDIES", "A+"),
            FakeSubject("111", "ISLAM AND MORAL EDUCATION", "A+"),
            FakeSubject("136", "PHYSICS", "A+"),
            FakeSubject("137", "CHEMISTRY", "A+"),
            FakeSubject("126", "HIGHER MATHEMATICS", "A+"),
            FakeSubject("154", "INFORMATION AND COMMUNICATION TECHNOLOGY", "A+"),
            FakeSubject("138", "BIOLOGY", "A+"),
            FakeSubject("147", "PHYSICAL EDUCATION, HEALTH AND SPORTS", "A+", isContinuous = true),
            FakeSubject("156", "CAREER EDUCATION", "A+", isContinuous = true)
        )
    }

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
                Text(text = "Official Result Maker", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(
                    text = "WEB BASED PUBLICATION SYSTEM",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen,
                    letterSpacing = 1.sp
                )
            }
            Box(modifier = Modifier.size(48.dp))
        }

        // Live HTML-like Preview using standard Compose UI
        ResultSheetPreview(formData = formData, subjects = subjectsList)

        // Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    saveResultAsImage(context, formData, subjectsList)
                },
                modifier = Modifier
                    .weight(1.5f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Download", tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save PNG Image", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
            }

            OutlinedButton(
                onClick = {
                    printResultCard(context, formData, subjectsList)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(width = 2.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen)
            ) {
                Icon(imageVector = Icons.Default.Send, contentDescription = "Print")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Print Result", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        // Editor Form
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Result Information",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen
                )

                OutlinedTextField(
                    value = formData.examType,
                    onValueChange = { formData = formData.copy(examType = it.uppercase(Locale.ROOT)) },
                    label = { Text("Examination Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = formData.year,
                        onValueChange = { formData = formData.copy(year = it) },
                        label = { Text("Year") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = formData.board,
                        onValueChange = { formData = formData.copy(board = it.uppercase(Locale.ROOT)) },
                        label = { Text("Board") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = formData.name,
                    onValueChange = { formData = formData.copy(name = it.uppercase(Locale.ROOT)) },
                    label = { Text("Student Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = formData.fatherName,
                    onValueChange = { formData = formData.copy(fatherName = it.uppercase(Locale.ROOT)) },
                    label = { Text("Father's Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = formData.motherName,
                    onValueChange = { formData = formData.copy(motherName = it.uppercase(Locale.ROOT)) },
                    label = { Text("Mother's Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = formData.roll,
                        onValueChange = { formData = formData.copy(roll = it) },
                        label = { Text("Roll No") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = formData.reg,
                        onValueChange = { formData = formData.copy(reg = it) },
                        label = { Text("Reg No") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = formData.group,
                        onValueChange = { formData = formData.copy(group = it.uppercase(Locale.ROOT)) },
                        label = { Text("Group") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = formData.resultGpa,
                        onValueChange = { formData = formData.copy(resultGpa = it) },
                        label = { Text("GPA") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = formData.institute,
                    onValueChange = { formData = formData.copy(institute = it.uppercase(Locale.ROOT)) },
                    label = { Text("Institution Name") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Grade Sheet Editor
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Grade Sheet Editor",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen
                )

                subjectsList.forEachIndexed { i, sub ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = sub.code,
                            onValueChange = { subjectsList[i] = sub.copy(code = it) },
                            modifier = Modifier.width(64.dp),
                            singleLine = true,
                            colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = PrimaryGreen)
                        )
                        OutlinedTextField(
                            value = sub.name,
                            onValueChange = { subjectsList[i] = sub.copy(name = it.uppercase(Locale.ROOT)) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = PrimaryGreen)
                        )
                        OutlinedTextField(
                            value = sub.grade,
                            onValueChange = { subjectsList[i] = sub.copy(grade = it.uppercase(Locale.ROOT)) },
                            modifier = Modifier.width(56.dp),
                            singleLine = true,
                            colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = PrimaryGreen)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ResultSheetPreview(formData: FakeFormData, subjects: List<FakeSubject>) {
    // Mimics the HTML government publication template in Compose
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.LightGray),
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            // Gov Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF007814))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(Color.White, RoundedCornerShape(4.dp))
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.gov),
                        contentDescription = "BD Logo",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column {
                    Text(
                        text = "WEB BASED RESULT PUBLICATION SYSTEM FOR EDUCATION BOARD",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "JSC/JDC/SSC/DAKHIL/HSC/ALIM AND EQUIVALENT EXAMINATION",
                        fontSize = 8.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Title
                Text(
                    text = "Result of ${formData.examType} Examination - ${formData.year}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                // Info Table Title
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF007814))
                        .padding(4.dp)
                ) {
                    Text(
                        text = "Student Information Summary",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Info Summary Table Grid
                Column(modifier = Modifier.border(1.dp, Color.LightGray)) {
                    InfoGridRow("Roll No", formData.roll, "Registration No", formData.reg)
                    Divider(color = Color.LightGray)
                    InfoGridRowFull("Name of Student", formData.name)
                    Divider(color = Color.LightGray)
                    InfoGridRowFull("Father's Name", formData.fatherName)
                    Divider(color = Color.LightGray)
                    InfoGridRowFull("Mother's Name", formData.motherName)
                    Divider(color = Color.LightGray)
                    InfoGridRow("Board", formData.board, "Session", formData.session)
                    Divider(color = Color.LightGray)
                    InfoGridRowFull("Group", formData.group)
                    Divider(color = Color.LightGray)
                    InfoGridRow("Result", "GPA=${formData.resultGpa}", "Date of Birth", formData.dob, value1Color = Color(0xFF007814))
                    Divider(color = Color.LightGray)
                    InfoGridRowFull("Name of Institute", formData.institute)
                }

                // Regular Grades title
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF007814))
                        .padding(4.dp)
                ) {
                    Text(
                        text = "Subject-wise Grade/Marks",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Regular Grades Table
                Column(modifier = Modifier.border(1.dp, Color.LightGray)) {
                    // Header
                    Row(
                        modifier = Modifier.background(Color(0xFFF3F4F6)).padding(6.dp)
                    ) {
                        Text("Code", modifier = Modifier.weight(1f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black, textAlign = TextAlign.Center)
                        Text("Subject Name", modifier = Modifier.weight(3f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Text("Grade", modifier = Modifier.weight(1f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black, textAlign = TextAlign.Center)
                    }
                    Divider(color = Color.LightGray)

                    subjects.filter { !it.isContinuous }.forEachIndexed { idx, sub ->
                        Row(
                            modifier = Modifier
                                .background(if (idx % 2 == 0) Color.White else Color(0xFFF9FAFB))
                                .padding(6.dp)
                        ) {
                            Text(sub.code, modifier = Modifier.weight(1f), fontSize = 9.sp, color = Color.DarkGray, textAlign = TextAlign.Center)
                            Text(sub.name, modifier = Modifier.weight(3f), fontSize = 9.sp, color = Color.DarkGray)
                            Text(sub.grade, modifier = Modifier.weight(1f), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Black, textAlign = TextAlign.Center)
                        }
                        Divider(color = Color.LightGray)
                    }
                }

                // Continuous Grades title
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF007814))
                        .padding(4.dp)
                ) {
                    Text(
                        text = "Subject-wise Grade/Marks for Continuous Assessment",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Continuous Grades Table
                Column(modifier = Modifier.border(1.dp, Color.LightGray)) {
                    // Header
                    Row(
                        modifier = Modifier.background(Color(0xFFF3F4F6)).padding(6.dp)
                    ) {
                        Text("Code", modifier = Modifier.weight(1f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black, textAlign = TextAlign.Center)
                        Text("Subject Name", modifier = Modifier.weight(3f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Text("Grade", modifier = Modifier.weight(1f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black, textAlign = TextAlign.Center)
                    }
                    Divider(color = Color.LightGray)

                    subjects.filter { it.isContinuous }.forEachIndexed { idx, sub ->
                        Row(
                            modifier = Modifier
                                .background(if (idx % 2 == 0) Color.White else Color(0xFFF9FAFB))
                                .padding(6.dp)
                        ) {
                            Text(sub.code, modifier = Modifier.weight(1f), fontSize = 9.sp, color = Color.DarkGray, textAlign = TextAlign.Center)
                            Text(sub.name, modifier = Modifier.weight(3f), fontSize = 9.sp, color = Color.DarkGray)
                            Text(sub.grade, modifier = Modifier.weight(1f), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Black, textAlign = TextAlign.Center)
                        }
                        Divider(color = Color.LightGray)
                    }
                }

                // Footer
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Powered by Inter-Education Board Coordination Committee", fontSize = 8.sp, color = Color.Gray)
                    Text("Result Information Maintenance and Update: Respective Board", fontSize = 8.sp, color = Color.Gray)
                    Text("© All rights reserved", fontSize = 8.sp, color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun InfoGridRow(lbl1: String, val1: String, lbl2: String, val2: String, value1Color: Color = Color.Black) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Box(modifier = Modifier.weight(1f).padding(6.dp)) {
            Text(lbl1, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
        }
        Divider(modifier = Modifier.fillMaxHeight().width(1.dp), color = Color.LightGray)
        Box(modifier = Modifier.weight(1.5f).padding(6.dp)) {
            Text(val1, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = value1Color)
        }
        Divider(modifier = Modifier.fillMaxHeight().width(1.dp), color = Color.LightGray)
        Box(modifier = Modifier.weight(1f).padding(6.dp)) {
            Text(lbl2, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
        }
        Divider(modifier = Modifier.fillMaxHeight().width(1.dp), color = Color.LightGray)
        Box(modifier = Modifier.weight(1.5f).padding(6.dp)) {
            Text(val2, fontSize = 9.sp, color = Color.Black)
        }
    }
}

@Composable
fun InfoGridRowFull(lbl: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Box(modifier = Modifier.weight(1f).padding(6.dp)) {
            Text(lbl, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
        }
        Divider(modifier = Modifier.fillMaxHeight().width(1.dp), color = Color.LightGray)
        Box(modifier = Modifier.weight(4f).padding(6.dp)) {
            Text(value, fontSize = 9.sp, color = Color.Black)
        }
    }
}

fun printResultCard(context: Context, formData: FakeFormData, subjects: List<FakeSubject>) {
    // Native printing: Loads a hidden WebView with the HTML result page, and executes Android PrintManager.
    val webView = WebView(context)
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView?, url: String?) {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
            val jobName = "CheckResultBD_Result_${formData.roll}"
            val printAdapter = webView.createPrintDocumentAdapter(jobName)
            printManager.print(jobName, printAdapter, PrintAttributes.Builder().build())
        }
    }

    val regularRowsHtml = subjects.filter { !it.isContinuous }.mapIndexed { idx, sub ->
        "<tr style='background:${if (idx % 2 == 0) "#ffffff" else "#f9f9f9"}'>" +
                "<td style='border:1px solid #ddd;padding:6px;text-align:center;'>${sub.code}</td>" +
                "<td style='border:1px solid #ddd;padding:6px;'>${sub.name}</td>" +
                "<td style='border:1px solid #ddd;padding:6px;text-align:center;font-weight:bold;'>${sub.grade}</td>" +
                "</tr>"
    }.joinToString("")

    val continuousRowsHtml = subjects.filter { it.isContinuous }.mapIndexed { idx, sub ->
        "<tr style='background:${if (idx % 2 == 0) "#ffffff" else "#f9f9f9"}'>" +
                "<td style='border:1px solid #ddd;padding:6px;text-align:center;'>${sub.code}</td>" +
                "<td style='border:1px solid #ddd;padding:6px;'>${sub.name}</td>" +
                "<td style='border:1px solid #ddd;padding:6px;text-align:center;font-weight:bold;'>${sub.grade}</td>" +
                "</tr>"
    }.joinToString("")

    val html = """
        <html>
        <body style='font-family:Arial,sans-serif;padding:20px;color:#333;'>
            <div style='background:#007814;padding:12px;display:flex;align-items:center;color:white;border-radius:4px;'>
                <div style='background:white;padding:4px;border-radius:4px;margin-right:12px;display:flex;'>
                    <span style='font-size:24px;'>🎓</span>
                </div>
                <div>
                    <h3 style='margin:0;font-size:14px;'>WEB BASED RESULT PUBLICATION SYSTEM FOR EDUCATION BOARD</h3>
                    <p style='margin:2px 0 0;font-size:10px;opacity:0.9;'>JSC/JDC/SSC/DAKHIL/HSC/ALIM AND EQUIVALENT EXAMINATION</p>
                </div>
            </div>
            
            <h3 style='text-align:center;font-size:14px;margin:16px 0;'>Result of ${formData.examType} Examination - ${formData.year}</h3>
            
            <div style='background:#007814;color:white;padding:4px;font-weight:bold;font-size:11px;'>Student Information Summary</div>
            <table style='width:100%;border-collapse:collapse;margin-bottom:16px;font-size:11px;'>
                <tr>
                    <td style='border:1px solid #ddd;padding:6px;font-weight:bold;width:20%;'>Roll No</td>
                    <td style='border:1px solid #ddd;padding:6px;width:30%;'>${formData.roll}</td>
                    <td style='border:1px solid #ddd;padding:6px;font-weight:bold;width:20%;'>Registration No</td>
                    <td style='border:1px solid #ddd;padding:6px;width:30%;'>${formData.reg}</td>
                </tr>
                <tr>
                    <td style='border:1px solid #ddd;padding:6px;font-weight:bold;'>Name of Student</td>
                    <td colspan='3' style='border:1px solid #ddd;padding:6px;'>${formData.name}</td>
                </tr>
                <tr>
                    <td style='border:1px solid #ddd;padding:6px;font-weight:bold;'>Father's Name</td>
                    <td colspan='3' style='border:1px solid #ddd;padding:6px;'>${formData.fatherName}</td>
                </tr>
                <tr>
                    <td style='border:1px solid #ddd;padding:6px;font-weight:bold;'>Mother's Name</td>
                    <td colspan='3' style='border:1px solid #ddd;padding:6px;'>${formData.motherName}</td>
                </tr>
                <tr style='background:#f9f9f9;'>
                    <td style='border:1px solid #ddd;padding:6px;font-weight:bold;'>Board</td>
                    <td style='border:1px solid #ddd;padding:6px;'>${formData.board}</td>
                    <td style='border:1px solid #ddd;padding:6px;font-weight:bold;'>Session</td>
                    <td style='border:1px solid #ddd;padding:6px;'>${formData.session}</td>
                </tr>
                <tr>
                    <td style='border:1px solid #ddd;padding:6px;font-weight:bold;'>Group</td>
                    <td style='border:1px solid #ddd;padding:6px;'>${formData.group}</td>
                    <td colspan='2' style='border:1px solid #ddd;padding:6px;'>Type: ${formData.type} | Gender: ${formData.gender}</td>
                </tr>
                <tr style='background:#f9f9f9;'>
                    <td style='border:1px solid #ddd;padding:6px;font-weight:bold;'>Result</td>
                    <td style='border:1px solid #ddd;padding:6px;font-weight:bold;color:#007814;'>GPA=${formData.resultGpa}</td>
                    <td style='border:1px solid #ddd;padding:6px;font-weight:bold;'>Date of Birth</td>
                    <td style='border:1px solid #ddd;padding:6px;'>${formData.dob}</td>
                </tr>
                <tr>
                    <td style='border:1px solid #ddd;padding:6px;font-weight:bold;'>Name of Institute</td>
                    <td colspan='3' style='border:1px solid #ddd;padding:6px;'>${formData.institute}</td>
                </tr>
            </table>

            <div style='background:#007814;color:white;padding:4px;font-weight:bold;font-size:11px;'>Subject-wise Grade/Marks</div>
            <table style='width:100%;border-collapse:collapse;margin-bottom:16px;font-size:11px;'>
                <thead>
                    <tr style='background:#f3f4f6;'>
                        <th style='border:1px solid #ddd;padding:6px;width:20%;'>Code</th>
                        <th style='border:1px solid #ddd;padding:6px;text-align:left;'>Subject Name</th>
                        <th style='border:1px solid #ddd;padding:6px;width:20%;'>Grade</th>
                    </tr>
                </thead>
                <tbody>
                    $regularRowsHtml
                </tbody>
            </table>

            <div style='background:#007814;color:white;padding:4px;font-weight:bold;font-size:11px;'>Subject-wise Grade/Marks for Continuous Assessment</div>
            <table style='width:100%;border-collapse:collapse;margin-bottom:16px;font-size:11px;'>
                <thead>
                    <tr style='background:#f3f4f6;'>
                        <th style='border:1px solid #ddd;padding:6px;width:20%;'>Code</th>
                        <th style='border:1px solid #ddd;padding:6px;text-align:left;'>Subject Name</th>
                        <th style='border:1px solid #ddd;padding:6px;width:20%;'>Grade</th>
                    </tr>
                </thead>
                <tbody>
                    $continuousRowsHtml
                </tbody>
            </table>
            
            <div style='margin-top:30px;border-top:1px solid #eee;padding-top:10px;font-size:10px;color:#777;text-align:center;'>
                <p style='margin:0;'>Powered by <i>Inter-Education Board Coordination Committee</i></p>
                <p style='margin:2px 0 0;'>Result Information Maintenance and Update: <i>Respective Board</i></p>
                <p style='margin:2px 0 0;'>© All rights reserved</p>
            </div>
        </body>
        </html>
    """.trimIndent()

    webView.loadDataWithBaseURL("https://educationboardresults.gov.bd", html, "text/html", "UTF-8", null)
}

fun saveResultAsImage(context: Context, formData: FakeFormData, subjects: List<FakeSubject>) {
    // Generate bitmap directly using Native Android Canvas
    val width = 1200
    val rowHeight = 44
    val cardPadding = 30
    
    val regularSubs = subjects.filter { !it.isContinuous }
    val continuousSubs = subjects.filter { it.isContinuous }
    
    // Estimate total height needed
    var totalHeight = 0
    totalHeight += cardPadding + 100 // Header
    totalHeight += 40 + 20 // Title
    totalHeight += 30 + (rowHeight * 8) + 20 // Info summary table
    totalHeight += 30 + 40 + (rowHeight * regularSubs.size) + 20 // Regular grades table
    totalHeight += 30 + 40 + (rowHeight * continuousSubs.size) + 40 // Continuous grades table
    totalHeight += 120 // Footer

    val bitmap = Bitmap.createBitmap(width, totalHeight, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    
    // Background
    val bgPaint = Paint().apply { color = android.graphics.Color.WHITE }
    canvas.drawRect(0f, 0f, width.toFloat(), totalHeight.toFloat(), bgPaint)

    // Paints
    val primaryGreenPaint = Paint().apply { color = 0xFF007814.toInt(); style = Paint.Style.FILL }
    val borderPaint = Paint().apply { color = 0xFFDDDDDD.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f }
    val textWhitePaint = Paint().apply { color = android.graphics.Color.WHITE; textSize = 22f; isAntiAlias = true; fontWeight = 700 }
    val textWhiteSmallPaint = Paint().apply { color = android.graphics.Color.WHITE; textSize = 16f; isAntiAlias = true }
    
    val textBoldPaint = Paint().apply { color = android.graphics.Color.BLACK; textSize = 20f; isAntiAlias = true; fontWeight = 700 }
    val textRegularPaint = Paint().apply { color = 0xFF333333.toInt(); textSize = 20f; isAntiAlias = true }
    val textMutedPaint = Paint().apply { color = 0xFF666666.toInt(); textSize = 18f; isAntiAlias = true }
    
    var currentY = cardPadding.toFloat()

    // 1. Draw Green Header
    canvas.drawRect(cardPadding.toFloat(), currentY, (width - cardPadding).toFloat(), currentY + 120f, primaryGreenPaint)
    
    // Draw Logo Box (draw a circle logo in white)
    val logoRect = Rect(cardPadding + 20, currentY.toInt() + 20, cardPadding + 100, currentY.toInt() + 100)
    val logoBgPaint = Paint().apply { color = android.graphics.Color.WHITE }
    canvas.drawRect(logoRect, logoBgPaint)
    
    // Try to load the gov logo from resources
    try {
        val options = BitmapFactory.Options().apply { inScaled = false }
        val logoSrc = BitmapFactory.decodeResource(context.resources, R.drawable.gov, options)
        if (logoSrc != null) {
            canvas.drawBitmap(logoSrc, null, logoRect, Paint())
        }
    } catch (e: Exception) {
        // Fallback to text logo if resource load fails
        val logoTextPaint = Paint().apply { color = 0xFF007814.toInt(); textSize = 40f; isAntiAlias = true }
        canvas.drawText("🎓", (cardPadding + 32).toFloat(), currentY + 74f, logoTextPaint)
    }

    canvas.drawText("WEB BASED RESULT PUBLICATION SYSTEM FOR EDUCATION BOARD", (cardPadding + 120).toFloat(), currentY + 56f, textWhitePaint)
    canvas.drawText("JSC/JDC/SSC/DAKHIL/HSC/ALIM AND EQUIVALENT EXAMINATION", (cardPadding + 120).toFloat(), currentY + 88f, textWhiteSmallPaint)
    
    currentY += 120f + 30f

    // 2. Title
    val titleText = "Result of ${formData.examType} Examination - ${formData.year}"
    val titleWidth = textBoldPaint.measureText(titleText)
    canvas.drawText(titleText, (width - titleWidth) / 2f, currentY, textBoldPaint)
    
    currentY += 30f

    // 3. Info summary table
    canvas.drawRect(cardPadding.toFloat(), currentY, (width - cardPadding).toFloat(), currentY + 36f, primaryGreenPaint)
    canvas.drawText("Student Information Summary", (cardPadding + 12).toFloat(), currentY + 26f, textWhitePaint)
    currentY += 36f

    // Table Content Grid drawing helper
    fun drawGridRow(leftVal: String, midVal: String, rightVal1: String, rightVal2: String) {
        val y = currentY
        canvas.drawRect(cardPadding.toFloat(), y, (width - cardPadding).toFloat(), y + rowHeight, borderPaint)
        
        // draw line dividers
        val colWidth = (width - 2 * cardPadding) / 4f
        canvas.drawLine(cardPadding + colWidth, y, cardPadding + colWidth, y + rowHeight, borderPaint)
        canvas.drawLine(cardPadding + colWidth * 2, y, cardPadding + colWidth * 2, y + rowHeight, borderPaint)
        canvas.drawLine(cardPadding + colWidth * 3, y, cardPadding + colWidth * 3, y + rowHeight, borderPaint)

        canvas.drawText(leftVal, (cardPadding + 10).toFloat(), y + 30f, textMutedPaint)
        canvas.drawText(midVal, (cardPadding + colWidth + 10), y + 30f, textRegularPaint)
        canvas.drawText(rightVal1, (cardPadding + colWidth * 2 + 10), y + 30f, textMutedPaint)
        
        val rightPaint = if (rightVal2.contains("GPA")) {
            Paint(textBoldPaint).apply { color = 0xFF007814.toInt() }
        } else {
            textRegularPaint
        }
        canvas.drawText(rightVal2, (cardPadding + colWidth * 3 + 10), y + 30f, rightPaint)
        currentY += rowHeight
    }

    fun drawGridRowFull(leftVal: String, fullVal: String) {
        val y = currentY
        canvas.drawRect(cardPadding.toFloat(), y, (width - cardPadding).toFloat(), y + rowHeight, borderPaint)
        
        val colWidth = (width - 2 * cardPadding) / 4f
        canvas.drawLine(cardPadding + colWidth, y, cardPadding + colWidth, y + rowHeight, borderPaint)

        canvas.drawText(leftVal, (cardPadding + 10).toFloat(), y + 30f, textMutedPaint)
        canvas.drawText(fullVal, (cardPadding + colWidth + 10), y + 30f, textRegularPaint)
        currentY += rowHeight
    }

    drawGridRow("Roll No", formData.roll, "Registration No", formData.reg)
    drawGridRowFull("Name of Student", formData.name)
    drawGridRowFull("Father's Name", formData.fatherName)
    drawGridRowFull("Mother's Name", formData.motherName)
    drawGridRow("Board", formData.board, "Session", formData.session)
    drawGridRowFull("Group", formData.group)
    drawGridRow("Result", "GPA=${formData.resultGpa}", "Date of Birth", formData.dob)
    drawGridRowFull("Name of Institute", formData.institute)

    currentY += 20f

    // 4. Regular Grades
    canvas.drawRect(cardPadding.toFloat(), currentY, (width - cardPadding).toFloat(), currentY + 36f, primaryGreenPaint)
    canvas.drawText("Subject-wise Grade/Marks", (cardPadding + 12).toFloat(), currentY + 26f, textWhitePaint)
    currentY += 36f

    // Regular Grades Header
    val colCodeWidth = 150f
    val colGradeWidth = 150f
    val colSubNameWidth = width - 2 * cardPadding - colCodeWidth - colGradeWidth

    val headerPaint = Paint().apply { color = 0xFFEEEEEE.toInt(); style = Paint.Style.FILL }
    
    fun drawGradeRow(code: String, name: String, grade: String, isHeader: Boolean, isAlternate: Boolean) {
        val y = currentY
        if (isHeader) {
            canvas.drawRect(cardPadding.toFloat(), y, (width - cardPadding).toFloat(), y + rowHeight, headerPaint)
        } else if (isAlternate) {
            canvas.drawRect(cardPadding.toFloat(), y, (width - cardPadding).toFloat(), y + rowHeight, Paint().apply { color = 0xFFFAFAFA.toInt() })
        }
        canvas.drawRect(cardPadding.toFloat(), y, (width - cardPadding).toFloat(), y + rowHeight, borderPaint)
        
        // dividers
        canvas.drawLine(cardPadding + colCodeWidth, y, cardPadding + colCodeWidth, y + rowHeight, borderPaint)
        canvas.drawLine(cardPadding + colCodeWidth + colSubNameWidth, y, cardPadding + colCodeWidth + colSubNameWidth, y + rowHeight, borderPaint)

        val codePaint = if (isHeader) textBoldPaint else textRegularPaint
        val namePaint = if (isHeader) textBoldPaint else textRegularPaint
        val gradePaint = if (isHeader) textBoldPaint else Paint(textBoldPaint).apply { color = if (grade == "F") Color.Red.value.toInt() else android.graphics.Color.BLACK }

        // draw center aligned code and grade
        val codeW = codePaint.measureText(code)
        canvas.drawText(code, cardPadding + (colCodeWidth - codeW) / 2f, y + 30f, codePaint)
        
        canvas.drawText(name, cardPadding + colCodeWidth + 15f, y + 30f, namePaint)
        
        val gradeW = gradePaint.measureText(grade)
        canvas.drawText(grade, cardPadding + colCodeWidth + colSubNameWidth + (colGradeWidth - gradeW) / 2f, y + 30f, gradePaint)
        
        currentY += rowHeight
    }

    drawGradeRow("Code", "Subject Name", "Grade", isHeader = true, isAlternate = false)
    regularSubs.forEachIndexed { i, sub ->
        drawGradeRow(sub.code, sub.name, sub.grade, isHeader = false, isAlternate = i % 2 == 1)
    }

    currentY += 20f

    // 5. Continuous Assessment
    canvas.drawRect(cardPadding.toFloat(), currentY, (width - cardPadding).toFloat(), currentY + 36f, primaryGreenPaint)
    canvas.drawText("Subject-wise Grade/Marks for Continuous Assessment", (cardPadding + 12).toFloat(), currentY + 26f, textWhitePaint)
    currentY += 36f

    drawGradeRow("Code", "Subject Name", "Grade", isHeader = true, isAlternate = false)
    continuousSubs.forEachIndexed { i, sub ->
        drawGradeRow(sub.code, sub.name, sub.grade, isHeader = false, isAlternate = i % 2 == 1)
    }

    currentY += 30f

    // 6. Footer
    val fLine1 = "Powered by Inter-Education Board Coordination Committee"
    val fLine2 = "Result Information Maintenance and Update: Respective Board"
    val fLine3 = "© All rights reserved"
    
    val fLine1W = textMutedPaint.measureText(fLine1)
    val fLine2W = textMutedPaint.measureText(fLine2)
    val fLine3W = textMutedPaint.measureText(fLine3)

    canvas.drawText(fLine1, (width - fLine1W) / 2f, currentY, textMutedPaint)
    canvas.drawText(fLine2, (width - fLine2W) / 2f, currentY + 30f, textMutedPaint)
    canvas.drawText(fLine3, (width - fLine3W) / 2f, currentY + 60f, textMutedPaint)

    // Save to device
    try {
        val resolver = context.contentResolver
        val filename = "CheckResultBD_Result_${formData.roll}_${System.currentTimeMillis()}.png"
        
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/CheckResultBD")
            }
        }

        val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        if (imageUri != null) {
            val outputStream: OutputStream? = resolver.openOutputStream(imageUri)
            if (outputStream != null) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                outputStream.close()
                Toast.makeText(context, "PNG saved successfully to Gallery!", Toast.LENGTH_LONG).show()
                return
            }
        }
        Toast.makeText(context, "Failed to open output stream", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Failed to save image: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
