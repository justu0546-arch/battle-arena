package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ArenaCatalog
import com.example.data.MatchResultCalculator
import com.example.data.model.MatchParticipant
import com.example.data.model.PlayerSettlementInput
import com.example.data.model.SquadMemberResult
import com.example.data.model.Tournament
import com.example.data.model.UserProfile
import com.example.ui.theme.ArenaCyan
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalArenaColors

private enum class SimpleSettlementFilter(val labelBn: String) {
    ALL("সবাই"),
    PENDING("বাকি আছে"),
    HAS_ENTRY("কিল/র‍্যাংক"),
}

/**
 * Clean, simple match result sheet: shows ONLY joined players' names with direct
 * Kills & Position input fields right next to their name for quick editing.
 */
@Composable
internal fun AdminBulkSettlementDialog(
    tournament: Tournament,
    participants: List<MatchParticipant>,
    allUsers: List<UserProfile> = emptyList(),
    isLoadingParticipants: Boolean = false,
    isBusy: Boolean,
    onPaySingle: (MatchParticipant, Long, Long?, Int, Long, List<SquadMemberResult>, () -> Unit) -> Unit,
    onAwardDirectWinner: (UserProfile, Long, Long, () -> Unit) -> Unit = { _, _, _, _ -> },
    onMarkCompleted: () -> Unit,
    onSettle: (List<PlayerSettlementInput>) -> Unit,
    onDismiss: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val joinedParticipants = remember(participants) {
        MatchResultCalculator.filterJoinedRoster(participants)
    }
    val isBr = ArenaCatalog.isBrMode(tournament.modeId) && tournament.maxSlots > 8L
    val defaultTiers = remember(tournament) { ArenaCatalog.prizeBreakdownFor(tournament) }
    var rankCount by remember(tournament.id) {
        mutableIntStateOf(if (!isBr) 1 else if (tournament.rankCount == 3) 3 else 5)
    }

    val rankPrizeInputs = remember(tournament.id) {
        mutableStateMapOf(
            1 to (defaultTiers.getOrNull(0)?.prizeAmount ?: tournament.totalPrize).toString(),
            2 to (defaultTiers.getOrNull(1)?.prizeAmount ?: 0L).toString(),
            3 to (defaultTiers.getOrNull(2)?.prizeAmount ?: 0L).toString(),
            4 to (defaultTiers.getOrNull(3)?.prizeAmount ?: 0L).toString(),
            5 to (defaultTiers.getOrNull(4)?.prizeAmount ?: 0L).toString(),
        )
    }
    val killsTextMap = remember(tournament.id) { mutableStateMapOf<String, String>() }
    val posTextMap = remember(tournament.id) { mutableStateMapOf<String, String>() }
    val killMoneyOverrideMap = remember(tournament.id) { mutableStateMapOf<String, String>() }
    val rankPrizeOverrideMap = remember(tournament.id) { mutableStateMapOf<String, String>() }
    val expandedCustomMap = remember(tournament.id) { mutableStateMapOf<String, Boolean>() }

    // Per-teammate state maps for Duo/Squad entries keyed by "${p.userId}#$memberIndex"
    val memberKillsMap = remember(tournament.id) { mutableStateMapOf<String, String>() }
    val memberPosMap = remember(tournament.id) { mutableStateMapOf<String, String>() }
    val memberRewardOverrideMap = remember(tournament.id) { mutableStateMapOf<String, String>() }

    var searchQuery by remember(tournament.id) { mutableStateOf("") }
    var activeFilter by remember(tournament.id) { mutableStateOf(SimpleSettlementFilter.ALL) }
    var showRankPool by remember(tournament.id) { mutableStateOf(false) }
    var showConfirmBulkDialog by remember { mutableStateOf(false) }

    fun memberKey(uid: String, index: Int): String = "$uid#$index"

    fun teamMembersFor(p: MatchParticipant): List<String> {
        val raw = p.teamNames.map { it.trim() }.filter { it.isNotEmpty() }
        val targetCount = p.slotCount.toInt().coerceIn(1, 4)
        return when {
            raw.size > 1 && raw.size >= targetCount -> raw.take(4)
            raw.size > 1 -> raw + List((targetCount - raw.size).coerceAtLeast(0)) { idx -> "Player ${raw.size + idx + 1}" }
            targetCount > 1 -> List(targetCount) { idx -> if (idx == 0) p.gamerTag.ifBlank { "Player 1" } else "Player ${idx + 1}" }
            else -> emptyList()
        }
    }

    fun parseRank(uid: String): Int =
        (posTextMap[uid]?.toIntOrNull() ?: 0).coerceIn(0, rankCount)

    fun parseMemberRank(uid: String, index: Int): Int =
        (memberPosMap[memberKey(uid, index)]?.toIntOrNull() ?: 0).coerceIn(0, rankCount)

    fun rankPrizeFor(pos: Int): Long =
        if (pos > 0) (rankPrizeInputs[pos]?.toLongOrNull() ?: 0L).coerceAtLeast(0L) else 0L

    fun buildMemberSettlements(p: MatchParticipant): List<SquadMemberResult> {
        val members = teamMembersFor(p)
        if (members.size <= 1) return emptyList()
        val killsList = members.indices.map { idx ->
            (memberKillsMap[memberKey(p.userId, idx)]?.toLongOrNull() ?: 0L).coerceIn(0L, 100L)
        }
        val ranksList = members.indices.map { idx -> parseMemberRank(p.userId, idx) }
        val overrides = members.indices.map { idx ->
            memberRewardOverrideMap[memberKey(p.userId, idx)]?.toLongOrNull()?.coerceAtLeast(0L)
        }
        return MatchResultCalculator.calculateTeamMemberResults(
            memberNames = members,
            memberKills = killsList,
            memberRanks = ranksList,
            perKill = tournament.perKill,
            rankPrizeLookup = { pos -> rankPrizeFor(pos) },
            rewardOverrides = overrides,
            fallbackRank = parseRank(p.userId),
        )
    }

    fun buildSettlementFor(p: MatchParticipant): PlayerSettlementInput {
        val memberResults = buildMemberSettlements(p)
        if (memberResults.isNotEmpty()) {
            val totalKills = memberResults.sumOf { it.kills }
            val primaryRank = memberResults.filter { it.rank > 0 }.minOfOrNull { it.rank } ?: parseRank(p.userId)
            val totalReward = memberResults.sumOf { it.reward }.coerceAtLeast(0L)
            val rankPrizePortion = if (primaryRank > 0) {
                rankPrizeInputs[primaryRank]?.toLongOrNull()?.coerceAtLeast(0L)?.coerceAtMost(totalReward) ?: 0L
            } else {
                0L
            }
            val killBonusPortion = (totalReward - rankPrizePortion).coerceAtLeast(0L)
            return PlayerSettlementInput(
                userId = p.userId,
                gamerTag = p.gamerTag,
                kills = totalKills,
                rankPosition = primaryRank,
                rankPrize = rankPrizePortion,
                killBonusOverride = killBonusPortion,
                memberSettlements = memberResults,
            )
        }
        val kills = (killsTextMap[p.userId]?.toLongOrNull() ?: 0L).coerceIn(0L, 100L)
        val autoKillBonus = kills * tournament.perKill.coerceAtLeast(0L)
        val killBonus = killMoneyOverrideMap[p.userId]?.toLongOrNull()?.coerceAtLeast(0L) ?: autoKillBonus
        val rank = parseRank(p.userId)
        val rankPrize = if (rank > 0) {
            rankPrizeOverrideMap[p.userId]?.toLongOrNull()?.coerceAtLeast(0L)
                ?: (rankPrizeInputs[rank]?.toLongOrNull() ?: 0L).coerceAtLeast(0L)
        } else {
            0L
        }
        return PlayerSettlementInput(
            userId = p.userId,
            gamerTag = p.gamerTag,
            kills = kills,
            rankPosition = rank,
            rankPrize = rankPrize,
            killBonusOverride = killBonus,
        )
    }

    val unsettledParticipants by remember(joinedParticipants) {
        derivedStateOf { joinedParticipants.filter { !it.settled } }
    }
    val settledCount = joinedParticipants.size - unsettledParticipants.size

    val summaryStats by remember(joinedParticipants) {
        derivedStateOf {
            var totalKills = 0L
            var pendingPayout = 0L
            var rankHolders = 0
            joinedParticipants.forEach { p ->
                if (p.settled) {
                    totalKills += p.paidKills
                } else {
                    val s = buildSettlementFor(p)
                    val kBonus = s.killBonusOverride ?: (s.kills * tournament.perKill)
                    totalKills += s.kills
                    pendingPayout += (kBonus + s.rankPrize)
                    if (s.rankPosition > 0) rankHolders++
                }
            }
            SimpleSummaryStats(totalKills = totalKills, pendingPayout = pendingPayout, rankHolders = rankHolders)
        }
    }

    val filteredParticipants = remember(joinedParticipants, searchQuery, activeFilter) {
        val q = searchQuery.trim()
        joinedParticipants.filter { p ->
            val matchesQuery = q.isEmpty() ||
                p.gamerTag.contains(q, ignoreCase = true) ||
                p.teamNames.any { it.contains(q, ignoreCase = true) } ||
                p.slotNumber.toString() == q
            val curSettlement = if (!p.settled) buildSettlementFor(p) else null
            val curKills = if (p.settled) p.paidKills else (curSettlement?.kills ?: 0L)
            val curRank = if (p.settled) p.paidRank else (curSettlement?.rankPosition ?: 0)
            val matchesFilter = when (activeFilter) {
                SimpleSettlementFilter.ALL -> true
                SimpleSettlementFilter.PENDING -> !p.settled
                SimpleSettlementFilter.HAS_ENTRY -> curKills > 0L || curRank > 0
            }
            matchesQuery && matchesFilter
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, arenaColors.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 760.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .imePadding(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Clean Title Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ম্যাচ #${tournament.matchCode} রেজাল্ট",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = "${tournament.title} · প্রতি কিল ৳${tournament.perKill} · পজিশন #1–#$rankCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
                HorizontalDivider(color = arenaColors.cardBorder)

                if (isLoadingParticipants && joinedParticipants.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(color = ArenaOrange, modifier = Modifier.size(32.dp))
                        Text(
                            text = "ম্যাচের প্লেয়ার তালিকা লোড হচ্ছে...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else if (joinedParticipants.isEmpty()) {
                    NoJoinedParticipantsContent(
                        tournament = tournament,
                        allUsers = allUsers,
                        isBusy = isBusy,
                        onAwardDirectWinner = onAwardDirectWinner,
                        onMarkCompleted = onMarkCompleted,
                        onDismiss = onDismiss,
                    )
                } else {
                    // Simple Summary & Search Bar
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SimpleMiniStat("প্লেয়ার", "${joinedParticipants.size}", ArenaCyan, Modifier.weight(1f))
                            SimpleMiniStat("বাকি", "${unsettledParticipants.size}", ArenaOrange, Modifier.weight(1f))
                            SimpleMiniStat("পেইড", "$settledCount", arenaColors.accentGreen, Modifier.weight(1f))
                            SimpleMiniStat("কিল", "${summaryStats.totalKills}", ArenaGold, Modifier.weight(1f))
                        }

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("নাম বা স্লট # দিয়ে খুঁজুন...", style = MaterialTheme.typography.bodySmall) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("bulk_settle_search"),
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SimpleSettlementFilter.entries.forEach { f ->
                                val selected = activeFilter == f
                                Surface(
                                    onClick = { activeFilter = f },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) ArenaOrange else MaterialTheme.colorScheme.background,
                                    border = BorderStroke(1.dp, if (selected) ArenaOrange else arenaColors.cardBorder),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(
                                            text = f.labelBn,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                            Surface(
                                onClick = { showRankPool = !showRankPool },
                                shape = RoundedCornerShape(10.dp),
                                color = if (showRankPool) ArenaGold.copy(alpha = 0.2f) else MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, if (showRankPool) ArenaGold else arenaColors.cardBorder),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                ) {
                                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = ArenaGold, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("র‍্যাংক পুরস্কার", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ArenaGold)
                                }
                            }
                        }

                        AnimatedVisibility(visible = showRankPool) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, ArenaGold.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text("র‍্যাংক অনুযায়ী পুরস্কার (৳)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ArenaGold)
                                        if (isBr) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                listOf(3, 5).forEach { count ->
                                                    val picked = rankCount == count
                                                    Surface(
                                                        onClick = { rankCount = count },
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = if (picked) ArenaOrange else MaterialTheme.colorScheme.surface,
                                                        modifier = Modifier.heightIn(min = 48.dp),
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                                            Text("Top $count", style = MaterialTheme.typography.labelSmall, color = if (picked) Color.White else MaterialTheme.colorScheme.onSurface)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        for (pos in 1..rankCount) {
                                            OutlinedTextField(
                                                value = rankPrizeInputs[pos].orEmpty(),
                                                onValueChange = { rankPrizeInputs[pos] = it.filter(Char::isDigit).take(6) },
                                                label = { Text(if (pos == 1) "#1" else "#$pos") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                modifier = Modifier.width(86.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Table Header Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("প্লেয়ারের নাম", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                            Text("কিল", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ArenaCyan, modifier = Modifier.width(62.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("পজিশন", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ArenaGold, modifier = Modifier.width(68.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("মোট ৳", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = arenaColors.accentGreen, modifier = Modifier.width(56.dp))
                        }
                    }

                    // Simple, fast virtualized list of ALL joined players
                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = false),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (filteredParticipants.isEmpty()) {
                            item(key = "empty_filter") {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.background,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("কোনো প্লেয়ার পাওয়া যায়নি", style = MaterialTheme.typography.bodySmall)
                                        TextButton(onClick = {
                                            searchQuery = ""
                                            activeFilter = SimpleSettlementFilter.ALL
                                        }) { Text("সবাই দেখান") }
                                    }
                                }
                            }
                        }

                        items(items = filteredParticipants, key = { it.userId }) { p ->
                            val teamMembers = remember(p.userId, p.teamNames, p.slotCount, p.gamerTag) { teamMembersFor(p) }
                            val isTeamEntry = teamMembers.size > 1
                            val teamLabel = when {
                                teamMembers.size >= 3 || p.slotCount >= 3L -> "SQUAD"
                                isTeamEntry -> "DUO"
                                else -> null
                            }

                            if (isTeamEntry) {
                                val settlement = buildSettlementFor(p)
                                val teamKills = settlement.kills
                                val teamRank = settlement.rankPosition
                                val teamTotal = (settlement.killBonusOverride ?: 0L) + settlement.rankPrize

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (p.settled) arenaColors.accentGreenContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.background,
                                    border = BorderStroke(
                                        width = 1.2.dp,
                                        color = when {
                                            p.settled -> arenaColors.accentGreen.copy(alpha = 0.55f)
                                            teamRank > 0 -> ArenaGold.copy(alpha = 0.7f)
                                            teamTotal > 0L -> ArenaCyan.copy(alpha = 0.6f)
                                            else -> arenaColors.cardBorder
                                        },
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("team_settlement_card_${p.userId}"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                ) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = ArenaCyan.copy(alpha = 0.16f),
                                                        border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.45f)),
                                                    ) {
                                                        Text(
                                                            text = teamLabel ?: "TEAM",
                                                            color = ArenaCyan,
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontFamily = JetBrainsMonoFamily,
                                                                fontSize = 9.sp,
                                                                fontWeight = FontWeight.Bold,
                                                            ),
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                        )
                                                    }
                                                    Text(
                                                        text = "#${p.slotNumber} · ${teamMembers.joinToString(" + ")}",
                                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false),
                                                    )
                                                }
                                                Text(
                                                    text = if (p.settled) {
                                                        "পেইড · কিল ${p.paidKills}" + if (p.paidRank > 0) " · #${p.paidRank}" else ""
                                                    } else {
                                                        "একসাথে টিম (${teamMembers.size} জন) · প্রতিটি প্লেয়ারে আলাদা পুরস্কার"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (p.settled) arenaColors.accentGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (p.settled || teamTotal > 0L) arenaColors.accentGreen.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                                            ) {
                                                Text(
                                                    text = "মোট ৳${if (p.settled) p.paidAmount else teamTotal}",
                                                    color = if (p.settled || teamTotal > 0L) arenaColors.accentGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontFamily = JetBrainsMonoFamily,
                                                        fontWeight = FontWeight.ExtraBold,
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                )
                                            }
                                        }

                                        if (p.settled && p.memberResults.isNotEmpty()) {
                                            p.memberResults.forEachIndexed { mIdx, m ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Text(
                                                        text = "${mIdx + 1}. ${m.name}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        modifier = Modifier.weight(1f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                    Text(
                                                        text = "${m.kills} কিল" + if (m.rank > 0) " · #${m.rank}" else "",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                    Spacer(Modifier.width(10.dp))
                                                    Text(
                                                        text = "৳${m.reward}",
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontFamily = JetBrainsMonoFamily,
                                                            fontWeight = FontWeight.Bold,
                                                        ),
                                                        color = arenaColors.accentGreen,
                                                    )
                                                }
                                            }
                                        } else if (!p.settled) {
                                            val liveMembers = buildMemberSettlements(p)
                                            teamMembers.forEachIndexed { idx, memberName ->
                                                val key = memberKey(p.userId, idx)
                                                val mKillsText = memberKillsMap[key] ?: ""
                                                val mPosText = memberPosMap[key] ?: ""
                                                val computedMember = liveMembers.getOrNull(idx)
                                                val curMemberRewardText = memberRewardOverrideMap[key]
                                                    ?: (computedMember?.reward ?: 0L).toString()

                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
                                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Text(
                                                        text = "${idx + 1}. $memberName",
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f),
                                                    )
                                                    Spacer(Modifier.width(4.dp))
                                                    OutlinedTextField(
                                                        value = mKillsText,
                                                        onValueChange = { raw ->
                                                            memberKillsMap[key] = raw.filter(Char::isDigit).take(3)
                                                            memberRewardOverrideMap.remove(key)
                                                        },
                                                        placeholder = { Text("কিল") },
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                        singleLine = true,
                                                        modifier = Modifier.width(58.dp),
                                                    )
                                                    Spacer(Modifier.width(4.dp))
                                                    OutlinedTextField(
                                                        value = mPosText,
                                                        onValueChange = { raw ->
                                                            val digits = raw.filter(Char::isDigit).take(1)
                                                            val parsed = digits.toIntOrNull()
                                                            if (digits.isEmpty() || parsed == 0 || (parsed != null && parsed in 1..rankCount)) {
                                                                for (i in teamMembers.indices) {
                                                                    val tKey = memberKey(p.userId, i)
                                                                    memberPosMap[tKey] = digits
                                                                    memberRewardOverrideMap.remove(tKey)
                                                                }
                                                            }
                                                        },
                                                        placeholder = { Text("#") },
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                        singleLine = true,
                                                        modifier = Modifier.width(52.dp),
                                                    )
                                                    Spacer(Modifier.width(4.dp))
                                                    OutlinedTextField(
                                                        value = curMemberRewardText,
                                                        onValueChange = { raw ->
                                                            memberRewardOverrideMap[key] = raw.filter(Char::isDigit).take(6)
                                                        },
                                                        label = { Text("৳") },
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                        singleLine = true,
                                                        modifier = Modifier.width(74.dp),
                                                    )
                                                }
                                            }
                                            val rankBanner = if (teamRank > 0) " · #$teamRank (৳${rankPrizeFor(teamRank)})" else ""
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text = "টিম কিল: $teamKills$rankBanner · মোট: ৳$teamTotal",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                OutlinedButton(
                                                    onClick = {
                                                        val s = buildSettlementFor(p)
                                                        onPaySingle(
                                                            p,
                                                            s.kills,
                                                            s.killBonusOverride,
                                                            s.rankPosition,
                                                            s.rankPrize,
                                                            s.memberSettlements,
                                                        ) {}
                                                    },
                                                    enabled = !isBusy,
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier.heightIn(min = 48.dp),
                                                ) {
                                                    Text("টিম পে ৳$teamTotal", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                val curKillsText = killsTextMap[p.userId] ?: ""
                                val curPosText = posTextMap[p.userId] ?: ""
                                val curKills = (curKillsText.toLongOrNull() ?: 0L).coerceIn(0L, 100L)
                                val curRank = parseRank(p.userId)
                                val autoKillMoney = curKills * tournament.perKill.coerceAtLeast(0L)
                                val curKillMoney = killMoneyOverrideMap[p.userId]?.toLongOrNull()?.coerceAtLeast(0L) ?: autoKillMoney
                                val curRankPrize = if (curRank > 0) {
                                    rankPrizeOverrideMap[p.userId]?.toLongOrNull()?.coerceAtLeast(0L)
                                        ?: (rankPrizeInputs[curRank]?.toLongOrNull() ?: 0L).coerceAtLeast(0L)
                                } else {
                                    0L
                                }
                                val rowTotal = curKillMoney + curRankPrize
                                val showCustom = expandedCustomMap[p.userId] == true

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (p.settled) arenaColors.accentGreenContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.background,
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = when {
                                            p.settled -> arenaColors.accentGreen.copy(alpha = 0.5f)
                                            curRank > 0 -> ArenaGold.copy(alpha = 0.65f)
                                            curKills > 0L -> ArenaCyan.copy(alpha = 0.45f)
                                            else -> arenaColors.cardBorder
                                        },
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            // Slot + Player Name
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "#${p.slotNumber} · ${p.gamerTag.ifBlank { "PLAYER" }}",
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                if (p.settled) {
                                                    Text(
                                                        text = "পেইড · কিল ${p.paidKills}" + if (p.paidRank > 0) " · #${p.paidRank}" else "",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = arenaColors.accentGreen,
                                                    )
                                                }
                                            }

                                            if (p.settled) {
                                                Surface(shape = RoundedCornerShape(8.dp), color = arenaColors.accentGreen) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                    ) {
                                                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text("৳${p.paidAmount}", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                                    }
                                                }
                                            } else {
                                                OutlinedTextField(
                                                    value = curKillsText,
                                                    onValueChange = { raw ->
                                                        val digits = raw.filter(Char::isDigit).take(3)
                                                        killsTextMap[p.userId] = digits
                                                        killMoneyOverrideMap.remove(p.userId)
                                                    },
                                                    placeholder = { Text("0") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    singleLine = true,
                                                    modifier = Modifier.width(62.dp),
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                OutlinedTextField(
                                                    value = curPosText,
                                                    onValueChange = { raw ->
                                                        val digits = raw.filter(Char::isDigit).take(1)
                                                        val parsed = digits.toIntOrNull()
                                                        if (digits.isEmpty() || parsed == 0 || (parsed != null && parsed in 1..rankCount)) {
                                                            if (parsed != null && parsed in 1..rankCount) {
                                                                posTextMap.entries
                                                                    .firstOrNull { it.key != p.userId && it.value == digits }
                                                                    ?.key
                                                                    ?.let { prev -> posTextMap.remove(prev) }
                                                            }
                                                            posTextMap[p.userId] = digits
                                                            rankPrizeOverrideMap.remove(p.userId)
                                                        }
                                                    },
                                                    placeholder = { Text("0") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    singleLine = true,
                                                    modifier = Modifier.width(68.dp),
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Surface(
                                                    onClick = { expandedCustomMap[p.userId] = !showCustom },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (rowTotal > 0L) arenaColors.accentGreen.copy(alpha = 0.14f) else ArenaOrange.copy(alpha = 0.10f),
                                                    border = BorderStroke(1.dp, if (rowTotal > 0L) arenaColors.accentGreen.copy(alpha = 0.4f) else ArenaOrange.copy(alpha = 0.35f)),
                                                    modifier = Modifier.width(64.dp).heightIn(min = 48.dp),
                                                ) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center,
                                                        modifier = Modifier.padding(horizontal = 4.dp),
                                                    ) {
                                                        Text(
                                                            text = "৳$rowTotal",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                            color = if (rowTotal > 0L) arenaColors.accentGreen else ArenaOrange,
                                                            maxLines = 1,
                                                        )
                                                        Text(
                                                            text = if (showCustom) "বন্ধ" else "পে",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                                            color = if (rowTotal > 0L) arenaColors.accentGreen else ArenaOrange,
                                                            maxLines = 1,
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        AnimatedVisibility(visible = !p.settled && showCustom) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                OutlinedTextField(
                                                    value = killMoneyOverrideMap[p.userId] ?: autoKillMoney.toString(),
                                                    onValueChange = { killMoneyOverrideMap[p.userId] = it.filter(Char::isDigit).take(6) },
                                                    label = { Text("কিল ৳") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    singleLine = true,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                if (curRank > 0) {
                                                    OutlinedTextField(
                                                        value = rankPrizeOverrideMap[p.userId] ?: curRankPrize.toString(),
                                                        onValueChange = { rankPrizeOverrideMap[p.userId] = it.filter(Char::isDigit).take(6) },
                                                        label = { Text("র‍্যাংক #$curRank ৳") },
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                        singleLine = true,
                                                        modifier = Modifier.weight(1f),
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = { onPaySingle(p, curKills, curKillMoney, curRank, curRankPrize, emptyList()) {} },
                                                    enabled = !isBusy,
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier.heightIn(min = 48.dp),
                                                ) {
                                                    Text("একক পে", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = arenaColors.cardBorder)

                    // Simple Bottom Bar
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "বাকি ${unsettledParticipants.size} জন · কিল ${summaryStats.totalKills}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "মোট পেমেন্ট: ৳${summaryStats.pendingPayout}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = arenaColors.accentGreen,
                            )
                        }
                        if (unsettledParticipants.isEmpty()) {
                            Button(
                                onClick = onMarkCompleted,
                                enabled = !isBusy,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = arenaColors.accentGreen),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("bulk_mark_completed_btn"),
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("ম্যাচ সম্পন্ন করুন", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { showConfirmBulkDialog = true },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("bulk_publish_all_btn"),
                            ) {
                                Icon(Icons.Rounded.DoneAll, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isBusy) "সেভ হচ্ছে..." else "রেজাল্ট সেভ ও পেমেন্ট দিন",
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showConfirmBulkDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmBulkDialog = false },
            icon = { Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ArenaGold) },
            title = { Text("রেজাল্ট পাবলিশ নিশ্চিত করুন") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("ম্যাচ #${tournament.matchCode} (${tournament.title})")
                    Text("• মোট বাকি প্লেয়ার: ${unsettledParticipants.size} জন")
                    Text("• র‍্যাংক পজিশন দেওয়া হয়েছে: ${summaryStats.rankHolders} জনকে")
                    Text("• মোট কিল: ${summaryStats.totalKills}")
                    Text(
                        text = "• মোট পেমেন্ট: ৳${summaryStats.pendingPayout}",
                        fontWeight = FontWeight.Bold,
                        color = arenaColors.accentGreen,
                    )
                    Text(
                        text = "যাদের ০ কিল ও কোনো পজিশন নেই তাদের ৳০ থাকবে, শুধু রেজাল্ট সেভ হবে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmBulkDialog = false
                        val batchInputs = unsettledParticipants.map { buildSettlementFor(it) }
                        onSettle(batchInputs)
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                    modifier = Modifier.testTag("confirm_bulk_publish_btn"),
                ) {
                    Text("হ্যাঁ, পাবলিশ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmBulkDialog = false }) { Text("বাতিল") }
            },
        )
    }
}

private data class SimpleSummaryStats(
    val totalKills: Long,
    val pendingPayout: Long,
    val rankHolders: Int,
)

@Composable
private fun SimpleMiniStat(
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = tint, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun NoJoinedParticipantsContent(
    tournament: Tournament,
    allUsers: List<UserProfile>,
    isBusy: Boolean,
    onAwardDirectWinner: (UserProfile, Long, Long, () -> Unit) -> Unit,
    onMarkCompleted: () -> Unit,
    onDismiss: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var userSearch by remember(tournament.id) { mutableStateOf("") }
    var selectedWinner by remember(tournament.id) { mutableStateOf<UserProfile?>(null) }
    var prizeInput by remember(tournament.id) { mutableStateOf(tournament.totalPrize.coerceAtLeast(0L).toString()) }
    var killsInput by remember(tournament.id) { mutableStateOf("0") }

    val matchingUsers = remember(allUsers, userSearch) {
        val q = userSearch.trim()
        val list = if (q.isEmpty()) allUsers else allUsers.filter {
            it.gamerTag.contains(q, ignoreCase = true) ||
                it.displayName.contains(q, ignoreCase = true) ||
                it.freeFireUid.contains(q, ignoreCase = true)
        }
        list.take(20)
    }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ArenaOrange.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, ArenaOrange.copy(alpha = 0.35f)),
            modifier = Modifier.size(48.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Groups,
                    contentDescription = null,
                    tint = ArenaOrange,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Text(
            text = "রোস্টার পাওয়া যায়নি / সরাসরি উইনার দিন",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        )
        Text(
            text = "ম্যাচ #${tournament.matchCode}-এ জয়েন করা প্লেয়ার তালিকা পাওয়া যায়নি অথবা ম্যানুয়ালি উইনার সেট করতে চান—নিচ থেকে সরাসরি প্লেয়ার সিলেক্ট করে উইনিং প্রাইজ দিতে পারবেন।",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )

        if (allUsers.isNotEmpty()) {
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
                    Text(
                        text = "সরাসরি উইনার সিলেক্ট করুন",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = ArenaGold,
                    )
                    OutlinedTextField(
                        value = userSearch,
                        onValueChange = { userSearch = it },
                        placeholder = { Text("প্লেয়ারের গেম নাম লিখে খুঁজুন...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("direct_winner_search"),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        matchingUsers.take(6).forEach { user ->
                            val isSelected = selectedWinner?.userId == user.userId
                            Surface(
                                onClick = { selectedWinner = user },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) arenaColors.accentGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, if (isSelected) arenaColors.accentGreen else arenaColors.cardBorder),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = user.gamerTag.ifBlank { user.displayName.ifBlank { "Player" } },
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = if (isSelected) "নির্বাচিত" else "সিলেক্ট",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) arenaColors.accentGreen else ArenaCyan,
                                    )
                                }
                            }
                        }
                    }

                    selectedWinner?.let { picked ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = prizeInput,
                                onValueChange = { prizeInput = it.filter(Char::isDigit).take(6) },
                                label = { Text("উইনিং প্রাইজ (৳)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1.2f),
                            )
                            OutlinedTextField(
                                value = killsInput,
                                onValueChange = { killsInput = it.filter(Char::isDigit).take(3) },
                                label = { Text("কিল") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.8f),
                            )
                        }
                        Button(
                            onClick = {
                                val amt = prizeInput.toLongOrNull() ?: 0L
                                val k = killsInput.toLongOrNull() ?: 0L
                                onAwardDirectWinner(picked, amt, k) {}
                            },
                            enabled = !isBusy && (prizeInput.toLongOrNull() ?: 0L) > 0L,
                            colors = ButtonDefaults.buttonColors(containerColor = arenaColors.accentGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("direct_winner_award_btn"),
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("${picked.gamerTag}-কে ৳${prizeInput.ifBlank { "0" }} উইনিং দিন", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Button(
            onClick = onMarkCompleted,
            enabled = !isBusy,
            colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("empty_roster_complete_match_btn"),
        ) {
            Text("কোনো পেমেন্ট ছাড়াই ম্যাচ সম্পন্ন করুন")
        }
        OutlinedButton(
            onClick = onDismiss,
            enabled = !isBusy,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            Text("বন্ধ করুন")
        }
    }
}
