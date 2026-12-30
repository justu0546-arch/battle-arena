package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ArenaCatalog
import com.example.data.model.MatchParticipant
import com.example.data.model.MatchRegistration
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.data.model.UserProfile
import com.example.ui.components.FuturisticMatchTimerBoard
import com.example.ui.components.LiveMatchCountdownPill
import com.example.ui.components.LivePulseDot
import com.example.ui.components.arenaCyberBackdrop
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalArenaColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatchDetailScreen(
    tournament: Tournament?,
    participants: List<MatchParticipant>,
    registrations: List<MatchRegistration>,
    profile: UserProfile?,
    isBusy: Boolean,
    isAdmin: Boolean,
    matchGuideVideoUrl: String = "",
    onOpenVideoUrl: (String) -> Unit = {},
    onBack: () -> Unit,
    onWalletClick: () -> Unit,
    onCopyToast: (String) -> Unit,
    onJoinMatch: (Tournament, Int, List<String>, String, () -> Unit) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val clipboard = LocalClipboardManager.current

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
            Text("ম্যাচটি আর সক্রিয় নেই", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange)) {
                Text("ম্যাচ তালিকায় ফিরুন")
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
    val isEf = ArenaCatalog.isEFootballMode(tournament.modeId)
    val displayJoinedCount = maxOf(tournament.joinedCount, participants.size.toLong()).coerceAtMost(tournament.maxSlots)
    val remainingSpots = (tournament.maxSlots - displayJoinedCount).coerceAtLeast(0L)
    val rules = remember(tournament.id, tournament.modeId, tournament.maxSlots) { ArenaCatalog.rulesForTournament(tournament) }
    val formattedSchedule = remember(tournament.startAtMillis, tournament.scheduleLabel) {
        ArenaCatalog.formatMatchDateTime(tournament.startAtMillis, tournament.scheduleLabel)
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
                            contentDescription = "পিছনে যান",
                            tint = primaryInk,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Text(
                    text = "MATCH DETAILS",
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
                                if (tournament.entryFee == 0L) "ফ্রি ম্যাচ" else "পেইড ম্যাচ",
                                if (isDark) Color(0xFF261439) else Color(0xFFF3E8FF),
                                if (isDark) Color(0xFFC084FC) else Color(0xFF7E22CE),
                                if (isDark) Color(0xFF6B21A8) else Color(0xFFC084FC),
                            )
                        }
                    }
                }

                // Segmented Tab Switcher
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
                                label = "তথ্য ও নিয়মাবলী",
                                unselectedColor = secondaryInk,
                                onClick = { selectedTab = 0 },
                                modifier = Modifier.weight(1f).testTag("detail_tab_info"),
                            )
                            DetailTabButton(
                                selected = selectedTab == 1,
                                icon = Icons.Rounded.Groups,
                                label = "অংশগ্রহণকারী ($displayJoinedCount/${tournament.maxSlots})",
                                unselectedColor = secondaryInk,
                                onClick = { selectedTab = 1 },
                                modifier = Modifier.weight(1f).testTag("detail_tab_participants"),
                            )
                        }
                    }
                }

                if (selectedTab == 0) {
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
                                        label = "মোট পুরস্কার",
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
                                        label = "প্রতি কিল",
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
                                        label = "এন্ট্রি ফি",
                                        value = if (tournament.entryFee == 0L) "ফ্রি" else "৳${tournament.entryFee}",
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
                                    Text("সম্পূর্ণ পুরস্কার তালিকা দেখুন", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }

                    // Classic Championship Countdown Board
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
                                                text = "আপনি এখনো ম্যাচে জয়েন করেননি।",
                                                color = Color(0xFFFCA5A5),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                    Text(
                                        text = "ম্যাচে জয়েন না করলে পাসওয়ার্ড দেখতে পারবেন না। জয়েন করলে রুম আইডি, পাসওয়ার্ড ও প্লেয়ার লিস্ট আনলক হবে।",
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
                                            Text("এখনই জয়েন করুন ও আনলক করুন", style = MaterialTheme.typography.labelLarge)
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
                                                    text = "স্লট #${myRegistration?.slotNumber ?: 1} · ROOM UNLOCKED",
                                                    color = champagneGold,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = JetBrainsMonoFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        letterSpacing = 0.7.sp,
                                                    ),
                                                )
                                            }
                                            Text(
                                                text = "কাস্টম রুম ক্রেডেনশিয়ালস",
                                                color = Color.White,
                                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = ChakraPetchFamily),
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF451A03),
                                        border = BorderStroke(1.2.dp, Color(0xFFF59E0B)),
                                        modifier = Modifier.fillMaxWidth().testTag("detail_slot_kick_warning"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Warning,
                                                contentDescription = "সতর্কতা",
                                                tint = Color(0xFFFBBF24),
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = "সতর্কতা: আপনি যেই স্লটে (#${myRegistration?.slotNumber ?: 1}) জয়েন করেছেন, অবশ্যই সেই স্লটেই থাকতে হবে — নয়তো কিক মারা হবে!",
                                                color = Color(0xFFFEF3C7),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            )
                                        }
                                    }
                                    if (tournament.roomId.isBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFF0A2A22),
                                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.45f)),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Text(
                                                text = "ম্যাচ স্টার্ট হওয়ার ৫ মিনিট আগে রুম আইডি ও পাসওয়ার্ড পেয়ে যাবেন।",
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
                                                    Text("ম্যাচ গাইড ভিডিও দেখুন", color = primaryInk, style = MaterialTheme.typography.titleSmall)
                                                    Text(
                                                        text = if (matchGuideVideoUrl.isNotBlank()) "YouTube-এ ম্যাচ জয়েন ও কাস্টম রুম গাইড" else "কাস্টম রুম ও ম্যাচ জয়েন করার নিয়ম",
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
                                                        text = "আপনি এখনো ম্যাচে জয়েন করেননি। ম্যাচে জয়েন না করলে পাসওয়ার্ড দেখতে পারবেন না।",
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
                                            text = "অংশগ্রহণকারী ($displayJoinedCount/${tournament.maxSlots})",
                                            color = primaryInk,
                                            style = MaterialTheme.typography.titleSmall,
                                        )
                                    }
                                    Text(
                                        text = if (remainingSpots == 0L) "পূর্ণ" else "$remainingSpots জন বাকি",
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

                    if (!hasRoomAccess) {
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
                                        Icon(Icons.Rounded.Lock, contentDescription = "প্লেয়ার লিস্ট লক করা", tint = Color(0xFFF87171), modifier = Modifier.size(26.dp))
                                    }
                                    Text(
                                        text = "আপনি এখনো ম্যাচে জয়েন করেননি।",
                                        color = Color(0xFFF87171),
                                        style = MaterialTheme.typography.titleMedium,
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "ম্যাচে জয়েন না করলে পাসওয়ার্ড দেখতে পারবেন না। শুধুমাত্র জয়েন করা প্লেয়াররাই রুম আইডি, পাসওয়ার্ড ও প্লেয়ার লিস্ট দেখতে পারবেন।",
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
                                            Text("এখনই জয়েন করুন", style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }
                        }
                    } else if (participants.isEmpty()) {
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
                                    Text("এখনো কোনো প্লেয়ার জয়েন করেনি", color = primaryInk, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "প্রথম প্লেয়ার হিসেবে এই ম্যাচে রেজিস্ট্রেশন করুন!",
                                        color = secondaryInk,
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(participants, key = { _, p -> p.userId }) { idx, p ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = cardSurface,
                                border = BorderStroke(1.dp, if (p.userId == profile?.userId) Color(0xFF10B981) else cardBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFF5500).copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("#${p.slotNumber}", color = ArenaOrange, style = MaterialTheme.typography.labelLarge)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = p.gamerTag,
                                            color = primaryInk,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (p.teamNames.size > 1) {
                                            Text(
                                                text = "টিম: ${p.teamNames.joinToString(", ")}",
                                                color = secondaryInk,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Text(
                                            text = if (p.slotCount > 1) {
                                                "স্লট #${p.slotNumber} · ${p.slotCount}টি স্লট কনফার্মড"
                                            } else {
                                                "স্লট #${p.slotNumber} কনফার্মড"
                                            },
                                            color = secondaryInk,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    }
                                    Icon(Icons.Rounded.Verified, contentDescription = "কনফার্মড", tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Sticky Bottom Bar with smooth Joined vs Not Joined transition
            val bottomBarBg by animateColorAsState(
                targetValue = if (alreadyJoined) Color(0xFF071E17) else Color(0xFF0E1525),
                animationSpec = tween(320),
                label = "detailBottomBg",
            )
            val bottomBarBorder by animateColorAsState(
                targetValue = if (alreadyJoined) Color(0xFF10B981) else Color(0xFF1E293B),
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
                                alreadyJoined -> "আপনার স্লট #${myRegistration?.slotNumber ?: 1} নিশ্চিত হয়েছে"
                                tournament.parsedStatus == TournamentStatus.COMPLETED -> "ম্যাচ সম্পন্ন হয়েছে"
                                tournament.parsedStatus == TournamentStatus.PLAYING -> "ম্যাচ চলছে · রেজিস্ট্রেশন বন্ধ"
                                remainingSpots == 0L -> "রুম পূর্ণ"
                                else -> "$remainingSpots টি সিট খালি"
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
                            Text("জয়েনড ✓", color = Color(0xFFFDE68A), style = MaterialTheme.typography.titleSmall)
                        } else {
                            Text(
                                text = when {
                                    tournament.parsedStatus == TournamentStatus.COMPLETED -> "সম্পন্ন"
                                    tournament.isFull -> "সিট পূর্ণ"
                                    tournament.parsedStatus == TournamentStatus.PLAYING -> "রেজিস্ট্রেশন বন্ধ"
                                    else -> "জয়েন করুন"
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
                    Text("ব্যাটল অ্যারেনা ম্যাচ গাইড", style = MaterialTheme.typography.titleLarge, color = ArenaOrange)
                    Text("১. নিচের 'জয়েন করুন' বাটনে ট্যাপ করে আপনার সঠিক গেম আইডির নাম দিন।", style = MaterialTheme.typography.bodySmall)
                    Text("২. কনফার্ম করার পর অংশগ্রহণকারী ট্যাব ও 'আমার জয়েন করা ম্যাচ' থেকে আপনার স্লট নম্বর দেখে নিন।", style = MaterialTheme.typography.bodySmall)
                    Text("৩. ম্যাচ শুরুর ৫ মিনিট আগে রুম আইডি ও পাসওয়ার্ড এখানে আনলক হবে। অবশ্যই নিজস্ব স্লটে বসবেন!", style = MaterialTheme.typography.bodySmall)
                    Text("৪. কোনো হ্যাকার বা নিয়ম ভঙ্গের অভিযোগ থাকলে স্ক্রিন রেকর্ডসহ ২৪/৭ সাপোর্টে যোগাযোগ করুন।", style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = { showGuideDialog = false },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) { Text("বুঝেছি") }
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
