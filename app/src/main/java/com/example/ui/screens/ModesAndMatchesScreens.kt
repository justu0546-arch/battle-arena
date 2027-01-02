package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.data.ArenaCatalog.localizedBadge
import com.example.data.LocalArenaLanguage
import com.example.data.arenaStr
import com.example.data.model.GameMode
import com.example.data.model.MatchRegistration
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.data.model.UserProfile
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.ArenaLocalImage
import com.example.ui.components.ArenaSubTopBar
import com.example.ui.components.BouncyArenaSurface
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FuturisticMatchTimerBoard
import com.example.ui.components.LiveMatchCountdownPill
import com.example.ui.components.LivePulseDot
import com.example.ui.components.ProofUploadReminderBanner
import com.example.ui.components.SlotKickWarningBanner
import com.example.ui.components.WalletBalancePill
import com.example.ui.components.arenaCyberBackdrop
import com.example.ui.theme.ArenaAmberPillBg
import com.example.ui.theme.ArenaAmberPillText
import com.example.ui.theme.ArenaBluePillBg
import com.example.ui.theme.ArenaBluePillText
import com.example.ui.theme.ArenaCyan
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaGreenDark
import com.example.ui.theme.ArenaInkOnWhite
import com.example.ui.theme.ArenaMintPillBg
import com.example.ui.theme.ArenaMintPillText
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.ArenaRedDark
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalArenaColors

@Composable
fun GameModesScreen(
    title: String = "FREE FIRE MATCHES",
    modes: List<GameMode> = ArenaCatalog.freeFireModes,
    tournaments: List<Tournament>,
    onBack: () -> Unit,
    onSelectMode: (GameMode) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val lang = LocalArenaLanguage.current
    val activeCounts = remember(tournaments) {
        tournaments
            .filter { it.parsedStatus != TournamentStatus.COMPLETED }
            .groupingBy { it.modeId }
            .eachCount()
    }
    var showRulesDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(arenaColors.isDark)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Header with circular purple play guide button on right
        ArenaSubTopBar(
            title = title,
            onBack = onBack,
            trailing = {
                Surface(
                    onClick = { showRulesDialog = true },
                    shape = CircleShape,
                    color = Color(0xFF6366F1),
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = arenaStr("খেলার নিয়মাবলী", "How to Play"),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            },
        )

        // Subheader
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Layers,
                contentDescription = null,
                tint = ArenaOrange,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = arenaStr("উপলব্ধ গেম মোডসমূহ", "Available Game Modes"),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = arenaStr("${modes.size}টি মোড", "${modes.size} Modes"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(6.dp))

        // 2-Column Mode Grid matching Screenshots 4 & 5 with HD Mode Artwork + Dark Card Footer
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(modes, key = { it.id }) { mode ->
                val count = activeCounts[mode.id] ?: 0
                BouncyArenaSurface(
                    onClick = { onSelectMode(mode) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.2.dp,
                        if (count > 0) ArenaOrange.copy(alpha = 0.78f) else arenaColors.cardBorder,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mode_card_${mode.id}"),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.22f),
                        ) {
                            ArenaLocalImage(
                                resId = mode.bannerResId,
                                contentDescription = mode.title,
                                decodeSizePx = 360,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color(0x28070B14),
                                                Color.Transparent,
                                                Color(0xB8090D16),
                                            )
                                        )
                                    ),
                            )
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = Color(0xCC090D16),
                                border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(7.dp),
                            ) {
                                Text(
                                    text = mode.localizedBadge(lang),
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 11.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = mode.title,
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 15.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (count > 0) arenaColors.accentGreen else ArenaOrange),
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (count > 0) {
                                        arenaStr("$count টি ম্যাচ লাইভ", "$count Match(es) Live")
                                    } else {
                                        arenaStr("এখনো ম্যাচ নেই", "No Matches Yet")
                                    },
                                    color = if (count > 0) arenaColors.accentGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = if (count > 0) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRulesDialog) {
        Dialog(onDismissRequest = { showRulesDialog = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, arenaColors.cardBorder),
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(arenaStr("কিভাবে ম্যাচ জয়েন করবেন", "How to Join a Match"), style = MaterialTheme.typography.titleLarge, color = ArenaOrange)
                    Text(arenaStr("• উপরের যেকোনো গেম মোডে ট্যাপ করে চলমান লাইভ ম্যাচগুলো দেখুন।", "• Tap any game mode above to view upcoming live matches."), style = MaterialTheme.typography.bodySmall)
                    Text(arenaStr("• প্রতিটি ম্যাচে লাইভ কাউন্টডাউন টাইমার ও মোট পুরস্কারের বিবরণ দেওয়া আছে।", "• Each match shows a live countdown timer and full prize breakdown."), style = MaterialTheme.typography.bodySmall)
                    Text(arenaStr("• ম্যাচে জয়েন করে আপনার সঠিক গেম আইডির নাম দিন এবং ম্যাচ শুরুর আগে রুম আইডি ও পাসওয়ার্ড পান!", "• Enter your exact Game ID Name when joining to unlock Room ID & Password before kickoff!"), style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = { showRulesDialog = false },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) { Text(arenaStr("বুঝেছি", "Got It")) }
                }
            }
        }
    }
}

@Composable
fun MatchListScreen(
    mode: GameMode,
    tournaments: List<Tournament>,
    registrations: List<MatchRegistration>,
    profile: UserProfile?,
    isBusy: Boolean,
    isAdmin: Boolean,
    modePresets: Map<String, com.example.data.model.ModePrizePreset> = emptyMap(),
    onCreateTournamentInMode: ((
        modeId: String,
        title: String,
        scheduleLabel: String,
        mapName: String,
        matchType: String,
        totalPrize: Long,
        perKill: Long,
        entryFee: Long,
        maxSlots: Long,
        roomId: String,
        roomPassword: String,
        startAtMillis: Long,
        rankCount: Int,
        rankPrizes: List<Long>,
        saveAsPreset: Boolean,
        onDone: () -> Unit,
    ) -> Unit)? = null,
    onBack: () -> Unit,
    onWalletClick: () -> Unit,
    onOpenAdmin: () -> Unit,
    onCopyToast: (String) -> Unit,
    onOpenMatchDetail: (Tournament) -> Unit,
    onJoinMatch: (Tournament, Int, List<String>, String, () -> Unit) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = চলমান, 1 = ফলাফল
    var filterChip by remember { mutableStateOf("All Types") }
    var showCreateInModeDialog by remember { mutableStateOf(false) }
    var roomDialogMatch by remember { mutableStateOf<Tournament?>(null) }
    var prizeDialogMatch by remember { mutableStateOf<Tournament?>(null) }
    var joinDialogMatch by remember { mutableStateOf<Tournament?>(null) }

    val registrationsByMatchId = remember(registrations) {
        registrations.associateBy { it.matchId }
    }
    val joinedMatchCodes = remember(registrations) {
        registrations.map { it.matchId }.toSet()
    }
    val modeMatches = remember(tournaments, mode.id, filterChip, selectedTab) {
        tournaments.filter { t ->
            t.modeId == mode.id &&
                when (selectedTab) {
                    0 -> t.parsedStatus != TournamentStatus.COMPLETED
                    else -> t.parsedStatus == TournamentStatus.COMPLETED
                } &&
                when (filterChip) {
                    "Solo" -> t.matchType.equals("Solo", true) || t.matchType.equals("1v1", true)
                    "Duo" -> t.matchType.equals("Duo", true) || t.matchType.equals("2v2", true)
                    "Squad" -> t.matchType.equals("Squad", true)
                    "Free Matches" -> t.entryFee == 0L
                    else -> true
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(arenaColors.isDark)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        ArenaSubTopBar(
            title = mode.title,
            onBack = onBack,
            trailing = {
                WalletBalancePill(balance = profile?.balance ?: 0L, onClick = onWalletClick)
            },
        )

        // চলমান / ফলাফল Segmented Toggle
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, arenaColors.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                listOf("ONGOING", "RESULTS").forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (active) ArenaOrange else Color.Transparent)
                            .clickable { selectedTab = idx }
                            .testTag("match_tab_$idx"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val isEf = ArenaCatalog.isEFootballMode(mode.id)
            val chips = if (isEf) {
                listOf("All Types" to "ALL", "Solo" to "1V1", "Duo" to "2V2", "Free Matches" to "FREE")
            } else {
                listOf("All Types" to "ALL", "Solo" to "SOLO", "Duo" to "DUO", "Squad" to "SQUAD", "Free Matches" to "FREE")
            }
            chips.forEach { (key, label) ->
                val selected = filterChip == key
                Surface(
                    onClick = { filterChip = key },
                    shape = RoundedCornerShape(20.dp),
                    color = if (selected) ArenaOrange else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (selected) ArenaOrange else arenaColors.cardBorder),
                    modifier = Modifier.height(48.dp),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }

        if (isAdmin && onCreateTournamentInMode != null) {
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { showCreateInModeDialog = true },
                enabled = !isBusy,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(48.dp)
                    .testTag("mode_add_match_${mode.id}"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(arenaStr("${mode.title}-এ নতুন ম্যাচ যোগ করুন", "Add Match in ${mode.title}"), fontWeight = FontWeight.ExtraBold)
            }
        }

        Spacer(Modifier.height(12.dp))

        if (modeMatches.isEmpty()) {
            Box(modifier = Modifier.padding(16.dp)) {
                EmptyStateCard(
                    icon = if (selectedTab == 0) Icons.Rounded.SportsEsports else Icons.Rounded.EmojiEvents,
                    title = if (selectedTab == 0) {
                        arenaStr("${mode.title}-এ এখনো কোনো লাইভ ম্যাচ নেই", "No Live Matches in ${mode.title} Yet")
                    } else {
                        arenaStr("এখনো কোনো ফলাফল প্রকাশিত হয়নি", "No Results Published Yet")
                    },
                    subtitle = if (selectedTab == 0) {
                        arenaStr(
                            "অ্যাডমিন নতুন ম্যাচ পাবলিশ করলে সাথে সাথে এখানে দেখা যাবে। কিছুক্ষণ পর আবার দেখুন!",
                            "Matches published by Admin will appear right here. Check back soon!",
                        )
                    } else {
                        arenaStr(
                            "${mode.title} ম্যাচ সম্পন্ন হলে বিজয়ীদের ফলাফল এখানে দেখা যাবে।",
                            "Winner results will appear here after ${mode.title} matches complete.",
                        )
                    },
                    actionLabel = if (isAdmin) arenaStr("${mode.title}-এ ম্যাচ যোগ করুন", "Add ${mode.title} Match") else null,
                    onAction = if (isAdmin) {
                        {
                            if (onCreateTournamentInMode != null) showCreateInModeDialog = true else onOpenAdmin()
                        }
                    } else null,
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(modeMatches, key = { it.id }) { match ->
                    val myReg = registrationsByMatchId[match.matchCode] ?: registrationsByMatchId[match.id]
                    val alreadyJoined = myReg != null || match.matchCode in joinedMatchCodes || match.id in joinedMatchCodes
                    val canDirectJoin = !alreadyJoined &&
                        match.parsedStatus == TournamentStatus.OPEN &&
                        !match.isFull
                    TournamentCard(
                        mode = mode,
                        tournament = match,
                        alreadyJoined = alreadyJoined,
                        joinedSlotNumber = myReg?.slotNumber,
                        onCardClick = { onOpenMatchDetail(match) },
                        onRoomClick = { roomDialogMatch = match },
                        onPrizeClick = { prizeDialogMatch = match },
                        onJoinClick = {
                            if (canDirectJoin) joinDialogMatch = match else onOpenMatchDetail(match)
                        },
                    )
                }
            }
        }
    }

    if (showCreateInModeDialog && onCreateTournamentInMode != null) {
        CreateTournamentDialog(
            initialModeId = mode.id,
            modePresets = modePresets,
            isBusy = isBusy,
            onDismiss = { showCreateInModeDialog = false },
            onSubmit = { modeId, title, sched, map, type, prize, perKill, entry, slots, rId, rPass, startAtMillis, rankCount, rankPrizes, saveAsPreset ->
                onCreateTournamentInMode(
                    modeId, title, sched, map, type, prize, perKill, entry, slots, rId, rPass, startAtMillis,
                    rankCount, rankPrizes, saveAsPreset,
                ) {
                    showCreateInModeDialog = false
                }
            },
        )
    }

    roomDialogMatch?.let { match ->
        val myReg = registrationsByMatchId[match.matchCode] ?: registrationsByMatchId[match.id]
        val joined = myReg != null || match.matchCode in joinedMatchCodes || match.id in joinedMatchCodes
        RoomCredentialsDialog(
            tournament = match,
            hasAccess = joined,
            joinedSlotNumber = myReg?.slotNumber,
            onDismiss = { roomDialogMatch = null },
            onCopy = onCopyToast,
        )
    }

    prizeDialogMatch?.let { match ->
        PrizePoolDialog(
            tournament = match,
            onDismiss = { prizeDialogMatch = null },
        )
    }

    joinDialogMatch?.let { match ->
        JoinMatchDialog(
            tournament = match,
            profile = profile,
            isBusy = isBusy,
            onDismiss = { joinDialogMatch = null },
            onAddMoney = {
                joinDialogMatch = null
                onWalletClick()
            },
            onConfirm = { slotCount, playerNames, ffUid ->
                onJoinMatch(match, slotCount, playerNames, ffUid) { joinDialogMatch = null }
            },
        )
    }
}

@Composable
private fun TournamentCard(
    mode: GameMode,
    tournament: Tournament,
    alreadyJoined: Boolean,
    joinedSlotNumber: Long? = null,
    onCardClick: () -> Unit,
    onRoomClick: () -> Unit,
    onPrizeClick: () -> Unit,
    onJoinClick: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val lang = LocalArenaLanguage.current
    val isDark = arenaColors.isDark
    val targetProgress = if (tournament.maxSlots <= 0L) 0f else (tournament.joinedCount.toFloat() / tournament.maxSlots.toFloat()).coerceIn(0f, 1f)
    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 450),
        label = "slotProgress_${tournament.id}",
    )
    val isCompleted = tournament.parsedStatus == TournamentStatus.COMPLETED
    val isPlaying = tournament.parsedStatus == TournamentStatus.PLAYING
    val neededPlayers = (tournament.maxSlots - tournament.joinedCount).coerceAtLeast(0L)
    val formattedSchedule = remember(tournament.startAtMillis, tournament.scheduleLabel, lang) {
        ArenaCatalog.formatMatchDateTime(tournament.startAtMillis, tournament.scheduleLabel, lang)
    }

    val titleInk = if (isDark) Color(0xFFF8FAFC) else ArenaInkOnWhite
    val subtitleInk = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val dividerTint = if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val prizeValueInk = if (isDark) Color(0xFF34D399) else ArenaGreenDark
    val regFullInk = if (isDark) Color(0xFFF87171) else ArenaRedDark

    // Distinct animated surface, border, and CTA color states for Joined vs Not Joined in Dark & Light modes
    val cardSurfaceColor by animateColorAsState(
        targetValue = when {
            isDark && alreadyJoined -> Color(0xFF07231C)
            isDark -> Color(0xFF0B1630)
            alreadyJoined -> Color(0xFFECFDF5)
            else -> Color(0xFFFCFDFF)
        },
        animationSpec = tween(360),
        label = "matchCardSurface",
    )
    val actionStripColor by animateColorAsState(
        targetValue = when {
            isDark && alreadyJoined -> Color(0xFF092D23)
            isDark -> Color(0xFF070F22)
            alreadyJoined -> Color(0xFFD1FAE5).copy(alpha = 0.6f)
            else -> Color(0xFFF3F4F6)
        },
        animationSpec = tween(360),
        label = "matchActionStrip",
    )
    val cardBorderWidth by animateDpAsState(
        targetValue = if (alreadyJoined) 2.2.dp else 1.3.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "matchCardBorderWidth",
    )
    val ctaContainerColor by animateColorAsState(
        targetValue = when {
            alreadyJoined -> ArenaGreenDark
            isCompleted || isPlaying -> Color(0xFF475569)
            tournament.isFull -> ArenaRedDark
            else -> Color(0xFFFF5500)
        },
        animationSpec = tween(320),
        label = "matchCtaBg",
    )
    val cardBorderBrush = remember(alreadyJoined, isDark) {
        when {
            alreadyJoined -> Brush.linearGradient(
                colors = listOf(Color(0xFF10B981), Color(0xFF06B6D4), Color(0xFFEAB308)),
            )
            isDark -> Brush.linearGradient(
                colors = listOf(Color(0xFF283A5E), Color(0xFF334155), Color(0xFF1E293B)),
            )
            else -> Brush.linearGradient(
                colors = listOf(Color(0xFFCBD5E1), Color(0xFFE2E8F0)),
            )
        }
    }

    BouncyArenaSurface(
        onClick = onCardClick,
        shape = RoundedCornerShape(18.dp),
        color = cardSurfaceColor,
        border = BorderStroke(cardBorderWidth, cardBorderBrush),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tournament_card_${tournament.matchCode}"),
    ) {
        Column {
            AnimatedVisibility(
                visible = alreadyJoined && !isCompleted,
                enter = fadeIn(tween(240)) + expandVertically(tween(260)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF064E3B), Color(0xFF047857), Color(0xFF0F766E))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LivePulseDot(color = Color(0xFF34D399), modifier = Modifier.size(7.dp))
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = if (joinedSlotNumber != null && joinedSlotNumber > 0L) {
                                    arenaStr("✓ JOINED · স্লট #$joinedSlotNumber", "✓ JOINED · SLOT #$joinedSlotNumber")
                                } else {
                                    "✓ JOINED · SLOT RESERVED"
                                },
                                color = Color(0xFFFDE68A),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                ),
                            )
                        }
                        Text(
                            text = if (tournament.roomId.isNotBlank()) "ROOM LIVE" else "ACCESS UNLOCKED",
                            color = Color(0xFFA7F3D0),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }
            if (alreadyJoined && !isCompleted && !ArenaCatalog.isEFootballMode(mode.id)) {
                Box(modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 10.dp)) {
                    SlotKickWarningBanner(
                        slotNumber = joinedSlotNumber,
                        isDark = isDark,
                        compact = true,
                    )
                }
            }
            if (alreadyJoined && !isCompleted && !ArenaCatalog.isBrMode(mode.id)) {
                Box(modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp)) {
                    ProofUploadReminderBanner(
                        isDark = isDark,
                        compact = true,
                    )
                }
            }

            Column(modifier = Modifier.padding(14.dp)) {
                // Header row: Left mode thumbnail + Title + Formatted Date/Time + #Code badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0F172A),
                        border = BorderStroke(
                            if (alreadyJoined) 1.5.dp else 1.dp,
                            if (alreadyJoined) Color(0xFF10B981) else dividerTint,
                        ),
                        modifier = Modifier.size(54.dp),
                    ) {
                        ArenaLocalImage(
                            resId = mode.bannerResId,
                            contentDescription = tournament.title,
                            decodeSizePx = 192,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tournament.title,
                            color = titleInk,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = subtitleInk, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = formattedSchedule,
                                color = subtitleInk,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (alreadyJoined) Color(0xFF047857) else Color(0xFFFF5500),
                        ) {
                            Text(
                                text = "# ${tournament.matchCode}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        if (alreadyJoined) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF064E3B),
                                border = BorderStroke(1.dp, Color(0xFFFDE68A).copy(alpha = 0.65f)),
                            ) {
                                Text(
                                    text = arenaStr("জয়েনড", "JOINED"),
                                    color = Color(0xFFFDE68A),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LightChip(
                        Icons.Rounded.Map,
                        arenaStr("ম্যাপ: ${tournament.mapName}", "Map: ${tournament.mapName}"),
                        if (isDark) Color(0xFF0A2E20) else ArenaMintPillBg,
                        if (isDark) Color(0xFF34D399) else ArenaMintPillText,
                    )
                    LightChip(
                        Icons.Rounded.LocalFireDepartment,
                        arenaStr("টাইপ: ${tournament.matchType}", "Type: ${tournament.matchType}"),
                        if (isDark) Color(0xFF152042) else ArenaBluePillBg,
                        if (isDark) Color(0xFF93C5FD) else ArenaBluePillText,
                    )
                    LightChip(
                        Icons.Rounded.Android,
                        tournament.platform,
                        if (isDark) Color(0xFF2B2314) else ArenaAmberPillBg,
                        if (isDark) Color(0xFFFCD34D) else ArenaAmberPillText,
                    )
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MetricCol(arenaStr("মোট পুরস্কার", "Prize Pool"), "৳${tournament.totalPrize}", prizeValueInk, subtitleInk, Modifier.weight(1f))
                    Box(modifier = Modifier.width(1.dp).height(34.dp).background(dividerTint))
                    MetricCol(arenaStr("প্রতি কিল", "Per Kill"), "৳${tournament.perKill}", titleInk, subtitleInk, Modifier.weight(1f))
                    Box(modifier = Modifier.width(1.dp).height(34.dp).background(dividerTint))
                    MetricCol(arenaStr("এন্ট্রি ফি", "Entry Fee"), if (tournament.entryFee == 0L) arenaStr("ফ্রি", "FREE") else "৳${tournament.entryFee}", titleInk, subtitleInk, Modifier.weight(1f))
                }

                if (isCompleted && tournament.winnerTag.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDark) Color(0xFF2B2314) else ArenaAmberPillBg,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFFFCD34D) else ArenaAmberPillText,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = arenaStr(
                                    "বিজয়ী: ${tournament.winnerTag} · জয় ৳${tournament.winnerPrize}",
                                    "Winner: ${tournament.winnerTag} · Won ৳${tournament.winnerPrize}",
                                ),
                                color = if (isDark) Color(0xFFFDE68A) else ArenaAmberPillText,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = prizeValueInk, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = arenaStr("রেজিস্ট্রেশন", "Registration"),
                                color = titleInk,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                        Text(
                            text = "${tournament.joinedCount} / ${tournament.maxSlots}",
                            color = if (tournament.isFull) regFullInk else prizeValueInk,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        color = if (tournament.isFull) regFullInk else Color(0xFF10B981),
                        trackColor = dividerTint,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (tournament.isFull) arenaStr("সিট পূর্ণ", "FULL") else arenaStr("$neededPlayers জন বাকি", "$neededPlayers Left"),
                        color = if (tournament.isFull) regFullInk else prizeValueInk,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End,
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Soft Container with Primary CTA + Room/Prizes buttons
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = actionStripColor,
                    border = BorderStroke(
                        1.dp,
                        when {
                            alreadyJoined -> Color(0xFF10B981).copy(alpha = 0.45f)
                            isDark -> Color(0xFF1E293B)
                            else -> Color(0xFFE2E8F0)
                        },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onJoinClick,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCompleted) Color(0xFFD97706) else ctaContainerColor,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("join_match_${tournament.matchCode}"),
                        ) {
                            Icon(
                                imageVector = when {
                                    isCompleted -> Icons.Rounded.EmojiEvents
                                    alreadyJoined -> Icons.Rounded.CheckCircle
                                    else -> Icons.Rounded.Add
                                },
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when {
                                    isCompleted -> arenaStr("অফিসিয়াল রেজাল্ট দেখুন", "View Official Results")
                                    alreadyJoined -> arenaStr("জয়েন করা হয়েছে · বিস্তারিত দেখুন", "Joined · View Details")
                                    isPlaying -> arenaStr("রেজিস্ট্রেশন বন্ধ", "Registration Closed")
                                    tournament.isFull -> arenaStr("সিট পূর্ণ · দেখুন", "Slots Full · View")
                                    tournament.entryFee == 0L -> arenaStr("ফ্রি জয়েন করুন", "Join Free")
                                    else -> arenaStr("ম্যাচে জয়েন করুন (৳${tournament.entryFee})", "Join Match (৳${tournament.entryFee})")
                                },
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (!isCompleted) {
                                Button(
                                    onClick = onRoomClick,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (alreadyJoined) Color(0xFF064E3B) else Color(0xFF0F172A),
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        if (alreadyJoined) Color(0xFFFDE68A).copy(alpha = 0.7f) else Color(0xFF334155),
                                    ),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) {
                                    Icon(
                                        imageVector = if (alreadyJoined) Icons.Rounded.Key else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = if (alreadyJoined) Color(0xFFFDE68A) else Color(0xFFFF5500),
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (alreadyJoined) "ROOM UNLOCKED" else "ROOM ID",
                                        color = if (alreadyJoined) Color(0xFFFDE68A) else Color.White,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                    )
                                }
                            }
                            Button(
                                onClick = onPrizeClick,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                                border = BorderStroke(1.dp, Color(0xFF334155)),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFFDE68A), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("PRIZES", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Bottom Full-Width Classic Championship Countdown Strip (owns its 1Hz ticker locally!)
            FuturisticMatchTimerBoard(
                startAtMillis = tournament.startAtMillis,
                status = tournament.parsedStatus,
                winnerTag = tournament.winnerTag,
                winnerPrize = tournament.winnerPrize,
                compact = true,
            )
        }
    }
}

@Composable
private fun LightChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, bg: Color, fg: Color) {
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, color = fg, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp))
        }
    }
}

@Composable
private fun MetricCol(
    label: String,
    value: String,
    valueColor: Color,
    labelColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = labelColor, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold))
        Spacer(Modifier.height(2.dp))
        Text(value, color = valueColor, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun RoomCredentialsDialog(
    tournament: Tournament,
    hasAccess: Boolean,
    joinedSlotNumber: Long? = null,
    onDismiss: () -> Unit,
    onCopy: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val vaultAccent = if (hasAccess) Color(0xFF34D399) else ArenaRed
    val goldTrim = Color(0xFFFDE68A)
    val vaultBg = if (hasAccess) Color(0xFF071C17) else Color(0xFF1F0C14)

    Dialog(onDismissRequest = onDismiss) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(180)) + scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
            ),
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF081022),
                border = BorderStroke(
                    1.5.dp,
                    Brush.linearGradient(
                        listOf(
                            vaultAccent.copy(alpha = 0.9f),
                            goldTrim.copy(alpha = 0.7f),
                            vaultAccent.copy(alpha = 0.5f),
                        )
                    ),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(vaultAccent.copy(alpha = 0.16f), Color.Transparent),
                                    center = Offset(size.width * 0.5f, 0f),
                                    radius = size.width * 0.75f,
                                ),
                            )
                        }
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(vaultAccent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (hasAccess) Icons.Rounded.Key else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (hasAccess) goldTrim else ArenaRed,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (hasAccess) "ROOM CREDENTIALS" else "ACCESS LOCKED",
                                color = goldTrim,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    letterSpacing = 1.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Text(
                                text = arenaStr("ম্যাচ #${tournament.matchCode}", "Match #${tournament.matchCode}"),
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = ChakraPetchFamily),
                            )
                        }
                    }

                    LiveMatchCountdownPill(startAtMillis = tournament.startAtMillis, status = tournament.parsedStatus)

                    if (hasAccess && !ArenaCatalog.isEFootballMode(tournament.modeId)) {
                        SlotKickWarningBanner(
                            slotNumber = joinedSlotNumber,
                            isDark = true,
                            compact = true,
                        )
                    }
                    if (hasAccess && !ArenaCatalog.isBrMode(tournament.modeId)) {
                        ProofUploadReminderBanner(
                            isDark = true,
                            compact = true,
                        )
                    }

                    if (!hasAccess) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = vaultBg,
                            border = BorderStroke(1.2.dp, ArenaRed.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = arenaStr("আপনি এখনো ম্যাচে জয়েন করেননি।", "You haven't joined this match yet."),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color(0xFFFCA5A5),
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = arenaStr(
                                        "ম্যাচে জয়েন না করলে পাসওয়ার্ড দেখতে পারবেন না। জয়েন করলে রুম আইডি, পাসওয়ার্ড ও প্লেয়ার লিস্ট আনলক হবে।",
                                        "Join the match to unlock Room ID, Password, and the player roster.",
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE2E8F0),
                                )
                            }
                        }
                    } else if (tournament.roomId.isBlank()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = vaultBg,
                            border = BorderStroke(1.2.dp, vaultAccent.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = arenaStr(
                                    "ম্যাচ স্টার্ট হওয়ার ৫ মিনিট আগে রুম আইডি ও পাসওয়ার্ড পেয়ে যাবেন।",
                                    "Room ID & Password will be published 5 minutes before match start.",
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFA7F3D0),
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = vaultBg,
                            border = BorderStroke(1.2.dp, Brush.linearGradient(listOf(goldTrim.copy(alpha = 0.7f), vaultAccent.copy(alpha = 0.65f)))),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFF0A1428),
                                    border = BorderStroke(1.dp, goldTrim.copy(alpha = 0.35f)),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "ROOM ID",
                                                color = goldTrim,
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontSize = 9.sp),
                                            )
                                            Text(
                                                text = tournament.roomId,
                                                color = Color.White,
                                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                                            )
                                        }
                                        IconButton(onClick = {
                                            clipboard.setText(AnnotatedString(tournament.roomId))
                                            onCopy("রুম আইডি কপি হয়েছে!")
                                        }) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = arenaStr("রুম আইডি কপি", "Copy Room ID"), tint = goldTrim)
                                        }
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFF0A1428),
                                    border = BorderStroke(1.dp, vaultAccent.copy(alpha = 0.35f)),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "PASSWORD",
                                                color = vaultAccent,
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontSize = 9.sp),
                                            )
                                            Text(
                                                text = tournament.roomPassword.ifBlank { arenaStr("নেই", "None") },
                                                color = Color.White,
                                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                                            )
                                        }
                                        if (tournament.roomPassword.isNotBlank()) {
                                            IconButton(onClick = {
                                                clipboard.setText(AnnotatedString(tournament.roomPassword))
                                                onCopy("পাসওয়ার্ড কপি হয়েছে!")
                                            }) {
                                                Icon(Icons.Rounded.ContentCopy, contentDescription = arenaStr("পাসওয়ার্ড কপি", "Copy Password"), tint = vaultAccent)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (hasAccess) Color(0xFF059669) else ArenaOrange),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text(arenaStr("বন্ধ করুন", "Close"), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
internal fun PrizePoolDialog(tournament: Tournament, onDismiss: () -> Unit) {
    val arenaColors = LocalArenaColors.current
    val lang = LocalArenaLanguage.current
    val tiers = remember(tournament, lang) { ArenaCatalog.prizeBreakdownFor(tournament, lang) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, arenaColors.cardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(arenaStr("পুরস্কারের বিবরণ", "Prize Breakdown"), style = MaterialTheme.typography.titleLarge)
                Text(arenaStr("মোট পুরস্কার: ৳${tournament.totalPrize}", "Total Prize: ৳${tournament.totalPrize}"), color = ArenaOrange, style = MaterialTheme.typography.titleMedium)
                tiers.forEach { tier ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(tier.rankLabel, style = MaterialTheme.typography.bodyMedium)
                        Text("৳${tier.prizeAmount}", color = arenaColors.accentGreen, style = MaterialTheme.typography.titleSmall)
                    }
                }
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text(arenaStr("বুঝেছি", "Got It"))
                }
            }
        }
    }
}

@Composable
internal fun JoinMatchDialog(
    tournament: Tournament,
    profile: UserProfile?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onAddMoney: () -> Unit = {},
    onConfirm: (Int, List<String>, String) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val remainingSpots = (tournament.maxSlots - tournament.joinedCount).coerceAtLeast(1L).toInt()
    val allowedFormats = remember(tournament.modeId, tournament.matchType, remainingSpots) {
        ArenaCatalog.allowedSlotCountsFor(tournament)
            .filter { it <= remainingSpots }
            .ifEmpty { listOf(1) }
    }
    var slotCount by remember(tournament.id) {
        mutableIntStateOf(
            ArenaCatalog.defaultSlotCountFor(tournament)
                .takeIf { it in allowedFormats }
                ?: allowedFormats.last()
        )
    }

    var p1 by remember(profile?.gamerTag) { mutableStateOf(profile?.gamerTag.orEmpty()) }
    var p2 by remember { mutableStateOf("") }
    var p3 by remember { mutableStateOf("") }
    var p4 by remember { mutableStateOf("") }

    val playerNames = when (slotCount) {
        4 -> listOf(p1, p2, p3, p4)
        2 -> listOf(p1, p2)
        else -> listOf(p1)
    }
    val allNamesFilled = playerNames.all { it.trim().isNotEmpty() }

    val depositBal = profile?.balance ?: 0L
    val winningBal = profile?.winningBalance ?: 0L
    val totalUsable = depositBal + winningBal
    val totalEntryFee = tournament.entryFee * slotCount
    val insufficient = totalUsable < totalEntryFee
    val isBanned = profile?.banned == true
    val isMatchFull = tournament.isFull
    val isPlaying = tournament.parsedStatus == TournamentStatus.PLAYING
    val isClosed = tournament.isClosed
    val joiningTerms = remember(tournament.modeId, tournament.matchType) {
        ArenaCatalog.joiningTermsFor(tournament)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, arenaColors.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 690.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .imePadding(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = arenaStr("ম্যাচে রেজিস্ট্রেশন করুন", "Match Registration"),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = tournament.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = arenaStr("বন্ধ করুন", "Close"))
                    }
                }
                HorizontalDivider(color = arenaColors.cardBorder)

                // Scrollable Registration Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = arenaStr("ম্যাচ ফরম্যাট / স্লট টাইপ বাছাই করুন:", "Select Match Format / Slot Count:"),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        allowedFormats.forEach { count ->
                            val selected = slotCount == count
                            val label = when (count) {
                                4 -> "SQUAD"
                                2 -> if (ArenaCatalog.isEFootballMode(tournament.modeId)) "2v2" else "DUO"
                                else -> if (ArenaCatalog.isEFootballMode(tournament.modeId)) "1v1" else "SOLO"
                            }
                            val sub = arenaStr("$count জন প্লেয়ার", "$count Player(s)")
                            Surface(
                                onClick = { slotCount = count },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) ArenaOrange.copy(alpha = 0.14f) else MaterialTheme.colorScheme.background,
                                border = BorderStroke(
                                    if (selected) 1.6.dp else 1.dp,
                                    if (selected) ArenaOrange else arenaColors.cardBorder,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(64.dp)
                                    .testTag("join_format_$count"),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (count == 1) Icons.Rounded.Person else Icons.Rounded.Groups,
                                            contentDescription = null,
                                            tint = if (selected) ArenaOrange else ArenaCyan,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = label,
                                            color = if (selected) ArenaOrange else MaterialTheme.colorScheme.onSurface,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = sub,
                                        color = if (selected) ArenaOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    )
                                }
                            }
                        }
                    }

                    // Stat Strip
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, arenaColors.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(arenaStr("মোট পুরস্কার", "Prize Pool"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(2.dp))
                                Text("৳${tournament.totalPrize}", style = MaterialTheme.typography.titleMedium, color = arenaColors.accentGreen, fontWeight = FontWeight.Bold)
                            }
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(arenaStr("প্রতি কিল", "Per Kill"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(2.dp))
                                Text("৳${tournament.perKill}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                            }
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(arenaStr("ফি / প্লেয়ার", "Fee / Player"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (tournament.entryFee == 0L) arenaStr("ফ্রি", "FREE") else "৳${tournament.entryFee}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    // Total Entry Deduction Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ArenaOrange.copy(alpha = 0.09f),
                        border = BorderStroke(1.2.dp, ArenaOrange.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = arenaStr("মোট এন্ট্রি ফি:", "Total Entry Fee:"),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = arenaStr("$slotCount জন প্লেয়ার × ৳${tournament.entryFee}", "$slotCount Player(s) × ৳${tournament.entryFee}"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = arenaStr(
                                        "ব্যবহারযোগ্য: ৳$totalUsable (ডিপোজিট ৳$depositBal + উইনিং ৳$winningBal)",
                                        "Available: ৳$totalUsable (Deposit ৳$depositBal + Winning ৳$winningBal)",
                                    ),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = if (insufficient) arenaColors.accentRed else arenaColors.accentGreen,
                                )
                            }
                            Text(
                                text = if (totalEntryFee == 0L) arenaStr("ফ্রি", "FREE") else "৳$totalEntryFee",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = ArenaOrange,
                            )
                        }
                    }

                    if (insufficient) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = arenaColors.accentRedContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = arenaStr(
                                        "${slotCount}টি স্লটের জন্য আপনার আরও ৳${totalEntryFee - totalUsable} প্রয়োজন (ডিপোজিট + উইনিং মিলে)।",
                                        "You need ৳${totalEntryFee - totalUsable} more for $slotCount slot(s) (Deposit + Winning combined).",
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = arenaColors.accentRed,
                                )
                                OutlinedButton(
                                    onClick = onAddMoney,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                ) {
                                    Text(arenaStr("ওয়ালেটে টাকা যোগ করুন", "Add Money to Wallet"))
                                }
                            }
                        }
                    }

                    if (isBanned) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = arenaColors.accentRedContainer,
                            border = BorderStroke(1.dp, arenaColors.accentRed),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "আপনার অ্যাকাউন্ট স্থগিত আছে (${profile?.banReason?.ifBlank { "নিয়ম ভঙ্গ" } ?: "Suspended"}) — ম্যাচে জয়েন করা যাবে না।",
                                style = MaterialTheme.typography.bodySmall,
                                color = arenaColors.accentRed,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    // Dynamic Player Names
                    Text(
                        text = arenaStr("প্লেয়ারের নাম দিন:", "Enter Player Name(s):"),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    OutlinedTextField(
                        value = p1,
                        onValueChange = { p1 = it.take(36) },
                        label = {
                            Text(
                                if (slotCount > 1) {
                                    arenaStr("প্লেয়ার ১ নাম (লিডার)", "Player 1 Name (Leader)")
                                } else {
                                    arenaStr("প্লেয়ারের নাম (গেম আইডি)", "Player Name (Game ID)")
                                }
                            )
                        },
                        placeholder = { Text(arenaStr("গেম আইডির সঠিক নাম লিখুন", "Enter exact in-game name")) },
                        supportingText = {
                            Text(
                                text = arenaStr(
                                    "প্রোফাইল গেম আইডি থেকে অটো-ফিল হয়েছে (চাইলে পরিবর্তন করতে পারবেন)",
                                    "Auto-filled from your Profile Game ID (editable)",
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("join_dialog_ign_input"),
                    )
                    if (slotCount >= 2) {
                        OutlinedTextField(
                            value = p2,
                            onValueChange = { p2 = it.take(36) },
                            label = { Text(arenaStr("প্লেয়ার ২ নাম", "Player 2 Name")) },
                            placeholder = { Text(arenaStr("প্লেয়ার ২ এর গেম নাম লিখুন", "Enter Player 2 Game ID")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("join_dialog_p2_input"),
                        )
                    }
                    if (slotCount >= 4) {
                        OutlinedTextField(
                            value = p3,
                            onValueChange = { p3 = it.take(36) },
                            label = { Text(arenaStr("প্লেয়ার ৩ নাম", "Player 3 Name")) },
                            placeholder = { Text(arenaStr("প্লেয়ার ৩ এর গেম নাম লিখুন", "Enter Player 3 Game ID")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("join_dialog_p3_input"),
                        )
                        OutlinedTextField(
                            value = p4,
                            onValueChange = { p4 = it.take(36) },
                            label = { Text(arenaStr("প্লেয়ার ৪ নাম", "Player 4 Name")) },
                            placeholder = { Text(arenaStr("প্লেয়ার ৪ এর গেম নাম লিখুন", "Enter Player 4 Game ID")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("join_dialog_p4_input"),
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = arenaColors.accentGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = arenaStr(
                                "ম্যাচ রুমের ভেতর প্লেয়ারের নাম যাচাই করা হবে।",
                                "In-game player names are strictly verified inside the custom room.",
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    // Bengali Match Joining Terms & Instructions (kept in Bangla even in EN mode)
                    Text(
                        text = "ম্যাচ জয়েন করার নিয়ম ও শর্তাবলী:",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, arenaColors.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            joiningTerms.forEach { term ->
                                Text(
                                    text = "• $term",
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                // Pinned Confirm CTA
                HorizontalDivider(color = arenaColors.cardBorder)
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp)) {
                    Button(
                        onClick = {
                            onConfirm(slotCount, playerNames.map { it.trim() }, "")
                        },
                        enabled = !isBusy && !isBanned && !isClosed && !isMatchFull && !isPlaying && !insufficient && allNamesFilled,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("join_dialog_confirm"),
                    ) {
                        Text(
                            text = when {
                                isBanned -> arenaStr("অ্যাকাউন্ট স্থগিত", "Account Suspended")
                                isPlaying || isClosed -> arenaStr("রেজিস্ট্রেশন বন্ধ", "Registration Closed")
                                isMatchFull -> arenaStr("সিট পূর্ণ", "Slots Full")
                                isBusy -> arenaStr("জয়েন হচ্ছে...", "Joining...")
                                totalEntryFee == 0L -> arenaStr("নিশ্চিত করুন ও জয়েন করুন (ফ্রি)", "Confirm & Join (Free)")
                                else -> arenaStr("নিশ্চিত করুন ও জয়েন করুন (৳$totalEntryFee)", "Confirm & Join (৳$totalEntryFee)")
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
}
