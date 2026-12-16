package com.harmanibike.tataclip

import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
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
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.transformer.Composition
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import androidx.media3.ui.PlayerView
import java.io.File
import java.util.Locale

private val Ink = Color(0xFF090D16)
private val Panel = Color(0xFF151D2B)
private val Blue = Color(0xFF3985FF)
private val Muted = Color(0xFF9AA8BC)

private data class ClipSegment(val startMs: Long, val endMs: Long) {
    val durationMs: Long get() = (endMs - startMs).coerceAtLeast(0L)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TataClippingApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class, UnstableApi::class)
@Composable
fun TataClippingApp() {
    var selectedTab by remember { mutableStateOf("Beranda") }
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var status by remember { mutableStateOf("Belum ada video dipilih") }
    var durationMs by remember { mutableLongStateOf(0L) }
    var trimStartMs by remember { mutableLongStateOf(0L) }
    var trimEndMs by remember { mutableLongStateOf(0L) }
    var exporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableIntStateOf(0) }
    var exportMessage by remember { mutableStateOf("") }
    val context = androidx.compose.ui.platform.LocalContext.current

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            videoUri = uri
            status = "Video siap dipratinjau"
            selectedTab = "Editor"
            val retriever = MediaMetadataRetriever()
            durationMs = try {
                retriever.setDataSource(context, uri)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            } catch (_: Exception) {
                0L
            } finally {
                try { retriever.release() } catch (_: Exception) { }
            }
            trimStartMs = 0L
            trimEndMs = durationMs
            exportMessage = ""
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
                Spacer(Modifier.height(22.dp))

                when (selectedTab) {
                    "Beranda" -> {
                        Text("Kreativitas dimulai di sini", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("Edit video atau buat klip pendek secara otomatis.", color = Muted)
                        Spacer(Modifier.height(20.dp))
                        ActionCard("Proyek baru", "Pilih video dari galeri untuk mulai mengedit.", Icons.Default.Add, Blue) {
                            picker.launch("video/*")
                        }
                        Spacer(Modifier.height(12.dp))
                        ActionCard("Smart Clipping", "Siapkan kandidat klip dari pergantian adegan.", Icons.Default.AutoAwesome, Color(0xFF8058D8)) {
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
                        Spacer(Modifier.height(12.dp))
                        if (videoUri == null) {
                            ActionCard("Pilih video", "Ambil video dari galeri perangkat.", Icons.Default.VideoLibrary, Blue) {
                                picker.launch("video/*")
                            }
                        } else {
                            VideoPreview(videoUri!!)
                            Spacer(Modifier.height(14.dp))
                            Text("POTONG VIDEO", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            if (durationMs > 0L) {
                                Text("Awal: ${formatTime(trimStartMs)}", color = Color.White, fontWeight = FontWeight.SemiBold)
                                Slider(
                                    value = trimStartMs.toFloat(),
                                    onValueChange = { value ->
                                        trimStartMs = value.toLong().coerceAtMost((trimEndMs - 500L).coerceAtLeast(0L))
                                    },
                                    valueRange = 0f..durationMs.toFloat()
                                )
                                Text("Akhir: ${formatTime(trimEndMs)}", color = Color.White, fontWeight = FontWeight.SemiBold)
                                Slider(
                                    value = trimEndMs.toFloat(),
                                    onValueChange = { value ->
                                        trimEndMs = value.toLong().coerceAtLeast(trimStartMs + 500L).coerceAtMost(durationMs)
                                    },
                                    valueRange = 0f..durationMs.toFloat()
                                )
                                Text(
                                    "Durasi hasil: ${formatTime((trimEndMs - trimStartMs).coerceAtLeast(0L))}",
                                    color = Color(0xFF9FC4FF),
                                    fontSize = 13.sp
                                )
                                Spacer(Modifier.height(14.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("TIMELINE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text(formatTime(playheadMs), color = Color(0xFF9FC4FF), fontSize = 12.sp)
                                }
                                Slider(
                                    value = playheadMs.coerceIn(trimStartMs, trimEndMs).toFloat(),
                                    onValueChange = { playheadMs = it.toLong().coerceIn(trimStartMs, trimEndMs) },
                                    valueRange = trimStartMs.toFloat()..trimEndMs.toFloat()
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("BAGIAN VIDEO", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("${segments.size} segmen", color = Muted, fontSize = 11.sp)
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    segments.forEachIndexed { index, segment ->
                                        Row(
                                            Modifier.fillMaxWidth()
                                                .background(if (selectedSegment == index) Color(0xFF203B61) else Panel, RoundedCornerShape(10.dp))
                                                .clickable {
                                                    selectedSegment = index
                                                    trimStartMs = segment.startMs
                                                    trimEndMs = segment.endMs
                                                    playheadMs = segment.startMs
                                                }.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Movie, null, tint = if (selectedSegment == index) Blue else Muted)
                                            Spacer(Modifier.width(9.dp))
                                            Text("Segmen ${index + 1}", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), fontSize = 12.sp)
                                            Text("${formatTime(segment.startMs)} – ${formatTime(segment.endMs)}", color = Muted, fontSize = 11.sp)
                                        }
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (playheadMs - trimStartMs >= 500L && trimEndMs - playheadMs >= 500L) {
                                            val current = segments.getOrNull(selectedSegment) ?: ClipSegment(trimStartMs, trimEndMs)
                                            val splitPoint = playheadMs.coerceIn(current.startMs + 500L, current.endMs - 500L)
                                            val updated = segments.toMutableList()
                                            if (selectedSegment !in updated.indices) updated.add(current)
                                            updated.removeAt(selectedSegment)
                                            updated.add(selectedSegment, ClipSegment(splitPoint, current.endMs))
                                            updated.add(selectedSegment, ClipSegment(current.startMs, splitPoint))
                                            segments = updated
                                            trimStartMs = current.startMs
                                            trimEndMs = splitPoint
                                            selectedSegment = selectedSegment
                                            playheadMs = splitPoint
                                            exportMessage = "Video dibagi menjadi ${segments.size} segmen. Pilih segmen untuk mengekspor bagian tersebut."
                                        } else {
                                            exportMessage = "Geser playhead ke tengah segmen, sisakan minimal 0,5 detik di tiap sisi."
                                        }
                                    },
                                    enabled = !exporting && trimEndMs - trimStartMs >= 1000L,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.ContentCut, null)
                                    Spacer(Modifier.width(7.dp))
                                    Text("Pisahkan di posisi playhead")
                                }
                            } else {
                                Text("Durasi video tidak terbaca. Coba pilih video MP4 lain.", color = Muted)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        trimStartMs = 0L
                                        trimEndMs = durationMs
                                        exportMessage = ""
                                    },
                                    modifier = Modifier.weight(1f),
                                    enabled = !exporting && durationMs > 0L
                                ) { Text("Reset") }
                                Button(
                                    onClick = {
                                        exportTrim(context, videoUri!!, trimStartMs, trimEndMs,
                                            onStarted = {
                                                exporting = true
                                                exportProgress = 0
                                                exportMessage = "Menyiapkan ekspor MP4..."
                                            },
                                            onFinished = { message ->
                                                exporting = false
                                                exportProgress = 100
                                                exportMessage = message
                                            }
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    enabled = !exporting && durationMs > 0L && trimEndMs > trimStartMs
                                ) {
                                    Icon(Icons.Default.FileDownload, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Ekspor MP4")
                                }
                            }
                            if (exporting) {
                                LinearProgressIndicator(
                                    progress = { exportProgress / 100f },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (exportMessage.isNotBlank()) {
                                Text(exportMessage, color = if (exportMessage.startsWith("Berhasil")) Color(0xFF71D69A) else Muted, fontSize = 12.sp)
                            }
                            TextButton(onClick = { picker.launch("video/*") }, enabled = !exporting) { Text("Ganti video") }
                        }
                    }
                    "Smart Clip" -> {
                        Text("Smart Clipping", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("Analisis awal berdasarkan perubahan adegan.", color = Muted)
                        Spacer(Modifier.height(18.dp))
                        ActionCard("Pilih video sumber", "Pilih video lokal untuk diproses.", Icons.Default.VideoFile, Blue) {
                            picker.launch("video/*")
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            if (videoUri == null) "Pilih video untuk memulai."
                            else "Video dipilih: ${formatTime(durationMs)}. Mesin deteksi pergantian adegan akan ditambahkan pada iterasi berikutnya.",
                            color = Muted
                        )
                        if (videoUri != null) {
                            Spacer(Modifier.height(12.dp))
                            OutlinedButton(onClick = { selectedTab = "Editor" }) {
                                Text("Buka di Editor")
                            }
                        }
                    }
                    else -> {
                        Text("Proyek", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("Hasil ekspor dan proyek tersimpan akan ditampilkan di sini.", color = Muted)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("Tata Clipping • Versi 0.2.0", color = Color(0xFF65748A), fontSize = 10.sp)
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}

@OptIn(UnstableApi::class)
private fun exportTrim(
    context: android.content.Context,
    uri: Uri,
    startMs: Long,
    endMs: Long,
    onStarted: () -> Unit,
    onFinished: (String) -> Unit
) {
    if (endMs <= startMs) {
        onFinished("Rentang potongan tidak valid.")
        return
    }
    val outputDirectory = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: context.filesDir
    if (!outputDirectory.exists()) outputDirectory.mkdirs()
    val outputFile = File(outputDirectory, "TataClip_${System.currentTimeMillis()}.mp4")
    val clipping = MediaItem.ClippingConfiguration.Builder()
        .setStartPositionMs(startMs)
        .setEndPositionMs(endMs)
        .build()
    val mediaItem = MediaItem.Builder()
        .setUri(uri)
        .setClippingConfiguration(clipping)
        .build()

    try {
        onStarted()
        val mainHandler = Handler(Looper.getMainLooper())
        val transformer = Transformer.Builder(context)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    mainHandler.post {
                        onFinished("Berhasil disimpan: ${outputFile.absolutePath}")
                    }
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    mainHandler.post {
                        if (outputFile.exists()) outputFile.delete()
                        onFinished("Ekspor gagal: ${exportException.message ?: "format video tidak didukung"}")
                    }
                }
            })
            .build()
        transformer.start(mediaItem, outputFile.absolutePath)
    } catch (error: Exception) {
        if (outputFile.exists()) outputFile.delete()
        onFinished("Tidak dapat memulai ekspor: ${error.message ?: "kesalahan tidak diketahui"}")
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
