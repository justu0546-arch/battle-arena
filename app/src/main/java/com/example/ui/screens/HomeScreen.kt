package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Dialog
import kotlin.math.absoluteValue
import com.example.R
import com.example.data.ArenaCatalog
import com.example.data.ArenaCatalog.localizedBadge
import com.example.data.ArenaCatalog.localizedCtaLabel
import com.example.data.ArenaCatalog.localizedSubtitle
import com.example.data.ArenaCatalog.localizedTitle
import com.example.data.LocalArenaLanguage
import com.example.data.arenaStr
import com.example.data.model.RecentWin
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.ui.components.ArenaLocalImage
import com.example.ui.components.ArenaLogoBadge
import com.example.ui.components.ArenaNotificationHeaderButton
import com.example.ui.components.BattleArenaWordmark
import com.example.ui.components.BouncyArenaSurface
import com.example.ui.components.FloatingSupportBadge
import com.example.ui.components.LivePulseDot
import com.example.ui.components.WalletBalancePill
import com.example.ui.components.arenaCyberBackdrop
import com.example.ui.theme.ArenaCyan
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.BkashPink
import com.example.ui.theme.LocalArenaColors
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.RocketPurple
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    balance: Long,
    isDarkTheme: Boolean,
    tournaments: List<Tournament>,
    recentWins: List<RecentWin>,
    announcement: String,
    isAdmin: Boolean,
    pendingRequestsCount: Int,
    notificationsEnabled: Boolean,
    unreadNotificationsCount: Int = 0,
    openDealsCount: Int = 0,
    banned: Boolean = false,
    banReason: String = "",
    depositGuideVideoUrl: String = "",
    onToggleTheme: () -> Unit,
    onWalletClick: () -> Unit,
    onOpenFreeFireModes: () -> Unit,
    onOpenEFootballModes: () -> Unit = {},
    onOpenVideoUrl: (String) -> Unit = {},
    onOpenLeaderboard: () -> Unit,
    onOpenMatchDeals: () -> Unit = {},
    onOpenVideoReport: () -> Unit = {},
    onOpenSupport: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAdmin: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val lang = LocalArenaLanguage.current
    val heroSlides = ArenaCatalog.heroSlides
    val slideCount = heroSlides.size.coerceAtLeast(1)
    val virtualPageCount = slideCount * 400
    val initialVirtualPage = remember(slideCount) {
        val mid = virtualPageCount / 2
        mid - (mid % slideCount)
    }
    val pagerState = rememberPagerState(
        initialPage = initialVirtualPage,
        pageCount = { virtualPageCount },
    )
    val ffLiveCount = remember(tournaments) {
        tournaments.count {
            !ArenaCatalog.isEFootballMode(it.modeId) &&
                (it.parsedStatus == TournamentStatus.OPEN || it.parsedStatus == TournamentStatus.PLAYING)
        }
    }
    val efLiveCount = remember(tournaments) {
        tournaments.count {
            ArenaCatalog.isEFootballMode(it.modeId) &&
                (it.parsedStatus == TournamentStatus.OPEN || it.parsedStatus == TournamentStatus.PLAYING)
        }
    }
    val liveCount = ffLiveCount + efLiveCount
    var showDepositGuideDialog by remember { mutableStateOf(false) }

    LaunchedEffect(pagerState) {
        while (true) {
            delay(4200L)
            if (!pagerState.isScrollInProgress) {
                pagerState.animateScrollToPage(
                    page = pagerState.currentPage + 1,
                    animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(arenaColors.isDark),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 112.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top Header with Battle Arena Crest Logo
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        ArenaLogoBadge(sizeDp = 34)
                        Spacer(Modifier.width(8.dp))
                        BattleArenaWordmark(fontSize = 19)
                    }
                    Surface(
                        onClick = onToggleTheme,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, arenaColors.cardBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_theme_toggle"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Toggle theme",
                                tint = arenaColors.accentGold,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(7.dp))
                    ArenaNotificationHeaderButton(
                        notificationsEnabled = notificationsEnabled,
                        unreadCount = unreadNotificationsCount,
                        onClick = onOpenNotifications,
                    )
                    Spacer(Modifier.width(7.dp))
                    WalletBalancePill(
                        balance = balance,
                        onClick = onWalletClick,
                    )
                }
            }

            // Pro Esports Live Broadcast HUD Strip
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, arenaColors.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LivePulseDot(color = if (liveCount > 0) arenaColors.accentGreen else ArenaOrange, modifier = Modifier.size(7.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (liveCount > 0) "$liveCount LIVE LOBBIES" else "ARENA READY",
                                color = if (liveCount > 0) arenaColors.accentGreen else ArenaOrange,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ArenaCyan, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "INSTANT DEPOSIT",
                                color = ArenaCyan,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            )
                        }
                        Text(
                            text = "BATTLE ARENA BD",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }

            // Admin Quick Access Banner (verified admin only)
            if (isAdmin) {
                item {
                    BouncyArenaSurface(
                        onClick = onOpenAdmin,
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.2.dp, ArenaOrange.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_admin_panel_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(arenaColors.accentOrangeSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = ArenaOrange, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(arenaStr("অ্যাডমিন কন্ট্রোল প্যানেল", "Admin Control Panel"), style = MaterialTheme.typography.labelLarge, color = ArenaOrange)
                                Text(
                                    text = if (pendingRequestsCount > 0) {
                                        arenaStr("$pendingRequestsCount টি পেন্ডিং রিকোয়েস্ট · পরিচালনা করুন", "$pendingRequestsCount Pending Request(s) · Manage")
                                    } else {
                                        arenaStr("প্লেয়ার ব্যালেন্স, ম্যাচ ও রুম পরিচালনা করুন", "Manage player wallets, matches & rooms")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (pendingRequestsCount > 0) {
                                Surface(shape = CircleShape, color = ArenaOrange) {
                                    Text(
                                        text = pendingRequestsCount.toString(),
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                Spacer(Modifier.width(4.dp))
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ArenaOrange)
                        }
                    }
                }
            }

            // Suspended Account Banner
            if (banned) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = arenaColors.accentRedContainer,
                        border = BorderStroke(1.5.dp, arenaColors.accentRed),
                        modifier = Modifier.fillMaxWidth().testTag("home_banned_banner"),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = arenaColors.accentRed, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("অ্যাকাউন্ট স্থগিত করা হয়েছে", style = MaterialTheme.typography.titleSmall, color = arenaColors.accentRed, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "${banReason.ifBlank { "ফেয়ার-প্লে নীতি লঙ্ঘন" }} — ম্যাচ জয়েন ও উইথড্র বন্ধ আছে।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            OutlinedButton(
                                onClick = onOpenSupport,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, arenaColors.accentRed),
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                            ) {
                                Text("সাপোর্টে যোগাযোগ করুন", color = arenaColors.accentRed)
                            }
                        }
                    }
                }
            }

            // Live Admin Announcement
            if (announcement.isNotBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = arenaColors.accentOrangeSoft,
                        border = BorderStroke(1.dp, ArenaOrange.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Campaign, contentDescription = null, tint = ArenaOrange, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(announcement, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // Futuristic Match Deal Arena & Global Chat Entry Banner
            item {
                val isDark = arenaColors.isDark
                Surface(
                    onClick = onOpenMatchDeals,
                    shape = RoundedCornerShape(18.dp),
                    color = if (isDark) Color(0xE0071832) else Color.White,
                    border = BorderStroke(
                        width = 1.25.dp,
                        brush = Brush.horizontalGradient(
                            listOf(
                                ArenaCyan.copy(alpha = 0.85f),
                                ArenaGold.copy(alpha = 0.80f),
                            ),
                        ),
                    ),
                    shadowElevation = if (isDark) 6.dp else 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_match_deal_banner"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        ArenaCyan.copy(alpha = if (isDark) 0.14f else 0.08f),
                                        Color.Transparent,
                                        ArenaGold.copy(alpha = if (isDark) 0.14f else 0.08f),
                                    ),
                                ),
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MatchDealEmblem(size = 42.dp)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = arenaStr("ম্যাচ ডিল ও গ্লোবাল চ্যাট", "Match Deal & Global Chat"),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (openDealsCount > 0) ArenaGold.copy(alpha = 0.22f) else ArenaCyan.copy(alpha = 0.18f),
                                        border = BorderStroke(
                                            0.75.dp,
                                            if (openDealsCount > 0) ArenaGold.copy(alpha = 0.65f) else ArenaCyan.copy(alpha = 0.6f),
                                        ),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            LivePulseDot(color = if (openDealsCount > 0) ArenaGold else ArenaCyan)
                                            Text(
                                                text = if (openDealsCount > 0) arenaStr("$openDealsCount ওপেন", "$openDealsCount OPEN") else arenaStr("লাইভ", "LIVE"),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                                color = if (openDealsCount > 0) ArenaGold else ArenaCyan,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = arenaStr(
                                        "প্লেয়ারদের সাথে কথা বলুন ও 1v1 / স্কোয়াড ডিল করুন",
                                        "Chat with players & challenge 1v1 / squad deals",
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = ArenaCyan.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.55f)),
                                modifier = Modifier.size(34.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = arenaStr("ম্যাচ ডিল খুলুন", "Open Match Deal"),
                                        tint = ArenaCyan,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 15-Second Video Report Shortcut Pill
            item {
                val isDark = arenaColors.isDark
                Surface(
                    onClick = onOpenVideoReport,
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDark) Color(0xD91E0F1A) else Color(0xFFFFF1F2),
                    border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("home_video_report_button"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Videocam,
                            contentDescription = arenaStr("ভিডিও রিপোর্ট", "Video Report"),
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = arenaStr(
                                "হ্যাক বা ফাউল রিপোর্ট (সর্বোচ্চ ১৫ সেকেন্ড ভিডিও)",
                                "Hack or Foul Report (Max 15s Video)",
                            ),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = arenaStr("রিপোর্ট", "REPORT"),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFFEF4444),
                        )
                    }
                }
            }

            // Smooth Infinite Forward-Looping Hero Promo Carousel (Zero Rewind Stutter)
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    HorizontalPager(
                        state = pagerState,
                        beyondViewportPageCount = 1,
                        pageSpacing = 12.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(186.dp),
                    ) { page ->
                        val actualIndex = page % slideCount
                        val slide = heroSlides[actualIndex]
                        BouncyArenaSurface(
                            onClick = {
                                when (actualIndex) {
                                    0 -> if (depositGuideVideoUrl.isNotBlank()) onOpenVideoUrl(depositGuideVideoUrl) else showDepositGuideDialog = true
                                    1 -> onOpenFreeFireModes()
                                    else -> onOpenLeaderboard()
                                }
                            },
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFF0E1626),
                            border = BorderStroke(1.dp, arenaColors.cardBorder),
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                                    val scale = lerp(1f, 0.94f, pageOffset)
                                    scaleX = scale
                                    scaleY = scale
                                    alpha = lerp(1f, 0.78f, pageOffset)
                                },
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                ArenaLocalImage(
                                    resId = slide.bannerResId,
                                    contentDescription = slide.localizedTitle(lang),
                                    decodeSizePx = 720,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color(0x28070B14),
                                                    Color(0x72080E1C),
                                                    Color(0xE6070B14),
                                                )
                                            )
                                        ),
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xCC0A0F1D),
                                    border = BorderStroke(1.dp, ArenaOrange.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(12.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        LivePulseDot(color = ArenaOrange, modifier = Modifier.size(6.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = slide.localizedBadge(lang),
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.8.sp,
                                            ),
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = ArenaOrange,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(12.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = slide.localizedCtaLabel(lang),
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = slide.localizedTitle(lang),
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.6.sp,
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = slide.localizedSubtitle(lang),
                                        color = Color(0xFFE2E8F0),
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (actualIndex == 0) {
                                        Spacer(Modifier.height(2.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            HeroMethodPill(arenaStr("বিকাশ", "bKash"), BkashPink)
                                            HeroMethodPill(arenaStr("নগদ", "Nagad"), NagadOrange)
                                            HeroMethodPill(arenaStr("রকেট", "Rocket"), RocketPurple)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val activeSlideIndex = pagerState.currentPage % slideCount
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(slideCount) { idx ->
                            val active = activeSlideIndex == idx
                            val dotWidth by animateDpAsState(
                                targetValue = if (active) 26.dp else 7.dp,
                                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                                label = "heroDot_$idx",
                            )
                            val dotColor by animateColorAsState(
                                targetValue = if (active) ArenaOrange else arenaColors.cardBorder,
                                animationSpec = tween(durationMillis = 280),
                                label = "heroDotCol_$idx",
                            )
                            Box(
                                modifier = Modifier
                                    .height(5.dp)
                                    .width(dotWidth)
                                    .clip(CircleShape)
                                    .background(dotColor),
                            )
                        }
                    }
                }
            }

            // Esports Games Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = "Esports Games",
                        tint = ArenaOrange,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ESPORTS GAMES",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = arenaStr("মোড বেছে জয়েন করুন", "Pick a mode & join"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Banner 1: FREE FIRE MATCHES (pro esports gradient border + Enter Arena pill)
            item {
                BouncyArenaSurface(
                    onClick = onOpenFreeFireModes,
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF141836),
                    border = BorderStroke(1.4.dp, Brush.horizontalGradient(listOf(ArenaOrange, ArenaCyan))),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(118.dp)
                        .testTag("home_free_fire_banner"),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ArenaLocalImage(
                            resId = R.drawable.img_ff_matches_banner,
                            contentDescription = "Free Fire Matches",
                            decodeSizePx = 720,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xD80A0E17),
                                            Color(0x98141836),
                                            Color(0x550A0E17),
                                        )
                                    )
                                ),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF0A0E17),
                                border = BorderStroke(1.5.dp, ArenaOrange.copy(alpha = 0.7f)),
                                modifier = Modifier.size(74.dp),
                            ) {
                                ArenaLocalImage(
                                    resId = R.drawable.img_mode_br_solo,
                                    contentDescription = "Free Fire icon",
                                    decodeSizePx = 256,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "FREE FIRE MATCHES",
                                    color = Color.White,
                                    style = MaterialTheme.typography.headlineMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = ArenaOrange,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White),
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (ffLiveCount > 0) {
                                                    arenaStr("৯ মোড · $ffLiveCount লাইভ", "9 Modes · $ffLiveCount Live")
                                                } else {
                                                    arenaStr("৯ মোড", "9 Modes")
                                                },
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xCC0A0E17),
                                        border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.5f)),
                                    ) {
                                        Text(
                                            text = arenaStr("প্রবেশ →", "Enter →"),
                                            color = ArenaCyan,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Banner 2: E FOOTBALL (Now live with 1v1 & 2v2 tournament modes!)
            item {
                BouncyArenaSurface(
                    onClick = onOpenEFootballModes,
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF141B2D),
                    border = BorderStroke(1.4.dp, Brush.horizontalGradient(listOf(ArenaCyan, ArenaOrange.copy(alpha = 0.7f)))),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(118.dp)
                        .testTag("home_efootball_banner"),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ArenaLocalImage(
                            resId = R.drawable.img_efootball_banner,
                            contentDescription = "eFootball",
                            decodeSizePx = 720,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xD80A0E17),
                                            Color(0x900F172A),
                                            Color(0x500A0E17),
                                        )
                                    )
                                ),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF0A0E17),
                                border = BorderStroke(1.5.dp, ArenaCyan.copy(alpha = 0.7f)),
                                modifier = Modifier.size(74.dp),
                            ) {
                                ArenaLocalImage(
                                    resId = R.drawable.img_efootball_banner,
                                    contentDescription = "eFootball icon",
                                    decodeSizePx = 256,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "E FOOTBALL",
                                    color = Color.White,
                                    style = MaterialTheme.typography.headlineMedium,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = ArenaOrange,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White),
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (efLiveCount > 0) {
                                                    arenaStr("২ মোড · $efLiveCount লাইভ", "2 Modes · $efLiveCount Live")
                                                } else {
                                                    arenaStr("২ মোড", "2 Modes")
                                                },
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xCC0A0E17),
                                        border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.5f)),
                                    ) {
                                        Text(
                                            text = arenaStr("প্রবেশ →", "Enter →"),
                                            color = ArenaCyan,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recent Wins Live Feed Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = arenaStr("সাম্প্রতিক বিজয়ী", "Recent Champions"),
                            tint = arenaColors.accentGold,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "RECENT CHAMPIONS",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF33151B),
                            border = BorderStroke(1.dp, Color(0xFF7F1D1D)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                LivePulseDot(color = Color(0xFFEF4444), modifier = Modifier.size(6.dp))
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "LIVE",
                                    color = Color(0xFFEF4444),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenLeaderboard)
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "VIEW ALL",
                                color = ArenaOrange,
                                style = MaterialTheme.typography.labelMedium,
                            )
                            Spacer(Modifier.width(3.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = ArenaOrange, modifier = Modifier.size(14.dp))
                        }
                    }

                    if (recentWins.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, arenaColors.cardBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(arenaColors.accentGold.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = arenaColors.accentGold, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(arenaStr("এখনো কোনো বিজয়ী নেই", "No Champions Yet"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(arenaStr("যাচাইকৃত ম্যাচ পেআউট এখানে লাইভ দেখা যাবে!", "Verified match payouts will stream live here!"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(recentWins, key = { it.id }) { win ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, arenaColors.accentGold.copy(alpha = 0.45f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(arenaColors.accentGold.copy(alpha = 0.14f))
                                                .border(1.dp, arenaColors.accentGold.copy(alpha = 0.65f), CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.EmojiEvents,
                                                contentDescription = null,
                                                tint = arenaColors.accentGold,
                                                modifier = Modifier.size(17.dp),
                                            )
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = win.gamerTag,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(5.dp),
                                                    color = arenaColors.accentGold.copy(alpha = 0.18f),
                                                ) {
                                                    Text(
                                                        text = arenaStr("#১ বিজয়ী", "#1 WINNER"),
                                                        color = arenaColors.accentGold,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                                    )
                                                }
                                            }
                                            Text(
                                                text = arenaStr("জয় ৳${win.amount}", "Won ৳${win.amount}"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = arenaColors.accentGreen,
                                                fontWeight = FontWeight.Bold,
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

        // Floating Match Deal shortcut stacked above 24/7 Support Bubble
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 104.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box {
                Surface(
                    onClick = onOpenMatchDeals,
                    shape = CircleShape,
                    color = if (arenaColors.isDark) Color(0xEB071B36) else Color(0xFF0A2242),
                    border = BorderStroke(
                        width = 1.6.dp,
                        brush = Brush.sweepGradient(listOf(ArenaCyan, ArenaGold, ArenaCyan)),
                    ),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("home_match_deal_fab"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        MatchDealEmblem(size = 32.dp)
                    }
                }
                if (openDealsCount > 0) {
                    Surface(
                        shape = CircleShape,
                        color = ArenaGold,
                        border = BorderStroke(1.dp, Color(0xFF061326)),
                        modifier = Modifier
                            .align(Alignment.TopEnd),
                    ) {
                        Text(
                            text = if (openDealsCount > 9) "9+" else "$openDealsCount",
                            color = Color(0xFF061326),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.ExtraBold),
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                }
            }
            FloatingSupportBadge(onClick = onOpenSupport)
        }
    }

    if (showDepositGuideDialog) {
        Dialog(onDismissRequest = { showDepositGuideDialog = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, arenaColors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(arenaStr("ডিপোজিট ও উইথড্র গাইড", "Deposit & Withdraw Guide"), style = MaterialTheme.typography.titleLarge, color = ArenaOrange)
                    Text(arenaStr("১. ওয়ালেট → টাকা যোগ করুন অপশনে গিয়ে কমপক্ষে ৳৫০ বা বেশি অ্যামাউন্ট লিখুন।", "1. Open Wallet → Add Money and enter ৳50 or more."), style = MaterialTheme.typography.bodySmall)
                    Text(arenaStr("২. বিকাশ, নগদ বা রকেট বেছে নিয়ে অ্যাডমিন নাম্বার কপি করে Send Money করুন।", "2. Select bKash, Nagad or Rocket, copy the admin number & Send Money."), style = MaterialTheme.typography.bodySmall)
                    Text(arenaStr("৩. Transaction ID (TrxID) দিয়ে সাবমিট করলে অ্যাডমিন যাচাই করে ডিপোজিট ব্যালেন্স যুক্ত করবে।", "3. Submit your Transaction ID (TrxID); once verified, your Deposit balance is credited."), style = MaterialTheme.typography.bodySmall)
                    Text(arenaStr("৪. ডিপোজিট টাকা শুধুমাত্র ম্যাচ জয়েন করার জন্য। ম্যাচ জিতলে উইনিং টাকা থেকে কমপক্ষে ৳১০০ হলে উইথড্র দিতে পারবেন।", "4. Deposit balance is for match entries. Winnings can be withdrawn starting at ৳100."), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            showDepositGuideDialog = false
                            onWalletClick()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text(arenaStr("আমার ওয়ালেট খুলুন", "Open My Wallet"))
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMethodPill(label: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xD90A0F1D),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.75f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                color = Color.White,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            )
        }
    }
}
