package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    private val viewModel: LawViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlWutaihiLawTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        LawBottomNavigation(
                            currentScreen = viewModel.currentScreen,
                            onScreenSelected = { viewModel.currentScreen = it }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(
                                MaterialTheme.colorScheme.background
                            )
                    ) {
                        AnimatedContent(
                            targetState = viewModel.currentScreen,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "ScreenTransition"
                        ) { targetScreen ->
                            when (targetScreen) {
                                Screen.Dashboard -> DashboardScreen(viewModel)
                                Screen.Clients -> ClientsScreen(viewModel)
                                Screen.Appointments -> AppointmentsScreen(viewModel)
                                Screen.Tautheeq -> TautheeqScreen(viewModel)
                                Screen.LawLibrary -> LawLibraryScreen(viewModel)
                                Screen.ChatConsultant -> ChatConsultantScreen(viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// Bottom Navigation Component
// ==========================================
@Composable
fun LawBottomNavigation(
    currentScreen: Screen,
    onScreenSelected: (Screen) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        val items = listOf(
            NavigationItem(Screen.Dashboard, "الرئيسية", Icons.Default.Dashboard),
            NavigationItem(Screen.Clients, "الملفات", Icons.Default.Folder),
            NavigationItem(Screen.Appointments, "الجلسات", Icons.Default.Event),
            NavigationItem(Screen.Tautheeq, "التوثيق", Icons.Default.FactCheck),
            NavigationItem(Screen.LawLibrary, "القانون اليمني", Icons.Default.LibraryBooks),
            NavigationItem(Screen.ChatConsultant, "المستشار الآلي", Icons.Default.Chat)
        )

        items.forEach { item ->
            val selected = currentScreen == item.screen
            NavigationBarItem(
                selected = selected,
                onClick = { onScreenSelected(item.screen) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                ),
                modifier = Modifier.testTag("nav_item_${item.screen.name.lowercase()}")
            )
        }
    }
}

data class NavigationItem(
    val screen: Screen,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

// ==========================================
// SCREEN 1: DASHBOARD / HOME SCREEN
// ==========================================
@Composable
fun DashboardScreen(viewModel: LawViewModel) {
    val clientCount by viewModel.clientCount.collectAsStateWithLifecycle()
    val appointments by viewModel.appointments.collectAsStateWithLifecycle()
    val upcomingCount = appointments.filter { it.status == "قادمة" }.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.End
    ) {
        // Executive Lawyer Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LawSlateDark)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(LawDeepNavy, LawSlateDark)
                        )
                    )
                    .padding(24.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .background(LawGold.copy(alpha = 0.15f), CircleShape)
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Gavel,
                            contentDescription = "العدل",
                            tint = LawGold,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "مكتب المحامي عبدالله الوتيحي",
                        color = LawGold,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = "للخدمات الاستشارية الرقمية وجدولة الجلسات وتسهيل التوثيق القانوني بجمهورية اليمن",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.padding(top = 4.dp),
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .align(Alignment.Start)
                            .background(LawAccentEmerald.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "نظام سحابي يمني مشفر ومحمي",
                            color = Color(0xFF81C784),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "سحابي أمن",
                            tint = Color(0xFF81C784),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Feature metrics row
        Text(
            text = "إحصائيات الملفات والقضايا النشطة",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Client card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.currentScreen = Screen.Clients },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, LawGold.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "الملفات",
                        tint = LawGold,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "ملفات العملاء", fontSize = 13.sp, color = LawTextGray)
                    Text(
                        text = "$clientCount ملف",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Case sessions card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.currentScreen = Screen.Appointments },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, LawGold.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.EventNote,
                        contentDescription = "الجلسات",
                        tint = LawAccentCrimson,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "جلستك القضائية", fontSize = 13.sp, color = LawTextGray)
                    Text(
                        text = "$upcomingCount جلسة قادمة",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = LawAccentCrimson
                    )
                }
            }
        }

        // Direct Quick Actions Shortcuts
        Text(
            text = "الخدمات الاستشارية الرقمية السريعة",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        QuickActionBar(
            label = "المستشار القانوني للمكتب (ذكاء اصطناعي)",
            desc = "اسأل المستشار الآلي عن أي مادة في القانون المدني أو الشخصي اليمني",
            icon = Icons.Default.SmartToy,
            iconTint = LawGold,
            onClick = { viewModel.currentScreen = Screen.ChatConsultant }
        )

        QuickActionBar(
            label = "دليل شروط ومتطلبات التوثيق (توثيق البصائر والوكالات)",
            desc = "خطوة بخطوة لتعميد بيع العقارات والشركات وتجهيز عقودها بالمحاكم",
            icon = Icons.Default.FactCheck,
            iconTint = LawAccentEmerald,
            onClick = { viewModel.currentScreen = Screen.Tautheeq }
        )

        QuickActionBar(
            label = "الموسوعة القانونية لجمهورية اليمن",
            desc = "ابحث بالدستور ومواد الأحوال الشخصية، العقوبات، والعمل والشركات اليمني",
            icon = Icons.Default.MenuBook,
            iconTint = MaterialTheme.colorScheme.primary,
            onClick = { viewModel.currentScreen = Screen.LawLibrary }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Footnote banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = LawGold.copy(alpha = 0.08f)),
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = "اتصال",
                    tint = LawGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text(
                        text = "خدمة الموكلين والمتابعة الفورية للديوان القضائي في اليمن",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = LawGold,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionBar(
    label: String,
    desc: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBackIos,
                contentDescription = null,
                tint = LawTextGray,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = label,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End
                )
                Text(
                    text = desc,
                    fontSize = 11.sp,
                    color = LawTextGray,
                    textAlign = TextAlign.End,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .background(iconTint.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

// ==========================================
// SCREEN 2: CLIENT FILE VAULT (إدارة ملفات العملاء)
// ==========================================
@Composable
fun ClientsScreen(viewModel: LawViewModel) {
    val clients by viewModel.clientFiles.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.End
        ) {
            // Header Page Title
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = LawGold),
                    modifier = Modifier.testTag("add_client_button")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "إضافة")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "فتح ملف جديد", color = Color.White)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "ملفات العملاء السحابية آمنة ومحفوظة",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "متزامن ومشفر", fontSize = 11.sp, color = LawAccentEmerald)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.CloudQueue,
                                contentDescription = "متزامن",
                                tint = LawAccentEmerald,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }

            if (clients.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.FolderZip,
                            contentDescription = "لا ملفات",
                            tint = LawTextGray.copy(alpha = 0.4f),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "لا توجد ملفات عملاء حالياً.", color = LawTextGray, fontSize = 14.sp)
                        Text(
                            text = "افتح ملفاً جديداً لتوثيق صكوك أو خصومات الموكلين",
                            color = LawTextGray,
                            fontSize = 11.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    items(clients) { client ->
                        ClientItemCard(client = client, onDelete = { viewModel.deleteClientFile(client) })
                    }
                }
            }
        }

        // Add Client Dialog
        if (showAddDialog) {
            Dialog(onDismissRequest = { showAddDialog = false }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .testTag("add_client_dialog"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "فتح ملف قضية جديد سحابياً",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = LawDeepNavy,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Outlined Form fields
                        OutlinedTextField(
                            value = viewModel.clientFormName,
                            onValueChange = { viewModel.clientFormName = it },
                            label = { Text("اسم الموكل / العميل الكامل") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).testTag("client_name_input"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = viewModel.clientFormPhone,
                            onValueChange = { viewModel.clientFormPhone = it },
                            label = { Text("رقم التلفون اليمني (مثال: 771234567)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = viewModel.clientFormNationalId,
                            onValueChange = { viewModel.clientFormNationalId = it },
                            label = { Text("الرقم الوطني / الهوية الشخصية") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                            singleLine = true
                        )

                        Text(text = "تصنيف القضية القانونية", fontSize = 12.sp, color = LawTextGray, modifier = Modifier.padding(bottom = 4.dp))
                        // Simulated Category select spinner/buttons
                        val categories = listOf("مدني", "جنائي", "تجاري", "أحوال شخصية", "عمالي")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categories.forEach { cat ->
                                val sel = viewModel.clientFormCategory == cat
                                FilterChip(
                                    selected = sel,
                                    onClick = { viewModel.clientFormCategory = cat },
                                    label = { Text(cat, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = LawGold.copy(alpha = 0.2f),
                                        selectedLabelColor = LawDeepNavy
                                    )
                                )
                            }
                        }

                        OutlinedTextField(
                            value = viewModel.clientFormSubject,
                            onValueChange = { viewModel.clientFormSubject = it },
                            label = { Text("موضوع الخصومة أو الطلب بالتفصيل") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                        )

                        OutlinedTextField(
                            value = viewModel.clientFormNotes,
                            onValueChange = { viewModel.clientFormNotes = it },
                            label = { Text("ملاحظات سرية للمكتب") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                            maxLines = 3
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showAddDialog = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("إلغاء الأمر")
                            }
                            Button(
                                onClick = {
                                    if (viewModel.clientFormName.isNotBlank() && viewModel.clientFormPhone.isNotBlank()) {
                                        viewModel.saveClientFile()
                                        showAddDialog = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = LawDeepNavy),
                                modifier = Modifier.weight(1.5f).testTag("save_client_button")
                            ) {
                                Text("حفظ وتشفير الملف", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClientItemCard(client: ClientFile, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("client_card_${client.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, LawGold.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_client_${client.id}")) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "حذف ملف",
                        tint = LawAccentCrimson.copy(alpha = 0.8f)
                    )
                }

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = client.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = "هاتف: ${client.phone} | المعرف: ${client.nationalId}",
                            fontSize = 11.sp,
                            color = LawTextGray,
                            textAlign = TextAlign.End
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .background(LawDeepNavy.copy(alpha = 0.1f), CircleShape)
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = client.name,
                            tint = LawDeepNavy,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "محمي",
                        tint = LawAccentEmerald,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "سحابي آمن مشفر",
                        fontSize = 11.sp,
                        color = LawAccentEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .background(
                                when (client.caseStatus) {
                                    "متداولة" -> LawAccentEmerald.copy(alpha = 0.15f)
                                    "منتهية" -> LawTextGray.copy(alpha = 0.15f)
                                    else -> LawGold.copy(alpha = 0.15f)
                                },
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = client.caseStatus,
                            color = when (client.caseStatus) {
                                "متداولة" -> LawAccentEmerald
                                "منتهية" -> LawTextGray
                                else -> LawGold
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(LawDeepNavy.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = client.caseCategory,
                            color = LawDeepNavy,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LawBgLight, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "تفاصيل موضوع القضية / الطلب:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = LawDeepNavy,
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = client.subject,
                        fontSize = 12.sp,
                        color = LawTextDark,
                        textAlign = TextAlign.End,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    if (client.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "ملاحظات سرية في السجل الأمني:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = LawAccentCrimson,
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = client.notes,
                            fontSize = 11.sp,
                            color = LawTextDark,
                            textAlign = TextAlign.End,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            TextButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    text = if (expanded) "إخفاء التفاصيل القانونية" else "أظهر التفاصيل والملخصات",
                    fontSize = 11.sp,
                    color = LawGold
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = LawGold,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// ==========================================
// SCREEN 3: HEARINGS & JUDICIAL SESSIONS (جدول الجلسات والمواعيد)
// ==========================================
@Composable
fun AppointmentsScreen(viewModel: LawViewModel) {
    val appointments by viewModel.appointments.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.End
        ) {
            // Header Page Title
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = LawAccentCrimson),
                    modifier = Modifier.testTag("add_appointment_button")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "جلسة")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "جدولة جلسة قضائية", color = Color.White)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "أجندة الجلسات ومواعيد المحاكم",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = "عرض الجلسات المرتبطة بالمحضر والتحضير لها", fontSize = 11.sp, color = LawTextGray)
                }
            }

            if (appointments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "لا جلسات",
                            tint = LawTextGray.copy(alpha = 0.4f),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "لا توجد جلسات قضائية مجدولة حالياً.", color = LawTextGray, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    items(appointments) { app ->
                        AppointmentCardItem(
                            appointment = app,
                            onDelete = { viewModel.deleteAppointment(app) },
                            onToggleStatus = { status -> viewModel.updateAppointmentStatus(app, status) }
                        )
                    }
                }
            }
        }

        // Add Appointment Dialog
        if (showAddDialog) {
            Dialog(onDismissRequest = { showAddDialog = false }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .testTag("appointment_add_dialog"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "جدولة جلسة محكمة جديدة",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = LawAccentCrimson,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        OutlinedTextField(
                            value = viewModel.appFormClientName,
                            onValueChange = { viewModel.appFormClientName = it },
                            label = { Text("اسم الموكل المعني بالجلسة") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).testTag("app_client_name_input"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = viewModel.appFormCaseNum,
                            onValueChange = { viewModel.appFormCaseNum = it },
                            label = { Text("رقم القضية (مثال: ج-١٤ / ٢٠٢٦)") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                            singleLine = true
                        )

                        // Court locations in Yemen select
                        val courtsInYemen = listOf("محكمة شرق الأمانة", "محكمة غرب الأمانة", "المحكمة التجارية بالأمانة", "محكمة استئناف عدن", "المحكمة العليا بصنعاء", "محكمة مأرب الابتدائية")
                        Text(text = "المحكمة المختصة باليمن", fontSize = 12.sp, color = LawTextGray)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            courtsInYemen.forEach { court ->
                                val sel = viewModel.appFormCourt == court
                                FilterChip(
                                    selected = sel,
                                    onClick = { viewModel.appFormCourt = court },
                                    label = { Text(court, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = LawAccentCrimson.copy(alpha = 0.15f),
                                        selectedLabelColor = LawAccentCrimson
                                    )
                                )
                            }
                        }

                        OutlinedTextField(
                            value = viewModel.appFormDate,
                            onValueChange = { viewModel.appFormDate = it },
                            label = { Text("تاريخ الجلسة (مثال: 25-06-2026)") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = viewModel.appFormTime,
                            onValueChange = { viewModel.appFormTime = it },
                            label = { Text("التوقيت والساعة (مثال: 09:30 ص)") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = viewModel.appFormJudge,
                            onValueChange = { viewModel.appFormJudge = it },
                            label = { Text("اسم رئيس هيئة الحكم / القاضي") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = viewModel.appFormObjective,
                            onValueChange = { viewModel.appFormObjective = it },
                            label = { Text("غرض الجلسة (مثال: تقديم مرافعة / استماع شهود)") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showAddDialog = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("إلغاء")
                            }
                            Button(
                                onClick = {
                                    if (viewModel.appFormClientName.isNotBlank() && viewModel.appFormDate.isNotBlank()) {
                                        viewModel.saveAppointment()
                                        showAddDialog = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = LawAccentCrimson),
                                modifier = Modifier.weight(1.5f).testTag("save_appointment_button")
                            ) {
                                Text("حفظ الجلسة بالتقويم", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppointmentCardItem(
    appointment: CourtAppointment,
    onDelete: () -> Unit,
    onToggleStatus: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("appointment_card_${appointment.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, LawAccentCrimson.copy(alpha = 0.15f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_app_${appointment.id}")) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = "شطب",
                        tint = LawAccentCrimson.copy(alpha = 0.6f)
                    )
                }

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "جلسة الموكل: ${appointment.clientName}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = LawDeepNavy,
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = "رقم القضية: ${appointment.caseNumber}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = LawGold,
                            textAlign = TextAlign.End
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .background(LawAccentCrimson.copy(alpha = 0.08f), CircleShape)
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Gavel,
                            contentDescription = "محكمة",
                            tint = LawAccentCrimson,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant)

            // Court & Judge Metadata Info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LawBgLight, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                horizontalAlignment = Alignment.End
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(text = appointment.courtName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LawTextDark)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(imageVector = Icons.Default.AccountBalance, contentDescription = null, tint = LawDeepNavy, modifier = Modifier.size(14.dp))
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(text = "بهيئة الحكم: ${appointment.judgeName}", fontSize = 11.sp, color = LawTextDark)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = LawDeepNavy, modifier = Modifier.size(14.dp))
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(text = "رأس المحاضرة والمطلوب: ${appointment.sessionObjective}", fontSize = 11.sp, color = LawTextDark)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(imageVector = Icons.Default.Description, contentDescription = null, tint = LawDeepNavy, modifier = Modifier.size(14.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Scheduler Agenda Date & Time row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Interactive status controls
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val statusOpts = listOf("قادمة", "مؤجلة", "منتهية")
                    statusOpts.forEach { st ->
                        val sel = appointment.status == st
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (sel) {
                                        when (st) {
                                            "قادمة" -> LawAccentCrimson
                                            "مؤجلة" -> LawGold
                                            else -> LawAccentEmerald
                                        }
                                    } else Color.Transparent
                                )
                                .clickable { onToggleStatus(st) }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = st,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (sel) Color.White else LawTextGray
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                    Text(
                        text = "${appointment.sessionDate} ص في ${appointment.sessionTime}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = LawAccentCrimson,
                        textAlign = TextAlign.End
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "توقيت",
                        tint = LawAccentCrimson,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// SCREEN 4: TAUTHEEQ & VERIFICATION REQUIREMENTS (التوثيق القانوني اليمني)
// ==========================================
@Composable
fun TautheeqScreen(viewModel: LawViewModel) {
    val items = YemeniLawRepository.tautheeqRequirements
    val currentTab = viewModel.activeTautheeqIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.End
    ) {
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(bottom = 16.dp)) {
            Text(
                text = "دليل التوثيق والتعميد العقاري والقضائي",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "متطلبات سداد الرسوم وصيغ المستندات والمرفقات بمحاكم اليمن",
                fontSize = 11.sp,
                color = LawTextGray
            )
        }

        // Row Tabs switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.End
        ) {
            items.forEachIndexed { idx, tabItem ->
                val selected = idx == currentTab
                Box(
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) LawDeepNavy else MaterialTheme.colorScheme.surface)
                        .border(1.dp, if (selected) LawGold else LawTextGray.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .clickable { viewModel.activeTautheeqIndex = idx }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (idx == 0) "البصائر والعقارات" else if (idx == 1) "تأسيس الشراكات" else "الوكالات القضائية",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else LawTextDark
                    )
                }
            }
        }

        val activeRequirement = items.getOrElse(currentTab) { items[0] }

        // Large Detail Paper Scrollable Sheet
        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(0.5.dp, LawGold.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.End
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = activeRequirement.title,
                        color = LawDeepNavy,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.Task,
                        contentDescription = null,
                        tint = LawGold,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Text(
                    text = activeRequirement.description,
                    fontSize = 12.sp,
                    color = LawTextDark,
                    textAlign = TextAlign.End,
                    modifier = Modifier.padding(top = 6.dp, bottom = 14.dp),
                    lineHeight = 18.sp
                )

                // Sub-Grid 1: Steps List
                Text(
                    text = "خطوات وإجراءات المعاملة الرسمية:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = LawGold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                activeRequirement.documentSteps.forEach { step ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = step,
                            fontSize = 11.sp,
                            color = LawTextDark,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Circle,
                            contentDescription = null,
                            tint = LawGold,
                            modifier = Modifier
                                .size(8.dp)
                                .align(Alignment.CenterVertically)
                        )
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 12.dp))

                // Sub-Grid 2: Attachments Card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الملفات والوثائق المطلوب إحضارها:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = LawDeepNavy
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.AttachFile,
                        contentDescription = null,
                        tint = LawDeepNavy,
                        modifier = Modifier.size(16.dp)
                    )
                }

                activeRequirement.mandatoryAttachments.forEach { attach ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = attach,
                            fontSize = 11.sp,
                            color = LawTextDark,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = LawAccentEmerald,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 12.dp))

                // Metadata boxes for Fees and Duration
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Fees box
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = LawBgLight),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = "رسوم",
                                tint = LawDeepNavy,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "الرسوم المتوقعة باليمن", fontSize = 10.sp, color = LawTextGray)
                            Text(
                                text = activeRequirement.governmentFees,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = LawDeepNavy,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Duration box
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = LawBgLight),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.HourglassEmpty,
                                contentDescription = "مدة",
                                tint = LawGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "المدة الزمنية التقديرية", fontSize = 10.sp, color = LawTextGray)
                            Text(
                                text = activeRequirement.estimatedDuration,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = LawGold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 5: YEMENI LAWS ENCYCLOPEDIA (المكتبة القانونية الوطنية اليمنية)
// ==========================================
@Composable
fun LawLibraryScreen(viewModel: LawViewModel) {
    val allTopics = YemeniLawRepository.lawTopics
    val searchQuery = viewModel.lawSearchQuery

    val filteredTopics = if (searchQuery.isBlank()) {
        allTopics
    } else {
        allTopics.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
            it.text.contains(searchQuery, ignoreCase = true) ||
            it.category.contains(searchQuery, ignoreCase = true) ||
            it.articleCode.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.End
    ) {
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(bottom = 14.dp)) {
            Text(
                text = "الموسوعة والمكتبة القانونية اليمنية",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "ابحث مباشرة ببنود ومواد المدني والجرائم والأحوال الشخصية والعمل اليمني",
                fontSize = 11.sp,
                color = LawTextGray
            )
        }

        // Live searchable search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.lawSearchQuery = it },
            placeholder = { Text("ابحث بكلمات مثل (عقد، شيك، بيع، تفريق، عقوبة...)") },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "بحث",
                    tint = LawGold
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
                .testTag("law_search_input"),
            shape = RoundedCornerShape(12.dp)
        )

        if (filteredTopics.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.SearchOff,
                        contentDescription = "لا نتائج",
                        tint = LawTextGray.copy(alpha = 0.4f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "عذراً، لم نجد نتائج مطابقة لمصطلح البحث.", color = LawTextGray, fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredTopics) { topic ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.5.dp, LawTextGray.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.End) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(LawDeepNavy.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(text = topic.category, color = LawDeepNavy, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }

                                Text(
                                    text = topic.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = LawGold,
                                    textAlign = TextAlign.End
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = topic.articleCode,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = LawTextGray,
                                textAlign = TextAlign.End
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = topic.text,
                                fontSize = 12.sp,
                                color = LawTextDark,
                                textAlign = TextAlign.End,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 6: GEMINI LEGAL CHAT CONSULTANT (المستشار الرقمي اليمني)
// ==========================================
@Composable
fun ChatConsultantScreen(viewModel: LawViewModel) {
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    // Scroll to bottom when new messages arrive
    LaunchedEffect(chatMessages.size) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.End
    ) {
        // Chat Header with clear controls
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.clearChat() },
                modifier = Modifier.testTag("clear_chat_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "تصفير الدردشة",
                    tint = LawAccentCrimson
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "المستشار القانوني الرقمي والذكاء الاصطناعي",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "مدعوم بنظام Gemini لحل المسائل استناداً للدستور والقانون اليمني",
                    fontSize = 10.sp,
                    color = LawTextGray
                )
            }
        }

        // Live Chat History area
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .background(LawBgLight, RoundedCornerShape(12.dp))
                .border(0.5.dp, LawGold.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            chatMessages.forEach { msg ->
                ChatBubble(msg = msg)
            }

            if (viewModel.isChatLoading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LawSlateDark)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "عبدالله الوتيحي (الآلي) يفكر الآن ويقوم بمراجعة بنود القانون...",
                                color = Color.White,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = LawGold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // TextInput Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { viewModel.sendChatMessage() },
                colors = ButtonDefaults.buttonColors(containerColor = LawDeepNavy),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("send_chat_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "إرسال",
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            OutlinedTextField(
                value = viewModel.chatInputText,
                onValueChange = { viewModel.chatInputText = it },
                placeholder = { Text("اطرح قضيتك: مثلاً (صيغة توثيق بيع سيارة باليمن)") },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("chat_input_text"),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = { viewModel.sendChatMessage() }
                ),
                maxLines = 1,
                singleLine = true
            )
        }
    }
}

@Composable
fun ChatBubble(msg: ChatMessage) {
    val alignUser = msg.isUser
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (alignUser) Arrangement.Start else Arrangement.End
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 280.dp),
            shape = RoundedCornerShape(
                topStart = 12.dp,
                topEnd = 12.dp,
                bottomStart = if (alignUser) 0.dp else 12.dp,
                bottomEnd = if (alignUser) 12.dp else 0.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (alignUser) MaterialTheme.colorScheme.primaryContainer else LawSlateDark
            ),
            border = BorderStroke(0.5.dp, if (alignUser) Color.Transparent else LawGold)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = if (alignUser) "أنا" else "المحامي عبدالله الوتيحي (الآلي)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (alignUser) MaterialTheme.colorScheme.onPrimaryContainer else LawGold,
                    modifier = Modifier.align(if (alignUser) Alignment.Start else Alignment.End)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = msg.text,
                    fontSize = 12.sp,
                    color = if (alignUser) MaterialTheme.colorScheme.onPrimaryContainer else Color.White,
                    textAlign = if (alignUser) TextAlign.Start else TextAlign.End,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
