package com.musicbox.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.musicbox.app.net.DlStatus
import com.musicbox.app.net.Downloads
import kotlinx.coroutines.delay

private val Neon = Color(0xFF39FF14)
private val Fill = Color(0xFF148F00)   // темніший зелений, щоб білий текст читався

/** Зелений острівок: назва завантаження, заповнюється зліва направо; в кінці — «✓ Ok». */
@Composable
fun DownloadIsland() {
    val items by Downloads.items.collectAsState()
    val active = items.firstOrNull { it.status == DlStatus.DOWNLOADING }
        ?: items.firstOrNull { it.status == DlStatus.FETCHING || it.status == DlStatus.WAITING }
    var key by remember { mutableStateOf<Long?>(null) }
    var done by remember { mutableStateOf(false) }
    val tracked = items.firstOrNull { it.key == key }
    LaunchedEffect(active?.key, tracked?.status) {
        if (tracked?.status == DlStatus.DONE) {
            done = true
            delay(1600)
            done = false
        }
        key = active?.key
    }
    val item = if (done) tracked else active
    val part by animateFloatAsState(if (done) 1f else (item?.percent ?: 0) / 100f, label = "fill")
    val edge by animateFloatAsState(if (done) 0f else 1f, label = "edge")
    if (item == null) return
    val shape = RoundedCornerShape(16.dp)
    Box(
        Modifier.widthIn(max = islandWidth()).fillMaxWidth().height(32.dp).clip(shape)
            .background(CIslandBg).border(1.5.dp, Neon.copy(alpha = edge), shape),
    ) {
        Box(Modifier.fillMaxWidth(part.coerceIn(0f, 1f)).fillMaxHeight().background(Fill))
        AnimatedVisibility(!done, Modifier.align(Alignment.Center), enter = fadeIn(), exit = fadeOut()) {
            Text(
                item.title, Modifier.padding(horizontal = 12.dp), color = Color.White, fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        AnimatedVisibility(done, Modifier.align(Alignment.Center), enter = scaleIn() + fadeIn(), exit = fadeOut()) {
            Text("✓ Ok", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}
