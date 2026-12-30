package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import com.example.ui.theme.ArenaGold
import kotlinx.coroutines.delay
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.PaymentChannel
import com.example.data.model.PaymentConfig
import com.example.data.model.TxStatus
import com.example.data.model.TxType
import com.example.data.model.UserProfile
import com.example.data.model.WalletRequest
import com.example.ui.components.ArenaSubTopBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProviderLogoTile
import com.example.ui.components.arenaCyberBackdrop
import com.example.ui.theme.ArenaAmberPillBg
import com.example.ui.theme.ArenaAmberPillText
import com.example.ui.theme.ArenaCyan
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.BkashPink
import com.example.ui.theme.LocalArenaColors
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.RocketPurple
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun WalletScreen(
    profile: UserProfile?,
    requests: List<WalletRequest>,
    isBusy: Boolean = false,
    initialTab: Int = 0,
    onBack: () -> Unit,
    onAddMoney: () -> Unit,
    onWithdraw: () -> Unit,
    onTransferToDeposit: (Long, () -> Unit) -> Unit = { _, _ -> },
) {
    val arenaColors = LocalArenaColors.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var showTransferDialog by remember { mutableStateOf(false) }

    val filtered = remember(requests, selectedTab) {
        when (selectedTab) {
            0 -> requests.filter { it.parsedType == TxType.DEPOSIT }
            1 -> requests.filter { it.parsedType == TxType.WITHDRAWAL }
            else -> requests
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(arenaColors.isDark)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        ArenaSubTopBar(title = "PRO WALLET", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Hero Balance Card with Animated Counters & Cyber Glow Border
            item {
                val targetDeposit = (profile?.balance ?: 0L).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
                val targetWinning = (profile?.winningBalance ?: 0L).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
                val animDeposit by animateIntAsState(
                    targetValue = targetDeposit,
                    animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                    label = "heroDepositRoll",
                )
                val animWinning by animateIntAsState(
                    targetValue = targetWinning,
                    animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                    label = "heroWinningRoll",
                )
                var balanceBump by remember { mutableStateOf(false) }
                LaunchedEffect(targetDeposit, targetWinning) {
                    balanceBump = true
                    delay(260L)
                    balanceBump = false
                }
                val balanceScale by animateFloatAsState(
                    targetValue = if (balanceBump) 1.06f else 1f,
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
                    label = "heroBalanceScale",
                )
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.4.dp,
                        Brush.linearGradient(
                            colors = listOf(ArenaCyan.copy(alpha = 0.7f), ArenaOrange.copy(alpha = 0.8f), ArenaGold.copy(alpha = 0.75f)),
                        ),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "DEPOSIT BALANCE",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "শুধুমাত্র ম্যাচ জয়েনের জন্য · উইথড্র বা উইনিং-এ নেওয়া যাবে না",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = ArenaAmberPillText,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "৳ $animDeposit",
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.scale(balanceScale),
                        )
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, arenaColors.accentGreen.copy(alpha = 0.45f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(14.dp)
                                        .clip(CircleShape)
                                        .background(arenaColors.accentGreen),
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = arenaColors.accentGreen, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("WINNING (জয়েন ও উইথড্র)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text("  |  ", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "৳$animWinning",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = arenaColors.accentGreen,
                                )
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Button(
                                onClick = onAddMoney,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0FA958)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("wallet_add_money_button"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("ADD MONEY", style = MaterialTheme.typography.labelLarge)
                            }
                            Button(
                                onClick = onWithdraw,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("wallet_withdraw_button"),
                            ) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("WITHDRAW", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        val winningBal = profile?.winningBalance ?: 0L
                        OutlinedButton(
                            onClick = { showTransferDialog = true },
                            enabled = !isBusy && winningBal > 0L,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (winningBal > 0L) arenaColors.accentGreen else arenaColors.cardBorder,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("wallet_transfer_button"),
                        ) {
                            Icon(
                                Icons.Rounded.SwapHoriz,
                                contentDescription = null,
                                tint = if (winningBal > 0L) arenaColors.accentGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "উইনিং → ডিপোজিট ব্যালেন্সে ট্রান্সফার",
                                color = if (winningBal > 0L) arenaColors.accentGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "নিরাপত্তা নীতি: ডিপোজিট টাকা কখনো উইনিং ব্যালেন্সে নেওয়া বা উইথড্র করা যায় না।",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            // Segmented Tabs
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, arenaColors.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf("ডিপোজিট", "উইথড্র", "স্টেটমেন্ট").forEachIndexed { idx, title ->
                            val active = selectedTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(if (active) ArenaOrange else Color.Transparent)
                                    .clickable { selectedTab = idx }
                                    .testTag("wallet_tab_$idx"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = title,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.History,
                        title = when (selectedTab) {
                            0 -> "কোনো ডিপোজিট নেই"
                            1 -> "কোনো উইথড্র নেই"
                            else -> "কোনো লেনদেনের তথ্য নেই"
                        },
                        subtitle = when (selectedTab) {
                            0 -> "ওয়ালেটে ব্যালেন্স যোগ করতে 'টাকা যোগ করুন' বাটনে চাপ দিন।"
                            1 -> "ম্যাচ জিতে বিকাশ, নগদ বা রকেটের মাধ্যমে সরাসরি উইথড্র করুন।"
                            else -> "আপনার ডিপোজিট, ম্যাচ এন্ট্রি ফি, উইনিং এবং উইথড্র এখানে দেখা যাবে।"
                        },
                    )
                }
            } else {
                items(filtered, key = { it.id }) { req ->
                    WalletRequestRow(request = req)
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }

    if (showTransferDialog) {
        val winning = profile?.winningBalance ?: 0L
        var transferText by remember { mutableStateOf(winning.coerceAtMost(100L).takeIf { it > 0L }?.toString().orEmpty()) }
        val parsedTransfer = transferText.trim().toLongOrNull() ?: 0L
        val validTransfer = parsedTransfer in 10L..winning

        Dialog(onDismissRequest = { showTransferDialog = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, arenaColors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("উইনিং → ডিপোজিট ট্রান্সফার", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "ম্যাচে জয়েন করার জন্য আপনার উইনিং ব্যালেন্স (৳$winning) থেকে ১:১ হারে ডিপোজিট ব্যালেন্সে পাঠান (সর্বনিম্ন ৳১০)। ডিপোজিট থেকে উইনিং-এ কখনো নেওয়া যায় না।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            "২৫%" to (winning / 4L).coerceAtLeast(10L).coerceAtMost(winning),
                            "৫০%" to (winning / 2L).coerceAtLeast(10L).coerceAtMost(winning),
                            "সব" to winning,
                        ).forEach { (label, valAmt) ->
                            OutlinedButton(
                                onClick = { transferText = valAmt.toString() },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Text("$label (৳$valAmt)", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = transferText,
                        onValueChange = { if (it.length <= 6) transferText = it.filter(Char::isDigit) },
                        label = { Text("ট্রান্সফারের পরিমাণ (৳)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("transfer_amount_input"),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showTransferDialog = false },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) { Text("বাতিল") }
                        Button(
                            onClick = {
                                onTransferToDeposit(parsedTransfer) { showTransferDialog = false }
                            },
                            enabled = !isBusy && validTransfer,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0FA958)),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("transfer_confirm_button"),
                        ) {
                            Text(if (isBusy) "প্রসেস হচ্ছে..." else "ট্রান্সফার ৳$parsedTransfer")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WalletRequestRow(request: WalletRequest) {
    val arenaColors = LocalArenaColors.current
    val isCredit = request.parsedType == TxType.DEPOSIT ||
        request.parsedType == TxType.WINNING ||
        request.parsedType == TxType.REFERRAL ||
        request.parsedType == TxType.TRANSFER ||
        request.parsedType == TxType.REFUND
    val statusColor = when (request.parsedStatus) {
        TxStatus.PENDING -> ArenaAmberPillText
        TxStatus.COMPLETED -> arenaColors.accentGreen
        TxStatus.REJECTED -> arenaColors.accentRed
    }
    val statusBg = when (request.parsedStatus) {
        TxStatus.PENDING -> ArenaAmberPillBg
        TxStatus.COMPLETED -> arenaColors.accentGreenContainer
        TxStatus.REJECTED -> arenaColors.accentRedContainer
    }
    val dateLabel = remember(request.createdAt) {
        request.createdAt?.toDate()?.let { walletDateFmt.get()?.format(it) } ?: "এইমাত্র"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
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
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(statusBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountBalanceWallet,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${request.parsedType.label} · ${request.provider}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (request.reference.isNotBlank()) {
                    Text(
                        text = "রেফারেন্স: ${request.reference}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = "${request.note.ifBlank { dateLabel }} · $dateLabel",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isCredit) "+" else "-"}৳${request.amount}",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isCredit) arenaColors.accentGreen else arenaColors.accentRed,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Surface(shape = RoundedCornerShape(8.dp), color = statusBg) {
                    Text(
                        text = request.parsedStatus.label,
                        color = statusColor,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

/**
 * Step 1 of 2-Step Bengali Deposit Flow (matches reference Screenshot 3).
 * Player enters Deposit Amount (Min ৳50) -> Proceeds to PaymentGatewayScreen.
 */
@Composable
fun AddMoneyScreen(
    isBusy: Boolean = false,
    onBack: () -> Unit,
    onProceedToPayment: (Long) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var amountText by remember { mutableStateOf("") }
    val parsedAmount = amountText.trim().toLongOrNull() ?: 0L
    val isValidAmount = parsedAmount in 50L..100000L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(arenaColors.isDark)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        ArenaSubTopBar(title = "টাকা যোগ করুন", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Top Header Status Card (matches Screenshot 3 green Active banner)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = arenaColors.accentGreenContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.2.dp, arenaColors.accentGreen.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(arenaColors.accentGreen.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = arenaColors.accentGreen,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "টাকা যোগ করুন",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "সুরক্ষিত পেমেন্ট গেটওয়ের মাধ্যমে ডিপোজিট",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = arenaColors.accentGreen.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, arenaColors.accentGreen.copy(alpha = 0.55f)),
                    ) {
                        Text(
                            text = "সক্রিয়",
                            color = arenaColors.accentGreen,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            // Amount Input Label
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "পরিমাণ লিখুন (সর্বনিম্ন ৳৫০)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp,
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { if (it.length <= 6) amountText = it.filter(Char::isDigit) },
                    leadingIcon = {
                        Text(
                            text = "৳",
                            color = ArenaCyan,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    placeholder = { Text("পরিমাণ (সর্বনিম্ন ৫০)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_money_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(50L, 100L, 500L, 1000L).forEach { preset ->
                        val selected = parsedAmount == preset
                        OutlinedButton(
                            onClick = { amountText = preset.toString() },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) ArenaOrange else arenaColors.cardBorder,
                            ),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) {
                            Text(
                                text = "৳$preset",
                                color = if (selected) ArenaOrange else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
                if (amountText.isNotBlank() && !isValidAmount) {
                    Text(
                        text = if (parsedAmount < 50L) "সর্বনিম্ন ডিপোজিট ৳৫০ টাকা।" else "সর্বোচ্চ ডিপোজিট সীমা ৳১,০০,০০০।",
                        style = MaterialTheme.typography.bodySmall,
                        color = arenaColors.accentRed,
                    )
                }
            }

            // Green Proceed CTA
            Button(
                onClick = { onProceedToPayment(parsedAmount) },
                enabled = !isBusy && isValidAmount,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10A352)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("add_money_proceed_button"),
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "পেমেন্টে এগিয়ে যান",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }

            // Trust & Security Bullets Card (matches Screenshot 3 bottom box)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, arenaColors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    TrustBulletRow(
                        icon = Icons.Rounded.Security,
                        tint = ArenaCyan,
                        text = "আমাদের সুরক্ষিত পেমেন্ট গেটওয়ে দ্বারা পরিচালিত",
                    )
                    TrustBulletRow(
                        icon = Icons.Rounded.Bolt,
                        tint = Color(0xFFF59E0B),
                        text = "যাচাইকৃত TrxID হলে তাৎক্ষণিক ব্যালেন্স যোগ হবে",
                    )
                    TrustBulletRow(
                        icon = Icons.Rounded.HeadsetMic,
                        tint = arenaColors.accentGreen,
                        text = "পেমেন্ট যোগ না হলে সাপোর্টে যোগাযোগ করুন",
                    )
                }
            }
        }
    }
}

@Composable
private fun TrustBulletRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    text: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Step 2 of 2-Step Bengali Deposit Flow (matches reference Screenshots 2 & 1).
 * Shows Invoice Summary + Mobile Banking Grid -> Expands Exact 6 Numbered Bengali Steps on selection.
 */
@Composable
fun PaymentGatewayScreen(
    playerTag: String,
    amount: Long,
    invoiceId: String,
    paymentConfig: PaymentConfig,
    isBusy: Boolean,
    onClose: () -> Unit,
    onCopyToast: (String) -> Unit,
    onSubmitDeposit: (PaymentChannel, String) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val clipboard = LocalClipboardManager.current
    var selectedChannel by remember { mutableStateOf<PaymentChannel?>(null) }
    var trxId by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(arenaColors.isDark)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Header matching reference Screenshots 1 & 2
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose, modifier = Modifier.testTag("gateway_close_button")) {
                Icon(Icons.Rounded.Close, contentDescription = "বন্ধ করুন", tint = MaterialTheme.colorScheme.onSurface)
            }
            Text(
                text = "পেমেন্ট গেটওয়ে",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { selectedChannel = null; trxId = "" }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "রিসেট করুন", tint = ArenaOrange)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Invoice Summary Card (matches Screenshots 1 & 2)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, arenaColors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = playerTag.ifBlank { "PLAYER" },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "৳ $amount.00 BDT",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = ArenaOrange,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "ইনভয়েস: $invoiceId",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    selectedChannel?.let { ch ->
                        ProviderLogoTile(channel = ch, sizeDp = 48)
                    } ?: Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(arenaColors.accentTeal.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ArenaOrange, modifier = Modifier.size(22.dp))
                    }
                }
            }

            // Tab Heading ("মোবাইল ব্যাংকিং")
            Column {
                Text(
                    text = "মোবাইল ব্যাংকিং",
                    color = ArenaOrange,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(6.dp))
                Box(modifier = Modifier.width(126.dp).height(3.dp).background(ArenaOrange))
                HorizontalDivider(color = arenaColors.cardBorder)
            }

            // 2-Column Mobile Banking Tiles (matches Screenshot 2)
            val rows = PaymentChannel.entries.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        pair.forEach { channel ->
                            val isSelected = selectedChannel == channel
                            val brandColor = when (channel) {
                                PaymentChannel.BKASH -> BkashPink
                                PaymentChannel.NAGAD -> NagadOrange
                                PaymentChannel.ROCKET -> RocketPurple
                            }
                            Surface(
                                onClick = { selectedChannel = channel },
                                shape = RoundedCornerShape(18.dp),
                                color = if (isSelected) brandColor.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) brandColor else arenaColors.cardBorder,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(126.dp)
                                    .testTag("gateway_channel_${channel.name.lowercase()}"),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    ProviderLogoTile(channel = channel, sizeDp = 52)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = channel.banglaName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = paymentConfig.typeFor(channel).uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                        color = brandColor,
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            // Selected Channel: Exact 6 Numbered Steps + TrxID Verification (matches Screenshot 1 in Bengali)
            AnimatedVisibility(
                visible = selectedChannel != null,
                enter = fadeIn() + expandVertically(),
            ) {
                selectedChannel?.let { channel ->
                    val enabled = paymentConfig.isEnabled(channel)
                    val number = paymentConfig.numberFor(channel).trim()
                    val accountType = paymentConfig.typeFor(channel)
                    val actionMethod = if (accountType.equals("Merchant", true)) "Payment" else "Send Money"
                    val cleanTrx = trxId.trim().uppercase().replace(Regex("[^A-Z0-9_-]"), "")
                    val trxValid = cleanTrx.length in 6..24 && cleanTrx.toSet().size >= 3
                    val isNumberReady = enabled && number.isNotBlank()

                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, arenaColors.cardBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                // Step 1
                                GatewayStepRow(stepNumber = "১") {
                                    Text(
                                        text = buildAnnotatedString {
                                            append("${channel.ussdCode} ডায়াল করুন অথবা ")
                                            withStyle(SpanStyle(color = ArenaOrange, fontWeight = FontWeight.Bold)) {
                                                append(channel.banglaName)
                                            }
                                            append(" অ্যাপ ওপেন করুন।")
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }

                                // Step 2
                                GatewayStepRow(stepNumber = "২") {
                                    Text(
                                        text = buildAnnotatedString {
                                            append("সিলেক্ট করুন: ")
                                            withStyle(SpanStyle(color = ArenaOrange, fontWeight = FontWeight.Bold)) {
                                                append(actionMethod)
                                            }
                                            append(" ($accountType)")
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }

                                // Step 3 (Live Number + Copy Button)
                                GatewayStepRow(stepNumber = "৩") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "নাম্বার লিখুন:",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            if (isNumberReady) {
                                                Text(
                                                    text = number,
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = ArenaOrange,
                                                )
                                            } else {
                                                Text(
                                                    text = "${channel.banglaName} সাময়িক বন্ধ — অন্য মাধ্যমে ডিপোজিট করুন",
                                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                    color = arenaColors.accentRed,
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        OutlinedButton(
                                            onClick = {
                                                if (isNumberReady) {
                                                    clipboard.setText(AnnotatedString(number))
                                                    onCopyToast("${channel.banglaName} নাম্বার কপি হয়েছে!")
                                                }
                                            },
                                            enabled = isNumberReady,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, arenaColors.accentTeal.copy(alpha = 0.5f)),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.height(48.dp),
                                        ) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = "নাম্বার কপি", tint = arenaColors.accentTeal, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("কপি", color = arenaColors.accentTeal, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }

                                // Step 4 (Amount + Copy Button)
                                GatewayStepRow(stepNumber = "৪") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "পরিমাণ লিখুন:",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Text(
                                                text = "$amount.00 BDT",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = ArenaOrange,
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        OutlinedButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(amount.toString()))
                                                onCopyToast("পরিমাণ ৳$amount কপি হয়েছে!")
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, arenaColors.accentTeal.copy(alpha = 0.5f)),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.height(48.dp),
                                        ) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = "পরিমাণ কপি", tint = arenaColors.accentTeal, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("কপি", color = arenaColors.accentTeal, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }

                                // Step 5
                                GatewayStepRow(stepNumber = "৫") {
                                    Text(
                                        text = buildAnnotatedString {
                                            append("এখন আপনার ")
                                            withStyle(SpanStyle(color = ArenaOrange, fontWeight = FontWeight.Bold)) {
                                                append(channel.banglaName)
                                            }
                                            append(" পিন দিয়ে পেমেন্ট কনফার্ম করুন।")
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }

                                // Step 6
                                GatewayStepRow(stepNumber = "৬") {
                                    Text(
                                        text = "নিচের বক্সে ট্রানজেকশন আইডি (TrxID) লিখে 'পেমেন্ট যাচাই করুন' বাটনে চাপ দিন।",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }

                        // Transaction ID Input + Submit
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "ট্রানজেকশন আইডি (TrxID)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            OutlinedTextField(
                                value = trxId,
                                onValueChange = { raw -> trxId = raw.uppercase().replace(Regex("[^A-Z0-9_-]"), "").take(24) },
                                placeholder = { Text("ট্রানজেকশন আইডি লিখুন (যেমন: BKD94A7X2Q)") },
                                supportingText = {
                                    Text(
                                        text = if (trxId.isNotEmpty() && !trxValid) {
                                            "৬–২৪ অক্ষরের সঠিক TrxID দিন"
                                        } else {
                                            "ভুয়া TrxID দিলে ব্যালেন্স যোগ হবে না; যাচাইয়ের পর স্বয়ংক্রিয়ভাবে বা অ্যাডমিন দ্বারা যুক্ত হবে।"
                                        },
                                        color = if (trxId.isNotEmpty() && !trxValid) arenaColors.accentRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("gateway_trx_input"),
                            )
                        }

                        Button(
                            onClick = { onSubmitDeposit(channel, cleanTrx) },
                            enabled = !isBusy && trxValid && isNumberReady,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E8F6B)),
                            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("gateway_submit_button"),
                        ) {
                            Text(
                                text = if (isBusy) "যাচাই হচ্ছে..." else "পেমেন্ট যাচাই করুন",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "২৫৬-বিট এনক্রিপশন ও অ্যান্টি-ডুপ্লিকেট শিল্ড দ্বারা সুরক্ষিত",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun GatewayStepRow(
    stepNumber: String,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color(0xFF10323E)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stepNumber,
                color = ArenaCyan,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            )
        }
        Spacer(Modifier.width(12.dp))
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
    }
}

@Composable
fun WithdrawScreen(
    profile: UserProfile?,
    paymentConfig: PaymentConfig = PaymentConfig(),
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmitWithdraw: (PaymentChannel, String, Long) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var channel by remember { mutableStateOf(PaymentChannel.BKASH) }
    var number by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    val amount = amountText.trim().toLongOrNull() ?: 0L
    val winning = profile?.winningBalance ?: 0L
    val isBanned = profile?.banned == true
    val configuredMax = paymentConfig.withdrawMaxLimit
    val effectiveMax = if (configuredMax == 0L) 100000L else configuredMax.coerceIn(100L, 100000L)
    val maxLabel = if (configuredMax == 0L) "আনলিমিটেড" else "৳$effectiveMax"
    val canSubmit = !isBusy && !isBanned && amount in 100L..effectiveMax && amount <= winning && number.trim().length >= 8

    Column(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(arenaColors.isDark)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        ArenaSubTopBar(title = "উইনিং টাকা উত্তোলন", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (isBanned) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = arenaColors.accentRedContainer,
                    border = BorderStroke(1.dp, arenaColors.accentRed),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = arenaColors.accentRed, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "অ্যাকাউন্ট সাসপেন্ড করা হয়েছে — উইথড্র বন্ধ রয়েছে।",
                            color = arenaColors.accentRed,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, arenaColors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("উত্তোলনযোগ্য উইনিং ব্যালেন্স", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("৳ $winning", style = MaterialTheme.typography.headlineLarge, color = arenaColors.accentGreen)
                    Text(
                        text = "সর্বনিম্ন ৳১০০ · সর্বোচ্চ সীমা: $maxLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = ArenaOrange,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "শুধুমাত্র উইনিং ব্যালেন্স থেকেই উইথড্র করা যাবে। ডিপোজিট ব্যালেন্স (৳${profile?.balance ?: 0L}) দিয়ে শুধু ম্যাচ খেলা যাবে।",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                PaymentChannel.entries.forEach { ch ->
                    val selected = channel == ch
                    val brandColor = when (ch) {
                        PaymentChannel.BKASH -> BkashPink
                        PaymentChannel.NAGAD -> NagadOrange
                        PaymentChannel.ROCKET -> RocketPurple
                    }
                    Surface(
                        onClick = { channel = ch },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) brandColor.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) brandColor else arenaColors.cardBorder),
                        modifier = Modifier.weight(1f).height(94.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            ProviderLogoTile(channel = ch, sizeDp = 42)
                            Spacer(Modifier.height(6.dp))
                            Text(ch.banglaName, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            OutlinedTextField(
                value = number,
                onValueChange = { number = it.take(15) },
                label = { Text("${channel.banglaName} পার্সোনাল নাম্বার") },
                placeholder = { Text("01XXXXXXXXX") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth().testTag("withdraw_number_input"),
            )
            OutlinedTextField(
                value = amountText,
                onValueChange = { if (it.length <= 6) amountText = it.filter(Char::isDigit) },
                label = { Text("পরিমাণ (৳)") },
                placeholder = { Text("১০০ – $maxLabel") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input"),
            )

            if (amount > 0L && amount < 100L) {
                Text("সর্বনিম্ন উইথড্র পরিমাণ ৳১০০ টাকা।", color = arenaColors.accentRed, style = MaterialTheme.typography.bodySmall)
            } else if (amount > effectiveMax) {
                Text("প্রতি রিকোয়েস্টে সর্বোচ্চ উইথড্র সীমা $maxLabel।", color = arenaColors.accentRed, style = MaterialTheme.typography.bodySmall)
            } else if (amount > winning) {
                Text("পর্যাপ্ত উইনিং ব্যালেন্স নেই (বর্তমান: ৳$winning)। ডিপোজিট টাকা উইথড্র করা যায় না।", color = arenaColors.accentRed, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = { onSubmitWithdraw(channel, number, amount) },
                enabled = canSubmit,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("withdraw_submit_button"),
            ) {
                Text(if (isBusy) "পাঠানো হচ্ছে..." else "উইথড্র রিকোয়েস্ট পাঠান")
            }
        }
    }
}

private val walletDateFmt = ThreadLocal.withInitial {
    SimpleDateFormat("dd MMM, hh:mm a", Locale.US)
}
