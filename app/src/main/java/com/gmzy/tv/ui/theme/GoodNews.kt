package com.gmzy.tv.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gmzy.tv.R
import kotlin.math.max
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

/* =========================
   MODELO + UTILIDADES
   ========================= */

enum class NewsCategory { Cine, Tecnologia, Deportes, Musica, Tendencias }

data class News(
    val id: Int,
    val title: String,
    val subtitle: String,
    val summary: String,
    val imageRes: Int? = null,
    val category: NewsCategory = NewsCategory.Tendencias,
    val publishedAtMillis: Long = System.currentTimeMillis()
)

private fun relativeTime(ts: Long): String {
    val diff = max(0L, System.currentTimeMillis() - ts)
    val m = diff.minutes.inWholeMinutes
    return when {
        m < 1 -> "justo ahora"
        m < 60 -> "hace ${m} min"
        m < 60 * 24 -> "hace ${m / 60} h"
        else -> "hace ${(m / 60 / 24)} d"
    }
}

/* =========================
   DATA MOCK
   ========================= */

private fun sampleNews(): List<News> = listOf(
    News(
        id = 1,
        title = "Dune: Parte Dos rompe récords",
        subtitle = "Ciencia ficción • Taquilla",
        summary = "La secuela lidera la taquilla global y consolida el universo de Arrakis.",
        imageRes = R.drawable.strenger,
        category = NewsCategory.Cine,
        publishedAtMillis = System.currentTimeMillis() - 3.hours.inWholeMilliseconds
    ),
    News(
        id = 2,
        title = "Oppenheimer arrasa en premios",
        subtitle = "Biopic • Premios",
        summary = "El film de Nolan sigue acumulando reconocimientos en festivales.",
        imageRes = R.drawable.inter,
        category = NewsCategory.Cine,
        publishedAtMillis = System.currentTimeMillis() - 1.days.inWholeMilliseconds
    ),
    News(
        id = 3,
        title = "Intensamente 2 conquista familias",
        subtitle = "Animación • Pixar",
        summary = "La nueva emoción ‘Ansiedad’ debuta con gran recepción del público.",
        imageRes = R.drawable.img,
        category = NewsCategory.Cine,
        publishedAtMillis = System.currentTimeMillis() - 50.minutes.inWholeMilliseconds
    ),
    News(
        id = 4,
        title = "Deadpool & Wolverine sorprende al público",
        subtitle = "Superhéroes • Marvel",
        summary = "El dúo más caótico firma el mejor estreno del estudio desde 2019.",
        imageRes = R.drawable.breaking,
        category = NewsCategory.Cine,
        publishedAtMillis = System.currentTimeMillis() - 6.hours.inWholeMilliseconds
    ),
    News(
        id = 5,
        title = "IA generativa llega a apps de escritorio",
        subtitle = "Software • Productividad",
        summary = "Nuevos plugins aceleran flujos creativos y automatizan tareas repetitivas.",
        imageRes = R.drawable.dark,
        category = NewsCategory.Tecnologia,
        publishedAtMillis = System.currentTimeMillis() - 2.hours.inWholeMilliseconds
    ),
    News(
        id = 6,
        title = "Final histórica en la liga",
        subtitle = "Fútbol • Final",
        summary = "Un gol en el último minuto definió al campeón en un cierre dramático.",
        imageRes = R.drawable.fondo2,
        category = NewsCategory.Deportes,
        publishedAtMillis = System.currentTimeMillis() - 5.hours.inWholeMilliseconds
    ),
)

/* =========================
   APP
   ========================= */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsApp() {
    val gradientBackground = Brush.verticalGradient(
        colors = listOf(Color(0xFF0E1225), Color(0xFF0B1020)),
        startY = 0f, endY = 2200f
    )

    val allNews = remember { sampleNews() }
    var selectedCategory by remember { mutableStateOf<NewsCategory?>(null) }
    var saved by remember { mutableStateOf(setOf<Int>()) }
    var notificationsOn by remember { mutableStateOf(true) }
    var selectedNews by remember { mutableStateOf<News?>(null) }

    val filtered = remember(selectedCategory, allNews) {
        selectedCategory?.let { c -> allNews.filter { it.category == c } } ?: allNews
    }

    Box(Modifier.fillMaxSize().background(gradientBackground)) {
        // ÚNICO contenedor con scroll
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Top bar
            item {
                TopAppBar(
                    title = {
                        Text(
                            text = "Noticias Hoy",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    },
                    actions = {
                        TextButton(onClick = { selectedCategory = null }) { Text("Inicio", color = Color.White) }
                        TextButton(onClick = { /* Guardadas */ }) { Text("Guardadas (${saved.size})", color = Color.White) }
                        TextButton(onClick = { /* Ajustes */ }) { Text("Ajustes", color = Color.White) }
                        Spacer(Modifier.width(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Alertas", color = Color(0xFFBFD6FF))
                            Spacer(Modifier.width(6.dp))
                            Switch(checked = notificationsOn, onCheckedChange = { notificationsOn = it })
                        }
                        Spacer(Modifier.width(8.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF141A33).copy(alpha = 0.9f)
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            // Categorías
            item {
                CategoryRow(
                    selected = selectedCategory,
                    onSelect = { selectedCategory = it }
                )
            }

            // Destacado
            if (filtered.isNotEmpty()) {
                val featured = filtered.first()
                item {
                    FeaturedNewsCard(
                        news = featured,
                        isSaved = featured.id in saved,
                        onToggleSave = {
                            saved = if (featured.id in saved) saved - featured.id else saved + featured.id
                        },
                        onOpen = { selectedNews = featured }
                    )
                }
            }

            // Más noticias (GRID con altura acotada)
            if (filtered.size > 1) {
                item {
                    Text(
                        "Más noticias",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }
                item {
                    MoreNewsGrid(
                        items = filtered.drop(1),
                        saved = saved,
                        onToggleSave = { id ->
                            saved = if (id in saved) saved - id else saved + id
                        },
                        onOpen = { selectedNews = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp) // límite evita constraints infinitos
                            .padding(bottom = 8.dp)
                    )
                }
            }

            // Lista lineal
            item {
                Spacer(Modifier.height(12.dp))
                Divider(Modifier.padding(horizontal = 18.dp), color = Color(0x22FFFFFF))
                Spacer(Modifier.height(6.dp))
                Text(
                    "Todas",
                    color = Color(0xFFBFD6FF),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            }
            items(filtered) { n ->
                NewsRowCard(
                    news = n,
                    isSaved = n.id in saved,
                    onToggleSave = {
                        saved = if (n.id in saved) saved - n.id else saved + n.id
                    },
                    onOpen = { selectedNews = n }
                )
                Spacer(Modifier.height(12.dp))
            }
        }

        // Detalle como "sheet": también con LazyColumn (un único scroll)
        selectedNews?.let { opened ->
            NewsDetailSheet(
                news = opened,
                related = allNews.filter { it.category == opened.category && it.id != opened.id },
                isSaved = opened.id in saved,
                onClose = { selectedNews = null },
                onToggleSave = {
                    saved = if (opened.id in saved) saved - opened.id else saved + opened.id
                }
            )
        }
    }
}

/* =========================
   UI PIEZAS
   ========================= */

@Composable
private fun CategoryRow(
    selected: NewsCategory?,
    onSelect: (NewsCategory?) -> Unit
) {
    val cats = listOf<NewsCategory?>(null) + NewsCategory.values().toList() // null = “Todas”
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        cats.forEach { cat ->
            val active = selected == cat
            val bg by animateColorAsState(
                targetValue = if (active) Color(0xFF2C3E78) else Color(0x1A2C3E78),
                label = "chip-bg"
            )
            val pad by animateDpAsState(
                targetValue = if (active) 10.dp else 8.dp,
                animationSpec = spring(stiffness = Spring.StiffnessLow),
                label = "chip-pad"
            )
            TextButton(
                onClick = { onSelect(cat) },
                colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
                modifier = Modifier
                    .shadow(if (active) 4.dp else 0.dp, RoundedCornerShape(999.dp))
                    .clip(RoundedCornerShape(999.dp))
                    .background(bg)
                    .padding(horizontal = pad, vertical = 6.dp)
            ) {
                Text(text = cat?.name ?: "Todas", fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun FeaturedNewsCard(
    news: News,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onOpen: () -> Unit
) {
    val cardBg = Color(0xFF1B2242)
    val accent = Color(0xFF8AB4FF)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(news.subtitle, color = accent, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.width(10.dp))
            Text("• ${relativeTime(news.publishedAtMillis)}", color = Color(0xFF9FB2FF), fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            FilledTonalButton(
                onClick = onToggleSave,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isSaved) Color(0xFF324C9C) else Color(0x332A3C7A),
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) { Text(if (isSaved) "Guardada" else "Guardar", fontSize = 12.sp) }
        }

        Spacer(Modifier.height(8.dp))
        Text(news.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))

        val painter = news.imageRes?.let { runCatching { painterResource(id = it) }.getOrNull() }
        if (painter != null) {
            Image(
                painter = painter,
                contentDescription = news.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF2A2D4F))
            )
        }

        Spacer(Modifier.height(10.dp))
        Text(news.summary, color = Color(0xFFCED6FF), fontSize = 14.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onOpen) { Text("Leer más") }
    }
}

@Composable
private fun MoreNewsGrid(
    items: List<News>,
    saved: Set<Int>,
    onToggleSave: (Int) -> Unit,
    onOpen: (News) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 220.dp),
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items) { n ->
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1A2042))
                    .padding(10.dp)
            ) {
                val painter = n.imageRes?.let { runCatching { painterResource(it) }.getOrNull() }
                if (painter != null) {
                    Image(
                        painter = painter,
                        contentDescription = n.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                } else {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF2A2D4F))
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(n.title, color = Color.White, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(n.category.name, color = Color(0xFF87A7FF), fontSize = 12.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(relativeTime(n.publishedAtMillis), color = Color(0xFF9FB2FF), fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { onToggleSave(n.id) }) {
                        Text(if (n.id in saved) "Guardada" else "Guardar", fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = { onOpen(n) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Abrir")
                }
            }
        }
    }
}

@Composable
private fun NewsRowCard(
    news: News,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onOpen: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1B2042))
            .padding(12.dp)
    ) {
        val painter = news.imageRes?.let { runCatching { painterResource(it) }.getOrNull() }
        if (painter != null) {
            Image(
                painter = painter,
                contentDescription = news.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(86.dp).clip(RoundedCornerShape(10.dp))
            )
        } else {
            Box(Modifier.size(86.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF2A2D4F)))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(news.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
            Spacer(Modifier.height(4.dp))
            Text(news.subtitle, color = Color(0xFFB0B5D1), fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))
            Text(relativeTime(news.publishedAtMillis), color = Color(0xFF9FB2FF), fontSize = 12.sp)
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            TextButton(onClick = onToggleSave) { Text(if (isSaved) "Guardada" else "Guardar") }
            OutlinedButton(onClick = onOpen) { Text("Abrir") }
        }
    }
}

/* ---------- DETALLE + RELACIONADAS ---------- */

@Composable
private fun NewsDetailSheet(
    news: News,
    related: List<News>,
    isSaved: Boolean,
    onClose: () -> Unit,
    onToggleSave: () -> Unit
) {
    Surface(
        color = Color(0xEE0E1328),
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxSize().padding(top = 68.dp)
    ) {
        // Un único scroll en el detalle
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 18.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        news.title,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(relativeTime(news.publishedAtMillis), color = Color(0xFF9FB2FF), fontSize = 12.sp)
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = onToggleSave) { Text(if (isSaved) "Guardada" else "Guardar") }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = onClose) { Text("Cerrar") }
                }
            }

            item {
                val p = news.imageRes?.let { runCatching { painterResource(it) }.getOrNull() }
                if (p != null) {
                    Image(
                        painter = p,
                        contentDescription = news.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF2A2D4F))
                    )
                }
            }

            item {
                Spacer(Modifier.height(12.dp))
                Text(
                    news.summary.repeat(2),
                    color = Color(0xFFCFD6FF),
                    fontSize = 15.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(16.dp))
                Divider(Modifier.padding(horizontal = 16.dp), color = Color(0x22FFFFFF))
                Spacer(Modifier.height(8.dp))
                Text(
                    "Noticias relacionadas",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Grid relacionado con altura acotada dentro de item
            item {
                MoreNewsGrid(
                    items = related,
                    saved = emptySet(),
                    onToggleSave = {},
                    onOpen = { /* abrir relacionada como principal si quieres */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp) // límite para evitar constraints infinitos
                        .padding(12.dp)
                )
            }
        }
    }
}
