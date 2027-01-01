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
import androidx.compose.material.icons.rounded.Language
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
import com.example.data.ArenaLanguage
import com.example.data.arenaStr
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
    appLanguage: ArenaLanguage = ArenaLanguage.BN,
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
    onSetAppLanguage: (ArenaLanguage) -> Unit = {},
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
    val copyGameIdMsg = arenaStr("গেম আইডি নাম $gameIdName কপি হয়েছে!", "Game ID Name $gameIdName copied!")
    val referralCodeVal = profile?.referralCode ?: "BA00000"
    val copyReferralMsg = arenaStr("রেফার কোড $referralCodeVal কপি হয়েছে!", "Referral code $referralCodeVal copied!")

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
                                text = arenaStr("গেম আইডি নাম · প্রাইভেট প্রোফাইল", "Game ID Name · Private Profile"),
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
                                    contentDescription = arenaStr("প্রোফাইল এডিট", "Edit Profile"),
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
                                    text = arenaStr("ডিপোজিট ব্যালেন্স (ম্যাচ জয়েন)", "Deposit Balance (Match Entry)"),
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
                                        text = arenaStr("উইনিং: ৳${profile?.winningBalance ?: 0L}", "Winning: ৳${profile?.winningBalance ?: 0L}"),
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
                                Text(arenaStr("অ্যাড মানি", "Add Money"), style = MaterialTheme.typography.labelLarge)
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
                            label = arenaStr("ম্যাচ", "Matches"),
                            modifier = Modifier.weight(1f),
                        )
                        ProfileStatCard(
                            icon = Icons.Rounded.EmojiEvents,
                            tint = ArenaOrange,
                            value = (profile?.matchesWon ?: 0L).toString(),
                            label = arenaStr("জয়", "Wins"),
                            modifier = Modifier.weight(1f),
                        )
                        ProfileStatCard(
                            icon = Icons.Rounded.Shield,
                            tint = arenaColors.accentTeal,
                            value = "${profile?.winRatePercent ?: 0}%",
                            label = arenaStr("উইন রেট", "Win Rate"),
                            modifier = Modifier.weight(1f),
                        )
                        ProfileStatCard(
                            icon = Icons.Rounded.Paid,
                            tint = arenaColors.accentGreen,
                            value = "৳${profile?.totalEarnings ?: 0L}",
                            label = arenaStr("মোট আয়", "Total Won"),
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
                                        text = arenaStr("সাইবার প্লেয়ার আইডি কার্ড", "Cyber Player ID Card"),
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
                                        text = "BATTLE ARENA · SYNCED",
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
                                Text(arenaStr("গেম আইডি নাম", "Game ID Name"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            clipboard.setText(AnnotatedString(gameIdName))
                                            onCopyToast(copyGameIdMsg)
                                        }
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = gameIdName,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = arenaStr("গেম আইডি নাম কপি করুন", "Copy Game ID Name"), tint = ArenaOrange, modifier = Modifier.size(13.dp))
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(arenaStr("রেফারেল কোড", "Referral Code"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            clipboard.setText(AnnotatedString(referralCodeVal))
                                            onCopyToast(copyReferralMsg)
                                        }
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = referralCodeVal,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                        fontWeight = FontWeight.Bold,
                                        color = arenaColors.accentGreen,
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = arenaStr("রেফার কোড কপি করুন", "Copy referral code"), tint = arenaColors.accentGreen, modifier = Modifier.size(13.dp))
                                }
                            }
                            if (!profile?.freeFireUid.isNullOrBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(arenaStr("গেম UID", "Game UID"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                Text(arenaStr("সাইন-ইন Gmail", "Signed-in Gmail"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                text = if (isModerator) {
                                    arenaStr("মডারেটর কন্ট্রোল প্যানেল", "Moderator Control Panel")
                                } else {
                                    arenaStr("অ্যাডমিন কন্ট্রোল প্যানেল", "Admin Control Panel")
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isModerator) ArenaCyan else ArenaOrange,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = arenaStr(
                                    "ম্যাচ অ্যাড/পাস, ব্যালেন্স, ডিপোজিট ও উইথড্র পরিচালনা করুন",
                                    "Manage matches, passwords, wallets, deposits & withdrawals",
                                ),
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
            SectionLabel(arenaStr("অ্যাকাউন্ট", "ACCOUNT"))
            MenuGroupCard {
                MenuRow(Icons.Rounded.AccountBalanceWallet, ArenaOrange, arenaStr("আমার ওয়ালেট", "My Wallet"), tag = "profile_menu_my_wallet", onClick = onWalletClick)
                MenuDivider()
                MenuRow(Icons.Rounded.History, Color(0xFF3B82F6), arenaStr("সকল লেনদেন হিস্ট্রি", "Transaction History"), tag = "profile_menu_all_statements", onClick = onAllStatements)
                MenuDivider()
                MenuRow(
                    icon = Icons.Rounded.CardGiftcard,
                    tint = arenaColors.accentGreen,
                    label = arenaStr("রেফার ও স্কোয়াড ইনভাইট", "Refer & Invite Squad"),
                    badgeText = "INVITE",
                    badgeColor = arenaColors.accentGreen,
                    tag = "profile_menu_refer_earn",
                    onClick = onReferEarn,
                )
            }
        }

        // GAME CENTER Section
        item {
            SectionLabel(arenaStr("গেম সেন্টার", "GAME CENTER"))
            MenuGroupCard {
                MenuRow(
                    icon = Icons.Rounded.WorkspacePremium,
                    tint = arenaColors.accentGold,
                    label = arenaStr("লিডারবোর্ড", "Leaderboard"),
                    badgeText = arenaStr("লাইভ", "LIVE"),
                    badgeColor = arenaColors.accentGreen,
                    tag = "profile_menu_leaderboard",
                    onClick = onLeaderboard,
                )
                MenuDivider()
                MenuRow(Icons.Rounded.SportsEsports, Color(0xFF6366F1), arenaStr("আমার জয়েন করা ম্যাচ", "My Joined Matches"), tag = "profile_menu_my_joined_matches", onClick = onMyMatches)
            }
        }

        // SETTINGS & MORE Section (Language toggle strictly lives here inside Profile Settings)
        item {
            SectionLabel(arenaStr("সেটিংস ও আরও অপশন", "SETTINGS & MORE"))
            MenuGroupCard {
                LanguageMenuRow(
                    selectedLanguage = appLanguage,
                    onSelectLanguage = onSetAppLanguage,
                )
                MenuDivider()
                MenuRow(
                    icon = if (isDarkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                    tint = arenaColors.accentGold,
                    label = if (isDarkTheme) {
                        arenaStr("থিম মোড (ডার্ক)", "Theme Mode (Dark)")
                    } else {
                        arenaStr("থিম মোড (লাইট)", "Theme Mode (Light)")
                    },
                    tag = "profile_menu_theme_mode",
                    onClick = onToggleTheme,
                )
                MenuDivider()
                MenuRow(
                    icon = Icons.Rounded.ChatBubbleOutline,
                    tint = ArenaOrange,
                    label = arenaStr("অ্যাডমিন সাপোর্ট চ্যাট", "Admin Support Chat"),
                    badgeText = arenaStr("২৪/৭ লাইভ", "24/7 LIVE"),
                    badgeColor = arenaColors.accentGreen,
                    tag = "profile_menu_admin_support_chat",
                    onClick = onSupportChat,
                )
                MenuDivider()
                MenuRow(Icons.Rounded.Description, Color(0xFF94A3B8), arenaStr("শর্তাবলী ও নিয়মকানুন", "Terms & Rules"), tag = "profile_menu_terms", onClick = onTerms)
                MenuDivider()
                MenuRow(
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    tint = arenaColors.accentRed,
                    label = arenaStr("লগ আউট", "Log Out"),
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
private fun LanguageMenuRow(
    selectedLanguage: ArenaLanguage,
    onSelectLanguage: (ArenaLanguage) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("profile_menu_language_mode"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(ArenaCyan.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Language, contentDescription = null, tint = ArenaCyan, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = arenaStr("ভাষা / Language", "Language / ভাষা"),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = arenaStr(
                    "বাংলা ও ইংলিশ ইন্টারফেস বেছে নিন",
                    "Rules & admin notices stay in Bangla",
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val isBn = selectedLanguage == ArenaLanguage.BN
            Surface(
                onClick = { onSelectLanguage(ArenaLanguage.BN) },
                shape = RoundedCornerShape(10.dp),
                color = if (isBn) ArenaCyan.copy(alpha = 0.22f) else MaterialTheme.colorScheme.background,
                border = BorderStroke(1.2.dp, if (isBn) ArenaCyan else arenaColors.cardBorder),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("lang_chip_bn"),
            ) {
                Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = "বাংলা",
                        color = if (isBn) ArenaCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    )
                }
            }
            val isEn = selectedLanguage == ArenaLanguage.EN
            Surface(
                onClick = { onSelectLanguage(ArenaLanguage.EN) },
                shape = RoundedCornerShape(10.dp),
                color = if (isEn) ArenaCyan.copy(alpha = 0.22f) else MaterialTheme.colorScheme.background,
                border = BorderStroke(1.2.dp, if (isEn) ArenaCyan else arenaColors.cardBorder),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("lang_chip_en"),
            ) {
                Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = "EN",
                        color = if (isEn) ArenaCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                    )
                }
            }
        }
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
                Text(arenaStr("Game ID Name সেট করুন", "Set Game ID Name"), style = MaterialTheme.typography.titleLarge)
                Text(
                    text = arenaStr(
                        "এই নামটি আপনার প্রোফাইল ও সব ম্যাচ জয়েনে ব্যবহৃত হবে।",
                        "This name is displayed on your profile and used across match entries.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = gamerTag,
                    onValueChange = { gamerTag = it.take(30) },
                    label = { Text(arenaStr("Game ID Name (গেম আইডি নাম)", "Game ID Name")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_profile_gamer_tag"),
                )
                OutlinedTextField(
                    value = freeFireUid,
                    onValueChange = { freeFireUid = it.take(24) },
                    label = { Text(arenaStr("Free Fire / Game UID (ঐচ্ছিক)", "Free Fire / Game UID (Optional)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_profile_ff_uid"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                        Text(arenaStr("বাতিল", "Cancel"))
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
                        Text(
                            if (isBusy) arenaStr("সেভ হচ্ছে...", "Saving...") else arenaStr("সেভ করুন", "Save")
                        )
                    }
                }
            }
        }
    }
}
