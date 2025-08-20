package com.gmzy.tv.ui.theme

import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.gmzy.tv.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// ---------- MODELOS ----------
enum class AppCategory { STREAMING, MUSIC, GAMES, UTILITIES }

data class AppData(
    val name: String,
    val icon: ImageVector,
    val previewRes: Int,
    val category: AppCategory
)

data class ContinueWatching(val title: String, val platform: String, val previewRes: Int)

// ---------- PANTALLA PRINCIPAL ----------
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MenuScreen(navController: NavHostController) {
    var selectedApp by remember { mutableStateOf<String?>(null) }
    var themeColor by remember { mutableStateOf(Color(0xFF101820)) }

    val apps = listOf(
        AppData("Netflix", Icons.Default.Movie, R.drawable.strenger, AppCategory.STREAMING),
        AppData("YouTube", Icons.Default.PlayCircleFilled, R.drawable.office, AppCategory.STREAMING),
        AppData("Disney+", Icons.Default.Star, R.drawable.inter, AppCategory.STREAMING),
        AppData("Videos", Icons.Default.PlayCircleFilled, R.drawable.fondo2, AppCategory.STREAMING),

        AppData("Spotify", Icons.Default.MusicNote, R.drawable.img, AppCategory.MUSIC),

        AppData("Snake Game", Icons.Default.SportsEsports, R.drawable.fondoarbol, AppCategory.GAMES),
        AppData("Juego2", Icons.Default.Extension, R.drawable.fondo2, AppCategory.GAMES), // Quantum Link
        AppData("NanoBot", Icons.Default.SportsEsports, R.drawable.fondo2, AppCategory.GAMES), // 🆕

        AppData("GoodNews", Icons.Default.Newspaper, R.drawable.dark, AppCategory.UTILITIES),
        AppData("Clima", Icons.Default.Cloud, R.drawable.fondo3, AppCategory.UTILITIES)
    )

    val continueWatching = listOf(
        ContinueWatching("Better Call Saul", "Netflix", R.drawable.saul),
        ContinueWatching("The Office", "YouTube", R.drawable.office),
        ContinueWatching("Interstellar", "Disney+", R.drawable.inter),
        ContinueWatching("Stranger Things", "Netflix", R.drawable.strenger)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        FondoAnimado(selectedApp, themeColor)

        val vScroll = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(vScroll)
                .padding(horizontal = 28.dp, vertical = 22.dp)
        ) {
            EncabezadoSimplificado()
            Spacer(Modifier.height(20.dp))

            Text("Destacados", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            DestacadosRow(continueWatching)
            Spacer(Modifier.height(24.dp))

            SeccionApps(
                titulo = "Streaming",
                apps = apps.filter { it.category == AppCategory.STREAMING },
                selectedApp = selectedApp,
                navController = navController
            ) { selectedApp = if (selectedApp == it) null else it }

            Spacer(Modifier.height(18.dp))

            SeccionApps(
                titulo = "Música",
                apps = apps.filter { it.category == AppCategory.MUSIC },
                selectedApp = selectedApp,
                navController = navController
            ) { selectedApp = if (selectedApp == it) null else it }

            Spacer(Modifier.height(18.dp))

            SeccionApps(
                titulo = "Juegos",
                apps = apps.filter { it.category == AppCategory.GAMES },
                selectedApp = selectedApp,
                navController = navController
            ) { selectedApp = if (selectedApp == it) null else it }

            Spacer(Modifier.height(18.dp))

            SeccionApps(
                titulo = "Utilidades",
                apps = apps.filter { it.category == AppCategory.UTILITIES },
                selectedApp = selectedApp,
                navController = navController
            ) { selectedApp = if (selectedApp == it) null else it }

            Spacer(Modifier.height(80.dp))
            WidgetsSuperiores()
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ---------- NAVEGACIÓN ----------
@Composable
fun NavigationHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "menu") {
        composable("menu") { MenuScreen(navController) }
        composable("musicapp") { MusicApp() }
        composable("game") { JuegoScreen() }
        composable("noticias") { NewsApp() }
        composable("clima") { AppClima() }
        composable("videoapp") { VideoApp() }
        composable("juegopuzzle") { QuantumLinkScreen() } // <-- Puzzle
        composable("nanobot") {
            NanoBotGame(onExit = { navController.popBackStack("menu", inclusive = false) })
        }

    }
}

// ---------- BACKGROUND DINÁMICO ----------
@Composable
fun FondoAnimado(selectedApp: String?, themeColor: Color) {
    val backgroundPreviews = mapOf(
        "Netflix" to R.drawable.img_1,
        "YouTube" to R.drawable.img_2,
        "Disney+" to R.drawable.img_3,
        "Spotify" to R.drawable.img_4,
        "Clima" to R.drawable.fondo2,
        "GoodNews" to R.drawable.dark,
        "Videos" to R.drawable.fondo2,
        "Snake Game" to R.drawable.fondoarbol,
        "Juego2" to R.drawable.fondo2,
        "NanoBot" to R.drawable.fondo2 // 🆕 el que prefieras

    )
    val previewRes = selectedApp?.let { backgroundPreviews[it] } ?: R.drawable.fondo2
    val colorAnimado by animateColorAsState(themeColor, tween(2000), label = "color")
    val alphaAnim by animateFloatAsState(if (selectedApp != null) 0.4f else 1f, tween(500), label = "alpha")

    Box(modifier = Modifier.fillMaxSize().background(colorAnimado)) {
        val painter = runCatching { painterResource(previewRes) }.getOrNull()
        if (painter != null) {
            Image(
                painter = painter,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().graphicsLayer(alpha = alphaAnim)
            )
        } else {
            Box(modifier = Modifier.fillMaxSize().background(Color.Gray))
        }
    }
}

// ---------- ENCABEZADO ----------
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun EncabezadoSimplificado() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("GMZY TV", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(16.dp))
        Row(
            modifier = Modifier
                .weight(1f)
                .height(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0x33191E2C))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFFBFD6FF))
            Spacer(Modifier.width(10.dp))
            Text("Buscar películas, música o apps…", color = Color(0xFFBFD6FF), fontSize = 16.sp)
        }
        Spacer(Modifier.width(12.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0x22191E2C))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Icon(Icons.Default.Settings, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
    }
}

// ---------- DESTACADOS ----------
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DestacadosRow(list: List<ContinueWatching>) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        itemsIndexed(list) { _, cw ->
            Box(
                modifier = Modifier
                    .size(width = 260.dp, height = 140.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF2A2D34))
            ) {
                Image(
                    painter = painterResource(cw.previewRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Text(cw.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(cw.platform, color = Color.LightGray, fontSize = 11.sp)
                }
            }
        }
    }
}

// ---------- SECCIÓN + CARRUSEL ----------
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SeccionApps(
    titulo: String,
    apps: List<AppData>,
    selectedApp: String?,
    navController: NavHostController,
    onAppSelected: (String) -> Unit
) {
    Text(titulo, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(10.dp))
    CarruselDeApps(apps, selectedApp, navController, onAppSelected)
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun CarruselDeApps(
    apps: List<AppData>,
    selectedApp: String?,
    navController: NavHostController,
    onAppSelected: (String) -> Unit
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        itemsIndexed(apps) { index, app ->
            val interactionSource = remember { MutableInteractionSource() }
            val isFocused by interactionSource.collectIsFocusedAsState()
            val scale by animateFloatAsState(
                targetValue = if (selectedApp == app.name || isFocused) 1.15f else 1f,
                animationSpec = spring(stiffness = Spring.StiffnessLow),
                label = "scale"
            )
            val alpha by animateFloatAsState(
                targetValue = if (selectedApp == app.name || isFocused) 0.95f else 0.7f,
                animationSpec = tween(260),
                label = "alpha"
            )

            LaunchedEffect(isFocused) {
                if (isFocused) listState.animateScrollToItem(index)
            }

            Box(
                modifier = Modifier
                    .size(148.dp)
                    .scale(scale)
                    .alpha(alpha)
                    .background(Color(0xFF2A2D34), shape = MaterialTheme.shapes.medium)
                    .focusable(interactionSource = interactionSource)
                    .clickable {
                        onAppSelected(app.name)
                        scope.launch { listState.animateScrollToItem(index) }
                        when (app.name) {
                            "Spotify"    -> navController.navigate("musicapp")
                            "Snake Game" -> navController.navigate("game")
                            "GoodNews"   -> navController.navigate("noticias")
                            "Clima"      -> navController.navigate("clima")
                            "Videos"     -> navController.navigate("videoapp")
                            "Juego2"     -> navController.navigate("juegopuzzle") // Quantum Link
                            "NanoBot"   -> navController.navigate("nanobot") // 🆕

                        }
                    }
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(app.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(app.name, color = Color.White, fontSize = 14.sp)
                }
            }
        }
    }
}

// ---------- WIDGETS ----------
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun WidgetsSuperiores() {
    val hora = remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            hora.value = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
            delay(1000)
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text(hora.value, fontSize = 28.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text("Puebla, Puebla • 27°C Soleado", fontSize = 14.sp, color = Color.LightGray)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("📰 Noticias", color = Color.Cyan, fontSize = 16.sp)
            Text("• Netflix lanza serie nueva", fontSize = 13.sp, color = Color.White)
            Text("• Clima caluroso hoy", fontSize = 13.sp, color = Color.White)
        }
    }
}
