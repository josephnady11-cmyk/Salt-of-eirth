package com.saltofearth.salt

import android.os.Bundle
import android.media.MediaRecorder
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF070A08)
private val SurfaceDark = Color(0xFF111713)
private val Lime = Color(0xFF38E66B)
private val TextMain = Color(0xFFF4F8F5)
private val TextMuted = Color(0xFF91A097)
private val NameBlue = Color(0xFF79B7FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SaltApp() }
    }
}

data class ChatItem(val name: String, val message: String, val time: String, val unread: Int = 0, val initials: String, val tint: Color, val online: Boolean = false, val group: Boolean = false)

private val sampleChats = listOf(
    ChatItem("ChatGPT", "مساعدك الذكي", "ثابت", 0, "AI", Color(0xFF168B65)),
    ChatItem("Salt Translator", "المترجم الذكي", "ثابت", 0, "TR", Color(0xFF397FC5)),
    ChatItem("محادثتي", "مساحة خاصة لنفسي", "ثابت", 0, "ME", Color(0xFF9B6ACB)),
    ChatItem("Mariam Nady", "Are we meeting today?", "9:42 PM", 2, "MN", Color(0xFF8B5CF6), true),
    ChatItem("Family Group", "Mina: Dinner is ready 🍲", "8:50 PM", 5, "FG", Color(0xFFB77945), group = true),
    ChatItem("Peter Samir", "Voice message · 0:18", "7:32 PM", initials = "PS", tint = Color(0xFF2C9B83), online = true),
    ChatItem("Service Team", "You: Thanks 🙏", "Yesterday", initials = "ST", tint = Color(0xFF477DC5), group = true),
    ChatItem("Mark Adel", "Photo", "Yesterday", initials = "MA", tint = Color(0xFFB65F79)),
    ChatItem("Sara Fawzy", "See you soon!", "Mon", initials = "SF", tint = Color(0xFFB38A36))
)

@Composable
fun SaltApp() {
    var page by remember { mutableStateOf("chats") }
    var selected by remember { mutableStateOf<ChatItem?>(null) }
    var showWelcome by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1800)
        showWelcome = false
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = Lime, onPrimary = Bg, background = Bg, surface = SurfaceDark, onSurface = TextMain)) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            if (showWelcome) WelcomeScreen() else when (page) {
                "chats" -> ChatsScreen(
                    onChat = { selected = it; page = "conversation" },
                    onSearch = { page = "search" }, onGroups = { page = "groups" }, onCalls = { page = "calls" }, onProfile = { page = "profile" }
                )
                "conversation" -> ConversationScreen(selected ?: sampleChats.first(), { page = "chats" })
                "search" -> SimpleScreen("Find people", "Search by name or username", Icons.Default.Search) { page = "chats" }
                "groups" -> SimpleScreen("Your groups", "Your group conversations will appear here.", Icons.Default.Groups) { page = "chats" }
                "calls" -> SimpleScreen("Calls", "Your recent voice and video calls will appear here.", Icons.Default.Call) { page = "chats" }
                else -> ProfileScreen { page = "chats" }
            }
        }
    }
}

@Composable
fun WelcomeScreen() {
    Column(Modifier.fillMaxSize().background(Color.Black).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Image(painter = painterResource(id = R.drawable.salt_logo), contentDescription = "Salt of Earth", modifier = Modifier.fillMaxWidth(0.82f).aspectRatio(1f), contentScale = ContentScale.Fit)
        Spacer(Modifier.height(22.dp))
        Text("أَنْتُمْ مِلْحُ الأَرْضِ", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(7.dp))
        Text("متى ٥ : ١٣", color = Lime, fontSize = 14.sp)
    }
}

@Composable
fun SaltMark(size: Int = 38) {
    Box(Modifier.size(size.dp).clip(RoundedCornerShape((size / 3).dp)).background(Color(0xFF102719)), contentAlignment = Alignment.Center) {
        Text("S", color = Lime, fontSize = (size * .68).sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun Avatar(initials: String, tint: Color, online: Boolean = false, size: Int = 54) {
    Box(Modifier.size(size.dp)) {
        Box(Modifier.fillMaxSize().clip(CircleShape).background(tint), contentAlignment = Alignment.Center) {
            Text(initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = (size * .29).sp)
        }
        if (online) Box(Modifier.size(13.dp).align(Alignment.BottomEnd).clip(CircleShape).background(Lime).padding(2.dp).clip(CircleShape).background(Bg))
    }
}

@Composable
fun ChatsScreen(onChat: (ChatItem) -> Unit, onSearch: () -> Unit, onGroups: () -> Unit, onCalls: () -> Unit, onProfile: () -> Unit) {
    var tab by remember { mutableStateOf("Chats") }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 10.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            SaltMark(42); Spacer(Modifier.width(11.dp))
            Column { Text("Salt", color = TextMain, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold); Text("Connect · Chat · Share", color = TextMuted, fontSize = 10.sp, letterSpacing = 1.sp) }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onSearch) { Icon(Icons.Default.Search, "Search", tint = TextMain) }
            IconButton(onClick = onProfile) { Icon(Icons.Default.AccountCircle, "Profile", tint = TextMain) }
        }
        Row(Modifier.padding(horizontal = 20.dp).fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(SurfaceDark).padding(4.dp)) {
            listOf("Chats", "Groups", "Calls").forEach { label ->
                Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if (tab == label) Color(0xFF203A29) else Color.Transparent).clickable { tab = label; when(label) { "Groups" -> onGroups(); "Calls" -> onCalls() } }.padding(vertical = 11.dp), contentAlignment = Alignment.Center) {
                    Text(label, color = if (tab == label) Lime else TextMuted, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = 21.dp, end = 20.dp, top = 25.dp, bottom = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Messages", color = TextMain, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f)); Text("${sampleChats.size} chats", color = TextMuted, fontSize = 12.sp)
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 18.dp)) {
            items(sampleChats) { chat ->
                Row(Modifier.fillMaxWidth().clickable { onChat(chat) }.padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Avatar(chat.initials, chat.tint, chat.online, 54)
                    Column(Modifier.weight(1f).padding(start = 13.dp)) {
                        Text(chat.name, color = NameBlue, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(5.dp)); Text(chat.message, color = TextMuted, fontSize = 12.sp, maxLines = 1)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(chat.time, color = TextMuted, fontSize = 10.sp)
                        if (chat.unread > 0) Box(Modifier.padding(top = 8.dp).clip(CircleShape).background(Lime).defaultMinSize(minWidth = 21.dp, minHeight = 21.dp), contentAlignment = Alignment.Center) { Text("${chat.unread}", color = Bg, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp)) }
                    }
                }
                HorizontalDivider(color = Color(0xFF1B241E), modifier = Modifier.padding(start = 87.dp, end = 20.dp))
            }
        }
        NavigationBar(containerColor = SurfaceDark, contentColor = Lime) {
            NavigationBarItem(selected = true, onClick = {}, icon = { Icon(Icons.Default.ChatBubble, null) }, label = { Text("Chats") })
            NavigationBarItem(selected = false, onClick = onGroups, icon = { Icon(Icons.Default.Groups, null) }, label = { Text("Groups") })
            NavigationBarItem(selected = false, onClick = onCalls, icon = { Icon(Icons.Default.Call, null) }, label = { Text("Calls") })
            NavigationBarItem(selected = false, onClick = onProfile, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profile") })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationScreen(chat: ChatItem, onBack: () -> Unit) {
    val context = LocalContext.current
    var message by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(listOf("Hey! Welcome to Salt 👋", "How are you doing today?")) }
    var showAttachmentMenu by remember { mutableStateOf(false) }
    var selectedAttachment by remember { mutableStateOf<String?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var recordingPath by remember { mutableStateOf<String?>(null) }

    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) selectedAttachment = "صورة مرفقة"
    }
    val documentPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) selectedAttachment = "ملف مرفق"
    }
    val cameraPicker = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) selectedAttachment = "صورة من الكاميرا"
    }

    fun startVoiceRecording() {
        try {
            val output = java.io.File(context.cacheDir, "salt_voice_${System.currentTimeMillis()}.m4a")
            val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else MediaRecorder()
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setOutputFile(output.absolutePath)
            r.prepare()
            r.start()
            recorder = r
            recordingPath = output.absolutePath
            isRecording = true
        } catch (_: Exception) {
            recorder?.release()
            recorder = null
            isRecording = false
            Toast.makeText(context, "تعذر بدء التسجيل. تأكد من السماح باستخدام الميكروفون.", Toast.LENGTH_LONG).show()
        }
    }
    fun stopVoiceRecording() {
        try {
            recorder?.stop()
            recordingPath?.let { path ->
                if (java.io.File(path).exists()) messages = messages + "🎤 رسالة صوتية مسجلة"
            }
        } catch (_: Exception) {
            Toast.makeText(context, "التسجيل قصير جدًا أو لم يكتمل.", Toast.LENGTH_SHORT).show()
        } finally {
            recorder?.release()
            recorder = null
            recordingPath = null
            isRecording = false
        }
    }
    val microphonePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startVoiceRecording()
        else Toast.makeText(context, "اسمح لـ Salt باستخدام الميكروفون لتسجيل رسالة صوتية.", Toast.LENGTH_LONG).show()
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().background(SurfaceDark).padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = TextMain) }
            Avatar(chat.initials, chat.tint, chat.online, 42)
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(chat.name, color = NameBlue, fontWeight = FontWeight.Bold)
                Text(if (chat.online) "online" else "last seen recently", color = Lime, fontSize = 10.sp)
            }
            IconButton(onClick = {}) { Icon(Icons.Default.Call, null, tint = Lime) }
            IconButton(onClick = {}) { Icon(Icons.Default.Videocam, null, tint = Lime) }
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 14.dp)) {
            items(messages) { msg ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(msg, Modifier.widthIn(max = 290.dp).clip(RoundedCornerShape(18.dp, 18.dp, 5.dp, 18.dp)).background(Color(0xFF17452A)).padding(horizontal = 15.dp, vertical = 12.dp), color = TextMain, fontSize = 14.sp)
                }
            }
        }
        if (selectedAttachment != null) {
            Row(Modifier.fillMaxWidth().background(Color(0xFF1B2B20)).padding(horizontal = 16.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AttachFile, null, tint = Lime, modifier = Modifier.size(17.dp))
                Text(selectedAttachment!!, color = TextMain, modifier = Modifier.weight(1f), fontSize = 12.sp)
                IconButton(onClick = { selectedAttachment = null }) { Icon(Icons.Default.Close, null, tint = TextMuted) }
            }
        }
        if (isRecording) {
            Row(Modifier.fillMaxWidth().background(Color(0xFF321B1B)).padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(9.dp).clip(CircleShape).background(Color.Red))
                Text(" جاري تسجيل الرسالة الصوتية…", color = TextMain, modifier = Modifier.weight(1f), fontSize = 13.sp)
                TextButton(onClick = { stopVoiceRecording() }) { Text("إيقاف", color = Lime) }
            }
        }
        Row(Modifier.fillMaxWidth().background(SurfaceDark).padding(horizontal = 5.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { galleryPicker.launch("image/*") }) { Icon(Icons.Default.Image, "اختيار صورة", tint = Lime) }
            IconButton(onClick = {
                if (isRecording) stopVoiceRecording()
                else microphonePermission.launch(android.Manifest.permission.RECORD_AUDIO)
            }) { Icon(if (isRecording) Icons.Default.Stop else Icons.Default.Mic, "رسالة صوتية", tint = if (isRecording) Color.Red else Lime) }
            IconButton(onClick = { showAttachmentMenu = true }) { Icon(Icons.Default.AddCircle, "المزيد من المرفقات", tint = Lime) }
            OutlinedTextField(value = message, onValueChange = { message = it }, modifier = Modifier.weight(1f).imePadding(),
                placeholder = { Text("اكتب رسالة…", color = TextMuted, fontSize = 13.sp) }, maxLines = 3,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color(0xFF2A352D), focusedBorderColor = Lime))
            IconButton(onClick = {
                if (message.isNotBlank() || selectedAttachment != null) {
                    messages = messages + listOfNotNull(selectedAttachment, message.takeIf { it.isNotBlank() }).joinToString(" · ")
                    message = ""
                    selectedAttachment = null
                }
            }) { Icon(Icons.Default.Send, null, tint = Lime) }
        }
    }
    if (showAttachmentMenu) {
        ModalBottomSheet(onDismissRequest = { showAttachmentMenu = false }, containerColor = SurfaceDark, contentColor = TextMain) {
            Text("إضافة إلى المحادثة", modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().clickable { showAttachmentMenu = false; cameraPicker.launch(null) }.padding(horizontal = 22.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CameraAlt, null, tint = Lime); Text("  الكاميرا", fontSize = 15.sp)
            }
            Row(Modifier.fillMaxWidth().clickable { showAttachmentMenu = false; galleryPicker.launch("image/*") }.padding(horizontal = 22.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PhotoLibrary, null, tint = Lime); Text("  الصور والمعرض", fontSize = 15.sp)
            }
            Row(Modifier.fillMaxWidth().clickable { showAttachmentMenu = false; documentPicker.launch("*/*") }.padding(horizontal = 22.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Description, null, tint = Lime); Text("  مستند أو ملف", fontSize = 15.sp)
            }
            Spacer(Modifier.height(22.dp))
        }
    }
}

@Composable
fun SimpleScreen(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(20.dp)) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = TextMain) }
        Spacer(Modifier.height(30.dp)); Icon(icon, null, tint = Lime, modifier = Modifier.size(42.dp))
        Spacer(Modifier.height(15.dp)); Text(title, color = TextMain, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = TextMuted, fontSize = 14.sp)
        Spacer(Modifier.height(22.dp)); Text("This preview screen will connect to your Salt account service.", color = TextMuted, fontSize = 12.sp)
    }
}

@Composable
fun ProfileScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(20.dp)) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = TextMain) }
        var bio by remember { mutableStateOf("") }
        var photoSelected by remember { mutableStateOf(false) }
        val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> photoSelected = uri != null }
        Spacer(Modifier.height(22.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Avatar("JN", Color(0xFF28734A), true, 104) }
        TextButton(onClick = { photoPicker.launch("image/*") }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text(if (photoSelected) "تم اختيار صورة (معاينة)" else "اختيار صورة شخصية", color = Lime) }
        Spacer(Modifier.height(8.dp)); Text("Your Salt profile", color = TextMain, fontSize = 23.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text("Profile photo and account details", color = TextMuted, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(value = bio, onValueChange = { bio = it.take(160) }, modifier = Modifier.fillMaxWidth(), label = { Text("السيرة الذاتية") }, placeholder = { Text("اكتب نبذة قصيرة عن نفسك") }, supportingText = { Text(bio.length.toString() + "/160") }, maxLines = 3, colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color(0xFF2A352D), focusedBorderColor = Lime))
        Spacer(Modifier.height(18.dp))
        listOf("Account", "Notifications", "Privacy & Security", "Storage & Data", "Appearance", "Help").forEach { label ->
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp).clip(RoundedCornerShape(14.dp)).background(SurfaceDark).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = TextMain, modifier = Modifier.weight(1f), fontSize = 14.sp); Icon(Icons.Default.ChevronRight, null, tint = TextMuted)
            }
        }
        Spacer(Modifier.height(14.dp)); Text("الصورة والسيرة في هذه المعاينة غير متزامنتين؛ الحفظ الدائم يحتاج ربط الحساب.", color = TextMuted, fontSize = 11.sp)
    }
}
