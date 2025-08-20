package com.gmzy.tv.ui.theme

import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import com.gmzy.tv.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

/* ---------------------------------------
   Datos: local (raw) + streaming (url)
---------------------------------------- */

data class SongData(
    val title: String,
    val artist: String,
    val coverRes: Int,
    val audioRes: Int? = null,   // uno u otro
    val streamUrl: String? = null
)

/* ---------------------------------------
   Pantalla principal
---------------------------------------- */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MusicApp() {
    val context = LocalContext.current
    var currentSong by remember { mutableStateOf<SongData?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var currentPosition by remember { mutableStateOf(0) }
    var totalDuration by remember { mutableStateOf(0) }

    // Estaciones: 2 locales + 4 streams de demo (mp3 públicos)
    val songs = listOf(
        SongData("Radiohead", "Radio", R.drawable.ok,     audioRes = R.raw.weirdfishes),
        SongData("The Beatles", "Radio", R.drawable.beatles, audioRes = R.raw.stilllovingyou),

        SongData("Lo-Fi Chill", "Stream", R.drawable.img_4, streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"),
        SongData("Synthwave", "Stream", R.drawable.img_3, streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"),
        SongData("Indie Mix", "Stream", R.drawable.img_2, streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3"),
        SongData("Piano Focus", "Stream", R.drawable.img_1, streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3")
    )

    // Progreso cada 500 ms solo cuando suena
    LaunchedEffect(mediaPlayer, isPlaying) {
        while (isPlaying && mediaPlayer != null) {
            currentPosition = mediaPlayer?.currentPosition ?: 0
            delay(500)
        }
    }

    // Limpiar
    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    // Fondo dinámico (arte del álbum actual)
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        DynamicBackground(coverRes = currentSong?.coverRes)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 40.dp, vertical = 28.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Estaciones",
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "Explora y reproduce música",
                        color = Color(0xFFBFD6FF),
                        fontSize = 14.sp
                    )
                }
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Buscar",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(Modifier.height(18.dp))

            // Grid compacto 4x (TV)
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(songs) { song ->
                    val interaction = remember { MutableInteractionSource() }
                    val focused by interaction.collectIsFocusedAsState()
                    val isCurrent = currentSong == song && isPlaying

                    val scale by animateFloatAsState(if (focused) 1.08f else 1f, label = "card-scale")
                    val glow by animateFloatAsState(if (isCurrent || focused) 1f else 0f, label = "card-glow")

                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF20243A))
                            .shadow(if (focused) 18.dp else 6.dp, RoundedCornerShape(18.dp))
                            .scale(scale)
                            .border(
                                width = if (isCurrent) 3.dp else 1.dp,
                                color = Color(0xFF7EC8FF).copy(alpha = 0.35f + 0.35f * glow),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable(interactionSource = interaction, indication = null) {
                                // Si tocan de nuevo la misma: play/pause
                                if (currentSong == song && mediaPlayer != null) {
                                    if (isPlaying) {
                                        mediaPlayer?.pause()
                                        isPlaying = false
                                    } else {
                                        mediaPlayer?.start()
                                        isPlaying = true
                                    }
                                    return@clickable
                                }

                                // Cargar nuevo
                                mediaPlayer?.release()
                                mediaPlayer = MediaPlayer().apply {
                                    setOnPreparedListener {
                                        totalDuration = max(duration, 1)
                                        start()
                                        isPlaying = true
                                    }
                                    setOnCompletionListener {
                                        isPlaying = false
                                        seekTo(0)
                                        currentPosition = 0
                                    }
                                    setOnErrorListener { _, _, _ ->
                                        isPlaying = false
                                        true
                                    }

                                    if (song.audioRes != null) {
                                        // local raw
                                        val afd = context.resources.openRawResourceFd(song.audioRes)
                                        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                                        afd.close()
                                        prepareAsync()
                                    } else if (song.streamUrl != null) {
                                        // streaming
                                        setDataSource(context, Uri.parse(song.streamUrl))
                                        prepareAsync()
                                    }
                                }
                                currentSong = song
                                currentPosition = 0
                                totalDuration = 0
                            }
                            .zIndex(if (focused) 1f else 0f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            // Cover
                            Image(
                                painter = painterResource(song.coverRes),
                                contentDescription = song.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .aspectRatio(1f)
                                    .graphicsLayer { alpha = 0.95f }
                            )
                            Spacer(Modifier.height(10.dp))
                            // Jerarquía tipográfica
                            Text(
                                song.title,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Text(
                                song.artist,
                                color = Color(0xFFB7C5FF),
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }

                        // Glow sutil
                        Box(
                            Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0x33A7D8FF) ,
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }
                }
            }

            // Controles
            AnimatedVisibility(visible = currentSong != null) {
                Spacer(Modifier.height(10.dp))
                currentSong?.let { song ->
                    PlayerControls(
                        songTitle = "${song.title} • ${song.artist}",
                        isPlaying = isPlaying,
                        currentPosition = currentPosition,
                        totalDuration = totalDuration,
                        onPlayPause = {
                            mediaPlayer?.let { mp ->
                                if (isPlaying) mp.pause() else mp.start()
                                isPlaying = !isPlaying
                            }
                        },
                        onStop = {
                            mediaPlayer?.pause()
                            mediaPlayer?.seekTo(0)
                            isPlaying = false
                            currentPosition = 0
                        },
                        onPrev = {
                            val idx = songs.indexOfFirst { it == currentSong }
                            val prev = if (idx - 1 < 0) songs.lastIndex else idx - 1
                            playIndex(prev, songs, context) { mp, s ->
                                mediaPlayer?.release(); mediaPlayer = mp
                                currentSong = s; isPlaying = true; currentPosition = 0
                            }
                        },
                        onNext = {
                            val idx = songs.indexOfFirst { it == currentSong }
                            val next = (idx + 1) % songs.size
                            playIndex(next, songs, context) { mp, s ->
                                mediaPlayer?.release(); mediaPlayer = mp
                                currentSong = s; isPlaying = true; currentPosition = 0
                            }
                        }
                    )
                }
            }
        }

        // Visualizador cuando suena
        if (isPlaying) MiniVisualizer(Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp))
    }
}

/* ---------------------------------------
   Helpers
---------------------------------------- */

private fun formatMs(ms: Int): String {
    val totalSec = max(ms / 1000, 0)
    val m = totalSec / 60
    val s = totalSec % 60
    return "%d:%02d".format(m, s)
}

private fun playIndex(
    index: Int,
    list: List<SongData>,
    context: android.content.Context,
    onReady: (MediaPlayer, SongData) -> Unit
) {
    val song = list[index]
    val mp = MediaPlayer().apply {
        setOnPreparedListener { start(); onReady(this, song) }
        setOnCompletionListener { seekTo(0) }
        if (song.audioRes != null) {
            val afd = context.resources.openRawResourceFd(song.audioRes)
            setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            prepareAsync()
        } else if (song.streamUrl != null) {
            setDataSource(context, Uri.parse(song.streamUrl))
            prepareAsync()
        }
    }
}

/* ---------------------------------------
   UI: Controles + Fondo + Visualizador
---------------------------------------- */

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun PlayerControls(
    songTitle: String,
    isPlaying: Boolean,
    currentPosition: Int,
    totalDuration: Int,
    onPlayPause: () -> Unit,
    onStop: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    val progress = if (totalDuration > 0) {
        (currentPosition.toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xAA1E2340), Color(0x001E2340))
                )
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            songTitle,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(8.dp))

        // Barra de progreso + tiempos
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(formatMs(currentPosition), color = Color(0xFFBFD6FF), fontSize = 12.sp)
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0x44FFFFFF))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(progress)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.White)
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(formatMs(max(totalDuration - currentPosition, 0)), color = Color(0xFFBFD6FF), fontSize = 12.sp)
        }

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            IconButton(onClick = onPrev) {
                Icon(Icons.Filled.SkipPrevious, contentDescription = "Anterior", tint = Color.White)
            }
            IconButton(onClick = onPlayPause) {
                Icon(
                    if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
            IconButton(onClick = onNext) {
                Icon(Icons.Filled.SkipNext, contentDescription = "Siguiente", tint = Color.White)
            }
            IconButton(onClick = onStop) {
                Icon(Icons.Filled.Stop, contentDescription = "Detener", tint = Color.White)
            }
        }
    }
}

@Composable
private fun DynamicBackground(coverRes: Int?) {
    val fallback = R.drawable.fondo2
    val res = coverRes ?: fallback
    // crossfade sencillo con alpha animada
    val a by animateFloatAsState(targetValue = 0.35f, animationSpec = tween(600), label = "bg-alpha")
    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(res),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = a }
        )
        // overlay degradado
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xCC0A0D1E), Color(0x990A0D1E), Color(0x660A0D1E), Color(0x000A0D1E))
                    )
                )
        )
    }
}

@Composable
private fun MiniVisualizer(modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition()
    val b1 by inf.animateFloat(0.2f, 1f, infiniteRepeatable(tween(500, easing = LinearEasing), RepeatMode.Reverse))
    val b2 by inf.animateFloat(0.2f, 1f, infiniteRepeatable(tween(650, easing = LinearEasing), RepeatMode.Reverse))
    val b3 by inf.animateFloat(0.2f, 1f, infiniteRepeatable(tween(440, easing = LinearEasing), RepeatMode.Reverse))
    val barColor = Color(0xFF8AB4FF)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0x331C233B))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VisualBar(b1, barColor)
        VisualBar(b2, barColor)
        VisualBar(b3, barColor)
    }
}

@Composable
private fun VisualBar(level: Float, color: Color) {
    Box(
        Modifier
            .width(8.dp)
            .height((10 + 28 * level).dp)
            .clip(RoundedCornerShape(4.dp))
            .background(color)
    )
}
