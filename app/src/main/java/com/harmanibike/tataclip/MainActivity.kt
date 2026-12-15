package com.harmanibike.tataclip

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

private val Ink = Color(0xFF090D16)
private val Panel = Color(0xFF151D2B)
private val Blue = Color(0xFF3985FF)
private val Muted = Color(0xFF9AA8BC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TataClippingApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TataClippingApp() {
    var selectedTab by remember { mutableStateOf("Beranda") }
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var status by remember { mutableStateOf("Belum ada video dipilih") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            videoUri = uri
            status = "Video siap dipratinjau"
            selectedTab = "Editor"
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Blue,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    listOf("Beranda", "Editor", "Smart Clip", "Proyek").forEach { item ->
                        val icon = when (item) {
                            "Beranda" -> Icons.Default.Home
                            "Editor" -> Icons.Default.Movie
                            "Smart Clip" -> Icons.Default.AutoAwesome
                            else -> Icons.Default.Folder
                        }
                        NavigationBarItem(
                            selected = selectedTab == item,
                            onClick = { selectedTab = item },
                            icon = { Icon(icon, contentDescription = item) },
                            label = { Text(item, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding)
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(14.dp), color = Blue) {
                        Icon(Icons.Default.Movie, null, Modifier.padding(11.dp), tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("TATA CLIPPING", fontWeight = FontWeight.Black, fontSize = 19.sp)
                        Text("Video Editor & Smart Clip Maker", color = Muted, fontSize = 11.sp)
                    }
                    Icon(Icons.Default.Settings, contentDescription = "Pengaturan", tint = Muted)
                }
                Spacer(Modifier.height(24.dp))

                when (selectedTab) {
                    "Beranda" -> {
                        Text("Kreativitas dimulai di sini", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("Edit video atau buat klip pendek secara otomatis.", color = Muted)
                        Spacer(Modifier.height(20.dp))
                        ActionCard("Proyek baru", "Pilih video dari galeri untuk mulai mengedit.", Icons.Default.Add, Blue) {
                            picker.launch("video/*")
                        }
                        Spacer(Modifier.height(12.dp))
                        ActionCard("Smart Clipping", "Cari pergantian adegan dan siapkan klip pendek.", Icons.Default.AutoAwesome, Color(0xFF8058D8)) {
                            selectedTab = "Smart Clip"
                            if (videoUri == null) picker.launch("video/*")
                        }
                        Spacer(Modifier.height(22.dp))
                        Text("FITUR UTAMA", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FeatureTile("Potong", Icons.Default.ContentCut, Modifier.weight(1f))
                            FeatureTile("Gabung", Icons.Default.Merge, Modifier.weight(1f))
                            FeatureTile("Audio", Icons.Default.MusicNote, Modifier.weight(1f))
                        }
                    }
                    "Editor" -> {
                        Text("Editor video", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text(status, color = Muted)
                        Spacer(Modifier.height(14.dp))
                        if (videoUri == null) {
                            ActionCard("Pilih video", "Ambil video dari galeri perangkat.", Icons.Default.VideoLibrary, Blue) {
                                picker.launch("video/*")
                            }
                        } else {
                            VideoPreview(videoUri!!)
                            Spacer(Modifier.height(14.dp))
                            Text("TIMELINE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Box(Modifier.fillMaxWidth().height(68.dp).background(Panel, RoundedCornerShape(12.dp)).padding(10.dp)) {
                                Text("Klip video  •  Timeline dasar", color = Color(0xFF9FC4FF))
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { status = "Pemotongan timeline akan tersedia pada tahap berikutnya." }, modifier = Modifier.weight(1f)) { Text("Trim") }
                                OutlinedButton(onClick = { status = "Titik potong akan tersedia pada tahap berikutnya." }, modifier = Modifier.weight(1f)) { Text("Split") }
                            }
                            TextButton(onClick = { picker.launch("video/*") }) { Text("Ganti video") }
                        }
                    }
                    "Smart Clip" -> {
                        Text("Smart Clipping", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("Buat kandidat klip berdasarkan perubahan adegan.", color = Muted)
                        Spacer(Modifier.height(18.dp))
                        ActionCard("Pilih video sumber", "Analisis video lokal di perangkat.", Icons.Default.VideoFile, Blue) {
                            picker.launch("video/*")
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(if (videoUri == null) "Pilih video untuk memulai analisis." else "Video sumber sudah dipilih. Analisis adegan akan ditambahkan pada tahap berikutnya.", color = Muted)
                    }
                    else -> {
                        Text("Proyek", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("Proyek tersimpan akan ditampilkan di sini.", color = Muted)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("Tata Clipping • Versi 0.1.0", color = Color(0xFF65748A), fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun ActionCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, accent: Color, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(color = accent.copy(alpha = 0.18f), shape = RoundedCornerShape(14.dp)) {
            Icon(icon, null, Modifier.padding(13.dp), tint = accent)
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = Muted)
    }
}

@Composable
private fun FeatureTile(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Column(modifier.background(Panel, RoundedCornerShape(14.dp)).padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Blue)
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 12.sp)
    }
}

@Composable
private fun VideoPreview(uri: Uri) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val player = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
            playWhenReady = false
        }
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    AndroidView(
        factory = { ctx -> PlayerView(ctx).apply { this.player = player; useController = true } },
        modifier = Modifier.fillMaxWidth().height(220.dp)
            .background(Color.Black, RoundedCornerShape(14.dp))
    )
}
