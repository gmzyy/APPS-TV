package com.gmzy.tv.ui.theme

import android.view.ViewGroup
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Surface
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

// ---------- MODELO ----------
data class VideoItem(
    val title: String,
    val description: String,
    val url: String,
    val accent: Color
)

// 5 videos de ejemplo (MP4 públicos)
private val demoVideos = listOf(
    VideoItem(
        "Big Buck Bunny (1080p)",
        "Animación • Blender Foundation",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        Color(0xFF6DD3FF)
    ),
    VideoItem(
        "Sintel (Trailer)",
        "Fantasía • Blender Institute",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
        Color(0xFFFF9F6E)
    ),
    VideoItem(
        "Tears of Steel",
        "Sci-Fi • Blender Institute",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
        Color(0xFF8AF5B7)
    ),
    VideoItem(
        "Elephants Dream",
        "Corto experimental",
        "https://archive.org/download/ElephantsDream/ed_1024_512kb.mp4",
        Color(0xFFC0B6FF)
    ),
    VideoItem(
        "For Bigger Joyrides",
        "Demo • Google",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
        Color(0xFFFFD56B)
    )
)

// ---------- ENTRADA PRINCIPAL ----------
@Composable
fun VideoApp() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "catalog") {
        composable("catalog") { VideoCatalog(nav, demoVideos) }
        composable("player/{index}") { backStack ->
            val idx = backStack.arguments?.getString("index")?.toIntOrNull() ?: 0
            VideoPlayerScreen(
                item = demoVideos[idx.coerceIn(0, demoVideos.lastIndex)],
                onBack = { nav.popBackStack() }
            )
        }
    }
}

// ---------- CATÁLOGO ----------
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun VideoCatalog(nav: NavHostController, videos: List<VideoItem>) {
    val bg = Brush.verticalGradient(
        colors = listOf(Color(0xFF0D1325), Color(0xFF0A0F20), Color(0xFF0A0F20))
    )

    Surface(modifier = Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(bg)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp)
            ) {
                Text(
                    "Video App",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Colección curada de demos en HD",
                    color = Color(0xFFB8C1FF),
                    fontSize = 16.sp
                )
                Spacer(Modifier.height(24.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(videos) { index, item ->
                        val interaction = remember { MutableInteractionSource() }
                        val isFocused by interaction.collectIsFocusedAsState()
                        val scale by animateFloatAsState(
                            targetValue = if (isFocused) 1.06f else 1f,
                            animationSpec = spring(stiffness = Spring.StiffnessMedium),
                            label = "cardScale"
                        )
                        val alpha by animateFloatAsState(
                            targetValue = if (isFocused) 1f else .85f,
                            animationSpec = spring(stiffness = Spring.StiffnessLow),
                            label = "cardAlpha"
                        )

                        Box(
                            modifier = Modifier
                                .scale(scale)
                                .alpha(alpha)
                                .size(width = 360.dp, height = 220.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(item.accent.copy(alpha = .25f), Color(0xFF1F2547))
                                    )
                                )
                                .clickable(
                                    interactionSource = interaction,
                                    indication = null
                                ) { nav.navigate("player/$index") }
                                .padding(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.White.copy(alpha = .08f),
                                                Color.White.copy(alpha = .02f)
                                            )
                                        )
                                    )
                            )

                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                            ) {
                                Text(
                                    item.title,
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    item.description,
                                    color = Color(0xFFCDD6FF),
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------- REPRODUCTOR ----------
@Composable
private fun VideoPlayerScreen(item: VideoItem, onBack: () -> Unit) {
    val gradient = Brush.verticalGradient(
        listOf(Color(0xFF0B1022), Color(0xFF0B1022), Color(0xFF090D1A))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Volver",
                tint = Color.White,
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onBack() }
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(item.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text(item.description, color = Color(0xFFBFD1FF), fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(16.dp))

        VideoPlayer(
            url = item.url,
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(18.dp))
        )
    }
}

// --------- WRAPPER COMPOSE → MEDIA3 PlayerView (sin genéricos, nombre completo) ----------
@Composable
private fun VideoPlayer(url: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current

    // Crea y conserva el ExoPlayer
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = true
        }
    }

    // Cambia el media item cuando cambie la URL
    LaunchedEffect(url) {
        exoPlayer.setMediaItem(MediaItem.fromUri(url))
        exoPlayer.prepare()
    }

    // Libera al salir
    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    // PlayerView usando nombre totalmente calificado para evitar problemas de import
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            androidx.media3.ui.PlayerView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                useController = true
                player = exoPlayer
            }
        },
        update = { view ->
            // view es un PlayerView
            (view as androidx.media3.ui.PlayerView).player = exoPlayer
        }
    )
}
