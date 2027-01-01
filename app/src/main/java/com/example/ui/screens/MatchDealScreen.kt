package com.example.ui.screens

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.MatchDeal
import com.example.data.model.MatchDealMessage
import com.example.data.model.MatchDealPricing
import com.example.data.model.MatchDealRoomCredentials
import com.example.data.model.MatchDealStatus
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LivePulseDot
import com.example.ui.components.arenaCyberBackdrop
import com.example.ui.theme.ArenaCyan
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalArenaColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MatchDealScreen(
    profile: UserProfile?,
    messages: List<MatchDealMessage>,
    deals: List<MatchDeal>,
    dealCredentialsMap: Map<String, MatchDealRoomCredentials> = emptyMap(),
    isAdmin: Boolean,
    isBusy: Boolean,
    onBack: () -> Unit,
    onCopyToast: (String) -> Unit,
    onOpenVideoReport: (String) -> Unit = {},
    onSendMessage: (String, () -> Unit) -> Unit,
    onCreateDeal: (
        gameCategory: String,
        modeLabel: String,
        mapName: String,
        entryFee: Long,
        rulesNote: String,
        scheduleLabel: String,
        targetOpponentTag: String,
        onDone: () -> Unit,
    ) -> Unit,
    onJoinDeal: (MatchDeal, () -> Unit) -> Unit,
    onUpdateDealTerms: (
        deal: MatchDeal,
        gameCategory: String,
        modeLabel: String,
        mapName: String,
        entryFee: Long,
        rulesNote: String,
        scheduleLabel: String,
        onDone: () -> Unit,
    ) -> Unit,
    onApproveDeal: (MatchDeal, () -> Unit) -> Unit,
    onCancelDeal: (MatchDeal, () -> Unit) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val isDark = arenaColors.isDark
    val myUid = profile?.userId.orEmpty()
    val totalAvailBalance = (profile?.balance ?: 0L) + (profile?.winningBalance ?: 0L)

    // 0 = Pure Global Chat (TEXT only), 1 = Match Deal Board
    var activeTab by remember { mutableIntStateOf(0) }
    var dealFilter by remember { mutableStateOf("ALL_ACTIVE") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingDeal by remember { mutableStateOf<MatchDeal?>(null) }
    var approvingDeal by remember { mutableStateOf<MatchDeal?>(null) }
    var cancellingDeal by remember { mutableStateOf<MatchDeal?>(null) }
    var chatDraft by remember { mutableStateOf("") }

    // Strictly pure TEXT chat messages — zero match cards or system match announcements!
    val pureChatMessages = remember(messages) {
        messages.filter { it.messageType == "TEXT" }
    }
    val openCount = remember(deals) { deals.count { it.parsedStatus == MatchDealStatus.OPEN } }
    val negotiatingMineCount = remember(deals, myUid) {
        deals.count {
            it.parsedStatus == MatchDealStatus.NEGOTIATING &&
                (it.creatorUid == myUid || it.opponentUid == myUid)
        }
    }

    val glowTransition = rememberInfiniteTransition(label = "dealGlow")
    val headerAccent by glowTransition.animateColor(
        initialValue = ArenaCyan,
        targetValue = ArenaGold,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dealHeaderAccent",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(isDark)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
    ) {
        // Futuristic Glass Header with Report Shortcut
        Surface(
            shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
            color = if (isDark) Color(0xD907142B) else Color.White,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(ArenaCyan.copy(alpha = 0.55f), headerAccent.copy(alpha = 0.75f), ArenaGold.copy(alpha = 0.5f)),
                ),
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("match_deal_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "ফিরে যান",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    MatchDealEmblem(size = 38.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ম্যাচ ডিল অ্যারেনা",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            LivePulseDot(color = ArenaCyan)
                            Text(
                                text = "ব্যালেন্স: ৳$totalAvailBalance · $openCount ওপেন",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = ArenaGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    // Dedicated Video Report Shortcut inside Match Deal Arena
                    Surface(
                        onClick = { onOpenVideoReport("") },
                        shape = RoundedCornerShape(12.dp),
                        color = ArenaRed.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, ArenaRed.copy(alpha = 0.6f)),
                        modifier = Modifier.height(48.dp).testTag("match_deal_report_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.Flag, contentDescription = "ভিডিও রিপোর্ট", tint = ArenaRed, modifier = Modifier.size(16.dp))
                            Text(
                                text = "রিপোর্ট",
                                color = ArenaRed,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }

                // Segmented Tabs: Pure Chat vs Deal Board
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val tabItems = listOf(
                        Triple(0, "লাইভ চ্যাট", Icons.Rounded.Forum),
                        Triple(
                            1,
                            if (negotiatingMineCount > 0) "ডিল বোর্ড ($negotiatingMineCount)" else "ডিল বোর্ড ($openCount)",
                            Icons.Rounded.Handshake,
                        ),
                    )
                    tabItems.forEach { (idx, label, icon) ->
                        val active = activeTab == idx
                        Surface(
                            onClick = { activeTab = idx },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) {
                                if (idx == 0) ArenaCyan else ArenaGold
                            } else {
                                if (isDark) Color(0xFF0A1B38) else Color(0xFFF1F5F9)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (active) Color.Transparent else arenaColors.cardBorder,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("match_deal_tab_$idx"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (active) Color(0xFF041224) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (active) Color(0xFF041224) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (activeTab == 0) {
            PureGlobalChatPane(
                messages = pureChatMessages,
                myUid = myUid,
                chatDraft = chatDraft,
                isBusy = isBusy,
                onDraftChange = { chatDraft = it.take(500) },
                onSend = {
                    val trimmed = chatDraft.trim()
                    if (trimmed.isNotEmpty()) {
                        onSendMessage(trimmed) { chatDraft = "" }
                    }
                },
            )
        } else {
            MatchDealBoardPane(
                deals = deals,
                dealCredentialsMap = dealCredentialsMap,
                myUid = myUid,
                isAdmin = isAdmin,
                isBusy = isBusy,
                filter = dealFilter,
                onFilterChange = { dealFilter = it },
                onNewDealClick = { showCreateDialog = true },
                onJoinDeal = { onJoinDeal(it) {} },
                onCustomizeDeal = { editingDeal = it },
                onApproveDeal = { approvingDeal = it },
                onCancelDeal = { cancellingDeal = it },
                onReportDeal = { onOpenVideoReport(it.dealCode) },
                onCopyToast = onCopyToast,
            )
        }
    }

    if (showCreateDialog) {
        DealEditorDialog(
            title = "নতুন ম্যাচ চ্যালেঞ্জ তৈরি করুন",
            confirmLabel = "চ্যালেঞ্জ পোস্ট করুন",
            showTargetOpponentField = true,
            initialCategory = "FREE_FIRE",
            initialMode = "1v1 CS",
            initialMap = "Bermuda",
            initialFee = "50",
            initialSchedule = "আজ রাত ৯টা",
            initialRules = "হেডশট অনলি, গ্রেনেড নেই",
            isBusy = isBusy,
            onDismiss = { showCreateDialog = false },
            onSubmit = { cat, mode, map, fee, sched, rules, targetOpp ->
                onCreateDeal(cat, mode, map, fee, rules, sched, targetOpp) {
                    showCreateDialog = false
                    activeTab = 1
                }
            },
        )
    }

    editingDeal?.let { deal ->
        DealEditorDialog(
            title = "ডিল #${deal.dealCode} কাস্টমাইজ করুন",
            confirmLabel = "আপডেট পাঠান",
            showTargetOpponentField = false,
            initialCategory = deal.gameCategory,
            initialMode = deal.modeLabel,
            initialMap = deal.mapName,
            initialFee = deal.entryFee.toString(),
            initialSchedule = deal.scheduleLabel,
            initialRules = deal.rulesNote,
            isBusy = isBusy,
            onDismiss = { editingDeal = null },
            onSubmit = { cat, mode, map, fee, sched, rules, _ ->
                onUpdateDealTerms(deal, cat, mode, map, fee, rules, sched) {
                    editingDeal = null
                }
            },
        )
    }

    approvingDeal?.let { deal ->
        val p = deal.pricing
        Dialog(onDismissRequest = { approvingDeal = null }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (isDark) Color(0xFF0A1730) else Color.White,
                border = BorderStroke(1.4.dp, ArenaGold),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "ডিল #${deal.dealCode} অ্যাপ্রুভ ও কনফার্ম",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ArenaGold,
                    )
                    PricingBreakdownCard(pricing = p)
                    // Mandatory No-Refund Warning Notice
                    NoRefundWarningBanner()
                    Text(
                        text = "দুজনেই সম্মত হলে সাথে সাথে দুজনের অ্যাকাউন্ট থেকে ৳${deal.entryFee} কেটে নেওয়া হবে এবং অ্যাডমিনের কাছে রুম পাসওয়ার্ডের জন্য নোটিফিকেশন যাবে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { approvingDeal = null },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) { Text("পরে") }
                        Button(
                            onClick = { onApproveDeal(deal) { approvingDeal = null } },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ArenaGreen, contentColor = Color(0xFF04120A)),
                            modifier = Modifier.weight(1.3f).height(48.dp).testTag("confirm_approve_deal_button"),
                        ) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("সম্মত ও জয়েন", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }

    cancellingDeal?.let { deal ->
        Dialog(onDismissRequest = { cancellingDeal = null }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isDark) Color(0xFF0A1730) else Color.White,
                border = BorderStroke(1.2.dp, ArenaRed),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "ডিল #${deal.dealCode} বাতিল করবেন?",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ArenaRed,
                    )
                    Text(
                        text = if (deal.hasLegacyCreatorEscrow) {
                            "এই ডিলে জমা থাকা ৳${deal.entryFee} আপনার ওয়ালেটে রিফান্ড হবে।"
                        } else {
                            "এখনো কোনো টাকা কাটা হয়নি। বাতিল করলে ডিলটি ডিল বোর্ড থেকে সরে যাবে।"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { cancellingDeal = null }, modifier = Modifier.weight(1f).height(48.dp)) {
                            Text("না")
                        }
                        Button(
                            onClick = { onCancelDeal(deal) { cancellingDeal = null } },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = ArenaRed, contentColor = Color.White),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) {
                            Text("হ্যাঁ, বাতিল", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PureGlobalChatPane(
    messages: List<MatchDealMessage>,
    myUid: String,
    chatDraft: String,
    isBusy: Boolean,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val isDark = arenaColors.isDark
    val listState = rememberLazyListState()
    val timeFmt = remember { SimpleDateFormat("hh:mm a", Locale.US) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (messages.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    icon = Icons.Rounded.Forum,
                    title = "ক্লিন গ্লোবাল প্লেয়ার চ্যাট",
                    subtitle = "এখানে শুধু প্লেয়ারদের কথা বলা যাবে। ম্যাচ চ্যালেঞ্জ ও কাস্টমাইজ করতে ডিল বোর্ড ট্যাবে যান।",
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = messages, key = { it.id }) { msg ->
                    val isMine = msg.userId == myUid
                    val roleColor = when (msg.senderRole) {
                        "OWNER" -> ArenaGold
                        "MOD" -> ArenaCyan
                        else -> if (isMine) ArenaCyan else ArenaOrange
                    }
                    val bubbleBg = when {
                        msg.senderRole == "OWNER" -> ArenaGold.copy(alpha = if (isDark) 0.14f else 0.12f)
                        isMine -> if (isDark) Color(0xFF0E2A4A) else Color(0xFFE0F2FE)
                        else -> if (isDark) Color(0xFF0A1934) else Color.White
                    }
                    val timeText = msg.createdAt?.toDate()?.let { timeFmt.format(Date(it.time)) }.orEmpty()

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isMine) 16.dp else 4.dp,
                                bottomEnd = if (isMine) 4.dp else 16.dp,
                            ),
                            color = bubbleBg,
                            border = BorderStroke(
                                1.dp,
                                if (msg.senderRole == "OWNER") ArenaGold.copy(alpha = 0.6f)
                                else if (isMine) ArenaCyan.copy(alpha = 0.5f)
                                else arenaColors.cardBorder,
                            ),
                            modifier = Modifier.widthIn(max = 290.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = msg.playerTag.ifBlank { "PLAYER" },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = roleColor,
                                    )
                                    if (msg.senderRole == "OWNER" || msg.senderRole == "MOD") {
                                        Surface(
                                            shape = RoundedCornerShape(5.dp),
                                            color = roleColor.copy(alpha = 0.22f),
                                        ) {
                                            Text(
                                                text = msg.senderRole,
                                                color = roleColor,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                    if (timeText.isNotBlank()) {
                                        Text(
                                            text = timeText,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontFamily = JetBrainsMonoFamily),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Text(
                                    text = msg.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Clean Chat Composer
        Surface(
            color = if (isDark) Color(0xE007142B) else Color.White,
            border = BorderStroke(1.dp, arenaColors.cardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = chatDraft,
                    onValueChange = onDraftChange,
                    placeholder = { Text("প্লেয়ারদের সাথে কথা বলুন...", style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("match_deal_chat_input"),
                )
                Surface(
                    onClick = onSend,
                    enabled = !isBusy && chatDraft.trim().isNotEmpty(),
                    shape = CircleShape,
                    color = if (chatDraft.trim().isNotEmpty()) ArenaCyan else arenaColors.cardBorder,
                    modifier = Modifier.size(48.dp).testTag("match_deal_chat_send"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "মেসেজ পাঠান",
                            tint = Color(0xFF041224),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchDealBoardPane(
    deals: List<MatchDeal>,
    dealCredentialsMap: Map<String, MatchDealRoomCredentials>,
    myUid: String,
    isAdmin: Boolean,
    isBusy: Boolean,
    filter: String,
    onFilterChange: (String) -> Unit,
    onNewDealClick: () -> Unit,
    onJoinDeal: (MatchDeal) -> Unit,
    onCustomizeDeal: (MatchDeal) -> Unit,
    onApproveDeal: (MatchDeal) -> Unit,
    onCancelDeal: (MatchDeal) -> Unit,
    onReportDeal: (MatchDeal) -> Unit,
    onCopyToast: (String) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val isDark = arenaColors.isDark
    val clipboard = LocalClipboardManager.current

    val filtered = remember(deals, myUid, filter) {
        when (filter) {
            "OPEN" -> deals.filter { it.parsedStatus == MatchDealStatus.OPEN }
            "MINE" -> deals.filter { it.creatorUid == myUid || it.opponentUid == myUid }
            "LIVE" -> deals.filter { it.parsedStatus == MatchDealStatus.ADMIN_REVIEW || it.parsedStatus == MatchDealStatus.SCHEDULED }
            else -> deals
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Prominent Top Policy Notice + New Challenge CTA
        NoRefundWarningBanner()

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(
                    "ALL_ACTIVE" to "সব (${deals.size})",
                    "OPEN" to "ওপেন",
                    "MINE" to "আমার ডিল",
                    "LIVE" to "কনফার্মড",
                ).forEach { (key, label) ->
                    val active = filter == key
                    Surface(
                        onClick = { onFilterChange(key) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) ArenaCyan else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (active) ArenaCyan else arenaColors.cardBorder),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                color = if (active) Color(0xFF041224) else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }
            Button(
                onClick = onNewDealClick,
                enabled = !isBusy,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ArenaGold, contentColor = Color(0xFF0A1020)),
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier.height(48.dp).testTag("create_match_deal_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("চ্যালেঞ্জ", fontWeight = FontWeight.ExtraBold)
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    icon = Icons.Rounded.Handshake,
                    title = "কোনো সক্রিয় ডিল নেই",
                    subtitle = "চ্যালেঞ্জ বাটনে ক্লিক করে নতুন 1v1 বা স্কোয়াড ম্যাচ ডিল তৈরি করুন। দুজনেই অ্যাপ্রুভ না করা পর্যন্ত টাকা কাটবে না।",
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items = filtered, key = { it.id }) { deal ->
                    val status = deal.parsedStatus
                    val statusColor = when (status) {
                        MatchDealStatus.OPEN -> ArenaCyan
                        MatchDealStatus.NEGOTIATING -> ArenaOrange
                        MatchDealStatus.ADMIN_REVIEW -> ArenaGold
                        MatchDealStatus.SCHEDULED -> ArenaGreen
                        else -> ArenaRed
                    }
                    val isCreator = deal.creatorUid == myUid
                    val isOpponent = deal.opponentUid == myUid
                    val amParticipant = isCreator || isOpponent
                    val isLockedForOutsider = !amParticipant && !isAdmin && status != MatchDealStatus.OPEN
                    val pricing = deal.pricing
                    val prizeDisplay = deal.effectiveWinningPrize

                    if (isLockedForOutsider) {
                        // Privacy-enforced Locked Badge ONLY — zero details, players, entry fee, rules, or password!
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isDark) Color(0xB809172E) else Color(0xFFF1F5F9),
                            border = BorderStroke(1.dp, arenaColors.cardBorder),
                            modifier = Modifier.fillMaxWidth().testTag("deal_locked_card_${deal.id}"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = ArenaCyan.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.4f)),
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = "লকড ম্যাচ",
                                                tint = ArenaCyan,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = "#${deal.dealCode}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = statusColor.copy(alpha = 0.14f),
                                    border = BorderStroke(0.8.dp, statusColor.copy(alpha = 0.5f)),
                                ) {
                                    Text(
                                        text = "লকড ম্যাচ · ${status.labelBn}",
                                        color = statusColor,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                        return@items
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isDark) Color(0xDD0B1C38) else Color.White,
                        border = BorderStroke(
                            1.2.dp,
                            Brush.linearGradient(listOf(statusColor.copy(alpha = 0.75f), ArenaCyan.copy(alpha = 0.35f))),
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("deal_card_${deal.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "#${deal.dealCode} · ${deal.modeLabel} (${deal.mapName})",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "${deal.creatorTag}  VS  ${deal.opponentTag.ifBlank { deal.targetOpponentTag.ifBlank { "যেকোনো প্লেয়ার" } }}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ArenaCyan,
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = statusColor.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f)),
                                ) {
                                    Text(
                                        text = status.labelBn,
                                        color = statusColor,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            // Automatic Pricing Tier Summary
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDark) Color(0xFF061326) else Color(0xFFF1F5F9),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column {
                                        Text("এন্ট্রি ফি (জনপ্রতি)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("৳${deal.entryFee}", style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.ExtraBold), color = ArenaCyan)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("অ্যাডমিন ফি", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${pricing.adminPercent}%", style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold), color = ArenaOrange)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("বিজয়ী পাবে (${pricing.winnerPercent}%)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("৳$prizeDisplay", style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.ExtraBold), color = ArenaGold)
                                    }
                                }
                            }

                            if (deal.scheduleLabel.isNotBlank() || deal.rulesNote.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ArenaGold, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "${deal.scheduleLabel}${if (deal.rulesNote.isNotBlank()) " · ${deal.rulesNote}" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            // Action areas by Deal Status
                            when (status) {
                                MatchDealStatus.OPEN -> {
                                    if (isCreator) {
                                        OutlinedButton(
                                            onClick = { onCancelDeal(deal) },
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, ArenaRed),
                                            modifier = Modifier.fillMaxWidth().height(48.dp),
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = null, tint = ArenaRed, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("চ্যালেঞ্জ বাতিল করুন", color = ArenaRed, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Button(
                                            onClick = { onJoinDeal(deal) },
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ArenaCyan, contentColor = Color(0xFF041224)),
                                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("join_deal_${deal.id}"),
                                        ) {
                                            Icon(Icons.Rounded.Handshake, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("চ্যালেঞ্জ গ্রহণ ও কাস্টমাইজ করুন", fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }

                                MatchDealStatus.NEGOTIATING -> {
                                    if (amParticipant) {
                                        val myApproved = if (isCreator) deal.hasCreatorApprovedCurrent else deal.hasOpponentApprovedCurrent
                                        val otherApproved = if (isCreator) deal.hasOpponentApprovedCurrent else deal.hasCreatorApprovedCurrent
                                        val otherTag = if (isCreator) deal.opponentTag else deal.creatorTag

                                        // Dual-Approval Progress Pills
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            ApprovalStatusPill(
                                                label = "আপনি",
                                                approved = myApproved,
                                                modifier = Modifier.weight(1f),
                                            )
                                            ApprovalStatusPill(
                                                label = otherTag.ifBlank { "অপোনেন্ট" },
                                                approved = otherApproved,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            OutlinedButton(
                                                onClick = { onCustomizeDeal(deal) },
                                                enabled = !isBusy,
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, ArenaCyan),
                                                modifier = Modifier.weight(1f).height(48.dp).testTag("customize_deal_${deal.id}"),
                                            ) {
                                                Icon(Icons.Rounded.Edit, contentDescription = null, tint = ArenaCyan, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("কাস্টমাইজ", color = ArenaCyan, fontWeight = FontWeight.Bold)
                                            }
                                            if (!myApproved) {
                                                Button(
                                                    onClick = { onApproveDeal(deal) },
                                                    enabled = !isBusy,
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = ArenaGreen, contentColor = Color(0xFF04120A)),
                                                    modifier = Modifier.weight(1.25f).height(48.dp).testTag("approve_deal_${deal.id}"),
                                                ) {
                                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("অ্যাপ্রুভ ও জয়েন", fontWeight = FontWeight.ExtraBold)
                                                }
                                            } else {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = ArenaGreen.copy(alpha = 0.14f),
                                                    border = BorderStroke(1.dp, ArenaGreen.copy(alpha = 0.55f)),
                                                    modifier = Modifier.weight(1.25f).height(48.dp),
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text("অপোনেন্টের অপেক্ষা...", color = ArenaGreen, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                                    }
                                                }
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = { onCancelDeal(deal) },
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(0.8.dp, ArenaRed.copy(alpha = 0.6f)),
                                            modifier = Modifier.fillMaxWidth().height(48.dp),
                                        ) {
                                            Text("ডিল বাতিল (টাকা কাটা হয়নি)", color = ArenaRed, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                        }
                                    } else {
                                        Text(
                                            text = "এই দুই প্লেয়ার এখন ম্যাচ কাস্টমাইজ করছে।",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ArenaOrange,
                                        )
                                    }
                                }

                                MatchDealStatus.ADMIN_REVIEW -> {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = ArenaGold.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, ArenaGold.copy(alpha = 0.55f)),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = "✓ দুজনেই জয়েন করেছেন ও টাকা কাটা হয়েছে। অ্যাডমিন এখন রুম পাসওয়ার্ড দেবেন।",
                                            color = ArenaGold,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(10.dp),
                                        )
                                    }
                                }

                                MatchDealStatus.SCHEDULED -> {
                                    if (amParticipant || isAdmin) {
                                        val creds = dealCredentialsMap[deal.id]
                                        val effectiveRoomId = creds?.roomId?.ifBlank { deal.roomId } ?: deal.roomId
                                        val effectiveRoomPass = creds?.roomPassword?.ifBlank { deal.roomPassword } ?: deal.roomPassword
                                        if (effectiveRoomId.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = ArenaGreen.copy(alpha = 0.12f),
                                                border = BorderStroke(1.dp, ArenaGreen.copy(alpha = 0.6f)),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                            Icon(Icons.Rounded.Key, contentDescription = null, tint = ArenaGreen, modifier = Modifier.size(16.dp))
                                                            Text(
                                                                text = "Room: $effectiveRoomId",
                                                                color = ArenaGreen,
                                                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.ExtraBold),
                                                            )
                                                        }
                                                        Text(
                                                            text = "Pass: ${effectiveRoomPass.ifBlank { "None" }}",
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            clipboard.setText(AnnotatedString("Room ID: $effectiveRoomId\nPassword: $effectiveRoomPass"))
                                                            onCopyToast("রুম আইডি ও পাসওয়ার্ড কপি হয়েছে!")
                                                        },
                                                    ) {
                                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "কপি", tint = ArenaGreen)
                                                    }
                                                }
                                            }
                                        }
                                        if (amParticipant) {
                                            OutlinedButton(
                                                onClick = { onReportDeal(deal) },
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, ArenaRed.copy(alpha = 0.7f)),
                                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                            ) {
                                                Icon(Icons.Rounded.Flag, contentDescription = null, tint = ArenaRed, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("কোনো সমস্যা হলে ভিডিও রিপোর্ট দিন (১৫ সে.)", color = ArenaRed, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                else -> Unit
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApprovalStatusPill(label: String, approved: Boolean, modifier: Modifier = Modifier) {
    val tint = if (approved) ArenaGreen else ArenaGold
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = tint.copy(alpha = 0.14f),
        border = BorderStroke(0.9.dp, tint.copy(alpha = 0.55f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (approved) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (approved) "$label: সম্মত" else "$label: বাকি",
                color = tint,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun NoRefundWarningBanner() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ArenaRed.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, ArenaRed.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.Warning, contentDescription = null, tint = ArenaRed, modifier = Modifier.size(18.dp))
            Text(
                text = "নোটিশ: ডিল ম্যাচ অ্যাপ্রুভ হওয়ার পর না খেললে কোনো টাকা রিফান্ড করা হবে না।",
                color = ArenaRed,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
fun PricingBreakdownCard(pricing: MatchDealPricing) {
    val isDark = LocalArenaColors.current.isDark
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) Color(0xFF061326) else Color(0xFFF1F5F9),
        border = BorderStroke(1.dp, ArenaGold.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("মোট পট (৳${pricing.entryFee} × 2)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("৳${pricing.totalPot}", style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("অ্যাডমিন ফি (${pricing.adminPercent}%)", style = MaterialTheme.typography.labelSmall, color = ArenaOrange)
                Text("৳${pricing.adminCommission}", style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold), color = ArenaOrange)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("বিজয়ীর পুরস্কার (${pricing.winnerPercent}%)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = ArenaGold)
                Text("৳${pricing.winnerPrize}", style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.ExtraBold), color = ArenaGold)
            }
            Text(
                text = "রেট: ≤৳৭০ → ২০% | ৳৭১–৪০০ → ৩০% | >৳৪০০ → ৪০% অ্যাডমিন ফি",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DealEditorDialog(
    title: String,
    confirmLabel: String,
    showTargetOpponentField: Boolean,
    initialCategory: String,
    initialMode: String,
    initialMap: String,
    initialFee: String,
    initialSchedule: String,
    initialRules: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, Long, String, String, String) -> Unit,
) {
    val isDark = LocalArenaColors.current.isDark
    var category by remember { mutableStateOf(initialCategory) }
    var modeLabel by remember { mutableStateOf(initialMode) }
    var mapName by remember { mutableStateOf(initialMap) }
    var feeText by remember { mutableStateOf(initialFee) }
    var schedLabel by remember { mutableStateOf(initialSchedule) }
    var rulesNote by remember { mutableStateOf(initialRules) }
    var targetOpp by remember { mutableStateOf("") }

    val parsedFee = feeText.toLongOrNull() ?: 0L
    val pricing = remember(parsedFee) { MatchDealPricing.calculate(parsedFee) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = if (isDark) Color(0xFF0A1730) else Color.White,
            border = BorderStroke(1.3.dp, ArenaCyan),
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = ArenaCyan,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("FREE_FIRE" to "Free Fire", "EFOOTBALL" to "eFootball").forEach { (key, label) ->
                        val active = category == key
                        Surface(
                            onClick = {
                                category = key
                                modeLabel = if (key == "EFOOTBALL") "1v1 Match" else "1v1 CS"
                                mapName = if (key == "EFOOTBALL") "eFootball Arena" else "Bermuda"
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) ArenaCyan else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (active) ArenaCyan else LocalArenaColors.current.cardBorder),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(label, color = if (active) Color(0xFF041224) else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                if (showTargetOpponentField) {
                    OutlinedTextField(
                        value = targetOpp,
                        onValueChange = { targetOpp = it.take(40) },
                        label = { Text("যাকে চ্যালেঞ্জ করবেন (ঐচ্ছিক প্লেয়ার নাম)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = modeLabel,
                        onValueChange = { modeLabel = it.take(32) },
                        label = { Text("মোড") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = mapName,
                        onValueChange = { mapName = it.take(40) },
                        label = { Text("ম্যাপ") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = feeText,
                    onValueChange = { raw -> feeText = raw.filter(Char::isDigit).take(6) },
                    label = { Text("এন্ট্রি ফি (জনপ্রতি, সর্বনিম্ন ৳১০)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = LocalTextStyle.current.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                    modifier = Modifier.fillMaxWidth(),
                )
                // Quick fee chips
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(30L, 50L, 70L, 100L, 200L, 400L, 500L).forEach { q ->
                        Surface(
                            onClick = { feeText = q.toString() },
                            shape = RoundedCornerShape(10.dp),
                            color = if (parsedFee == q) ArenaGold.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (parsedFee == q) ArenaGold else LocalArenaColors.current.cardBorder),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                                Text("৳$q", color = if (parsedFee == q) ArenaGold else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
                if (parsedFee >= 10L) {
                    PricingBreakdownCard(pricing = pricing)
                }
                OutlinedTextField(
                    value = schedLabel,
                    onValueChange = { schedLabel = it.take(60) },
                    label = { Text("সময়") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = rulesNote,
                    onValueChange = { rulesNote = it.take(240) },
                    label = { Text("কাস্টম নিয়ম") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("বাতিল")
                    }
                    Button(
                        onClick = { onSubmit(category, modeLabel, mapName, parsedFee, schedLabel, rulesNote, targetOpp) },
                        enabled = !isBusy && parsedFee >= 10L,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaGold, contentColor = Color(0xFF0A1020)),
                        modifier = Modifier.weight(1.3f).height(48.dp),
                    ) {
                        Text(confirmLabel, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
fun MatchDealEmblem(size: Dp = 36.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val shield = Path().apply {
            moveTo(w * 0.5f, h * 0.06f)
            lineTo(w * 0.88f, h * 0.22f)
            lineTo(w * 0.82f, h * 0.66f)
            lineTo(w * 0.5f, h * 0.94f)
            lineTo(w * 0.18f, h * 0.66f)
            lineTo(w * 0.12f, h * 0.22f)
            close()
        }
        drawPath(
            path = shield,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF072347), Color(0xFF0B132B)),
                start = Offset.Zero,
                end = Offset(w, h),
            ),
        )
        drawPath(
            path = shield,
            brush = Brush.linearGradient(
                colors = listOf(ArenaCyan, ArenaGold),
                start = Offset(0f, 0f),
                end = Offset(w, h),
            ),
            style = Stroke(width = w * 0.065f, join = StrokeJoin.Round),
        )
        val bolt = Path().apply {
            moveTo(w * 0.55f, h * 0.22f)
            lineTo(w * 0.34f, h * 0.52f)
            lineTo(w * 0.51f, h * 0.52f)
            lineTo(w * 0.44f, h * 0.78f)
            lineTo(w * 0.66f, h * 0.46f)
            lineTo(w * 0.49f, h * 0.46f)
            close()
        }
        drawPath(
            path = bolt,
            brush = Brush.linearGradient(listOf(ArenaGold, ArenaCyan)),
        )
        drawLine(
            color = ArenaCyan.copy(alpha = 0.6f),
            start = Offset(w * 0.22f, h * 0.74f),
            end = Offset(w * 0.32f, h * 0.62f),
            strokeWidth = w * 0.04f,
            cap = StrokeCap.Round,
        )
    }
}
