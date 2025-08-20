package com.gmzy.tv.ui.theme

import android.Manifest
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.annotation.RequiresPermission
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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import androidx.tv.material3.ExperimentalTvMaterial3Api
import com.gmzy.tv.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.min

// ------------------- MODELOS -------------------
data class WeatherData(
    val temperature: Double,
    val description: String,
    val feelsLike: Double,
    val humidity: Int,
    val hourlyForecast: List<HourlyForecast>
)
data class HourlyForecast(
    val time: String,
    val temperature: Double
)

// ------------------- UI PRINCIPAL -------------------
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun Salvapantallas(onGoToMenu: () -> Unit) {
    val overlay = Brush.verticalGradient(
        listOf(Color(0x800B1124), Color(0x660B1124), Color(0x330B1124))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onGoToMenu() }
    ) {
        FondoDinamicoKenBurns()
        Box(Modifier.fillMaxSize().background(overlay))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(36.dp)
        ) {
            // TOP: Reloj + Tarjeta Clima
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    RelojDinamico()
                }
                Box(modifier = Modifier.weight(1f)) {
                    WeatherCard()
                }
            }

            Spacer(Modifier.height(24.dp))
            // Pronóstico por horas
            HourlyStrip()

            Spacer(Modifier.weight(1f))

            // Bottom bar
            BottomTicker(
                left = "Derechos De Autor Gmzyy: Angel Gomez ",
                right = LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEE d MMM • HH:mm"))
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(onClick = onGoToMenu) { Text("Ir al Menú Principal") }
            }
        }
    }
}

// ------------------- RELOJ -------------------
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun RelojDinamico() {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) { while (true) { now = LocalDateTime.now(); delay(1000) } }

    val hora = now.format(DateTimeFormatter.ofPattern("HH:mm"))
    val fecha = now.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM"))
        .replaceFirstChar { it.uppercase() }

    val alphaAnim by animateFloatAsState(1f, tween(600), label = "alpha")
    Column(
        modifier = Modifier
            .alpha(alphaAnim)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0x33FFFFFF))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(20.dp))
            .padding(24.dp)
    ) {
        Text(hora, fontSize = 92.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(6.dp))
        Text(fecha, fontSize = 26.sp, color = Color(0xFFDEDEDE))
        Spacer(Modifier.height(6.dp))
        Text("Puebla, México", fontSize = 16.sp, color = Color(0xFFB7C0FF))
    }
}

// ------------------- CLIMA (Tarjeta) -------------------
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun WeatherCard() {
    val apiKey = "94165dc1194f2c5a5acc08be9be35903" // Verifica que esta clave sea válida
    val city = "Puebla,MX"
    val context = LocalContext.current
    var weather by remember { mutableStateOf<WeatherData?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        while (true) {
            loading = true
            error = null
            if (!isNetworkAvailable(context)) {
                error = "Sin conexión a Internet"
            } else {
                try {
                    weather = fetchWeatherData(apiKey, city)
                    if (weather == null) error = "No se recibieron datos del clima"
                } catch (e: Exception) {
                    error = "Error al cargar clima: ${e.message}"
                    Log.e("WeatherFetch", "Error: ${e.message}", e)
                }
            }
            loading = false
            delay(300000) // Reintenta cada 5 minutos
        }
    }

    val cardShape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .clip(cardShape)
            .background(Color(0x33FFFFFF))
            .border(1.dp, Color(0x22FFFFFF), cardShape)
            .padding(24.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(Color(0x33FFFFFF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.WbSunny, contentDescription = null, tint = Color(0xFFFFD166))
            }
            Spacer(Modifier.width(12.dp))
            Text("Clima ahora", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }

        when {
            loading -> {
                Text("Cargando…", color = Color(0xFFDFE5FF), fontSize = 16.sp)
            }
            error != null -> {
                Text(error!!, color = Color(0xFFFF8A80), fontSize = 16.sp)
            }
            weather != null -> {
                val w = weather!!
                Text("${w.temperature.toInt()}°C • ${w.description}", color = Color.White, fontSize = 28.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Tag("Sensación ${w.feelsLike.toInt()}°C")
                    Tag("Humedad ${w.humidity}%")
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun Tag(text: String) {
    Text(
        text = text,
        color = Color(0xFFEAF0FF),
        fontSize = 14.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0x22FFFFFF))
            .border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

// ------------------- TIRA HORARIA -------------------
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun HourlyStrip() {
    val context = LocalContext.current
    var weather by remember { mutableStateOf<WeatherData?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        while (true) {
            loading = true
            error = null
            if (!isNetworkAvailable(context)) {
                error = "Sin conexión para pronóstico"
            } else {
                try {
                    weather = fetchWeatherData("94165dc1194f2c5a5acc08be9be35903", "Puebla,MX")
                    if (weather == null) error = "No se recibieron datos del pronóstico"
                } catch (e: Exception) {
                    error = "Error en pronóstico: ${e.message}"
                    Log.e("HourlyFetch", "Error: ${e.message}", e)
                }
            }
            loading = false
            delay(300000) // Reintenta cada 5 minutos
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x1FFFFFFF))
            .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(16.dp))
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        when {
            loading -> {
                listOf("18h", "21h", "00h").forEach { h ->
                    PronosticoHora(h, "—")
                }
            }
            error != null -> {
                Text("Error: $error", color = Color(0xFFFF8A80), modifier = Modifier.padding(8.dp))
            }
            weather != null -> {
                weather!!.hourlyForecast.take(3).forEach { forecast ->
                    PronosticoHora(forecast.time, "${forecast.temperature.toInt()}°C")
                }
            }
            else -> {
                listOf("18h", "21h", "00h").forEach { h ->
                    PronosticoHora(h, "—")
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun PronosticoHora(hora: String, temp: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = Icons.Default.WbSunny,
            contentDescription = null,
            tint = Color(0xFFECEEFF),
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(hora, fontSize = 14.sp, color = Color(0xFFECEEFF))
        Text(temp, fontSize = 14.sp, color = Color(0xFFBFC9FF))
    }
}

// ------------------- TICKER INFERIOR -------------------
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun BottomTicker(left: String, right: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x22FFFFFF))
            .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(left, color = Color(0xFFE3E7FF), fontSize = 16.sp)
        Text(right, color = Color(0xFFAEC0FF), fontSize = 16.sp)
    }
}

// ------------------- FONDO ANIMADO (Ken Burns) -------------------
@Composable
fun FondoDinamicoKenBurns() {
    var fondo by remember { mutableStateOf(R.drawable.fondo1) }
    LaunchedEffect(Unit) {
        val fondos = listOf(R.drawable.fondo1, R.drawable.fondo2, R.drawable.fondo3)
        var i = 0
        while (true) {
            delay(30_000)
            i = (i + 1) % fondos.size
            fondo = fondos[i]
        }
    }

    val infinite = rememberInfiniteTransition(label = "kenburns")
    val scale by infinite.animateFloat(
        initialValue = 1.05f, targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing), RepeatMode.Reverse),
        label = "kb_scale"
    )
    val offset by infinite.animateFloat(
        initialValue = -20f, targetValue = 20f,
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing), RepeatMode.Reverse),
        label = "kb_offset"
    )

    Image(
        painter = painterResource(fondo),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                this.scaleX = scale
                this.scaleY = scale
                translationX = offset
                alpha = 0.85f
            }
    )
}

// ------------------- RED / API -------------------
@RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
suspend fun fetchWeatherData(apiKey: String, city: String): WeatherData? = withContext(Dispatchers.IO) {
    try {
        val url = "https://api.openweathermap.org/data/2.5/forecast?q=$city&appid=$apiKey&units=metric&lang=es"
        val response = URL(url).readText()
        val json = JSONObject(response)

        if (json.has("cod") && json.getString("cod") != "200") {
            Log.e("WeatherFetch", "API Error: ${json.optString("message")}")
            return@withContext null
        }

        val current = json.getJSONArray("list").getJSONObject(0)
        val main = current.getJSONObject("main")
        val description = current.getJSONArray("weather").getJSONObject(0).getString("description")

        val hourlyForecast = mutableListOf<HourlyForecast>()
        for (i in 0 until min(json.getJSONArray("list").length(), 3)) {
            val f = json.getJSONArray("list").getJSONObject(i)
            val time = LocalDateTime.parse(
                f.getString("dt_txt"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            ).format(DateTimeFormatter.ofPattern("HH'h'"))
            val temp = f.getJSONObject("main").getDouble("temp")
            hourlyForecast.add(HourlyForecast(time, temp))
        }

        WeatherData(
            temperature = main.getDouble("temp"),
            description = description.replaceFirstChar { it.uppercase() },
            feelsLike = main.getDouble("feels_like"),
            humidity = main.getInt("humidity"),
            hourlyForecast = hourlyForecast
        )
    } catch (e: Exception) {
        Log.e("WeatherFetch", "Error: ${e.message}", e)
        null
    }
}

@RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
fun isNetworkAvailable(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val net = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(net) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}