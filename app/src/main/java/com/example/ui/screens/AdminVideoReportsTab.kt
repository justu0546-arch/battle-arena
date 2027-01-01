package com.example.ui.screens

import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.VideoReportRepository
import com.example.data.model.PlayerReport
import com.example.data.model.PlayerReportStatus
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.ArenaCyan
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalArenaColors
import java.io.File
import kotlinx.coroutines.delay

@Composable
fun AdminVideoReportsTab(
    reports: List<PlayerReport>,
    isBusy: Boolean,
    onDownloadVideo: suspend (android.content.Context, PlayerReport) -> Result<File>,
    onUpdateStatus: (String, PlayerReportStatus, String, () -> Unit) -> Unit,
    onDeleteReport: (String, () -> Unit) -> Unit,
    onPurgeExpired: (Boolean, (Int) -> Unit) -> Unit,
) {
    val context = LocalContext.current
    val isDark = LocalArenaColors.current.isDark
    var activeReportForPlayer by remember { mutableStateOf<PlayerReport?>(null) }
    var actionNoteTarget by remember { mutableStateOf<Pair<PlayerReport, PlayerReportStatus>?>(null) }
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    // Auto-purge 24h expired video reports when tab opens and every 15 minutes
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            onPurgeExpired(true) { purged ->
                if (purged > 0) VideoReportRepository.clearTempVideoCache(context)
            }
            delay(15L * 60L * 1000L)
        }
    }

    // Free temp cached video files when leaving tab
    DisposableEffect(Unit) {
        onDispose { VideoReportRepository.clearTempVideoCache(context) }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isDark) Color(0xFF0E1D33) else Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, ArenaRed.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ArenaGold, modifier = Modifier.size(18.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "সক্রিয় ভিডিও রিপোর্ট: ${reports.size}টি",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "২৪ ঘণ্টা পর অটো-ডিলিট · ক্লিক করলে তবেই ভিডিও লোড হবে",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = { onPurgeExpired(false) { VideoReportRepository.clearTempVideoCache(context) } },
                    enabled = !isBusy,
                    modifier = Modifier.testTag("admin_purge_expired_reports"),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "পুরোনো রিপোর্ট পরিষ্কার করুন", tint = ArenaCyan)
                }
            }
        }

        if (reports.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(28.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    icon = Icons.Rounded.Flag,
                    title = "কোনো ভিডিও রিপোর্ট নেই",
                    subtitle = "প্লেয়াররা ১৫ সেকেন্ডের অভিযোগ ভিডিও জমা দিলে সেটি এখানে চলে আসবে।",
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items = reports, key = { it.id }) { rep ->
                    val statusColor = when (rep.parsedStatus) {
                        PlayerReportStatus.OPEN -> ArenaGold
                        PlayerReportStatus.REVIEWED -> ArenaCyan
                        PlayerReportStatus.ACTION_TAKEN -> ArenaGreen
                        PlayerReportStatus.DISMISSED -> ArenaRed
                    }
                    val remainingHrs = (((rep.expiresAtMillis - nowMillis).coerceAtLeast(0L)) / 3_600_000L)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isDark) Color(0xFF0D1E3A) else Color.White,
                        border = BorderStroke(
                            1.15.dp,
                            Brush.linearGradient(listOf(statusColor.copy(alpha = 0.7f), ArenaRed.copy(alpha = 0.35f))),
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("admin_report_card_${rep.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ReportThumbMini(rep.thumbnailBase64, size = 68.dp)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "অভিযুক্ত: ${rep.reportedTag}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = ArenaRed,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = statusColor.copy(alpha = 0.16f),
                                            border = BorderStroke(0.75.dp, statusColor.copy(alpha = 0.6f)),
                                        ) {
                                            Text(
                                                text = rep.parsedStatus.labelBn,
                                                color = statusColor,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = "রিপোর্টার: ${rep.reporterTag}${if (rep.matchOrDealCode.isNotBlank()) " · #${rep.matchOrDealCode}" else ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ArenaCyan,
                                    )
                                    val sec = String.format("%.1f", rep.durationMs / 1000f)
                                    val mb = String.format("%.2f", rep.fileSizeBytes / (1024f * 1024f))
                                    Text(
                                        text = "${rep.reasonCategory} · ${sec}s · ${mb}MB · বাকি ${remainingHrs}ঘণ্টা",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            if (rep.description.isNotBlank()) {
                                Text(
                                    text = rep.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            if (rep.adminNote.isNotBlank()) {
                                Text(
                                    text = "নোট: ${rep.adminNote}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArenaGreen,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = { activeReportForPlayer = rep },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ArenaCyan, contentColor = Color(0xFF041224)),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("admin_play_report_${rep.id}"),
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("ভিডিও দেখুন", fontWeight = FontWeight.ExtraBold)
                                }
                                OutlinedButton(
                                    onClick = { actionNoteTarget = rep to PlayerReportStatus.ACTION_TAKEN },
                                    enabled = !isBusy,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ArenaGreen),
                                    modifier = Modifier.height(48.dp),
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ArenaGreen, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("অ্যাকশন", color = ArenaGreen, fontWeight = FontWeight.Bold)
                                }
                                IconButton(
                                    onClick = { onDeleteReport(rep.id) {} },
                                    enabled = !isBusy,
                                    modifier = Modifier.testTag("admin_delete_report_${rep.id}"),
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "মুছে ফেলুন", tint = ArenaRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activeReportForPlayer?.let { report ->
        AdminReportVideoPlayerDialog(
            report = report,
            onDownloadVideo = onDownloadVideo,
            onMarkReviewed = {
                onUpdateStatus(report.id, PlayerReportStatus.REVIEWED, "ভিডিও দেখা হয়েছে") {}
            },
            onDismiss = {
                VideoReportRepository.clearTempVideoCache(context)
                activeReportForPlayer = null
            },
        )
    }

    actionNoteTarget?.let { (rep, targetStatus) ->
        var note by remember { mutableStateOf(rep.adminNote.ifBlank { "ভিডিও যাচাই করে ব্যবস্থা নেওয়া হয়েছে" }) }
        Dialog(onDismissRequest = { actionNoteTarget = null }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isDark) Color(0xFF0A1730) else Color.White,
                border = BorderStroke(1.2.dp, ArenaGreen),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "অ্যাকশন নোট (${rep.reportedTag})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ArenaGreen,
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it.take(240) },
                        label = { Text("মন্তব্য / অ্যাকশন") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                onUpdateStatus(rep.id, PlayerReportStatus.DISMISSED, note) { actionNoteTarget = null }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ArenaRed),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) { Text("বাতিল", color = ArenaRed) }
                        Button(
                            onClick = {
                                onUpdateStatus(rep.id, targetStatus, note) { actionNoteTarget = null }
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ArenaGreen, contentColor = Color(0xFF04120A)),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) { Text("সেভ করুন", fontWeight = FontWeight.ExtraBold) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminReportVideoPlayerDialog(
    report: PlayerReport,
    onDownloadVideo: suspend (android.content.Context, PlayerReport) -> Result<File>,
    onMarkReviewed: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var videoFile by remember { mutableStateOf<File?>(null) }
    var loadError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(report.id) {
        onDownloadVideo(context, report)
            .onSuccess { f ->
                videoFile = f
                if (report.parsedStatus == PlayerReportStatus.OPEN) onMarkReviewed()
            }
            .onFailure { e ->
                loadError = e.message ?: "ভিডিও লোড করা যায়নি।"
            }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF050E1E),
            border = BorderStroke(1.3.dp, ArenaCyan),
            modifier = Modifier.fillMaxWidth().padding(14.dp),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "অভিযুক্ত: ${report.reportedTag}",
                            color = ArenaRed,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        )
                        Text(
                            text = "${report.reasonCategory} · রিপোর্টার: ${report.reporterTag}",
                            color = ArenaCyan,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "বন্ধ করুন", tint = Color.White)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .background(Color.Black, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        loadError != null -> {
                            Text(loadError!!, color = ArenaRed, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(16.dp))
                        }
                        videoFile == null -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(color = ArenaCyan)
                                Text("ভিডিও লোড হচ্ছে...", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        else -> {
                            val readyFile = videoFile!!
                            AndroidView(
                                factory = { ctx ->
                                    VideoView(ctx).apply {
                                        val mc = MediaController(ctx)
                                        mc.setAnchorView(this)
                                        setMediaController(mc)
                                        setVideoPath(readyFile.absolutePath)
                                        setOnPreparedListener { mp ->
                                            mp.isLooping = true
                                            start()
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }
    }
}
