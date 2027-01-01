package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ArenaCatalog
import com.example.data.LocalArenaLanguage
import com.example.data.MatchResultCalculator
import com.example.data.arenaStr
import com.example.data.model.MatchParticipant
import com.example.data.model.MatchRegistration
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.data.model.UserProfile
import com.example.ui.components.FuturisticMatchTimerBoard
import com.example.ui.components.LiveMatchCountdownPill
import com.example.ui.components.LivePulseDot
import com.example.ui.components.MatchWinnersLeaderboardCard
import com.example.ui.components.ProofUploadReminderBanner
import com.example.ui.components.SlotKickWarningBanner
import com.example.ui.components.arenaCyberBackdrop
import com.example.ui.theme.ArenaCyan
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalArenaColors
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatchDetailScreen(
    tournament: Tournament?,
    participants: List<MatchParticipant>,
    matchProofs: List<com.example.data.model.MatchProof> = emptyList(),
    registrations: List<MatchRegistration>,
    profile: UserProfile?,
    isBusy: Boolean,
    isAdmin: Boolean,
    matchGuideVideoUrl: String = "",
    onOpenVideoUrl: (String) -> Unit = {},
    onSubmitProof: (String, String, String, String, Long, String, String, () -> Unit) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onBack: () -> Unit,
    onWalletClick: () -> Unit,
    onCopyToast: (String) -> Unit,
    onJoinMatch: (Tournament, Int, List<String>, String, () -> Unit) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val lang = LocalArenaLanguage.current
    val clipboard = LocalClipboardManager.current

    var showProofDialog by remember { mutableStateOf(false) }

    if (tournament == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(arenaStr("ম্যাচটি আর সক্রিয় নেই", "Match is no longer active"), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange)) {
                Text(arenaStr("ম্যাচ তালিকায় ফিরুন", "Back to Matches"))
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = তথ্য ও নিয়মাবলী, 1 = অংশগ্রহণকারী
    var rulesExpanded by remember { mutableStateOf(true) }
    var showPrizeDialog by remember { mutableStateOf(false) }
    var showGuideDialog by remember { mutableStateOf(false) }
    var showJoinDialog by remember { mutableStateOf(false) }

    val myRegistration = remember(registrations, tournament.matchCode, tournament.id) {
        registrations.firstOrNull { it.matchId == tournament.matchCode || it.matchId == tournament.id }
    }
    val alreadyJoined = myRegistration != null
    val hasRoomAccess = alreadyJoined
    val isCompleted = tournament.parsedStatus == TournamentStatus.COMPLETED
    val hasRosterOrResultAccess = hasRoomAccess || isCompleted
    val isEf = ArenaCatalog.isEFootballMode(tournament.modeId)
    val isBrMode = ArenaCatalog.isBrMode(tournament.modeId)
    val displayJoinedCount = maxOf(tournament.joinedCount, participants.size.toLong()).coerceAtMost(tournament.maxSlots)
    val remainingSpots = (tournament.maxSlots - displayJoinedCount).coerceAtLeast(0L)
    val sortedParticipants = remember(participants, isCompleted) {
        if (isCompleted) MatchResultCalculator.sortParticipantsForScoreboard(participants)
        else participants.sortedBy { it.slotNumber }
    }
    val leaderboardRows = remember(participants, isCompleted) {
        if (isCompleted) MatchResultCalculator.buildLeaderboardRows(participants)
        else emptyList()
    }
    val rules = remember(tournament.id, tournament.modeId, tournament.maxSlots) { ArenaCatalog.rulesForTournament(tournament) }
    val formattedSchedule = remember(tournament.startAtMillis, tournament.scheduleLabel, lang) {
        ArenaCatalog.formatMatchDateTime(tournament.startAtMillis, tournament.scheduleLabel, lang)
    }

    val isDark = arenaColors.isDark
    val cardSurface = if (isDark) Color(0xFF121A2B) else MaterialTheme.colorScheme.surface
    val cardBorder = if (isDark) Color(0xFF222E46) else arenaColors.cardBorder
    val primaryInk = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface
    val secondaryInk = if (isDark) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(isDark = isDark),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = if (isDark) Color(0xFF161F33) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier.size(48.dp).testTag("match_detail_back"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = arenaStr("পিছনে যান", "Go back"),
                            tint = primaryInk,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Text(
                    text = if (isCompleted) "MATCH RESULTS" else "MATCH DETAILS",
                    style = MaterialTheme.typography.titleLarge,
                    color = primaryInk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.size(48.dp))
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header Summary (Title + #Code + Timestamp + Colored Tags)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Text(
                                text = tournament.title,
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 26.sp),
                                color = primaryInk,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(10.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFF5500),
                            ) {
                                Text(
                                    text = "# ${tournament.matchCode}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = secondaryInk, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = formattedSchedule,
                                color = secondaryInk,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }

                        if (!isCompleted) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                DetailTagChip(
                                    Icons.Rounded.LocationOn,
                                    tournament.mapName,
                                    if (isDark) Color(0xFF0A2E20) else Color(0xFFD1FAE5),
                                    if (isDark) Color(0xFF22C55E) else Color(0xFF047857),
                                    if (isDark) Color(0xFF166534) else Color(0xFF10B981),
                                )
                                DetailTagChip(
                                    Icons.Rounded.Layers,
                                    tournament.matchType,
                                    if (isDark) Color(0xFF152042) else Color(0xFFDBEAFE),
                                    if (isDark) Color(0xFF818CF8) else Color(0xFF1D4ED8),
                                    if (isDark) Color(0xFF3730A3) else Color(0xFF60A5FA),
                                )
                                DetailTagChip(
                                    Icons.Rounded.Android,
                                    tournament.platform,
                                    if (isDark) Color(0xFF1E2433) else Color(0xFFF1F5F9),
                                    if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155),
                                    if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1),
                                )
                                DetailTagChip(
                                    Icons.Rounded.SportsEsports,
                                    if (isEf) "E FOOTBALL" else "FREE FIRE MATCHES",
                                    if (isDark) Color(0xFF2F1810) else Color(0xFFFFEDD5),
                                    ArenaOrange,
                                    if (isDark) Color(0xFF9A3412) else Color(0xFFFDBA74),
                                )
                                DetailTagChip(
                                    Icons.Rounded.EmojiEvents,
                                    if (tournament.entryFee == 0L) arenaStr("ফ্রি ম্যাচ", "Free Match") else arenaStr("পেইড ম্যাচ", "Paid Match"),
                                    if (isDark) Color(0xFF261439) else Color(0xFFF3E8FF),
                                    if (isDark) Color(0xFFC084FC) else Color(0xFF7E22CE),
                                    if (isDark) Color(0xFF6B21A8) else Color(0xFFC084FC),
                                )
                            }
                        }
                    }
                }

                // Segmented Tab Switcher (only for upcoming/live matches; completed matches show pure results only)
                if (!isCompleted) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = cardSurface,
                            border = BorderStroke(1.dp, cardBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(modifier = Modifier.padding(5.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                DetailTabButton(
                                    selected = selectedTab == 0,
                                    icon = Icons.Rounded.SportsEsports,
                                    label = arenaStr("তথ্য ও নিয়মাবলী", "Info & Rules"),
                                    unselectedColor = secondaryInk,
                                    onClick = { selectedTab = 0 },
                                    modifier = Modifier.weight(1f).testTag("detail_tab_info"),
                                )
                                DetailTabButton(
                                    selected = selectedTab == 1,
                                    icon = Icons.Rounded.Groups,
                                    label = arenaStr("অংশগ্রহণকারী ($displayJoinedCount/${tournament.maxSlots})", "Participants ($displayJoinedCount/${tournament.maxSlots})"),
                                    unselectedColor = secondaryInk,
                                    onClick = { selectedTab = 1 },
                                    modifier = Modifier.weight(1f).testTag("detail_tab_participants"),
                                )
                            }
                        }
                    }
                }

                if (isCompleted || selectedTab == 0) {
                    // Prize & Entry Card + VIEW FULL PRIZE BREAKDOWN
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = cardSurface,
                            border = BorderStroke(1.dp, cardBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    DetailMetricBox(
                                        icon = Icons.Rounded.EmojiEvents,
                                        iconBg = if (isDark) Color(0xFF2B2314) else Color(0xFFFEF3C7),
                                        iconTint = if (isDark) Color(0xFFF59E0B) else Color(0xFFB45309),
                                        label = arenaStr("মোট পুরস্কার", "Prize Pool"),
                                        value = "৳${tournament.totalPrize}",
                                        valueColor = if (isDark) Color(0xFFF59E0B) else Color(0xFFB45309),
                                        labelColor = secondaryInk,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Box(modifier = Modifier.width(1.dp).height(64.dp).background(cardBorder))
                                    DetailMetricBox(
                                        icon = Icons.Rounded.Bolt,
                                        iconBg = if (isDark) Color(0xFF2D1622) else Color(0xFFFEE2E2),
                                        iconTint = if (isDark) Color(0xFFF87171) else Color(0xFFB91C1C),
                                        label = arenaStr("প্রতি কিল", "Per Kill"),
                                        value = "৳${tournament.perKill}",
                                        valueColor = if (isDark) Color(0xFFF87171) else Color(0xFFB91C1C),
                                        labelColor = secondaryInk,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Box(modifier = Modifier.width(1.dp).height(64.dp).background(cardBorder))
                                    DetailMetricBox(
                                        icon = Icons.Rounded.SportsEsports,
                                        iconBg = if (isDark) Color(0xFF122826) else Color(0xFFD1FAE5),
                                        iconTint = if (isDark) Color(0xFF34D399) else Color(0xFF047857),
                                        label = arenaStr("এন্ট্রি ফি", "Entry Fee"),
                                        value = if (tournament.entryFee == 0L) arenaStr("ফ্রি", "FREE") else "৳${tournament.entryFee}",
                                        valueColor = if (isDark) Color(0xFF34D399) else Color(0xFF047857),
                                        labelColor = secondaryInk,
                                        modifier = Modifier.weight(1f),
                                    )
                                }

                                Button(
                                    onClick = { showPrizeDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5500)),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("detail_prize_breakdown_button"),
                                ) {
                                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(arenaStr("সম্পূর্ণ পুরস্কার তালিকা দেখুন", "View Full Prize Breakdown"), style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }

                    // Official Match Results Leaderboard (BR Top-3 Podium / CS Duel + ALL joined players)
                    if (isCompleted) {
                        if (leaderboardRows.isNotEmpty()) {
                            item(key = "public_winners_leaderboard") {
                                MatchWinnersLeaderboardCard(
                                    rows = leaderboardRows,
                                    isBrMode = isBrMode,
                                    isEFootball = isEf,
                                    currentUserId = profile?.userId,
                                    isDark = isDark,
                                )
                            }
                        } else {
                            item(key = "public_results_empty") {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = cardSurface,
                                    border = BorderStroke(1.dp, ArenaGold.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.EmojiEvents,
                                            contentDescription = null,
                                            tint = ArenaGold,
                                            modifier = Modifier.size(42.dp),
                                        )
                                        Text(
                                            text = arenaStr("এই ম্যাচের কোনো ফলাফল পাওয়া যায়নি", "No Match Results Yet"),
                                            color = primaryInk,
                                            style = MaterialTheme.typography.titleMedium,
                                            textAlign = TextAlign.Center,
                                        )
                                        Text(
                                            text = arenaStr(
                                                "ফলাফল পাবলিশ হলে সকল প্লেয়ারের র‍্যাংক, কিল ও পুরস্কার সবার জন্য এখানে দেখা যাবে।",
                                                "Once published, all player ranks, kills & prizes will appear publicly here.",
                                            ),
                                            color = secondaryInk,
                                            style = MaterialTheme.typography.bodySmall,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Non-BR Match Victory/Result Screenshot Proof Submission Card
                    if (!isBrMode && alreadyJoined) {
                        item(key = "non_br_proof_submission") {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = cardSurface,
                                border = BorderStroke(1.2.dp, ArenaCyan.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth().testTag("non_br_proof_card"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(ArenaCyan.copy(alpha = 0.18f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.VerifiedUser,
                                                contentDescription = null,
                                                tint = ArenaCyan,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = arenaStr("ম্যাচ রেজাল্ট বা বিজয়ী স্ক্রিনশট প্রুফ", "Match Result / Winner Screenshot Proof"),
                                                color = primaryInk,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            )
                                            // Keep reminder text in Bangla per selective rules & warnings requirement
                                            Text(
                                                text = "উইনিং দিতে দেরি হলে ম্যাচের স্ক্রিনশট আপলোড করবেন।",
                                                color = if (isDark) Color(0xFF67E8F9) else Color(0xFF0E7490),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            )
                                        }
                                    }

                                    if (matchProofs.isNotEmpty()) {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            matchProofs.filter { it.userId == profile?.userId }.forEach { proof ->
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (isDark) Color(0xFF091426) else Color(0xFFF1F5F9),
                                                    border = BorderStroke(1.dp, cardBorder),
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(10.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                    ) {
                                                        val statusLabel = when (proof.status.uppercase()) {
                                                            "APPROVED" -> arenaStr("অনুমোদিত", "Approved")
                                                            "REJECTED" -> arenaStr("বাতিল", "Rejected")
                                                            else -> arenaStr("যাচাই চলছে", "Pending Review")
                                                        }
                                                        val statusTint = when (proof.status.uppercase()) {
                                                            "APPROVED" -> Color(0xFF22C55E)
                                                            "REJECTED" -> Color(0xFFEF4444)
                                                            else -> ArenaCyan
                                                        }
                                                        Text(
                                                            text = arenaStr("সাবমিট করা প্রুফ: $statusLabel", "Submitted Proof: $statusLabel"),
                                                            color = statusTint,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            modifier = Modifier.weight(1f),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = { showProofDialog = true },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ArenaCyan),
                                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_proof_button"),
                                    ) {
                                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(arenaStr("বিজয় বা রেজাল্ট স্ক্রিনশট দিন", "Submit Winner Screenshot"), color = Color.Black, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                    }
                                }
                            }
                        }
                    }

                    // Classic Championship Countdown Board, Room Vault, and Rules are hidden on completed results
                    if (!isCompleted) {
                        if (alreadyJoined && !isEf) {
                            item(key = "top_slot_kick_warning") {
                                SlotKickWarningBanner(
                                    slotNumber = myRegistration?.slotNumber,
                                    isDark = isDark,
                                    modifier = Modifier.testTag("detail_top_slot_kick_warning"),
                                )
                            }
                        }
                        if (alreadyJoined && !isBrMode) {
                            item(key = "top_proof_upload_reminder") {
                                ProofUploadReminderBanner(
                                    isDark = isDark,
                                    modifier = Modifier.testTag("detail_top_proof_reminder"),
                                )
                            }
                        }

                        item {
                            FuturisticMatchTimerBoard(
                                startAtMillis = tournament.startAtMillis,
                                status = tournament.parsedStatus,
                                winnerTag = tournament.winnerTag,
                                winnerPrize = tournament.winnerPrize,
                                compact = false,
                            )
                        }

                        // Classic Luxury Room Credentials Vault (Animated Crimson Locked vs Emerald-Gold Unlocked)
                        item {
                        val vaultBg by animateColorAsState(
                            targetValue = if (hasRoomAccess) Color(0xFF071C17) else Color(0xFF1E0D15),
                            animationSpec = tween(350),
                            label = "detailVaultBg",
                        )
                        val vaultAccent by animateColorAsState(
                            targetValue = if (hasRoomAccess) Color(0xFF34D399) else Color(0xFFF87171),
                            animationSpec = tween(350),
                            label = "detailVaultAccent",
                        )
                        val champagneGold = Color(0xFFFDE68A)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = vaultBg,
                            border = BorderStroke(
                                1.4.dp,
                                Brush.linearGradient(
                                    listOf(
                                        vaultAccent.copy(alpha = 0.85f),
                                        champagneGold.copy(alpha = 0.55f),
                                        vaultAccent.copy(alpha = 0.45f),
                                    )
                                ),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .drawBehind {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(vaultAccent.copy(alpha = 0.14f), Color.Transparent),
                                            center = Offset(size.width * 0.9f, size.height * 0.15f),
                                            radius = size.width * 0.55f,
                                        ),
                                    )
                                }
                                .then(if (!hasRoomAccess) Modifier.testTag("detail_room_locked_card") else Modifier),
                        ) {
                            if (!hasRoomAccess) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF3F131B)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(21.dp))
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "ROOM VAULT LOCKED",
                                                color = champagneGold,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFamily,
                                                    fontSize = 10.sp,
                                                    letterSpacing = 0.8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                            )
                                            Text(
                                                text = arenaStr("আপনি এখনো ম্যাচে জয়েন করেননি।", "You haven't joined this match yet."),
                                                color = Color(0xFFFCA5A5),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                    Text(
                                        text = arenaStr(
                                            "ম্যাচে জয়েন না করলে পাসওয়ার্ড দেখতে পারবেন না। জয়েন করলে রুম আইডি, পাসওয়ার্ড ও প্লেয়ার লিস্ট আনলক হবে।",
                                            "Join this match to unlock Room ID, Password & player roster.",
                                        ),
                                        color = Color(0xFFE2E8F0),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    if (!tournament.isClosed && profile?.banned != true) {
                                        Button(
                                            onClick = { showJoinDialog = true },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                                            modifier = Modifier.fillMaxWidth().height(48.dp),
                                        ) {
                                            Text(arenaStr("এখনই জয়েন করুন ও আনলক করুন", "Join Now & Unlock"), style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            } else {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF064E3B)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(Icons.Rounded.Key, contentDescription = null, tint = champagneGold, modifier = Modifier.size(20.dp))
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                LivePulseDot(color = Color(0xFF34D399), modifier = Modifier.size(6.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = arenaStr(
                                                        "স্লট #${myRegistration?.slotNumber ?: 1} · ROOM UNLOCKED",
                                                        "SLOT #${myRegistration?.slotNumber ?: 1} · ROOM UNLOCKED",
                                                    ),
                                                    color = champagneGold,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = JetBrainsMonoFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        letterSpacing = 0.7.sp,
                                                    ),
                                                )
                                            }
                                            Text(
                                                text = arenaStr("কাস্টম রুম ক্রেডেনশিয়ালস", "Custom Room Credentials"),
                                                color = Color.White,
                                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = ChakraPetchFamily),
                                            )
                                        }
                                    }
                                    if (!isEf) {
                                        SlotKickWarningBanner(
                                            slotNumber = myRegistration?.slotNumber,
                                            isDark = true,
                                            compact = true,
                                            modifier = Modifier.testTag("detail_slot_kick_warning"),
                                        )
                                    }
                                    if (tournament.roomId.isBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFF0A2A22),
                                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.45f)),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Text(
                                                text = arenaStr(
                                                    "ম্যাচ স্টার্ট হওয়ার ৫ মিনিট আগে রুম আইডি ও পাসওয়ার্ড পেয়ে যাবেন।",
                                                    "Room ID & Password will unlock 5 minutes before match start.",
                                                ),
                                                color = Color(0xFFA7F3D0),
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier.padding(12.dp),
                                            )
                                        }
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color(0xFF091426),
                                            border = BorderStroke(1.dp, champagneGold.copy(alpha = 0.4f)),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("ROOM ID", color = champagneGold, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontSize = 9.sp))
                                                    Text(tournament.roomId, color = Color.White, style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold))
                                                }
                                                IconButton(onClick = {
                                                    clipboard.setText(AnnotatedString(tournament.roomId))
                                                    onCopyToast("রুম আইডি কপি হয়েছে!")
                                                }) {
                                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "রুম আইডি কপি", tint = champagneGold)
                                                }
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color(0xFF091426),
                                            border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.4f)),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("PASSWORD", color = Color(0xFF34D399), style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontSize = 9.sp))
                                                    Text(tournament.roomPassword.ifBlank { "নেই" }, color = Color.White, style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold))
                                                }
                                                if (tournament.roomPassword.isNotBlank()) {
                                                    IconButton(onClick = {
                                                        clipboard.setText(AnnotatedString(tournament.roomPassword))
                                                        onCopyToast("পাসওয়ার্ড কপি হয়েছে!")
                                                    }) {
                                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "পাসওয়ার্ড কপি", tint = Color(0xFF34D399))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Expandable RULES & REGULATIONS Header Card + Guide Banner
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = cardSurface,
                            border = BorderStroke(1.dp, cardBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clickable { rulesExpanded = !rulesExpanded },
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = ArenaOrange, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "নিয়মাবলী ও শর্তাবলী",
                                        color = primaryInk,
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(
                                        imageVector = if (rulesExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = "নিয়মাবলী দেখুন",
                                        tint = secondaryInk,
                                    )
                                }

                                AnimatedVisibility(visible = rulesExpanded) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Surface(
                                            onClick = {
                                                if (matchGuideVideoUrl.isNotBlank()) {
                                                    onOpenVideoUrl(matchGuideVideoUrl)
                                                } else {
                                                    showGuideDialog = true
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isDark) Color(0xFF1B243D) else Color(0xFFF1F5F9),
                                            border = BorderStroke(1.dp, cardBorder),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PlayCircle,
                                                    contentDescription = null,
                                                    tint = ArenaOrange,
                                                    modifier = Modifier.size(34.dp),
                                                )
                                                Spacer(Modifier.width(12.dp))
                                                Column {
                                                    Text(arenaStr("ম্যাচ গাইড ভিডিও দেখুন", "Watch Match Guide Video"), color = primaryInk, style = MaterialTheme.typography.titleSmall)
                                                    Text(
                                                        text = if (matchGuideVideoUrl.isNotBlank()) {
                                                            arenaStr("YouTube-এ ম্যাচ জয়েন ও কাস্টম রুম গাইড", "Match Join & Custom Room Guide on YouTube")
                                                        } else {
                                                            arenaStr("কাস্টম রুম ও ম্যাচ জয়েন করার নিয়ম", "How to join Custom Rooms & Matches")
                                                        },
                                                        color = secondaryInk,
                                                        style = MaterialTheme.typography.labelSmall,
                                                    )
                                                }
                                            }
                                        }

                                        if (!hasRoomAccess) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = Color(0xFF1D1219),
                                                border = BorderStroke(1.dp, Color(0xFF6B1D28)),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(
                                                        text = arenaStr(
                                                            "আপনি এখনো ম্যাচে জয়েন করেননি। ম্যাচে জয়েন না করলে পাসওয়ার্ড দেখতে পারবেন না।",
                                                            "You haven't joined this match yet. Join to view the room password.",
                                                        ),
                                                        color = Color(0xFFF87171),
                                                        style = MaterialTheme.typography.labelSmall,
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            text = "🎮 ${if (isEf) "E FOOTBALL" else "FREE FIRE MATCHES"} || ${tournament.title}\nনিয়মাবলী",
                                            color = primaryInk,
                                            style = MaterialTheme.typography.labelLarge,
                                        )

                                        rules.forEachIndexed { idx, ruleText ->
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (isDark) Color(0xFF0A0F1A) else MaterialTheme.colorScheme.background,
                                                border = BorderStroke(1.dp, cardBorder),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalAlignment = Alignment.Top,
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(28.dp)
                                                            .clip(CircleShape)
                                                            .background(Color(0xFFFF5500)),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Text(
                                                            text = "${idx + 1}",
                                                            color = Color.White,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        )
                                                    }
                                                    Spacer(Modifier.width(12.dp))
                                                    Text(
                                                        text = ruleText,
                                                        color = if (isDark) Color(0xFFE2E8F0) else MaterialTheme.colorScheme.onSurface,
                                                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                                        modifier = Modifier.weight(1f),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    }
                } else {
                    // PARTICIPANTS TAB (Real joined roster only — ZERO fake players!)
                    item {
                        val progress = if (tournament.maxSlots <= 0L) 0f else (displayJoinedCount.toFloat() / tournament.maxSlots.toFloat()).coerceIn(0f, 1f)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = cardSurface,
                            border = BorderStroke(1.dp, cardBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = ArenaOrange, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = arenaStr("অংশগ্রহণকারী ($displayJoinedCount/${tournament.maxSlots})", "Participants ($displayJoinedCount/${tournament.maxSlots})"),
                                            color = primaryInk,
                                            style = MaterialTheme.typography.titleSmall,
                                        )
                                    }
                                    Text(
                                        text = if (remainingSpots == 0L) arenaStr("পূর্ণ", "FULL") else arenaStr("$remainingSpots জন বাকি", "$remainingSpots Left"),
                                        color = if (remainingSpots == 0L) Color(0xFFF87171) else if (isDark) Color(0xFF34D399) else Color(0xFF047857),
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = if (remainingSpots == 0L) Color(0xFFEF4444) else Color(0xFF10B981),
                                    trackColor = cardBorder,
                                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                                )
                            }
                        }
                    }

                    if (!hasRosterOrResultAccess) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFF1D1219),
                                border = BorderStroke(1.2.dp, Color(0xFF6B1D28)),
                                modifier = Modifier.fillMaxWidth().testTag("detail_participants_locked"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF3F131B)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = arenaStr("প্লেয়ার লিস্ট লক করা", "Player roster locked"), tint = Color(0xFFF87171), modifier = Modifier.size(26.dp))
                                    }
                                    Text(
                                        text = arenaStr("আপনি এখনো ম্যাচে জয়েন করেননি।", "You haven't joined this match yet."),
                                        color = Color(0xFFF87171),
                                        style = MaterialTheme.typography.titleMedium,
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = arenaStr(
                                            "ম্যাচে জয়েন না করলে পাসওয়ার্ড দেখতে পারবেন না। শুধুমাত্র জয়েন করা প্লেয়াররাই রুম আইডি, পাসওয়ার্ড ও প্লেয়ার লিস্ট দেখতে পারবেন।",
                                            "Only joined players can unlock Room ID, Password, and the full participant list.",
                                        ),
                                        color = Color(0xFFCBD5E1),
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center,
                                    )
                                    if (!tournament.isClosed && profile?.banned != true) {
                                        Button(
                                            onClick = { showJoinDialog = true },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5500)),
                                            modifier = Modifier.fillMaxWidth().height(48.dp),
                                        ) {
                                            Text(arenaStr("এখনই জয়েন করুন", "Join Now"), style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }
                        }
                    } else if (sortedParticipants.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = cardSurface,
                                border = BorderStroke(1.dp, cardBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(36.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = secondaryInk, modifier = Modifier.size(46.dp))
                                    Text(
                                        text = if (isCompleted) arenaStr("এই ম্যাচে কোনো প্লেয়ারের এন্ট্রি নেই", "No Player Entries") else arenaStr("এখনো কোনো প্লেয়ার জয়েন করেনি", "No Players Joined Yet"),
                                        color = primaryInk,
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Text(
                                        text = if (isCompleted) arenaStr("ফাইনাল প্লেয়ার রোস্টার পাওয়া যায়নি।", "Final player roster unavailable.") else arenaStr("প্রথম প্লেয়ার হিসেবে এই ম্যাচে রেজিস্ট্রেশন করুন!", "Be the first player to register for this match!"),
                                        color = secondaryInk,
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(sortedParticipants, key = { _, p -> "tab_${p.userId}" }) { idx, p ->
                            ScoreboardParticipantCard(
                                participant = p,
                                displayOrder = idx + 1,
                                isMine = p.userId == profile?.userId,
                                isCompleted = isCompleted,
                                isDark = isDark,
                                cardSurface = cardSurface,
                                cardBorder = cardBorder,
                                primaryInk = primaryInk,
                                secondaryInk = secondaryInk,
                            )
                        }
                    }
                }
            }

            // Sticky Bottom Bar with smooth Joined vs Not Joined vs Results Published transition
            val bottomBarBg by animateColorAsState(
                targetValue = when {
                    isCompleted -> Color(0xFF0E1525)
                    alreadyJoined -> Color(0xFF071E17)
                    else -> Color(0xFF0E1525)
                },
                animationSpec = tween(320),
                label = "detailBottomBg",
            )
            val bottomBarBorder by animateColorAsState(
                targetValue = when {
                    isCompleted -> Color(0xFF1E293B)
                    alreadyJoined -> Color(0xFF10B981)
                    else -> Color(0xFF1E293B)
                },
                animationSpec = tween(320),
                label = "detailBottomBorder",
            )
            Surface(
                color = bottomBarBg,
                border = BorderStroke(1.dp, bottomBarBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars),
            ) {
                if (isCompleted) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .testTag("detail_results_published_footer"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "OFFICIAL MATCH RESULTS PUBLISHED",
                            color = Color(0xFFF59E0B),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = ChakraPetchFamily,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.7.sp,
                            ),
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (tournament.parsedStatus == TournamentStatus.OPEN) {
                                LiveMatchCountdownPill(
                                    startAtMillis = tournament.startAtMillis,
                                    status = tournament.parsedStatus,
                                )
                                Spacer(Modifier.height(4.dp))
                            }
                            Text(
                                text = when {
                                    alreadyJoined -> arenaStr(
                                        "আপনার স্লট #${myRegistration?.slotNumber ?: 1} নিশ্চিত হয়েছে",
                                        "Your Slot #${myRegistration?.slotNumber ?: 1} is Confirmed",
                                    )
                                    tournament.parsedStatus == TournamentStatus.PLAYING -> arenaStr("ম্যাচ চলছে · রেজিস্ট্রেশন বন্ধ", "Match Live · Registration Closed")
                                    remainingSpots == 0L -> arenaStr("রুম পূর্ণ", "Room Full")
                                    else -> arenaStr("$remainingSpots টি সিট খালি", "$remainingSpots Slot(s) Open")
                                },
                                color = when {
                                    alreadyJoined -> Color(0xFFFDE68A)
                                    remainingSpots == 0L || tournament.parsedStatus == TournamentStatus.PLAYING -> Color(0xFFF87171)
                                    else -> Color(0xFF34D399)
                                },
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Button(
                            onClick = { showJoinDialog = true },
                            enabled = !alreadyJoined && !tournament.isClosed && !isBusy && profile?.banned != true,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFF5500),
                                disabledContainerColor = if (alreadyJoined) Color(0xFF059669) else Color(0xFF334155),
                                disabledContentColor = Color.White,
                            ),
                            modifier = Modifier
                                .height(50.dp)
                                .width(156.dp)
                                .testTag("detail_join_button"),
                        ) {
                            if (alreadyJoined) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFFFDE68A), modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(arenaStr("জয়েনড ✓", "JOINED ✓"), color = Color(0xFFFDE68A), style = MaterialTheme.typography.titleSmall)
                            } else {
                                Text(
                                    text = when {
                                        tournament.isFull -> arenaStr("সিট পূর্ণ", "Slots Full")
                                        tournament.parsedStatus == TournamentStatus.PLAYING -> arenaStr("রেজিস্ট্রেশন বন্ধ", "Closed")
                                        else -> arenaStr("জয়েন করুন", "Join Match")
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPrizeDialog) {
        PrizePoolDialog(tournament = tournament, onDismiss = { showPrizeDialog = false })
    }

    if (showGuideDialog) {
        Dialog(onDismissRequest = { showGuideDialog = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, arenaColors.cardBorder),
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(arenaStr("ব্যাটল অ্যারেনা ম্যাচ গাইড", "Battle Arena Match Guide"), style = MaterialTheme.typography.titleLarge, color = ArenaOrange)
                    Text(arenaStr("১. নিচের 'জয়েন করুন' বাটনে ট্যাপ করে আপনার সঠিক গেম আইডির নাম দিন।", "1. Tap 'Join Match' below and enter your exact Game ID Name."), style = MaterialTheme.typography.bodySmall)
                    Text(arenaStr("২. কনফার্ম করার পর অংশগ্রহণকারী ট্যাব ও 'আমার জয়েন করা ম্যাচ' থেকে আপনার স্লট নম্বর দেখে নিন।", "2. After joining, verify your Slot Number in Participants or 'My Joined Matches'."), style = MaterialTheme.typography.bodySmall)
                    Text(arenaStr("৩. ম্যাচ শুরুর ৫ মিনিট আগে রুম আইডি ও পাসওয়ার্ড এখানে আনলক হবে। অবশ্যই নিজস্ব স্লটে বসবেন!", "3. Room ID & Password unlock 5 minutes before kickoff. Stay strictly in your slot!"), style = MaterialTheme.typography.bodySmall)
                    Text(arenaStr("৪. কোনো হ্যাকার বা নিয়ম ভঙ্গের অভিযোগ থাকলে স্ক্রিন রেকর্ডসহ ২৪/৭ সাপোর্টে যোগাযোগ করুন।", "4. If you spot any hacker or rule violation, send screen recording to 24/7 Support."), style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = { showGuideDialog = false },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) { Text(arenaStr("বুঝেছি", "Got It")) }
                }
            }
        }
    }

    if (showJoinDialog) {
        JoinMatchDialog(
            tournament = tournament,
            profile = profile,
            isBusy = isBusy,
            onDismiss = { showJoinDialog = false },
            onAddMoney = {
                showJoinDialog = false
                onWalletClick()
            },
            onConfirm = { slotCount, playerNames, ffUid ->
                onJoinMatch(tournament, slotCount, playerNames, ffUid) { showJoinDialog = false }
            },
        )
    }

    if (showProofDialog) {
        SubmitProofDialog(
            tournament = tournament,
            profile = profile,
            mySlotNumber = myRegistration?.slotNumber ?: 1L,
            isBusy = isBusy,
            onDismiss = { showProofDialog = false },
            onSubmit = { base64, note, done ->
                onSubmitProof(
                    tournament.id,
                    tournament.title,
                    profile?.userId ?: "",
                    profile?.gamerTag ?: "PLAYER",
                    myRegistration?.slotNumber ?: 1L,
                    base64,
                    note,
                ) {
                    showProofDialog = false
                    done()
                }
            },
        )
    }
}

@Composable
private fun SubmitProofDialog(
    tournament: Tournament,
    profile: UserProfile?,
    mySlotNumber: Long,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, () -> Unit) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var note by remember { mutableStateOf("") }
    var selectedBase64 by remember { mutableStateOf("") }
    var previewBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var pickError by remember { mutableStateOf<String?>(null) }
    var isProcessingImage by remember { mutableStateOf(false) }
    var isUploading by remember { mutableStateOf(false) }

    val handlePickedUri: (Uri?) -> Unit = { uri ->
        if (uri != null) {
            pickError = null
            isProcessingImage = true
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    try {
                        val contentResolver = context.contentResolver
                        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        val boundsOk = contentResolver.openInputStream(uri)?.use { stream ->
                            BitmapFactory.decodeStream(stream, null, bounds)
                            bounds.outWidth > 0 && bounds.outHeight > 0
                        } == true
                        if (!boundsOk) {
                            error("ছবিটি পড়া যায়নি। অনুগ্রহ করে অন্য একটি স্ক্রিনশট বেছে নিন।")
                        }
                        val targetMaxDim = 1024
                        var sampleSize = 1
                        while (bounds.outWidth / (sampleSize * 2) >= targetMaxDim ||
                            bounds.outHeight / (sampleSize * 2) >= targetMaxDim
                        ) {
                            sampleSize *= 2
                        }
                        val decodeOpts = BitmapFactory.Options().apply {
                            inSampleSize = sampleSize
                            inPreferredConfig = Bitmap.Config.RGB_565
                        }
                        val decoded = contentResolver.openInputStream(uri)?.use { stream ->
                            BitmapFactory.decodeStream(stream, null, decodeOpts)
                        } ?: error("ছবিটি সঠিক ফরম্যাটে নেই।")

                        val scaled = if (decoded.width > targetMaxDim || decoded.height > targetMaxDim) {
                            val ratio = minOf(targetMaxDim.toFloat() / decoded.width, targetMaxDim.toFloat() / decoded.height)
                            Bitmap.createScaledBitmap(
                                decoded,
                                (decoded.width * ratio).toInt().coerceAtLeast(1),
                                (decoded.height * ratio).toInt().coerceAtLeast(1),
                                true,
                            ).also { if (it !== decoded) decoded.recycle() }
                        } else {
                            decoded
                        }

                        var quality = 75
                        val out = ByteArrayOutputStream()
                        scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                        var jpegBytes = out.toByteArray()
                        while (jpegBytes.size > 180_000 && quality > 30) {
                            quality -= 10
                            out.reset()
                            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                            jpegBytes = out.toByteArray()
                        }
                        if (jpegBytes.size > 380_000) {
                            error("ছবির সাইজ অনেক বড়। অন্য একটি স্ক্রিনশট দিন।")
                        }
                        val encoded = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
                        Result.success("data:image/jpeg;base64,$encoded" to scaled.asImageBitmap())
                    } catch (_: OutOfMemoryError) {
                        Result.failure(IllegalStateException("মেমোরি কম থাকায় ছবিটি লোড করা যায়নি। ছোট স্ক্রিনশট দিন।"))
                    } catch (e: Exception) {
                        Result.failure(e)
                    }
                }
                isProcessingImage = false
                result.onSuccess { (dataUrl, bitmap) ->
                    selectedBase64 = dataUrl
                    previewBitmap = bitmap
                }.onFailure { err ->
                    pickError = err.message ?: "স্ক্রিনশট লোড করতে সমস্যা হয়েছে।"
                }
            }
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = handlePickedUri,
    )

    val getContentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = handlePickedUri,
    )

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = handlePickedUri,
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, ArenaCyan.copy(alpha = 0.6f)),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = ArenaCyan, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(arenaStr("ম্যাচ বিজয়ের স্ক্রিনশট প্রুফ", "Winner Screenshot Proof"), style = MaterialTheme.typography.titleLarge, color = ArenaCyan)
                }
                Text(
                    text = arenaStr(
                        "ম্যাচ: ${tournament.title} (#${tournament.matchCode})\nস্লট #$mySlotNumber · গেম আইডি নাম: ${profile?.gamerTag ?: "PLAYER"}",
                        "Match: ${tournament.title} (#${tournament.matchCode})\nSlot #$mySlotNumber · Game ID: ${profile?.gamerTag ?: "PLAYER"}",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (previewBitmap != null) {
                    Image(
                        bitmap = previewBitmap!!,
                        contentDescription = arenaStr("নির্বাচিত ম্যাচ স্ক্রিনশট", "Selected match screenshot"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                }

                OutlinedButton(
                    onClick = {
                        pickError = null
                        val launched = runCatching {
                            documentPickerLauncher.launch(arrayOf("image/*"))
                        }.isSuccess
                        if (!launched) {
                            runCatching {
                                getContentLauncher.launch("image/*")
                            }.onFailure {
                                pickError = "ফাইল ম্যানেজার খোলা যায়নি।"
                            }
                        }
                    },
                    enabled = !isProcessingImage && !isUploading && !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_proof_file_button"),
                ) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when {
                            isProcessingImage -> arenaStr("স্ক্রিনশট প্রসেস হচ্ছে...", "Processing screenshot...")
                            selectedBase64.startsWith("data:image/") -> arenaStr("স্ক্রিনশট পরিবর্তন করুন ✓", "Change Screenshot ✓")
                            else -> arenaStr("ফাইল / স্ক্রিনশট ফোল্ডার থেকে নিন", "Choose from Files / Screenshots")
                        }
                    )
                }

                OutlinedButton(
                    onClick = {
                        pickError = null
                        val launched = runCatching {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }.isSuccess
                        if (!launched) {
                            runCatching {
                                getContentLauncher.launch("image/*")
                            }.onFailure {
                                pickError = "গ্যালারি খোলা যায়নি।"
                            }
                        }
                    },
                    enabled = !isProcessingImage && !isUploading && !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_proof_image_button"),
                ) {
                    Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(arenaStr("গ্যালারি / ফটো পিকার থেকে নিন", "Choose from Gallery / Photo Picker"))
                }

                if (!pickError.isNullOrBlank()) {
                    Text(
                        text = pickError.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(160) },
                    label = { Text(arenaStr("নোট বা বিবরণ (ঐচ্ছিক)", "Note or Details (Optional)")) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("proof_note_input"),
                    maxLines = 3,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("cancel_proof_button"),
                    ) {
                        Text(arenaStr("বাতিল", "Cancel"))
                    }
                    Button(
                        onClick = {
                            if (selectedBase64.startsWith("data:image/")) {
                                isUploading = true
                                onSubmit(selectedBase64, note) {
                                    isUploading = false
                                }
                            } else {
                                pickError = "প্রথমে ফাইল বা গ্যালারি থেকে স্ক্রিনশট নির্বাচন করুন।"
                            }
                        },
                        enabled = !isBusy && !isUploading && !isProcessingImage && selectedBase64.startsWith("data:image/"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaCyan),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("confirm_submit_proof_button"),
                    ) {
                        Text(
                            if (isUploading) arenaStr("জমা হচ্ছে...", "Submitting...") else arenaStr("জমা দিন", "Submit"),
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailTagChip(icon: ImageVector, label: String, bg: Color, fg: Color, borderColor: Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(5.dp))
            Text(label, color = fg, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold))
        }
    }
}

@Composable
private fun DetailTabButton(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    unselectedColor: Color = Color(0xFF94A3B8),
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) Color(0xFFFF5500) else Color.Transparent,
        modifier = modifier.height(48.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) Color.White else unselectedColor, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                color = if (selected) Color.White else unselectedColor,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DetailMetricBox(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    label: String,
    value: String,
    valueColor: Color,
    labelColor: Color = Color(0xFF94A3B8),
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(iconBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = labelColor, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold))
        Spacer(Modifier.height(2.dp))
        Text(value, color = valueColor, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold))
    }
}

@Composable
private fun BigCountdownTile(value: String, unit: String, boxColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = boxColor,
            modifier = Modifier.size(width = 68.dp, height = 62.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = value,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(unit, color = Color(0xFF94A3B8), style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun MiniTimerChip(text: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color(0xFF162033),
        border = BorderStroke(1.dp, Color(0xFF283552)),
    ) {
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun ScoreboardParticipantCard(
    participant: MatchParticipant,
    displayOrder: Int,
    isMine: Boolean,
    isCompleted: Boolean,
    isDark: Boolean,
    cardSurface: Color,
    cardBorder: Color,
    primaryInk: Color,
    secondaryInk: Color,
) {
    val arenaColors = LocalArenaColors.current
    val effectiveRank = if (participant.paidRank > 0) participant.paidRank else 0
    val isTeam = participant.slotCount > 1L || participant.teamNames.size > 1 || participant.memberResults.size > 1
    val teamLabel = when {
        participant.memberResults.size >= 3 || participant.teamNames.size >= 3 || participant.slotCount >= 3L -> "SQUAD"
        isTeam -> "DUO"
        else -> null
    }
    val rankColor = when (effectiveRank) {
        1 -> ArenaGold
        2 -> Color(0xFFE2E8F0)
        3 -> ArenaOrange
        in 4..5 -> ArenaCyan
        else -> ArenaOrange
    }
    val rankBadgeText = when {
        isCompleted && effectiveRank == 1 -> "#1"
        isCompleted && effectiveRank > 0 -> "#$effectiveRank"
        isCompleted -> "#$displayOrder"
        else -> "#${participant.slotNumber}"
    }
    val highlightBorder = when {
        isMine -> Color(0xFF10B981)
        isCompleted && effectiveRank == 1 -> ArenaGold.copy(alpha = 0.8f)
        isCompleted && effectiveRank > 0 -> ArenaCyan.copy(alpha = 0.55f)
        else -> cardBorder
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isCompleted && effectiveRank == 1 && isDark) Color(0xFF1B1609) else cardSurface,
        border = BorderStroke(if (isMine || effectiveRank == 1) 1.4.dp else 1.dp, highlightBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scoreboard_participant_${participant.userId}"),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(rankColor.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = rankBadgeText,
                        color = rankColor,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = participant.gamerTag.ifBlank { "PLAYER" },
                            color = primaryInk,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (teamLabel != null) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = ArenaCyan.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.45f)),
                            ) {
                                Text(
                                    text = teamLabel,
                                    color = ArenaCyan,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                        if (isMine) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF10B981).copy(alpha = 0.18f),
                            ) {
                                Text(
                                    text = arenaStr("আপনি", "YOU"),
                                    color = Color(0xFF10B981),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    if (isCompleted) {
                        val slotWord = arenaStr("স্লট", "Slot")
                        val killWord = arenaStr("কিল", "Kills")
                        val rankWord = arenaStr("র‍্যাংক", "Rank")
                        Text(
                            text = buildString {
                                append("$slotWord #${participant.slotNumber}")
                                append(" · $killWord ${participant.paidKills}")
                                if (effectiveRank == 1) append(" · BOOYAH #1")
                                else if (effectiveRank > 0) append(" · $rankWord #$effectiveRank")
                            },
                            color = secondaryInk,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    } else {
                        if (participant.teamNames.size > 1) {
                            Text(
                                text = arenaStr("টিম: ${participant.teamNames.joinToString(", ")}", "Team: ${participant.teamNames.joinToString(", ")}"),
                                color = secondaryInk,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = if (participant.slotCount > 1) {
                                arenaStr(
                                    "স্লট #${participant.slotNumber} · ${participant.slotCount}টি স্লট কনফার্মড",
                                    "Slot #${participant.slotNumber} · ${participant.slotCount} Slots Confirmed",
                                )
                            } else {
                                arenaStr(
                                    "স্লট #${participant.slotNumber} কনফার্মড",
                                    "Slot #${participant.slotNumber} Confirmed",
                                )
                            },
                            color = secondaryInk,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                if (isCompleted) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (participant.paidAmount > 0L) arenaColors.accentGreenContainer else MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            1.dp,
                            if (participant.paidAmount > 0L) arenaColors.accentGreen.copy(alpha = 0.55f) else cardBorder,
                        ),
                    ) {
                        Text(
                            text = "৳${participant.paidAmount}",
                            color = if (participant.paidAmount > 0L) arenaColors.accentGreen else secondaryInk,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                } else {
                    Icon(Icons.Rounded.Verified, contentDescription = arenaStr("কনফার্মড", "Confirmed"), tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                }
            }

            if (isCompleted && participant.memberResults.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isDark) Color(0xFF0A1224) else MaterialTheme.colorScheme.background)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    participant.memberResults.forEachIndexed { mIdx, member ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${mIdx + 1}. ${member.name.ifBlank { "Player ${mIdx + 1}" }}",
                                color = primaryInk,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "${member.kills} ${arenaStr("কিল", "K")}" + if (member.rank > 0) " · #${member.rank}" else "",
                                color = secondaryInk,
                                style = MaterialTheme.typography.labelSmall,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "৳${member.reward}",
                                color = if (member.reward > 0L) arenaColors.accentGreen else secondaryInk,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                }
            } else if (isCompleted && participant.teamNames.size > 1) {
                Text(
                    text = arenaStr("টিম সদস্য: ${participant.teamNames.joinToString(" · ")}", "Members: ${participant.teamNames.joinToString(" · ")}"),
                    color = secondaryInk,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

