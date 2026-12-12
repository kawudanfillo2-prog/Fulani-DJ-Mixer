package com.fulanidj.mixer

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF050B16)
private val Blue = Color(0xFF08AFFF)
private val Pink = Color(0xFFEA16B7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = 5894 or 1024 or 512
        setContent { MixerHome() }
    }
}

@Composable
private fun MixerHome() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var nameA by remember { mutableStateOf("Load track") }
    var nameB by remember { mutableStateOf("Load track") }
    var playerA by remember { mutableStateOf<MediaPlayer?>(null) }
    var playerB by remember { mutableStateOf<MediaPlayer?>(null) }
    var playingA by remember { mutableStateOf(false) }
    var playingB by remember { mutableStateOf(false) }
    var cross by remember { mutableFloatStateOf(0.5f) }
    var master by remember { mutableFloatStateOf(0.8f) }
    var target by remember { mutableStateOf("A") }

    fun release(p: MediaPlayer?) { try { p?.release() } catch (_: Exception) {} }
    fun load(uri: Uri, deck: String) {
        val p = MediaPlayer()
        try {
            p.setDataSource(context, uri)
            p.setOnPreparedListener {
                if (deck == "A") { release(playerA); playerA = it; nameA = "Audio track"; it.setVolume(1f,1f) }
                else { release(playerB); playerB = it; nameB = "Audio track"; it.setVolume(1f,1f) }
            }
            p.prepareAsync()
        } catch (_: Exception) { release(p) }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, 1) } catch (_: Exception) {}
            load(uri, target)
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(background=Navy, surface=Color(0xFF101B2B), primary=Blue)) {
        Column(Modifier.fillMaxSize().background(Navy).padding(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically) {
                Text("FULANI DJ MIXER", color=Color.White, fontSize=22.sp)
                Text("DUAL DECK", color=Blue)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.weight(1f), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                DeckPanel(Modifier.weight(1f), "DECK A", nameA, Blue, playingA,
                    onLoad={ target="A"; picker.launch(arrayOf("audio/*")) },
                    onPlay={ playerA?.let { if(it.isPlaying) {it.pause(); playingA=false} else {it.start(); playingA=true} } },
                    onStop={ playerA?.pause(); playingA=false })
                Column(Modifier.weight(0.8f).fillMaxHeight().background(Color(0xFF101B2B), RoundedCornerShape(16.dp)).padding(12.dp),
                    horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.Center) {
                    Text("MIXER", color=Color.White, fontSize=20.sp)
                    Text("MASTER", color=Color.LightGray)
                    Slider(master, { master=it; playerA?.setVolume(it*(1f-cross),it*(1f-cross)); playerB?.setVolume(it*cross,it*cross) })
                    Text("CROSSFADER", color=Color.LightGray)
                    Slider(cross, { cross=it; playerA?.setVolume(master*(1f-it),master*(1f-it)); playerB?.setVolume(master*it,master*it) })
                    Text("A                         B", color=Color.White)
                }
                DeckPanel(Modifier.weight(1f), "DECK B", nameB, Pink, playingB,
                    onLoad={ target="B"; picker.launch(arrayOf("audio/*")) },
                    onPlay={ playerB?.let { if(it.isPlaying) {it.pause(); playingB=false} else {it.start(); playingB=true} } },
                    onStop={ playerB?.pause(); playingB=false })
            }
            Spacer(Modifier.height(8.dp))
            Text("FULANI DJ MIXER  •  Local audio playback", color=Color.Gray, fontSize=11.sp)
        }
    }
    DisposableEffect(Unit) { onDispose { release(playerA); release(playerB) } }
}

@Composable
private fun DeckPanel(modifier: Modifier, title: String, track: String, accent: Color, playing: Boolean,
                      onLoad: () -> Unit, onPlay: () -> Unit, onStop: () -> Unit) {
    Column(modifier.fillMaxHeight().background(Color(0xFF101B2B), RoundedCornerShape(16.dp)).padding(12.dp),
        horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.SpaceEvenly) {
        Text(title, color=accent, fontSize=20.sp)
        Text(track, color=Color.White, fontSize=14.sp, maxLines=1)
        Box(Modifier.size(150.dp).background(Color(0xFF07101D), RoundedCornerShape(100.dp)), contentAlignment=Alignment.Center) {
            Text(if (playing) "PLAYING" else "STOPPED", color=accent, fontSize=16.sp)
        }
        Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            Button(onClick=onLoad, colors=ButtonDefaults.buttonColors(containerColor=accent)) { Text("LOAD") }
            Button(onClick=onPlay) { Text(if(playing) "PAUSE" else "PLAY") }
        }
        OutlinedButton(onClick=onStop) { Text("CUE / STOP") }
    }
}
