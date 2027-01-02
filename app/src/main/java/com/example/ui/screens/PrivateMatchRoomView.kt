package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ChallengePrivateMessage
import com.example.data.model.MatchDeal
import com.example.data.model.MatchDealPricing
import com.example.data.model.MatchDealRoomCredentials
import com.example.data.model.MatchDealStatus
import com.example.data.model.UserProfile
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
internal fun PrivateMatchRoomView(
    deal: MatchDeal,
    profile: UserProfile?,
    roomMessages: List<ChallengePrivateMessage>,
    credentials: MatchDealRoomCredentials?,
    isBusy: Boolean,
    onExitRoom: () -> Unit,
    onCopyToast: (String) -> Unit,
    onOpenVideoReport: (String) -> Unit,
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
    onSendPrivateMessage: (String, () -> Unit) -> Unit,
) {
    BackHandler(onBack = onExitRoom)

    val arenaColors = LocalArenaColors.current
    val isDark = arenaColors.isDark
    val clipboard = LocalClipboardManager.current
    val myUid = profile?.userId.orEmpty()
    val totalAvailBalance = (profile?.balance ?: 0L) + (profile?.winningBalance ?: 0L)
    val status = deal.parsedStatus
    val pricing = deal.pricing
    val isCreator = deal.creatorUid == myUid
    val isOpponent = deal.opponentUid == myUid
    val iApproved = (isCreator && deal.hasCreatorApprovedCurrent) || (isOpponent && deal.hasOpponentApprovedCurrent)
    val canApprove = status == MatchDealStatus.NEGOTIATING && (isCreator || isOpponent) && !iApproved

    var showCustomizeDialog by remember(deal.id) { mutableStateOf(false) }
    var showConfirmApprove by remember(deal.id) { mutableStateOf(false) }
    var msgDraft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(roomMessages.size) {
        if (roomMessages.isNotEmpty()) {
            listState.animateScrollToItem(roomMessages.lastIndex)
        }
    }

    val statusColor = when (status) {
        MatchDealStatus.NEGOTIATING -> ArenaCyan
        MatchDealStatus.ADMIN_REVIEW -> ArenaGold
        MatchDealStatus.SCHEDULED -> ArenaGreen
        else -> ArenaOrange
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(isDark)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
    ) {
        // Private Room Top Header
        Surface(
            shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
            color = if (isDark) Color(0xE007142B) else Color.White,
            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = onExitRoom,
                    modifier = Modifier.testTag("private_room_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "রুম থেকে বের হন",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        LivePulseDot(color = statusColor)
                        Text(
                            text = "প্রাইভেট ১v১ রুম · #${deal.dealCode}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = "${deal.creatorTag} VS ${deal.opponentTag} · ব্যালেন্স ৳$totalAvailBalance",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = ArenaGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = statusColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = statusColor, modifier = Modifier.size(12.dp))
                        Text(
                            text = status.labelBn,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            color = statusColor,
                        )
                    }
                }
            }
        }

        // Scrollable Match Details + Private 1v1 Chat
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "room_overview_card") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isDark) Color(0xFF0D1E3A) else Color.White,
                    border = BorderStroke(1.2.dp, Brush.linearGradient(listOf(statusColor.copy(alpha = 0.7f), ArenaCyan.copy(alpha = 0.4f)))),
                    modifier = Modifier.fillMaxWidth().testTag("private_room_overview_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // VS Banner (Game ID Names ONLY — no UIDs)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (isDark) Color(0xFF081427) else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("প্লেয়ার ১", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = deal.creatorTag.ifBlank { "Player 1" },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ArenaCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = ArenaOrange.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, ArenaOrange.copy(alpha = 0.6f)),
                            ) {
                                Text(
                                    text = "VS",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ArenaOrange,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text("প্লেয়ার ২", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = deal.opponentTag.ifBlank { "Player 2" },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ArenaGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        // Game & Prize metrics
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            PrivateStatBox(
                                label = "এন্ট্রি / জন",
                                value = "৳${deal.entryFee}",
                                accent = ArenaOrange,
                                modifier = Modifier.weight(1f),
                            )
                            PrivateStatBox(
                                label = "উইনিং (${pricing.winnerPercent}%)",
                                value = "৳${deal.effectiveWinningPrize}",
                                accent = ArenaGreen,
                                modifier = Modifier.weight(1f),
                            )
                            PrivateStatBox(
                                label = "অ্যাডমিন ফি",
                                value = "${pricing.adminPercent}%",
                                accent = ArenaGold,
                                modifier = Modifier.weight(0.9f),
                            )
                        }

                        Text(
                            text = "${if (deal.gameCategory == "EFOOTBALL") "eFootball" else "Free Fire"} · ${deal.modeLabel} (${deal.mapName})",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ArenaCyan, modifier = Modifier.size(14.dp))
                            Text(
                                text = "সময়: ${deal.scheduleLabel.ifBlank { "অ্যাডমিন সময় ফিক্স করবে" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (deal.rulesNote.isNotBlank()) {
                            Text(
                                text = "রুলস: ${deal.rulesNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        // Status-specific Locked & Admin-controlled panel
                        when (status) {
                            MatchDealStatus.NEGOTIATING -> {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ArenaCyan.copy(alpha = 0.10f),
                                    border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Text(
                                            text = "দুজনের চূড়ান্ত সম্মতি (কনফার্ম করলে সাথে সাথে ৳${deal.entryFee} কাটবে ও ম্যাচ লক হবে)",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = ArenaCyan,
                                        )
                                        ApprovalBadgeRow(deal.creatorTag, deal.hasCreatorApprovedCurrent)
                                        ApprovalBadgeRow(deal.opponentTag, deal.hasOpponentApprovedCurrent)
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = { showCustomizeDialog = true },
                                        enabled = !isBusy,
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("private_room_edit_btn"),
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("সেটিংস বদলান", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                                    }
                                    Button(
                                        onClick = { showConfirmApprove = true },
                                        enabled = !isBusy && canApprove,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (canApprove) ArenaGreen else Color(0xFF334155),
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp),
                                        modifier = Modifier.weight(1.25f).height(48.dp).testTag("private_room_confirm_btn"),
                                    ) {
                                        Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = if (iApproved) "অপোনেন্টের অপেক্ষায়" else "কনফার্ম ও পে (৳${deal.entryFee})",
                                            maxLines = 1,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        )
                                    }
                                }

                                Text(
                                    text = "ম্যাচ তৈরি হলে কেউ আর ডিলিট করতে পারবে না — শুধুমাত্র অ্যাডমিন পরিচালনা ও পেমেন্ট নিয়ন্ত্রণ করবেন।",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArenaGold,
                                )
                            }

                            MatchDealStatus.ADMIN_REVIEW -> {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isDark) Color(0xFF09172E) else Color(0xFFF0FDF4),
                                    border = BorderStroke(1.2.dp, ArenaGold),
                                    modifier = Modifier.fillMaxWidth().testTag("deal_escrow_locked_banner"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = ArenaGold, modifier = Modifier.size(20.dp))
                                                Text(
                                                    text = "১v১ ম্যাচ নিশ্চিত ও লকড!",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = ArenaGold,
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = ArenaGreen.copy(alpha = 0.16f),
                                                border = BorderStroke(1.dp, ArenaGreen.copy(alpha = 0.5f)),
                                            ) {
                                                Text(
                                                    text = "ESCROW PAID ✓",
                                                    color = ArenaGreen,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                        Text(
                                            text = "দুজনের অ্যাকাউন্ট থেকেই ৳${deal.entryFee} কাটা হয়েছে (মোট পট ৳${deal.pricing.totalPot})। ম্যাচটি অ্যাডমিন প্যানেলে পাঠানো হয়েছে — অ্যাডমিন এখন রুম আইডি ও পাসওয়ার্ড বসাচ্ছেন।",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = ArenaCyan.copy(alpha = 0.12f),
                                            border = BorderStroke(0.8.dp, ArenaCyan.copy(alpha = 0.4f)),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                LivePulseDot(color = ArenaCyan)
                                                Text(
                                                    text = "অ্যাডমিন পাসওয়ার্ড দেওয়ার সাথে সাথে এখানে ভেসে উঠবে ও নোটিফিকেশন পাবেন।",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ArenaCyan,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            MatchDealStatus.SCHEDULED -> {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ArenaGreen.copy(alpha = 0.13f),
                                    border = BorderStroke(1.dp, ArenaGreen.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Rounded.Key, contentDescription = null, tint = ArenaGreen, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = "রুম আইডি ও পাসওয়ার্ড রেডি (শুধু আপনারা ২ জন)",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = ArenaGreen,
                                            )
                                        }
                                        val liveRoomId = credentials?.roomId.orEmpty().ifBlank { deal.roomId }
                                        val livePass = credentials?.roomPassword.orEmpty().ifBlank { deal.roomPassword }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    if (liveRoomId.isNotBlank()) {
                                                        clipboard.setText(AnnotatedString(liveRoomId))
                                                        onCopyToast("Room ID কপি হয়েছে: $liveRoomId")
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp),
                                                modifier = Modifier.weight(1f).height(48.dp),
                                            ) {
                                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = "ID: ${liveRoomId.ifBlank { "..." }}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    if (livePass.isNotBlank()) {
                                                        clipboard.setText(AnnotatedString(livePass))
                                                        onCopyToast("Password কপি হয়েছে")
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp),
                                                modifier = Modifier.weight(1f).height(48.dp),
                                            ) {
                                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = "Pass: ${livePass.ifBlank { "None" }}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = { onOpenVideoReport(deal.dealCode) },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, ArenaRed.copy(alpha = 0.6f)),
                                            modifier = Modifier.fillMaxWidth().height(48.dp),
                                        ) {
                                            Icon(Icons.Rounded.Flag, contentDescription = null, tint = ArenaRed, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("কোনো সমস্যা? ১৫ সেকেন্ডের ভিডিও রিপোর্ট দিন", color = ArenaRed, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                        }
                                    }
                                }
                            }

                            else -> Unit
                        }
                    }
                }
            }

            item(key = "private_chat_header") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = ArenaCyan, modifier = Modifier.size(14.dp))
                    Text(
                        text = "প্রাইভেট ১v১ চ্যাট (শুধু ${deal.creatorTag} ও ${deal.opponentTag})",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ArenaCyan,
                    )
                }
            }

            if (roomMessages.isEmpty()) {
                item(key = "private_chat_empty") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) Color(0xFF0A1730) else Color.White,
                        border = BorderStroke(1.dp, arenaColors.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "নিচে মেসেজ লিখে ম্যাচের ফাইনাল সেটিংস ও সময় নিয়ে দুজনে কথা বলুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(items = roomMessages, key = { it.id }) { msg ->
                    val isMine = msg.userId == myUid
                    PrivateRoomMessageBubble(
                        message = msg,
                        isMine = isMine,
                        isDark = isDark,
                    )
                }
            }
        }

        // Private Room Chat Composer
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
                    value = msgDraft,
                    onValueChange = { if (it.length <= 500) msgDraft = it },
                    placeholder = { Text("প্রাইভেট রুমে মেসেজ লিখুন...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("private_room_chat_input"),
                )
                IconButton(
                    onClick = {
                        val trimmed = msgDraft.trim()
                        if (trimmed.isNotEmpty() && !isBusy) {
                            onSendPrivateMessage(trimmed) { msgDraft = "" }
                        }
                    },
                    enabled = msgDraft.isNotBlank() && !isBusy,
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = if (msgDraft.isNotBlank()) ArenaCyan else Color(0xFF334155),
                            shape = RoundedCornerShape(14.dp),
                        )
                        .testTag("private_room_send_btn"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "মেসেজ পাঠান",
                        tint = if (msgDraft.isNotBlank()) Color(0xFF041224) else Color.White,
                    )
                }
            }
        }
    }

    if (showCustomizeDialog) {
        CustomizePrivateDealDialog(
            initialDeal = deal,
            isBusy = isBusy,
            onDismiss = { showCustomizeDialog = false },
            onSave = { cat, mode, map, fee, rules, sched ->
                onUpdateDealTerms(deal, cat, mode, map, fee, rules, sched) {
                    showCustomizeDialog = false
                }
            },
        )
    }

    if (showConfirmApprove) {
        DealApprovalConfirmDialog(
            deal = deal,
            onDismiss = { showConfirmApprove = false },
            onConfirm = {
                onApproveDeal(deal) {
                    showConfirmApprove = false
                }
            },
        )
    }
}

@Composable
private fun PrivateStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.38f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, fontFamily = JetBrainsMonoFamily), color = accent, maxLines = 1)
        }
    }
}

@Composable
private fun ApprovalBadgeRow(tag: String, approved: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = if (approved) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
            contentDescription = null,
            tint = if (approved) ArenaGreen else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = "${tag.ifBlank { "Player" }}: ${if (approved) "কনফার্ম করেছে" else "কনফার্ম বাকি"}",
            style = MaterialTheme.typography.labelSmall,
            color = if (approved) ArenaGreen else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PrivateRoomMessageBubble(
    message: ChallengePrivateMessage,
    isMine: Boolean,
    isDark: Boolean,
) {
    val arenaColors = LocalArenaColors.current
    val timeFmt = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
    val timeLabel = remember(message.createdAt) {
        message.createdAt?.toDate()?.let { timeFmt.format(it) } ?: "এখন"
    }
    val roleColor = when (message.senderRole) {
        "OWNER" -> ArenaGold
        "MOD" -> ArenaCyan
        else -> if (isMine) ArenaCyan else ArenaOrange
    }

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
                isDark -> Color(0xFF101C34)
                else -> Color.White
            },
            border = BorderStroke(1.dp, if (isMine) ArenaCyan.copy(alpha = 0.5f) else arenaColors.cardBorder),
            modifier = Modifier.widthIn(max = 310.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = message.playerTag.ifBlank { "PLAYER" },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = roleColor,
                    )
                    if (message.senderRole == "OWNER" || message.senderRole == "MOD") {
                        Text(
                            text = if (message.senderRole == "OWNER") "ADMIN" else "MOD",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = roleColor,
                        )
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
            }
        }
    }
}

@Composable
private fun CustomizePrivateDealDialog(
    initialDeal: MatchDeal,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Long, String, String) -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var gameCategory by remember { mutableStateOf(initialDeal.gameCategory.ifBlank { "FREE_FIRE" }) }
    var modeLabel by remember { mutableStateOf(initialDeal.modeLabel.ifBlank { "1v1 CS" }) }
    var mapName by remember { mutableStateOf(initialDeal.mapName.ifBlank { "Bermuda" }) }
    var entryFeeText by remember { mutableStateOf(initialDeal.entryFee.coerceAtLeast(10L).toString()) }
    var rulesNote by remember { mutableStateOf(initialDeal.rulesNote) }
    var scheduleLabel by remember { mutableStateOf(initialDeal.scheduleLabel.ifBlank { "আজ রাত ১০টা" }) }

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
                    Text(
                        text = "১v১ ম্যাচ সেটিংস পরিবর্তন",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "বন্ধ করুন")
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

                OutlinedTextField(
                    value = modeLabel,
                    onValueChange = { if (it.length <= 32) modeLabel = it },
                    label = { Text("মোড") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = mapName,
                    onValueChange = { if (it.length <= 40) mapName = it },
                    label = { Text("ম্যাপ / স্টেডিয়াম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = entryFeeText,
                    onValueChange = { entryFeeText = it.filter(Char::isDigit).take(6) },
                    label = { Text("এন্ট্রি ফি (৳১০ – ৳৫০,০০০)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (parsedFee >= 10L) {
                    Text(
                        text = "মোট পট: ৳${pricing.totalPot} · অ্যাডমিন ফি (${pricing.adminPercent}%): ৳${pricing.adminCommission} · উইনিং প্রাইজ: ৳${pricing.winnerPrize}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ArenaGreen,
                    )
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
                    label = { Text("ম্যাচের সময়") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = rulesNote,
                    onValueChange = { if (it.length <= 240) rulesNote = it },
                    label = { Text("ম্যাচ রুলস") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )

                Button(
                    onClick = { onSave(gameCategory, modeLabel, mapName, parsedFee, rulesNote, scheduleLabel) },
                    enabled = !isBusy && parsedFee in 10L..50_000L && modeLabel.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                ) {
                    Text("সেটিংস সেভ করুন", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DealApprovalConfirmDialog(
    deal: MatchDeal,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val pricing = deal.pricing
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, ArenaGold.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = ArenaGold)
                    Text("ম্যাচ কনফার্ম ও পেমেন্ট নিশ্চিত করুন", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
                }
                Text(
                    text = "ডিল #${deal.dealCode} (${deal.creatorTag} vs ${deal.opponentTag}) · ${deal.modeLabel} · এন্ট্রি ৳${deal.entryFee}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ArenaRed.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, ArenaRed.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "গুরুত্বপূর্ণ নিয়ম:",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = ArenaRed,
                        )
                        Text(
                            text = "• দুজন কনফার্ম করলে সাথে সাথে দুজনের ওয়ালেট থেকে ৳${deal.entryFee} কাটা হবে এবং ম্যাচ লক হয়ে অ্যাডমিনের কাছে চলে যাবে।\n• ম্যাচ ক্রিয়েট হয়ে গেলে ইউজার আর ম্যাচ ডিলিট বা বাতিল করতে পারবে না।\n• উইনিং প্রাইজ ৳${pricing.winnerPrize} (${pricing.adminPercent}% অ্যাডমিন ফি)। অ্যাডমিন রুম আইডি/পাসওয়ার্ড ও উইনিং দেবেন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("ফিরে যান")
                    }
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaGreen),
                        modifier = Modifier.weight(1.2f).height(48.dp).testTag("deal_confirm_lock_btn"),
                    ) {
                        Text("কনফার্ম ও পে করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
