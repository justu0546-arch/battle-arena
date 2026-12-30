package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ArenaCatalog
import com.example.data.model.LeaderboardEntry
import com.example.data.model.MatchRegistration
import com.example.data.model.SupportMessage
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.data.model.UserProfile
import com.example.ui.components.ArenaSubTopBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LiveMatchCountdownPill
import com.example.ui.components.arenaCyberBackdrop
import com.example.ui.theme.ArenaAmberPillBg
import com.example.ui.theme.ArenaAmberPillText
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.LocalArenaColors

@Composable
fun ShopScreen(
    notifyEnabled: Boolean,
    isBusy: Boolean,
    onToggleNotify: (Boolean) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(arenaColors.isDark),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header matching reference Esports Store screenshot
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ই-স্পোর্টস শপ",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "দ্রুত ডায়মন্ড টপ-আপ ও গেম পাস",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, arenaColors.cardBorder),
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.ShoppingBag, contentDescription = "শপ", tint = ArenaOrange, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }

        // Rocket Coming Soon Hero Card matching reference screenshot
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, arenaColors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x40FF5A1F),
                                    Color.Transparent,
                                )
                            )
                        )
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(ArenaOrange),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RocketLaunch,
                            contentDescription = "Coming soon",
                            tint = Color.White,
                            modifier = Modifier.size(42.dp),
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0x33D97706),
                        border = BorderStroke(1.dp, arenaColors.accentGold.copy(alpha = 0.5f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = arenaColors.accentGold, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "কাজ চলছে",
                                color = arenaColors.accentGold,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "এই ফিচারটি শীঘ্রই আসছে!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "সবার আগে সাশ্রয়ী দামে ফ্রি ফায়ার ডায়মন্ড ও গেম পাস অটো টপ-আপ সুবিধা চালু করা হচ্ছে!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ShopFeatureChip(Icons.Rounded.Bolt, arenaColors.accentGold, "তাৎক্ষণিক ডেলিভারি")
                        ShopFeatureChip(Icons.Rounded.VerifiedUser, arenaColors.accentGreen, "১০০% নিরাপদ")
                    }
                    Spacer(Modifier.height(8.dp))
                    ShopFeatureChip(Icons.Rounded.CardGiftcard, Color(0xFFEC4899), "সেরা অফার")
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = { onToggleNotify(!notifyEnabled) },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (notifyEnabled) Color(0xFF0FA958) else ArenaOrange,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("shop_notify_button"),
                    ) {
                        Icon(
                            imageVector = if (notifyEnabled) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (notifyEnabled) "লঞ্চ অ্যালার্ট চালু আছে!" else "চালু হলে আমাকে জানান",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        // Upcoming Catalog Preview
        item {
            Text(
                text = "আসন্ন প্যাক সমূহ",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        items(ArenaCatalog.shopPreviews.chunked(2)) { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { pack ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, arenaColors.cardBorder),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(22.dp))
                            Text(pack.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(pack.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("৳${pack.priceBdt}", color = ArenaOrange, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(pack.tag, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ShopFeatureChip(icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, label: String) {
    val arenaColors = LocalArenaColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, arenaColors.cardBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun LeaderboardScreen(
    entries: List<LeaderboardEntry>,
    onBack: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = MONTHLY, 1 = LIFETIME
    val sorted = remember(entries, selectedTab) {
        entries
            .filter {
                if (selectedTab == 0) it.monthlyEarnings > 0L || it.monthlyMatches > 0L
                else it.lifetimeEarnings > 0L || it.lifetimeMatches > 0L
            }
            .sortedWith(
                compareByDescending<LeaderboardEntry> {
                    if (selectedTab == 0) it.monthlyEarnings else it.lifetimeEarnings
                }.thenByDescending {
                    if (selectedTab == 0) it.monthlyMatches else it.lifetimeMatches
                }.thenBy { it.gamerTag.lowercase() }
            )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(arenaColors.isDark)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        ArenaSubTopBar(title = "লিডারবোর্ড", onBack = onBack)

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, arenaColors.cardBorder),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                listOf("মাসিক", "সর্বকালের").forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (active) ArenaOrange else Color.Transparent)
                            .clickable { selectedTab = idx }
                            .testTag("leaderboard_tab_$idx"),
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

        Spacer(Modifier.height(14.dp))

        if (sorted.isEmpty()) {
            Box(modifier = Modifier.padding(16.dp)) {
                EmptyStateCard(
                    icon = Icons.Rounded.EmojiEvents,
                    title = "র‍্যাংকিং এখনো খালি",
                    subtitle = "প্লেয়াররা টুর্নামেন্ট জিতে পুরস্কার পেলে রিয়েল-টাইম লিডারবোর্ড এখানে আপডেট হবে।",
                )
            }
        } else {
            val top = sorted.first()
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ArenaOrange,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = "শীর্ষ প্লেয়ার", tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("টপ প্লেয়ার #১", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                Text(top.gamerTag.ifBlank { "PLAYER" }, color = Color.White, style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    text = "${if (selectedTab == 0) top.monthlyMatches else top.lifetimeMatches}টি ম্যাচ খেলেছে",
                                    color = Color.White.copy(alpha = 0.9f),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            Text(
                                text = "৳${if (selectedTab == 0) top.monthlyEarnings else top.lifetimeEarnings}",
                                color = Color.White,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
                itemsIndexed(sorted, key = { _, item -> item.userId }) { index, entry ->
                    val earnings = if (selectedTab == 0) entry.monthlyEarnings else entry.lifetimeEarnings
                    val matches = if (selectedTab == 0) entry.monthlyMatches else entry.lifetimeMatches
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, arenaColors.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "#${index + 1}",
                                color = if (index < 3) ArenaOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(38.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.gamerTag.ifBlank { "PLAYER" }, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                Text("$matches ম্যাচ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("৳$earnings", color = arenaColors.accentGreen, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MyJoinedMatchesScreen(
    registrations: List<MatchRegistration>,
    tournaments: List<Tournament>,
    onCopyToast: (String) -> Unit,
    onBack: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val clipboard = LocalClipboardManager.current
    val tournamentsByCode = remember(tournaments) {
        tournaments.associateBy { it.matchCode }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(arenaColors.isDark)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        ArenaSubTopBar(title = "আমার জয়েন করা ম্যাচ", onBack = onBack)

        if (registrations.isEmpty()) {
            Box(modifier = Modifier.padding(16.dp)) {
                EmptyStateCard(
                    icon = Icons.Rounded.SportsEsports,
                    title = "এখনো কোনো ম্যাচে জয়েন করেননি",
                    subtitle = "হোম থেকে ফ্রি ফায়ার বা ই-ফুটবল টুর্নামেন্টে জয়েন করলে আপনার স্লট, রুম আইডি ও পাসওয়ার্ড এখানে দেখতে পাবেন।",
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(registrations, key = { it.id }) { reg ->
                    val liveTournament = tournamentsByCode[reg.matchId]
                    val liveRoomId = liveTournament?.roomId?.ifBlank { reg.roomId } ?: reg.roomId
                    val liveRoomPass = liveTournament?.roomPassword?.ifBlank { reg.roomPassword } ?: reg.roomPassword
                    val liveSchedule = liveTournament?.scheduleLabel?.ifBlank { reg.scheduleLabel } ?: reg.scheduleLabel
                    val liveStartAt = liveTournament?.startAtMillis?.takeIf { it > 0L } ?: reg.startAtMillis
                    val liveStatus = liveTournament?.parsedStatus ?: TournamentStatus.OPEN

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, arenaColors.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = RoundedCornerShape(8.dp), color = ArenaOrange) {
                                    Text(
                                        "#${reg.matchId}",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(reg.matchTitle, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Surface(shape = RoundedCornerShape(8.dp), color = ArenaAmberPillBg) {
                                    Text(
                                        if (reg.slotCount > 1) "স্লট #${reg.slotNumber} · ${reg.slotCount} স্লট" else "স্লট #${reg.slotNumber}",
                                        color = ArenaAmberPillText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${reg.mapName} · ${reg.matchType} · $liveSchedule",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(Modifier.width(8.dp))
                                LiveMatchCountdownPill(startAtMillis = liveStartAt, status = liveStatus)
                            }
                            Text(
                                text = "Game ID Name: ${reg.inGameName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ArenaAmberPillBg,
                                border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "⚠ সতর্কতা: যেই স্লটে (#${reg.slotNumber}) জয়েন করেছেন, অবশ্যই সেই স্লটেই থাকতে হবে — নয়তো কিক মারা হবে!",
                                    color = ArenaAmberPillText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.background,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                if (liveRoomId.isBlank()) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Rounded.Key, contentDescription = null, tint = arenaColors.accentGold, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            "ম্যাচ স্টার্ট হওয়ার ৫ মিনিট আগে রুম আইডি ও পাসওয়ার্ড পেয়ে যাবেন।",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = arenaColors.accentGold,
                                        )
                                    }
                                } else {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("রুম আইডি: $liveRoomId", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                            IconButton(onClick = {
                                                clipboard.setText(AnnotatedString(liveRoomId))
                                                onCopyToast("রুম আইডি কপি হয়েছে!")
                                            }) {
                                                Icon(Icons.Rounded.ContentCopy, contentDescription = "রুম আইডি কপি", tint = ArenaOrange, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("পাসওয়ার্ড: ${liveRoomPass.ifBlank { "নেই" }}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                            if (liveRoomPass.isNotBlank()) {
                                                IconButton(onClick = {
                                                    clipboard.setText(AnnotatedString(liveRoomPass))
                                                    onCopyToast("পাসওয়ার্ড কপি হয়েছে!")
                                                }) {
                                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "পাসওয়ার্ড কপি", tint = ArenaOrange, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReferEarnScreen(
    profile: UserProfile?,
    onCopyToast: (String) -> Unit,
    onBack: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val code = profile?.referralCode ?: "BA00000"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(arenaColors.isDark)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        ArenaSubTopBar(title = "Refer & Invite Squad", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, arenaColors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(arenaColors.accentGreenContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = arenaColors.accentGreen, modifier = Modifier.size(36.dp))
                    }
                    Text("বন্ধুদের Battle Arena-তে আমন্ত্রণ জানান", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                    Text(
                        "আপনার ইউনিক ইনভাইট কোডটি স্কোয়াডমেটদের সাথে শেয়ার করুন যাতে তারা একসাথে টুর্নামেন্ট রুমে খেলতে পারে। (রেফার করার জন্য কোনো ক্যাশ বোনাস যোগ হয় না — ৳0)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.5.dp, ArenaOrange),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = code,
                                style = MaterialTheme.typography.headlineMedium,
                                color = ArenaOrange,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = {
                                clipboard.setText(AnnotatedString(code))
                                onCopyToast("রেফারেল কোড $code কপি হয়েছে!")
                            }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "কোড কপি", tint = ArenaOrange)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(code))
                                onCopyToast("রেফারেল কোড $code কপি হয়েছে!")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("কোড কপি")
                        }
                        Button(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, "Battle Arena ফ্রি ফায়ার ও ই-ফুটবল টুর্নামেন্টে জয়েন করুন! আমার কোড ব্যবহার করুন: $code")
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Battle Arena শেয়ার করুন"))
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("শেয়ার করুন")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SupportChatScreen(
    messages: List<SupportMessage>,
    playerTag: String,
    isBusy: Boolean,
    telegramSupportUrl: String = "",
    onOpenTelegram: () -> Unit = {},
    onBack: () -> Unit,
    onSendMessage: (String, String, () -> Unit) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var selectedCategory by remember { mutableStateOf("Payment") }
    var text by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(arenaColors.isDark)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        ArenaSubTopBar(title = "অ্যাডমিন সাপোর্ট চ্যাট", onBack = onBack)

        if (telegramSupportUrl.isNotBlank()) {
            Surface(
                onClick = onOpenTelegram,
                shape = RoundedCornerShape(14.dp),
                color = arenaColors.accentGreenContainer,
                border = BorderStroke(1.dp, arenaColors.accentGreen.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = arenaColors.accentGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "টেলিগ্রাম ২৪/৭ কাস্টমার সাপোর্ট ওপেন করুন",
                        color = arenaColors.accentGreen,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                "Payment" to "পেমেন্ট",
                "Room ID" to "রুম আইডি",
                "Match Issue" to "ম্যাচ সমস্যা",
                "General" to "সাধারণ",
            ).forEach { (catKey, catLabel) ->
                val active = selectedCategory == catKey
                Surface(
                    onClick = { selectedCategory = catKey },
                    shape = RoundedCornerShape(20.dp),
                    color = if (active) ArenaOrange else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (active) ArenaOrange else arenaColors.cardBorder),
                    modifier = Modifier.height(48.dp),
                ) {
                    Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                        Text(catLabel, color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (messages.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Shield,
                        title = "Battle Arena লাইভ সাপোর্ট",
                        subtitle = "ডিপোজিট, উইথড্র, রুম আইডি বা ম্যাচ সংক্রান্ত যেকোনো সমস্যার মেসেজ পাঠান। অ্যাডমিনের উত্তর সাথে সাথেই এখানে পাবেন।",
                    )
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    val isAdminReply = msg.sender.equals("SUPPORT", true)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isAdminReply) Arrangement.Start else Arrangement.End,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isAdminReply) MaterialTheme.colorScheme.surface else ArenaOrange,
                            border = if (isAdminReply) BorderStroke(1.dp, arenaColors.cardBorder) else null,
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    text = if (isAdminReply) "অ্যাডমিন · ${msg.category}" else "$playerTag · ${msg.category}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = if (isAdminReply) ArenaOrange else Color.White.copy(alpha = 0.85f),
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = msg.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isAdminReply) MaterialTheme.colorScheme.onSurface else Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.take(400) },
                placeholder = { Text("আপনার মেসেজ লিখুন...") },
                modifier = Modifier.weight(1f).testTag("support_input"),
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    val toSend = text.trim()
                    if (toSend.isNotEmpty()) {
                        onSendMessage(selectedCategory, toSend) { text = "" }
                    }
                },
                enabled = !isBusy && text.trim().isNotEmpty(),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.size(48.dp).testTag("support_send_button"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "পাঠান")
            }
        }
    }
}

@Composable
fun TermsScreen(onBack: () -> Unit) {
    val arenaColors = LocalArenaColors.current
    val sections = listOf(
        "১. স্লট নিয়ম ও ফেয়ার প্লে" to "প্রতিটি বিআর ও কাস্টম ম্যাচে যেই নাম্বার স্লটে জয়েন দিবে, কাস্টম রুমে ঠিক সেই নাম্বার স্লটেই থাকতে হবে — অন্য স্লটে বসলে কিক দেওয়া হবে। হ্যাক, স্ক্রিপ্ট, মোবাইল-অনলি রুমে এমুলেটর ব্যবহার বা সোলো ম্যাচে টিম-আপ করলে অ্যাকাউন্ট ব্যান করা হবে।",
        "২. রুমের গোপনীয়তা ও প্রাইভেসি" to "ম্যাচ শুরুর ৫ মিনিট আগে জয়েন করা প্লেয়ারদের রুম আইডি ও পাসওয়ার্ড দেওয়া হয়। ম্যাচে জয়েন না করলে রুম আইডি, পাসওয়ার্ড বা প্লেয়ার তালিকা দেখা যাবে না।",
        "৩. ডিপোজিট ও উইথড্র নিয়ম" to "ডিপোজিট মানি দিয়ে শুধুমাত্র ম্যাচে জয়েন করা যাবে — এটি কখনো উইথড্র বা উইনিং ব্যালেন্সে ট্রান্সফার করা যাবে না। উইনিং মানি দিয়ে ম্যাচ জয়েন ও উইথড্র দুটিই করা যাবে (সর্বনিম্ন ডিপোজিট ৳৫০, সর্বনিম্ন উইথড্র ৳১০০)।",
        "৪. রিয়েল প্লেয়ার ও রেজাল্ট" to "সকল টুর্নামেন্টের ফলাফল, সাম্প্রতিক জয় ও লিডারবোর্ড শুধুমাত্র ভেরিফাইড আসল প্লেয়ারদের খেলার ওপর ভিত্তি করে আপডেট হয়।",
        "৫. সাপোর্ট ও অভিযোগ" to "যেকোনো TrxID, উইথড্র বা ম্যাচ সংক্রান্ত সমস্যার জন্য ম্যাচ কোড বা TrxID সহ ২৪/৭ অ্যাডমিন সাপোর্টে যোগাযোগ করুন।",
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(arenaColors.isDark)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        ArenaSubTopBar(title = "শর্তাবলী ও নিয়মকানুন", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(sections) { (title, body) ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, arenaColors.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, color = ArenaOrange, fontWeight = FontWeight.Bold)
                        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
