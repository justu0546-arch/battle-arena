package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.MatchDeal
import com.example.data.model.MatchDealPricing
import com.example.data.model.MatchDealRoomCredentials
import com.example.data.model.MatchDealStatus
import com.example.data.model.MatchParticipant
import com.example.data.model.MatchProof
import com.example.data.model.PlayerSettlementInput
import com.example.data.model.Tournament
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.ArenaCyan
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalArenaColors

@Composable
fun AdminMatchDealsTab(
    matchDeals: List<MatchDeal>,
    dealCredentialsMap: Map<String, MatchDealRoomCredentials> = emptyMap(),
    isBusy: Boolean,
    onApproveAndFixDeal: (MatchDeal, Long, String, String, String, () -> Unit) -> Unit,
    onSettleDealWinner: (MatchDeal, String, String, Long?, () -> Unit) -> Unit,
    onRefundDeal: (MatchDeal, String, () -> Unit) -> Unit,
) {
    val isDark = LocalArenaColors.current.isDark
    var filter by remember { mutableStateOf("ADMIN_REVIEW") }
    var approveTarget by remember { mutableStateOf<MatchDeal?>(null) }
    var settleTarget by remember { mutableStateOf<Pair<MatchDeal, Pair<String, String>>?>(null) }
    var refundTarget by remember { mutableStateOf<MatchDeal?>(null) }

    val reviewCount = remember(matchDeals) { matchDeals.count { it.parsedStatus == MatchDealStatus.ADMIN_REVIEW } }
    val scheduledCount = remember(matchDeals) { matchDeals.count { it.parsedStatus == MatchDealStatus.SCHEDULED } }
    val negotiatingCount = remember(matchDeals) { matchDeals.count { it.parsedStatus == MatchDealStatus.NEGOTIATING } }
    val inviteCount = remember(matchDeals) { matchDeals.count { it.parsedStatus == MatchDealStatus.PENDING_INVITE } }
    val filtered = remember(matchDeals, filter) {
        when (filter) {
            "ADMIN_REVIEW" -> matchDeals.filter { it.parsedStatus == MatchDealStatus.ADMIN_REVIEW }
            "SCHEDULED" -> matchDeals.filter { it.parsedStatus == MatchDealStatus.SCHEDULED }
            "NEGOTIATING" -> matchDeals.filter { it.parsedStatus == MatchDealStatus.NEGOTIATING }
            "PENDING_INVITE" -> matchDeals.filter { it.parsedStatus == MatchDealStatus.PENDING_INVITE }
            else -> matchDeals
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                "ADMIN_REVIEW" to "রিভিউ ($reviewCount)",
                "SCHEDULED" to "রুম ফিক্সড ($scheduledCount)",
                "NEGOTIATING" to "প্রাইভেট রুম ($negotiatingCount)",
                "PENDING_INVITE" to "ইনভাইট ($inviteCount)",
                "ALL" to "সব (${matchDeals.size})",
            ).forEach { (key, label) ->
                val active = filter == key
                Surface(
                    onClick = { filter = key },
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) ArenaCyan else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (active) ArenaCyan else LocalArenaColors.current.cardBorder),
                    modifier = Modifier.height(48.dp).testTag("admin_deal_filter_${key.lowercase()}"),
                ) {
                    Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            color = if (active) Color(0xFF041224) else MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(28.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    icon = Icons.Rounded.Handshake,
                    title = "কোনো ম্যাচ ডিল নেই",
                    subtitle = "দুই প্লেয়ার কাস্টমাইজ ও অ্যাপ্রুভ করে জয়েন করলে ডিলটি এখানে অ্যাডমিন রিভিউতে চলে আসবে।",
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items = filtered, key = { it.id }) { deal ->
                    val status = deal.parsedStatus
                    val statusColor = when (status) {
                        MatchDealStatus.ADMIN_REVIEW -> ArenaGold
                        MatchDealStatus.SCHEDULED -> ArenaGreen
                        MatchDealStatus.NEGOTIATING -> ArenaCyan
                        MatchDealStatus.PENDING_INVITE -> ArenaOrange
                        else -> ArenaRed
                    }
                    val pricing = deal.pricing
                    val effectivePrize = deal.effectiveWinningPrize

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isDark) Color(0xFF0D1E3A) else Color.White,
                        border = BorderStroke(
                            1.2.dp,
                            Brush.linearGradient(listOf(statusColor.copy(alpha = 0.7f), ArenaCyan.copy(alpha = 0.35f))),
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("admin_deal_card_${deal.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "#${deal.dealCode} · ${deal.modeLabel} (${deal.mapName})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = statusColor.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
                                ) {
                                    Text(
                                        text = status.labelBn,
                                        color = statusColor,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            // Automatic Tier Commission & Players Summary
                            PricingBreakdownCard(pricing = pricing)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("প্লেয়ার A: ${deal.creatorTag}", color = ArenaCyan, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                Text("প্লেয়ার B: ${deal.opponentTag.ifBlank { "অপেক্ষমাণ" }}", color = ArenaGold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            }
                            if (deal.rulesNote.isNotBlank()) {
                                Text("নিয়ম: ${deal.rulesNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            val creds = dealCredentialsMap[deal.id]
                            val effectiveRoomId = creds?.roomId?.ifBlank { deal.roomId } ?: deal.roomId
                            val effectiveRoomPass = creds?.roomPassword?.ifBlank { deal.roomPassword } ?: deal.roomPassword
                            if (effectiveRoomId.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Key, contentDescription = null, tint = ArenaGreen, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "Room: $effectiveRoomId · Pass: ${effectiveRoomPass.ifBlank { "None" }} · প্রাইজ ৳$effectivePrize",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                        color = ArenaGreen,
                                    )
                                }
                            }

                            if (status == MatchDealStatus.ADMIN_REVIEW) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            onClick = { approveTarget = deal },
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ArenaGold, contentColor = Color(0xFF0A1020)),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("admin_fix_deal_${deal.id}"),
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("অ্যাপ্রুভ ও পাসওয়ার্ড দিন", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelMedium)
                                        }
                                        OutlinedButton(
                                            onClick = { refundTarget = deal },
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, ArenaRed),
                                            modifier = Modifier.height(48.dp).testTag("admin_refund_deal_${deal.id}"),
                                        ) {
                                            Icon(Icons.Rounded.Undo, contentDescription = null, tint = ArenaRed, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("রিফান্ড", color = ArenaRed, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    // Direct Winner Buttons available even in ADMIN_REVIEW if needed!
                                    if (deal.opponentUid.isNotBlank()) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedButton(
                                                onClick = { settleTarget = deal to (deal.creatorUid to deal.creatorTag) },
                                                enabled = !isBusy,
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.7f)),
                                                modifier = Modifier.weight(1f).height(48.dp),
                                            ) {
                                                Text("উইনিং: ${deal.creatorTag.take(10)}", color = ArenaCyan, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            OutlinedButton(
                                                onClick = { settleTarget = deal to (deal.opponentUid to deal.opponentTag) },
                                                enabled = !isBusy,
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, ArenaGold.copy(alpha = 0.7f)),
                                                modifier = Modifier.weight(1f).height(48.dp),
                                            ) {
                                                Text("উইনিং: ${deal.opponentTag.take(10)}", color = ArenaGold, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                            } else if (status == MatchDealStatus.SCHEDULED) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            onClick = { settleTarget = deal to (deal.creatorUid to deal.creatorTag) },
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ArenaCyan, contentColor = Color(0xFF041224)),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("admin_win_a_${deal.id}"),
                                        ) {
                                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("জয়ী: ${deal.creatorTag.take(10)}", maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.ExtraBold)
                                        }
                                        Button(
                                            onClick = { settleTarget = deal to (deal.opponentUid to deal.opponentTag) },
                                            enabled = !isBusy && deal.opponentUid.isNotBlank(),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ArenaGold, contentColor = Color(0xFF0A1020)),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("admin_win_b_${deal.id}"),
                                        ) {
                                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("জয়ী: ${deal.opponentTag.take(10)}", maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        OutlinedButton(
                                            onClick = { approveTarget = deal },
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.7f)),
                                            modifier = Modifier.weight(1f).height(48.dp),
                                        ) {
                                            Text("রুম/পাসওয়ার্ড এডিট", color = ArenaCyan, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { refundTarget = deal },
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, ArenaRed),
                                            modifier = Modifier.weight(1f).height(48.dp),
                                        ) {
                                            Text("উভয়কে রিফান্ড", color = ArenaRed, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            onClick = { approveTarget = deal },
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ArenaGold, contentColor = Color(0xFF0A1020)),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("admin_fix_deal_direct_${deal.id}"),
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("অ্যাপ্রুভ ও পাসওয়ার্ড দিন", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelMedium)
                                        }
                                        OutlinedButton(
                                            onClick = { refundTarget = deal },
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, ArenaRed),
                                            modifier = Modifier.height(48.dp).testTag("admin_cancel_deal_${deal.id}"),
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = null, tint = ArenaRed, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("বাতিল", color = ArenaRed, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    if (deal.opponentUid.isNotBlank()) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedButton(
                                                onClick = { settleTarget = deal to (deal.creatorUid to deal.creatorTag) },
                                                enabled = !isBusy,
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.7f)),
                                                modifier = Modifier.weight(1f).height(48.dp),
                                            ) {
                                                Text("উইনিং: ${deal.creatorTag.take(10)}", color = ArenaCyan, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            OutlinedButton(
                                                onClick = { settleTarget = deal to (deal.opponentUid to deal.opponentTag) },
                                                enabled = !isBusy,
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, ArenaGold.copy(alpha = 0.7f)),
                                                modifier = Modifier.weight(1f).height(48.dp),
                                            ) {
                                                Text("উইনিং: ${deal.opponentTag.take(10)}", color = ArenaGold, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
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

    approveTarget?.let { deal ->
        val creds = dealCredentialsMap[deal.id]
        AdminApproveDealDialog(
            deal = deal,
            initialRoomId = creds?.roomId?.ifBlank { deal.roomId } ?: deal.roomId,
            initialRoomPass = creds?.roomPassword?.ifBlank { deal.roomPassword } ?: deal.roomPassword,
            isBusy = isBusy,
            onDismiss = { approveTarget = null },
            onConfirm = { prize, rId, rPass, sched ->
                onApproveAndFixDeal(deal, prize, rId, rPass, sched) { approveTarget = null }
            },
        )
    }

    // Editable Winner Payout Dialog -> guarantees winning prize can always be adjusted & paid, then auto-deletes deal!
    settleTarget?.let { (deal, winnerPair) ->
        var amountText by remember(deal.id, winnerPair.first) {
            mutableStateOf(deal.effectiveWinningPrize.toString())
        }
        val parsedAmount = amountText.toLongOrNull() ?: 0L
        Dialog(onDismissRequest = { settleTarget = null }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (isDark) Color(0xFF0A1730) else Color.White,
                border = BorderStroke(1.4.dp, ArenaGold),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "উইনিং দিন ও ডিল সম্পন্ন করুন",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ArenaGold,
                    )
                    Text(
                        text = "বিজয়ী: ${winnerPair.second} (ডিল #${deal.dealCode})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = ArenaCyan,
                    )
                    PricingBreakdownCard(pricing = deal.pricing)
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { raw -> amountText = raw.filter(Char::isDigit).take(6) },
                        label = { Text("উইনিং প্রাইজ (অটো ক্যালকুলেটেড, চাইলে এডিট করুন)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = LocalTextStyle.current.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.ExtraBold),
                        modifier = Modifier.fillMaxWidth().testTag("deal_winner_amount_input"),
                    )
                    Text(
                        text = "পেমেন্ট করার পর টাকা, হিস্ট্রি ও নোটিফিকেশন সেভ হয়ে ডিলটি ডিল বোর্ড থেকে অটোমেটিক মুছে যাবে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { settleTarget = null },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) { Text("না") }
                        Button(
                            onClick = {
                                onSettleDealWinner(deal, winnerPair.first, winnerPair.second, parsedAmount) {
                                    settleTarget = null
                                }
                            },
                            enabled = !isBusy && parsedAmount > 0L,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ArenaGreen, contentColor = Color(0xFF04120A)),
                            modifier = Modifier.weight(1.25f).height(48.dp).testTag("confirm_settle_deal_winner"),
                        ) { Text("৳$parsedAmount দিন", fontWeight = FontWeight.ExtraBold) }
                    }
                }
            }
        }
    }

    refundTarget?.let { deal ->
        var reason by remember { mutableStateOf("ম্যাচ বাতিল / ডিসপিউট") }
        Dialog(onDismissRequest = { refundTarget = null }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (isDark) Color(0xFF0A1730) else Color.White,
                border = BorderStroke(1.4.dp, ArenaRed),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("ডিল #${deal.dealCode} রিফান্ড ও ডিলিট", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = ArenaRed)
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it.take(100) },
                        label = { Text("কারণ") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { refundTarget = null }, modifier = Modifier.weight(1f).height(48.dp)) { Text("না") }
                        Button(
                            onClick = { onRefundDeal(deal, reason) { refundTarget = null } },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = ArenaRed, contentColor = Color.White),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) { Text("কনফার্ম", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminApproveDealDialog(
    deal: MatchDeal,
    initialRoomId: String = deal.roomId,
    initialRoomPass: String = deal.roomPassword,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Long, String, String, String) -> Unit,
) {
    val isDark = LocalArenaColors.current.isDark
    val pricing = deal.pricing
    // Auto-fills exact tier prize: <=70 -> 80%, >70 -> 75%
    var prizeText by remember(deal.id) { mutableStateOf(deal.effectiveWinningPrize.toString()) }
    var roomId by remember(deal.id, initialRoomId) { mutableStateOf(initialRoomId) }
    var roomPass by remember(deal.id, initialRoomPass) { mutableStateOf(initialRoomPass) }
    var sched by remember(deal.id) { mutableStateOf(deal.scheduleLabel.ifBlank { "শীঘ্রই শুরু হবে" }) }
    val parsedPrize = prizeText.toLongOrNull() ?: pricing.winnerPrize

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = if (isDark) Color(0xFF0A1730) else Color.White,
            border = BorderStroke(1.4.dp, ArenaGold),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(18.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "ডিল #${deal.dealCode} অ্যাপ্রুভ ও রুম পাসওয়ার্ড",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = ArenaGold,
                )
                PricingBreakdownCard(pricing = pricing)
                OutlinedTextField(
                    value = prizeText,
                    onValueChange = { raw -> prizeText = raw.filter(Char::isDigit).take(6) },
                    label = { Text("উইনিং প্রাইজ (অটো ${pricing.winnerPercent}% সেট হয়েছে)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = LocalTextStyle.current.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = roomId,
                    onValueChange = { roomId = it.take(40) },
                    label = { Text("Room ID") },
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(fontFamily = JetBrainsMonoFamily),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = roomPass,
                    onValueChange = { roomPass = it.take(40) },
                    label = { Text("Room Password") },
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(fontFamily = JetBrainsMonoFamily),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = sched,
                    onValueChange = { sched = it.take(60) },
                    label = { Text("ম্যাচের সময়") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) { Text("বাতিল") }
                    Button(
                        onClick = { onConfirm(parsedPrize, roomId, roomPass, sched) },
                        enabled = !isBusy && parsedPrize > 0L && roomId.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaGold, contentColor = Color(0xFF0A1020)),
                        modifier = Modifier.weight(1.3f).height(48.dp),
                    ) {
                        Text("পাসওয়ার্ড পাঠান", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
fun FuturisticProofIdentityBanner(
    proof: MatchProof,
    remainingText: String,
    statusColor: Color,
    statusLabel: String,
    onShowAllPlayers: (() -> Unit)? = null,
) {
    val isDark = LocalArenaColors.current.isDark
    val initial = proof.gamerTag.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) Color(0xFF071326) else Color(0xFFF1F5F9),
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(listOf(ArenaCyan.copy(alpha = 0.7f), ArenaGold.copy(alpha = 0.55f))),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(ArenaCyan, ArenaGold))),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(initial, color = Color(0xFF041224), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = proof.gamerTag.ifBlank { "অজানা প্লেয়ার" },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${proof.matchTitle.ifBlank { "ম্যাচ" }} · Slot #${proof.slotNumber} · $remainingText",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.16f),
                    border = BorderStroke(0.8.dp, statusColor.copy(alpha = 0.6f)),
                ) {
                    Text(
                        text = if (proof.rewardPaid) "৳${proof.rewardAmount} পেইড ✓" else statusLabel,
                        color = if (proof.rewardPaid) ArenaGreen else statusColor,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }
            if (onShowAllPlayers != null) {
                OutlinedButton(
                    onClick = onShowAllPlayers,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.65f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("proof_show_players_${proof.id}"),
                ) {
                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = ArenaCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("ম্যাচের সব প্লেয়ার দেখুন ও উইনার সিলেক্ট করুন", color = ArenaCyan, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
fun ProofWinnerPayoutDialog(
    proof: MatchProof,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Long, String) -> Unit,
) {
    val isDark = LocalArenaColors.current.isDark
    var amountText by remember(proof.id) { mutableStateOf("100") }
    var note by remember(proof.id) { mutableStateOf("স্ক্রিনশট ভেরিফাইড উইনার পুরস্কার") }
    val parsedAmt = amountText.toLongOrNull() ?: 0L

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = if (isDark) Color(0xFF0A1730) else Color.White,
            border = BorderStroke(1.4.dp, ArenaGold),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "অনুমোদন ও উইনিং দিন",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = ArenaGold,
                )
                Text(
                    text = "প্লেয়ার: ${proof.gamerTag} · ${proof.matchTitle}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = ArenaCyan,
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(50L, 100L, 200L, 500L).forEach { q ->
                        Surface(
                            onClick = { amountText = q.toString() },
                            shape = RoundedCornerShape(10.dp),
                            color = if (parsedAmt == q) ArenaGold.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (parsedAmt == q) ArenaGold else LocalArenaColors.current.cardBorder),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                Text("৳$q", color = if (parsedAmt == q) ArenaGold else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw -> amountText = raw.filter(Char::isDigit).take(6) },
                    label = { Text("উইনিং টাকা (৳)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = LocalTextStyle.current.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.ExtraBold),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(150) },
                    label = { Text("নোট (ঐচ্ছিক)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) { Text("বাতিল") }
                    Button(
                        onClick = { onConfirm(parsedAmt, note) },
                        enabled = !isBusy && parsedAmt > 0L,
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaGreen, contentColor = Color(0xFF04120A)),
                        modifier = Modifier.weight(1.3f).height(48.dp),
                    ) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("৳$parsedAmt দিন", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

/**
 * Full Match Player Winner Selection & Publish Dialog directly inside Admin Screenshot Proofs tab!
 * Displays ALL registered players in that match so Admin can pick winner(s), set prize/kills/rank, and publish.
 */
@Composable
fun ProofMatchPlayersPublishDialog(
    tournament: Tournament?,
    matchTitleFallback: String,
    participants: List<MatchParticipant>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onPublishWinners: (Tournament, List<PlayerSettlementInput>, () -> Unit) -> Unit,
) {
    val isDark = LocalArenaColors.current.isDark
    val selectedMap = remember(participants) { mutableStateMapOf<String, Boolean>() }
    val prizeMap = remember(participants) {
        mutableStateMapOf<String, String>().apply {
            participants.forEach { put(it.userId, it.paidAmount.takeIf { amt -> amt > 0L }?.toString() ?: "") }
        }
    }
    val killsMap = remember(participants) {
        mutableStateMapOf<String, String>().apply {
            participants.forEach { put(it.userId, it.paidKills.toString()) }
        }
    }
    val rankMap = remember(participants) {
        mutableStateMapOf<String, String>().apply {
            participants.forEach { put(it.userId, it.paidRank.takeIf { r -> r in 1..5 }?.toString() ?: "") }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = if (isDark) Color(0xFF0A1730) else Color.White,
            border = BorderStroke(1.3.dp, ArenaCyan),
            modifier = Modifier.fillMaxWidth().padding(14.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ম্যাচের সব প্লেয়ার (${participants.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = ArenaCyan,
                        )
                        Text(
                            text = tournament?.title ?: matchTitleFallback,
                            style = MaterialTheme.typography.labelSmall,
                            color = ArenaGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "বন্ধ করুন", tint = MaterialTheme.colorScheme.onSurface)
                    }
                }

                if (participants.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                        Text("এই ম্যাচের প্লেয়ার তালিকা লোড হচ্ছে অথবা কোনো প্লেয়ার নেই।", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(340.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(items = participants, key = { it.userId }) { p ->
                            val isSelected = selectedMap[p.userId] == true
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) ArenaGreen.copy(alpha = 0.12f) else if (isDark) Color(0xFF061326) else Color(0xFFF1F5F9),
                                border = BorderStroke(1.dp, if (isSelected) ArenaGreen else LocalArenaColors.current.cardBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Checkbox(
                                            checked = isSelected && !p.settled,
                                            enabled = !p.settled,
                                            onCheckedChange = { selectedMap[p.userId] = it },
                                            colors = CheckboxDefaults.colors(checkedColor = ArenaGreen),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = p.gamerTag.ifBlank { "PLAYER" },
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                text = "Slot #${p.slotNumber}${if (p.settled) " · পেইড ৳${p.paidAmount} ✓" else ""}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (p.settled) ArenaGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    if (isSelected && !p.settled) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedTextField(
                                                value = rankMap[p.userId].orEmpty(),
                                                onValueChange = { rankMap[p.userId] = it.filter(Char::isDigit).take(1) },
                                                label = { Text("Rank") },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                modifier = Modifier.weight(0.8f),
                                            )
                                            OutlinedTextField(
                                                value = killsMap[p.userId].orEmpty(),
                                                onValueChange = { killsMap[p.userId] = it.filter(Char::isDigit).take(3) },
                                                label = { Text("Kills") },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                modifier = Modifier.weight(0.8f),
                                            )
                                            OutlinedTextField(
                                                value = prizeMap[p.userId].orEmpty(),
                                                onValueChange = { prizeMap[p.userId] = it.filter(Char::isDigit).take(6) },
                                                label = { Text("উইনিং ৳") },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                modifier = Modifier.weight(1.3f),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                val readyInputs = participants
                    .filter { selectedMap[it.userId] == true && !it.settled }
                    .mapNotNull { p ->
                        val prize = prizeMap[p.userId]?.toLongOrNull() ?: 0L
                        val kills = killsMap[p.userId]?.toLongOrNull() ?: 0L
                        val rank = rankMap[p.userId]?.toIntOrNull()?.coerceIn(0, 5) ?: 0
                        if (prize > 0L || kills > 0L) {
                            PlayerSettlementInput(
                                userId = p.userId,
                                gamerTag = p.gamerTag,
                                kills = kills,
                                rankPosition = rank,
                                rankPrize = prize,
                                killBonusOverride = 0L,
                            )
                        } else null
                    }
                val totalToPay = readyInputs.sumOf { it.rankPrize }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("বাতিল")
                    }
                    Button(
                        onClick = {
                            if (tournament != null && readyInputs.isNotEmpty()) {
                                onPublishWinners(tournament, readyInputs) { onDismiss() }
                            }
                        },
                        enabled = !isBusy && tournament != null && readyInputs.isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaGreen, contentColor = Color(0xFF04120A)),
                        modifier = Modifier.weight(1.4f).height(48.dp).testTag("proof_publish_winners_button"),
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("পাবলিশ (${readyInputs.size} · ৳$totalToPay)", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
internal fun PricingBreakdownCard(pricing: MatchDealPricing) {
    val isDark = LocalArenaColors.current.isDark
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isDark) Color(0xFF071327) else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("এন্ট্রি (প্রতিজন)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("৳${pricing.entryFee}", fontWeight = FontWeight.Bold, color = ArenaCyan, style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("মোট প্রাইজ পুল", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("৳${pricing.totalPot}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily))
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("উইনিং (${pricing.adminPercent}% ফি)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("৳${pricing.winnerPrize}", fontWeight = FontWeight.ExtraBold, color = ArenaGreen, style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily))
            }
        }
    }
}
