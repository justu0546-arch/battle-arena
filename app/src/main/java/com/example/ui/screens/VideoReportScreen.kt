package com.example.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PreparedVideoReport
import com.example.data.model.PlayerReport
import com.example.data.model.PlayerReportStatus
import com.example.ui.components.arenaCyberBackdrop
import com.example.ui.theme.ArenaCyan
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalArenaColors
import kotlinx.coroutines.launch

private val REPORT_REASONS = listOf(
    "হ্যাক / চিটিং",
    "স্ক্রিন গ্লিচ / প্যানেল",
    "টিমিং / ফাউল",
    "ম্যাচে না আসা (নো-শো)",
    "অন্যান্য",
)

@Composable
fun VideoReportScreen(
    playerTag: String,
    myReports: List<PlayerReport>,
    isBusy: Boolean,
    initialMatchOrDealCode: String = "",
    onBack: () -> Unit,
    onInspectVideo: suspend (android.content.Context, android.net.Uri) -> Result<PreparedVideoReport>,
    onSubmitReport: (
        context: android.content.Context,
        prepared: PreparedVideoReport,
        reportedTag: String,
        matchOrDealCode: String,
        reasonCategory: String,
        description: String,
        onProgress: (Float) -> Unit,
        onDone: () -> Unit,
    ) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val arenaColors = LocalArenaColors.current
    val isDark = arenaColors.isDark

    var reportedTag by remember { mutableStateOf("") }
    var matchCode by remember(initialMatchOrDealCode) { mutableStateOf(initialMatchOrDealCode) }
    var selectedReason by remember { mutableStateOf(REPORT_REASONS.first()) }
    var description by remember { mutableStateOf("") }
    var preparedVideo by remember { mutableStateOf<PreparedVideoReport?>(null) }
    var videoError by remember { mutableStateOf<String?>(null) }
    var isInspecting by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableFloatStateOf(0f) }

    // Zero-permission Android Photo Picker (Google Play Policy compliant — video only)
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            isInspecting = true
            videoError = null
            scope.launch {
                onInspectVideo(context, uri)
                    .onSuccess { prep ->
                        preparedVideo = prep
                        videoError = null
                    }
                    .onFailure { err ->
                        preparedVideo = null
                        videoError = err.message ?: "ভিডিও যাচাই করা যায়নি।"
                    }
                isInspecting = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(isDark)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
    ) {
        // Futuristic Header
        Surface(
            shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
            color = if (isDark) Color(0xE007142B) else Color.White,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.horizontalGradient(listOf(ArenaRed.copy(alpha = 0.7f), ArenaGold.copy(alpha = 0.6f))),
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("video_report_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "ফিরে যান",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ArenaRed.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, ArenaRed.copy(alpha = 0.55f)),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Flag, contentDescription = null, tint = ArenaRed, modifier = Modifier.size(22.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ভিডিও রিপোর্ট সেন্টার",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "সর্বোচ্চ ১৫ সেকেন্ড · ২০ MB পর্যন্ত (বড় ভিডিও অটো-কাট)",
                        style = MaterialTheme.typography.labelSmall,
                        color = ArenaGold,
                    )
                }
            }
        }

        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ArenaCyan,
            focusedLabelColor = ArenaCyan,
            unfocusedBorderColor = arenaColors.cardBorder,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            cursorColor = ArenaCyan,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Policy Info Card
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ArenaCyan.copy(alpha = if (isDark) 0.10f else 0.08f),
                    border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ArenaCyan, modifier = Modifier.size(20.dp))
                        Text(
                            text = "অভিযোগের ভিডিওটি সর্বোচ্চ ১৫ সেকেন্ড ও ২০ MB হতে পারবে। ১৫ সেকেন্ডের বেশি হলে অটো-কাট হয়ে প্রথম ১৫ সেকেন্ড নেওয়া হবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Submission Form Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isDark) Color(0xD90A1934) else Color.White,
                    border = BorderStroke(1.dp, arenaColors.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "নতুন প্লেয়ার রিপোর্ট",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = ArenaGold,
                        )

                        OutlinedTextField(
                            value = reportedTag,
                            onValueChange = { reportedTag = it.take(40) },
                            label = { Text("যার বিরুদ্ধে রিপোর্ট (প্লেয়ারের নাম / ইন-গেম নেম)") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("report_player_name_input"),
                        )

                        OutlinedTextField(
                            value = matchCode,
                            onValueChange = { matchCode = it.take(32) },
                            label = { Text("ম্যাচ কোড বা ডিল কোড (ঐচ্ছিক, যেমন MD-1234)") },
                            singleLine = true,
                            colors = fieldColors,
                            textStyle = LocalTextStyle.current.copy(fontFamily = JetBrainsMonoFamily),
                            modifier = Modifier.fillMaxWidth().testTag("report_match_code_input"),
                        )

                        Text(
                            text = "রিপোর্টের কারণ",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            REPORT_REASONS.forEach { reason ->
                                val active = selectedReason == reason
                                Surface(
                                    onClick = { selectedReason = reason },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) ArenaRed else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, if (active) ArenaRed else arenaColors.cardBorder),
                                    modifier = Modifier.height(48.dp),
                                ) {
                                    Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                                        Text(
                                            text = reason,
                                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        )
                                    }
                                }
                            }
                        }

                        // Video Picker Box (Zero Permission)
                        Surface(
                            onClick = {
                                if (!isBusy && !isInspecting) {
                                    videoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
                                    )
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isDark) Color(0xFF061326) else Color(0xFFF1F5F9),
                            border = BorderStroke(
                                1.2.dp,
                                when {
                                    videoError != null -> ArenaRed
                                    preparedVideo != null -> ArenaGreen
                                    else -> ArenaCyan.copy(alpha = 0.6f)
                                },
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("report_pick_video_button"),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                when {
                                    isInspecting -> {
                                        CircularProgressIndicator(color = ArenaCyan, modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
                                        Text("ভিডিও যাচাই ও ১৫ সেকেন্ডে প্রসেস করা হচ্ছে...", style = MaterialTheme.typography.bodySmall, color = ArenaCyan)
                                    }
                                    preparedVideo != null -> {
                                        val prep = preparedVideo!!
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            if (prep.thumbnailBitmap != null) {
                                                Image(
                                                    bitmap = prep.thumbnailBitmap.asImageBitmap(),
                                                    contentDescription = "ভিডিও থাম্বনেইল",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)),
                                                )
                                            } else {
                                                Icon(Icons.Rounded.Videocam, contentDescription = null, tint = ArenaGreen, modifier = Modifier.size(36.dp))
                                            }
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ArenaGreen, modifier = Modifier.size(16.dp))
                                                    Text("ভিডিও প্রস্তুত!", color = ArenaGreen, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                                }
                                                val sec = String.format("%.1f", prep.durationMs / 1000f)
                                                val mb = String.format("%.2f", prep.fileSizeBytes / (1024f * 1024f))
                                                Text(
                                                    text = "সময়: ${sec} সেকেন্ড · সাইজ: ${mb} MB",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                if (prep.wasAutoTrimmed) {
                                                    val origSec = String.format("%.1f", prep.originalDurationMs / 1000f)
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = ArenaGold.copy(alpha = 0.16f),
                                                        border = BorderStroke(0.75.dp, ArenaGold.copy(alpha = 0.55f)),
                                                    ) {
                                                        Text(
                                                            text = "অটো-কাট ১৫ সেকেন্ড (মূল ভিডিও: ${origSec}s)",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                                            color = ArenaGold,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                        )
                                                    }
                                                }
                                            }
                                            IconButton(onClick = { preparedVideo = null }) {
                                                Icon(Icons.Rounded.Close, contentDescription = "সরান", tint = ArenaRed)
                                            }
                                        }
                                    }
                                    else -> {
                                        Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = ArenaCyan, modifier = Modifier.size(32.dp))
                                        Text(
                                            text = "ভিডিও বেছে নিন (সর্বোচ্চ ১৫ সেকেন্ড · ২০ MB)",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = ArenaCyan,
                                        )
                                        Text(
                                            text = "MP4 ক্লিপ · ১৫ সেকেন্ডের বেশি হলে অটো-কাট হবে",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        if (!videoError.isNullOrBlank()) {
                            Text(
                                text = videoError!!,
                                color = ArenaRed,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            )
                        }

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it.take(400) },
                            label = { Text("সংক্ষিপ্ত বিবরণ (ঐচ্ছিক)") },
                            minLines = 2,
                            maxLines = 4,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("report_description_input"),
                        )

                        if (isBusy && uploadProgress > 0f) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                LinearProgressIndicator(
                                    progress = { uploadProgress.coerceIn(0f, 1f) },
                                    color = ArenaCyan,
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                )
                                Text(
                                    text = "আপলোড হচ্ছে... ${(uploadProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = ArenaCyan,
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val prep = preparedVideo ?: return@Button
                                uploadProgress = 0.05f
                                onSubmitReport(
                                    context,
                                    prep,
                                    reportedTag,
                                    matchCode,
                                    selectedReason,
                                    description,
                                    { p -> uploadProgress = p },
                                    {
                                        reportedTag = ""
                                        matchCode = ""
                                        description = ""
                                        preparedVideo = null
                                        uploadProgress = 0f
                                    },
                                )
                            },
                            enabled = !isBusy && !isInspecting && preparedVideo != null && reportedTag.isNotBlank(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ArenaRed, contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("report_submit_button"),
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                            }
                            Text("রিপোর্ট জমা দিন", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            // My Recent Reports
            if (myReports.isNotEmpty()) {
                item {
                    Text(
                        text = "আমার জমা দেওয়া রিপোর্ট (${myReports.size})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                items(items = myReports, key = { it.id }) { rep ->
                    val statusColor = when (rep.parsedStatus) {
                        PlayerReportStatus.OPEN -> ArenaGold
                        PlayerReportStatus.REVIEWED -> ArenaCyan
                        PlayerReportStatus.ACTION_TAKEN -> ArenaGreen
                        PlayerReportStatus.DISMISSED -> ArenaRed
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) Color(0xFF0A1934) else Color.White,
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ReportThumbMini(rep.thumbnailBase64, size = 48.dp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = rep.reportedTag,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${rep.reasonCategory} · ${String.format("%.1f", rep.durationMs / 1000f)}s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (rep.adminNote.isNotBlank()) {
                                    Text(
                                        text = "অ্যাডমিন: ${rep.adminNote}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusColor,
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = statusColor.copy(alpha = 0.16f),
                                border = BorderStroke(0.75.dp, statusColor.copy(alpha = 0.55f)),
                            ) {
                                Text(
                                    text = rep.parsedStatus.labelBn,
                                    color = statusColor,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportThumbMini(thumbnailBase64: String, size: androidx.compose.ui.unit.Dp) {
    val bmp = remember(thumbnailBase64) {
        if (thumbnailBase64.isBlank()) null
        else runCatching {
            val clean = thumbnailBase64.substringAfter("base64,", thumbnailBase64)
            val bytes = Base64.decode(clean, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull()
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0A1628)),
        contentAlignment = Alignment.Center,
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "রিপোর্ট ভিডিও থাম্বনেইল",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(Icons.Rounded.Videocam, contentDescription = null, tint = ArenaCyan, modifier = Modifier.size(22.dp))
        }
    }
}
