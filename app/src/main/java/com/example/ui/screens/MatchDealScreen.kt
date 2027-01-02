package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsKabaddi
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ChallengePrivateMessage
import com.example.data.model.MatchDeal
import com.example.data.model.MatchDealMessage
import com.example.data.model.MatchDealPricing
import com.example.data.model.MatchDealRoomCredentials
import com.example.data.model.MatchDealStatus
import com.example.data.model.PublicUsernameEntry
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
import kotlinx.coroutines.delay

@Composable
fun MatchDealScreen(
    profile: UserProfile?,
    messages: List<MatchDealMessage>,
    deals: List<MatchDeal>,
    privateRoomMessages: List<ChallengePrivateMessage> = emptyList(),
    activePrivateDealId: String? = null,
    dealCredentialsMap: Map<String, MatchDealRoomCredentials> = emptyMap(),
    isAdmin: Boolean,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSelectPrivateDeal: (String?) -> Unit = {},
    onCopyToast: (String) -> Unit,
    onOpenVideoReport: (String) -> Unit = {},
    onSendMessage: (String, () -> Unit) -> Unit,
    onSendPrivateMessage: (String, String, () -> Unit) -> Unit = { _, _, _ -> },
    onSearchUsernames: suspend (String) -> List<PublicUsernameEntry> = { emptyList() },
    onSendUsernameChallenge: (
        targetGamerTag: String,
        gameCategory: String,
        modeLabel: String,
        mapName: String,
        entryFee: Long,
        rulesNote: String,
        scheduleLabel: String,
        onDone: () -> Unit,
    ) -> Unit,
    onRespondInvite: (MatchDeal, Boolean, (String) -> Unit, () -> Unit) -> Unit,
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
) {
    val activeRoomDeal = remember(deals, activePrivateDealId) {
        if (activePrivateDealId.isNullOrBlank()) null
        else deals.firstOrNull {
            it.id == activePrivateDealId &&
                it.parsedStatus != MatchDealStatus.PENDING_INVITE &&
                it.parsedStatus != MatchDealStatus.OPEN
        }
    }

    if (activeRoomDeal != null) {
        PrivateMatchRoomView(
            deal = activeRoomDeal,
            profile = profile,
            roomMessages = privateRoomMessages,
            credentials = dealCredentialsMap[activeRoomDeal.id],
            isBusy = isBusy,
            onExitRoom = { onSelectPrivateDeal(null) },
            onCopyToast = onCopyToast,
            onOpenVideoReport = onOpenVideoReport,
            onUpdateDealTerms = onUpdateDealTerms,
            onApproveDeal = onApproveDeal,
            onSendPrivateMessage = { text, done ->
                onSendPrivateMessage(activeRoomDeal.id, text, done)
            },
        )
        return
    }

    BackHandler(onBack = onBack)

    val arenaColors = LocalArenaColors.current
    val isDark = arenaColors.isDark
    val myUid = profile?.userId.orEmpty()
    val totalAvailBalance = (profile?.balance ?: 0L) + (profile?.winningBalance ?: 0L)

    // 0 = Pure Global Chat (tap username to challenge), 1 = Challenge Invites & Private 1v1 Rooms
    var activeTab by remember { mutableIntStateOf(0) }
    var prefillChallengeTag by remember { mutableStateOf("") }
    var showChallengeDialog by remember { mutableStateOf(false) }
    var chatDraft by remember { mutableStateOf("") }

    val pureChatMessages = remember(messages) {
        messages.filter { it.messageType == "TEXT" }
    }
    val incomingInvites = remember(deals, myUid) {
        deals.filter { it.parsedStatus == MatchDealStatus.PENDING_INVITE && it.opponentUid == myUid }
    }
    val outgoingInvites = remember(deals, myUid) {
        deals.filter { it.parsedStatus == MatchDealStatus.PENDING_INVITE && it.creatorUid == myUid }
    }
    val activePrivateRooms = remember(deals) {
        deals.filter {
            it.parsedStatus == MatchDealStatus.NEGOTIATING ||
                it.parsedStatus == MatchDealStatus.ADMIN_REVIEW ||
                it.parsedStatus == MatchDealStatus.SCHEDULED
        }
    }

    val badgeCount = incomingInvites.size + activePrivateRooms.size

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
        // Futuristic Header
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
                    ChallengeArenaEmblem(size = 38.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "১v১ চ্যালেঞ্জ অ্যারেনা",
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
                                text = "ব্যালেন্স: ৳$totalAvailBalance · ${incomingInvites.size} ইনভাইট · ${activePrivateRooms.size} রুম",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = ArenaGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    IconButton(
                        onClick = { onOpenVideoReport("") },
                        modifier = Modifier.testTag("deal_quick_report_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = "হ্যাকার বা প্রতারণা ভিডিও রিপোর্ট",
                            tint = ArenaRed,
                        )
                    }
                }

                Button(
                    onClick = {
                        prefillChallengeTag = ""
                        showChallengeDialog = true
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("challenge_by_username_btn"),
                ) {
                    Icon(Icons.Rounded.PersonSearch, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("ইউজারনেম দিয়ে ১v১ চ্যালেঞ্জ পাঠান", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ChallengeTabPill(
                        label = "লাইভ চ্যাট (${pureChatMessages.size})",
                        icon = Icons.Rounded.Forum,
                        selected = activeTab == 0,
                        modifier = Modifier.weight(1f).testTag("match_deal_tab_chat"),
                        onClick = { activeTab = 0 },
                    )
                    ChallengeTabPill(
                        label = "প্রাইভেট রুম ($badgeCount)",
                        icon = Icons.Rounded.Lock,
                        selected = activeTab == 1,
                        modifier = Modifier.weight(1f).testTag("match_deal_tab_rooms"),
                        onClick = { activeTab = 1 },
                    )
                }
            }
        }

        if (activeTab == 0) {
            PureGlobalChallengeChatPane(
                messages = pureChatMessages,
                myUid = myUid,
                isBusy = isBusy,
                chatDraft = chatDraft,
                onChatDraftChange = { chatDraft = it },
                onChallengeUserTag = { tag ->
                    prefillChallengeTag = tag
                    showChallengeDialog = true
                },
                onSendText = {
                    val trimmed = chatDraft.trim()
                    if (trimmed.isNotEmpty() && !isBusy) {
                        onSendMessage(trimmed) { chatDraft = "" }
                    }
                },
            )
        } else {
            PrivateRoomsAndInvitesPane(
                incomingInvites = incomingInvites,
                outgoingInvites = outgoingInvites,
                activePrivateRooms = activePrivateRooms,
                dealCredentialsMap = dealCredentialsMap,
                isBusy = isBusy,
                onAcceptInvite = { deal ->
                    onRespondInvite(
                        deal,
                        true,
                        { roomId -> onSelectPrivateDeal(roomId) },
                        {},
                    )
                },
                onDeclineInvite = { deal ->
                    onRespondInvite(deal, false, {}, {})
                },
                onEnterPrivateRoom = { deal ->
                    onSelectPrivateDeal(deal.id)
                },
                onOpenNewChallenge = {
                    prefillChallengeTag = ""
                    showChallengeDialog = true
                },
            )
        }
    }

    if (showChallengeDialog) {
        SendUsernameChallengeDialog(
            initialTargetTag = prefillChallengeTag,
            availableBalance = totalAvailBalance,
            isBusy = isBusy,
            onSearchUsernames = onSearchUsernames,
            onDismiss = { showChallengeDialog = false },
            onSubmit = { targetTag, cat, mode, map, fee, rules, sched ->
                onSendUsernameChallenge(targetTag, cat, mode, map, fee, rules, sched) {
                    showChallengeDialog = false
                    activeTab = 1
                }
            },
        )
    }
}

@Composable
private fun ChallengeTabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) ArenaCyan else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, if (selected) ArenaCyan else arenaColors.cardBorder),
        modifier = modifier.height(48.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color(0xFF041224) else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (selected) Color(0xFF041224) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PureGlobalChallengeChatPane(
    messages: List<MatchDealMessage>,
    myUid: String,
    isBusy: Boolean,
    chatDraft: String,
    onChatDraftChange: (String) -> Unit,
    onChallengeUserTag: (String) -> Unit,
    onSendText: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val isDark = arenaColors.isDark
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = ArenaCyan.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.3f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Text(
                text = "চ্যাটে কথা বলুন এবং কারও গেম আইডি নামের পাশে \"চ্যালেঞ্জ\" বাটনে ট্যাপ করে প্রাইভেট ১v১ রুম খুলুন।",
                style = MaterialTheme.typography.labelSmall,
                color = ArenaCyan,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }

        if (messages.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                EmptyStateCard(
                    icon = Icons.Rounded.Forum,
                    title = "লাইভ চ্যাট একদম ফ্রি!",
                    subtitle = "এখানে প্লেয়ারদের সাথে চ্যাট করুন, তারপর ইউজারনেম দিয়ে ১v১ প্রাইভেট চ্যালেঞ্জ পাঠান।",
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = messages, key = { it.id }) { msg ->
                    val isMine = msg.userId == myUid
                    PublicChatBubble(
                        message = msg,
                        isMine = isMine,
                        isDark = isDark,
                        onChallengeUserTag = onChallengeUserTag,
                    )
                }
            }
        }

        Surface(
            color = if (isDark) Color(0xE6081326) else Color.White,
            border = BorderStroke(1.dp, arenaColors.cardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = chatDraft,
                    onValueChange = { if (it.length <= 500) onChatDraftChange(it) },
                    placeholder = { Text("প্লেয়ারদের সাথে চ্যাট করুন...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("match_deal_chat_input"),
                )
                IconButton(
                    onClick = onSendText,
                    enabled = chatDraft.isNotBlank() && !isBusy,
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = if (chatDraft.isNotBlank()) ArenaOrange else Color(0xFF334155),
                            shape = RoundedCornerShape(14.dp),
                        )
                        .testTag("match_deal_chat_send_btn"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "মেসেজ পাঠান",
                        tint = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun PublicChatBubble(
    message: MatchDealMessage,
    isMine: Boolean,
    isDark: Boolean,
    onChallengeUserTag: (String) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val timeFmt = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
    val timeLabel = remember(message.createdAt) {
        message.createdAt?.toDate()?.let { timeFmt.format(it) } ?: "এখন"
    }
    val roleColor = when (message.senderRole) {
        "OWNER" -> ArenaGold
        "MOD" -> ArenaCyan
        else -> ArenaOrange
    }
    val tag = message.playerTag.ifBlank { "PLAYER" }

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
            color = when {
                isMine && isDark -> Color(0xFF0E294B)
                isMine -> Color(0xFFE0F2FE)
                isDark -> Color(0xFF0E1B34)
                else -> Color.White
            },
            border = BorderStroke(
                width = 1.dp,
                color = if (isMine) ArenaCyan.copy(alpha = 0.55f) else arenaColors.cardBorder,
            ),
            modifier = Modifier.widthIn(max = 320.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = tag,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (isMine) ArenaCyan else roleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (message.senderRole == "OWNER" || message.senderRole == "MOD") {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = roleColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, roleColor.copy(alpha = 0.5f)),
                        ) {
                            Text(
                                text = if (message.senderRole == "OWNER") "ADMIN" else "MOD",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = roleColor,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f, fill = false))
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Text(
                    text = message.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                if (!isMine && message.senderRole == "PLAYER") {
                    Surface(
                        onClick = { onChallengeUserTag(tag) },
                        shape = RoundedCornerShape(8.dp),
                        color = ArenaOrange.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ArenaOrange.copy(alpha = 0.45f)),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(Icons.Rounded.SportsKabaddi, contentDescription = null, tint = ArenaOrange, modifier = Modifier.size(14.dp))
                            Text(
                                text = "$tag-কে চ্যালেঞ্জ দিন",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ArenaOrange,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivateRoomsAndInvitesPane(
    incomingInvites: List<MatchDeal>,
    outgoingInvites: List<MatchDeal>,
    activePrivateRooms: List<MatchDeal>,
    dealCredentialsMap: Map<String, MatchDealRoomCredentials>,
    isBusy: Boolean,
    onAcceptInvite: (MatchDeal) -> Unit,
    onDeclineInvite: (MatchDeal) -> Unit,
    onEnterPrivateRoom: (MatchDeal) -> Unit,
    onOpenNewChallenge: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    val isDark = arenaColors.isDark

    if (incomingInvites.isEmpty() && outgoingInvites.isEmpty() && activePrivateRooms.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                EmptyStateCard(
                    icon = Icons.Rounded.Lock,
                    title = "কোনো প্রাইভেট ১v১ রুম বা ইনভাইট নেই",
                    subtitle = "চ্যাটে কথা বলে প্রতিপক্ষের গেম আইডি নাম দিয়ে প্রাইভেট চ্যালেঞ্জ পাঠান।",
                )
                Button(
                    onClick = onOpenNewChallenge,
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Icon(Icons.Rounded.PersonSearch, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("ইউজারনেম দিয়ে চ্যালেঞ্জ পাঠান", fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (incomingInvites.isNotEmpty()) {
            item(key = "header_incoming") {
                Text(
                    text = "আগত চ্যালেঞ্জ ইনভাইট (${incomingInvites.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = ArenaGold,
                )
            }
            items(items = incomingInvites, key = { "in_${it.id}" }) { deal ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isDark) Color(0xFF0D1E3A) else Color.White,
                    border = BorderStroke(1.2.dp, ArenaGold.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth().testTag("incoming_invite_card_${deal.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "${deal.creatorTag} আপনাকে চ্যালেঞ্জ করেছে!",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = ArenaGold,
                            )
                            Text("#${deal.dealCode}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily), color = ArenaCyan)
                        }
                        Text(
                            text = "${if (deal.gameCategory == "EFOOTBALL") "eFootball" else "Free Fire"} · ${deal.modeLabel} (${deal.mapName}) · এন্ট্রি ৳${deal.entryFee} · উইনিং ৳${deal.effectiveWinningPrize}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (deal.rulesNote.isNotBlank()) {
                            Text("রুলস: ${deal.rulesNote}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { onDeclineInvite(deal) },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ArenaRed.copy(alpha = 0.6f)),
                                modifier = Modifier.weight(0.8f).height(48.dp).testTag("decline_invite_${deal.id}"),
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = null, tint = ArenaRed, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("বাতিল", color = ArenaRed)
                            }
                            Button(
                                onClick = { onAcceptInvite(deal) },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = ArenaGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.3f).height(48.dp).testTag("accept_invite_${deal.id}"),
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("অ্যাকসেপ্ট ও প্রাইভেট রুম", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (activePrivateRooms.isNotEmpty()) {
            item(key = "header_rooms") {
                Text(
                    text = "আমার প্রাইভেট ১v১ রুমসমূহ (${activePrivateRooms.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = ArenaCyan,
                )
            }
            items(items = activePrivateRooms, key = { "room_${it.id}" }) { deal ->
                val status = deal.parsedStatus
                val statusColor = when (status) {
                    MatchDealStatus.NEGOTIATING -> ArenaCyan
                    MatchDealStatus.ADMIN_REVIEW -> ArenaGold
                    MatchDealStatus.SCHEDULED -> ArenaGreen
                    else -> ArenaOrange
                }
                val hasRoomCreds = dealCredentialsMap[deal.id]?.roomId?.isNotBlank() == true
                Surface(
                    onClick = { onEnterPrivateRoom(deal) },
                    shape = RoundedCornerShape(18.dp),
                    color = if (isDark) Color(0xFF0D1E3A) else Color.White,
                    border = BorderStroke(1.2.dp, statusColor.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth().testTag("private_room_card_${deal.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${deal.creatorTag} VS ${deal.opponentTag}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = statusColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
                            ) {
                                Text(
                                    text = status.labelBn,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = statusColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                        Text(
                            text = "#${deal.dealCode} · ${deal.modeLabel} (${deal.mapName}) · এন্ট্রি ৳${deal.entryFee} · উইনিং ৳${deal.effectiveWinningPrize}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = when {
                                    status == MatchDealStatus.SCHEDULED && hasRoomCreds -> "রুম আইডি ও পাসওয়ার্ড রেডি!"
                                    status == MatchDealStatus.ADMIN_REVIEW -> "লকড · অ্যাডমিন রুম দিচ্ছে"
                                    else -> "সেটিংস ও কনফার্ম বাকি"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = statusColor,
                            )
                            Text(
                                text = "রুমে প্রবেশ করুন →",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = ArenaCyan,
                            )
                        }
                    }
                }
            }
        }

        if (outgoingInvites.isNotEmpty()) {
            item(key = "header_outgoing") {
                Text(
                    text = "পাঠানো ইনভাইট (${outgoingInvites.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(items = outgoingInvites, key = { "out_${it.id}" }) { deal ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDark) Color(0xFF0A1730) else Color.White,
                    border = BorderStroke(1.dp, arenaColors.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "অপেক্ষায়: ${deal.opponentTag}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = "#${deal.dealCode} · ${deal.modeLabel} · এন্ট্রি ৳${deal.entryFee}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(
                            onClick = { onDeclineInvite(deal) },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ArenaRed.copy(alpha = 0.55f)),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text("উইথড্র", color = ArenaRed, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SendUsernameChallengeDialog(
    initialTargetTag: String,
    availableBalance: Long,
    isBusy: Boolean,
    onSearchUsernames: suspend (String) -> List<PublicUsernameEntry>,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, Long, String, String) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var targetTag by remember { mutableStateOf(initialTargetTag) }
    var searchResults by remember { mutableStateOf<List<PublicUsernameEntry>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    var gameCategory by remember { mutableStateOf("FREE_FIRE") }
    var modeLabel by remember { mutableStateOf("1v1 CS") }
    var mapName by remember { mutableStateOf("Bermuda") }
    var entryFeeText by remember { mutableStateOf("50") }
    var rulesNote by remember { mutableStateOf("Unlimited Gloo Wall / No Grenade / Fair Play") }
    var scheduleLabel by remember { mutableStateOf("আজ রাত ১০টা") }

    LaunchedEffect(targetTag) {
        isSearching = true
        delay(220)
        searchResults = onSearchUsernames(targetTag)
        isSearching = false
    }

    val parsedFee = entryFeeText.toLongOrNull() ?: 0L
    val pricing = MatchDealPricing.calculate(parsedFee)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .imePadding(),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ইউজারনেম দিয়ে ১v১ চ্যালেঞ্জ",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        )
                        Text(
                            text = "অ্যাকসেপ্ট করলেই আলাদা প্রাইভেট রুম খুলবে (অন্য কেউ দেখবে না)।",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "বন্ধ করুন")
                    }
                }

                OutlinedTextField(
                    value = targetTag,
                    onValueChange = { if (it.length <= 30) targetTag = it },
                    label = { Text("প্রতিপক্ষের গেম আইডি নাম (Game ID Name)") },
                    placeholder = { Text("যেমন: FF★KILLER") },
                    leadingIcon = { Icon(Icons.Rounded.PersonSearch, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (isSearching) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("challenge_target_username_input"),
                )

                if (searchResults.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        searchResults.take(10).forEach { entry ->
                            val selected = entry.gamerTag.equals(targetTag.trim(), ignoreCase = true)
                            Surface(
                                onClick = { targetTag = entry.gamerTag },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) ArenaCyan else MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, if (selected) ArenaCyan else arenaColors.cardBorder),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                    Text(
                                        text = entry.gamerTag,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) Color(0xFF041224) else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("FREE_FIRE" to "Free Fire", "EFOOTBALL" to "eFootball").forEach { (cat, label) ->
                        val active = gameCategory == cat
                        Surface(
                            onClick = {
                                gameCategory = cat
                                modeLabel = if (cat == "EFOOTBALL") "1v1 Match" else "1v1 CS"
                                mapName = if (cat == "EFOOTBALL") "eFootball Arena" else "Bermuda"
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) ArenaOrange else MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, if (active) ArenaOrange else arenaColors.cardBorder),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(label, color = if (active) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = modeLabel,
                        onValueChange = { if (it.length <= 32) modeLabel = it },
                        label = { Text("মোড") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = mapName,
                        onValueChange = { if (it.length <= 40) mapName = it },
                        label = { Text("ম্যাপ") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                OutlinedTextField(
                    value = entryFeeText,
                    onValueChange = { entryFeeText = it.filter(Char::isDigit).take(6) },
                    label = { Text("এন্ট্রি ফি (৳১০ – ৳৫০,০০০) · ব্যালেন্স ৳$availableBalance") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("challenge_fee_input"),
                )

                if (parsedFee >= 10L) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ArenaGreen.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, ArenaGreen.copy(alpha = 0.38f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "মোট পট ৳${pricing.totalPot} · অ্যাডমিন ফি (${pricing.adminPercent}%) ৳${pricing.adminCommission} · উইনার প্রাইজ ৳${pricing.winnerPrize}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ArenaGreen,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                Text("ম্যাচের সময় নির্বাচন করুন (কমপক্ষে ৫-১০ মিনিট পর)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf("৫ মিনিট পর", "১০ মিনিট পর", "১৫ মিনিট পর", "৩০ মিনিট পর", "১ ঘণ্টা পর").forEach { opt ->
                        val selected = scheduleLabel == opt
                        Surface(
                            onClick = { scheduleLabel = opt },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) ArenaOrange else MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, if (selected) ArenaOrange else arenaColors.cardBorder),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                Text(opt, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = scheduleLabel,
                    onValueChange = { if (it.length <= 60) scheduleLabel = it },
                    label = { Text("সময়") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = rulesNote,
                    onValueChange = { if (it.length <= 240) rulesNote = it },
                    label = { Text("ম্যাচ রুলস") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )

                val isBalanceInsufficient = availableBalance < parsedFee || availableBalance < 10L
                if (isBalanceInsufficient) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = arenaColors.accentRedContainer,
                        border = BorderStroke(1.2.dp, arenaColors.accentRed.copy(alpha = 0.85f)),
                        modifier = Modifier.fillMaxWidth().testTag("challenge_insufficient_balance_alert"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = arenaColors.accentRed,
                                modifier = Modifier.size(22.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "পর্যাপ্ত ব্যালেন্স নেই!",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = arenaColors.accentRed,
                                )
                                Text(
                                    text = if (availableBalance < 10L) {
                                        "আপনার অ্যাকাউন্টে মোট ব্যালেন্স ৳$availableBalance। ১v১ চ্যালেঞ্জ পাঠাতে ন্যূনতম ৳১০ ব্যালেন্স প্রয়োজন। আগে ডিপোজিট করুন।"
                                    } else {
                                        "এন্ট্রি ফি ৳$parsedFee, কিন্তু আপনার অ্যাকাউন্টে আছে ৳$availableBalance। ঘাটতি ৳${parsedFee - availableBalance}। চ্যালেঞ্জ পাঠাতে আগে ওয়ালেটে ডিপোজিট করুন।"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                val canSubmitChallenge = !isBusy &&
                    targetTag.trim().isNotEmpty() &&
                    parsedFee in 10L..50_000L &&
                    !isBalanceInsufficient &&
                    modeLabel.isNotBlank()

                Button(
                    onClick = { onSubmit(targetTag.trim(), gameCategory, modeLabel, mapName, parsedFee, rulesNote, scheduleLabel) },
                    enabled = canSubmitChallenge,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canSubmitChallenge) ArenaOrange else MaterialTheme.colorScheme.surfaceVariant,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_username_challenge_btn"),
                ) {
                    Icon(
                        imageVector = if (isBalanceInsufficient) Icons.Rounded.Lock else Icons.Rounded.SportsKabaddi,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when {
                            availableBalance < 10L -> "ব্যালেন্স নেই (ব্যালেন্স ৳$availableBalance)"
                            availableBalance < parsedFee -> "পর্যাপ্ত ব্যালেন্স নেই (ব্যালেন্স ৳$availableBalance)"
                            else -> "প্রাইভেট চ্যালেঞ্জ পাঠান"
                        },
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ChallengeArenaEmblem(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val hex = Path().apply {
            moveTo(w * 0.5f, h * 0.06f)
            lineTo(w * 0.90f, h * 0.28f)
            lineTo(w * 0.90f, h * 0.72f)
            lineTo(w * 0.5f, h * 0.94f)
            lineTo(w * 0.10f, h * 0.72f)
            lineTo(w * 0.10f, h * 0.28f)
            close()
        }
        drawPath(
            path = hex,
            brush = Brush.linearGradient(listOf(Color(0xFF0A2148), Color(0xFF061126))),
        )
        drawPath(
            path = hex,
            brush = Brush.linearGradient(listOf(ArenaCyan, ArenaGold)),
            style = Stroke(width = w * 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawLine(
            color = ArenaOrange,
            start = Offset(w * 0.30f, h * 0.68f),
            end = Offset(w * 0.70f, h * 0.30f),
            strokeWidth = w * 0.085f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = ArenaCyan,
            start = Offset(w * 0.70f, h * 0.68f),
            end = Offset(w * 0.30f, h * 0.30f),
            strokeWidth = w * 0.085f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun MatchDealEmblem(size: Dp) {
    ChallengeArenaEmblem(size = size)
}
