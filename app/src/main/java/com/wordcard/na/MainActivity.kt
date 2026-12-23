package com.wordcard.na

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import kotlin.math.abs

// Palette matching the mockups
private val BgBase = Color(0xFFFBFAFF)
private val PurpleMain = Color(0xFF6A42F4)
private val PurpleDeep = Color(0xFF5B2FD1)
private val PurpleText = Color(0xFF2D1B69)
private val PurpleSoft = Color(0xFFB39DF7)
private val EmeraldGlow = Color(0xFF16DE72)
private val EmeraldText = Color(0xFF0B7A3E)
private val RoseGlow = Color(0xFFFF2454)
private val RoseText = Color(0xFFC9184A)

data class FlashCard(val en: String, val tr: String)

enum class AppScreen { HOME, UPLOAD, STUDY }
enum class OrderMode { NORMAL, RANDOM }
enum class DirectionMode { EN_AZ, AZ_EN }

private val SAMPLE_CARDS = listOf(
    FlashCard("The sky is blue.", "Göy üzü mavidir."),
    FlashCard("abandon", "tərk etmək"),
    FlashCard("resilient", "dayanıqlı, dözümlü"),
    FlashCard("curious", "maraqlı, həvəsli"),
    FlashCard("achieve", "nail olmaq"),
    FlashCard("hesitate", "tərəddüd etmək"),
    FlashCard("essential", "vacib, zəruri"),
    FlashCard("embrace", "qucaqlamaq, qəbul etmək"),
    FlashCard("frequent", "tez-tez baş verən"),
    FlashCard("determined", "qətiyyətli, əzmli")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersiveFullscreen()
        setContent {
            MaterialTheme {
                WordCardApp(
                    onExitFullscreenToggle = { enableImmersiveFullscreen() }
                )
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enableImmersiveFullscreen()
    }

    private fun enableImmersiveFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

private fun parseTextToCards(text: String): List<FlashCard> {
    val result = mutableListOf<FlashCard>()
    text.replace("\r\n", "\n").replace("\r", "\n").split("\n").forEach { raw ->
        val line = raw.trim()
        if (line.isEmpty() || line.startsWith("#") || line.startsWith("//")) return@forEach
        val parts: List<String>? = when {
            line.contains("\t") -> line.split("\t")
            Regex("""\s+[-–—]\s+""").containsMatchIn(line) -> line.split(Regex("""\s+[-–—]\s+"""))
            line.contains(" = ") -> line.split(" = ")
            line.contains("=") -> line.split("=")
            line.contains(":") -> listOf(line.substringBefore(":"), line.substringAfter(":"))
            line.contains(";") -> line.split(";")
            line.contains("|") -> line.split("|")
            line.contains("-") -> listOf(line.substringBefore("-"), line.substringAfter("-"))
            line.contains(",") -> listOf(line.substringBefore(","), line.substringAfter(","))
            else -> null
        }
        if (parts != null && parts.size >= 2) {
            val en = parts[0].trim().trim('"', '\'')
            val tr = parts.drop(1).joinToString(" ").trim().trim('"', '\'')
            if (en.isNotEmpty()) {
                result.add(FlashCard(en, tr.ifEmpty { "(Tərcümə yoxdur)" }))
            }
        } else {
            result.add(FlashCard(line, "(Özünüzü yoxlayın)"))
        }
    }
    return result
}

private fun saveDeckPrefs(context: Context, fileName: String, deck: List<FlashCard>) {
    val prefs = context.getSharedPreferences("wordcard_prefs", Context.MODE_PRIVATE)
    val arr = JSONArray()
    deck.forEach {
        arr.put(JSONObject().apply {
            put("en", it.en)
            put("tr", it.tr)
        })
    }
    prefs.edit()
        .putString("file_name", fileName)
        .putString("deck_json", arr.toString())
        .apply()
}

private fun loadDeckPrefs(context: Context): Pair<String, List<FlashCard>> {
    val prefs = context.getSharedPreferences("wordcard_prefs", Context.MODE_PRIVATE)
    val name = prefs.getString("file_name", "Nümunə siyahı") ?: "Nümunə siyahı"
    val json = prefs.getString("deck_json", null) ?: return name to SAMPLE_CARDS
    return try {
        val arr = JSONArray(json)
        val list = mutableListOf<FlashCard>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(FlashCard(o.getString("en"), o.getString("tr")))
        }
        if (list.isEmpty()) "Nümunə siyahı" to SAMPLE_CARDS else name to list
    } catch (_: Exception) {
        "Nümunə siyahı" to SAMPLE_CARDS
    }
}

private fun saveSettingsPrefs(
    context: Context,
    orderMode: OrderMode,
    direction: DirectionMode,
    challengeSeconds: Int
) {
    val prefs = context.getSharedPreferences("wordcard_prefs", Context.MODE_PRIVATE)
    prefs.edit()
        .putString("order_mode", orderMode.name)
        .putString("direction", direction.name)
        .putInt("challenge_seconds", challengeSeconds)
        .apply()
}

private fun loadSettingsPrefs(context: Context): Triple<OrderMode, DirectionMode, Int> {
    val prefs = context.getSharedPreferences("wordcard_prefs", Context.MODE_PRIVATE)
    val order = if (prefs.getString("order_mode", "NORMAL") == "RANDOM") OrderMode.RANDOM else OrderMode.NORMAL
    val dir = if (prefs.getString("direction", "EN_AZ") == "AZ_EN") DirectionMode.AZ_EN else DirectionMode.EN_AZ
    val rawSec = prefs.getInt("challenge_seconds", 0)
    val sec = if (rawSec in listOf(0, 10, 15, 25)) rawSec else 0
    return Triple(order, dir, sec)
}

@Composable
private fun WordCardApp(onExitFullscreenToggle: () -> Unit) {
    val context = LocalContext.current
    val initialDeck = remember { loadDeckPrefs(context) }
    val initialSettings = remember { loadSettingsPrefs(context) }

    var showSplash by remember { mutableStateOf(true) }
    var screen by remember { mutableStateOf(AppScreen.HOME) }
    var fileName by remember { mutableStateOf(initialDeck.first) }
    val deck = remember { mutableStateListOf<FlashCard>().apply { addAll(initialDeck.second) } }

    var orderMode by remember { mutableStateOf(initialSettings.first) }
    var direction by remember { mutableStateOf(initialSettings.second) }
    var challengeSeconds by remember { mutableIntStateOf(initialSettings.third) }

    var showSettingsDialog by remember { mutableStateOf(false) }
    var showPasteDialog by remember { mutableStateOf(false) }

    // Session state
    val sessionQueue = remember { mutableStateListOf<FlashCard>() }
    var sessionIndex by remember { mutableIntStateOf(0) }
    val knownList = remember { mutableStateListOf<FlashCard>() }
    val missedList = remember { mutableStateListOf<FlashCard>() }
    var sessionStartedAt by remember { mutableLongStateOf(0L) }

    // Native offline TextToSpeech
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
                engine?.setSpeechRate(0.92f)
            }
        }
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }

    fun startSession(cards: List<FlashCard>) {
        if (cards.isEmpty()) {
            screen = AppScreen.UPLOAD
            return
        }
        sessionQueue.clear()
        sessionQueue.addAll(if (orderMode == OrderMode.RANDOM) cards.shuffled() else cards)
        sessionIndex = 0
        knownList.clear()
        missedList.clear()
        sessionStartedAt = System.currentTimeMillis()
        screen = AppScreen.STUDY
    }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            try {
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                val parsed = parseTextToCards(text)
                if (parsed.isNotEmpty()) {
                    val displayName = uri.lastPathSegment?.substringAfterLast("/") ?: "Yüklənmiş fayl"
                    fileName = displayName
                    deck.clear()
                    deck.addAll(parsed)
                    saveDeckPrefs(context, fileName, deck.toList())
                }
            } catch (_: Exception) {
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(BgBase)) {
        // Shared soft corner ambient circles
        AmbientBackground(isStudy = screen == AppScreen.STUDY && !showSplash)

        // Screen routing
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                fadeIn(tween(260)) togetherWith fadeOut(tween(200))
            },
            label = "screenSwitch"
        ) { target ->
            when (target) {
                AppScreen.HOME -> HomeScreen(
                    onUploadClick = { screen = AppScreen.UPLOAD },
                    onPlayClick = { startSession(deck.toList()) },
                    onSettingsClick = { showSettingsDialog = true }
                )

                AppScreen.UPLOAD -> UploadScreen(
                    fileName = fileName,
                    deck = deck,
                    onBack = { screen = AppScreen.HOME },
                    onStart = { startSession(deck.toList()) },
                    onPickFile = { filePicker.launch("text/*") },
                    onOpenPaste = { showPasteDialog = true },
                    onLoadSample = {
                        fileName = "Nümunə siyahı"
                        deck.clear()
                        deck.addAll(SAMPLE_CARDS)
                        saveDeckPrefs(context, fileName, deck.toList())
                    },
                    onClear = {
                        fileName = ""
                        deck.clear()
                        saveDeckPrefs(context, fileName, deck.toList())
                    },
                    onDeleteAt = { idx ->
                        deck.removeAt(idx)
                        saveDeckPrefs(context, fileName, deck.toList())
                    }
                )

                AppScreen.STUDY -> StudyScreen(
                    queue = sessionQueue,
                    currentIndex = sessionIndex,
                    knownCount = knownList.size,
                    missedCount = missedList.size,
                    missedItems = missedList,
                    direction = direction,
                    challengeSeconds = challengeSeconds,
                    sessionStartedAt = sessionStartedAt,
                    onSpeak = { word ->
                        tts?.speak(word, TextToSpeech.QUEUE_FLUSH, null, "word_id")
                    },
                    onAnswer = { card, isKnow ->
                        if (isKnow) knownList.add(card) else missedList.add(card)
                        sessionIndex += 1
                    },
                    onRetryMissed = { startSession(missedList.toList()) },
                    onRestartAll = { startSession(deck.toList()) },
                    onGoUpload = { screen = AppScreen.UPLOAD },
                    onGoHome = { screen = AppScreen.HOME },
                    onOpenSettings = { showSettingsDialog = true }
                )
            }
        }

        // Settings / Challenge Dialog
        if (showSettingsDialog) {
            SettingsDialog(
                orderMode = orderMode,
                direction = direction,
                challengeSeconds = challengeSeconds,
                onOrderChange = {
                    orderMode = it
                    saveSettingsPrefs(context, orderMode, direction, challengeSeconds)
                },
                onDirectionChange = {
                    direction = it
                    saveSettingsPrefs(context, orderMode, direction, challengeSeconds)
                },
                onTimerChange = {
                    challengeSeconds = it
                    saveSettingsPrefs(context, orderMode, direction, challengeSeconds)
                },
                onDismiss = { showSettingsDialog = false },
                onStart = {
                    showSettingsDialog = false
                    startSession(deck.toList())
                }
            )
        }

        // Manual Paste Dialog
        if (showPasteDialog) {
            PasteDialog(
                initialText = deck.joinToString("\n") { "${it.en} - ${it.tr}" },
                onDismiss = { showPasteDialog = false },
                onSave = { raw ->
                    val parsed = parseTextToCards(raw)
                    if (parsed.isNotEmpty()) {
                        fileName = "Əllə daxil edilmiş"
                        deck.clear()
                        deck.addAll(parsed)
                        saveDeckPrefs(context, fileName, deck.toList())
                    }
                    showPasteDialog = false
                }
            )
        }

        // Modern Minimal Splash Intro: N ♥ A
        AnimatedVisibility(
            visible = showSplash,
            exit = fadeOut(tween(520))
        ) {
            SplashIntroOverlay(
                onFinish = {
                    showSplash = false
                    onExitFullscreenToggle()
                }
            )
        }
    }
}

@Composable
private fun AmbientBackground(isStudy: Boolean) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Top-left soft lavender circle
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x52C4B5FD), Color(0x00C4B5FD)),
                center = Offset(size.width * 0.05f, size.height * 0.04f),
                radius = size.width * 0.58f
            ),
            radius = size.width * 0.58f,
            center = Offset(size.width * 0.05f, size.height * 0.04f)
        )
        // Bottom-right soft lavender circle
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x52C4B5FD), Color(0x00C4B5FD)),
                center = Offset(size.width * 0.96f, size.height * 0.96f),
                radius = size.width * 0.62f
            ),
            radius = size.width * 0.62f,
            center = Offset(size.width * 0.96f, size.height * 0.96f)
        )
        // Dual red/green edge glow on Study screen
        if (isStudy) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xB8FF1C4F), Color(0x45FF5C8A), Color.Transparent),
                    center = Offset(-size.width * 0.12f, size.height * 0.5f),
                    radius = size.height * 0.55f
                ),
                radius = size.height * 0.55f,
                center = Offset(-size.width * 0.12f, size.height * 0.5f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xB818E86C), Color(0x404CF092), Color.Transparent),
                    center = Offset(size.width * 1.12f, size.height * 0.5f),
                    radius = size.height * 0.55f
                ),
                radius = size.height * 0.55f,
                center = Offset(size.width * 1.12f, size.height * 0.5f)
            )
        }
    }
}

@Composable
private fun SplashIntroOverlay(onFinish: () -> Unit) {
    val progress = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "splash")
    val heartBeat by inf.animateFloat(
        initialValue = 1f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beat"
    )
    val ringScale by inf.animateFloat(
        initialValue = 0.72f,
        targetValue = 2.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring"
    )
    val ringAlpha by inf.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringAlpha"
    )

    LaunchedEffect(Unit) {
        progress.animateTo(1f, animationSpec = tween(3500, easing = LinearEasing))
        onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFCFAFF))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onFinish() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(300.dp)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x2EFF3B7D), Color(0x1E7C5CFF), Color.Transparent)
                ),
                radius = size.minDimension * 0.5f
            )
            drawCircle(
                color = Color(0xFF7C5CFF).copy(alpha = ringAlpha),
                radius = size.minDimension * 0.2f * ringScale,
                style = Stroke(width = 2.5f)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "N",
                    fontSize = 62.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurpleText
                )
                HeartShape(
                    modifier = Modifier
                        .size(56.dp)
                        .scale(heartBeat)
                )
                Text(
                    text = "A",
                    fontSize = 62.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurpleText
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .width(92.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(Color(0x1A6A42F4))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.value)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(PurpleMain, Color(0xFFFF4D88))))
                )
            }
        }
    }
}

@Composable
private fun HeartShape(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.88f)
            cubicTo(w * 0.1f, h * 0.62f, w * 0.02f, h * 0.3f, w * 0.28f, h * 0.16f)
            cubicTo(w * 0.42f, h * 0.09f, w * 0.5f, h * 0.24f, w * 0.5f, h * 0.28f)
            cubicTo(w * 0.5f, h * 0.24f, w * 0.58f, h * 0.09f, w * 0.72f, h * 0.16f)
            cubicTo(w * 0.98f, h * 0.3f, w * 0.9f, h * 0.62f, w * 0.5f, h * 0.88f)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.linearGradient(listOf(Color(0xFFFF3B7D), PurpleMain))
        )
    }
}

@Composable
private fun HomeScreen(
    onUploadClick: () -> Unit,
    onPlayClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Subtle top-right settings icon
        SoftIconButton(
            onClick = onSettingsClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 24.dp, end = 22.dp)
        ) {
            Icon(Icons.Rounded.Tune, contentDescription = "Ayarlar", tint = PurpleMain)
        }

        // Centered Upload & Play squircle buttons (matches 22669.png)
        Row(
            modifier = Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(28.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SoftSquircleButton(onClick = onUploadClick) {
                Icon(
                    imageVector = Icons.Rounded.FileUpload,
                    contentDescription = "Yüklə",
                    tint = PurpleMain,
                    modifier = Modifier.size(56.dp)
                )
            }
            SoftSquircleButton(onClick = onPlayClick) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Başla",
                    tint = PurpleMain,
                    modifier = Modifier.size(64.dp)
                )
            }
        }
    }
}

@Composable
private fun SoftSquircleButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(36.dp),
        color = Color.White,
        shadowElevation = 18.dp,
        modifier = Modifier.size(134.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun SoftIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.94f),
        shadowElevation = 8.dp,
        modifier = modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun UploadScreen(
    fileName: String,
    deck: List<FlashCard>,
    onBack: () -> Unit,
    onStart: () -> Unit,
    onPickFile: () -> Unit,
    onOpenPaste: () -> Unit,
    onLoadSample: () -> Unit,
    onClear: () -> Unit,
    onDeleteAt: (Int) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SoftIconButton(onClick = onBack) {
                Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Geri", tint = PurpleMain, modifier = Modifier.size(18.dp))
            }
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = PurpleMain),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Başla", fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().align(Alignment.Center).padding(top = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // Pill "Yüklə" button (matches 22670.png)
            Surface(
                onClick = onPickFile,
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 16.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 36.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = PurpleMain, modifier = Modifier.size(30.dp))
                    Text("Yüklə", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PurpleMain)
                }
            }

            // Dashed "Önizləmə yeri" container (matches 22670.png)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp)
                    .clip(RoundedCornerShape(36.dp))
                    .background(Color.White.copy(alpha = 0.65f))
                    .drawBehind {
                        drawRoundRect(
                            color = Color(0x999176FF),
                            style = Stroke(
                                width = 5f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f)
                            ),
                            cornerRadius = CornerRadius(36.dp.toPx(), 36.dp.toPx())
                        )
                    }
                    .clickable(enabled = deck.isEmpty()) { onPickFile() }
            ) {
                if (deck.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = PurpleSoft,
                            modifier = Modifier.size(66.dp)
                        )
                        Text(
                            text = "Önizləmə yeri",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFA68EF7)
                        )
                        Text(
                            text = ".txt faylı seçin (məs: abandon - tərk etmək)",
                            fontSize = 12.sp,
                            color = Color(0xFFA68EF7),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.85f))
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(fileName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PurpleText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${deck.size} kart", fontSize = 11.sp, color = Color(0xFF7B61D1))
                            }
                            TextButton(onClick = onClear) {
                                Text("Təmizlə", fontSize = 12.sp, color = RoseText, fontWeight = FontWeight.Bold)
                            }
                        }
                        LazyColumn(
                            contentPadding = PaddingValues(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(deck) { idx, item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White)
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.en, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PurpleText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(item.tr, fontSize = 12.sp, color = Color(0xFF7B61D1), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    IconButton(onClick = { onDeleteAt(idx) }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Sil", tint = Color(0xFFC4B5FD), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    onClick = onOpenPaste,
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    Text(
                        "Əllə mətn əlavə et",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PurpleMain
                    )
                }
                Surface(
                    onClick = onLoadSample,
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    Text(
                        "Nümunə sözlər",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PurpleMain
                    )
                }
            }
        }
    }
}

@Composable
private fun StudyScreen(
    queue: List<FlashCard>,
    currentIndex: Int,
    knownCount: Int,
    missedCount: Int,
    missedItems: List<FlashCard>,
    direction: DirectionMode,
    challengeSeconds: Int,
    sessionStartedAt: Long,
    onSpeak: (String) -> Unit,
    onAnswer: (FlashCard, Boolean) -> Unit,
    onRetryMissed: () -> Unit,
    onRestartAll: () -> Unit,
    onGoUpload: () -> Unit,
    onGoHome: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val isDone = currentIndex >= queue.size

    // Pill glow feedback (green/red) on answer
    var pillState by remember { mutableStateOf(0) } // 0 idle, 1 green, -1 red
    var secondsLeft by remember(currentIndex, challengeSeconds) { mutableIntStateOf(challengeSeconds) }

    // Trigger pill glow cleanly
    LaunchedEffect(pillState) {
        if (pillState != 0) {
            delay(950)
            pillState = 0
        }
    }

    // Challenge countdown (inline inside top pill, e.g. 10-7, NO logo!)
    LaunchedEffect(currentIndex, challengeSeconds, isDone) {
        if (isDone || challengeSeconds <= 0) return@LaunchedEffect
        secondsLeft = challengeSeconds
        while (secondsLeft > 0) {
            delay(1000)
            secondsLeft -= 1
        }
        if (currentIndex < queue.size) {
            pillState = -1
            onAnswer(queue[currentIndex], false)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Ultra-clean minimal top bar: NO back arrow, NO timer logo, NO shuffle icon
        val pillScale by animateFloatAsState(
            targetValue = if (pillState != 0) 1.08f else 1f,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "pillScale"
        )
        val pillBg = when (pillState) {
            1 -> Color(0xFFDFFFEA)
            -1 -> Color(0xFFFFE5EC)
            else -> Color.White.copy(alpha = 0.94f)
        }
        val pillBorder = when (pillState) {
            1 -> EmeraldGlow
            -1 -> RoseGlow
            else -> Color.White
        }

        Surface(
            shape = CircleShape,
            color = pillBg,
            shadowElevation = if (pillState != 0) 16.dp else 8.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp)
                .scale(pillScale)
                .border(1.5.dp, pillBorder, CircleShape)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("$missedCount", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RoseText)
                Text("|", color = Color(0xFFD5C8FF))
                Text(
                    if (isDone) "${queue.size} / ${queue.size}" else "${currentIndex + 1} / ${queue.size}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurpleText
                )
                if (!isDone && challengeSeconds > 0) {
                    Text("|", color = Color(0xFFD5C8FF))
                    Text(
                        text = "$challengeSeconds-$secondsLeft",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (secondsLeft <= 3) RoseGlow else PurpleMain
                    )
                }
                Text("|", color = Color(0xFFD5C8FF))
                Text("$knownCount", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = EmeraldText)
            }
        }

        // Subtle speaker icon top-right
        if (!isDone) {
            SoftIconButton(
                onClick = { onSpeak(queue[currentIndex].en) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 22.dp, end = 20.dp),
                size = 42.dp
            ) {
                Icon(Icons.Rounded.VolumeUp, contentDescription = "Səsli oxu", tint = PurpleMain, modifier = Modifier.size(20.dp))
            }
        }

        if (isDone) {
            ResultsCompactCard(
                knownCount = knownCount,
                missedCount = missedCount,
                missedItems = missedItems,
                elapsedSec = ((System.currentTimeMillis() - sessionStartedAt) / 1000L).toInt().coerceAtLeast(1),
                onRetryMissed = onRetryMissed,
                onRestartAll = onRestartAll,
                onGoUpload = onGoUpload,
                onGoHome = onGoHome,
                onOpenSettings = onOpenSettings,
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 22.dp, vertical = 72.dp)
            )
        } else {
            val current = queue[currentIndex]
            val nextCard = queue.getOrNull(currentIndex + 1)
            val frontText = if (direction == DirectionMode.AZ_EN) current.tr else current.en
            val backText = if (direction == DirectionMode.AZ_EN) current.en else current.tr
            val nextFront = nextCard?.let { if (direction == DirectionMode.AZ_EN) it.tr else it.en }

            var dragX by remember(currentIndex) { mutableFloatStateOf(0f) }
            var dragY by remember(currentIndex) { mutableFloatStateOf(0f) }
            var isDragging by remember(currentIndex) { mutableStateOf(false) }
            var isThrowing by remember(currentIndex) { mutableStateOf(false) }
            val animatedX by animateFloatAsState(
                targetValue = dragX,
                animationSpec = if (isDragging) tween(0) else spring(stiffness = Spring.StiffnessHigh, dampingRatio = 0.85f),
                label = "cardX"
            )
            val animatedY by animateFloatAsState(
                targetValue = dragY,
                animationSpec = if (isDragging) tween(0) else spring(stiffness = Spring.StiffnessHigh, dampingRatio = 0.85f),
                label = "cardY"
            )
            var isFlipped by remember(currentIndex) { mutableStateOf(false) }
            val flipAngle by animateFloatAsState(
                targetValue = if (isFlipped) 180f else 0f,
                animationSpec = tween(200, easing = FastOutSlowInEasing),
                label = "flip"
            )
            val density = LocalDensity.current.density

            fun throwCard(isKnow: Boolean) {
                if (isThrowing) return
                isThrowing = true
                isDragging = false
                pillState = if (isKnow) 1 else -1
                dragX = if (isKnow) 1150f else -1150f
                scope.launch {
                    delay(120)
                    onAnswer(current, isKnow)
                }
            }

            Column(
                modifier = Modifier.align(Alignment.Center).padding(top = 42.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(26.dp)
            ) {
                Box(
                    modifier = Modifier.size(width = 320.dp, height = 430.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val dragProgress = (abs(animatedX) / 240f).coerceIn(0f, 1f)

                    // Next card underneath — completely hidden at rest (opaque front), smoothly revealed while dragging!
                    if (nextFront != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val s = 0.925f + dragProgress * 0.075f
                                    scaleX = s
                                    scaleY = s
                                    translationY = (14f - dragProgress * 14f) * density
                                }
                                .shadow(12.dp, RoundedCornerShape(36.dp))
                                .clip(RoundedCornerShape(36.dp))
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = nextFront,
                                fontSize = if (nextFront.length > 26) 22.sp else 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PurpleDeep.copy(alpha = dragProgress),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    }

                    // Active swipeable + flippable card
                    val isSwipingRight = animatedX > 12f
                    val isSwipingLeft = animatedX < -12f
                    val cardTint = when {
                        isSwipingRight -> EmeraldGlow.copy(alpha = dragProgress * 0.28f)
                        isSwipingLeft -> RoseGlow.copy(alpha = dragProgress * 0.28f)
                        else -> Color.Transparent
                    }
                    val cardBorder = when {
                        isSwipingRight -> EmeraldGlow.copy(alpha = 0.35f + dragProgress * 0.65f)
                        isSwipingLeft -> RoseGlow.copy(alpha = 0.35f + dragProgress * 0.65f)
                        flipAngle > 90f -> EmeraldGlow.copy(alpha = 0.9f)
                        else -> Color.White
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val grow = 1f + dragProgress * 0.055f
                                translationX = animatedX
                                translationY = animatedY * 0.28f
                                rotationZ = animatedX * 0.032f
                                rotationY = flipAngle
                                scaleX = grow
                                scaleY = grow
                                cameraDistance = 14f * density
                            }
                            .shadow(
                                elevation = if (flipAngle > 90f || isSwipingRight || isSwipingLeft) 26.dp else 18.dp,
                                shape = RoundedCornerShape(36.dp),
                                ambientColor = if (flipAngle > 90f || isSwipingRight) EmeraldGlow else PurpleMain,
                                spotColor = if (isSwipingLeft) RoseGlow else if (flipAngle > 90f || isSwipingRight) EmeraldGlow else PurpleMain
                            )
                            .clip(RoundedCornerShape(36.dp))
                            .background(
                                if (flipAngle <= 90f)
                                    Brush.verticalGradient(listOf(Color.White, Color(0xFFF8F5FF)))
                                else
                                    Brush.verticalGradient(listOf(Color(0xFFF0FFF6), Color(0xFFDCFCEB)))
                            )
                            .border(2.dp, cardBorder, RoundedCornerShape(36.dp))
                            .pointerInput(currentIndex) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    val startPos = down.position
                                    var moved = false
                                    var lastX = startPos.x
                                    var lastTime = System.currentTimeMillis()
                                    var velX = 0f
                                    isDragging = true

                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!change.pressed) {
                                            isDragging = false
                                            if (!moved) {
                                                isFlipped = !isFlipped
                                            } else {
                                                val fastRight = velX > 0.65f && dragX > 35f
                                                val fastLeft = velX < -0.65f && dragX < -35f
                                                when {
                                                    dragX > 170f || fastRight -> throwCard(true)
                                                    dragX < -170f || fastLeft -> throwCard(false)
                                                    else -> {
                                                        dragX = 0f
                                                        dragY = 0f
                                                    }
                                                }
                                            }
                                            break
                                        }
                                        val dx = change.position.x - startPos.x
                                        val dy = change.position.y - startPos.y
                                        if (!moved && (abs(dx) > 10f || abs(dy) > 10f)) {
                                            moved = true
                                        }
                                        if (moved) {
                                            val now = System.currentTimeMillis()
                                            val dt = (now - lastTime).coerceAtLeast(1L)
                                            velX = (change.position.x - lastX) / dt
                                            lastX = change.position.x
                                            lastTime = now
                                            dragX = dx
                                            dragY = dy
                                            change.consume()
                                        }
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        // Full-card green/red glow overlay while swiping
                        if (cardTint != Color.Transparent) {
                            Box(modifier = Modifier.fillMaxSize().background(cardTint))
                        }

                        if (flipAngle <= 90f) {
                            Text(
                                text = frontText,
                                fontSize = if (frontText.length > 26) 22.sp else 34.sp,
                                lineHeight = if (frontText.length > 26) 29.sp else 40.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PurpleDeep,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(24.dp)
                            )
                            Text(
                                text = "Çevirmək üçün toxunun",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = PurpleSoft,
                                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 22.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { rotationY = 180f },
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFD1FAE5),
                                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 22.dp)
                                ) {
                                    Text(
                                        "TƏRCÜMƏ",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldText
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(24.dp)
                                ) {
                                    Text(
                                        text = backText,
                                        fontSize = if (backText.length > 26) 22.sp else 30.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = EmeraldText,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = frontText,
                                        fontSize = 12.sp,
                                        color = EmeraldText.copy(alpha = 0.72f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom tactile controls
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { throwCard(false) },
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 10.dp,
                        modifier = Modifier.size(60.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, contentDescription = "Bilmirəm", tint = RoseGlow, modifier = Modifier.size(28.dp))
                        }
                    }
                    Surface(
                        onClick = { isFlipped = !isFlipped },
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 8.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Flip, contentDescription = "Çevir", tint = PurpleMain, modifier = Modifier.size(21.dp))
                        }
                    }
                    Surface(
                        onClick = { throwCard(true) },
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 10.dp,
                        modifier = Modifier.size(60.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Check, contentDescription = "Bilirəm", tint = EmeraldGlow, modifier = Modifier.size(30.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultsCompactCard(
    knownCount: Int,
    missedCount: Int,
    missedItems: List<FlashCard>,
    elapsedSec: Int,
    onRetryMissed: () -> Unit,
    onRestartAll: () -> Unit,
    onGoUpload: () -> Unit,
    onGoHome: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val total = (knownCount + missedCount).coerceAtLeast(1)
    val pct = ((knownCount * 100f) / total).toInt()
    val sweep by animateFloatAsState(
        targetValue = (pct / 100f) * 360f,
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "ring"
    )
    val ringColor = when {
        pct >= 80 -> EmeraldGlow
        pct >= 50 -> PurpleMain
        else -> RoseGlow
    }
    val timeLabel = if (elapsedSec >= 60) "${elapsedSec / 60}d ${elapsedSec % 60}s" else "${elapsedSec}s"

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = Color.White.copy(alpha = 0.96f),
        shadowElevation = 20.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(modifier = Modifier.size(104.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = Color(0x1F7C5CFF),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$pct%", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = PurpleText)
                    Text("Dəqiqlik", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = PurpleSoft)
                }
            }

            Text(
                when {
                    pct >= 80 -> "Mükəmməl nəticə!"
                    pct >= 50 -> "Çox yaxşı iş!"
                    else -> "Yaxşı başlanğıc!"
                },
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PurpleText
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatChip("Bilirəm", "$knownCount", Color(0xFFECFDF3), EmeraldText, Modifier.weight(1f))
                StatChip("Bilmirəm", "$missedCount", Color(0xFFFFF1F4), RoseText, Modifier.weight(1f))
                StatChip("Vaxt", timeLabel, Color(0xFFF5F2FF), PurpleMain, Modifier.weight(1f))
            }

            if (missedItems.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(missedItems) { item ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFFF1F4)
                        ) {
                            Text(
                                item.en,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoseText
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (missedItems.isNotEmpty()) {
                    Button(
                        onClick = onRetryMissed,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PurpleMain)
                    ) {
                        Text("Bilmədiklərimi təkrarla", fontWeight = FontWeight.Bold)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = onRestartAll,
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF4F0FF),
                        modifier = Modifier.weight(1f).height(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Yenidən başla", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PurpleMain)
                        }
                    }
                    Surface(
                        onClick = onGoUpload,
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF4F0FF),
                        modifier = Modifier.weight(1f).height(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Yeni .txt yüklə", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PurpleMain)
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onOpenSettings, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = PurpleMain, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Rejim / Vaxt", fontSize = 12.sp, color = PurpleMain)
                    }
                    TextButton(onClick = onGoHome, modifier = Modifier.weight(1f)) {
                        Text("Ana səhifə", fontSize = 12.sp, color = PurpleSoft)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(16.dp), color = bg, modifier = modifier) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = fg)
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = fg.copy(alpha = 0.8f))
        }
    }
}

@Composable
private fun SettingsDialog(
    orderMode: OrderMode,
    direction: DirectionMode,
    challengeSeconds: Int,
    onOrderChange: (OrderMode) -> Unit,
    onDirectionChange: (DirectionMode) -> Unit,
    onTimerChange: (Int) -> Unit,
    onDismiss: () -> Unit,
    onStart: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(28.dp), color = Color.White, shadowElevation = 24.dp) {
            Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Oyun rejimi", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = PurpleText)
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Bağla", tint = PurpleSoft)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SIRALAMA", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PurpleSoft)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptChip("Düz (Normal)", orderMode == OrderMode.NORMAL, Modifier.weight(1f)) { onOrderChange(OrderMode.NORMAL) }
                        OptChip("Təsadüfi", orderMode == OrderMode.RANDOM, Modifier.weight(1f)) { onOrderChange(OrderMode.RANDOM) }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("DİL İSTİQAMƏTİ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PurpleSoft)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptChip("EN → AZ", direction == DirectionMode.EN_AZ, Modifier.weight(1f)) { onDirectionChange(DirectionMode.EN_AZ) }
                        OptChip("AZ → EN", direction == DirectionMode.AZ_EN, Modifier.weight(1f)) { onDirectionChange(DirectionMode.AZ_EN) }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("CHALLENGE VAXT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PurpleSoft)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0 to "Yox", 10 to "10s", 15 to "15s", 25 to "25s").forEach { (sec, label) ->
                            OptChip(label, challengeSeconds == sec, Modifier.weight(1f)) { onTimerChange(sec) }
                        }
                    }
                }

                Button(
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PurpleMain)
                ) {
                    Text("Başla", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun OptChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) PurpleMain else Color(0xFFF4F0FF),
        modifier = modifier.height(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else PurpleText,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PasteDialog(initialText: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf(initialText) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(26.dp), color = Color.White, shadowElevation = 24.dp) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Sözləri yapışdır", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PurpleText)
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    placeholder = { Text("abandon - tərk etmək\nresilient - dayanıqlı") }
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Ləğv et", color = PurpleSoft) }
                    Button(
                        onClick = { onSave(text) },
                        colors = ButtonDefaults.buttonColors(containerColor = PurpleMain),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Əlavə et", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
