package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MatchResultCalculator
import com.example.ui.theme.ArenaCyan
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun MatchWinnersLeaderboardCard(
    rows: List<MatchResultCalculator.MatchResultRow>,
    isBrMode: Boolean,
    isEFootball: Boolean,
    currentUserId: String?,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val goldAccent = Color(0xFFF59E0B)
    val deepGoldBorder = if (isDark) Color(0xFFB47812) else Color(0xFFD97706)
    val cardGradient = if (isDark) {
        Brush.verticalGradient(
            listOf(
                Color(0xFF332308),
                Color(0xFF17161B),
                Color(0xFF0C1220),
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0xFFFFF8EB),
                Color(0xFFFFFFFF),
            )
        )
    }
    val primaryInk = if (isDark) Color.White else Color(0xFF0F172A)
    val secondaryInk = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val dividerColor = if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val hasAnyPayout = rows.any { it.reward > 0L }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.3.dp, deepGoldBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("detail_public_scoreboard_card"),
    ) {
        Column(
            modifier = Modifier
                .background(cardGradient)
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header: Trophy + WINNERS & LEADERBOARD + PAID OUT badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(goldAccent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = goldAccent,
                        modifier = Modifier.size(21.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WINNERS & LEADERBOARD",
                        color = if (isDark) goldAccent else Color(0xFFB45309),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Official Match Results & Prize Distribution",
                        color = secondaryInk,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (hasAnyPayout) Color(0xFF0A2E20) else Color(0xFF1E293B),
                    border = BorderStroke(
                        1.dp,
                        if (hasAnyPayout) Color(0xFF16A34A) else Color(0xFF475569),
                    ),
                ) {
                    Text(
                        text = if (hasAnyPayout) "PAID OUT" else "PUBLISHED",
                        color = if (hasAnyPayout) Color(0xFF22C55E) else Color(0xFFCBD5E1),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.4.sp,
                        ),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            HorizontalDivider(color = goldAccent.copy(alpha = 0.25f), thickness = 1.dp)

            // Podium Section: BR shows Top-3 Podium (#2 Left | #1 Center Gold | #3 Right),
            // while CS / 1v1 / 2v2 / eFootball shows Winner (#1) vs Opponent (#2) Duel Podium.
            if (rows.isNotEmpty()) {
                if (isBrMode) {
                    BrTopThreePodium(
                        rows = rows,
                        isEFootball = isEFootball,
                        isDark = isDark,
                        primaryInk = primaryInk,
                    )
                } else {
                    CsDuelPodium(
                        rows = rows,
                        isEFootball = isEFootball,
                        isDark = isDark,
                        primaryInk = primaryInk,
                    )
                }
            }

            HorizontalDivider(color = dividerColor, thickness = 1.dp)

            // Complete Normal Player Rows (ALL joined players: Winners + Kill Earners + 0-kill players)
            Column(modifier = Modifier.fillMaxWidth()) {
                rows.forEachIndexed { idx, row ->
                    val displayRankNum = if (row.rank > 0) row.rank else idx + 1
                    val isTopWinner = row.rank == 1
                    val isMine = !currentUserId.isNullOrBlank() && row.userId == currentUserId
                    val rankTint = when (row.rank) {
                        1 -> goldAccent
                        2 -> if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569)
                        3 -> ArenaOrange
                        else -> secondaryInk
                    }
                    val statLabel = if (isEFootball) {
                        "${row.kills} Goals"
                    } else {
                        "${row.kills} Kills"
                    }
                    val rankSubtitle = when {
                        row.rank == 1 -> if (isBrMode) "Rank #1 · Booyah" else "Rank #1 · Winner"
                        row.rank > 0 -> "Rank #${row.rank}"
                        else -> "Slot #${row.slotNumber}"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isMine) {
                                    Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF10B981).copy(alpha = if (isDark) 0.14f else 0.10f))
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 6.dp, vertical = 10.dp)
                            .testTag("leaderboard_row_${row.key}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "#$displayRankNum",
                            color = rankTint,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = if (isTopWinner) FontWeight.ExtraBold else FontWeight.Bold,
                            ),
                            modifier = Modifier.widthIn(min = 36.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = row.displayName,
                                    color = if (isTopWinner && isDark) Color(0xFFFDE68A) else primaryInk,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                if (isMine) {
                                    Surface(
                                        shape = RoundedCornerShape(5.dp),
                                        color = Color(0xFF10B981).copy(alpha = 0.2f),
                                    ) {
                                        Text(
                                            text = "আপনি",
                                            color = Color(0xFF10B981),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = rankSubtitle,
                                color = secondaryInk,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isDark) Color(0xFF182032) else Color(0xFFF1F5F9),
                            border = BorderStroke(1.dp, if (isDark) Color(0xFF28344E) else Color(0xFFCBD5E1)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CrossedSwordsMiniIcon(
                                    tint = if (row.kills > 0L) ArenaOrange else secondaryInk,
                                    modifier = Modifier.size(12.dp),
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = statLabel,
                                    color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                    ),
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "৳${row.reward}",
                            color = if (row.reward > 0L) {
                                if (isDark) Color(0xFF22C55E) else Color(0xFF15803D)
                            } else {
                                secondaryInk
                            },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            textAlign = TextAlign.End,
                            modifier = Modifier.widthIn(min = 44.dp),
                        )
                    }

                    if (idx < rows.lastIndex) {
                        HorizontalDivider(color = dividerColor.copy(alpha = 0.7f), thickness = 0.7.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun BrTopThreePodium(
    rows: List<MatchResultCalculator.MatchResultRow>,
    isEFootball: Boolean,
    isDark: Boolean,
    primaryInk: Color,
) {
    val first = rows.getOrNull(0)
    val second = rows.getOrNull(1)
    val third = rows.getOrNull(2)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        if (second != null) {
            PodiumPlayerCard(
                row = second,
                place = 2,
                isEFootball = isEFootball,
                isDark = isDark,
                primaryInk = primaryInk,
                elevated = false,
                modifier = Modifier.weight(1f),
            )
        }
        if (first != null) {
            PodiumPlayerCard(
                row = first,
                place = 1,
                isEFootball = isEFootball,
                isDark = isDark,
                primaryInk = primaryInk,
                elevated = true,
                modifier = Modifier.weight(1.08f),
            )
        }
        if (third != null) {
            PodiumPlayerCard(
                row = third,
                place = 3,
                isEFootball = isEFootball,
                isDark = isDark,
                primaryInk = primaryInk,
                elevated = false,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CsDuelPodium(
    rows: List<MatchResultCalculator.MatchResultRow>,
    isEFootball: Boolean,
    isDark: Boolean,
    primaryInk: Color,
) {
    val winner = rows.getOrNull(0)
    val runnerUp = rows.getOrNull(1)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (winner != null) {
            PodiumPlayerCard(
                row = winner,
                place = 1,
                isEFootball = isEFootball,
                isDark = isDark,
                primaryInk = primaryInk,
                elevated = true,
                badgeLabel = "WINNER",
                modifier = Modifier.weight(1f),
            )
        }
        if (runnerUp != null) {
            Surface(
                shape = CircleShape,
                color = if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0),
                border = BorderStroke(1.dp, ArenaOrange.copy(alpha = 0.6f)),
                modifier = Modifier.size(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "VS",
                        color = ArenaOrange,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ChakraPetchFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                    )
                }
            }
            PodiumPlayerCard(
                row = runnerUp,
                place = 2,
                isEFootball = isEFootball,
                isDark = isDark,
                primaryInk = primaryInk,
                elevated = false,
                badgeLabel = "2ND PLACE",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PodiumPlayerCard(
    row: MatchResultCalculator.MatchResultRow,
    place: Int,
    isEFootball: Boolean,
    isDark: Boolean,
    primaryInk: Color,
    elevated: Boolean,
    badgeLabel: String? = null,
    modifier: Modifier = Modifier,
) {
    val (cardBg, borderColor, iconBg, iconTint, nameTint, iconVector) = when (place) {
        1 -> PodiumPalette(
            cardBg = if (isDark) Color(0xFF342407) else Color(0xFFFEF3C7),
            borderColor = Color(0xFFF59E0B),
            iconBg = Color(0xFFF59E0B),
            iconTint = Color.White,
            nameTint = if (isDark) Color(0xFFFBBF24) else Color(0xFF92400E),
            iconVector = Icons.Rounded.WorkspacePremium,
        )
        2 -> PodiumPalette(
            cardBg = if (isDark) Color(0xFF202533) else Color(0xFFF1F5F9),
            borderColor = if (isDark) Color(0xFF475569) else Color(0xFF94A3B8),
            iconBg = Color(0xFF94A3B8),
            iconTint = Color.White,
            nameTint = primaryInk,
            iconVector = Icons.Rounded.Star,
        )
        else -> PodiumPalette(
            cardBg = if (isDark) Color(0xFF291811) else Color(0xFFFFEDD5),
            borderColor = Color(0xFFC2410C),
            iconBg = Color(0xFFEA580C),
            iconTint = Color.White,
            nameTint = if (isDark) Color(0xFFFDBA74) else Color(0xFF9A3412),
            iconVector = Icons.Rounded.MilitaryTech,
        )
    }

    val killColor = when (place) {
        1 -> if (isDark) Color(0xFFF59E0B) else Color(0xFFB45309)
        3 -> if (isDark) Color(0xFFFB923C) else Color(0xFFC2410C)
        else -> if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = cardBg,
        border = BorderStroke(if (elevated) 1.5.dp else 1.dp, borderColor),
        modifier = modifier.heightIn(min = if (elevated) 138.dp else 120.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = if (elevated) 14.dp else 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (badgeLabel != null) {
                Text(
                    text = badgeLabel,
                    color = nameTint,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp,
                    ),
                )
                Spacer(Modifier.height(4.dp))
            }
            Box(
                modifier = Modifier
                    .size(if (elevated) 40.dp else 34.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = "Rank #$place",
                    tint = iconTint,
                    modifier = Modifier.size(if (elevated) 22.dp else 19.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = row.displayName,
                color = nameTint,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (elevated) 13.sp else 12.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                CrossedSwordsMiniIcon(
                    tint = if (row.kills > 0L) ArenaCyan else killColor,
                    modifier = Modifier.size(11.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "${row.kills} ${if (isEFootball) "Goals" else "Kills"}",
                    color = killColor,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "৳${row.reward}",
                color = if (row.reward > 0L) {
                    if (isDark) Color(0xFF22C55E) else Color(0xFF15803D)
                } else {
                    killColor
                },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (elevated) 17.sp else 15.sp,
                ),
            )
        }
    }
}

private data class PodiumPalette(
    val cardBg: Color,
    val borderColor: Color,
    val iconBg: Color,
    val iconTint: Color,
    val nameTint: Color,
    val iconVector: ImageVector,
)

@Composable
private fun CrossedSwordsMiniIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = (w * 0.14f).coerceAtLeast(1.4f)
        // Blade 1 (bottom-left to top-right)
        drawLine(
            color = tint,
            start = Offset(w * 0.16f, h * 0.84f),
            end = Offset(w * 0.86f, h * 0.14f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        // Guard 1
        drawLine(
            color = tint,
            start = Offset(w * 0.18f, h * 0.60f),
            end = Offset(w * 0.40f, h * 0.82f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        // Blade 2 (bottom-right to top-left)
        drawLine(
            color = tint,
            start = Offset(w * 0.84f, h * 0.84f),
            end = Offset(w * 0.14f, h * 0.14f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        // Guard 2
        drawLine(
            color = tint,
            start = Offset(w * 0.82f, h * 0.60f),
            end = Offset(w * 0.60f, h * 0.82f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}
