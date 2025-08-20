package com.gmzy.tv.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

@Composable
fun JuegoScreen() {
    val focusRequester = remember { FocusRequester() }

    var message by remember { mutableStateOf<String?>(null) }
    var gameOver by remember { mutableStateOf(false) }
    var movingLeft by remember { mutableStateOf(false) }
    var movingRight by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .focusProperties { canFocus = true }
            .onPreviewKeyEvent { event ->
                when (event.type) {
                    KeyEventType.KeyDown -> when (event.key) {
                        Key.DirectionLeft, Key.NumPad4, Key.A  -> { movingLeft = true;  true }
                        Key.DirectionRight, Key.NumPad6, Key.D -> { movingRight = true; true }
                        Key.Enter, Key.DirectionCenter -> {
                            if (gameOver) true else { message = message ?: "Escudo activado"; true }
                        }
                        else -> false
                    }
                    KeyEventType.KeyUp -> when (event.key) {
                        Key.DirectionLeft, Key.NumPad4, Key.A  -> { movingLeft = false;  true }
                        Key.DirectionRight, Key.NumPad6, Key.D -> { movingRight = false; true }
                        else -> false
                    }
                    else -> false
                }
            }
    ) {
        LaunchedEffect(Unit) { focusRequester.requestFocus() }

        val screenW = constraints.maxWidth.toFloat()
        val screenH = constraints.maxHeight.toFloat()

        var paddleW by remember { mutableStateOf(screenW * 0.20f) }
        val paddleH = 28f
        var paddleX by remember { mutableStateOf((screenW - paddleW) / 2f) }

        var speed by remember { mutableStateOf(6f) }
        var ticks by remember { mutableStateOf(0) }
        var score by remember { mutableStateOf(0) }
        var lives by remember { mutableStateOf(3) }
        val blocks = remember { mutableStateListOf<FallingBlock>() }

        fun resetGame() {
            blocks.clear()
            speed = 6f
            ticks = 0
            score = 0
            lives = 3
            message = null
            gameOver = false
            paddleW = screenW * 0.20f
            paddleX = (screenW - paddleW) / 2f
            focusRequester.requestFocus()
        }

        // Escudo (mensaje dispara el efecto)
        LaunchedEffect(message) {
            if (message == "Escudo activado") {
                paddleW = screenW * 0.27f
                delay(3000)
                paddleW = screenW * 0.20f
                paddleX = paddleX.coerceIn(0f, screenW - paddleW)
                message = null
            }
        }

        // Movimiento continuo por flags
        LaunchedEffect(movingLeft, movingRight, gameOver) {
            while (!gameOver && (movingLeft || movingRight)) {
                val step = screenW * 0.0125f
                if (movingLeft)  paddleX = max(0f, paddleX - step)
                if (movingRight) paddleX = min(screenW - paddleW, paddleX + step)
                delay(16)
            }
        }

        // Bucle de juego
        LaunchedEffect(Unit) {
            while (true) {
                if (!gameOver) {
                    ticks++

                    if (ticks % 22 == 0) {
                        val w = Random.nextInt((screenW * 0.08f).toInt(), (screenW * 0.16f).toInt()).toFloat()
                        val h = Random.nextInt(22, 42).toFloat()
                        val x = Random.nextInt(0, (screenW - w).toInt()).toFloat()
                        blocks += FallingBlock(x = x, y = -h, width = w, height = h, color = randomComposeColor())
                    }

                    if (ticks % 360 == 0) speed += 0.4f

                    for (i in blocks.indices) {
                        blocks[i] = blocks[i].copy(y = blocks[i].y + speed)
                    }

                    val it = blocks.iterator()
                    while (it.hasNext()) {
                        val b = it.next()
                        val hitX = b.x + b.width >= paddleX && b.x <= paddleX + paddleW
                        val hitY = b.y + b.height >= (screenH - paddleH)

                        when {
                            hitX && hitY -> {
                                it.remove()
                                score += 10
                                message = "¡+10!"
                            }
                            b.y > screenH -> {
                                it.remove()
                                lives -= 1
                                message = "¡Perdiste una vida!"
                                speed = max(5f, speed - 0.3f)
                                if (lives <= 0) gameOver = true
                            }
                        }
                    }
                }
                delay(16)
            }
        }

        // Render
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawIntoCanvas {
                val p = android.graphics.Paint().apply {
                    color = android.graphics.Color.WHITE
                    style = android.graphics.Paint.Style.FILL
                    isAntiAlias = true
                }
                it.nativeCanvas.drawRoundRect(
                    paddleX, screenH - paddleH - 6f,
                    paddleX + paddleW, screenH - 6f,
                    14f, 14f, p
                )
            }
            blocks.forEach { b ->
                drawIntoCanvas {
                    val p = android.graphics.Paint().apply {
                        color = b.color.toArgb()
                        style = android.graphics.Paint.Style.FILL
                        isAntiAlias = true
                    }
                    it.nativeCanvas.drawRoundRect(
                        b.x, b.y, b.x + b.width, b.y + b.height, 10f, 10f, p
                    )
                }
            }
        }

        // HUD
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HudPill("Puntaje: $score", Color(0xFF64B5F6))
            Spacer(Modifier.width(10.dp))
            HudPill("Vidas: $lives", Color(0xFFFF8A65))
            Spacer(Modifier.width(10.dp))
            HudPill("Velocidad: ${"%.1f".format(speed)}", Color(0xFF81C784))
        }

        // Overlay Game Over
        if (gameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000))
                    .onPreviewKeyEvent {
                        if (it.type == KeyEventType.KeyDown &&
                            (it.key == Key.Enter || it.key == Key.DirectionCenter)) {
                            resetGame(); true
                        } else false
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Game Over", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(8.dp))
                    Text("Puntaje: $score", color = Color(0xFFBFD6FF), fontSize = 18.sp)
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { resetGame() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                    ) { Text("Volver a jugar", color = Color.White, fontSize = 16.sp) }
                    Spacer(Modifier.height(8.dp))
                    Text("Tip: también puedes pulsar ENTER", color = Color(0xFF9FB2FF), fontSize = 12.sp)
                }
            }
        }

        // CONTROLES EN PANTALLA
        ControlPad(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp),
            onLeftDown = { movingLeft = true },
            onLeftUp = { movingLeft = false },
            onRightDown = { movingRight = true },
            onRightUp = { movingRight = false },
            onAction = {
                if (gameOver) resetGame() else if (message == null) message = "Escudo activado"
            }
        )

        // Ayuda inicial
        if (ticks < 90 && !gameOver) {
            val inf = rememberInfiniteTransition()
            val a by inf.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(900, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                Text(
                    "Flechas o botones • ENTER/Acción para escudo",
                    color = Color.White.copy(alpha = a),
                    fontSize = 14.sp,
                    modifier = Modifier
                        .padding(bottom = 90.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x33000000))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

/* ---------- Controles en pantalla ---------- */

@Composable
private fun ControlPad(
    modifier: Modifier = Modifier,
    onLeftDown: () -> Unit,
    onLeftUp: () -> Unit,
    onRightDown: () -> Unit,
    onRightUp: () -> Unit,
    onAction: () -> Unit
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        HoldButton(
            icon = { Icon(Icons.Filled.ArrowBack, null, tint = Color.Black) },
            contentDesc = "Izquierda",
            onDown = onLeftDown,
            onUp = onLeftUp,
            bg = Color(0xFFB3E5FC)
        )
        HoldButton(
            icon = { Icon(Icons.Filled.ArrowForward, null, tint = Color.Black) },
            contentDesc = "Derecha",
            onDown = onRightDown,
            onUp = onRightUp,
            bg = Color(0xFFB3E5FC)
        )
        ActionButton(
            icon = { Icon(Icons.Filled.Bolt, null, tint = Color.White) },
            text = "Acción",
            onClick = onAction,
            bg = Color(0xFF7C4DFF)
        )
    }
}

@Composable
private fun HoldButton(
    icon: @Composable () -> Unit,
    contentDesc: String,
    onDown: () -> Unit,
    onUp: () -> Unit,
    bg: Color
) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(bg)
            // Mantén presionado = movimiento continuo
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onDown()
                        try {
                            // espera hasta soltar
                            awaitRelease()
                        } finally {
                            onUp()
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) { icon() }
}

@Composable
private fun ActionButton(
    icon: @Composable () -> Unit,
    text: String,
    onClick: () -> Unit,
    bg: Color
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(containerColor = bg)
    ) {
        icon()
        Spacer(Modifier.width(8.dp))
        Text(text, color = Color.White)
    }
}

/* ---------- HUD + util ---------- */

@Composable
private fun HudPill(text: String, accent: Color) {
    Card(
        modifier = Modifier.heightIn(min = 28.dp),
        shape = RoundedCornerShape(999.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x331C2536)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accent)
            )
            Spacer(Modifier.width(6.dp))
            Text(text, color = Color.White, fontSize = 13.sp, textAlign = TextAlign.Center)
        }
    }
}

private fun randomComposeColor(): Color =
    Color(Random.nextInt(110, 255), Random.nextInt(110, 255), Random.nextInt(110, 255))

private fun Color.toArgb(): Int =
    android.graphics.Color.argb(
        (alpha * 255).toInt(),
        (red * 255).toInt(),
        (green * 255).toInt(),
        (blue * 255).toInt()
    )

data class FallingBlock(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val color: Color
)
