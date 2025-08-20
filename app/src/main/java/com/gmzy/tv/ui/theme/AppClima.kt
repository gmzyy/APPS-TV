// AppClima.kt  (mismo package donde usas AppClima())
package com.gmzy.tv.ui.theme

import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

// -----------------------------
// MODELOS
// -----------------------------
enum class WeatherIcon { CLOUDY, RAIN, PARTLY, STORM }

data class HourForecast(
    val hourLabel: String,   // "18:00"
    val tempC: Int,
    val icon: WeatherIcon,
    val pop: Int             // prob. precipitación %
)

data class DayForecast(
    val dayLabel: String,    // "Hoy", "Mañana"
    val minC: Int,
    val maxC: Int,
    val icon: WeatherIcon,
    val pop: Int,
    val windKmh: Int
)

private data class UIWeather(
    val city: String,
    val tempC: Int,
    val feelsLike: Int,
    val condition: String,
    val humidity: Int,
    val rainMm: Double,
    val windKmh: Int,
    val hourly: List<HourForecast>,
    val daily: List<DayForecast>,
    val background: Color,
    val surface: Color,
    val accent: Color
)

// -----------------------------
// HTTP CLIENT
// -----------------------------
private val httpClient by lazy {
    OkHttpClient.Builder()
        .callTimeout(java.time.Duration.ofSeconds(20))
        .connectTimeout(java.time.Duration.ofSeconds(10))
        .readTimeout(java.time.Duration.ofSeconds(15))
        .build()
}

// -----------------------------
// UI PRINCIPAL
// -----------------------------
@Composable
fun AppClima() {
    val API_KEY = "94165dc1194f2c5a5acc08be9be35903" // tu key
    var cityQuery by remember { mutableStateOf("Puebla,MX") }

    var ui by remember { mutableStateOf<UIWeather?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    suspend fun load() {
        loading = true
        error = null
        try {
            ui = fetchWeatherUI(cityQuery, API_KEY)
        } catch (e: Exception) {
            error = e.message ?: "Error desconocido"
        } finally {
            loading = false
        }
    }

    LaunchedEffect(Unit) { load() }

    val bg by animateColorAsState(
        targetValue = ui?.background ?: Color(0xFF0E1A2D),
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "bg"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bg, bg.copy(alpha = .65f), Color(0xFF0E1220))))
            .padding(WindowInsets.systemBars.asPaddingValues())
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            TopWeatherBar(
                city = ui?.city ?: cityQuery,
                onSearch = { /* TODO búsqueda */ },
                onRefresh = { scope.launch { load() } }
            )

            when {
                loading -> {
                    Spacer(Modifier.height(16.dp))
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        color = Color(0xFF8AB6FF),
                        trackColor = Color.White.copy(alpha = 0.15f)
                    )
                }
                error != null -> {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = error!!,
                        color = Color(0xFFFFB4AB),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                ui != null -> {
                    val data = ui!!

                    Spacer(Modifier.height(12.dp))
                    CurrentWeatherCard(
                        tempC = data.tempC,
                        feelsLike = data.feelsLike,
                        condition = data.condition,
                        humidity = data.humidity,
                        rainMM = data.rainMm,
                        windKmh = data.windKmh
                    )

                    Spacer(Modifier.height(16.dp))
                    HourlyRow(hours = data.hourly, cardColor = data.surface)

                    Spacer(Modifier.height(8.dp))
                    Divider(
                        color = Color.White.copy(alpha = 0.08f),
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(Modifier.height(4.dp))
                    DailyList(days = data.daily, cardColor = data.surface, accent = data.accent)
                }
            }
        }
    }
}

// -----------------------------
// BARRA SUPERIOR
// -----------------------------
@Composable
private fun TopWeatherBar(
    city: String,
    onSearch: () -> Unit,
    onRefresh: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x141D2A4A))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF76C2FF))
        Spacer(Modifier.width(6.dp))
        Text(
            text = city,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onSearch, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Search, contentDescription = "Buscar", tint = Color.White)
        }
        IconButton(onClick = onRefresh, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Refresh, contentDescription = "Actualizar", tint = Color.White)
        }
    }
}

// -----------------------------
// TARJETA ACTUAL
// -----------------------------
@Composable
private fun CurrentWeatherCard(
    tempC: Int,
    feelsLike: Int,
    condition: String,
    humidity: Int,
    rainMM: Double,
    windKmh: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x24293B6E)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(condition, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 16.sp)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$tempC°", color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Sensación $feelsLike°", color = Color(0xFFCFD6FF), fontSize = 14.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.WaterDrop, contentDescription = null, tint = Color(0xFF87E5FF))
                        Spacer(Modifier.width(4.dp))
                        Text("${humidity}%", color = Color(0xFFBFD6FF), fontSize = 13.sp)
                        Spacer(Modifier.width(12.dp))
                        Icon(Icons.Default.Air, contentDescription = null, tint = Color(0xFFB5F5D1))
                        Spacer(Modifier.width(4.dp))
                        Text("${windKmh} km/h", color = Color(0xFFBFD6FF), fontSize = 13.sp)
                        Spacer(Modifier.width(12.dp))
                        Icon(Icons.Outlined.CloudQueue, contentDescription = null, tint = Color(0xFFABE0FF))
                        Spacer(Modifier.width(4.dp))
                        Text("${(rainMM * 10).roundToInt() / 10.0} mm", color = Color(0xFFBFD6FF), fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                WeatherEmoji(
                    icon = if (humidity > 80) WeatherIcon.RAIN else WeatherIcon.CLOUDY,
                    size = 64.dp,
                    tint = Color.White.copy(alpha = 0.95f)
                )
            }
        }
    }
}

// -----------------------------
// HORA A HORA
// -----------------------------
@Composable
private fun HourlyRow(hours: List<HourForecast>, cardColor: Color) {
    Text(
        "Por horas",
        color = Color(0xFF9FB2FF),
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        hours.forEach { h ->
            HourCard(h, cardColor)
            Spacer(Modifier.width(10.dp))
        }
    }
}

@Composable
private fun HourCard(h: HourForecast, cardColor: Color) {
    Column(
        modifier = Modifier
            .width(88.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(cardColor.copy(alpha = 0.55f))
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(h.hourLabel, color = Color(0xFFD9E2FF), fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        WeatherEmoji(h.icon, size = 32.dp, tint = Color.White)
        Spacer(Modifier.height(8.dp))
        Text("${h.tempC}°", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(2.dp))
        Text("${h.pop}%", color = Color(0xFF9EC4FF), fontSize = 11.sp)
    }
}

// -----------------------------
// PRONÓSTICO 7 DÍAS
// -----------------------------
@Composable
private fun DailyList(days: List<DayForecast>, cardColor: Color, accent: Color) {
    Text(
        "Próximos días",
        color = Color(0xFF9FB2FF),
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
    )

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
    ) {
        items(days) { d ->
            DayRow(d, cardColor, accent)
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DayRow(d: DayForecast, cardColor: Color, accent: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(cardColor.copy(alpha = 0.55f))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.width(90.dp)) {
            Text(d.dayLabel, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Air, contentDescription = null, tint = Color(0xFFB5F5D1), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("${d.windKmh} km/h", color = Color(0xFFBFD6FF), fontSize = 12.sp)
            }
        }

        WeatherEmoji(d.icon, size = 28.dp, tint = Color.White)
        Spacer(Modifier.width(10.dp))

        AssistChip(
            onClick = {},
            label = { Text("${d.pop}% lluvia", color = Color.White, fontSize = 12.sp) },
            leadingIcon = {
                Icon(Icons.Outlined.WaterDrop, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            },
            colors = AssistChipDefaults.assistChipColors(containerColor = accent.copy(alpha = 0.28f))
        )

        Spacer(Modifier.weight(1f))

        Text("${d.maxC}° / ${d.minC}°", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

// -----------------------------
// ICONOS CLIMA
// -----------------------------
@Composable
private fun WeatherEmoji(icon: WeatherIcon, size: Dp, tint: Color) {
    val iv = when (icon) {
        WeatherIcon.CLOUDY -> Icons.Outlined.WbCloudy
        WeatherIcon.RAIN   -> Icons.Outlined.Cloud
        WeatherIcon.PARTLY -> Icons.Outlined.CloudQueue
        WeatherIcon.STORM  -> Icons.Outlined.Bolt
    }
    Icon(iv, contentDescription = null, modifier = Modifier.size(size), tint = tint)
}

// -----------------------------
// FETCH + PARSE (OpenWeather)
// -----------------------------
private suspend fun fetchWeatherUI(cityQuery: String, apiKey: String): UIWeather =
    withContext(Dispatchers.IO) {
        fun request(url: String): JSONObject {
            Log.d("WeatherAPI", "Haciendo request a: $url")
            val req = Request.Builder().url(url).build()
            val res: Response = httpClient.newCall(req).execute()

            Log.d("WeatherAPI", "HTTP ${res.code} recibido para $url")

            if (!res.isSuccessful) {
                val body = res.body?.string().orEmpty()
                val msg = runCatching { JSONObject(body).optString("message") }.getOrDefault("")
                Log.e("WeatherAPI", "Error HTTP ${res.code} - Mensaje: $msg - Body: $body")
                throw IllegalStateException("HTTP ${res.code}: ${if (msg.isNotBlank()) msg else "Error de API"}")
            }

            val body = res.body?.string() ?: throw IllegalStateException("Respuesta vacía")
            Log.d("WeatherAPI", "Respuesta recibida (${body.length} chars) para $url")
            return JSONObject(body)
        }

        try {
            Log.d("WeatherUI", "Consultando clima para ciudad: $cityQuery")

            val currentUrl =
                "https://api.openweathermap.org/data/2.5/weather?q=$cityQuery&appid=$apiKey&units=metric&lang=es"
            val forecastUrl =
                "https://api.openweathermap.org/data/2.5/forecast?q=$cityQuery&appid=$apiKey&units=metric&lang=es"

            val currentJson = request(currentUrl)
            val forecastJson = request(forecastUrl)

            Log.d("WeatherUI", "Datos actuales obtenidos: $currentJson")
            Log.d("WeatherUI", "Datos de pronóstico obtenidos: ${forecastJson.optJSONArray("list")?.length()} entradas")

            val cityName = currentJson.optString("name", cityQuery)
            val main = currentJson.getJSONObject("main")
            val wind = currentJson.optJSONObject("wind") ?: JSONObject()
            val weather0 = currentJson.getJSONArray("weather").getJSONObject(0)
            val description = weather0.getString("description")
            val rainMm = currentJson.optJSONObject("rain")?.optDouble("1h", 0.0) ?: 0.0

            val tzSeconds = currentJson.optInt("timezone", 0)
            val zone = runCatching { ZoneOffset.ofTotalSeconds(tzSeconds) }.getOrDefault(ZoneOffset.UTC)

            val list = forecastJson.getJSONArray("list")

            // Próximas 12 entradas para la fila de horas
            val hourly = buildList {
                val limit = minOf(12, list.length())
                repeat(limit) { i ->
                    val obj = list.getJSONObject(i)
                    val ts = obj.getLong("dt")
                    val ldt = LocalDateTime.ofEpochSecond(ts, 0, zone)
                    val label = ldt.format(DateTimeFormatter.ofPattern("HH:mm"))
                    val t = obj.getJSONObject("main").getDouble("temp").roundToInt()
                    val pop = (obj.optDouble("pop", 0.0) * 100).roundToInt()
                    val icon = mapWeatherToIcon(
                        obj.getJSONArray("weather").getJSONObject(0).getInt("id"),
                        pop
                    )
                    add(HourForecast(label, t, icon, pop))
                }
            }
            Log.d("WeatherUI", "Pronóstico por horas generado: $hourly")

            // Agrupado por día
            val byDay = mutableMapOf<LocalDate, MutableList<JSONObject>>()
            for (i in 0 until list.length()) {
                val obj = list.getJSONObject(i)
                val ts = obj.getLong("dt")
                val date = LocalDateTime.ofEpochSecond(ts, 0, zone).toLocalDate()
                byDay.getOrPut(date) { mutableListOf() }.add(obj)
            }
            Log.d("WeatherUI", "Pronóstico agrupado por día: ${byDay.keys}")

            val today = LocalDateTime.ofEpochSecond(currentJson.getLong("dt"), 0, zone).toLocalDate()
            val daily = byDay.entries
                .sortedBy { it.key }
                .take(7)
                .map { (date, items) ->
                    val temps = items.map { it.getJSONObject("main").getDouble("temp") }
                    val max = temps.maxOrNull()?.roundToInt() ?: 0
                    val min = temps.minOrNull()?.roundToInt() ?: 0
                    val avgWind = items.mapNotNull { it.optJSONObject("wind")?.optDouble("speed") }
                        .ifEmpty { listOf(0.0) }.average() * 3.6
                    val avgPop = (items.map { it.optDouble("pop", 0.0) }.average() * 100).roundToInt()
                    val code = items.first().getJSONArray("weather").getJSONObject(0).getInt("id")
                    val icon = mapWeatherToIcon(code, avgPop)

                    val label = when (date) {
                        today -> "Hoy"
                        today.plusDays(1) -> "Mañana"
                        else -> date.dayOfWeek.name.lowercase().replaceFirstChar { it.titlecase() }.take(3)
                    }

                    DayForecast(label, min, max, icon, avgPop, avgWind.roundToInt())
                }
            Log.d("WeatherUI", "Pronóstico diario generado: $daily")

            val bg = when {
                description.contains("tormenta") -> Color(0xFF0F1320)
                description.contains("lluvia") -> Color(0xFF0E1A2D)
                description.contains("nube") -> Color(0xFF0D1B2A)
                else -> Color(0xFF102033)
            }

            val uiWeather = UIWeather(
                city = cityName,
                tempC = main.getDouble("temp").roundToInt(),
                feelsLike = main.getDouble("feels_like").roundToInt(),
                condition = description.replaceFirstChar { it.uppercase() },
                humidity = main.getInt("humidity"),
                rainMm = rainMm,
                windKmh = (wind.optDouble("speed", 0.0) * 3.6).roundToInt(),
                hourly = hourly,
                daily = daily,
                background = bg,
                surface = Color(0xFF1C2541),
                accent = Color(0xFF2BB1FF)
            )

            Log.d("WeatherUI", "UIWeather final: $uiWeather")
            uiWeather
        } catch (e: Exception) {
            Log.e("WeatherUI", "Error al procesar datos del clima: ${e.message}", e)
            throw e
        }
    }

// -----------------------------
// HELPERS
// -----------------------------
private fun mapWeatherToIcon(code: Int, pop: Int): WeatherIcon = when {
    code in 200..232 -> WeatherIcon.STORM
    code in 300..321 -> WeatherIcon.RAIN
    code in 500..531 -> WeatherIcon.RAIN
    code in 600..622 -> WeatherIcon.CLOUDY // nieve -> lo tratamos como nublado
    code in 801..804 -> if (pop >= 50) WeatherIcon.RAIN else WeatherIcon.CLOUDY
    else -> WeatherIcon.PARTLY
}

private fun String?.orElse(fallback: String) = if (this.isNullOrEmpty()) fallback else this
