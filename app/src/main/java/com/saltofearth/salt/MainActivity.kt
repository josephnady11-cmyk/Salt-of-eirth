package com.saltofearth.salt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
    MaterialTheme(colorScheme = darkColorScheme(primary = Lime, onPrimary = Bg, background = Bg, surface = SurfaceDark, onSurface = TextMain)) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            when (page) {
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

@Composable
fun ConversationScreen(chat: ChatItem, onBack: () -> Unit) {
    var message by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(listOf("Hey! Welcome to Salt 👋", "How are you doing today?")) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().background(SurfaceDark).padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = TextMain) }
            Avatar(chat.initials, chat.tint, chat.online, 42)
            Column(Modifier.weight(1f).padding(start = 10.dp)) { Text(chat.name, color = NameBlue, fontWeight = FontWeight.Bold); Text(if (chat.online) "online" else "last seen recently", color = Lime, fontSize = 10.sp) }
            IconButton(onClick = {}) { Icon(Icons.Default.Call, null, tint = Lime) }
            IconButton(onClick = {}) { Icon(Icons.Default.Videocam, null, tint = Lime) }
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 14.dp)) {
            items(messages) { msg -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { Text(msg, Modifier.widthIn(max = 290.dp).clip(RoundedCornerShape(18.dp, 18.dp, 5.dp, 18.dp)).background(Color(0xFF17452A)).padding(horizontal = 15.dp, vertical = 12.dp), color = TextMain, fontSize = 14.sp) } }
        }
        Row(Modifier.fillMaxWidth().background(SurfaceDark).padding(horizontal = 10.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {}) { Icon(Icons.Default.Add, null, tint = Lime) }
            OutlinedTextField(value = message, onValueChange = { message = it }, modifier = Modifier.weight(1f), placeholder = { Text("Message…", color = TextMuted) }, maxLines = 3, shape = RoundedCornerShape(24.dp), colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color(0xFF2A352D), focusedBorderColor = Lime))
            IconButton(onClick = { if (message.isNotBlank()) { messages = messages + message; message = "" } }) { Icon(Icons.Default.Send, null, tint = Lime) }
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
        Spacer(Modifier.height(30.dp)); Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Avatar("JN", Color(0xFF28734A), true, 104) }
        Spacer(Modifier.height(14.dp)); Text("Your Salt profile", color = TextMain, fontSize = 23.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text("Profile photo and account details", color = TextMuted, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(30.dp))
        listOf("Account", "Notifications", "Privacy & Security", "Storage & Data", "Appearance", "Help").forEach { label ->
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp).clip(RoundedCornerShape(14.dp)).background(SurfaceDark).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = TextMain, modifier = Modifier.weight(1f), fontSize = 14.sp); Icon(Icons.Default.ChevronRight, null, tint = TextMuted)
            }
        }
        Spacer(Modifier.height(14.dp)); Text("Preview only · Account, photo upload and push notifications are not connected yet.", color = TextMuted, fontSize = 11.sp)
    }
}
