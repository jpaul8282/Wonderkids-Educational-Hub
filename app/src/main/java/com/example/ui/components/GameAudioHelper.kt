package com.example.ui.components

import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ParentNavy
import com.example.ui.theme.PlayfulPurple
import com.example.ui.theme.PrimaryKids
import java.util.Locale

class GameSoundEffects(
    private val enabled: Boolean
) {
    private val toneGenerator: ToneGenerator? = if (enabled) {
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 45) }.getOrNull()
    } else {
        null
    }

    fun playCorrect() {
        if (!enabled) return
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 160) }
    }

    fun playWrong() {
        if (!enabled) return
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 180) }
    }

    fun playFlip() {
        if (!enabled) return
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 60) }
    }

    fun playCelebration() {
        if (!enabled) return
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_CDMA_CONFIRM, 300) }
    }

    fun release() {
        runCatching { toneGenerator?.release() }
    }
}

@Composable
fun rememberGameSoundEffects(enabled: Boolean): GameSoundEffects {
    val player = remember(enabled) { GameSoundEffects(enabled) }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    return player
}

class GameTtsController(
    private val tts: TextToSpeech?,
    val isReady: Boolean
) {
    fun speak(text: String) {
        if (!isReady || tts == null) return
        val cleaned = text.replace(Regex("[\\p{So}\\p{Cs}]+"), " ").trim()
        if (cleaned.isNotEmpty()) {
            runCatching {
                tts?.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, "game_prompt_${System.nanoTime()}")
            }
        }
    }

    fun stop() {
        runCatching { tts?.stop() }
    }
}

@Composable
fun rememberGameTts(): GameTtsController {
    val context = LocalContext.current
    var ready by remember { mutableStateOf(false) }

    val engine = remember {
        var created: TextToSpeech? = null
        runCatching {
            created = TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    created?.language = Locale.US
                    created?.setSpeechRate(0.92f)
                    ready = true
                }
            }
        }
        created
    }

    DisposableEffect(engine) {
        onDispose {
            runCatching {
                engine?.stop()
                engine?.shutdown()
            }
        }
    }

    return remember(engine, ready) { GameTtsController(engine, ready) }
}

@Composable
fun ReadAloudButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Read Aloud"
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("game_read_aloud_button")
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = label,
            tint = PrimaryKids,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = ParentNavy,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
fun AskWonderBuddyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Ask WonderBuddy"
) {
    FilledTonalButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = PlayfulPurple.copy(alpha = 0.14f),
            contentColor = PlayfulPurple
        ),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("ask_wonderbuddy_button")
    ) {
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = label,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = Color(0xFF6D28D9)
        )
    }
}
