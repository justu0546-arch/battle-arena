package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.UserProfile
import com.example.ui.components.ArenaLogoBadge
import com.example.ui.components.BattleArenaWordmark
import com.example.ui.components.WalletBalancePill
import com.example.ui.components.arenaCyberBackdrop
import com.example.ui.theme.ArenaCyan
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalArenaColors

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    isDarkTheme: Boolean,
    isAdmin: Boolean,
    isPrimaryAdmin: Boolean = false,
    isModerator: Boolean = false,
    pendingRequestsCount: Int,
    isBusy: Boolean,
    onWalletClick: () -> Unit,
    onAddMoney: () -> Unit,
    onAllStatements: () -> Unit,
    onReferEarn: () -> Unit,
    onLeaderboard: () -> Unit,
    onMyMatches: () -> Unit,
    onToggleTheme: () -> Unit,
    onSupportChat: () -> Unit,
    onTerms: () -> Unit,
    onOpenAdmin: () -> Unit,
    onCopyToast: (String) -> Unit,
    onUpdateProfile: (String, String, String, () -> Unit) -> Unit,
    onLogout: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val clipboard = LocalClipboardManager.current
    var showEditDialog by remember { mutableStateOf(false) }

    val gameIdName = profile?.gamerTag?.ifBlank { profile.displayName }?.ifBlank { "PLAYER" } ?: "PLAYER"
    val initial = gameIdName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(arenaColors.isDark),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Top Header Pill matching reference screenshot
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, arenaColors.cardBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ArenaLogoBadge(sizeDp = 24)
                        Spacer(Modifier.width(8.dp))
                        BattleArenaWordmark(fontSize = 15)
                    }
                }
                WalletBalancePill(
                    balance = profile?.balance ?: 0L,
                    onClick = onWalletClick,
                    showPlus = false,
                )
            }
        }

        // Suspension Notice Banner (when banned by Admin)
        if (profile?.banned == true) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = arenaColors.accentRedContainer,
                    border = BorderStroke(1.5.dp, arenaColors.accentRed),
                    modifier = Modifier.fillMaxWidth().testTag("profile_banned_banner"),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Warning, contentDescription = null, tint = arenaColors.accentRed, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("অ্যাকাউন্ট সাসপেন্ড করা হয়েছে", style = MaterialTheme.typography.titleSmall, color = arenaColors.accentRed, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "কারণ: ${profile.banReason.ifBlank { "ফেয়ার-প্লে নিয়ম ভঙ্গ" }}। ম্যাচে জয়েন ও উইথড্র বন্ধ রয়েছে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        OutlinedButton(
                            onClick = onSupportChat,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, arenaColors.accentRed),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) {
                            Text("অ্যাডমিন সাপোর্টে যোগাযোগ করুন", color = arenaColors.accentRed)
                        }
                    }
                }
            }
        }

        // Player Identity & Stats Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, arenaColors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF1F4E2B))
                                .border(2.dp, ArenaOrange, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = initial,
                                color = Color.White,
                                style = MaterialTheme.typography.headlineLarge,
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = gameIdName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                val (roleLabel, roleTint) = when {
                                    isPrimaryAdmin -> "OWNER" to ArenaOrange
                                    isModerator -> "MOD" to ArenaCyan
                                    else -> "VERIFIED" to arenaColors.accentGreen
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = roleTint.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, roleTint.copy(alpha = 0.45f)),
                                ) {
                                    Text(
                                        text = roleLabel,
                                        color = roleTint,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(
                                text = "UID: ${profile?.playerUid ?: "#00000"} · GAME ID NAME",
                                style = MaterialTheme.typography.labelMedium,
                                color = ArenaOrange,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (!profile?.email.isNullOrBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = profile?.email.orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Surface(
                            onClick = { showEditDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            color = arenaColors.accentGold.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, arenaColors.accentGold.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("profile_edit_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "প্রোফাইল এডিট",
                                    tint = arenaColors.accentGold,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    // Inner Balance Box
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, arenaColors.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ডিপোজিট ব্যালেন্স (ম্যাচ জয়েন)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "৳ ${profile?.balance ?: 0L}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(Modifier.height(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = arenaColors.accentGreenContainer,
                                    border = BorderStroke(1.dp, arenaColors.accentGreen.copy(alpha = 0.45f)),
                                ) {
                                    Text(
                                        text = "উইনিং: ৳${profile?.winningBalance ?: 0L}",
                                        color = arenaColors.accentGreen,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                            Button(
                                onClick = onAddMoney,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0FA958)),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                modifier = Modifier.height(48.dp).testTag("profile_add_button"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("অ্যাড মানি", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    // 4 Futuristic Stat Mini-Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ProfileStatCard(
                            icon = Icons.Rounded.SportsEsports,
                            tint = arenaColors.accentGold,
                            value = (profile?.matchesPlayed ?: 0L).toString(),
                            label = "ম্যাচ",
                            modifier = Modifier.weight(1f),
                        )
                        ProfileStatCard(
                            icon = Icons.Rounded.EmojiEvents,
                            tint = ArenaOrange,
                            value = (profile?.matchesWon ?: 0L).toString(),
                            label = "জয়",
                            modifier = Modifier.weight(1f),
                        )
                        ProfileStatCard(
                            icon = Icons.Rounded.Shield,
                            tint = arenaColors.accentTeal,
                            value = "${profile?.winRatePercent ?: 0}%",
                            label = "উইন রেট",
                            modifier = Modifier.weight(1f),
                        )
                        ProfileStatCard(
                            icon = Icons.Rounded.Paid,
                            tint = arenaColors.accentGreen,
                            value = "৳${profile?.totalEarnings ?: 0L}",
                            label = "মোট আয়",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Futuristic Cyber Cloud Player ID Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (arenaColors.isDark) Color(0xFF09132A) else MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            1.2.dp,
                            Brush.linearGradient(
                                listOf(
                                    ArenaCyan.copy(alpha = 0.6f),
                                    ArenaGold.copy(alpha = 0.35f),
                                    ArenaOrange.copy(alpha = 0.55f),
                                )
                            ),
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("profile_account_details_card"),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Badge, contentDescription = null, tint = ArenaCyan, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "সাইবার প্লেয়ার আইডি কার্ড",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ArenaCyan,
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ArenaCyan.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.4f)),
                                ) {
                                    Text(
                                        text = "battlearenabd.xyz · SYNCED",
                                        color = ArenaCyan,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    )
                                }
                            }
                            HorizontalDivider(color = ArenaCyan.copy(alpha = 0.2f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("প্লেয়ার আইডি (UID)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            val uidVal = profile?.playerUid ?: "#00000"
                                            clipboard.setText(AnnotatedString(uidVal))
                                            onCopyToast("Player UID $uidVal কপি হয়েছে!")
                                        }
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = profile?.playerUid ?: "#00000",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "UID কপি করুন", tint = ArenaOrange, modifier = Modifier.size(13.dp))
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("রেফারেল কোড", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            val code = profile?.referralCode ?: "BA00000"
                                            clipboard.setText(AnnotatedString(code))
                                            onCopyToast("রেফার কোড $code কপি হয়েছে!")
                                        }
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = profile?.referralCode ?: "BA00000",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                        fontWeight = FontWeight.Bold,
                                        color = arenaColors.accentGreen,
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "রেফার কোড কপি করুন", tint = arenaColors.accentGreen, modifier = Modifier.size(13.dp))
                                }
                            }
                            if (!profile?.freeFireUid.isNullOrBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("গেম UID", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = profile?.freeFireUid.orEmpty(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                        color = ArenaCyan,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("সাইন-ইন Gmail", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = profile?.email?.ifBlank { "Verified Google" } ?: "Verified Google",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Admin / Moderator Control Panel Card (strictly visible only for verified Owner or active Moderator)
        if (isAdmin) {
            item {
                Surface(
                    onClick = onOpenAdmin,
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, if (isModerator) ArenaCyan else ArenaOrange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_admin_panel_card"),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isModerator) ArenaCyan.copy(alpha = 0.16f) else arenaColors.accentOrangeSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = if (isModerator) ArenaCyan else ArenaOrange,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isModerator) "মডারেটর কন্ট্রোল প্যানেল" else "অ্যাডমিন কন্ট্রোল প্যানেল",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isModerator) ArenaCyan else ArenaOrange,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "ম্যাচ অ্যাড/পাস, ব্যালেন্স, ডিপোজিট ও উইথড্র পরিচালনা করুন",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (pendingRequestsCount > 0) {
                            Surface(shape = CircleShape, color = ArenaOrange) {
                                Text(
                                    text = "$pendingRequestsCount",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = if (isModerator) ArenaCyan else ArenaOrange)
                    }
                }
            }
        }

        // ACCOUNT Section
        item {
            SectionLabel("অ্যাকাউন্ট")
            MenuGroupCard {
                MenuRow(Icons.Rounded.AccountBalanceWallet, ArenaOrange, "আমার ওয়ালেট", tag = "profile_menu_my_wallet", onClick = onWalletClick)
                MenuDivider()
                MenuRow(Icons.Rounded.History, Color(0xFF3B82F6), "সকল লেনদেন হিস্ট্রি", tag = "profile_menu_all_statements", onClick = onAllStatements)
                MenuDivider()
                MenuRow(
                    icon = Icons.Rounded.CardGiftcard,
                    tint = arenaColors.accentGreen,
                    label = "Refer & Invite Squad",
                    badgeText = "INVITE",
                    badgeColor = arenaColors.accentGreen,
                    tag = "profile_menu_refer_earn",
                    onClick = onReferEarn,
                )
            }
        }

        // GAME CENTER Section
        item {
            SectionLabel("গেম সেন্টার")
            MenuGroupCard {
                MenuRow(
                    icon = Icons.Rounded.WorkspacePremium,
                    tint = arenaColors.accentGold,
                    label = "লিডারবোর্ড",
                    badgeText = "লাইভ",
                    badgeColor = arenaColors.accentGreen,
                    tag = "profile_menu_leaderboard",
                    onClick = onLeaderboard,
                )
                MenuDivider()
                MenuRow(Icons.Rounded.SportsEsports, Color(0xFF6366F1), "আমার জয়েন করা ম্যাচ", tag = "profile_menu_my_joined_matches", onClick = onMyMatches)
            }
        }

        // MORE Section
        item {
            SectionLabel("আরও অপশন")
            MenuGroupCard {
                MenuRow(
                    icon = if (isDarkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                    tint = arenaColors.accentGold,
                    label = if (isDarkTheme) "থিম মোড (ডার্ক)" else "থিম মোড (লাইট)",
                    tag = "profile_menu_theme_mode",
                    onClick = onToggleTheme,
                )
                MenuDivider()
                MenuRow(
                    icon = Icons.Rounded.ChatBubbleOutline,
                    tint = ArenaOrange,
                    label = "অ্যাডমিন সাপোর্ট চ্যাট",
                    badgeText = "২৪/৭ লাইভ",
                    badgeColor = arenaColors.accentGreen,
                    tag = "profile_menu_admin_support_chat",
                    onClick = onSupportChat,
                )
                MenuDivider()
                MenuRow(Icons.Rounded.Description, Color(0xFF94A3B8), "শর্তাবলী ও নিয়মকানুন", tag = "profile_menu_terms", onClick = onTerms)
                MenuDivider()
                MenuRow(
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    tint = arenaColors.accentRed,
                    label = "লগ আউট",
                    labelColor = arenaColors.accentRed,
                    tag = "profile_menu_log_out",
                    onClick = onLogout,
                )
            }
        }
    }

    if (showEditDialog && profile != null) {
        EditProfileDialog(
            profile = profile,
            isBusy = isBusy,
            onDismiss = { showEditDialog = false },
            onSave = { name, tag, ffUid ->
                onUpdateProfile(name, tag, ffUid) { showEditDialog = false }
            },
        )
    }
}

@Composable
private fun ProfileStatCard(
    icon: ImageVector,
    tint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val arenaColors = LocalArenaColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, arenaColors.cardBorder),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 6.dp, bottom = 6.dp),
    )
}

@Composable
private fun MenuGroupCard(content: @Composable () -> Unit) {
    val arenaColors = LocalArenaColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, arenaColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column { content() }
    }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(
        color = LocalArenaColors.current.cardBorder.copy(alpha = 0.6f),
        modifier = Modifier.padding(horizontal = 16.dp),
    )
}

@Composable
private fun MenuRow(
    icon: ImageVector,
    tint: Color,
    label: String,
    badgeText: String? = null,
    badgeColor: Color = Color.Unspecified,
    labelColor: Color = MaterialTheme.colorScheme.onSurface,
    tag: String = "profile_menu_${label.lowercase().replace(" ", "_")}",
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = labelColor,
            modifier = Modifier.weight(1f),
        )
        if (badgeText != null) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = badgeColor.copy(alpha = 0.18f),
            ) {
                Text(
                    text = badgeText,
                    color = badgeColor,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
            Spacer(Modifier.width(6.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun EditProfileDialog(
    profile: UserProfile,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var gamerTag by remember { mutableStateOf(profile.gamerTag.ifBlank { profile.displayName }) }
    var freeFireUid by remember { mutableStateOf(profile.freeFireUid) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, arenaColors.cardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Game ID Name সেট করুন", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "এই নামটি আপনার প্রোফাইল ও সব ম্যাচ জয়েনে ব্যবহৃত হবে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = gamerTag,
                    onValueChange = { gamerTag = it.take(30) },
                    label = { Text("Game ID Name (গেম আইডি নাম)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_profile_gamer_tag"),
                )
                OutlinedTextField(
                    value = freeFireUid,
                    onValueChange = { freeFireUid = it.take(24) },
                    label = { Text("Free Fire / Game UID (ঐচ্ছিক)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_profile_ff_uid"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("বাতিল")
                    }
                    Button(
                        onClick = {
                            val clean = gamerTag.trim()
                            onSave(clean, clean, freeFireUid.trim())
                        },
                        enabled = !isBusy && gamerTag.trim().isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("edit_profile_save"),
                    ) {
                        Text(if (isBusy) "সেভ হচ্ছে..." else "সেভ করুন")
                    }
                }
            }
        }
    }
}
