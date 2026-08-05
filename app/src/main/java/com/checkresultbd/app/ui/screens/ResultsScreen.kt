package com.checkresultbd.app.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.checkresultbd.app.R
import com.checkresultbd.app.ui.theme.PrimaryGreen
import java.net.URLEncoder
import java.util.*

data class BoardPortal(
    val name: String,
    val subtitle: String,
    val icon: ImageVector,
    val url: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(navController: NavController) {
    var activeTab by remember { mutableStateOf("main") }
    var showOfficialForm by remember { mutableStateOf(false) }

    val boardPortals = remember {
        listOf(
            BoardPortal("Dhaka", "CENTRAL BOARD", Icons.Default.Home, "https://result.dhakaeducationboard.gov.bd/v2/home"),
            BoardPortal("Rajshahi", "NORTHERN HUB", Icons.Default.Home, "https://result.rajshahiboard.gov.bd/v2/home"),
            BoardPortal("Sylhet", "TEA GARDENS", Icons.Default.Home, "https://result.sylhetboard.gov.bd/v2/home"),
            BoardPortal("Chattogram", "PORT DIVISION", Icons.Default.Home, "https://eboardresults.com/v2/home?board=chittagong"),
            BoardPortal("Cumilla", "HERITAGE SITE", Icons.Default.Home, "https://eboardresults.com/v2/home?board=comilla"),
            BoardPortal("Jashore", "CONNECTIVITY HUB", Icons.Default.Home, "https://eboardresults.com/v2/home?board=jessore"),
            BoardPortal("Barisal", "DELTA REGION", Icons.Default.Home, "https://eboardresults.com/v2/home?board=barisal"),
            BoardPortal("Dinajpur", "HIGHLANDS", Icons.Default.Home, "https://eboardresults.com/v2/home?board=dinajpur"),
            BoardPortal("Mymensingh", "RIVERINE BASIN", Icons.Default.Home, "https://eboardresults.com/v2/home?board=mymensingh"),
            BoardPortal("Madrasah", "ALIA & DAKHIL", Icons.Default.Home, "https://eboardresults.com/v2/home?board=madrasah"),
            BoardPortal("Technical", "VOCATIONAL HUB", Icons.Default.Home, "https://eboardresults.com/v2/home?board=tec")
        )
    }

    if (showOfficialForm) {
        OfficialFormScreen(
            onBack = { showOfficialForm = false },
            onSubmit = { exam, year, board, roll, reg, captcha ->
                val postData = "exam=$exam&year=$year&board=$board&roll=$roll&reg=$reg&value=$captcha"
                val encodedPostData = Base64.getEncoder().encodeToString(postData.toByteArray())
                navController.navigate("webview?url=${URLEncoder.encode("https://educationboardresults.gov.bd/v2/getres", "UTF-8")}&postData=$encodedPostData")
            }
        )
    } else {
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
                Text(
                    text = "Check Result BD",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Box(modifier = Modifier.size(48.dp)) // Spacer for balance
            }

            // Title
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.width(32.dp).height(2.dp).background(PrimaryGreen))
                    Text(
                        text = "ACADEMIC PORTAL",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen,
                        letterSpacing = 1.sp
                    )
                }
                Text(
                    text = "Check Result",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Official government portals. If the search button fails inside the app, use \"Open in Browser\".",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Tab bar
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TabButton(
                        text = "Main Site",
                        selected = activeTab == "main",
                        modifier = Modifier.weight(1f),
                        onClick = { activeTab = "main" }
                    )
                    TabButton(
                        text = "Board Wise",
                        selected = activeTab == "board",
                        modifier = Modifier.weight(1f),
                        onClick = { activeTab = "board" }
                    )
                }
            }

            // Tab content
            if (activeTab == "main") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column {
                            Text(
                                text = "Official Results System",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Official government infrastructure. Optimized for direct checking.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = { showOfficialForm = true },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Search, contentDescription = "Web", tint = Color.White)
                                    Text("Official Site", fontWeight = FontWeight.Black, color = Color.White)
                                }
                                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Open", tint = Color.White.copy(alpha = 0.5f))
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                navController.navigate("webview?url=${URLEncoder.encode("https://eboardresults.com/v2/home", "UTF-8")}")
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen),
                            border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Share, contentDescription = "Link")
                                    Text("eBoard Site", fontWeight = FontWeight.Black)
                                }
                                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Open", tint = PrimaryGreen.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val chunkedPortals = boardPortals.chunked(2)
                    chunkedPortals.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { board ->
                                BoardCard(
                                    board = board,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        navController.navigate("webview?url=${URLEncoder.encode(board.url, "UTF-8")}")
                                    }
                                )
                            }
                            if (row.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Advisory Banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFEF4444).copy(alpha = 0.05f)
                ),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    width = 1.dp
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFFEF4444).copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alert",
                            tint = Color(0xFFEF4444)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Traffic Advisory",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEF4444)
                        )
                        Text(
                            text = "If the government portal blocks the result view within our secure bridge, please use the Open in Browser button above.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TabButton(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) PrimaryGreen else Color.Transparent,
            contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        ),
        elevation = null
    ) {
        Text(text = text, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
fun BoardCard(
    board: BoardPortal,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(PrimaryGreen.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = board.icon, contentDescription = board.name, tint = PrimaryGreen, modifier = Modifier.size(16.dp))
            }
            Column {
                Text(text = board.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(text = board.subtitle, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficialFormScreen(
    onBack: () -> Unit,
    onSubmit: (exam: String, year: String, board: String, roll: String, reg: String, captcha: String) -> Unit
) {
    var exam by remember { mutableStateOf("ssc") }
    var year by remember { mutableStateOf("2026") }
    var board by remember { mutableStateOf("dhaka") }
    var roll by remember { mutableStateOf("") }
    var reg by remember { mutableStateOf("") }
    var captcha by remember { mutableStateOf("") }
    var captchaRandom by remember { mutableStateOf(Random().nextDouble()) }

    val context = LocalContext.current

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
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Official Search Portal",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "DIRECT API CONNECTION",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen,
                    letterSpacing = 1.sp
                )
            }
            Box(modifier = Modifier.size(48.dp))
        }

        // BD Gov Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF007814))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.gov),
                    contentDescription = "BD Gov Logo",
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White, RoundedCornerShape(4.dp))
                        .padding(4.dp)
                )
                Column {
                    Text(
                        text = "WEB BASED RESULT SYSTEM",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                    Text(
                        text = "EDUCATION BOARDS BANGLADESH",
                        fontSize = 9.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Form Inputs
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Exam Dropdown (using simplified Radio/Toggle buttons for native experience)
                Text("Examination", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                val exams = listOf("SSC/Equivalent" to "ssc", "JSC/JDC" to "jsc", "HSC/Alim" to "hsc", "SSC(Voc)" to "voc")
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    exams.forEach { (label, value) ->
                        OutlinedButton(
                            onClick = { exam = value },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).height(36.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (exam == value) PrimaryGreen.copy(alpha = 0.1f) else Color.Transparent,
                                contentColor = if (exam == value) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                color = if (exam == value) PrimaryGreen else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Year & Board Dropdowns (simplified native selectors)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Year", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                        val years = listOf("2026", "2025", "2024")
                        var expandedYear by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(
                                onClick = { expandedYear = true },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(year, color = MaterialTheme.colorScheme.onSurface)
                                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Down")
                                }
                            }
                            DropdownMenu(expanded = expandedYear, onDismissRequest = { expandedYear = false }) {
                                years.forEach { y ->
                                    DropdownMenuItem(
                                        text = { Text(y) },
                                        onClick = {
                                            year = y
                                            expandedYear = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Board", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                        val boards = listOf(
                            "Dhaka" to "dhaka", "Rajshahi" to "rajshahi", "Sylhet" to "sylhet",
                            "Comilla" to "comilla", "Chittagong" to "chittagong", "Jessore" to "jessore",
                            "Barisal" to "barisal", "Dinajpur" to "dinajpur", "Mymensingh" to "mymensingh",
                            "Madrasah" to "madrasah", "Technical" to "tec"
                        )
                        var expandedBoard by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(
                                onClick = { expandedBoard = true },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(board.capitalize(Locale.ROOT), color = MaterialTheme.colorScheme.onSurface)
                                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Down")
                                }
                            }
                            DropdownMenu(
                                expanded = expandedBoard,
                                onDismissRequest = { expandedBoard = false },
                                modifier = Modifier.height(240.dp)
                            ) {
                                boards.forEach { (label, value) ->
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            board = value
                                            expandedBoard = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Roll & Registration
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = roll,
                        onValueChange = { roll = it },
                        label = { Text("Roll No") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = reg,
                        onValueChange = { reg = it },
                        label = { Text("Reg No") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Captcha block
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Captcha Image loaded via AsyncImage
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data("https://educationboardresults.gov.bd/v2/captcha?rand=$captchaRandom")
                                .crossfade(true)
                                .build(),
                            contentDescription = "Captcha",
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.White),
                            contentScale = ContentScale.Inside
                        )

                        OutlinedTextField(
                            value = captcha,
                            onValueChange = { captcha = it },
                            placeholder = { Text("Sum") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.width(80.dp),
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                focusedBorderColor = PrimaryGreen
                            )
                        )

                        IconButton(
                            onClick = { captchaRandom = Random().nextDouble() },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reload", tint = PrimaryGreen)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Submit button
                Button(
                    onClick = {
                        if (roll.isEmpty() || reg.isEmpty() || captcha.isEmpty()) {
                            Toast.makeText(context, "Please enter Roll, Reg and Captcha Sum", Toast.LENGTH_SHORT).show()
                        } else {
                            onSubmit(exam, year, board, roll, reg, captcha)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007814))
                ) {
                    Text("View Result", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                }
            }
        }

        // BD Gov Footer Info
        Text(
            text = "© 2026 Ministry of Education, Bangladesh\nPowered by Inter-Education Board Coordination Committee",
            fontSize = 9.sp,
            textAlign = TextAlign.Center,
            lineHeight = 13.sp,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )
    }
}
