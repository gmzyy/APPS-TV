package com.gmzy.tv.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min
import kotlin.random.Random

/* ===============================
   Quantum Link – Puzzle de rotación
   =============================== */

@Composable
fun QuantumLinkScreen(startRows: Int = 5, startCols: Int = 6) {
    var rows by remember { mutableStateOf(startRows) }
    var cols by remember { mutableStateOf(startCols) }
    var board by remember { mutableStateOf(generateSerpentineBoard(rows, cols)) }
    var selR by remember { mutableStateOf(0) }
    var selC by remember { mutableStateOf(0) }
    var moves by remember { mutableStateOf(0) }

    val solved = remember(board) { isSolved(board) }

    val neon = Color(0xFF20E3FF)
    val bg = Color(0xFF0A0F1F)
    val panel = Color(0x331C2A4A)

    // TV/teclado: capturar flechas/Enter
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.DirectionLeft -> { selC = (selC - 1).coerceAtLeast(0); true }
                    Key.DirectionRight -> { selC = (selC + 1).coerceAtMost(cols - 1); true }
                    Key.DirectionUp -> { selR = (selR - 1).coerceAtLeast(0); true }
                    Key.DirectionDown -> { selR = (selR + 1).coerceAtMost(rows - 1); true }
                    Key.Enter, Key.NumPadEnter -> {
                        board = board.rotateAt(selR, selC); moves++; true
                    }
                    Key.R -> { board = generateSerpentineBoard(rows, cols); moves = 0; true }
                    Key.N -> {
                        rows = (rows + 1).coerceAtMost(10)
                        cols = (cols + 1).coerceAtMost(12)
                        board = generateSerpentineBoard(rows, cols)
                        selR = 0; selC = 0; moves = 0
                        true
                    }
                    else -> false
                }
            }
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Quantum Link", color = Color.White, fontSize = 24.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Pill("Nivel ${rows}×$cols", neon)
                    Pill("Movimientos $moves", Color(0xFFFFB86C))
                    Pill(
                        if (solved) "¡Completado!" else "En curso",
                        if (solved) Color(0xFF6CFF8D) else Color(0xFF9FB2FF)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Tablero
            Card(
                colors = CardDefaults.cardColors(containerColor = panel),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                BoardView(
                    grid = board,
                    rows = rows,
                    cols = cols,
                    selected = selR to selC,
                    neon = neon,
                    onRotate = { r, c -> board = board.rotateAt(r, c).also { moves++ } },
                    cellSize = 72.dp
                )
            }

            Spacer(Modifier.height(16.dp))

            // Botones
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ControlButton("Rotar", Icons.Filled.RotateRight) {
                    board = board.rotateAt(selR, selC); moves++
                }
                ControlButton("Reiniciar", Icons.Filled.Refresh) {
                    board = generateSerpentineBoard(rows, cols); moves = 0
                }
                ControlButton("Siguiente", Icons.Filled.SkipNext) {
                    rows = (rows + 1).coerceAtMost(10)
                    cols = (cols + 1).coerceAtMost(12)
                    board = generateSerpentineBoard(rows, cols)
                    selR = 0; selC = 0; moves = 0
                }
            }
        }

        if (solved) {
            VictoryOverlay(
                neon = neon,
                onNext = {
                    rows = (rows + 1).coerceAtMost(10)
                    cols = (cols + 1).coerceAtMost(12)
                    board = generateSerpentineBoard(rows, cols)
                    selR = 0; selC = 0; moves = 0
                },
                onRestart = {
                    board = generateSerpentineBoard(rows, cols); moves = 0
                }
            )
        }
    }
}

/* ---------- Modelo ---------- */

private enum class Dir { N, E, S, W }

private data class Tile(val type: TileType, val rot: Int)

private enum class TileType(val conns: Set<Dir>) {
    StraightNS(setOf(Dir.N, Dir.S)),
    StraightEW(setOf(Dir.E, Dir.W)),
    ElbowNE(setOf(Dir.N, Dir.E)),
    ElbowES(setOf(Dir.E, Dir.S)),
    ElbowSW(setOf(Dir.S, Dir.W)),
    ElbowWN(setOf(Dir.W, Dir.N))
}

private data class Board(val rows: Int, val cols: Int, val tiles: List<Tile>) {
    fun idx(r: Int, c: Int) = r * cols + c
    operator fun get(r: Int, c: Int) = tiles[idx(r, c)]
    fun set(r: Int, c: Int, t: Tile) =
        copy(tiles = tiles.toMutableList().also { it[idx(r, c)] = t })

    fun rotateAt(r: Int, c: Int): Board {
        val t = this[r, c]
        return set(r, c, t.copy(rot = (t.rot + 1) % 4))
    }
}

/** Genera un camino serpenteante ABIERTO (sin cerrar con la primera celda) */
private fun generateSerpentineBoard(rows: Int, cols: Int): Board {
    require(rows >= 3 && cols >= 3)
    val tiles = MutableList(rows * cols) { Tile(TileType.StraightEW, 0) }

    // Camino serpenteante fila a fila
    val path = mutableListOf<Pair<Int, Int>>()
    for (r in 0 until rows) {
        if (r % 2 == 0) for (c in 0 until cols) path += r to c
        else for (c in cols - 1 downTo 0) path += r to c
    }
    // ¡No cerramos el loop! (Nada de path += path.first())

    fun toDirOrNull(r1: Int, c1: Int, r2: Int, c2: Int): Dir? = when {
        r2 == r1 && c2 == c1 + 1 -> Dir.E
        r2 == r1 && c2 == c1 - 1 -> Dir.W
        c2 == c1 && r2 == r1 + 1 -> Dir.S
        c2 == c1 && r2 == r1 - 1 -> Dir.N
        else -> null
    }

    val cellConns = Array(rows) { Array(cols) { mutableSetOf<Dir>() } }

    for (i in 0 until path.size - 1) {
        val (r1, c1) = path[i]
        val (r2, c2) = path[i + 1]
        val d = toDirOrNull(r1, c1, r2, c2) ?: continue
        cellConns[r1][c1] += d
        val inv = when (d) { Dir.N -> Dir.S; Dir.S -> Dir.N; Dir.E -> Dir.W; Dir.W -> Dir.E }
        cellConns[r2][c2] += inv
    }

    fun typeFor(conns: Set<Dir>): TileType = when (conns) {
        setOf(Dir.N, Dir.S) -> TileType.StraightNS
        setOf(Dir.E, Dir.W) -> TileType.StraightEW
        setOf(Dir.N, Dir.E) -> TileType.ElbowNE
        setOf(Dir.E, Dir.S) -> TileType.ElbowES
        setOf(Dir.S, Dir.W) -> TileType.ElbowSW
        setOf(Dir.W, Dir.N) -> TileType.ElbowWN
        else -> TileType.StraightEW
    }

    for (r in 0 until rows) for (c in 0 until cols) {
        tiles[r * cols + c] = Tile(typeFor(cellConns[r][c]), rot = Random.nextInt(0, 4))
    }

    return Board(rows, cols, tiles)
}

private fun rotate(d: Dir, times: Int): Dir {
    val t = (times % 4 + 4) % 4
    return when (t) {
        0 -> d
        1 -> when (d) { Dir.N -> Dir.E; Dir.E -> Dir.S; Dir.S -> Dir.W; Dir.W -> Dir.N }
        2 -> when (d) { Dir.N -> Dir.S; Dir.E -> Dir.W; Dir.S -> Dir.N; Dir.W -> Dir.E }
        else -> when (d) { Dir.N -> Dir.W; Dir.E -> Dir.N; Dir.S -> Dir.E; Dir.W -> Dir.S }
    }
}

private fun actualConnections(t: Tile): Set<Dir> =
    t.type.conns.map { rotate(it, t.rot) }.toSet()

private fun isSolved(b: Board): Boolean {
    fun neighbor(r: Int, c: Int, d: Dir) = when (d) {
        Dir.N -> r - 1 to c
        Dir.E -> r to c + 1
        Dir.S -> r + 1 to c
        Dir.W -> r to c - 1
    }
    fun opposite(d: Dir) = when (d) {
        Dir.N -> Dir.S; Dir.E -> Dir.W; Dir.S -> Dir.N; Dir.W -> Dir.E
    }

    for (r in 0 until b.rows) for (c in 0 until b.cols) {
        val conns = actualConnections(b[r, c])
        for (d in conns) {
            val (nr, nc) = neighbor(r, c, d)
            if (nr !in 0 until b.rows || nc !in 0 until b.cols) return false
            if (opposite(d) !in actualConnections(b[nr, nc])) return false
        }
    }
    return true
}

/* ---------- UI del tablero ---------- */

@Composable
private fun BoardView(
    grid: Board,
    rows: Int,
    cols: Int,
    selected: Pair<Int, Int>,
    neon: Color,
    onRotate: (Int, Int) -> Unit,
    cellSize: Dp
) {
    val (selR, selC) = selected
    val glow by rememberInfiniteTransition().animateFloat(
        initialValue = 0.35f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val pulse by rememberInfiniteTransition().animateFloat(
        initialValue = 0.6f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        for (r in 0 until rows) {
            Row {
                for (c in 0 until cols) {
                    val t = grid[r, c]
                    val conns = actualConnections(t)
                    Box(
                        modifier = Modifier
                            .size(cellSize)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x15112B3A))
                            .border(
                                width = if (r == selR && c == selC) 2.dp else 1.dp,
                                color = if (r == selR && c == selC) neon.copy(alpha = glow) else Color(0x223E4C6E),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(6.dp)
                            .pointerInput(Unit) { detectTapGestures { onRotate(r, c) } }
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val cx = w / 2f
                            val cy = h / 2f
                            val rNode = min(w, h) * 0.08f

                            fun end(dir: Dir) = when (dir) {
                                Dir.N -> cx to 6f
                                Dir.S -> cx to (h - 6f)
                                Dir.E -> (w - 6f) to cy
                                Dir.W -> 6f to cy
                            }

                            // Glow
                            conns.forEach { d ->
                                val (ex, ey) = end(d)
                                drawLine(
                                    neon.copy(alpha = .18f),
                                    start = androidx.compose.ui.geometry.Offset(cx, cy),
                                    end = androidx.compose.ui.geometry.Offset(ex, ey),
                                    strokeWidth = 14f,
                                    cap = StrokeCap.Round
                                )
                            }
                            // Línea principal
                            conns.forEach { d ->
                                val (ex, ey) = end(d)
                                drawLine(
                                    neon,
                                    start = androidx.compose.ui.geometry.Offset(cx, cy),
                                    end = androidx.compose.ui.geometry.Offset(ex, ey),
                                    strokeWidth = 6.5f,
                                    cap = StrokeCap.Round,
                                    pathEffect = PathEffect.cornerPathEffect(20f)
                                )
                            }
                            // Nodo
                            drawCircle(
                                neon.copy(alpha = .2f),
                                rNode * 3.2f * pulse,
                                center = androidx.compose.ui.geometry.Offset(cx, cy)
                            )
                            drawCircle(
                                neon,
                                rNode * 1.4f,
                                center = androidx.compose.ui.geometry.Offset(cx, cy)
                            )
                        }
                    }
                }
            }
        }
    }
}

/* ---------- Widgets ---------- */

@Composable
private fun Pill(text: String, tint: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0x221C2A4A))
            .border(1.dp, tint.copy(alpha = .35f), RoundedCornerShape(999.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) { Text(text, color = Color.White, fontSize = 13.sp) }
}

@Composable
private fun ControlButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF1C2742),
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Icon(icon, null, tint = Color(0xFF9ACBFF))
        Spacer(Modifier.width(8.dp))
        Text(text)
    }
}

@Composable
private fun VictoryOverlay(neon: Color, onNext: () -> Unit, onRestart: () -> Unit) {
    val a by rememberInfiniteTransition().animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse)
    )
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xAA000000))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0E1630))
                .border(1.dp, neon.copy(alpha = .35f), RoundedCornerShape(16.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("¡Conexión Completa!", color = Color.White, fontSize = 22.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                "Todas las líneas están enlazadas.",
                color = Color(0xFFBFD6FF).copy(alpha = a),
                fontSize = 14.sp
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ControlButton("Volver a jugar", Icons.Filled.Refresh, onRestart)
                ControlButton("Siguiente nivel", Icons.Filled.SkipNext, onNext)
            }
        }
    }
}
