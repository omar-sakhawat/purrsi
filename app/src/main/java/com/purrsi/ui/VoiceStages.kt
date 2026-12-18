package com.purrsi.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purrsi.data.PurrsiAccessory
import com.purrsi.data.PurrsiPose
import com.purrsi.live.LiveState
import com.purrsi.physics.SoftBodySnapshot
import com.purrsi.ui.skin.dexShape
import com.purrsi.ui.skin.dexStroke

@Composable
internal fun CompanionVoiceStage(
    liveState: LiveState,
    amplitudeState: androidx.compose.runtime.FloatState,
    isSpeechDetected: Boolean,
    liveError: String?,
    liveAction: String?,
    activePose: PurrsiPose,
    stageSoftBodyState: androidx.compose.runtime.State<SoftBodySnapshot>,
    stageSpeech: String?,
    vitality: com.purrsi.data.CompanionVitality,
    accessory: PurrsiAccessory,
    beatSyncActive: Boolean,
    isScreenPetActive: Boolean,
    catInsideNotch: Boolean,
    focusRemainingSecs: Int,
    hasOverlayPermission: Boolean,
    isFa: Boolean,
    onForceSendVoice: () -> Unit,
    onTouchPurrsi: (Float, Float) -> Unit,
    onToggleNotchDock: () -> Unit,
    onToggleFocus: () -> Unit,
    onCycleStyle: () -> Unit,
    onClipboardAnalyze: () -> Unit,
    onRequestOverlayPerm: () -> Unit,
    voiceRunning: Boolean = false,
    onMic: () -> Unit = {},
    onChat: () -> Unit = {},
    onPet: () -> Unit = {},
    onShowPanel: () -> Unit = { onToggleNotchDock() },
    onToggleMotion: () -> Unit = { onCycleStyle() },
    onToggleDance: () -> Unit = { onPet() },
    // v1.8.0: the «روزِ پرسی» card is the door to the pet sheet (identity, care, shop, week).
    onOpenPetCard: () -> Unit = {},
    /** v1.8.0: «ببین» tile → the see-and-ask sheet. */
    onOpenSee: () -> Unit = {},
    onHubTab: (Int) -> Unit = {},
    onTriggerReaction: (PurrsiPose, String) -> Unit = { _, _ -> }
) {
    val stageSkin = com.purrsi.ui.skin.DexSkinState.skin
    SkinnedVoiceStage(
        skin = stageSkin, liveState = liveState, amplitudeState = amplitudeState, isSpeechDetected = isSpeechDetected,
        liveError = liveError, liveAction = liveAction, activePose = activePose, stageSoftBodyState = stageSoftBodyState,
        stageSpeech = stageSpeech, vitality = vitality, accessory = accessory, beatSyncActive = beatSyncActive,
        isScreenPetActive = isScreenPetActive, catInsideNotch = catInsideNotch, focusRemainingSecs = focusRemainingSecs,
        hasOverlayPermission = hasOverlayPermission, isFa = isFa, onForceSendVoice = onForceSendVoice,
        onTouchPurrsi = onTouchPurrsi, onToggleNotchDock = onToggleNotchDock, onToggleFocus = onToggleFocus,
        onCycleStyle = onCycleStyle, onClipboardAnalyze = onClipboardAnalyze, onRequestOverlayPerm = onRequestOverlayPerm,
        voiceRunning = voiceRunning, onMic = onMic, onChat = onChat, onPet = onPet,
        onShowPanel = onShowPanel, onToggleMotion = onToggleMotion, onToggleDance = onToggleDance,
        onOpenPetCard = onOpenPetCard, onOpenSee = onOpenSee,
        onHubTab = onHubTab, onTriggerReaction = onTriggerReaction
    )
}

/** v13.7: the home stage for every non-classic skin (hero, chip, status and tiles drawn per skin). */
@Composable
internal fun SkinnedVoiceStage(
    skin: com.purrsi.ui.skin.DexSkin,
    liveState: LiveState,
    amplitudeState: androidx.compose.runtime.FloatState,
    isSpeechDetected: Boolean,
    liveError: String?,
    liveAction: String?,
    activePose: PurrsiPose,
    stageSoftBodyState: androidx.compose.runtime.State<SoftBodySnapshot>,
    stageSpeech: String?,
    vitality: com.purrsi.data.CompanionVitality,
    accessory: PurrsiAccessory,
    beatSyncActive: Boolean,
    isScreenPetActive: Boolean,
    catInsideNotch: Boolean,
    focusRemainingSecs: Int,
    hasOverlayPermission: Boolean,
    isFa: Boolean,
    onForceSendVoice: () -> Unit,
    onTouchPurrsi: (Float, Float) -> Unit,
    onToggleNotchDock: () -> Unit,
    onToggleFocus: () -> Unit,
    onCycleStyle: () -> Unit,
    onClipboardAnalyze: () -> Unit,
    onRequestOverlayPerm: () -> Unit,
    voiceRunning: Boolean = false,
    onMic: () -> Unit = {},
    onChat: () -> Unit = {},
    onPet: () -> Unit = {},
    // v1.6.1: real handlers for the overlay panel toggles; each falls back to a control we already have.
    onShowPanel: () -> Unit = { onToggleNotchDock() },
    onToggleMotion: () -> Unit = { onCycleStyle() },
    onToggleDance: () -> Unit = { onPet() },
    // v1.8.0: the «روزِ پرسی» card is the door to the pet sheet (identity, care, shop, week).
    onOpenPetCard: () -> Unit = {},
    /** v1.8.0: «ببین» tile → the see-and-ask sheet. */
    onOpenSee: () -> Unit = {},
    onHubTab: (Int) -> Unit = {},
    onTriggerReaction: (PurrsiPose, String) -> Unit = { _, _ -> }
) {
    // 1.8.1: the stage drew the same advisory twice in a row (the skinned theme paints an oversized
    // banner *and* the status card above), so the home screen read as duplicated text. The banner is
    // suppressed when it duplicates the status line — the card is the one that stays.
    val idleAdvisory = if (isFa) "برای مکالمه صوتی روی میکروفون بزنید" else "Tap the microphone to start talking"
    val statusLabel = when {
        liveState == LiveState.ERROR && !liveError.isNullOrBlank() -> liveError
        liveState == LiveState.CONNECTING -> if (isFa) "در حال اتصال..." else "Connecting..."
        liveState == LiveState.LISTENING && isSpeechDetected -> if (isFa) "در حال دریافت صدا..." else "Listening to you..."
        liveState == LiveState.LISTENING -> if (isFa) "بفرمایید، می‌شنوم" else "Listening..."
        liveState == LiveState.THINKING -> if (isFa) "در حال پردازش..." else "Thinking..."
        liveState == LiveState.SPEAKING -> if (isFa) "پرسی در حال پاسخ..." else "Speaking..."
        isScreenPetActive -> if (isFa) "پرسی روی صفحه فعال است" else "Active over other apps"
        else -> idleAdvisory
    }
    // v1.7.0 — the living-pet rig. Purrsi is one animal shared by the whole process: the mind picks
    // idle beats (watch / groom / play / nap / wake), the rig gives it weight, eye contact and a spring
    // on every touch. The rig only touches graphicsLayer, so it never re-measures the theme layout.
    val ctxForDay = androidx.compose.ui.platform.LocalContext.current
    val haptics = rememberDexHaptics(com.purrsi.data.PurrsiPreferences.isHapticsEnabled(ctxForDay))
    // A voice turn is part of the day too: record it once per session start.
    LaunchedEffect(liveState) {
        if (liveState == LiveState.LISTENING) {
            runCatching { com.purrsi.feature.pet.DexPetDay.record(ctxForDay, com.purrsi.feature.pet.DayTick.Kind.VOICE) }
            runCatching { com.purrsi.feature.pet.DexPetIdentity.record(ctxForDay, com.purrsi.feature.pet.CareAct.TALKED) }
        }
    }
    val pet = com.purrsi.feature.pet.DexPetMind.state.collectAsState().value
    var lookAt by remember { mutableStateOf(0.5f to 0.5f) }
    var petTicket by remember { mutableIntStateOf(0) }
    var petMumble by remember { mutableStateOf<String?>(null) }
    // The mind ticks on a slow 5 s clock — four integer comparisons, no allocation, and it stops
    // completely when this stage leaves the tree (the pet simply waits, like a real one asleep).
    LaunchedEffect(ctxForDay) {
        while (true) {
            kotlinx.coroutines.delay(5_000)
            val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
            com.purrsi.feature.pet.DexPetMind.tick(
                hour = hour,
                energy = vitality.energy,
                charged = beatSyncActive,
                batteryPct = runCatching { com.purrsi.actions.PurrsiActionExecutor.getBatteryPercent(ctxForDay) }.getOrDefault(100),
                busy = liveState != LiveState.IDLE || isScreenPetActive,
                calmMode = com.purrsi.ui.skin.DexSkinState.calm
            )
        }
    }
    LaunchedEffect(petMumble) {
        if (petMumble != null) {
            kotlinx.coroutines.delay(2600)
            petMumble = null
        }
    }
    val petPose = if (activePose == PurrsiPose.IDLE && liveState == LiveState.IDLE) {
        com.purrsi.feature.pet.DexPetMind.poseFor(pet.act)
    } else activePose

    val state = com.purrsi.ui.skin.DexHomeState(
        liveState = liveState,
        isSpeechDetected = isSpeechDetected,
        statusLabel = petMumble ?: statusLabel,
        statusIsError = liveState == LiveState.ERROR,
        speech = liveAction ?: stageSpeech,
        mood = if (isFa) vitality.moodFa else vitality.moodEn,
        energy = vitality.energy,
        level = vitality.level,
        bondPoints = vitality.bondPoints,
        focusRemainingSecs = focusRemainingSecs,
        styleLabel = if (accessory == PurrsiAccessory.NONE) { if (isFa) "ظاهر" else "Style" } else accessory.localized(isFa),
        styleActive = accessory != PurrsiAccessory.NONE,
        catInsideNotch = catInsideNotch,
        petActive = isScreenPetActive,
        voiceRunning = voiceRunning,
        hasOverlayPermission = hasOverlayPermission,
        pose = activePose,
        isFa = isFa,
        amplitude = { amplitudeState.floatValue }
    )
    val actions = com.purrsi.ui.skin.DexHomeActions(
        onMic = onMic, onChat = onChat, onFocus = onToggleFocus, onStyle = onCycleStyle, onClipboard = onClipboardAnalyze,
        onIsland = onToggleNotchDock, onForceSend = onForceSendVoice, onOverlayPerm = onRequestOverlayPerm, onPet = onPet,
        onStudio = onCycleStyle,
        onHidePanel = onShowPanel, onMotion = onToggleMotion, onDance = onToggleDance,
        // 1.9.2: the skinned stage already received `onOpenSee` but never forwarded it, so «ببین» on the
        // themed home opened the clipboard panel instead of the see-and-ask sheet. Found by the audit.
        onSee = onOpenSee,
        onHubTab = onHubTab,
        onTriggerReaction = onTriggerReaction
    )
    com.purrsi.ui.skin.DexSkinHome(skin, state, actions, { spriteSize ->
        com.purrsi.ui.skin.DexLivingPet(
            act = pet.act,
            facingLeft = pet.facingLeft,
            isFa = isFa,
            enabled = com.purrsi.ui.skin.DexSkinState.animatedEffects || pet.fromTouch,
            lookAt = { lookAt },
            touchTicket = petTicket,
            poseSleeping = petPose == PurrsiPose.SLEEP,
            modifier = Modifier.size(spriteSize)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(isFa, petTicket) {
                        // 4 anatomical touch zones + rub-to-purr drag gestures
                        detectDragGestures(
                            onDragStart = { offset ->
                                val nx = if (size.width > 0) (offset.x / size.width).coerceIn(0f, 1f) else 0.5f
                                val ny = if (size.height > 0) (offset.y / size.height).coerceIn(0f, 1f) else 0.6f
                                lookAt = nx to ny
                                petTicket++
                                com.purrsi.feature.pet.DexPetMind.onUserTouch()
                                haptics.play(com.purrsi.ui.HapticKind.PURR)
                                com.purrsi.audio.DexPetAudio.playPurr(ctxForDay, 0.6f)
                                petMumble = if (isFa) "میوو... نوازش چقدر خوبه " else "Purr... that feels so cozy "
                                onTouchPurrsi(nx, ny)
                            },
                            onDrag = { change, _ ->
                                val pos = change.position
                                val nx = if (size.width > 0) (pos.x / size.width).coerceIn(0f, 1f) else 0.5f
                                val ny = if (size.height > 0) (pos.y / size.height).coerceIn(0f, 1f) else 0.6f
                                lookAt = nx to ny
                            }
                        )
                    }
                    .pointerInput(isFa, petTicket) {
                        detectTapGestures { offset ->
                            val nx = if (size.width > 0) (offset.x / size.width).coerceIn(0f, 1f) else 0.5f
                            val ny = if (size.height > 0) (offset.y / size.height).coerceIn(0f, 1f) else 0.6f
                            lookAt = nx to ny
                            petTicket++
                            com.purrsi.feature.pet.DexPetMind.onUserTouch()
                            com.purrsi.feature.pet.DexPetDay.record(ctxForDay, com.purrsi.feature.pet.DayTick.Kind.PET)
                            com.purrsi.feature.pet.DexPetIdentity.record(ctxForDay, com.purrsi.feature.pet.CareAct.PETTED)

                            // 4 anatomical touch zones
                            when {
                                ny < 0.36f -> { // Head & Ears
                                    haptics.play(com.purrsi.ui.HapticKind.PET)
                                    com.purrsi.audio.DexPetAudio.playChirp(ctxForDay, cheerful = true, volume = 0.5f)
                                    petMumble = if (isFa) "چپ‌چپ! گوش‌هام رو دوست داری؟ " else "Chirp! Tickling my ears "
                                }
                                ny in 0.36f..0.54f -> { // Chin & Neck (Purr zone)
                                    haptics.play(com.purrsi.ui.HapticKind.PURR)
                                    com.purrsi.audio.DexPetAudio.playPurr(ctxForDay, 0.65f)
                                    petMumble = if (isFa) "خرخر... زیر چونم خیلی نرمه " else "Purr... chin scratchies are the best "
                                }
                                ny in 0.54f..0.78f -> { // Tummy & Body
                                    haptics.play(com.purrsi.ui.HapticKind.PURR)
                                    com.purrsi.audio.DexPetAudio.playPurr(ctxForDay, 0.55f)
                                    petMumble = if (isFa) "میو! ممنون از نوازش گرمت " else "Meow! Thanks for the warm hugs "
                                }
                                else -> { // Paws & Tail
                                    haptics.play(com.purrsi.ui.HapticKind.FEED)
                                    com.purrsi.audio.DexPetAudio.playChirp(ctxForDay, cheerful = false, volume = 0.45f)
                                    petMumble = if (isFa) "پام رو قلقلک دادی! " else "Paws tickled! "
                                }
                            }
                            com.purrsi.audio.PurrsiSoundEngine.play(ctxForDay, com.purrsi.audio.PurrsiSoundEngine.Cue.DONE, volume = 0.40f)
                            onTouchPurrsi(nx, ny)
                        }
                    }
            ) {
                if (com.purrsi.BuildConfig.DEX_REFERENCE_STUDY && skin in setOf(
                    com.purrsi.ui.skin.DexSkin.OCEAN,
                    com.purrsi.ui.skin.DexSkin.SAKURA,
                    com.purrsi.ui.skin.DexSkin.SYNTHWAVE,
                    com.purrsi.ui.skin.DexSkin.CYBER,
                    com.purrsi.ui.skin.DexSkin.ARCADE,
                    com.purrsi.ui.skin.DexSkin.HOLO,
                    com.purrsi.ui.skin.DexSkin.EMBER,
                    com.purrsi.ui.skin.DexSkin.GOLD,
                    com.purrsi.ui.skin.DexSkin.NOIR,
                    com.purrsi.ui.skin.DexSkin.GLASS,
                    com.purrsi.ui.skin.DexSkin.NOTHING,
                    com.purrsi.ui.skin.DexSkin.BRUTAL,
                    com.purrsi.ui.skin.DexSkin.MATRIX
                )) {
                    // Real 3D work-in-progress, restricted to QA builds until lifecycle, performance,
                    // pet behaviour and visual quality are verified. Public builds keep the existing pet.
                    com.purrsi.diag.scene3d.Stage3dCat(
                        animate = com.purrsi.ui.skin.DexSkinState.animatedEffects &&
                            !com.purrsi.data.PurrsiPreferences.isReducedMotion(ctxForDay),
                        // QA-only 2D blink art study on Ocean; all other scenes remain unchanged.
                        world = when (skin) {
                            com.purrsi.ui.skin.DexSkin.OCEAN -> "blinkcat"
                            com.purrsi.ui.skin.DexSkin.CYBER, com.purrsi.ui.skin.DexSkin.SAKURA,
                            com.purrsi.ui.skin.DexSkin.ARCADE, com.purrsi.ui.skin.DexSkin.GLASS,
                            com.purrsi.ui.skin.DexSkin.SYNTHWAVE -> "illustrated-${skin.id}"
                            else -> "scene-${skin.id}"
                        },
                        sleeping = petPose == PurrsiPose.SLEEP,
                        touchTicket = petTicket
                    )
                } else if (com.purrsi.ui.skin.DexSkinState.referenceCatArt && skin in setOf(
                    com.purrsi.ui.skin.DexSkin.OCEAN, com.purrsi.ui.skin.DexSkin.CYBER,
                    com.purrsi.ui.skin.DexSkin.SAKURA, com.purrsi.ui.skin.DexSkin.ARCADE,
                    com.purrsi.ui.skin.DexSkin.GLASS, com.purrsi.ui.skin.DexSkin.SYNTHWAVE
                )) {
                    ReferenceCat(skin.id) {
                        StageSpriteHost(pose = petPose, liveState = liveState, amplitudeState = amplitudeState,
                            softBodyState = stageSoftBodyState, accessory = accessory, beatSyncActive = beatSyncActive,
                            sizeDp = spriteSize, lookAt = lookAt, reaction = pet.reaction,
                            reactionAtMs = pet.reactionAtMs, petAct = pet.act)
                    }
                } else {
                StageSpriteHost(
                    pose = petPose,
                    liveState = liveState,
                    amplitudeState = amplitudeState,
                    softBodyState = stageSoftBodyState,
                    accessory = accessory,
                    beatSyncActive = beatSyncActive,
                    sizeDp = spriteSize,
                    lookAt = lookAt,
                    reaction = pet.reaction,
                    reactionAtMs = pet.reactionAtMs,
                    petAct = pet.act
                )
                }
            }
        }
    }, onOpenPetCard = onOpenPetCard)
}

@Composable
internal fun StageQuickPill(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    // v13.3 UI: glass tile with gradient rim, tinted icon well and springy press feedback
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.55f, stiffness = 600f),
        label = "pillPress"
    )
    val shape = dexShape(16.dp)
    val rim = if (active) {
        Brush.linearGradient(listOf(DexPurpleBright, DexTealDot.copy(alpha = 0.85f)))
    } else {
        Brush.linearGradient(listOf(dexInk().copy(alpha = 0.16f), dexInk().copy(alpha = 0.04f)))
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .heightIn(min = 66.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    if (active) {
                        listOf(DexPurple.copy(alpha = 0.34f), DexPurple.copy(alpha = 0.10f))
                    } else {
                        listOf(dexInk().copy(alpha = 0.075f), dexInk().copy(alpha = 0.02f))
                    }
                )
            )
            .border(width = 1.dp, brush = rim, shape = shape)
            .dexGlassSheen()
            .clickable(interactionSource = interaction, indication = androidx.compose.material3.ripple(), onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 7.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        if (active) listOf(dexInk().copy(alpha = 0.28f), DexPurple.copy(alpha = 0.10f))
                        else listOf(DexPurpleBright.copy(alpha = 0.30f), DexPurple.copy(alpha = 0.06f))
                    )
                )
                .border(dexStroke(), if (active) dexInk().copy(alpha = 0.35f) else DexPurpleBright.copy(alpha = 0.30f), CircleShape)
        ) {
            icon()
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            color = if (active) dexInk() else DexTextPrimary.copy(alpha = 0.92f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
