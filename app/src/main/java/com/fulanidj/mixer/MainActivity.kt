package com.fulanidj.mixer

import android.media.MediaPlayer
import android.media.PlaybackParams
import android.media.audiofx.Equalizer
import android.media.audiofx.PresetReverb
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Navy = Color(0xFF050B16)
private val Panel = Color(0xFF101B2B)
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
    val context = LocalContext.current
    val deckA = remember { DeckController(context) }
    val deckB = remember { DeckController(context) }
    var target by remember { mutableStateOf(deckA) }
    val sampler = remember { List(8) { SamplerPadController(context) } }
    var sampleTarget by remember { mutableIntStateOf(0) }
    var cross by remember { mutableFloatStateOf(0.5f) }
    var master by remember { mutableFloatStateOf(0.85f) }

    fun updateMix() {
        deckA.setOutput(master * (1f - cross))
        deckB.setOutput(master * cross)
    }

    val samplePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            sampler.getOrNull(sampleTarget)?.load(uri)
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            target.load(uri)
        }
    }

    LaunchedEffect(master, cross) { updateMix() }
    DisposableEffect(Unit) {
        onDispose { deckA.release(); deckB.release(); sampler.forEach { it.release() } }
    }

    MaterialTheme(colorScheme = darkColorScheme(background = Navy, surface = Panel, primary = Blue)) {
        Column(Modifier.fillMaxSize().background(Navy).padding(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("FULANI DJ MIXER", color = Color.White, fontSize = 22.sp)
                Text("DUAL DECK • BETA", color = Blue, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DeckPanel(Modifier.weight(1f), "DECK A", deckA, deckB.bpm, Blue) {
                    target = deckA
                    picker.launch(arrayOf("audio/*"))
                }
                Column(
                    Modifier.weight(0.82f).fillMaxHeight().verticalScroll(rememberScrollState()).background(Panel, RoundedCornerShape(16.dp)).padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("MIXER", color = Color.White, fontSize = 20.sp)
                    Text("MASTER", color = Color.LightGray)
                    Slider(master, { master = it; updateMix() })
                    Text("CROSSFADER", color = Color.LightGray)
                    Slider(cross, { cross = it; updateMix() })
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("A", color = Blue); Text("B", color = Pink)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("LOAD TARGET", color = Color.LightGray, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { target = deckA }) { Text("A") }
                        OutlinedButton(onClick = { target = deckB }) { Text("B") }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("8-PAD SAMPLER", color = Blue, fontSize = 12.sp)
                    (0..1).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            (0..3).forEach { col ->
                                val index = row * 4 + col
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Button(onClick = {
                                        sampleTarget = index
                                        if (sampler[index].loaded) sampler[index].play()
                                        else samplePicker.launch(arrayOf("audio/*"))
                                    }, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp)) {
                                        Text(if (sampler[index].loaded) "PAD " + (index + 1) else "LOAD", fontSize = 9.sp)
                                    }
                                    Text(if (sampler[index].loaded) sampler[index].name.take(8) else "EMPTY", color = Color.Gray, fontSize = 7.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }
                DeckPanel(Modifier.weight(1f), "DECK B", deckB, deckA.bpm, Pink) {
                    target = deckB
                    picker.launch(arrayOf("audio/*"))
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("FULANI DJ MIXER • Local audio playback", color = Color.Gray, fontSize = 11.sp)
        }
    }
}

private class SamplerPadController(private val context: android.content.Context) {
    private var player: MediaPlayer? = null
    var name by mutableStateOf("Empty")
        private set
    var loaded by mutableStateOf(false)
        private set

    fun load(uri: Uri) {
        release()
        val next = MediaPlayer()
        player = next
        try {
            next.setDataSource(context, uri)
            next.setOnPreparedListener { loaded = true; name = uri.lastPathSegment?.substringAfterLast('/')?.take(18) ?: "Sample" }
            next.setOnErrorListener { _, _, _ -> loaded = false; name = "Load error"; true }
            next.prepareAsync()
        } catch (_: Exception) {
            loaded = false
            name = "Load error"
            release()
        }
    }

    fun play() {
        val p = player ?: return
        try {
            p.setOnSeekCompleteListener { it.start() }
            p.seekTo(0)
        } catch (_: Exception) { }
    }

    fun release() {
        try { player?.release() } catch (_: Exception) { }
        player = null
        loaded = false
    }
}

@Composable
private fun DeckPanel(modifier: Modifier, title: String, deck: DeckController, syncTargetBpm: Float, accent: Color, onLoad: () -> Unit) {
    LaunchedEffect(deck) {
        while (true) {
            deck.refreshPosition()
            delay(250)
        }
    }
    Column(
        modifier.fillMaxHeight().verticalScroll(rememberScrollState()).background(Panel, RoundedCornerShape(16.dp)).padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(title, color = accent, fontSize = 20.sp)
        Text(deck.trackName, color = Color.White, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Box(Modifier.size(104.dp).background(Color(0xFF07101D), RoundedCornerShape(100.dp)), contentAlignment = Alignment.Center) {
            Text(if (deck.playing) "PLAYING" else if (deck.ready) "READY" else "STOPPED", color = accent, fontSize = 13.sp)
        }
        Text(formatTime(deck.positionMs) + " / " + formatTime(deck.durationMs), color = Color.LightGray, fontSize = 11.sp)
        Slider(
            value = if (deck.durationMs > 0) deck.positionMs.toFloat().coerceIn(0f, deck.durationMs.toFloat()) else 0f,
            onValueChange = { deck.seekTo(it.toInt()) },
            valueRange = 0f..deck.durationMs.coerceAtLeast(1).toFloat(),
            enabled = deck.ready
        )
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Button(onClick = onLoad, colors = ButtonDefaults.buttonColors(containerColor = accent)) { Text("LOAD") }
            Button(onClick = { deck.togglePlay() }, enabled = deck.ready) { Text(if (deck.playing) "PAUSE" else "PLAY") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            OutlinedButton(onClick = { deck.cue() }, enabled = deck.ready) { Text("CUE") }
            OutlinedButton(onClick = { deck.setLoopStart() }, enabled = deck.ready) { Text("LOOP A") }
            OutlinedButton(onClick = { deck.setLoopEnd() }, enabled = deck.ready) { Text("LOOP B") }
            OutlinedButton(onClick = { deck.toggleSegmentLoop() }, enabled = deck.ready) { Text(if (deck.segmentLoopOn) "A-B ON" else "A-B") }
        }
        Text("PITCH " + deck.pitchLabel, color = Color.LightGray, fontSize = 11.sp)
        Slider(value = deck.pitch, onValueChange = { deck.changePitch(it) }, valueRange = 0.8f..1.2f, enabled = deck.ready)
        Text("BPM: " + deck.bpm.toInt(), color = accent, fontSize = 11.sp)
        Slider(value = deck.bpm, onValueChange = { deck.changeBpm(it) }, valueRange = 70f..180f, enabled = deck.ready)
        OutlinedButton(onClick = { deck.syncTo(syncTargetBpm) }, enabled = deck.ready) { Text(if (deck.syncEnabled) "SYNCED" else "SYNC") }
        Text("HOT CUES", color = accent, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            (0..3).forEach { slot ->
                OutlinedButton(onClick = { if (deck.hotCues[slot] == null) deck.setHotCue(slot) else deck.goHotCue(slot) }, enabled = deck.ready, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                    Text(if (deck.hotCues[slot] == null) "SET " + (slot + 1) else "CUE " + (slot + 1), fontSize = 9.sp)
                }
            }
        }
        Text("3-BAND EQ", color = accent, fontSize = 12.sp)
        EqControl("LOW", deck.low, { deck.low = it; deck.applyEq() })
        EqControl("MID", deck.mid, { deck.mid = it; deck.applyEq() })
        EqControl("HIGH", deck.high, { deck.high = it; deck.applyEq() })
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = deck.reverbOn, onCheckedChange = { deck.reverbOn = it; deck.applyReverb() })
            Text("REVERB", color = Color.LightGray, fontSize = 11.sp)
        }
        Text(if (deck.errorMessage.isNotBlank()) deck.errorMessage else deck.status, color = if (deck.errorMessage.isNotBlank()) Pink else Color.Gray, fontSize = 10.sp, maxLines = 2)
    }
}

@Composable
private fun EqControl(label: String, value: Float, onChange: (Float) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.LightGray, fontSize = 9.sp, modifier = Modifier.width(34.dp))
        Slider(value = value, onValueChange = onChange, modifier = Modifier.weight(1f))
    }
}

private fun formatTime(ms: Int): String {
    val total = (ms / 1000).coerceAtLeast(0)
    return "%d:%02d".format(total / 60, total % 60)
}

private class DeckController(private val context: android.content.Context) {
    private var player: MediaPlayer? = null
    private var outputGain = 1f
    private var equalizer: Equalizer? = null
    private var reverb: PresetReverb? = null
    var trackName by mutableStateOf("Load track")
        private set
    var playing by mutableStateOf(false)
        private set
    var ready by mutableStateOf(false)
        private set
    var status by mutableStateOf("Choose an audio file")
        private set
    var errorMessage by mutableStateOf("")
        private set
    var positionMs by mutableIntStateOf(0)
        private set
    var durationMs by mutableIntStateOf(0)
        private set
    var looping by mutableStateOf(false)
        private set
    var loopStartMs by mutableIntStateOf(-1)
        private set
    var loopEndMs by mutableIntStateOf(-1)
        private set
    var segmentLoopOn by mutableStateOf(false)
        private set
    var pitch by mutableFloatStateOf(1f)
        private set
    var bpm by mutableFloatStateOf(128f)
        private set
    var syncEnabled by mutableStateOf(false)
        private set
    private var syncRatio = 1f
    val hotCues = mutableStateListOf<Int?>(null, null, null, null)
    val pitchLabel: String get() = "%+.0f%%".format((pitch - 1f) * 100f)
    var low by mutableFloatStateOf(0.5f)
    var mid by mutableFloatStateOf(0.5f)
    var high by mutableFloatStateOf(0.5f)
    var reverbOn by mutableStateOf(false)

    fun load(uri: Uri) {
        releasePlayer()
        errorMessage = ""
        status = "Loading..."
        ready = false
        playing = false
        positionMs = 0
        val next = MediaPlayer()
        player = next
        try {
            next.setDataSource(context, uri)
            next.setOnPreparedListener { mp ->
                ready = true
                durationMs = mp.duration.coerceAtLeast(0)
                mp.setVolume(outputGain, outputGain)
                trackName = uri.lastPathSegment?.substringAfterLast('/')?.take(36) ?: "Audio track"
                mp.isLooping = looping
                try {
                    equalizer = Equalizer(0, mp.audioSessionId).apply { enabled = true }
                    reverb = PresetReverb(0, mp.audioSessionId).apply {
                        preset = PresetReverb.PRESET_SMALLROOM
                        enabled = false
                    }
                    applyEq()
                    applyReverb()
                } catch (_: Exception) {
                    status = "Audio effects unavailable on this device"
                }
                status = "Ready"
            }
            next.setOnCompletionListener {
                playing = false
                positionMs = 0
            }
            next.setOnErrorListener { _, what, extra ->
                errorMessage = "Playback error (" + what + "/" + extra + ")"
                playing = false
                ready = false
                true
            }
            next.prepareAsync()
        } catch (e: Exception) {
            errorMessage = e.message ?: "Unable to load audio"
            releasePlayer()
        }
    }

    fun togglePlay() {
        val p = player ?: return
        if (!ready) return
        try {
            if (p.isPlaying) {
                p.pause()
                playing = false
                status = "Paused"
            } else {
                p.start()
                playing = true
                status = "Playing"
            }
        } catch (e: Exception) {
            errorMessage = e.message ?: "Playback failed"
        }
    }

    fun cue() {
        try {
            player?.pause()
            player?.seekTo(0)
            playing = false
            positionMs = 0
            status = "Cue: start position"
        } catch (_: Exception) { }
    }

    fun seekTo(position: Int) {
        try {
            val safe = position.coerceIn(0, durationMs)
            player?.seekTo(safe)
            positionMs = safe
        } catch (_: Exception) { }
    }

    fun refreshPosition() {
        try {
            val p = player
            if (ready && p != null && p.isPlaying) {
                val now = p.currentPosition.coerceAtLeast(0)
                if (segmentLoopOn && loopStartMs >= 0 && loopEndMs > loopStartMs && now >= loopEndMs) {
                    p.seekTo(loopStartMs)
                    positionMs = loopStartMs
                } else {
                    positionMs = now
                }
            }
        } catch (_: Exception) { }
    }

    fun setLoopStart() {
        loopStartMs = positionMs
        status = "Loop A set"
    }

    fun setLoopEnd() {
        loopEndMs = positionMs
        status = if (loopEndMs > loopStartMs && loopStartMs >= 0) "Loop B set" else "Set B after A"
    }

    fun toggleSegmentLoop() {
        if (loopStartMs < 0 || loopEndMs <= loopStartMs) {
            status = "Set Loop A then Loop B"
            return
        }
        segmentLoopOn = !segmentLoopOn
        status = if (segmentLoopOn) "A-B loop enabled" else "A-B loop disabled"
    }

    fun setLoop(enabled: Boolean) {
        looping = enabled
        try { player?.isLooping = enabled } catch (_: Exception) { }
        status = if (enabled) "Whole-track repeat enabled" else "Repeat disabled"
    }

    fun setOutput(value: Float) {
        outputGain = value.coerceIn(0f, 1f)
        try { player?.setVolume(outputGain, outputGain) } catch (_: Exception) { }
    }

    fun changePitch(value: Float) {
        pitch = value.coerceIn(0.8f, 1.2f)
        applyPlaybackRate()
    }

    fun changeBpm(value: Float) {
        bpm = value.coerceIn(70f, 180f)
        if (syncEnabled) applyPlaybackRate()
    }

    fun syncTo(targetBpm: Float) {
        syncRatio = (targetBpm / bpm.coerceAtLeast(1f)).coerceIn(0.5f, 2f)
        syncEnabled = true
        applyPlaybackRate()
        status = "Synced to " + targetBpm.toInt() + " BPM (manual tempo values)"
    }

    private fun applyPlaybackRate() {
        try {
            if (ready) {
                val rate = (pitch * if (syncEnabled) syncRatio else 1f).coerceIn(0.5f, 2f)
                player?.playbackParams = PlaybackParams().setSpeed(rate).setPitch(rate)
            }
        } catch (_: Exception) {
            errorMessage = "Tempo adjustment unsupported"
        }
    }

    fun setHotCue(slot: Int) {
        if (slot in 0..3) hotCues[slot] = positionMs
        status = "Hot cue " + (slot + 1) + " stored"
    }

    fun goHotCue(slot: Int) {
        val point = hotCues.getOrNull(slot) ?: return
        seekTo(point)
        status = "Hot cue " + (slot + 1)
    }

    fun applyEq() {
        val eq = equalizer ?: return
        try {
            val range = eq.bandLevelRange
            val min = range[0].toInt()
            val max = range[1].toInt()
            for (i in 0 until eq.numberOfBands.toInt()) {
                val hz = eq.getCenterFreq(i.toShort()) / 1000f
                val amount = when {
                    hz < 250f -> low
                    hz < 2500f -> mid
                    else -> high
                }.coerceIn(0f, 1f)
                val level = (min + amount * (max - min)).toInt().toShort()
                eq.setBandLevel(i.toShort(), level)
            }
        } catch (_: Exception) {
            status = "EQ unsupported on this device"
        }
    }

    fun applyReverb() {
        try { reverb?.enabled = reverbOn } catch (_: Exception) { status = "Reverb unavailable" }
    }

    fun releasePlayer() {
        try { equalizer?.release() } catch (_: Exception) { }
        try { reverb?.release() } catch (_: Exception) { }
        equalizer = null
        reverb = null
        try { player?.release() } catch (_: Exception) { }
        player = null
        ready = false
        playing = false
    }

    fun release() = releasePlayer()
}
