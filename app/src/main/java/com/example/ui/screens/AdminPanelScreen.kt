package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import com.example.data.ArenaCatalog
import com.example.data.DailyLedgerCalculator
import com.example.data.DailyLedgerEntry
import com.example.data.model.ADMIN_EMAIL
import com.example.data.model.IncomingPayment
import com.example.data.model.MatchParticipant
import com.example.data.model.ModePrizePreset
import com.example.data.model.ModeratorAccess
import com.example.data.RemoteWebhookPaymentVerifier
import com.example.data.model.PaymentChannel
import com.example.data.model.PaymentConfig
import com.example.data.model.PaymentVerificationMode
import com.example.data.model.PlayerSettlementInput
import com.example.data.model.SupportMessage
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.data.model.TxStatus
import com.example.data.model.TxType
import com.example.data.model.UserProfile
import com.example.data.model.WalletRequest
import com.example.ui.components.ArenaSubTopBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LiveMatchCountdownPill
import com.example.ui.components.ProviderLogoTile
import com.example.ui.components.arenaCyberBackdrop
import com.example.ui.components.formatCountdown
import com.example.ui.components.rememberArenaClockMillis
import com.example.ui.theme.ArenaAmberPillBg
import com.example.ui.theme.ArenaAmberPillText
import com.example.ui.theme.ArenaCyan
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.LocalArenaColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun AdminPanelScreen(
    allRequests: List<WalletRequest>,
    incomingPayments: List<IncomingPayment> = emptyList(),
    tournaments: List<Tournament>,
    allUsers: List<UserProfile>,
    allSupport: List<SupportMessage>,
    paymentConfig: PaymentConfig,
    modePresets: Map<String, ModePrizePreset> = emptyMap(),
    adminMatchParticipants: List<MatchParticipant> = emptyList(),
    isPrimaryAdmin: Boolean = true,
    moderators: List<ModeratorAccess> = emptyList(),
    isBusy: Boolean,
    syncError: String?,
    onBack: () -> Unit,
    onCopyToast: (String) -> Unit,
    onSelectMatchForAdmin: (String?) -> Unit = {},
    onApproveRequest: (WalletRequest, Long?, () -> Unit) -> Unit,
    onRejectRequest: (WalletRequest, String) -> Unit,
    onAddIncomingPayment: (String, String, Long, () -> Unit) -> Unit = { _, _, _, _ -> },
    onBroadcastNotification: (String, String, String, String, () -> Unit) -> Unit = { _, _, _, _, _ -> },
    onAdjustUserBalance: (UserProfile, String, Long, String, () -> Unit) -> Unit,
    onUpdatePlayerDetails: (UserProfile, String, String, String, String, () -> Unit) -> Unit,
    onSetUserBan: (UserProfile, Boolean, String, () -> Unit) -> Unit = { _, _, _, _ -> },
    onAddModerator: (UserProfile, () -> Unit) -> Unit = { _, _ -> },
    onRemoveModerator: (String, String, () -> Unit) -> Unit = { _, _, _ -> },
    onSaveModePreset: (ModePrizePreset, () -> Unit) -> Unit = { _, _ -> },
    onCreateTournament: (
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
    ) -> Unit,
    onUpdateTournament: (String, TournamentStatus, String, String, String, Long, () -> Unit) -> Unit,
    onToggleTournamentVisibility: (Tournament, Boolean, () -> Unit) -> Unit = { _, _, _ -> },
    onDeleteTournament: (Tournament, () -> Unit) -> Unit = { _, _ -> },
    onRefundPlayer: (Tournament, MatchParticipant, () -> Unit) -> Unit = { _, _, _ -> },
    onPaySingleParticipant: (Tournament, MatchParticipant, Long, Long?, Int, Long, () -> Unit) -> Unit = { _, _, _, _, _, _, _ -> },
    onMarkMatchCompleted: (Tournament, List<MatchParticipant>, () -> Unit) -> Unit = { _, _, _ -> },
    onSettleMatchResults: (Tournament, List<PlayerSettlementInput>, () -> Unit) -> Unit = { _, _, _ -> },
    onAwardWinner: (Tournament, UserProfile, Long, () -> Unit) -> Unit,
    onSavePaymentConfig: (
        bkashNumber: String,
        bkashEnabled: Boolean,
        bkashType: String,
        nagadNumber: String,
        nagadEnabled: Boolean,
        nagadType: String,
        rocketNumber: String,
        rocketEnabled: Boolean,
        rocketType: String,
        announcement: String,
        autoDepositEnabled: Boolean,
        autoDepositMaxLimit: Long,
        withdrawMaxLimit: Long,
        telegramSupportUrl: String,
        depositGuideVideoUrl: String,
        matchGuideVideoUrl: String,
        gatewayMode: String,
        webhookEndpointUrl: String,
        bkashAutoEnabled: Boolean,
        nagadAutoEnabled: Boolean,
        rocketAutoEnabled: Boolean,
    ) -> Unit,
    onReplySupport: (String, String, String, String, () -> Unit) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var activeTab by remember { mutableIntStateOf(0) }
    val pendingDepositCount = remember(allRequests) {
        allRequests.count { it.parsedStatus == TxStatus.PENDING && it.parsedType == TxType.DEPOSIT }
    }
    val pendingWithdrawCount = remember(allRequests) {
        allRequests.count { it.parsedStatus == TxStatus.PENDING && it.parsedType == TxType.WITHDRAWAL }
    }
    val pendingCount = pendingDepositCount + pendingWithdrawCount

    val tabs = listOf(
        "ডিপোজিট/উইথড্র${if (pendingCount > 0) " ($pendingCount)" else ""}",
        "ম্যাচ (${tournaments.size})",
        "প্লেয়ার (${allUsers.size})",
        "পেমেন্ট",
        "সাপোর্ট",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(arenaColors.isDark)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        ArenaSubTopBar(
            title = if (isPrimaryAdmin) "Admin Control Panel" else "Moderator Panel",
            onBack = onBack,
            trailing = {
                val badgeTint = if (isPrimaryAdmin) ArenaOrange else ArenaCyan
                Surface(shape = RoundedCornerShape(10.dp), color = badgeTint.copy(alpha = 0.16f)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = badgeTint, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isPrimaryAdmin) "OWNER" else "MODERATOR",
                            color = badgeTint,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            },
        )

        if (isBusy) {
            LinearProgressIndicator(
                color = ArenaOrange,
                trackColor = arenaColors.cardBorder,
                modifier = Modifier.fillMaxWidth().height(3.dp),
            )
        }

        if (!syncError.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = arenaColors.accentRedContainer,
                border = BorderStroke(1.dp, arenaColors.accentRed.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = arenaColors.accentRed, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Sync Warning: $syncError",
                        color = arenaColors.accentRed,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        // Top KPI Summary Strip with separate Deposit & Withdraw pending counters
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AdminKpiChip("ডিপোজিট পেন্ডিং", pendingDepositCount.toString(), if (pendingDepositCount > 0) arenaColors.accentGreen else MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
            AdminKpiChip("উইথড্র পেন্ডিং", pendingWithdrawCount.toString(), if (pendingWithdrawCount > 0) arenaColors.accentRed else MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
            AdminKpiChip("ম্যাচ", tournaments.size.toString(), Color(0xFF38BDF8), Modifier.weight(1f))
            AdminKpiChip("প্লেয়ার", allUsers.size.toString(), arenaColors.accentGold, Modifier.weight(1f))
        }

        Spacer(Modifier.height(10.dp))

        // Scrollable Command Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            tabs.forEachIndexed { idx, label ->
                val selected = activeTab == idx
                Surface(
                    onClick = { activeTab = idx },
                    shape = RoundedCornerShape(20.dp),
                    color = if (selected) ArenaOrange else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (selected) ArenaOrange else arenaColors.cardBorder),
                    modifier = Modifier.height(48.dp).testTag("admin_tab_$idx"),
                ) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        when (activeTab) {
            0 -> AdminRequestsTab(
                allRequests = allRequests,
                isBusy = isBusy,
                onCopyToast = onCopyToast,
                onApprove = onApproveRequest,
                onReject = onRejectRequest,
            )
            1 -> AdminMatchesTab(
                tournaments = tournaments,
                allUsers = allUsers,
                modePresets = modePresets,
                adminMatchParticipants = adminMatchParticipants,
                isBusy = isBusy,
                onSelectMatchForAdmin = onSelectMatchForAdmin,
                onSaveModePreset = onSaveModePreset,
                onCreateTournament = onCreateTournament,
                onUpdateTournament = onUpdateTournament,
                onToggleTournamentVisibility = onToggleTournamentVisibility,
                onDeleteTournament = onDeleteTournament,
                onRefundPlayer = onRefundPlayer,
                onPaySingleParticipant = onPaySingleParticipant,
                onMarkMatchCompleted = onMarkMatchCompleted,
                onSettleMatchResults = onSettleMatchResults,
                onAwardWinner = onAwardWinner,
            )
            2 -> AdminPlayersTab(
                allUsers = allUsers,
                isPrimaryAdmin = isPrimaryAdmin,
                moderators = moderators,
                isBusy = isBusy,
                onCopyToast = onCopyToast,
                onAdjustUserBalance = onAdjustUserBalance,
                onUpdatePlayerDetails = onUpdatePlayerDetails,
                onSetUserBan = onSetUserBan,
                onAddModerator = onAddModerator,
                onRemoveModerator = onRemoveModerator,
            )
            3 -> AdminPaymentsTab(
                paymentConfig = paymentConfig,
                incomingPayments = incomingPayments,
                isBusy = isBusy,
                onAddIncomingPayment = onAddIncomingPayment,
                onBroadcastNotification = onBroadcastNotification,
                onSave = onSavePaymentConfig,
            )
            4 -> AdminSupportTab(
                allSupport = allSupport,
                isBusy = isBusy,
                onReply = onReplySupport,
            )
        }
    }
}

@Composable
private fun AdminKpiChip(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    val arenaColors = LocalArenaColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, arenaColors.cardBorder),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = tint, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp))
        }
    }
}

@Composable
private fun AdminRequestsTab(
    allRequests: List<WalletRequest>,
    isBusy: Boolean,
    onCopyToast: (String) -> Unit,
    onApprove: (WalletRequest, Long?, () -> Unit) -> Unit,
    onReject: (WalletRequest, String) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val clipboard = LocalClipboardManager.current
    // 0 = Deposit Side, 1 = Withdraw Side, 2 = Daily Deposit/Withdraw Report
    var sectionTab by remember { mutableIntStateOf(0) }
    var showDepositHistory by remember { mutableStateOf(false) }
    var showWithdrawHistory by remember { mutableStateOf(false) }
    var approveTarget by remember { mutableStateOf<WalletRequest?>(null) }
    var rejectTarget by remember { mutableStateOf<WalletRequest?>(null) }

    val ledger = remember(allRequests) { DailyLedgerCalculator.compute(allRequests) }

    val depositList = remember(allRequests, showDepositHistory) {
        allRequests.filter { req ->
            req.parsedType == TxType.DEPOSIT &&
                if (showDepositHistory) req.parsedStatus != TxStatus.PENDING else req.parsedStatus == TxStatus.PENDING
        }
    }
    val withdrawList = remember(allRequests, showWithdrawHistory) {
        allRequests.filter { req ->
            req.parsedType == TxType.WITHDRAWAL &&
                if (showWithdrawHistory) req.parsedStatus != TxStatus.PENDING else req.parsedStatus == TxStatus.PENDING
        }
    }

    val depositAccent = Color(0xFF10B981)
    val withdrawAccent = Color(0xFFEF4444)

    Column(modifier = Modifier.fillMaxSize()) {
        // Live Today's Deposit vs Withdraw Summary Card (Bangladesh Time)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, arenaColors.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("admin_daily_summary_card"),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Assessment,
                        contentDescription = "আজকের হিসাব",
                        tint = ArenaCyan,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "আজকের হিসাব (${ledger.todayKey})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (ledger.todayNet >= 0L) depositAccent.copy(alpha = 0.14f) else withdrawAccent.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = "নিট ${if (ledger.todayNet >= 0L) "+" else ""}৳${ledger.todayNet}",
                            color = if (ledger.todayNet >= 0L) depositAccent else withdrawAccent,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Today Deposit Box (Clickable to jump to Deposit tab)
                    Surface(
                        onClick = { sectionTab = 0 },
                        shape = RoundedCornerShape(14.dp),
                        color = depositAccent.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, depositAccent.copy(alpha = if (sectionTab == 0) 0.9f else 0.35f)),
                        modifier = Modifier.weight(1f).testTag("admin_today_deposit_card"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ArrowDownward, contentDescription = null, tint = depositAccent, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("আজকের ডিপোজিট", color = depositAccent, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                            Text(
                                text = "৳${ledger.todayDeposit}",
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            )
                            Text(
                                text = "${ledger.todayDepositCount} টি একসেপ্ট · পেন্ডিং ${ledger.pendingDepositCount}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            )
                        }
                    }

                    // Today Withdraw Box (Clickable to jump to Withdraw tab)
                    Surface(
                        onClick = { sectionTab = 1 },
                        shape = RoundedCornerShape(14.dp),
                        color = withdrawAccent.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, withdrawAccent.copy(alpha = if (sectionTab == 1) 0.9f else 0.35f)),
                        modifier = Modifier.weight(1f).testTag("admin_today_withdraw_card"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = withdrawAccent, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("আজকের উইথড্র", color = withdrawAccent, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                            Text(
                                text = "৳${ledger.todayWithdraw}",
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            )
                            Text(
                                text = "${ledger.todayWithdrawCount} টি একসেপ্ট · পেন্ডিং ${ledger.pendingWithdrawCount}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // 3 Completely Separate Sides: Deposits | Withdrawals | Daily Ledger
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                Triple(0, "ডিপোজিট (${ledger.pendingDepositCount})", depositAccent),
                Triple(1, "উইথড্র (${ledger.pendingWithdrawCount})", withdrawAccent),
                Triple(2, "দৈনিক হিসাব", ArenaCyan),
            ).forEach { (idx, label, accent) ->
                val active = sectionTab == idx
                Surface(
                    onClick = { sectionTab = idx },
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) accent else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (active) accent else arenaColors.cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_req_section_$idx"),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                        Text(
                            text = label,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        when (sectionTab) {
            0 -> {
                // DEDICATED DEPOSIT SIDE
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(false to "পেন্ডিং ডিপোজিট (${ledger.pendingDepositCount})", true to "ডিপোজিট হিস্ট্রি").forEach { (isHist, label) ->
                        val active = showDepositHistory == isHist
                        Surface(
                            onClick = { showDepositHistory = isHist },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) depositAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (active) depositAccent else arenaColors.cardBorder),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("admin_deposit_filter_${if (isHist) "history" else "pending"}"),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                                Text(
                                    text = label,
                                    color = if (active) depositAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (depositList.isEmpty()) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Rounded.ArrowDownward,
                            title = if (showDepositHistory) "কোনো ডিপোজিট হিস্ট্রি নেই" else "কোনো পেন্ডিং ডিপোজিট নেই",
                            subtitle = if (showDepositHistory) {
                                "একসেপ্ট বা রিজেক্ট হওয়া সব ডিপোজিট রিকোয়েস্ট এখানে আলাদাভাবে দেখাবে।"
                            } else {
                                "প্লেয়ারদের বিকাশ/নগদ/রকেট ডিপোজিট রিকোয়েস্ট শুধুমাত্র এই সেকশনে আসবে।"
                            },
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(depositList, key = { it.id }) { req ->
                            AdminWalletRequestCard(
                                req = req,
                                accentColor = depositAccent,
                                isBusy = isBusy,
                                onCopy = { value ->
                                    clipboard.setText(AnnotatedString(value))
                                    onCopyToast("Copied $value")
                                },
                                onAcceptClick = { approveTarget = req },
                                onRejectClick = { rejectTarget = req },
                            )
                        }
                    }
                }
            }

            1 -> {
                // DEDICATED WITHDRAW SIDE
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(false to "পেন্ডিং উইথড্র (${ledger.pendingWithdrawCount})", true to "উইথড্র হিস্ট্রি").forEach { (isHist, label) ->
                        val active = showWithdrawHistory == isHist
                        Surface(
                            onClick = { showWithdrawHistory = isHist },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) withdrawAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (active) withdrawAccent else arenaColors.cardBorder),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("admin_withdraw_filter_${if (isHist) "history" else "pending"}"),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                                Text(
                                    text = label,
                                    color = if (active) withdrawAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (withdrawList.isEmpty()) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Rounded.ArrowUpward,
                            title = if (showWithdrawHistory) "কোনো উইথড্র হিস্ট্রি নেই" else "কোনো পেন্ডিং উইথড্র নেই",
                            subtitle = if (showWithdrawHistory) {
                                "একসেপ্ট বা রিজেক্ট হওয়া সব উইথড্র রিকোয়েস্ট এখানে আলাদাভাবে দেখাবে।"
                            } else {
                                "প্লেয়ারদের উইথড্র রিকোয়েস্ট ডিপোজিট থেকে সম্পূর্ণ আলাদা হয়ে এখানে আসবে।"
                            },
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(withdrawList, key = { it.id }) { req ->
                            AdminWalletRequestCard(
                                req = req,
                                accentColor = withdrawAccent,
                                isBusy = isBusy,
                                onCopy = { value ->
                                    clipboard.setText(AnnotatedString(value))
                                    onCopyToast("Copied $value")
                                },
                                onAcceptClick = { onApprove(req, null) {} },
                                onRejectClick = { rejectTarget = req },
                            )
                        }
                    }
                }
            }

            else -> {
                // DAILY END-OF-DAY DEPOSIT / WITHDRAW REPORT
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "মোট সর্বকালের সারসংক্ষেপ",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ArenaCyan,
                                    fontWeight = FontWeight.Bold,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column {
                                        Text("মোট ডিপোজিট", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("৳${ledger.allTimeDeposit}", style = MaterialTheme.typography.titleMedium, color = depositAccent, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("মোট উইথড্র", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("৳${ledger.allTimeWithdraw}", style = MaterialTheme.typography.titleMedium, color = withdrawAccent, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("নিট ব্যালেন্স", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = "${if (ledger.allTimeNet >= 0L) "+" else ""}৳${ledger.allTimeNet}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (ledger.allTimeNet >= 0L) depositAccent else withdrawAccent,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (ledger.dailyRows.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Assessment,
                                title = "এখনও কোনো দৈনিক হিসাব তৈরি হয়নি",
                                subtitle = "ডিপোজিট বা উইথড্র একসেপ্ট করলেই প্রতিদিনের মোট হিসাব এখানে তারিখ অনুযায়ী সেভ ও শো হবে।",
                            )
                        }
                    } else {
                        items(ledger.dailyRows, key = { it.dateKey }) { row ->
                            DailyLedgerRowCard(
                                row = row,
                                depositAccent = depositAccent,
                                withdrawAccent = withdrawAccent,
                            )
                        }
                    }
                }
            }
        }
    }

    approveTarget?.let { req ->
        var amountInput by remember(req.id) {
            mutableStateOf(if (req.amount > 0L) req.amount.toString() else "")
        }
        val parsedConfirmed = amountInput.trim().toLongOrNull() ?: 0L
        Dialog(onDismissRequest = { approveTarget = null }) {
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("ডিপোজিট ভেরিফাই ও একসেপ্ট", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "${req.playerTag} · ${req.provider} TrxID: ${req.reference}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it.filter(Char::isDigit).take(6) },
                        label = { Text("রিসিভ করা সঠিক টাকা (৳)") },
                        placeholder = { Text("Enter exact ৳ received") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("admin_confirm_deposit_amount"),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { approveTarget = null }, modifier = Modifier.weight(1f).height(48.dp)) { Text("বাতিল") }
                        Button(
                            onClick = {
                                onApprove(req, parsedConfirmed) { approveTarget = null }
                            },
                            enabled = !isBusy && parsedConfirmed > 0L,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0FA958)),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("admin_confirm_deposit_submit"),
                        ) { Text("৳$parsedConfirmed এড করুন") }
                    }
                }
            }
        }
    }

    rejectTarget?.let { req ->
        var reason by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { rejectTarget = null }) {
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (req.parsedType == TxType.DEPOSIT) "ডিপোজিট রিজেক্ট করুন" else "উইথড্র রিজেক্ট করুন",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = if (req.parsedType == TxType.WITHDRAWAL) {
                            "৳${req.amount} স্বয়ংক্রিয়ভাবে ${req.playerTag}-এর উইনিং ব্যালেন্সে রিফান্ড হবে।"
                        } else {
                            "এই ডিপোজিট রিকোয়েস্টটি বাতিল হিসেবে মার্ক করা হবে।"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("কারণ (ঐচ্ছিক)") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { rejectTarget = null }, modifier = Modifier.weight(1f).height(48.dp)) { Text("বাতিল") }
                        Button(
                            onClick = {
                                onReject(req, reason)
                                rejectTarget = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) { Text("রিজেক্ট নিশ্চিত") }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminWalletRequestCard(
    req: WalletRequest,
    accentColor: Color,
    isBusy: Boolean,
    onCopy: (String) -> Unit,
    onAcceptClick: () -> Unit,
    onRejectClick: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val isDeposit = req.parsedType == TxType.DEPOSIT
    val isTrxOnlyPending = isDeposit && req.amount == 0L
    val copyValue = if (isDeposit) req.reference else req.accountNumber
    val timeLabel = remember(req.createdAt, req.updatedAt) { DailyLedgerCalculator.formatRequestTime(req) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (req.parsedStatus == TxStatus.PENDING) 1.25.dp else 1.dp,
            color = if (req.parsedStatus == TxStatus.PENDING) accentColor.copy(alpha = 0.65f) else arenaColors.cardBorder,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.14f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (isDeposit) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = if (isDeposit) "ডিপোজিট" else "উইথড্র",
                            color = accentColor,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(req.playerTag.ifBlank { "PLAYER" }, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(timeLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    text = if (isTrxOnlyPending) "ভেরিফাই ৳?" else "৳${req.amount}",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isTrxOnlyPending) ArenaAmberPillText else accentColor,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                val detail = if (isDeposit) {
                    "${req.provider} · TrxID: ${req.reference}"
                } else {
                    "${req.provider} · নাম্বার: ${req.accountNumber}"
                }
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                IconButton(onClick = { onCopy(copyValue) }) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "কপি করুন", tint = accentColor, modifier = Modifier.size(18.dp))
                }
            }
            if (req.parsedStatus == TxStatus.PENDING) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onAcceptClick,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (isDeposit) Color(0xFF0FA958) else Color(0xFF0284C7)),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("admin_approve_${req.id}"),
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isDeposit) "ডিপোজিট একসেপ্ট" else "উইথড্র একসেপ্ট",
                            maxLines = 1,
                        )
                    }
                    Button(
                        onClick = onRejectClick,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("admin_reject_${req.id}"),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("রিজেক্ট")
                    }
                }
            } else {
                Text(
                    text = "স্ট্যাটাস: ${req.parsedStatus.label}${if (req.note.isNotBlank()) " · ${req.note}" else ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (req.parsedStatus == TxStatus.COMPLETED) arenaColors.accentGreen else arenaColors.accentRed,
                )
            }
        }
    }
}

@Composable
private fun DailyLedgerRowCard(
    row: DailyLedgerEntry,
    depositAccent: Color,
    withdrawAccent: Color,
) {
    val arenaColors = LocalArenaColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, arenaColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(row.displayDate, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (row.netTotal >= 0L) depositAccent.copy(alpha = 0.14f) else withdrawAccent.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = "নিট ${if (row.netTotal >= 0L) "+" else ""}৳${row.netTotal}",
                        color = if (row.netTotal >= 0L) depositAccent else withdrawAccent,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            HorizontalDivider(color = arenaColors.cardBorder.copy(alpha = 0.5f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ডিপোজিট (${row.depositCount} টি)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("৳${row.depositTotal}", style = MaterialTheme.typography.titleMedium, color = depositAccent, fontWeight = FontWeight.Bold)
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text("উইথড্র (${row.withdrawCount} টি)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("৳${row.withdrawTotal}", style = MaterialTheme.typography.titleMedium, color = withdrawAccent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AdminMatchesTab(
    tournaments: List<Tournament>,
    allUsers: List<UserProfile>,
    modePresets: Map<String, ModePrizePreset>,
    adminMatchParticipants: List<MatchParticipant>,
    isBusy: Boolean,
    onSelectMatchForAdmin: (String?) -> Unit,
    onSaveModePreset: (ModePrizePreset, () -> Unit) -> Unit,
    onCreateTournament: (String, String, String, String, String, Long, Long, Long, Long, String, String, Long, Int, List<Long>, Boolean, () -> Unit) -> Unit,
    onUpdateTournament: (String, TournamentStatus, String, String, String, Long, () -> Unit) -> Unit,
    onToggleTournamentVisibility: (Tournament, Boolean, () -> Unit) -> Unit,
    onDeleteTournament: (Tournament, () -> Unit) -> Unit,
    onRefundPlayer: (Tournament, MatchParticipant, () -> Unit) -> Unit,
    onPaySingleParticipant: (Tournament, MatchParticipant, Long, Long?, Int, Long, () -> Unit) -> Unit,
    onMarkMatchCompleted: (Tournament, List<MatchParticipant>, () -> Unit) -> Unit,
    onSettleMatchResults: (Tournament, List<PlayerSettlementInput>, () -> Unit) -> Unit,
    onAwardWinner: (Tournament, UserProfile, Long, () -> Unit) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var showCreate by remember { mutableStateOf(false) }
    var showModePresets by remember { mutableStateOf(false) }
    var editMatch by remember { mutableStateOf<Tournament?>(null) }
    var playersMatch by remember { mutableStateOf<Tournament?>(null) }
    var settleMatch by remember { mutableStateOf<Tournament?>(null) }
    var deleteMatchTarget by remember { mutableStateOf<Tournament?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = { showCreate = true },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier.weight(1.35f).height(50.dp).testTag("admin_create_match_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(5.dp))
                Text("Create Match", maxLines = 1, style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
                onClick = { showModePresets = true },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.7f)),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier.weight(1f).height(50.dp).testTag("admin_mode_presets_button"),
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = null, tint = ArenaCyan, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(5.dp))
                Text("Mode Presets", color = ArenaCyan, maxLines = 1, style = MaterialTheme.typography.labelLarge)
            }
        }
        Spacer(Modifier.height(10.dp))

        if (tournaments.isEmpty()) {
            Box(modifier = Modifier.padding(16.dp)) {
                EmptyStateCard(
                    icon = Icons.Rounded.SportsEsports,
                    title = "No Tournaments Published Yet",
                    subtitle = "Tap Create Match or Mode Presets above to configure default prizes per mode and launch rooms.",
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(tournaments, key = { it.id }) { t ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, arenaColors.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("#${t.matchCode} · ${t.title}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                if (t.isHidden) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = ArenaAmberPillBg,
                                        modifier = Modifier.padding(end = 6.dp),
                                    ) {
                                        Text(
                                            text = "হাইড করা",
                                            color = ArenaAmberPillText,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                                LiveMatchCountdownPill(startAtMillis = t.startAtMillis, status = t.parsedStatus)
                                IconButton(
                                    onClick = { onToggleTournamentVisibility(t, !t.isHidden) {} },
                                    enabled = !isBusy,
                                    modifier = Modifier.testTag("admin_toggle_hide_${t.matchCode}"),
                                ) {
                                    Icon(
                                        imageVector = if (t.isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                        contentDescription = if (t.isHidden) "ম্যাচ দেখান" else "ম্যাচ হাইড করুন",
                                        tint = if (t.isHidden) arenaColors.accentGreen else ArenaGold,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                IconButton(
                                    onClick = { deleteMatchTarget = t },
                                    enabled = !isBusy,
                                    modifier = Modifier.testTag("admin_delete_${t.matchCode}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Delete Match #${t.matchCode}",
                                        tint = arenaColors.accentRed,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Text(
                                "${ArenaCatalog.modeById(t.modeId).title} · ${t.mapName} · ${t.matchType} · ${t.joinedCount}/${t.maxSlots} slots · Entry ৳${t.entryFee} · Prize ৳${t.totalPrize}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                "Room ID: ${t.roomId.ifBlank { "Not set" }} | Pass: ${t.roomPassword.ifBlank { "Not set" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ArenaOrange,
                            )
                            if (t.winnerTag.isNotBlank()) {
                                Text("Winner: ${t.winnerTag} (৳${t.winnerPrize})", color = arenaColors.accentGreen, style = MaterialTheme.typography.labelMedium)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { editMatch = t },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) {
                                    Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("রুম", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(
                                    onClick = {
                                        onSelectMatchForAdmin(t.id)
                                        playersMatch = t
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) {
                                    Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("প্লেয়ার (${t.joinedCount})", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                                }
                                Button(
                                    onClick = {
                                        onSelectMatchForAdmin(t.id)
                                        settleMatch = t
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (t.parsedStatus == TournamentStatus.COMPLETED) Color(0xFF0284C7) else Color(0xFF0FA958),
                                    ),
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("admin_payout_${t.matchCode}"),
                                ) {
                                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (t.parsedStatus == TournamentStatus.COMPLETED) "রেজাল্ট" else "রেজাল্ট ও পে",
                                        maxLines = 1,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showModePresets) {
        ModePresetsDialog(
            modePresets = modePresets,
            isBusy = isBusy,
            onSavePreset = { preset, onDone ->
                onSaveModePreset(preset, onDone)
            },
            onDismiss = { showModePresets = false },
        )
    }

    if (showCreate) {
        CreateTournamentDialog(
            modePresets = modePresets,
            isBusy = isBusy,
            onDismiss = { showCreate = false },
            onSubmit = { modeId, title, sched, map, type, prize, perKill, entry, slots, rId, rPass, startAtMillis, rankCount, rankPrizes, saveAsPreset ->
                onCreateTournament(
                    modeId, title, sched, map, type, prize, perKill, entry, slots, rId, rPass, startAtMillis,
                    rankCount, rankPrizes, saveAsPreset,
                ) {
                    showCreate = false
                }
            },
        )
    }

    editMatch?.let { t ->
        var roomId by remember(t.id) { mutableStateOf(t.roomId) }
        var roomPass by remember(t.id) { mutableStateOf(t.roomPassword) }
        var startAtMillis by remember(t.id) {
            val fallback = ((System.currentTimeMillis() + 30 * 60_000L) / 60_000L) * 60_000L
            mutableLongStateOf(if (t.startAtMillis > 0L) t.startAtMillis else fallback)
        }
        var schedLabel by remember(t.id) {
            mutableStateOf(
                if (t.startAtMillis > 0L) formatStartLabel(t.startAtMillis) else t.scheduleLabel.ifBlank { formatStartLabel(startAtMillis) }
            )
        }
        var status by remember(t.id) { mutableStateOf(t.parsedStatus) }
        Dialog(
            onDismissRequest = { editMatch = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, arenaColors.cardBorder),
                modifier = Modifier.fillMaxWidth().heightIn(max = 680.dp).padding(18.dp).imePadding(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Update #${t.matchCode}", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Joined players will automatically receive Room ID & Password notification when saved.",
                        style = MaterialTheme.typography.labelSmall,
                        color = arenaColors.accentGreen,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TournamentStatus.entries.forEach { st ->
                            Surface(
                                onClick = { status = st },
                                shape = RoundedCornerShape(10.dp),
                                color = if (status == st) ArenaOrange else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(st.label, color = if (status == st) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                    ScheduleDateTimeEditor(
                        startAtMillis = startAtMillis,
                        onStartAtChange = { newMillis ->
                            startAtMillis = newMillis
                            schedLabel = formatStartLabel(newMillis)
                        },
                    )
                    OutlinedTextField(value = schedLabel, onValueChange = { schedLabel = it }, label = { Text("Display Schedule Label") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = roomId, onValueChange = { roomId = it }, label = { Text("Room ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = roomPass, onValueChange = { roomPass = it }, label = { Text("Room Password") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { editMatch = null }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Cancel") }
                        Button(
                            onClick = { onUpdateTournament(t.id, status, roomId, roomPass, schedLabel, startAtMillis) { editMatch = null } },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) { Text("Save & Notify") }
                    }
                }
            }
        }
    }

    playersMatch?.let { t ->
        AdminMatchParticipantsDialog(
            tournament = t,
            participants = adminMatchParticipants,
            isBusy = isBusy,
            onRefund = { p ->
                onRefundPlayer(t, p) {}
            },
            onOpenPayouts = {
                playersMatch = null
                settleMatch = t
            },
            onDismiss = {
                playersMatch = null
                onSelectMatchForAdmin(null)
            },
        )
    }

    settleMatch?.let { t ->
        val liveMatch = tournaments.firstOrNull { it.id == t.id } ?: t
        AdminBulkSettlementDialog(
            tournament = liveMatch,
            participants = adminMatchParticipants,
            allUsers = allUsers,
            isBusy = isBusy,
            onPaySingle = { p, kills, killBonusOverride, rankPos, rankPrize, onPaid ->
                onPaySingleParticipant(liveMatch, p, kills, killBonusOverride, rankPos, rankPrize, onPaid)
            },
            onMarkCompleted = {
                onMarkMatchCompleted(liveMatch, adminMatchParticipants) {
                    settleMatch = null
                    onSelectMatchForAdmin(null)
                }
            },
            onSettle = { settlements ->
                onSettleMatchResults(liveMatch, settlements) {
                    settleMatch = null
                    onSelectMatchForAdmin(null)
                }
            },
            onFallbackSingleAward = { winner, amt ->
                onAwardWinner(liveMatch, winner, amt) {
                    settleMatch = null
                    onSelectMatchForAdmin(null)
                }
            },
            onDismiss = {
                settleMatch = null
                onSelectMatchForAdmin(null)
            },
        )
    }

    deleteMatchTarget?.let { t ->
        Dialog(onDismissRequest = { deleteMatchTarget = null }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, arenaColors.cardBorder),
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Delete Match #${t.matchCode}?", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "\"${t.title}\" and all ${t.joinedCount} participant entries will be permanently removed from Firestore.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { deleteMatchTarget = null },
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) { Text("Cancel") }
                        Button(
                            onClick = {
                                onDeleteTournament(t) { deleteMatchTarget = null }
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("admin_delete_confirm_${t.matchCode}"),
                        ) { Text(if (isBusy) "Deleting..." else "Delete Match") }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMatchParticipantsDialog(
    tournament: Tournament,
    participants: List<MatchParticipant>,
    isBusy: Boolean,
    onRefund: (MatchParticipant) -> Unit,
    onOpenPayouts: () -> Unit,
    onDismiss: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var refundConfirmTarget by remember { mutableStateOf<MatchParticipant?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, arenaColors.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Joined Players · #${tournament.matchCode}", style = MaterialTheme.typography.titleMedium)
                        Text("${participants.size} entries · ${tournament.joinedCount}/${tournament.maxSlots} slots", style = MaterialTheme.typography.labelSmall, color = ArenaCyan)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
                HorizontalDivider(color = arenaColors.cardBorder)

                if (participants.isEmpty()) {
                    Box(modifier = Modifier.padding(20.dp)) {
                        EmptyStateCard(
                            icon = Icons.Rounded.Groups,
                            title = "No Joined Players Yet",
                            subtitle = "Players who join #${tournament.matchCode} will appear here with instant refund & payout controls.",
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        participants.sortedBy { it.slotNumber }.forEach { p ->
                            val refundAmt = tournament.entryFee * p.slotCount
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, if (p.settled || p.paidAmount > 0L) arenaColors.accentGreen.copy(alpha = 0.6f) else arenaColors.cardBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = arenaColors.accentOrangeSoft,
                                    ) {
                                        Text(
                                            text = "Slot #${p.slotNumber}",
                                            color = ArenaOrange,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(p.gamerTag, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        val names = p.teamNames.joinToString(", ").ifBlank { p.gamerTag }
                                        Text(
                                            text = "$names · ${p.slotCount} slot(s)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (p.settled || p.paidAmount > 0L) {
                                            Text(
                                                text = "Paid ৳${p.paidAmount} (Kills ${p.paidKills}${if (p.paidRank > 0) ", #${p.paidRank}" else ""})",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = arenaColors.accentGreen,
                                            )
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { refundConfirmTarget = p },
                                        enabled = !isBusy,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, arenaColors.accentRed.copy(alpha = 0.6f)),
                                        contentPadding = PaddingValues(horizontal = 10.dp),
                                        modifier = Modifier.height(48.dp),
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = arenaColors.accentRed, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Refund ৳$refundAmt", color = arenaColors.accentRed, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = arenaColors.cardBorder)
                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Button(
                            onClick = onOpenPayouts,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0FA958)),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pay Players One-by-One")
                        }
                    }
                }
            }
        }
    }

    refundConfirmTarget?.let { p ->
        val refundAmt = tournament.entryFee * p.slotCount
        Dialog(onDismissRequest = { refundConfirmTarget = null }) {
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Confirm Match Refund", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "৳$refundAmt will return to ${p.gamerTag}'s Deposit Balance and ${p.slotCount} slot(s) will be freed in #${tournament.matchCode}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { refundConfirmTarget = null }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Cancel") }
                        Button(
                            onClick = {
                                onRefund(p)
                                refundConfirmTarget = null
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) { Text("Confirm Refund") }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSettleMatchDialog(
    tournament: Tournament,
    participants: List<MatchParticipant>,
    allUsers: List<UserProfile>,
    isBusy: Boolean,
    onPaySingle: (MatchParticipant, Long, Long?, Int, Long, () -> Unit) -> Unit,
    onMarkCompleted: () -> Unit,
    onSettle: (List<PlayerSettlementInput>) -> Unit,
    onFallbackSingleAward: (UserProfile, Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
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
    val killMoneyTextMap = remember(tournament.id) { mutableStateMapOf<String, String>() }
    val rankMap = remember(tournament.id) { mutableStateMapOf<String, Int>() }
    val playerRankPrizeTextMap = remember(tournament.id) { mutableStateMapOf<String, String>() }

    fun updateKillsFor(uid: String, newKills: Long) {
        val safeKills = newKills.coerceIn(0L, 100L)
        killsTextMap[uid] = safeKills.toString()
        killMoneyTextMap[uid] = (safeKills * tournament.perKill.coerceAtLeast(0L)).toString()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, arenaColors.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 700.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .imePadding(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Players & Payouts · #${tournament.matchCode}", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (isBr) "Pay players one-by-one · Per Kill ৳${tournament.perKill} + Top-$rankCount Ranks" else "CS / eFootball · Winner Prize + Per Kill ৳${tournament.perKill}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArenaCyan,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
                HorizontalDivider(color = arenaColors.cardBorder)

                if (participants.isEmpty()) {
                    var fallbackSearch by remember { mutableStateOf("") }
                    val filteredFallbackUsers = remember(allUsers, fallbackSearch) {
                        val q = fallbackSearch.trim()
                        if (q.isEmpty()) allUsers
                        else allUsers.filter {
                            it.gamerTag.contains(q, ignoreCase = true) ||
                                it.email.contains(q, ignoreCase = true) ||
                                it.playerUid.contains(q, ignoreCase = true)
                        }
                    }
                    var selectedFallbackUser by remember { mutableStateOf(allUsers.firstOrNull()) }
                    var prizeText by remember { mutableStateOf(tournament.totalPrize.toString()) }
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ArenaAmberPillBg,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "No joined players found in participants list for #${tournament.matchCode}. You can still manually search and select a user below:",
                                color = ArenaAmberPillText,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                        OutlinedTextField(
                            value = fallbackSearch,
                            onValueChange = { fallbackSearch = it },
                            label = { Text("Search player by Game ID, email, or #UID") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        filteredFallbackUsers.take(30).forEach { u ->
                            val picked = selectedFallbackUser?.userId == u.userId
                            Surface(
                                onClick = { selectedFallbackUser = u },
                                shape = RoundedCornerShape(10.dp),
                                color = if (picked) arenaColors.accentOrangeSoft else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (picked) ArenaOrange else arenaColors.cardBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    "${u.gamerTag} · ${u.playerUid} · ${u.email.ifBlank { "Player" }}",
                                    color = if (picked) ArenaOrange else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }
                        OutlinedTextField(
                            value = prizeText,
                            onValueChange = { prizeText = it.filter(Char::isDigit) },
                            label = { Text("Winner Prize Amount (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = {
                                val winner = selectedFallbackUser
                                val amount = prizeText.toLongOrNull() ?: 0L
                                if (winner != null && amount > 0L) onFallbackSingleAward(winner, amount)
                            },
                            enabled = !isBusy && selectedFallbackUser != null && (prizeText.toLongOrNull() ?: 0L) > 0L,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0FA958)),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) { Text("Award & Complete Match") }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (isBr) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Editable Rank Prizes (৳)", style = MaterialTheme.typography.labelLarge, color = ArenaOrange)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(3 to "Top 3", 5 to "Top 5").forEach { (rc, lbl) ->
                                        val picked = rankCount == rc
                                        Surface(
                                            onClick = {
                                                rankCount = rc
                                                if (rc == 3) {
                                                    rankMap.entries.filter { it.value > 3 }.map { it.key }.forEach { uid ->
                                                        rankMap[uid] = 0
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (picked) ArenaOrange else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.minimumInteractiveComponentSize().height(36.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                                Text(lbl, color = if (picked) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                            }
                                        }
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                (1..3).forEach { r ->
                                    OutlinedTextField(
                                        value = rankPrizeInputs[r] ?: "0",
                                        onValueChange = { v -> rankPrizeInputs[r] = v.filter(Char::isDigit).take(6) },
                                        label = { Text("#$r Prize") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                            if (rankCount == 5) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    (4..5).forEach { r ->
                                        OutlinedTextField(
                                            value = rankPrizeInputs[r] ?: "0",
                                            onValueChange = { v -> rankPrizeInputs[r] = v.filter(Char::isDigit).take(6) },
                                            label = { Text("#$r Prize") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = rankPrizeInputs[1] ?: tournament.totalPrize.toString(),
                                onValueChange = { v -> rankPrizeInputs[1] = v.filter(Char::isDigit).take(6) },
                                label = { Text("Winner (#1) Prize (৳)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        HorizontalDivider(color = arenaColors.cardBorder)
                        Text("Joined Players · Pay One-by-One or All Together", style = MaterialTheme.typography.labelLarge)

                        participants.sortedBy { it.slotNumber }.forEach { p ->
                            val killsText = killsTextMap[p.userId] ?: "0"
                            val kills = (killsText.toLongOrNull() ?: 0L).coerceIn(0L, 100L)
                            val killMoneyText = killMoneyTextMap[p.userId] ?: (kills * tournament.perKill.coerceAtLeast(0L)).toString()
                            val killMoney = (killMoneyText.toLongOrNull() ?: 0L).coerceAtLeast(0L)
                            val rank = rankMap[p.userId] ?: 0
                            val rankPrizeText = if (rank > 0) {
                                playerRankPrizeTextMap[p.userId] ?: (rankPrizeInputs[rank] ?: "0")
                            } else {
                                "0"
                            }
                            val rankPrize = if (rank > 0) (rankPrizeText.toLongOrNull() ?: 0L).coerceAtLeast(0L) else 0L
                            val totalCredit = killMoney + rankPrize
                            val alreadyPaid = p.settled || p.paidAmount > 0L

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        totalCredit > 0L -> ArenaOrange.copy(alpha = 0.75f)
                                        alreadyPaid -> arenaColors.accentGreen.copy(alpha = 0.7f)
                                        else -> arenaColors.cardBorder
                                    },
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Slot #${p.slotNumber} · ${p.gamerTag}", style = MaterialTheme.typography.titleSmall)
                                            if (p.teamNames.size > 1) {
                                                Text(p.teamNames.joinToString(", "), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            if (alreadyPaid) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = arenaColors.accentGreenContainer,
                                                    modifier = Modifier.padding(top = 4.dp),
                                                ) {
                                                    Text(
                                                        text = "PAID ৳${p.paidAmount} (Kills ${p.paidKills}${if (p.paidRank > 0) ", #${p.paidRank}" else ""})",
                                                        color = arenaColors.accentGreen,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "৳$totalCredit",
                                            color = if (totalCredit > 0L) ArenaOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }

                                    // Kills stepper + direct typed Kills input
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "Kills (৳${tournament.perKill}/kill):",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Surface(
                                                onClick = { if (kills > 0L) updateKillsFor(p.userId, kills - 1L) },
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                modifier = Modifier.minimumInteractiveComponentSize().size(40.dp),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease kills", modifier = Modifier.size(16.dp))
                                                }
                                            }
                                            OutlinedTextField(
                                                value = killsTextMap[p.userId] ?: "0",
                                                onValueChange = { raw ->
                                                    val digits = raw.filter(Char::isDigit).take(3)
                                                    killsTextMap[p.userId] = digits
                                                    val parsed = (digits.toLongOrNull() ?: 0L).coerceIn(0L, 100L)
                                                    killMoneyTextMap[p.userId] = (parsed * tournament.perKill.coerceAtLeast(0L)).toString()
                                                },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                modifier = Modifier.width(68.dp).testTag("admin_kills_input_${p.userId}"),
                                            )
                                            Surface(
                                                onClick = { updateKillsFor(p.userId, kills + 1L) },
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                modifier = Modifier.minimumInteractiveComponentSize().size(40.dp),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Rounded.Add, contentDescription = "Increase kills", modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }

                                    // Rank selector including No Rank (Kill Only) + Booyah (#1)
                                    val rankOptions = if (isBr) (0..rankCount).toList() else listOf(0, 1)
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        rankOptions.forEach { r ->
                                            val picked = rank == r
                                            val chipLabel = when (r) {
                                                0 -> "No Rank (Kill Only)"
                                                1 -> if (isBr) "#1 Booyah" else "Winner (#1)"
                                                else -> "#$r"
                                            }
                                            Surface(
                                                onClick = {
                                                    if (r > 0) {
                                                        rankMap.entries.filter { it.value == r && it.key != p.userId }
                                                            .map { it.key }
                                                            .forEach { otherUid ->
                                                                rankMap[otherUid] = 0
                                                                playerRankPrizeTextMap[otherUid] = "0"
                                                            }
                                                        rankMap[p.userId] = r
                                                        playerRankPrizeTextMap[p.userId] = rankPrizeInputs[r] ?: "0"
                                                    } else {
                                                        rankMap[p.userId] = 0
                                                        playerRankPrizeTextMap[p.userId] = "0"
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (picked) ArenaOrange else MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(1.dp, if (picked) ArenaOrange else arenaColors.cardBorder),
                                                modifier = Modifier.minimumInteractiveComponentSize().height(40.dp),
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                                    Text(
                                                        text = chipLabel,
                                                        color = if (picked) Color.White else MaterialTheme.colorScheme.onSurface,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Direct editable Kill Money (৳) + Booyah/Rank Prize (৳)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        OutlinedTextField(
                                            value = killMoneyText,
                                            onValueChange = { raw -> killMoneyTextMap[p.userId] = raw.filter(Char::isDigit).take(6) },
                                            label = { Text("Kill Money (৳)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f).testTag("admin_kill_money_input_${p.userId}"),
                                        )
                                        OutlinedTextField(
                                            value = if (rank > 0) rankPrizeText else "0",
                                            onValueChange = { raw ->
                                                if (rank > 0) {
                                                    playerRankPrizeTextMap[p.userId] = raw.filter(Char::isDigit).take(6)
                                                }
                                            },
                                            enabled = rank > 0,
                                            label = {
                                                Text(
                                                    when {
                                                        rank == 1 && isBr -> "Booyah #1 (৳)"
                                                        rank > 0 -> "Rank #$rank (৳)"
                                                        else -> "Rank (Kill Only)"
                                                    }
                                                )
                                            },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f).testTag("admin_rank_prize_input_${p.userId}"),
                                        )
                                    }

                                    Text(
                                        text = "Kill ৳$killMoney + ${if (rank > 0) "${if (rank == 1 && isBr) "#1 Booyah" else "Rank #$rank"} ৳$rankPrize" else "Kill Only"} = Pay ৳$totalCredit",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (totalCredit > 0L) arenaColors.accentGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )

                                    // Individual Pay / Save Result button (also enabled for 0-kill / ৳0!)
                                    val canPayThisPlayer = !isBusy
                                    Button(
                                        onClick = {
                                            onPaySingle(p, kills, killMoney, rank, rankPrize) {
                                                killsTextMap[p.userId] = "0"
                                                killMoneyTextMap[p.userId] = "0"
                                                rankMap[p.userId] = 0
                                                playerRankPrizeTextMap[p.userId] = "0"
                                            }
                                        },
                                        enabled = canPayThisPlayer,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (totalCredit > 0L) Color(0xFF0FA958) else MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = if (totalCredit > 0L) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
                                        ),
                                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_pay_single_${p.userId}"),
                                    ) {
                                        Icon(
                                            imageVector = if (totalCredit > 0L) Icons.Rounded.Payments else Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = when {
                                                alreadyPaid && totalCredit > 0L -> "Add Bonus Pay ৳$totalCredit to ${p.gamerTag}"
                                                alreadyPaid -> "Update Result (৳0) · ${p.gamerTag}"
                                                totalCredit == 0L -> "Save 0-Kill Result (৳0) · ${p.gamerTag}"
                                                else -> "Pay ৳$totalCredit to ${p.gamerTag}"
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val unpaidParticipants = participants.filter { !it.settled && it.paidAmount == 0L }
                    val totalPendingPayout = unpaidParticipants.sumOf { p ->
                        val k = (killsTextMap[p.userId]?.toLongOrNull() ?: 0L).coerceIn(0L, 100L)
                        val kMoney = (killMoneyTextMap[p.userId]?.toLongOrNull()
                            ?: (k * tournament.perKill.coerceAtLeast(0L))).coerceAtLeast(0L)
                        val r = rankMap[p.userId] ?: 0
                        val rPrize = if (r > 0) ((playerRankPrizeTextMap[p.userId] ?: rankPrizeInputs[r])?.toLongOrNull() ?: 0L).coerceAtLeast(0L) else 0L
                        kMoney + rPrize
                    }
                    val anyAlreadyPaid = participants.any { it.settled || it.paidAmount > 0L }
                    val canSubmitBatch = !isBusy && unpaidParticipants.isNotEmpty()

                    HorizontalDivider(color = arenaColors.cardBorder)
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (canSubmitBatch || anyAlreadyPaid) arenaColors.accentGreenContainer else ArenaAmberPillBg,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = when {
                                    canSubmitBatch && totalPendingPayout > 0L -> "Unpaid Batch Ready: ৳$totalPendingPayout (${unpaidParticipants.size} players)"
                                    canSubmitBatch -> "${unpaidParticipants.size} players ready to save (including ৳0 / 0-kill)"
                                    anyAlreadyPaid -> "Settled ৳${participants.sumOf { it.paidAmount }} total. Tap Complete Match when done."
                                    else -> "Set kills/rank per player (0-kill allowed), then save."
                                },
                                color = if (canSubmitBatch || anyAlreadyPaid) arenaColors.accentGreen else ArenaAmberPillText,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (tournament.parsedStatus != TournamentStatus.COMPLETED) {
                                OutlinedButton(
                                    onClick = onMarkCompleted,
                                    enabled = !isBusy && anyAlreadyPaid,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("admin_complete_match_button"),
                                ) {
                                    Text("Complete Match", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = onDismiss,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) {
                                    Text("Close")
                                }
                            }
                            Button(
                                onClick = {
                                    val settlements = unpaidParticipants.map { p ->
                                        val k = (killsTextMap[p.userId]?.toLongOrNull() ?: 0L).coerceIn(0L, 100L)
                                        val kMoney = (killMoneyTextMap[p.userId]?.toLongOrNull()
                                            ?: (k * tournament.perKill.coerceAtLeast(0L))).coerceAtLeast(0L)
                                        val r = rankMap[p.userId] ?: 0
                                        val rPrize = if (r > 0) ((playerRankPrizeTextMap[p.userId] ?: rankPrizeInputs[r])?.toLongOrNull() ?: 0L).coerceAtLeast(0L) else 0L
                                        PlayerSettlementInput(
                                            userId = p.userId,
                                            gamerTag = p.gamerTag,
                                            kills = k,
                                            rankPosition = r,
                                            rankPrize = rPrize,
                                            killBonusOverride = kMoney,
                                        )
                                    }
                                    onSettle(settlements)
                                },
                                enabled = canSubmitBatch,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0FA958)),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Text(
                                    text = if (isBusy) "Settling..." else "Save All & Complete",
                                    maxLines = 1,
                                    style = MaterialTheme.typography.labelSmall,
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
private fun ModePresetsDialog(
    modePresets: Map<String, ModePrizePreset>,
    isBusy: Boolean,
    onSavePreset: (ModePrizePreset, () -> Unit) -> Unit,
    onDismiss: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var selectedModeId by remember { mutableStateOf("br_solo") }

    val activePreset = remember(selectedModeId, modePresets) {
        ArenaCatalog.resolvedPresetFor(selectedModeId, modePresets)
    }
    val isBr = ArenaCatalog.isBrMode(selectedModeId)
    val isEf = ArenaCatalog.isEFootballMode(selectedModeId)

    var entryFeeText by remember(selectedModeId, activePreset) { mutableStateOf(activePreset.entryFee.toString()) }
    var perKillText by remember(selectedModeId, activePreset) { mutableStateOf(activePreset.perKill.toString()) }
    var maxSlotsText by remember(selectedModeId, activePreset) { mutableStateOf(activePreset.maxSlots.toString()) }
    var mapName by remember(selectedModeId, activePreset) { mutableStateOf(activePreset.mapName) }
    var matchType by remember(selectedModeId, activePreset) { mutableStateOf(activePreset.matchType) }
    var rankCount by remember(selectedModeId, activePreset) {
        mutableIntStateOf(if (!isBr) 1 else if (activePreset.activeRankCount == 3) 3 else 5)
    }
    val rankPrizeInputs = remember(selectedModeId, activePreset) {
        mutableStateMapOf(
            1 to activePreset.rankPrizes.getOrElse(0) { 200L }.toString(),
            2 to activePreset.rankPrizes.getOrElse(1) { 120L }.toString(),
            3 to activePreset.rankPrizes.getOrElse(2) { 80L }.toString(),
            4 to activePreset.rankPrizes.getOrElse(3) { 60L }.toString(),
            5 to activePreset.rankPrizes.getOrElse(4) { 40L }.toString(),
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, arenaColors.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 700.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .imePadding(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Per-Mode Prize Presets", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Saved permanently per mode · Auto-fills when creating a match",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArenaCyan,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
                HorizontalDivider(color = arenaColors.cardBorder)

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Select Mode to Configure:", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ArenaCatalog.gameModes.forEach { m ->
                            val picked = selectedModeId == m.id
                            Surface(
                                onClick = { selectedModeId = m.id },
                                shape = RoundedCornerShape(10.dp),
                                color = if (picked) ArenaOrange else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (picked) ArenaOrange else arenaColors.cardBorder),
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Text(
                                    text = m.title,
                                    color = if (picked) Color.White else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = entryFeeText,
                            onValueChange = { entryFeeText = it.filter(Char::isDigit).take(6) },
                            label = { Text("Entry Fee (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = perKillText,
                            onValueChange = { perKillText = it.filter(Char::isDigit).take(6) },
                            label = { Text(if (isEf) "Per Goal (৳)" else "Per Kill (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = maxSlotsText,
                            onValueChange = { maxSlotsText = it.filter(Char::isDigit).take(3) },
                            label = { Text("Default Max Slots") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = matchType,
                            onValueChange = { matchType = it.take(16) },
                            label = { Text("Format (Solo/Duo/Squad)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    OutlinedTextField(
                        value = mapName,
                        onValueChange = { mapName = it.take(30) },
                        label = { Text(if (isEf) "Default Arena" else "Default Map") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (isBr) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("BR Rank Prize Positions:", style = MaterialTheme.typography.labelLarge, color = ArenaOrange)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(3 to "Top 3", 5 to "Top 5").forEach { (rc, lbl) ->
                                    val picked = rankCount == rc
                                    Surface(
                                        onClick = { rankCount = rc },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (picked) ArenaOrange else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.minimumInteractiveComponentSize().height(36.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                            Text(lbl, color = if (picked) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                        }
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            (1..3).forEach { r ->
                                OutlinedTextField(
                                    value = rankPrizeInputs[r] ?: "0",
                                    onValueChange = { v -> rankPrizeInputs[r] = v.filter(Char::isDigit).take(6) },
                                    label = { Text("#$r (৳)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        if (rankCount == 5) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                (4..5).forEach { r ->
                                    OutlinedTextField(
                                        value = rankPrizeInputs[r] ?: "0",
                                        onValueChange = { v -> rankPrizeInputs[r] = v.filter(Char::isDigit).take(6) },
                                        label = { Text("#$r (৳)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = rankPrizeInputs[1] ?: "100",
                            onValueChange = { v -> rankPrizeInputs[1] = v.filter(Char::isDigit).take(6) },
                            label = { Text("Winner (#1) Prize (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    val activeSum = (1..rankCount).sumOf { rankPrizeInputs[it]?.toLongOrNull() ?: 0L }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = arenaColors.accentGreenContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Total Rank Prize Pool: ৳$activeSum · Entry ৳${entryFeeText.toLongOrNull() ?: 0L} · Per Kill/Goal ৳${perKillText.toLongOrNull() ?: 0L}",
                            color = arenaColors.accentGreen,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        )
                    }
                }

                HorizontalDivider(color = arenaColors.cardBorder)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) { Text("Close") }
                    Button(
                        onClick = {
                            val activeCount = if (isBr) rankCount else 1
                            val cleanPrizes = (1..activeCount).map { rankPrizeInputs[it]?.toLongOrNull() ?: 0L }
                            val updated = ModePrizePreset(
                                id = selectedModeId,
                                modeId = selectedModeId,
                                entryFee = entryFeeText.toLongOrNull() ?: 0L,
                                perKill = perKillText.toLongOrNull() ?: 0L,
                                maxSlots = (maxSlotsText.toLongOrNull() ?: 48L).coerceIn(2L, 500L),
                                mapName = mapName.trim().ifBlank { "Bermuda" },
                                matchType = matchType.trim().ifBlank { "Solo" },
                                rankCount = activeCount,
                                rankPrizes = cleanPrizes,
                            )
                            onSavePreset(updated) { }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                        modifier = Modifier.weight(1.3f).height(48.dp).testTag("admin_save_mode_preset_button"),
                    ) { Text(if (isBusy) "Saving..." else "Save Preset Permanently") }
                }
            }
        }
    }
}

@Composable
private fun CreateTournamentDialog(
    modePresets: Map<String, ModePrizePreset>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String, Long, Long, Long, Long, String, String, Long, Int, List<Long>, Boolean) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var modeId by remember { mutableStateOf("br_solo") }
    val initialPreset = remember { ArenaCatalog.resolvedPresetFor("br_solo", modePresets) }

    var title by remember { mutableStateOf("${ArenaCatalog.modeById("br_solo").title} Match") }
    var startAtMillis by remember { mutableLongStateOf(((System.currentTimeMillis() + 30 * 60_000L) / 60_000L) * 60_000L) }
    var mapName by remember { mutableStateOf(initialPreset.mapName) }
    var matchType by remember { mutableStateOf(initialPreset.matchType) }
    var rankCount by remember { mutableIntStateOf(initialPreset.activeRankCount) }
    val rankPrizeInputs = remember {
        mutableStateMapOf(
            1 to initialPreset.rankPrizes.getOrElse(0) { 200L }.toString(),
            2 to initialPreset.rankPrizes.getOrElse(1) { 120L }.toString(),
            3 to initialPreset.rankPrizes.getOrElse(2) { 80L }.toString(),
            4 to initialPreset.rankPrizes.getOrElse(3) { 60L }.toString(),
            5 to initialPreset.rankPrizes.getOrElse(4) { 40L }.toString(),
        )
    }
    var totalPrize by remember { mutableStateOf(initialPreset.totalRankPool.toString()) }
    var perKill by remember { mutableStateOf(initialPreset.perKill.toString()) }
    var entryFee by remember { mutableStateOf(initialPreset.entryFee.toString()) }
    var maxSlots by remember { mutableStateOf(initialPreset.maxSlots.toString()) }
    var roomId by remember { mutableStateOf("") }
    var roomPass by remember { mutableStateOf("") }
    var saveAsPreset by remember { mutableStateOf(true) }

    fun applyPresetForMode(targetModeId: String) {
        val p = ArenaCatalog.resolvedPresetFor(targetModeId, modePresets)
        val br = ArenaCatalog.isBrMode(targetModeId)
        modeId = targetModeId
        mapName = p.mapName
        matchType = p.matchType
        rankCount = if (!br) 1 else if (p.activeRankCount == 3) 3 else 5
        (1..5).forEach { idx ->
            rankPrizeInputs[idx] = p.rankPrizes.getOrElse(idx - 1) { 0L }.toString()
        }
        totalPrize = p.totalRankPool.toString()
        perKill = p.perKill.toString()
        entryFee = p.entryFee.toString()
        maxSlots = p.maxSlots.toString()
        title = "${ArenaCatalog.modeById(targetModeId).title} Match"
    }

    fun syncTotalFromRanks() {
        val activeRanks = if (ArenaCatalog.isBrMode(modeId)) rankCount else 1
        val sum = (1..activeRanks).sumOf { rankPrizeInputs[it]?.toLongOrNull() ?: 0L }
        totalPrize = sum.toString()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, arenaColors.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 700.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .imePadding(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Publish New Tournament", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = if (modePresets.containsKey(modeId)) "Loaded saved preset for ${ArenaCatalog.modeById(modeId).title}" else "Default preset loaded · Editable",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArenaCyan,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
                HorizontalDivider(color = arenaColors.cardBorder)

                // Scrollable Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Game Mode:", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ArenaCatalog.gameModes.forEach { m ->
                            val active = modeId == m.id
                            Surface(
                                onClick = { applyPresetForMode(m.id) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) ArenaOrange else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (active) ArenaOrange else arenaColors.cardBorder),
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Text(m.title, color = if (active) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                            }
                        }
                    }

                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Match Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    ScheduleDateTimeEditor(
                        startAtMillis = startAtMillis,
                        onStartAtChange = { startAtMillis = it },
                    )

                    val isEf = ArenaCatalog.isEFootballMode(modeId)
                    val isBr = ArenaCatalog.isBrMode(modeId)
                    val mapOptions = if (isEf) {
                        listOf("eFootball Arena", "Online Friend Match", "Dream Team Stadium")
                    } else {
                        listOf("Bermuda", "Purgatory", "Kalahari", "Nexterra", "Iron Cage")
                    }
                    val typeOptions = if (isEf) listOf("1v1", "2v2") else listOf("Solo", "Duo", "Squad")

                    Text(if (isEf) "Arena & Format:" else "Map & Type:", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        mapOptions.forEach { map ->
                            val active = mapName == map
                            Surface(
                                onClick = { mapName = map },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) ArenaOrange else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Text(map, color = if (active) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        typeOptions.forEach { tp ->
                            val active = matchType == tp
                            Surface(
                                onClick = {
                                    matchType = tp
                                    maxSlots = ArenaCatalog.defaultMaxSlotsFor(modeId, tp).toString()
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) ArenaOrange else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(tp, color = if (active) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = entryFee, onValueChange = { entryFee = it.filter(Char::isDigit).take(6) }, label = { Text("Entry ৳") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = perKill, onValueChange = { perKill = it.filter(Char::isDigit).take(6) }, label = { Text(if (isEf) "Per Goal ৳" else "Per Kill ৳") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = totalPrize, onValueChange = { totalPrize = it.filter(Char::isDigit).take(6) }, label = { Text("Total Prize ৳") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = maxSlots, onValueChange = { maxSlots = it.filter(Char::isDigit).take(3) }, label = { Text("Max Slots") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }

                    if (isBr) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("BR Rank Prizes (৳)", style = MaterialTheme.typography.labelMedium, color = ArenaOrange)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(3 to "Top 3", 5 to "Top 5").forEach { (rc, lbl) ->
                                    val picked = rankCount == rc
                                    Surface(
                                        onClick = {
                                            rankCount = rc
                                            syncTotalFromRanks()
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (picked) ArenaOrange else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.minimumInteractiveComponentSize().height(36.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                            Text(lbl, color = if (picked) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                        }
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            (1..3).forEach { r ->
                                OutlinedTextField(
                                    value = rankPrizeInputs[r] ?: "0",
                                    onValueChange = { v ->
                                        rankPrizeInputs[r] = v.filter(Char::isDigit).take(6)
                                        syncTotalFromRanks()
                                    },
                                    label = { Text("#$r ৳") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        if (rankCount == 5) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                (4..5).forEach { r ->
                                    OutlinedTextField(
                                        value = rankPrizeInputs[r] ?: "0",
                                        onValueChange = { v ->
                                            rankPrizeInputs[r] = v.filter(Char::isDigit).take(6)
                                            syncTotalFromRanks()
                                        },
                                        label = { Text("#$r ৳") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = rankPrizeInputs[1] ?: totalPrize,
                            onValueChange = { v ->
                                val clean = v.filter(Char::isDigit).take(6)
                                rankPrizeInputs[1] = clean
                                totalPrize = clean
                            },
                            label = { Text("Winner (#1) Prize ৳") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = roomId, onValueChange = { roomId = it }, label = { Text("Room ID (Optional)") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = roomPass, onValueChange = { roomPass = it }, label = { Text("Pass (Optional)") }, singleLine = true, modifier = Modifier.weight(1f))
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, arenaColors.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Save as permanent preset for this mode", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = "Auto-fills these prizes & entry fee next time you publish ${ArenaCatalog.modeById(modeId).title}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(checked = saveAsPreset, onCheckedChange = { saveAsPreset = it })
                        }
                    }
                }

                // Pinned Action Footer (never hidden behind scroll/keyboard)
                HorizontalDivider(color = arenaColors.cardBorder)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) { Text("Cancel") }
                    Button(
                        onClick = {
                            val activeRanks = if (ArenaCatalog.isBrMode(modeId)) rankCount else 1
                            val cleanRankPrizes = (1..activeRanks).map { rankPrizeInputs[it]?.toLongOrNull() ?: 0L }
                            onSubmit(
                                modeId,
                                title.trim().ifBlank { "${ArenaCatalog.modeById(modeId).title} Match" },
                                formatStartLabel(startAtMillis),
                                mapName,
                                matchType,
                                totalPrize.toLongOrNull() ?: cleanRankPrizes.sum(),
                                perKill.toLongOrNull() ?: 0L,
                                entryFee.toLongOrNull() ?: 0L,
                                (maxSlots.toLongOrNull() ?: 48L).coerceIn(2L, 500L),
                                roomId,
                                roomPass,
                                startAtMillis,
                                activeRanks,
                                cleanRankPrizes,
                                saveAsPreset,
                            )
                        },
                        enabled = !isBusy && title.trim().isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("admin_publish_match_confirm"),
                    ) { Text(if (isBusy) "Publishing..." else "Publish Match") }
                }
            }
        }
    }
}

@Composable
private fun AdminPlayersTab(
    allUsers: List<UserProfile>,
    isPrimaryAdmin: Boolean,
    moderators: List<ModeratorAccess>,
    isBusy: Boolean,
    onCopyToast: (String) -> Unit,
    onAdjustUserBalance: (UserProfile, String, Long, String, () -> Unit) -> Unit,
    onUpdatePlayerDetails: (UserProfile, String, String, String, String, () -> Unit) -> Unit,
    onSetUserBan: (UserProfile, Boolean, String, () -> Unit) -> Unit,
    onAddModerator: (UserProfile, () -> Unit) -> Unit,
    onRemoveModerator: (String, String, () -> Unit) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var query by remember { mutableStateOf("") }
    var selectedPlayer by remember { mutableStateOf<UserProfile?>(null) }
    var showModeratorsDialog by remember { mutableStateOf(false) }

    val activeModIds = remember(moderators) {
        moderators.filter { it.active }.map { it.userId }.toSet()
    }

    val filtered = remember(allUsers, query) {
        if (query.isBlank()) allUsers
        else allUsers.filter {
            it.gamerTag.contains(query, true) ||
                it.displayName.contains(query, true) ||
                it.playerUid.contains(query, true) ||
                it.email.contains(query, true) ||
                it.freeFireUid.contains(query, true)
        }
    }

    // Keep selected dialog user synced with live snapshot updates
    val liveSelected = remember(selectedPlayer, allUsers) {
        selectedPlayer?.let { sel -> allUsers.firstOrNull { it.userId == sel.userId } ?: sel }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (isPrimaryAdmin) {
            Surface(
                onClick = { showModeratorsDialog = true },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, ArenaCyan.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("admin_manage_moderators_card"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ArenaCyan.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = ArenaCyan, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Moderators (${activeModIds.size}/3)", style = MaterialTheme.typography.titleSmall, color = ArenaCyan)
                        Text(
                            text = if (activeModIds.isEmpty()) "Add up to 3 moderators to manage matches & payments" else "Active: ${moderators.filter { it.active }.joinToString(", ") { it.gamerTag }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = ArenaCyan.copy(alpha = 0.18f)) {
                        Text(
                            text = "Manage",
                            color = ArenaCyan,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search players by Game ID Name or email...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Tap any player card to view account details, add/adjust money, or ban/unban",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(8.dp))
        if (filtered.isEmpty()) {
            Box(modifier = Modifier.padding(16.dp)) {
                EmptyStateCard(
                    icon = Icons.Rounded.Groups,
                    title = "No Players Found",
                    subtitle = "Players who sign in with Google automatically appear in this live roster.",
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(filtered, key = { it.userId }) { u ->
                    val isOwnerUser = u.email.equals(ADMIN_EMAIL, ignoreCase = true)
                    val isModUser = u.userId in activeModIds
                    Surface(
                        onClick = { selectedPlayer = u },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            when {
                                u.banned -> arenaColors.accentRed.copy(alpha = 0.7f)
                                isModUser -> ArenaCyan.copy(alpha = 0.65f)
                                else -> arenaColors.cardBorder
                            },
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("admin_player_card_${u.userId}"),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (u.banned) arenaColors.accentRedContainer else arenaColors.accentOrangeSoft),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (u.banned) Icons.Rounded.Lock else Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = if (u.banned) arenaColors.accentRed else ArenaOrange,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(u.gamerTag.ifBlank { u.displayName }, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                        if (isOwnerUser) {
                                            Surface(shape = RoundedCornerShape(6.dp), color = arenaColors.accentOrangeSoft) {
                                                Text("OWNER", color = ArenaOrange, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                            }
                                        } else if (isModUser) {
                                            Surface(shape = RoundedCornerShape(6.dp), color = ArenaCyan.copy(alpha = 0.16f)) {
                                                Text("MOD", color = ArenaCyan, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                            }
                                        }
                                        if (u.banned) {
                                            Surface(shape = RoundedCornerShape(6.dp), color = arenaColors.accentRedContainer) {
                                                Text(
                                                    text = "BANNED",
                                                    color = arenaColors.accentRed,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = u.email.ifBlank { "Verified Player" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Bal: ৳${u.balance}", color = ArenaOrange, style = MaterialTheme.typography.labelLarge)
                                    Text("Win: ৳${u.winningBalance}", color = arenaColors.accentGreen, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${u.matchesPlayed}M / ${u.matchesWon}W · Win ৳${u.totalEarnings}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Surface(shape = RoundedCornerShape(8.dp), color = arenaColors.accentGreenContainer) {
                                    Text(
                                        text = "Manage Wallet / Ban →",
                                        color = arenaColors.accentGreen,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showModeratorsDialog && isPrimaryAdmin) {
        ManageModeratorsDialog(
            allUsers = allUsers,
            moderators = moderators,
            isBusy = isBusy,
            onAddModerator = onAddModerator,
            onRemoveModerator = onRemoveModerator,
            onDismiss = { showModeratorsDialog = false },
        )
    }

    liveSelected?.let { target ->
        val isTargetMod = target.userId in activeModIds
        val isTargetOwner = target.email.equals(ADMIN_EMAIL, ignoreCase = true)
        AdminPlayerDetailDialog(
            player = target,
            isPrimaryAdmin = isPrimaryAdmin,
            isTargetOwner = isTargetOwner,
            isTargetModerator = isTargetMod,
            activeModeratorCount = activeModIds.size,
            isBusy = isBusy,
            onCopyToast = onCopyToast,
            onDismiss = { selectedPlayer = null },
            onAdjustBalance = { bucket, delta, note ->
                onAdjustUserBalance(target, bucket, delta, note) {}
            },
            onSaveDetails = { name, tag, ffUid ->
                onUpdatePlayerDetails(target, name, tag, ffUid, target.phone) {}
            },
            onToggleBan = { banFlag, reason ->
                onSetUserBan(target, banFlag, reason) {}
            },
            onToggleModerator = {
                if (isTargetMod) onRemoveModerator(target.userId, target.gamerTag.ifBlank { target.displayName }) {}
                else onAddModerator(target) {}
            },
        )
    }
}

@Composable
private fun ManageModeratorsDialog(
    allUsers: List<UserProfile>,
    moderators: List<ModeratorAccess>,
    isBusy: Boolean,
    onAddModerator: (UserProfile, () -> Unit) -> Unit,
    onRemoveModerator: (String, String, () -> Unit) -> Unit,
    onDismiss: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var search by remember { mutableStateOf("") }
    val activeMods = remember(moderators) { moderators.filter { it.active } }
    val modIds = remember(activeMods) { activeMods.map { it.userId }.toSet() }
    val candidateUsers = remember(allUsers, modIds, search) {
        allUsers.filter { u ->
            !u.email.equals(ADMIN_EMAIL, ignoreCase = true) &&
                u.userId !in modIds &&
                (search.isBlank() ||
                    u.gamerTag.contains(search, true) ||
                    u.email.contains(search, true) ||
                    u.playerUid.contains(search, true))
        }.take(25)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .imePadding(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Moderators (${activeMods.size}/3)", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Moderators can add matches, room pass, approve deposits/withdraws & pay winners.",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArenaCyan,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
                HorizontalDivider(color = arenaColors.cardBorder)

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Current Moderators", style = MaterialTheme.typography.labelLarge, color = ArenaCyan)
                    if (activeMods.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, arenaColors.cardBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "No moderators appointed yet. Select up to 3 players below.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    } else {
                        activeMods.forEach { mod ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ArenaCyan.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(mod.gamerTag.ifBlank { "Moderator" }, style = MaterialTheme.typography.titleSmall)
                                        Text(mod.email, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    OutlinedButton(
                                        onClick = { onRemoveModerator(mod.userId, mod.gamerTag) {} },
                                        enabled = !isBusy,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, arenaColors.accentRed.copy(alpha = 0.6f)),
                                        modifier = Modifier.height(48.dp),
                                    ) {
                                        Text("Remove", color = arenaColors.accentRed, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = arenaColors.cardBorder)
                    Text("Appoint Moderator (Max 3)", style = MaterialTheme.typography.labelLarge)
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search user by name or Gmail...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (activeMods.size >= 3) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ArenaAmberPillBg,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Maximum 3 moderators active. Remove one above to add a new moderator.",
                                color = ArenaAmberPillText,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                    candidateUsers.forEach { u ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, arenaColors.cardBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(u.gamerTag.ifBlank { u.displayName }, style = MaterialTheme.typography.titleSmall)
                                    Text(u.email.ifBlank { u.playerUid }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Button(
                                    onClick = { onAddModerator(u) {} },
                                    enabled = !isBusy && activeMods.size < 3,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ArenaCyan),
                                    modifier = Modifier.height(48.dp),
                                ) {
                                    Text("Make Mod", color = Color(0xFF061224), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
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
private fun AdminPlayerDetailDialog(
    player: UserProfile,
    isPrimaryAdmin: Boolean,
    isTargetOwner: Boolean,
    isTargetModerator: Boolean,
    activeModeratorCount: Int,
    isBusy: Boolean,
    onCopyToast: (String) -> Unit,
    onDismiss: () -> Unit,
    onAdjustBalance: (String, Long, String) -> Unit,
    onSaveDetails: (String, String, String) -> Unit,
    onToggleBan: (Boolean, String) -> Unit,
    onToggleModerator: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val clipboard = LocalClipboardManager.current
    var walletBucket by remember { mutableStateOf("balance") } // "balance" or "winningBalance"
    var amountText by remember { mutableStateOf("100") }
    var noteText by remember { mutableStateOf("") }
    var editingInfo by remember { mutableStateOf(false) }
    var editTag by remember(player) { mutableStateOf(player.gamerTag.ifBlank { player.displayName }) }
    var banReasonInput by remember(player) { mutableStateOf(player.banReason) }
    val ownerLockedForMod = isTargetOwner && !isPrimaryAdmin

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, arenaColors.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .imePadding(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(player.gamerTag.ifBlank { player.displayName }, style = MaterialTheme.typography.titleLarge)
                        Text(player.email.ifBlank { "Battle Arena Player" }, style = MaterialTheme.typography.labelSmall, color = ArenaOrange)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
                HorizontalDivider(color = arenaColors.cardBorder)

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Full Account Details Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, arenaColors.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            DetailRow("Game ID Name", player.gamerTag.ifBlank { player.displayName })
                            DetailRow("Player UID", player.playerUid)
                            DetailRow("Email", player.email.ifBlank { "Google Account (${player.userId.take(8)}…)" })
                            DetailRow("Invite Code", player.referralCode)
                            DetailRow("Matches / Wins", "${player.matchesPlayed} played · ${player.matchesWon} won (${player.winRatePercent}%)")
                            DetailRow("Total Earnings", "৳${player.totalEarnings}")
                            DetailRow("Account Status", if (player.banned) "BANNED" else if (isTargetOwner) "OWNER" else if (isTargetModerator) "MODERATOR" else "ACTIVE")
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Deposit: ৳${player.balance}  |  Winning: ৳${player.winningBalance}", color = arenaColors.accentGreen, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                IconButton(onClick = {
                                    clipboard.setText(AnnotatedString(player.userId))
                                    onCopyToast("User ID copied!")
                                }) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy User ID", tint = ArenaOrange, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    if (isPrimaryAdmin && !isTargetOwner) {
                        Button(
                            onClick = onToggleModerator,
                            enabled = !isBusy && (isTargetModerator || activeModeratorCount < 3),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isTargetModerator) Color(0xFFDC2626) else ArenaCyan,
                            ),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = if (isTargetModerator) Color.White else Color(0xFF061224), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isTargetModerator) "Remove Moderator Access" else "Appoint as Moderator ($activeModeratorCount/3)",
                                color = if (isTargetModerator) Color.White else Color(0xFF061224),
                            )
                        }
                    }

                    if (ownerLockedForMod) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ArenaAmberPillBg,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Primary Owner account is protected from Moderator changes.",
                                color = ArenaAmberPillText,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    } else {
                        // Ban / Unban Account Card
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (player.banned) arenaColors.accentRedContainer else MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, if (player.banned) arenaColors.accentRed else arenaColors.cardBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = arenaColors.accentRed, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (player.banned) "Player Account is BANNED" else "Account Moderation (Ban / Unban)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (player.banned) arenaColors.accentRed else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                if (!player.banned) {
                                    OutlinedTextField(
                                        value = banReasonInput,
                                        onValueChange = { banReasonInput = it.take(160) },
                                        label = { Text("Ban Reason (e.g. Hack / Team-up)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                } else if (player.banReason.isNotBlank()) {
                                    Text("Reason: ${player.banReason}", style = MaterialTheme.typography.bodySmall, color = arenaColors.accentRed)
                                }
                                Button(
                                    onClick = {
                                        onToggleBan(!player.banned, banReasonInput.ifBlank { "Rule violation" })
                                    },
                                    enabled = !isBusy,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (player.banned) Color(0xFF0FA958) else Color(0xFFDC2626),
                                    ),
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                ) {
                                    Text(if (player.banned) "Unban Player Account" else "Ban Player Account")
                                }
                            }
                        }

                        // Direct Add / Adjust Money Section
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, ArenaOrange.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = ArenaOrange, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Add / Adjust Wallet Money", style = MaterialTheme.typography.titleSmall, color = ArenaOrange)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("balance" to "Deposit Bal", "winningBalance" to "Winning Bal").forEach { (key, label) ->
                                        val active = walletBucket == key
                                        Surface(
                                            onClick = { walletBucket = key },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (active) ArenaOrange else MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, if (active) ArenaOrange else arenaColors.cardBorder),
                                            modifier = Modifier.weight(1f).height(48.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(label, color = if (active) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(50L, 100L, 500L, 1000L).forEach { preset ->
                                        OutlinedButton(
                                            onClick = { amountText = preset.toString() },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 4.dp),
                                            modifier = Modifier.weight(1f).height(48.dp),
                                        ) { Text("+৳$preset", style = MaterialTheme.typography.labelSmall) }
                                    }
                                }
                                OutlinedTextField(
                                    value = amountText,
                                    onValueChange = { amountText = it.filter(Char::isDigit).take(6) },
                                    label = { Text("Amount (৳)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_user_amount_input"),
                                )
                                OutlinedTextField(
                                    value = noteText,
                                    onValueChange = { noteText = it.take(100) },
                                    label = { Text("Note (optional, e.g. bKash verified)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                val parsedAmt = amountText.toLongOrNull() ?: 0L
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { if (parsedAmt > 0L) onAdjustBalance(walletBucket, parsedAmt, noteText) },
                                        enabled = !isBusy && parsedAmt > 0L,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0FA958)),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("admin_add_money_confirm"),
                                    ) {
                                        Text("+ Add ৳$parsedAmt")
                                    }
                                    OutlinedButton(
                                        onClick = { if (parsedAmt > 0L) onAdjustBalance(walletBucket, -parsedAmt, noteText) },
                                        enabled = !isBusy && parsedAmt > 0L,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(48.dp),
                                    ) {
                                        Text("- Deduct", color = arenaColors.accentRed)
                                    }
                                }
                            }
                        }

                        // Toggleable Edit Player Details (Game ID Name)
                        OutlinedButton(
                            onClick = { editingInfo = !editingInfo },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (editingInfo) "Hide Edit Details" else "Edit Game ID Name")
                        }

                        if (editingInfo) {
                            OutlinedTextField(value = editTag, onValueChange = { editTag = it.take(30) }, label = { Text("Game ID Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    val clean = editTag.trim()
                                    onSaveDetails(clean, clean, "")
                                },
                                enabled = !isBusy && editTag.trim().isNotEmpty(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                            ) {
                                Text("Save Game ID Name")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AdminPaymentsTab(
    paymentConfig: PaymentConfig,
    incomingPayments: List<IncomingPayment>,
    isBusy: Boolean,
    onAddIncomingPayment: (String, String, Long, () -> Unit) -> Unit,
    onBroadcastNotification: (String, String, String, String, () -> Unit) -> Unit,
    onSave: (String, Boolean, String, String, Boolean, String, String, Boolean, String, String, Boolean, Long, Long, String, String, String, String, String, Boolean, Boolean, Boolean) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var bkashNum by remember { mutableStateOf(paymentConfig.bkashNumber) }
    var bkashOn by remember { mutableStateOf(paymentConfig.bkashEnabled) }
    var bkashType by remember { mutableStateOf(paymentConfig.bkashType) }
    var nagadNum by remember { mutableStateOf(paymentConfig.nagadNumber) }
    var nagadOn by remember { mutableStateOf(paymentConfig.nagadEnabled) }
    var nagadType by remember { mutableStateOf(paymentConfig.nagadType) }
    var rocketNum by remember { mutableStateOf(paymentConfig.rocketNumber) }
    var rocketOn by remember { mutableStateOf(paymentConfig.rocketEnabled) }
    var rocketType by remember { mutableStateOf(paymentConfig.rocketType) }
    var announcement by remember { mutableStateOf(paymentConfig.announcement) }
    var autoDepositOn by remember { mutableStateOf(paymentConfig.autoDepositEnabled) }
    var autoLimitText by remember { mutableStateOf(paymentConfig.autoDepositMaxLimit.toString()) }
    var withdrawMaxLimitText by remember { mutableStateOf(paymentConfig.withdrawMaxLimit.toString()) }
    var telegramUrl by remember { mutableStateOf(paymentConfig.telegramSupportUrl) }
    var depositGuideVideoUrl by remember { mutableStateOf(paymentConfig.depositGuideVideoUrl) }
    var matchGuideVideoUrl by remember { mutableStateOf(paymentConfig.matchGuideVideoUrl) }
    var gatewayMode by remember { mutableStateOf(paymentConfig.parsedGatewayMode) }
    var webhookEndpointUrl by remember { mutableStateOf(paymentConfig.webhookEndpointUrl) }
    var bkashAutoOn by remember { mutableStateOf(paymentConfig.bkashAutoEnabled) }
    var nagadAutoOn by remember { mutableStateOf(paymentConfig.nagadAutoEnabled) }
    var rocketAutoOn by remember { mutableStateOf(paymentConfig.rocketAutoEnabled) }

    // Incoming TrxID logger state
    var logProvider by remember { mutableStateOf("bKash") }
    var logTrxId by remember { mutableStateOf("") }
    var logAmountText by remember { mutableStateOf("") }

    // Push Notification Broadcast state
    var notifType by remember { mutableStateOf("ANNOUNCEMENT") }
    var notifTitle by remember { mutableStateOf("") }
    var notifMessage by remember { mutableStateOf("") }
    var notifMatchCode by remember { mutableStateOf("") }

    LaunchedEffect(paymentConfig) {
        bkashNum = paymentConfig.bkashNumber
        bkashOn = paymentConfig.bkashEnabled
        bkashType = paymentConfig.bkashType
        nagadNum = paymentConfig.nagadNumber
        nagadOn = paymentConfig.nagadEnabled
        nagadType = paymentConfig.nagadType
        rocketNum = paymentConfig.rocketNumber
        rocketOn = paymentConfig.rocketEnabled
        rocketType = paymentConfig.rocketType
        announcement = paymentConfig.announcement
        autoDepositOn = paymentConfig.autoDepositEnabled
        autoLimitText = paymentConfig.autoDepositMaxLimit.toString()
        withdrawMaxLimitText = paymentConfig.withdrawMaxLimit.toString()
        telegramUrl = paymentConfig.telegramSupportUrl
        depositGuideVideoUrl = paymentConfig.depositGuideVideoUrl
        matchGuideVideoUrl = paymentConfig.matchGuideVideoUrl
        gatewayMode = paymentConfig.parsedGatewayMode
        webhookEndpointUrl = paymentConfig.webhookEndpointUrl
        bkashAutoOn = paymentConfig.bkashAutoEnabled
        nagadAutoOn = paymentConfig.nagadAutoEnabled
        rocketAutoOn = paymentConfig.rocketAutoEnabled
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (bkashNum.isBlank() && nagadNum.isBlank() && rocketNum.isBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ArenaAmberPillBg,
                border = BorderStroke(1.dp, ArenaAmberPillText.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = ArenaAmberPillText, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "No payment numbers configured yet. Enter at least one bKash, Nagad, or Rocket number and tap Save Live Configuration so players can deposit.",
                        color = ArenaAmberPillText,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        // Log Verified Incoming TrxID Card (for TrxID-Only Instant Verification)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, arenaColors.accentGreen.copy(alpha = 0.65f)),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(arenaColors.accentGreenContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = arenaColors.accentGreen, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Admin Incoming TrxID Audit Log", style = MaterialTheme.typography.titleSmall, color = arenaColors.accentGreen)
                        Text(
                            text = "Private Admin/Moderator log for received bKash/Nagad/Rocket TrxIDs (never auto-credits players).",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("bKash", "Nagad", "Rocket").forEach { prov ->
                        val picked = logProvider == prov
                        Surface(
                            onClick = { logProvider = prov },
                            shape = RoundedCornerShape(8.dp),
                            color = if (picked) arenaColors.accentGreen else MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, if (picked) arenaColors.accentGreen else arenaColors.cardBorder),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(prov, color = if (picked) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = logTrxId,
                        onValueChange = { raw -> logTrxId = raw.uppercase().replace(Regex("[^A-Z0-9_-]"), "").take(24) },
                        label = { Text("TrxID") },
                        placeholder = { Text("e.g. BKD8A2X9") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f).testTag("admin_incoming_trx_input"),
                    )
                    OutlinedTextField(
                        value = logAmountText,
                        onValueChange = { logAmountText = it.filter(Char::isDigit).take(6) },
                        label = { Text("Amount (৳)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("admin_incoming_amount_input"),
                    )
                }
                val parsedIncomingAmt = logAmountText.toLongOrNull() ?: 0L
                Button(
                    onClick = {
                        onAddIncomingPayment(logTrxId, logProvider, parsedIncomingAmt) {
                            logTrxId = ""
                            logAmountText = ""
                        }
                    },
                    enabled = !isBusy && logTrxId.trim().length in 6..24 && parsedIncomingAmt in 50L..50000L,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0FA958)),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_incoming_button"),
                ) {
                    Text(if (isBusy) "Logging..." else "Log Incoming Payment (৳$parsedIncomingAmt)")
                }

                if (incomingPayments.isNotEmpty()) {
                    HorizontalDivider(color = arenaColors.cardBorder)
                    Text("Recent Logged Incoming Payments", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    incomingPayments.take(6).forEach { ip ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.background)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${ip.provider} · ${ip.trxId}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    text = if (ip.claimed) "CLAIMED by ${ip.claimedBy.take(8)}…" else "READY FOR CLAIM",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = if (ip.claimed) MaterialTheme.colorScheme.onSurfaceVariant else arenaColors.accentGreen,
                                )
                            }
                            Text("৳${ip.amount}", style = MaterialTheme.typography.titleSmall, color = ArenaOrange, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Push Notification / Broadcast Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, ArenaCyan.copy(alpha = 0.65f)),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = ArenaCyan, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Send Push Notification to All Players", style = MaterialTheme.typography.titleSmall, color = ArenaCyan)
                }
                Text(
                    text = "Room ID & Password alerts auto-send ONLY to joined players when saved in Matches tab.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("ANNOUNCEMENT" to "Notice", "BONUS" to "Bonus / Event").forEach { (key, label) ->
                        val picked = notifType == key
                        Surface(
                            onClick = { notifType = key },
                            shape = RoundedCornerShape(8.dp),
                            color = if (picked) ArenaCyan else MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, if (picked) ArenaCyan else arenaColors.cardBorder),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(label, color = if (picked) Color(0xFF050C1D) else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = notifTitle,
                    onValueChange = { notifTitle = it.take(80) },
                    label = { Text("Notification Title") },
                    placeholder = { Text("e.g. Room ID Published for Match #53281!") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_notif_title_input"),
                )
                OutlinedTextField(
                    value = notifMessage,
                    onValueChange = { notifMessage = it.take(240) },
                    label = { Text("Message") },
                    placeholder = { Text("Enter message players will receive in Alerts & Android notifications") },
                    modifier = Modifier.fillMaxWidth().testTag("admin_notif_message_input"),
                )
                OutlinedTextField(
                    value = notifMatchCode,
                    onValueChange = { notifMatchCode = it.take(20) },
                    label = { Text("Match Code (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        onBroadcastNotification(notifTitle, notifMessage, notifType, notifMatchCode) {
                            notifTitle = ""
                            notifMessage = ""
                            notifMatchCode = ""
                        }
                    },
                    enabled = !isBusy && notifTitle.trim().isNotEmpty() && notifMessage.trim().isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_send_notif_button"),
                ) {
                    Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isBusy) "Sending..." else "Broadcast Notification")
                }
            }
        }

        // Zero-Trust Manual Deposit Guard Banner + Future-Ready Auto-Pay Gateway Engine
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, ArenaCyan.copy(alpha = 0.55f)),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ArenaCyan.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = ArenaCyan, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Payment Gateway & Auto-Pay Engine",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = ArenaCyan,
                        )
                        Text(
                            text = "একবারে ব্যবহারযোগ্য TrxID লক চালু · ভবিষ্যতে সার্ভার ওয়েবহুক দিয়ে দারাজ-স্টাইল অটো-পে",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    PaymentVerificationMode.entries.forEach { mode ->
                        val picked = gatewayMode == mode
                        Surface(
                            onClick = { gatewayMode = mode },
                            shape = RoundedCornerShape(10.dp),
                            color = if (picked) ArenaCyan else MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, if (picked) ArenaCyan else arenaColors.cardBorder),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Text(
                                    text = mode.badge,
                                    color = if (picked) Color(0xFF041028) else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
                Text(
                    text = "বর্তমান মোড: ${gatewayMode.labelBn}. সিকিউরিটি নীতি: কোনো ক্লায়েন্ট কখনো নিজে টাকা যোগ করতে পারবে না। ওয়েবহুক API মোড চালু করলেও কেবল ভেরিফাইড সার্ভার/Cloud Function ব্যালেন্স অ্যাড করবে।",
                    style = MaterialTheme.typography.labelSmall,
                    color = arenaColors.accentGreen,
                )
                HorizontalDivider(color = arenaColors.cardBorder)
                Text("চ্যানেলভিত্তিক অটো-পে প্রস্তুতি (ভবিষ্যৎ)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("bKash Auto-Pay", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = bkashAutoOn, onCheckedChange = { bkashAutoOn = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Nagad Auto-Pay", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = nagadAutoOn, onCheckedChange = { nagadAutoOn = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Rocket Auto-Pay", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = rocketAutoOn, onCheckedChange = { rocketAutoOn = it })
                }
                val isWebhookValid = webhookEndpointUrl.isBlank() || RemoteWebhookPaymentVerifier.isSafeHttpsEndpoint(webhookEndpointUrl)
                OutlinedTextField(
                    value = webhookEndpointUrl,
                    onValueChange = { webhookEndpointUrl = it.take(240) },
                    label = { Text("HTTPS Webhook Endpoint URL (Optional)") },
                    placeholder = { Text("https://api.yourserver.com/pay/verify") },
                    isError = !isWebhookValid,
                    supportingText = {
                        Text(
                            text = if (isWebhookValid) "API Secret Key কখনো APK-তে রাখবেন না; কেবল আপনার ব্যাকএন্ড সার্ভারে রাখুন।"
                            else "নিরাপদ https:// URL দিন",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_webhook_url_input"),
                )
            }
        }

        AdminChannelConfigCard(PaymentChannel.BKASH, "bKash", bkashNum, bkashOn, bkashType, { bkashNum = it }, { bkashOn = it }, { bkashType = it })
        AdminChannelConfigCard(PaymentChannel.NAGAD, "Nagad", nagadNum, nagadOn, nagadType, { nagadNum = it }, { nagadOn = it }, { nagadType = it })
        AdminChannelConfigCard(PaymentChannel.ROCKET, "Rocket", rocketNum, rocketOn, rocketType, { rocketNum = it }, { rocketOn = it }, { rocketType = it })

        // Withdraw Limit Configuration Card (Min ৳100, Max ৳2000 or Unlimited)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, arenaColors.cardBorder),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Winning Withdraw Max Limit", style = MaterialTheme.typography.titleSmall, color = ArenaOrange)
                Text(
                    text = "Minimum withdraw is ৳100. Set maximum limit (default ৳2,000) or 0 for Unlimited.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    val is2k = withdrawMaxLimitText.trim() == "2000"
                    val isUnlim = withdrawMaxLimitText.trim() == "0"
                    Surface(
                        onClick = { withdrawMaxLimitText = "2000" },
                        shape = RoundedCornerShape(10.dp),
                        color = if (is2k) ArenaOrange else MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, if (is2k) ArenaOrange else arenaColors.cardBorder),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("৳2,000 Max", color = if (is2k) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                    Surface(
                        onClick = { withdrawMaxLimitText = "0" },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isUnlim) arenaColors.accentGreen else MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, if (isUnlim) arenaColors.accentGreen else arenaColors.cardBorder),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Unlimited (0)", color = if (isUnlim) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
                OutlinedTextField(
                    value = withdrawMaxLimitText,
                    onValueChange = { withdrawMaxLimitText = it.filter(Char::isDigit).take(6) },
                    label = { Text("Max Withdraw Limit (৳ · 0 = Unlimited)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_withdraw_limit_input"),
                )
            }
        }

        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, arenaColors.cardBorder)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Announcement, Telegram & Guide Video Links", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = announcement,
                    onValueChange = { announcement = it.take(200) },
                    label = { Text("Home Announcement Banner") },
                    placeholder = { Text("Optional live notice shown to all players") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = telegramUrl,
                    onValueChange = { telegramUrl = it.take(160) },
                    label = { Text("Telegram Customer Support URL") },
                    placeholder = { Text("https://t.me/your_support_handle") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_telegram_url_input"),
                )
                OutlinedTextField(
                    value = depositGuideVideoUrl,
                    onValueChange = { depositGuideVideoUrl = it.take(240) },
                    label = { Text("Deposit/Withdraw Guide YouTube URL (Optional)") },
                    placeholder = { Text("https://youtube.com/watch?v=...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_deposit_video_url_input"),
                )
                OutlinedTextField(
                    value = matchGuideVideoUrl,
                    onValueChange = { matchGuideVideoUrl = it.take(240) },
                    label = { Text("Match Join Guide YouTube URL (Optional)") },
                    placeholder = { Text("https://youtube.com/watch?v=...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_match_video_url_input"),
                )
            }
        }
        Button(
            onClick = {
                val parsedLimit = (autoLimitText.toLongOrNull() ?: 5000L).coerceIn(50L, 50000L)
                val parsedWithdrawLimit = (withdrawMaxLimitText.toLongOrNull() ?: 2000L).let {
                    if (it <= 0L) 0L else it.coerceIn(100L, 100000L)
                }
                onSave(
                    bkashNum, bkashOn, bkashType,
                    nagadNum, nagadOn, nagadType,
                    rocketNum, rocketOn, rocketType,
                    announcement, autoDepositOn, parsedLimit, parsedWithdrawLimit, telegramUrl.trim(),
                    depositGuideVideoUrl.trim(), matchGuideVideoUrl.trim(),
                    gatewayMode.name, webhookEndpointUrl.trim(), bkashAutoOn, nagadAutoOn, rocketAutoOn,
                )
            },
            enabled = !isBusy && (webhookEndpointUrl.isBlank() || RemoteWebhookPaymentVerifier.isSafeHttpsEndpoint(webhookEndpointUrl)),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("admin_save_payments_button"),
        ) {
            Icon(Icons.Rounded.Save, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(if (isBusy) "Saving..." else "Save Live Configuration")
        }
    }
}

@Composable
private fun AdminChannelConfigCard(
    channel: PaymentChannel,
    title: String,
    number: String,
    enabled: Boolean,
    accountType: String,
    onNumberChange: (String) -> Unit,
    onEnabledChange: (Boolean) -> Unit,
    onTypeChange: (String) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, arenaColors.cardBorder)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProviderLogoTile(channel = channel, sizeDp = 34)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("$title ($accountType)", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = if (enabled) "Visible in Payment Gateway" else "Hidden from players",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = enabled, onCheckedChange = onEnabledChange)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("Personal", "Merchant", "Agent").forEach { kind ->
                    val picked = accountType.equals(kind, ignoreCase = true)
                    Surface(
                        onClick = { onTypeChange(kind) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (picked) ArenaOrange else MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, if (picked) ArenaOrange else arenaColors.cardBorder),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = kind,
                                color = if (picked) Color.White else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }
            OutlinedTextField(
                value = number,
                onValueChange = { onNumberChange(it.take(20)) },
                label = { Text("$title $accountType Number") },
                placeholder = { Text("01XXXXXXXXX") },
                singleLine = true,
                trailingIcon = {
                    if (number.isNotEmpty()) {
                        IconButton(onClick = { onNumberChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear number")
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AdminSupportTab(
    allSupport: List<SupportMessage>,
    isBusy: Boolean,
    onReply: (String, String, String, String, () -> Unit) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var replyTarget by remember { mutableStateOf<SupportMessage?>(null) }

    if (allSupport.isEmpty()) {
        Box(modifier = Modifier.padding(16.dp)) {
            EmptyStateCard(
                icon = Icons.Rounded.SupportAgent,
                title = "No Support Messages Yet",
                subtitle = "Messages sent by players via 24/7 Support Chat will appear here.",
            )
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(allSupport, key = { it.id }) { msg ->
                val isAdmin = msg.sender == "SUPPORT"
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isAdmin) arenaColors.cardBorder else ArenaOrange.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${if (isAdmin) "ADMIN REPLY → " else ""}${msg.playerTag} · ${msg.category}",
                                color = if (isAdmin) arenaColors.accentGreen else ArenaOrange,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1f),
                            )
                            if (!isAdmin) {
                                Surface(
                                    onClick = { replyTarget = msg },
                                    shape = RoundedCornerShape(8.dp),
                                    color = ArenaOrange,
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                ) {
                                    Text("Reply", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                                }
                            }
                        }
                        Text(msg.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }

    replyTarget?.let { target ->
        var replyText by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { replyTarget = null }) {
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Reply to ${target.playerTag}", style = MaterialTheme.typography.titleLarge)
                    Text(target.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(value = replyText, onValueChange = { replyText = it.take(400) }, label = { Text("Your reply") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { replyTarget = null }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Cancel") }
                        Button(
                            onClick = {
                                onReply(target.userId, target.playerTag, target.category, replyText) { replyTarget = null }
                            },
                            enabled = !isBusy && replyText.trim().isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) { Text("Send") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleDateTimeEditor(
    startAtMillis: Long,
    onStartAtChange: (Long) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val context = LocalContext.current

    // Live 1-second clock ticker so "Current BD Time" and "Starts in" countdown match real time
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val cal = remember(startAtMillis) { ArenaCatalog.arenaCalendar(startAtMillis) }
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    val minute = cal.get(Calendar.MINUTE)
    val isPm = hour24 >= 12

    fun setBdTime(newHour12: Int, newMinute: Int, pm: Boolean) {
        val clampedH12 = ((newHour12 - 1 + 12) % 12) + 1
        val clampedMin = (newMinute + 60) % 60
        val h24 = when {
            pm && clampedH12 == 12 -> 12
            pm -> clampedH12 + 12
            clampedH12 == 12 -> 0
            else -> clampedH12
        }
        val next = ArenaCatalog.arenaCalendar(startAtMillis).apply {
            set(Calendar.HOUR_OF_DAY, h24)
            set(Calendar.MINUTE, clampedMin)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        onStartAtChange(next)
    }

    fun applyDayOffset(daysAhead: Int) {
        val targetDay = ArenaCatalog.arenaCalendar(System.currentTimeMillis()).apply {
            add(Calendar.DAY_OF_YEAR, daysAhead)
        }
        val next = ArenaCatalog.arenaCalendar(startAtMillis).apply {
            set(Calendar.YEAR, targetDay.get(Calendar.YEAR))
            set(Calendar.MONTH, targetDay.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, targetDay.get(Calendar.DAY_OF_MONTH))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        onStartAtChange(next)
    }

    val dateChipLabel = remember(startAtMillis) {
        SimpleDateFormat("MMM d, yyyy", Locale.US).apply {
            timeZone = ArenaCatalog.ARENA_TIME_ZONE
        }.format(Date(startAtMillis))
    }
    val deltaSec = ((startAtMillis - nowMillis) / 1000L)
    val (hh, mm, ss) = formatCountdown(deltaSec)
    val countdownText = if (deltaSec <= 0L) "Time is in the past" else "Starts in: ${hh}h : ${mm}m : ${ss}s"

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, arenaColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Match Date & Time (BD)", style = MaterialTheme.typography.labelMedium, color = ArenaOrange)
                Text(
                    text = "Now: ${ArenaCatalog.formatCurrentArenaTime(nowMillis)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Quick countdown presets (snapped cleanly to exact minute)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(15 to "+15m", 30 to "+30m", 60 to "+1h", 120 to "+2h", 240 to "+4h").forEach { (mins, label) ->
                    Surface(
                        onClick = {
                            val snapped = ((System.currentTimeMillis() + mins * 60_000L) / 60_000L) * 60_000L
                            onStartAtChange(snapped)
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, arenaColors.cardBorder),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Text(label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }

            // Date selection row + BD-timezone DatePickerDialog
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf(0 to "Today", 1 to "Tomorrow", 2 to "+2 Days").forEach { (dOff, lbl) ->
                    Surface(
                        onClick = { applyDayOffset(dOff) },
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Text(lbl, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                    }
                }
                OutlinedButton(
                    onClick = {
                        val c = ArenaCatalog.arenaCalendar(startAtMillis)
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                val next = ArenaCatalog.arenaCalendar(startAtMillis).apply {
                                    set(Calendar.YEAR, y)
                                    set(Calendar.MONTH, m)
                                    set(Calendar.DAY_OF_MONTH, d)
                                    set(Calendar.SECOND, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }.timeInMillis
                                onStartAtChange(next)
                            },
                            c.get(Calendar.YEAR),
                            c.get(Calendar.MONTH),
                            c.get(Calendar.DAY_OF_MONTH),
                        ).show()
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().height(40.dp),
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(dateChipLabel, style = MaterialTheme.typography.labelSmall)
                }
            }

            // Precision Hour & Minute Steppers + AM/PM + Clock Dialog (zero digit-mangling)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StepperUnitControl(
                    label = "HOUR",
                    value = hour12.toString().padStart(2, '0'),
                    onMinus = { setBdTime(hour12 - 1, minute, isPm) },
                    onPlus = { setBdTime(hour12 + 1, minute, isPm) },
                    modifier = Modifier.weight(1f),
                )
                StepperUnitControl(
                    label = "MIN",
                    value = minute.toString().padStart(2, '0'),
                    onMinus = { setBdTime(hour12, minute - 5, isPm) },
                    onPlus = { setBdTime(hour12, minute + 5, isPm) },
                    modifier = Modifier.weight(1f),
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(false to "AM", true to "PM").forEach { (pmFlag, amPmLabel) ->
                        val active = isPm == pmFlag
                        Surface(
                            onClick = { setBdTime(hour12, minute, pmFlag) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) ArenaOrange else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (active) ArenaOrange else arenaColors.cardBorder),
                            modifier = Modifier.minimumInteractiveComponentSize().width(48.dp).height(34.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = amPmLabel,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }
                }
                IconButton(
                    onClick = {
                        val c = ArenaCatalog.arenaCalendar(startAtMillis)
                        TimePickerDialog(
                            context,
                            { _, pickedH24, pickedMin ->
                                val next = ArenaCatalog.arenaCalendar(startAtMillis).apply {
                                    set(Calendar.HOUR_OF_DAY, pickedH24)
                                    set(Calendar.MINUTE, pickedMin)
                                    set(Calendar.SECOND, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }.timeInMillis
                                onStartAtChange(next)
                            },
                            c.get(Calendar.HOUR_OF_DAY),
                            c.get(Calendar.MINUTE),
                            false,
                        ).show()
                    },
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = "Open clock picker", tint = ArenaOrange)
                }
            }

            // Quick exact minute selector (:00, :15, :30, :45)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(0, 15, 30, 45).forEach { mPreset ->
                    val active = minute == mPreset
                    Surface(
                        onClick = { setBdTime(hour12, mPreset, isPm) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (active) arenaColors.accentOrangeSoft else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (active) ArenaOrange else arenaColors.cardBorder),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().height(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = ":${mPreset.toString().padStart(2, '0')}",
                                color = if (active) ArenaOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }

            // Live Formatted BD Schedule + Exact 1-Second Countdown Preview
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (deltaSec > 0L) arenaColors.accentGreenContainer else ArenaAmberPillBg,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatStartLabel(startAtMillis),
                        color = if (deltaSec > 0L) arenaColors.accentGreen else ArenaAmberPillText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = countdownText,
                        color = if (deltaSec > 0L) arenaColors.accentGreen else ArenaAmberPillText,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun StepperUnitControl(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val arenaColors = LocalArenaColors.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, arenaColors.cardBorder),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onMinus,
                    shape = RoundedCornerShape(7.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.minimumInteractiveComponentSize().size(32.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label", modifier = Modifier.size(16.dp))
                    }
                }
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Surface(
                    onClick = onPlus,
                    shape = RoundedCornerShape(7.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.minimumInteractiveComponentSize().size(32.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase $label", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

private fun formatStartLabel(targetMillis: Long): String {
    return ArenaCatalog.formatMatchDateTime(targetMillis, "Starting Soon")
}
