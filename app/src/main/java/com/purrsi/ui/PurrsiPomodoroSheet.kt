package com.purrsi.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purrsi.audio.FocusSoundscapeEngine
import com.purrsi.data.AmbientSoundscape
import com.purrsi.feature.pet.DexPetDay
import com.purrsi.feature.pet.DexPetQuests
import com.purrsi.ui.skin.dexShape
import com.purrsi.ui.skin.dexStroke
import kotlinx.coroutines.delay

@Composable
fun PurrsiPomodoroSheet(
    isFa: Boolean,
    onClose: () -> Unit
) {
    val win = LocalDexWindow.current
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var secondsLeft by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running, secondsLeft) {
        if (running && secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
            if (secondsLeft == 0) {
                running = false
                FocusSoundscapeEngine.setSoundscape(AmbientSoundscape.OFF)
                DexPetQuests.incrementProgress(ctx, "focus")
                DexPetDay.record(ctx, com.purrsi.feature.pet.DayTick.Kind.FOCUS)
            }
        }
    }

    val mm = secondsLeft / 60
    val ss = secondsLeft % 60
    val timeStr = String.format(java.util.Locale.US, "%02d:%02d", mm, ss)

    DexSheet(
        visible = true,
        onDismiss = {
            FocusSoundscapeEngine.setSoundscape(AmbientSoundscape.OFF)
            onClose()
        },
        isFa = isFa,
        title = if (isFa) "جلسه تمرکز پومودورو" else "Pomodoro Focus Room",
        subtitle = if (isFa) "پرسی در کنار شماست تا عمیق‌تر تمرکز کنید 🌿" else "Purrsi is here to keep you focused 🌿",
        maxWidth = win.sheetMaxWidth,
        heightFraction = 0.80f,
        content = {
            Spacer(modifier = Modifier.height(18.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(160.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(DexPurple.copy(alpha = 0.35f), DexSurface)))
                        .border(2.dp, DexPurpleBright.copy(alpha = 0.6f), CircleShape)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = timeStr,
                            color = dexInk(),
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (running) (if (isFa) "در حال تمرکز..." else "Focusing...") else (if (isFa) "متوقف" else "Paused"),
                            color = DexTealDot,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(dexShape(14.dp))
                            .background(if (running) Color(0xFFEF4444).copy(alpha = 0.25f) else DexPurple.copy(alpha = 0.3f))
                            .border(dexStroke(), if (running) Color(0xFFEF4444) else DexPurpleBright, dexShape(14.dp))
                            .dexPress {
                                running = !running
                                if (running) {
                                    FocusSoundscapeEngine.setSoundscape(AmbientSoundscape.BROWN_NOISE)
                                } else {
                                    FocusSoundscapeEngine.setSoundscape(AmbientSoundscape.OFF)
                                }
                            }
                    ) {
                        Text(
                            text = if (running) (if (isFa) "توقف موقت" else "Pause") else (if (isFa) "شروع تمرکز" else "Start Focus"),
                            color = dexInk(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (isFa) "هنگام تمرکز، نویز عمیق صوتی برای تمرکز بیشتر پخش می‌شود." else "Brown noise plays gently to enhance deep focus.",
                    color = DexTextMuted,
                    fontSize = 12.sp
                )
            }
        }
    )
}
