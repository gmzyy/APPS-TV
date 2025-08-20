package com.gmzy.tv.ui.theme

import com.gmzy.tv.R
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.min
import kotlin.random.Random

@Composable
fun NanoBotGame(onExit: () -> Unit = {}) {
    // Mundo 16:9
    val W = 1280f
    val H = 720f
    val groundY = H - 110f

    // Player
    var pX by remember { mutableStateOf(90f) }
    var pY by remember { mutableStateOf(groundY) }
    var vX by remember { mutableStateOf(0f) }
    var vY by remember { mutableStateOf(0f) }
    val pW = 96f
    val pH = 96f
    val speed = 8f
    val gravity = 1.2f
    val jumpImpulse = -19f

    // Estado
    var bullets by remember { mutableStateOf(listOf<Offset>()) }
    var enemies by remember { mutableStateOf(spawnEnemiesOnGround(6, W, groundY)) }
    var boss by remember { mutableStateOf<Offset?>(null) }
    var bossHP by remember { mutableStateOf(0) }
    val bW = 170f
    val bH = 170f

    var round by remember { mutableStateOf(1) }
    var score by remember { mutableStateOf(0) }
    var ammo by remember { mutableStateOf(18) }
    var reloadTicks by remember { mutableStateOf(0) }
    var tripleLeft by remember { mutableStateOf(0) }
    var kills by remember { mutableStateOf(0) }

    var gameOver by remember { mutableStateOf(false) }

    // Input “sostenido”
    var mvL by remember { mutableStateOf(false) }
    var mvR by remember { mutableStateOf(false) }
    var wantJump by remember { mutableStateOf(false) }

    // Assets
    val ctx = LocalContext.current
    val bg = remember { BitmapFactory.decodeResource(ctx.resources, R.drawable.grid_bg).asImageBitmap() }
    val playerBmp = remember { BitmapFactory.decodeResource(ctx.resources, R.drawable.player).asImageBitmap() }
    val enemyBmp  = remember { BitmapFactory.decodeResource(ctx.resources, R.drawable.scorpion).asImageBitmap() }
    val bossBmp   = remember { BitmapFactory.decodeResource(ctx.resources, R.drawable.boss).asImageBitmap() }
    val bulletBmp = remember { BitmapFactory.decodeResource(ctx.resources, R.drawable.bullet1).asImageBitmap() }

    // Parallax
    var bgX by remember { mutableStateOf(0f) }
    val bgSpeed = 2.6f

    // Focus + teclas
    val fr = remember { FocusRequester() }
    LaunchedEffect(Unit) { fr.requestFocus() }

    // Bucle
    LaunchedEffect(gameOver) {
        while (!gameOver) {
            // Fondo
            bgX -= bgSpeed
            if (bgX <= -W) bgX += W

            // Movimiento
            vX = when {
                mvL && !mvR -> -speed
                mvR && !mvL ->  speed
                else        ->  0f
            }
            if (wantJump && pY >= groundY - 0.5f) vY = jumpImpulse
            wantJump = false

            vY = min(vY + gravity, 26f)
            pX = (pX + vX).coerceIn(0f, W - pW)
            pY += vY
            if (pY >= groundY) { pY = groundY; vY = 0f }

            // Recarga
            if (ammo <= 0) {
                reloadTicks++
                if (reloadTicks >= 50) { ammo = 18; reloadTicks = 0 }
            }

            // Avanzar balas (velocidad)
            bullets = bullets.map { it.copy(x = it.x + 20f) }.filter { it.x < W + 40f }

            // Enemigos en el piso (rectos)
            val eSpeed = 3.2f + round * 0.45f
            enemies = enemies
                .map { it.copy(x = it.x - eSpeed, y = groundY) }
                .filter { it.x > -90f }

            if (enemies.size < 5 + round && boss == null) {
                enemies += spawnEnemiesOnGround(1, W, groundY)
            }

            // Boss
            if (round % 5 == 0 && boss == null) {
                boss = Offset(W + 160f, groundY - 60f)
                bossHP = 26 + round * 4
            }
            boss?.let {
                val nx = it.x - (1.4f + round * 0.35f)
                boss = it.copy(x = nx, y = groundY - 60f)
                if (nx < -bW) gameOver = true
            }

            // --------- COLISIONES con consumo de balas ---------
            // Marcas de eliminación
            val bulletRemove = BooleanArray(bullets.size)
            val enemyRemove  = BooleanArray(enemies.size)

            // Balas vs Enemigos: cada bala solo mata a 1
            for (bi in bullets.indices) {
                if (bulletRemove[bi]) continue
                for (ei in enemies.indices) {
                    if (enemyRemove[ei]) continue
                    val b = bullets[bi]; val e = enemies[ei]
                    if (hitRect(b.x, b.y, 34f, 34f, e.x, e.y, 80f, 80f)) {
                        bulletRemove[bi] = true
                        enemyRemove[ei]  = true
                        score += 12 * round
                        kills++
                        if (kills % 18 == 0) tripleLeft = 12
                        break
                    }
                }
            }

            // Balas vs Boss: también se consumen
            boss?.let { b ->
                for (bi in bullets.indices) {
                    if (bulletRemove[bi]) continue
                    val bul = bullets[bi]
                    if (hitRect(bul.x, bul.y, 34f, 34f, b.x, b.y, bW, bH)) {
                        bulletRemove[bi] = true
                        bossHP -= 1
                    }
                }
                if (bossHP <= 0) {
                    score += 750
                    boss = null
                    round++
                }
            }

            // Aplicar eliminaciones
            bullets = bullets.filterIndexed { i, _ -> !bulletRemove[i] }
            enemies = enemies.filterIndexed { i, _ -> !enemyRemove[i] }

            // Colisiones player con enemigo/boss
            val playerHit =
                enemies.any { hitRect(pX, pY, pW, pH, it.x, it.y, 80f, 80f) } ||
                        (boss?.let { hitRect(pX, pY, pW, pH, it.x, it.y, bW, bH) } ?: false)

            if (playerHit) gameOver = true

            // Progresión por tiempo
            score++
            if (score > round * 900 && boss == null) round++

            delay(16)
        }
    }

    // UI + Render
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(fr)
            .onPreviewKeyEvent { e ->
                val okCenter = e.nativeKeyEvent?.keyCode == android.view.KeyEvent.KEYCODE_DPAD_CENTER
                when (e.type) {
                    KeyEventType.KeyDown -> when {
                        e.key == Key.DirectionLeft  -> { mvL = true;  true }
                        e.key == Key.DirectionRight -> { mvR = true;  true }
                        e.key == Key.DirectionUp    -> { wantJump = true; true }
                        e.key == Key.Enter || e.key == Key.NumPadEnter ||
                                e.key == Key.Spacebar || okCenter -> {
                            if (ammo > 0) {
                                if (tripleLeft > 0) {
                                    // triple: tres balas independientes (pueden pegar a distintos enemigos)
                                    val cy = pY + pH * 0.5f
                                    bullets += Offset(pX + pW - 8f, cy - 12f)
                                    bullets += Offset(pX + pW - 8f, cy)
                                    bullets += Offset(pX + pW - 8f, cy + 12f)
                                    tripleLeft--
                                } else {
                                    bullets += Offset(pX + pW - 8f, pY + pH * 0.5f)
                                }
                                ammo--
                            }
                            true
                        }
                        else -> false
                    }
                    KeyEventType.KeyUp -> when {
                        e.key == Key.DirectionLeft  -> { mvL = false; true }
                        e.key == Key.DirectionRight -> { mvR = false; true }
                        else -> false
                    }
                    else -> false
                }
            }
            .focusable()
    ) {
        // Fondo (tile en X)
        Canvas(Modifier.fillMaxSize()) {
            val scale = size.height / H
            val drawW = (W * scale).toInt()
            val drawH = size.height.toInt()

            drawImage(bg, dstOffset = IntOffset(((bgX) * scale).toInt(), 0), dstSize = IntSize(drawW, drawH))
            drawImage(bg, dstOffset = IntOffset(((bgX + W) * scale).toInt(), 0), dstSize = IntSize(drawW, drawH))
        }

        // HUD
        Column(Modifier.align(Alignment.TopCenter).padding(top = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Ronda: $round", color = Color.White)
            Text("Puntos: $score", color = Color.White)
            Text("Balas: ${if (ammo > 0) ammo else "Recargando…"}", color = Color(0xFFFFD54F))
            if (tripleLeft > 0) Text("Triple: $tripleLeft", color = Color(0xFF80DEEA))
            boss?.let { Text("Boss HP: $bossHP", color = Color(0xFFFF8A80)) }
        }

        // Mundo escalado
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(W / H)
                .align(Alignment.Center)
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val s = size.width / W

                // Player
                drawImage(
                    playerBmp,
                    dstOffset = IntOffset((pX * s).toInt(), (pY * s).toInt()),
                    dstSize = IntSize((pW * s).toInt(), (pH * s).toInt())
                )

                // Enemigos (en el piso)
                enemies.forEach { e ->
                    drawImage(
                        enemyBmp,
                        dstOffset = IntOffset((e.x * s).toInt(), (groundY * s).toInt()),
                        dstSize = IntSize((80f * s).toInt(), (80f * s).toInt())
                    )
                }

                // Balas
                bullets.forEach { b ->
                    drawImage(
                        bulletBmp,
                        dstOffset = IntOffset((b.x * s).toInt(), (b.y * s).toInt()),
                        dstSize = IntSize((34f * s).toInt(), (34f * s).toInt())
                    )
                }

                // Boss
                boss?.let { b ->
                    drawImage(
                        bossBmp,
                        dstOffset = IntOffset((b.x * s).toInt(), (b.y * s).toInt()),
                        dstSize = IntSize((bW * s).toInt(), (bH * s).toInt())
                    )
                }
            }
        }

        if (gameOver) {
            GameOverOverlay(
                score = score,
                onRetry = {
                    // reset rápido
                    pX = 90f; pY = groundY; vX = 0f; vY = 0f
                    bullets = emptyList(); enemies = spawnEnemiesOnGround(6, W, groundY)
                    boss = null; bossHP = 0
                    round = 1; score = 0; ammo = 18; reloadTicks = 0
                    tripleLeft = 0; kills = 0
                    gameOver = false
                },
                onExit = onExit
            )
        }
    }
}

/* ----------------- Helpers ----------------- */

// Enemigos SOLO en el piso (rectos)
private fun spawnEnemiesOnGround(n: Int, worldW: Float, groundY: Float): List<Offset> =
    List(n) {
        Offset(
            worldW + 160f + Random.nextFloat() * 320f,
            groundY
        )
    }

// Colisión AABB simple
private fun hitRect(x1: Float, y1: Float, w1: Float, h1: Float,
                    x2: Float, y2: Float, w2: Float, h2: Float): Boolean {
    val cx1 = x1 + w1 / 2f
    val cy1 = y1 + h1 / 2f
    val cx2 = x2 + w2 / 2f
    val cy2 = y2 + h2 / 2f
    val overlapX = kotlin.math.abs(cx1 - cx2) * 2f < (w1 + w2)
    val overlapY = kotlin.math.abs(cy1 - cy2) * 2f < (h1 + h2)
    return overlapX && overlapY
}

@Composable
private fun GameOverOverlay(score: Int, onRetry: () -> Unit, onExit: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color(0xAA000000)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Game Over", color = Color.White, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text("Puntaje: $score", color = Color(0xFFFFD54F))
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onRetry) { Text("Volver a jugar") }
                OutlinedButton(onClick = onExit) { Text("Salir") }
            }
            Spacer(Modifier.height(8.dp))
            Text("Tip: también puedes pulsar ENTER", color = Color(0xFF9FA8DA))
        }
    }
}
