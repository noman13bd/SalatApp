package com.salat.app.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salat.app.data.model.PrayerTime
import com.salat.app.data.model.SalatData
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.*

// Islamic color palette
private val IslamicGreenDark = Color(0xFF0D2818)
private val IslamicGreen = Color(0xFF1B5E20)
private val IslamicGreenLight = Color(0xFF2E7D32)
private val GoldDark = Color(0xFFB8860B)
private val Gold = Color(0xFFDAA520)
private val GoldLight = Color(0xFFFFD700)
private val CreamWhite = Color(0xFFFFFDE7)
private val CardBg = Color(0xFF1A3A25)
private val DividerColor = Color(0xFF2D5A35)

// Prayer icon mapping
private fun prayerIcon(name: String): String = when {
    name.contains("Fajr", true) || name.contains("Fajar", true) -> "🌙"
    name.contains("Sunrise", true) || name.contains("Sun Rise", true) -> "🌅"
    name.contains("Dhuhr", true) || name.contains("Duhr", true) -> "☀️"
    name.contains("Asr", true) || name.contains("Asar", true) -> "🌤️"
    name.contains("Maghrib", true) || name.contains("Sunset", true) || name.contains("Sun Set", true) -> "🌇"
    name.contains("Isha", true) || name.contains("Esha", true) -> "🌙"
    else -> "🕌"
}

@Composable
fun SalatScreen(viewModel: SalatViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(IslamicGreenDark, Color(0xFF0A1F10), IslamicGreenDark)
                )
            )
    ) {
        // Decorative geometric background
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawIslamicPattern()
        }

        when (val state = uiState) {
            is SalatUiState.Loading -> LoadingView()
            is SalatUiState.Error -> ErrorView(state.message) { viewModel.load(true) }
            is SalatUiState.Success -> SalatContent(state.data) { viewModel.load(true) }
        }
    }
}

@Composable
private fun LoadingView() {
    val infiniteTransition = rememberInfiniteTransition(label = "loading")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing)),
        label = "rotation"
    )
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .rotate(rotation)
                .border(3.dp, Gold, CircleShape)
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("☪", fontSize = 36.sp)
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Loading Prayer Times...",
            color = CreamWhite,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🕌", fontSize = 64.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            "Could not load prayer times",
            color = Gold,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            message,
            color = CreamWhite.copy(alpha = 0.7f),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = Gold),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Retry", color = IslamicGreenDark, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SalatContent(data: SalatData, onRefresh: () -> Unit) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))

        // Header: Arabic calligraphy-style title
        IslamicHeader()

        Spacer(Modifier.height(16.dp))

        // Location & Date Card
        LocationDateCard(data)

        Spacer(Modifier.height(24.dp))

        // Prayer times table
        if (data.prayers.isNotEmpty()) {
            PrayerTimesCard(data.prayers)
        } else {
            NoDataView(onRefresh)
        }

        Spacer(Modifier.height(16.dp))

        // Cache info + refresh
        CacheInfoRow(data, onRefresh)

        Spacer(Modifier.height(32.dp))

        // Footer
        Text(
            "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيم",
            color = Gold.copy(alpha = 0.6f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun IslamicHeader() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Crescent + Star
        Text("☪", fontSize = 56.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            "مَوَاقِيتُ الصَّلَاة",
            color = Gold,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "SALAT TIMES",
            color = CreamWhite,
            fontSize = 13.sp,
            letterSpacing = 4.sp,
            fontWeight = FontWeight.Light
        )
        Spacer(Modifier.height(8.dp))
        // Gold divider with ornament
        OrnamentalDivider()
    }
}

@Composable
private fun OrnamentalDivider() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 32.dp)
    ) {
        Box(Modifier.weight(1f).height(1.dp).background(
            Brush.horizontalGradient(listOf(Color.Transparent, Gold))
        ))
        Text("  ✦  ", color = Gold, fontSize = 12.sp)
        Box(Modifier.weight(1f).height(1.dp).background(
            Brush.horizontalGradient(listOf(Gold, Color.Transparent))
        ))
    }
}

@Composable
private fun LocationDateCard(data: SalatData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text("📍", fontSize = 16.sp)
                Spacer(Modifier.width(6.dp))
                Text(
                    data.location.ifBlank { "Dhaka, Bangladesh" },
                    color = CreamWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
            if (data.date.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    data.date,
                    color = Gold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            } else {
                Spacer(Modifier.height(4.dp))
                Text(
                    SimpleDateFormat("EEE, dd MMM yyyy", Locale.ENGLISH)
                        .format(Date(data.fetchedAt)),
                    color = Gold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun PrayerTimesCard(prayers: List<PrayerTime>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(4.dp)) {
            // Table header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(IslamicGreen, IslamicGreenLight)),
                        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Prayer",
                    color = GoldLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.weight(1.5f)
                )
                Text(
                    "Time",
                    color = GoldLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Text(
                    "Precise",
                    color = GoldLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.weight(1.2f),
                    textAlign = TextAlign.End
                )
            }

            prayers.forEachIndexed { index, prayer ->
                PrayerRow(prayer = prayer, isHighlighted = isCurrentPrayer(prayer, prayers))
                if (index < prayers.size - 1) {
                    HorizontalDivider(
                        color = DividerColor,
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PrayerRow(prayer: PrayerTime, isHighlighted: Boolean) {
    val bgColor = if (isHighlighted)
        Color(0xFF1E4A28)
    else
        Color.Transparent

    val borderStart = if (isHighlighted) 3.dp else 0.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Prayer name with icon
        Row(
            modifier = Modifier.weight(1.5f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isHighlighted) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(32.dp)
                        .background(Gold, RoundedCornerShape(2.dp))
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = prayerIcon(prayer.name),
                fontSize = 18.sp
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = prayer.name,
                    color = if (isHighlighted) GoldLight else CreamWhite,
                    fontSize = 14.sp,
                    fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium
                )
                if (isHighlighted) {
                    Text(
                        "Current",
                        color = Gold.copy(alpha = 0.8f),
                        fontSize = 10.sp
                    )
                }
            }
        }

        // Rounded time
        Text(
            text = prayer.rounded.ifBlank { "-" },
            color = if (isHighlighted) GoldLight else CreamWhite.copy(alpha = 0.9f),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center
        )

        // Calculated precise time
        Text(
            text = prayer.calculated.ifBlank { prayer.rounded },
            color = CreamWhite.copy(alpha = 0.55f),
            fontSize = 11.sp,
            modifier = Modifier.weight(1.2f),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun NoDataView(onRefresh: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🕌", fontSize = 48.sp)
            Spacer(Modifier.height(12.dp))
            Text(
                "No prayer data available",
                color = CreamWhite,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onRefresh,
                colors = ButtonDefaults.buttonColors(containerColor = Gold),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Refresh", color = IslamicGreenDark, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CacheInfoRow(data: SalatData, onRefresh: () -> Unit) {
    val minutesAgo = ((System.currentTimeMillis() - data.fetchedAt) / 60000).toInt()
    val expiresInMinutes = (6 * 60) - minutesAgo
    val timeLabel = when {
        minutesAgo < 1 -> "Just now"
        minutesAgo < 60 -> "$minutesAgo min ago"
        else -> "${minutesAgo / 60}h ${minutesAgo % 60}m ago"
    }
    val expiresLabel = if (expiresInMinutes > 0) "Expires in ${expiresInMinutes}m" else "Cache expired"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                "Updated: $timeLabel",
                color = CreamWhite.copy(alpha = 0.5f),
                fontSize = 11.sp
            )
            Text(
                expiresLabel,
                color = if (expiresInMinutes > 0) Gold.copy(alpha = 0.6f) else Color(0xFFEF5350).copy(alpha = 0.8f),
                fontSize = 11.sp
            )
        }
        TextButton(onClick = onRefresh) {
            Text("↻ Refresh", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// Determine which prayer is current based on current time
private fun isCurrentPrayer(prayer: PrayerTime, allPrayers: List<PrayerTime>): Boolean {
    val now = Calendar.getInstance()
    val currentMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

    fun parseMinutes(timeStr: String): Int? {
        val clean = timeStr.replace(Regex("\\s*(am|pm)\\s*", RegexOption.IGNORE_CASE), "")
            .trim()
        val parts = clean.split(":")
        if (parts.size < 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val ispm = timeStr.contains("pm", ignoreCase = true) && h != 12
        val isam = timeStr.contains("am", ignoreCase = true) && h == 12
        val hour24 = when {
            ispm -> h + 12
            isam -> 0
            else -> h
        }
        return hour24 * 60 + m
    }

    val index = allPrayers.indexOf(prayer)
    val thisTime = parseMinutes(prayer.rounded) ?: return false
    val nextTime = allPrayers.getOrNull(index + 1)?.let { parseMinutes(it.rounded) }

    return if (nextTime != null) {
        currentMinutes in thisTime until nextTime
    } else {
        currentMinutes >= thisTime
    }
}

// Draw subtle Islamic geometric pattern in background
private fun DrawScope.drawIslamicPattern() {
    val patternColor = Color(0xFF1B5E20).copy(alpha = 0.15f)
    val step = 80f

    var y = 0f
    while (y < size.height) {
        var x = 0f
        while (x < size.width) {
            drawStar8Point(Offset(x, y), 20f, patternColor)
            x += step
        }
        y += step
    }
}

private fun DrawScope.drawStar8Point(center: Offset, radius: Float, color: Color) {
    val path = Path()
    val innerRadius = radius * 0.4f
    val points = 8
    for (i in 0 until points * 2) {
        val angle = (i * Math.PI / points - Math.PI / 2).toFloat()
        val r = if (i % 2 == 0) radius else innerRadius
        val x = center.x + r * cos(angle)
        val y = center.y + r * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}
