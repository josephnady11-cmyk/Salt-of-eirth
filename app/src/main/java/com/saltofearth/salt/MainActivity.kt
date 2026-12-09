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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF080B0A)
private val Panel = Color(0xFF121917)
private val Green = Color(0xFF55D68A)
private val Blue = Color(0xFF62A8FF)
private val White = Color(0xFFF4F7F5)
private val Muted = Color(0xFF9AA8A0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SaltApp() }
    }
}

data class Chat(val name: String, val message: String, val time: String, val unread: Int = 0, val group: Boolean = false)

@Composable
fun SaltApp() {
    var page by remember { mutableStateOf("login") }
    var selected by remember { mutableStateOf<Chat?>(null) }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Green, onPrimary = Night,
        onBackground = White, onSurface = White, secondary = Blue
    )) {
        Surface(Modifier.fillMaxSize(), color = Night) {
            when (page) {
                "login" -> LoginScreen { page = "chats" }
                "chats" -> ChatListScreen(
                    onOpen = { selected = it; page = "conversation" },
                    onSearch = { page = "search" },
                    onGroups = { page = "groups" },
                    onProfile = { page = "profile" }
                )
                "conversation" -> ConversationScreen(selected ?: Chat("Chat", "", ""), onBack = { page = "chats" })
                "search" -> SearchScreen(onBack = { page = "chats" })
                "groups" -> GroupsScreen(onBack = { page = "chats" })
                else -> ProfileScreen(onBack = { page = "chats" })
            }
        }
    }
}

@Composable
fun Brand() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(42.dp).background(Color(0xFF173323), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            Text("S", color = Green, fontSize = 26.sp, fontWeight = FontWeight.Black)
        }
        Text("SALT", color = White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
    }
}

@Composable
fun LoginScreen(onContinue: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Brand()
        Spacer(Modifier.height(18.dp))
        Text("Stay connected.", color = Green, fontSize = 16.sp)
        Spacer(Modifier.height(48.dp))
        Text("Welcome to Salt", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("Your conversations, all in one place.", color = Muted)
        Spacer(Modifier.height(30.dp))
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
            Text("Continue", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
            Icon(Icons.Default.AccountCircle, null); Spacer(Modifier.width(8.dp)); Text("Continue with Google")
        }
        Spacer(Modifier.height(18.dp))
        Text("Preview build • Authentication is not connected yet", color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun ChatListScreen(onOpen: (Chat) -> Unit, onSearch: () -> Unit, onGroups: () -> Unit, onProfile: () -> Unit) {
    val chats = listOf(
        Chat("Mariam", "Are we meeting today?", "10:42", 2),
        Chat("Salt Community", "Welcome everyone to Salt", "09:18", 5, true),
        Chat("Peter", "Voice message", "Yesterday"),
        Chat("Service Team", "You: Thanks 🙏", "Yesterday", group = true),
        Chat("Mark", "Photo", "Mon")
    )
    Column(Modifier.fillMaxSize().padding(top = 24.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Brand(); Spacer(Modifier.weight(1f))
            IconButton(onClick = onSearch) { Icon(Icons.Default.Search, "Search", tint = Green) }
            IconButton(onClick = onProfile) { Icon(Icons.Default.Person, "Profile", tint = Green) }
        }
        Text("Messages", Modifier.padding(start = 22.dp, top = 28.dp, bottom = 14.dp), color = White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        LazyColumn(Modifier.weight(1f)) {
            items(chats) { chat ->
                Row(Modifier.fillMaxWidth().clickable { onOpen(chat) }.padding(horizontal = 20.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(52.dp).background(Color(0xFF1B3025), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(if (chat.group) Icons.Default.Groups else Icons.Default.Person, null, tint = Green)
                    }
                    Column(Modifier.weight(1f).padding(start = 13.dp)) {
                        Text(chat.name, color = Blue, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text(chat.message, color = Muted, fontSize = 13.sp, maxLines = 1)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(chat.time, color = Muted, fontSize = 11.sp)
                        if (chat.unread > 0) Box(Modifier.padding(top = 6.dp).background(Green, CircleShape).padding(horizontal = 7.dp, vertical = 3.dp)) {
                            Text("${chat.unread}", color = Night, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                HorizontalDivider(color = Color(0xFF1D2923), modifier = Modifier.padding(start = 85.dp))
            }
        }
        NavigationBar(containerColor = Panel) {
            NavigationBarItem(selected = true, onClick = {}, icon = { Icon(Icons.Default.Chat, null) }, label = { Text("Chats") })
            NavigationBarItem(selected = false, onClick = onGroups, icon = { Icon(Icons.Default.Groups, null) }, label = { Text("Groups") })
            NavigationBarItem(selected = false, onClick = onSearch, icon = { Icon(Icons.Default.Search, null) }, label = { Text("Search") })
            NavigationBarItem(selected = false, onClick = onProfile, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profile") })
        }
    }
}

@Composable
fun ConversationScreen(chat: Chat, onBack: () -> Unit) {
    var message by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(listOf("Hi! Welcome to Salt.", "This is a preview conversation.")) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(Panel).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Green) }
            Column(Modifier.weight(1f)) {
                Text(chat.name, color = Blue, fontWeight = FontWeight.Bold)
                Text("Preview • not connected", color = Muted, fontSize = 11.sp)
            }
            IconButton(onClick = {}) { Icon(Icons.Default.Call, null, tint = Green) }
            IconButton(onClick = {}) { Icon(Icons.Default.Videocam, null, tint = Green) }
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(sent) { msg ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(msg, Modifier.background(Color(0xFF183B29), RoundedCornerShape(16.dp)).padding(13.dp), color = White)
                }
            }
        }
        Row(Modifier.fillMaxWidth().background(Panel).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {}) { Icon(Icons.Default.AttachFile, null, tint = Green) }
            OutlinedTextField(value = message, onValueChange = { message = it }, modifier = Modifier.weight(1f), placeholder = { Text("Message…") }, maxLines = 3)
            IconButton(onClick = { if (message.isNotBlank()) { sent = sent + message; message = "" } }) { Icon(Icons.Default.Send, null, tint = Green) }
        }
    }
}

@Composable
fun SearchScreen(onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Green) }
        Text("Find people", color = White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("Search by name") }, leadingIcon = { Icon(Icons.Default.Search, null) })
        Spacer(Modifier.height(14.dp))
        Text("People search will appear when the account service is connected.", color = Muted)
    }
}

@Composable
fun GroupsScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Green) }
        Text("Groups", color = White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        Button(onClick = {}, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Create a group") }
        Text("Group creation and moderator permissions need the live backend.", color = Muted, modifier = Modifier.padding(top = 16.dp))
    }
}

@Composable
fun ProfileScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth()) { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Green) } }
        Spacer(Modifier.height(35.dp))
        Box(Modifier.size(90.dp).background(Color(0xFF173323), CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, null, tint = Green, modifier = Modifier.size(48.dp)) }
        Spacer(Modifier.height(15.dp))
        Text("Your Salt profile", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Profile settings will be connected to your account.", color = Muted)
    }
}
