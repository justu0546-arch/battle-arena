package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Size
import com.example.R
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import com.example.data.ArenaCatalog
import com.example.data.LocalArenaLanguage
import com.example.data.arenaStr
import com.example.data.localizedLabel
import com.example.data.model.ArenaNotification
import com.example.data.model.BottomNavTab
import com.example.data.model.PaymentChannel
import com.example.data.model.TournamentStatus
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import com.example.ui.theme.ArenaCyan
import com.example.ui.theme.ArenaCyberBottom
import com.example.ui.theme.ArenaCyberMid
import com.example.ui.theme.ArenaCyberTop
import com.example.ui.theme.ArenaElectricBlue
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaMagenta
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.ArenaViolet
import com.example.ui.theme.BkashPink
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalArenaColors
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.RajdhaniFamily
import com.example.ui.theme.RocketPurple
import com.example.ui.theme.RussoOneFamily
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.delay

fun Modifier.arenaCyberBackdrop(isDark: Boolean): Modifier = this.drawWithCache {
    val w = size.width
    val h = size.height
    val baseGradient = Brush.verticalGradient(
        if (isDark) {
            listOf(ArenaCyberTop, ArenaCyberMid, ArenaCyberBottom)
        } else {
            listOf(Color(0xFFE7F0FF), Color(0xFFF3F8FF), Color(0xFFECF4FF))
        }
    )
    val topNeonAura = Brush.radialGradient(
        colors = listOf(
            ArenaCyan.copy(alpha = if (isDark) 0.14f else 0.08f),
            Color.Transparent,
        ),
        center = Offset(w * 0.12f, h * 0.08f),
        radius = (w * 0.82f).coerceAtLeast(1f),
    )
    val bottomNeonAura = Brush.radialGradient(
        colors = listOf(
            (if (isDark) ArenaOrange else ArenaElectricBlue).copy(alpha = if (isDark) 0.10f else 0.06f),
            Color.Transparent,
        ),
        center = Offset(w * 0.92f, h * 0.86f),
        radius = (w * 0.78f).coerceAtLeast(1f),
    )
    val gridColor = if (isDark) Color(0x1400E5FF) else Color(0x0D1D4ED8)
    val gridStep = 40.dp.toPx().coerceAtLeast(24f)
    val gridStroke = 0.75.dp.toPx()
    val gridPath = Path().apply {
        var x = gridStep
        while (x < w) {
            moveTo(x, 0f)
            lineTo(x, h)
            x += gridStep
        }
        var y = gridStep
        while (y < h) {
            moveTo(0f, y)
            lineTo(w, y)
            y += gridStep
        }
    }
    val gridStrokeStyle = Stroke(width = gridStroke)
    onDrawBehind {
        drawRect(brush = baseGradient)
        drawRect(brush = topNeonAura)
        drawRect(brush = bottomNeonAura)
        drawPath(path = gridPath, color = gridColor, style = gridStrokeStyle)
    }
}

@Composable
fun ArenaLocalImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    decodeSizePx: Int = 400,
) {
    val context = LocalContext.current
    val placeholderPainter = remember { ColorPainter(Color(0xFF0A1734)) }
    val request = remember(resId, context, decodeSizePx) {
        ImageRequest.Builder(context)
            .data(resId)
            .size(Size(decodeSizePx, decodeSizePx))
            .crossfade(false)
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        placeholder = placeholderPainter,
        error = placeholderPainter,
        modifier = modifier,
        contentScale = contentScale,
    )
}

@Composable
fun ArenaBrandLogoAnimated(
    sizeDp: Int = 92,
    showCornerBrackets: Boolean = true,
    animated: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val outerSize = if (showCornerBrackets) (sizeDp * 1.32f).dp else (sizeDp + 8).dp
    val cornerRadius = (sizeDp * 0.24f).dp
    val staticMetallicBorder = remember {
        Brush.linearGradient(colors = listOf(ArenaCyan, ArenaGold, ArenaOrange))
    }

    if (!animated || !showCornerBrackets) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(outerSize)
                .drawWithCache {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val auraBrush = Brush.radialGradient(
                        colors = listOf(
                            ArenaCyan.copy(alpha = 0.28f),
                            ArenaOrange.copy(alpha = 0.14f),
                            Color.Transparent,
                        ),
                        center = Offset(cx, cy),
                        radius = size.width * 0.54f,
                    )
                    onDrawBehind {
                        drawCircle(brush = auraBrush, radius = size.width * 0.54f)
                    }
                },
        ) {
            Surface(
                shape = RoundedCornerShape(cornerRadius),
                color = Color(0xFF041028),
                border = BorderStroke(if (sizeDp >= 64) 2.dp else 1.25.dp, staticMetallicBorder),
                modifier = Modifier.size(sizeDp.dp),
            ) {
                ArenaLocalImage(
                    resId = R.drawable.img_battle_arena_logo,
                    contentDescription = "Battle Arena crest",
                    decodeSizePx = if (showCornerBrackets) 256 else 160,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        return
    }

    val transition = rememberInfiniteTransition(label = "brandCrest")
    val sheenProgress by transition.animateFloat(
        initialValue = -1.2f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "brandSheen",
    )
    val bracketPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "brandBracketSpin",
    )
    val pulseGlow by transition.animateFloat(
        initialValue = 0.975f,
        targetValue = 1.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "brandPulse",
    )
    val auraAlpha by transition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.56f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "brandAuraAlpha",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(outerSize),
    ) {
        // Layer 1: Static radial aura faded via GPU alpha
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = auraAlpha }
                .drawWithCache {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val glowBrush = Brush.radialGradient(
                        colors = listOf(
                            ArenaCyan.copy(alpha = 0.36f),
                            ArenaOrange.copy(alpha = 0.18f),
                            Color.Transparent,
                        ),
                        center = Offset(cx, cy),
                        radius = size.width * 0.52f,
                    )
                    onDrawBehind {
                        drawCircle(brush = glowBrush, radius = size.width * 0.52f)
                    }
                },
        )
        // Layer 2: Primary corner brackets rotated purely via GPU rotationZ
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = bracketPhase * 0.5f }
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val strokePx = (w * 0.022f).coerceAtLeast(1.8.dp.toPx())
                    val pad = w * 0.10f
                    val arm1 = w * 0.17f
                    onDrawBehind {
                        drawLine(ArenaCyan, Offset(pad, pad + arm1), Offset(pad, pad), strokeWidth = strokePx, cap = StrokeCap.Round)
                        drawLine(ArenaCyan, Offset(pad, pad), Offset(pad + arm1, pad), strokeWidth = strokePx, cap = StrokeCap.Round)
                        drawLine(ArenaOrange, Offset(w - pad, h - pad - arm1), Offset(w - pad, h - pad), strokeWidth = strokePx, cap = StrokeCap.Round)
                        drawLine(ArenaOrange, Offset(w - pad, h - pad), Offset(w - pad - arm1, h - pad), strokeWidth = strokePx, cap = StrokeCap.Round)
                    }
                },
        )
        // Layer 3: Secondary corner brackets counter-rotated purely via GPU rotationZ
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = -bracketPhase * 0.35f }
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val strokePx = (w * 0.022f).coerceAtLeast(1.8.dp.toPx()) * 0.85f
                    val pad = w * 0.10f
                    val arm2 = w * 0.15f
                    onDrawBehind {
                        drawLine(ArenaGold, Offset(w - pad - arm2, pad), Offset(w - pad, pad), strokeWidth = strokePx, cap = StrokeCap.Round)
                        drawLine(ArenaGold, Offset(w - pad, pad), Offset(w - pad, pad + arm2), strokeWidth = strokePx, cap = StrokeCap.Round)
                        drawLine(ArenaCyan, Offset(pad + arm2, h - pad), Offset(pad, h - pad), strokeWidth = strokePx, cap = StrokeCap.Round)
                        drawLine(ArenaCyan, Offset(pad, h - pad), Offset(pad, h - pad - arm2), strokeWidth = strokePx, cap = StrokeCap.Round)
                    }
                },
        )
        // Layer 4: Static diamond nodes (zero per-frame invalidation)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val cx = w / 2f
                    val cy = h / 2f
                    val nodeR = (w * 0.024f).coerceAtLeast(2.2.dp.toPx())
                    val offsetEdge = w * 0.06f
                    val diamonds = listOf(
                        Offset(cx, offsetEdge) to ArenaCyan.copy(alpha = 0.9f),
                        Offset(w - offsetEdge, cy) to ArenaGold.copy(alpha = 0.9f),
                        Offset(cx, h - offsetEdge) to ArenaOrange.copy(alpha = 0.9f),
                        Offset(offsetEdge, cy) to ArenaCyan.copy(alpha = 0.9f),
                    ).map { (pt, col) ->
                        Path().apply {
                            moveTo(pt.x, pt.y - nodeR)
                            lineTo(pt.x + nodeR, pt.y)
                            lineTo(pt.x, pt.y + nodeR)
                            lineTo(pt.x - nodeR, pt.y)
                            close()
                        } to col
                    }
                    onDrawBehind {
                        diamonds.forEach { (diamondPath, col) ->
                            drawPath(diamondPath, color = col)
                        }
                    }
                },
        )

        Surface(
            shape = RoundedCornerShape(cornerRadius),
            color = Color(0xFF041028),
            border = BorderStroke(
                width = if (sizeDp >= 64) 2.dp else 1.3.dp,
                brush = staticMetallicBorder,
            ),
            modifier = Modifier
                .size(sizeDp.dp)
                .graphicsLayer {
                    scaleX = pulseGlow
                    scaleY = pulseGlow
                },
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                ArenaLocalImage(
                    resId = R.drawable.img_battle_arena_logo,
                    contentDescription = "Battle Arena crest",
                    decodeSizePx = 256,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = sheenProgress * size.width
                        }
                        .drawWithCache {
                            val sheenBrush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.22f),
                                    ArenaCyan.copy(alpha = 0.14f),
                                    Color.Transparent,
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(size.width * 0.5f, size.height),
                            )
                            onDrawBehind { drawRect(brush = sheenBrush) }
                        },
                )
            }
        }
    }
}

@Composable
fun ArenaLogoBadge(
    sizeDp: Int = 34,
    modifier: Modifier = Modifier,
) {
    ArenaBrandLogoAnimated(
        sizeDp = sizeDp,
        showCornerBrackets = false,
        modifier = modifier,
    )
}

@Composable
fun ArenaNotificationCrest(
    sizeDp: Int = 72,
    animated: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val (effectiveScale, sweepAngle) = if (animated) {
        val transition = rememberInfiniteTransition(label = "notifCrest")
        val haloScale by transition.animateFloat(
            initialValue = 0.97f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "notifHaloScale",
        )
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing)),
            label = "notifSweep",
        )
        haloScale to angle
    } else {
        1f to -35f
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(sizeDp.dp)
            .graphicsLayer {
                scaleX = effectiveScale
                scaleY = effectiveScale
            },
    ) {
        // Static shield + aura layer (zero per-frame drawWithCache invalidation)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val cx = w / 2f
                    val cy = h / 2f
                    val haloBrush = Brush.radialGradient(
                        colors = listOf(
                            ArenaOrange.copy(alpha = 0.38f),
                            ArenaCyan.copy(alpha = 0.16f),
                            Color.Transparent,
                        ),
                        center = Offset(cx, cy),
                        radius = w * 0.54f,
                    )
                    val shieldPath = Path().apply {
                        moveTo(cx, h * 0.14f)
                        lineTo(w * 0.82f, h * 0.28f)
                        lineTo(w * 0.82f, h * 0.64f)
                        lineTo(cx, h * 0.86f)
                        lineTo(w * 0.18f, h * 0.64f)
                        lineTo(w * 0.18f, h * 0.28f)
                        close()
                    }
                    val shieldFill = Brush.linearGradient(listOf(Color(0xFF0E234E), Color(0xFF071128)))
                    val shieldBorder = Brush.linearGradient(listOf(ArenaCyan, ArenaOrange))
                    val shieldStroke = Stroke(width = (w * 0.032f).coerceAtLeast(1.4.dp.toPx()))
                    val arcStroke = Stroke(width = (w * 0.038f).coerceAtLeast(1.5.dp.toPx()), cap = StrokeCap.Round)
                    val arcTopLeft = Offset(w * 0.24f, h * 0.22f)
                    val arcSize = androidx.compose.ui.geometry.Size(w * 0.52f, h * 0.52f)
                    onDrawBehind {
                        drawCircle(brush = haloBrush, radius = w * 0.54f)
                        drawPath(path = shieldPath, brush = shieldFill)
                        drawPath(path = shieldPath, brush = shieldBorder, style = shieldStroke)
                        drawArc(
                            color = ArenaCyan,
                            startAngle = -145f,
                            sweepAngle = 45f,
                            useCenter = false,
                            style = arcStroke,
                            topLeft = arcTopLeft,
                            size = arcSize,
                        )
                        drawArc(
                            color = ArenaGold,
                            startAngle = -80f,
                            sweepAngle = 45f,
                            useCenter = false,
                            style = arcStroke,
                            topLeft = arcTopLeft,
                            size = arcSize,
                        )
                    }
                },
        )
        // Outer sweep ring rotated strictly on GPU via graphicsLayer (zero Brush/Path reallocation)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = sweepAngle }
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val ringBrush = Brush.sweepGradient(listOf(ArenaOrange, ArenaGold, ArenaCyan, ArenaOrange))
                    val ringStroke = Stroke(width = (w * 0.055f).coerceAtLeast(2.2.dp.toPx()), cap = StrokeCap.Round)
                    val ringTopLeft = Offset(w * 0.06f, h * 0.06f)
                    val ringSize = androidx.compose.ui.geometry.Size(w * 0.88f, h * 0.88f)
                    onDrawBehind {
                        drawArc(
                            brush = ringBrush,
                            startAngle = 0f,
                            sweepAngle = 285f,
                            useCenter = false,
                            style = ringStroke,
                            topLeft = ringTopLeft,
                            size = ringSize,
                        )
                    }
                },
        )

        Icon(
            imageVector = Icons.Rounded.NotificationsActive,
            contentDescription = null,
            tint = ArenaGold,
            modifier = Modifier.size((sizeDp * 0.42f).dp),
        )
    }
}

@Composable
fun ArenaNotificationHeaderButton(
    notificationsEnabled: Boolean,
    unreadCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val arenaColors = LocalArenaColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "notifBtnPress",
    )
    val borderBrush = if (unreadCount > 0 || notificationsEnabled) {
        Brush.linearGradient(listOf(ArenaOrange, ArenaGold, ArenaCyan))
    } else {
        Brush.linearGradient(listOf(arenaColors.cardBorder, ArenaCyan.copy(alpha = 0.55f)))
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (arenaColors.isDark) Color(0xFF0A1838) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.3.dp, borderBrush),
        interactionSource = interactionSource,
        modifier = modifier
            .size(48.dp)
            .scale(pressScale)
            .testTag("home_notif_button"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            ArenaNotificationCrest(
                sizeDp = 34,
                animated = unreadCount > 0,
            )
            if (unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(ArenaOrange)
                        .border(1.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                    )
                }
            } else if (notificationsEnabled) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(arenaColors.accentGreen)
                        .border(1.dp, Color(0xFF071128), CircleShape),
                )
            }
        }
    }
}

@Composable
fun BattleArenaWordmark(
    modifier: Modifier = Modifier,
    fontSize: Int = 20,
) {
    val arenaColors = LocalArenaColors.current
    val baseStart = if (arenaColors.isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val styledWordmark = remember(baseStart) {
        buildAnnotatedString {
            withStyle(
                SpanStyle(
                    brush = Brush.horizontalGradient(listOf(baseStart, ArenaCyan, baseStart)),
                    fontWeight = FontWeight.ExtraBold,
                )
            ) {
                append("BATTLE ")
            }
            withStyle(
                SpanStyle(
                    brush = Brush.horizontalGradient(listOf(ArenaOrange, ArenaGold, ArenaOrange)),
                    fontWeight = FontWeight.ExtraBold,
                )
            ) {
                append("ARENA")
            }
        }
    }
    val underlineBrush = remember {
        Brush.horizontalGradient(
            colors = listOf(
                ArenaCyan.copy(alpha = 0.8f),
                ArenaGold,
                ArenaOrange,
                ArenaCyan.copy(alpha = 0.8f),
            )
        )
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = styledWordmark,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = fontSize.sp,
                letterSpacing = 1.2.sp,
            ),
        )
        Spacer(Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .width((fontSize * 3.8f).dp)
                .height(2.5.dp)
                .clip(CircleShape)
                .background(underlineBrush),
        )
    }
}

@Composable
fun ArenaSubTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null,
) {
    val arenaColors = LocalArenaColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, arenaColors.cardBorder),
            modifier = Modifier
                .size(48.dp)
                .testTag("top_bar_back_button"),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = arenaStr("পিছনে যান", "Go back"),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun WalletBalancePill(
    balance: Long,
    onClick: () -> Unit,
    showPlus: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val animatedBalance by animateIntAsState(
        targetValue = balance.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "pillBalanceRoll",
    )
    var pulseTrigger by remember { mutableStateOf(false) }
    LaunchedEffect(balance) {
        pulseTrigger = true
        delay(220L)
        pulseTrigger = false
    }
    val pillScale by animateFloatAsState(
        targetValue = if (pulseTrigger) 1.05f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "pillPopScale",
    )
    val classicBorder = remember {
        Brush.linearGradient(
            colors = listOf(
                ArenaGold.copy(alpha = 0.90f),
                Color(0xFF10B981).copy(alpha = 0.85f),
                ArenaCyan.copy(alpha = 0.78f),
            ),
        )
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.3.dp, classicBorder),
        modifier = modifier
            .height(48.dp)
            .graphicsLayer {
                scaleX = pillScale
                scaleY = pillScale
            }
            .testTag("header_wallet_pill"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .drawWithCache {
                        val glassSheen = Brush.linearGradient(
                            colors = listOf(
                                ArenaCyan.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.06f),
                                ArenaGold.copy(alpha = 0.09f),
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height),
                        )
                        onDrawBehind { drawRect(brush = glassSheen) }
                    },
            )
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountBalanceWallet,
                    contentDescription = arenaStr("ওয়ালেট ব্যালেন্স", "Wallet balance"),
                    tint = ArenaGold,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "৳$animatedBalance",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                if (showPlus) {
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                        .clip(CircleShape)
                        .background(ArenaOrange),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = arenaStr("টাকা যোগ করুন", "Add money"),
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
        }
    }
}

@Composable
fun ArenaBottomBar(
    selectedTab: BottomNavTab,
    onSelect: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val arenaColors = LocalArenaColors.current
    val navBorder = remember(arenaColors.cardBorder) {
        Brush.horizontalGradient(
            listOf(
                arenaColors.cardBorder.copy(alpha = 0.85f),
                ArenaCyan.copy(alpha = 0.72f),
                ArenaOrange.copy(alpha = 0.52f),
                arenaColors.cardBorder.copy(alpha = 0.85f),
            )
        )
    }
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = if (arenaColors.isDark) 0.96f else 0.98f),
        tonalElevation = 10.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        border = BorderStroke(1.1.dp, navBorder),
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val lang = LocalArenaLanguage.current
            BottomNavTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val tabLabel = tab.localizedLabel(lang)
                val indicatorWidth by animateDpAsState(
                    targetValue = if (isSelected) 30.dp else 0.dp,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                    label = "navBarWidth_${tab.name}",
                )
                val pillBg by animateColorAsState(
                    targetValue = if (isSelected) arenaColors.accentOrangeSoft else Color.Transparent,
                    animationSpec = tween(220),
                    label = "navBarPill_${tab.name}",
                )
                val icon = when (tab) {
                    BottomNavTab.SHOP -> if (isSelected) Icons.Rounded.ShoppingBag else Icons.Outlined.ShoppingBag
                    BottomNavTab.HOME -> if (isSelected) Icons.Rounded.SportsEsports else Icons.Outlined.Home
                    BottomNavTab.PROFILE -> if (isSelected) Icons.Rounded.Person else Icons.Outlined.Person
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelect(tab) }
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                        .testTag("bottom_nav_${tab.name.lowercase()}"),
                ) {
                    Box(
                        modifier = Modifier
                            .width(indicatorWidth)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) ArenaOrange else Color.Transparent),
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(32.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(pillBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tabLabel,
                            tint = if (isSelected) ArenaOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tabLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) ArenaOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun FloatingSupportBadge(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val arenaColors = LocalArenaColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("floating_support_button"),
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(ArenaElectricBlue, ArenaCyberMid))
                    )
                    .border(2.dp, ArenaCyan, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.HeadsetMic,
                    contentDescription = arenaStr("২৪/৭ লাইভ সাপোর্ট", "24/7 Live Support"),
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(arenaColors.accentGreen)
                    .border(2.dp, MaterialTheme.colorScheme.background, CircleShape),
            )
        }
        Spacer(Modifier.height(2.dp))
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, ArenaCyan),
        ) {
            Text(
                text = arenaStr("২৪/৭ সাপোর্ট", "24/7 Support"),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                color = ArenaCyan,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
fun LivePulseDot(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(9.dp)
            .drawWithCache {
                val r = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                val haloBrush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = 0.45f), Color.Transparent),
                    center = center,
                    radius = r * 1.45f,
                )
                onDrawBehind {
                    drawCircle(brush = haloBrush, radius = r * 1.45f, center = center)
                    drawCircle(color = color, radius = r * 0.72f, center = center)
                    drawCircle(color = Color.White.copy(alpha = 0.7f), radius = r * 0.28f, center = center)
                }
            },
    )
}

@Composable
fun ProviderLogoTile(
    channel: PaymentChannel,
    sizeDp: Int = 46,
    modifier: Modifier = Modifier,
) {
    val accentColor = when (channel) {
        PaymentChannel.BKASH -> BkashPink
        PaymentChannel.NAGAD -> NagadOrange
        PaymentChannel.ROCKET -> RocketPurple
    }
    val logoRes = when (channel) {
        PaymentChannel.BKASH -> R.drawable.ic_logo_bkash
        PaymentChannel.NAGAD -> R.drawable.ic_logo_nagad
        PaymentChannel.ROCKET -> R.drawable.ic_logo_rocket
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.45f)),
        modifier = modifier.size(sizeDp.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding((sizeDp * 0.14f).dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(logoRes),
                contentDescription = channel.displayName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val arenaColors = LocalArenaColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, arenaColors.cardBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(44.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun NotificationPromptDialog(
    onEnable: () -> Unit,
    onDismiss: () -> Unit,
) {
    val arenaColors = LocalArenaColors.current
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }
    val scale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.93f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "notifPromptScale",
    )
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF0A1632),
            border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(ArenaOrange, ArenaCyan))),
            modifier = Modifier
                .fillMaxWidth()
                .scale(scale),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .testTag("notif_dialog_close"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = arenaStr("বন্ধ করুন", "Close"),
                            tint = Color(0xFF9BB4D8),
                        )
                    }
                }
                ArenaNotificationCrest(sizeDp = 78, animated = true)
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ArenaCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.45f)),
                ) {
                    Text(
                        text = "LIVE ROOM ALERTS",
                        color = ArenaCyan,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = arenaStr("ম্যাচ নোটিফিকেশন চালু করুন", "Enable Match Notifications"),
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = arenaStr(
                        "জয়েন করা ম্যাচের Room ID ও Password পাবলিশ হওয়ার সাথে সাথে নোটিফিকেশন পান!",
                        "Get instant alerts as soon as Room ID & Password publish for your joined matches!",
                    ),
                    color = Color(0xFFCBD5E1),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF0F2147),
                    border = BorderStroke(1.dp, Color(0xFF254684)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NotifBenefitRow(Icons.Rounded.Key, ArenaCyan, ArenaCyan.copy(alpha = 0.16f), arenaStr("রুম আইডি ও পাসওয়ার্ড অটো-অ্যালার্ট", "Room ID & Password Auto-Alerts"))
                        NotifBenefitRow(Icons.Rounded.EmojiEvents, ArenaGold, ArenaGold.copy(alpha = 0.16f), arenaStr("ম্যাচ উইনিং ও পেআউট নোটিফিকেশন", "Match Winning & Payout Notifications"))
                        NotifBenefitRow(Icons.Rounded.Shield, arenaColors.accentGreen, arenaColors.accentGreen.copy(alpha = 0.16f), arenaStr("অফিশিয়াল টুর্নামেন্ট ও ডিপোজিট আপডেট", "Official Tournament & Deposit Updates"))
                    }
                }
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onEnable,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("enable_notifications_button"),
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(arenaStr("নোটিফিকেশন চালু করুন", "Enable Notifications"), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun NotificationsInboxDialog(
    notifications: List<ArenaNotification>,
    pushAlertsEnabled: Boolean,
    onEnablePushAlerts: () -> Unit,
    onDismiss: () -> Unit,
    onCopyToast: (String) -> Unit = {},
) {
    val arenaColors = LocalArenaColors.current
    val clipboard = LocalClipboardManager.current
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val dialogScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.94f,
        animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMedium),
        label = "notifInboxScale",
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.3.dp, Brush.linearGradient(listOf(ArenaOrange.copy(alpha = 0.65f), ArenaCyan.copy(alpha = 0.65f)))),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 590.dp)
                .padding(horizontal = 18.dp)
                .scale(dialogScale),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ArenaNotificationCrest(sizeDp = 40, animated = false)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ARENA ALERTS",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = arenaStr("জয়েন করা রুম আইডি ও অফিশিয়াল ঘোষণা", "Joined Room IDs & Official Notices"),
                            style = MaterialTheme.typography.labelSmall,
                            color = ArenaCyan,
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("notif_inbox_close")) {
                        Icon(Icons.Rounded.Close, contentDescription = arenaStr("নোটিফিকেশন বন্ধ করুন", "Close notifications"))
                    }
                }
                HorizontalDivider(color = arenaColors.cardBorder)

                if (!pushAlertsEnabled) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = arenaColors.accentOrangeSoft,
                        border = BorderStroke(1.dp, ArenaOrange.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(arenaStr("পুশ অ্যালার্ট বন্ধ আছে", "Push Alerts Disabled"), style = MaterialTheme.typography.titleSmall, color = ArenaOrange)
                                Text(
                                    arenaStr(
                                        "ম্যাচ শুরুর ৫ মিনিট আগে রুম আইডি পেতে নোটিফিকেশন চালু করুন।",
                                        "Enable notifications to receive Room IDs 5 minutes before match start.",
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = onEnablePushAlerts,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ArenaOrange),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text(arenaStr("চালু করুন", "Enable"), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                if (notifications.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.NotificationsNone, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(44.dp))
                        Text(arenaStr("এখনো কোনো নোটিফিকেশন নেই", "No Notifications Yet"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            text = arenaStr(
                                "অ্যাডমিন ঘোষণা ও জয়েন করা ম্যাচের রুম আইডি রিয়েল-টাইমে এখানে দেখা যাবে।",
                                "Admin notices and Room IDs for your joined matches will appear here in real time.",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(150)) + expandVertically(tween(150)),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .fillMaxWidth(),
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(notifications, key = { it.id }) { item ->
                                val notifVisual = when (item.type) {
                                    "ROOM_ALERT" -> NotifTypeStyle(
                                        badgeLabel = "ROOM ID LIVE",
                                        primaryAccent = ArenaGreen,
                                        secondaryAccent = Color(0xFFFDE68A),
                                        cardBg = Color(0xFF071D18),
                                        titleFont = RussoOneFamily,
                                        icon = Icons.Rounded.Key,
                                        showLiveDot = true,
                                    )
                                    "DEPOSIT_ADDED" -> NotifTypeStyle(
                                        badgeLabel = "DEPOSIT CREDITED",
                                        primaryAccent = ArenaCyan,
                                        secondaryAccent = Color(0xFFFDE68A),
                                        cardBg = Color(0xFF08172E),
                                        titleFont = ChakraPetchFamily,
                                        icon = Icons.Rounded.AccountBalanceWallet,
                                        showLiveDot = false,
                                    )
                                    "WINNING_REWARD" -> NotifTypeStyle(
                                        badgeLabel = "WINNING REWARD",
                                        primaryAccent = Color(0xFFFDE68A),
                                        secondaryAccent = ArenaOrange,
                                        cardBg = Color(0xFF1F1607),
                                        titleFont = RussoOneFamily,
                                        icon = Icons.Rounded.EmojiEvents,
                                        showLiveDot = true,
                                    )
                                    "WITHDRAW_COMPLETED" -> NotifTypeStyle(
                                        badgeLabel = "WITHDRAW SENT",
                                        primaryAccent = Color(0xFFC084FC),
                                        secondaryAccent = Color(0xFFFDE68A),
                                        cardBg = Color(0xFF170F2B),
                                        titleFont = RajdhaniFamily,
                                        icon = Icons.Rounded.Shield,
                                        showLiveDot = false,
                                    )
                                    "REFUND" -> NotifTypeStyle(
                                        badgeLabel = "MATCH REFUND",
                                        primaryAccent = Color(0xFF38BDF8),
                                        secondaryAccent = Color(0xFFFDE68A),
                                        cardBg = Color(0xFF0A1D30),
                                        titleFont = ChakraPetchFamily,
                                        icon = Icons.Rounded.AccountBalanceWallet,
                                        showLiveDot = false,
                                    )
                                    "BONUS" -> NotifTypeStyle(
                                        badgeLabel = "BONUS EVENT",
                                        primaryAccent = ArenaOrange,
                                        secondaryAccent = Color(0xFFFDE68A),
                                        cardBg = Color(0xFF21120B),
                                        titleFont = ChakraPetchFamily,
                                        icon = Icons.Rounded.Campaign,
                                        showLiveDot = false,
                                    )
                                    else -> NotifTypeStyle(
                                        badgeLabel = "ARENA NOTICE",
                                        primaryAccent = Color(0xFF94A3B8),
                                        secondaryAccent = Color(0xFFFDE68A),
                                        cardBg = Color(0xFF0A1326),
                                        titleFont = PlusJakartaSansFamily,
                                        icon = Icons.Rounded.Campaign,
                                        showLiveDot = false,
                                    )
                                }
                                val justNowText = arenaStr("এইমাত্র", "Just now")
                                val dateStr = remember(item.createdAt, justNowText) {
                                    item.createdAt?.toDate()?.let { d -> notifDateFmt.get()?.format(d) } ?: justNowText
                                }
                                val extractedRoomId = remember(item.message) {
                                    Regex("Room ID:\\s*([A-Za-z0-9_-]+)").find(item.message)?.groupValues?.getOrNull(1)
                                }
                                val extractedPass = remember(item.message) {
                                    Regex("Pass:\\s*([A-Za-z0-9_@#!.-]+)").find(item.message)?.groupValues?.getOrNull(1)
                                        ?.takeUnless { it.equals("None", ignoreCase = true) }
                                }
                                val isDarkSurface = arenaColors.isDark
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isDarkSurface) notifVisual.cardBg else Color(0xFFFCFDFF),
                                    border = BorderStroke(
                                        width = 1.25.dp,
                                        brush = Brush.linearGradient(
                                            listOf(
                                                notifVisual.primaryAccent.copy(alpha = 0.78f),
                                                Color(0xFFFDE68A).copy(alpha = if (isDarkSurface) 0.35f else 0.5f),
                                                notifVisual.secondaryAccent.copy(alpha = 0.45f),
                                            )
                                        ),
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .drawWithCache {
                                            val barBrush = Brush.verticalGradient(
                                                listOf(notifVisual.primaryAccent, notifVisual.secondaryAccent)
                                            )
                                            val barWidth = 4.dp.toPx()
                                            val cornerGlow = Brush.radialGradient(
                                                colors = listOf(
                                                    notifVisual.primaryAccent.copy(alpha = if (isDarkSurface) 0.14f else 0.08f),
                                                    Color.Transparent,
                                                ),
                                                center = Offset(size.width * 0.92f, size.height * 0.15f),
                                                radius = (size.width * 0.48f).coerceAtLeast(1f),
                                            )
                                            onDrawBehind {
                                                drawRect(
                                                    brush = barBrush,
                                                    size = androidx.compose.ui.geometry.Size(barWidth, size.height),
                                                )
                                                drawCircle(brush = cornerGlow)
                                            }
                                        },
                                ) {
                                    Column(
                                        modifier = Modifier.padding(start = 15.dp, end = 13.dp, top = 12.dp, bottom = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = notifVisual.primaryAccent.copy(alpha = if (isDarkSurface) 0.16f else 0.12f),
                                                border = BorderStroke(1.dp, notifVisual.primaryAccent.copy(alpha = 0.52f)),
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    if (notifVisual.showLiveDot) {
                                                        LivePulseDot(color = notifVisual.primaryAccent, modifier = Modifier.size(6.dp))
                                                        Spacer(Modifier.width(5.dp))
                                                    } else {
                                                        Icon(
                                                            imageVector = notifVisual.icon,
                                                            contentDescription = null,
                                                            tint = notifVisual.primaryAccent,
                                                            modifier = Modifier.size(13.dp),
                                                        )
                                                        Spacer(Modifier.width(5.dp))
                                                    }
                                                    Text(
                                                        text = notifVisual.badgeLabel,
                                                        color = if (isDarkSurface) notifVisual.primaryAccent else Color(0xFF0F172A),
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = JetBrainsMonoFamily,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            letterSpacing = 0.7.sp,
                                                        ),
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.weight(1f))
                                            if (item.matchCode.isNotBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = notifVisual.secondaryAccent.copy(alpha = 0.18f),
                                                    border = BorderStroke(0.8.dp, notifVisual.secondaryAccent.copy(alpha = 0.4f)),
                                                ) {
                                                    Text(
                                                        text = "#${item.matchCode}",
                                                        color = if (isDarkSurface) notifVisual.secondaryAccent else Color(0xFFB45309),
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = JetBrainsMonoFamily,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                        ),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    )
                                                }
                                                Spacer(Modifier.width(6.dp))
                                            }
                                            Text(
                                                text = dateStr,
                                                color = if (isDarkSurface) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFamily,
                                                    fontSize = 10.sp,
                                                ),
                                            )
                                        }
                                        HorizontalDivider(
                                            color = (if (isDarkSurface) Color(0xFFFDE68A) else Color(0xFFCBD5E1)).copy(alpha = 0.18f),
                                        )
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = notifVisual.titleFont,
                                                fontSize = 14.5.sp,
                                                letterSpacing = 0.35.sp,
                                            ),
                                            color = if (isDarkSurface) Color(0xFFF8FAFC) else MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = item.message,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = PlusJakartaSansFamily,
                                                lineHeight = 19.sp,
                                            ),
                                            color = if (isDarkSurface) Color(0xFFD6E2F0) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        if (!extractedRoomId.isNullOrBlank()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                OutlinedButton(
                                                    onClick = {
                                                        clipboard.setText(AnnotatedString(extractedRoomId))
                                                        onCopyToast("রুম আইডি $extractedRoomId কপি হয়েছে!")
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    border = BorderStroke(1.dp, notifVisual.primaryAccent.copy(alpha = 0.7f)),
                                                    modifier = Modifier.weight(1f).height(48.dp),
                                                ) {
                                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = notifVisual.primaryAccent, modifier = Modifier.size(15.dp))
                                                    Spacer(Modifier.width(5.dp))
                                                    Text(
                                                        "ID: $extractedRoomId",
                                                        color = if (isDarkSurface) notifVisual.primaryAccent else Color(0xFF047857),
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                                                        maxLines = 1,
                                                    )
                                                }
                                                if (!extractedPass.isNullOrBlank()) {
                                                    OutlinedButton(
                                                        onClick = {
                                                            clipboard.setText(AnnotatedString(extractedPass))
                                                            onCopyToast("পাসওয়ার্ড কপি হয়েছে!")
                                                        },
                                                        shape = RoundedCornerShape(10.dp),
                                                        border = BorderStroke(1.dp, ArenaOrange.copy(alpha = 0.65f)),
                                                        modifier = Modifier.weight(1f).height(48.dp),
                                                    ) {
                                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = ArenaOrange, modifier = Modifier.size(15.dp))
                                                        Spacer(Modifier.width(5.dp))
                                                        Text(
                                                            "PASS: $extractedPass",
                                                            color = ArenaOrange,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                                                            maxLines = 1,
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
                }

                HorizontalDivider(color = arenaColors.cardBorder)
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(48.dp),
                ) {
                    Text(arenaStr("বন্ধ করুন", "Close"))
                }
            }
        }
    }
}

@Composable
private fun NotifBenefitRow(icon: ImageVector, tint: Color, bg: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(bg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(text, color = Color(0xFFF1F5F9), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

fun formatCountdown(totalSeconds: Long): Triple<String, String, String> {
    val safe = totalSeconds.coerceAtLeast(0L)
    val h = safe / 3600
    val m = (safe % 3600) / 60
    val s = safe % 60
    return Triple(
        h.toString().padStart(2, '0'),
        m.toString().padStart(2, '0'),
        s.toString().padStart(2, '0'),
    )
}

@Composable
fun BouncyArenaSurface(
    onClick: () -> Unit,
    shape: Shape,
    color: Color,
    border: BorderStroke?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.955f else 1f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "bouncyCardScale",
    )
    Surface(
        onClick = onClick,
        shape = shape,
        color = color,
        border = border,
        interactionSource = interactionSource,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        content = content,
    )
}

@Composable
fun rememberArenaClockMillis(enabled: Boolean = true): Long {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(enabled) {
        if (enabled) {
            while (true) {
                nowMillis = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }
    return nowMillis
}

private val notifDateFmt = ThreadLocal.withInitial {
    SimpleDateFormat("dd MMM, h:mm a", Locale.US).apply {
        timeZone = ArenaCatalog.ARENA_TIME_ZONE
    }
}

private val ClassicChampagneGold = Color(0xFFFDE68A)
private val ClassicRoyalGold = Color(0xFFEAB308)
private val ClassicPlatinum = Color(0xFF94A3B8)
private val ClassicObsidianVelvet = Color(0xFF081022)
private val ClassicVelvetTile = Color(0xFF0F1B35)

@Composable
fun LiveMatchCountdownPill(
    startAtMillis: Long,
    status: TournamentStatus,
    modifier: Modifier = Modifier,
    nowMillis: Long = rememberArenaClockMillis(status == TournamentStatus.OPEN && startAtMillis > 0L),
) {
    val remainingSec = ((startAtMillis - nowMillis) / 1000L).coerceAtLeast(0L)
    val isUrgent = status == TournamentStatus.OPEN && startAtMillis > 0L && remainingSec in 1L..300L
    val (bg, fg, border, label) = when {
        status == TournamentStatus.COMPLETED -> listOf(Color(0xFF211808), ClassicChampagneGold, ClassicRoyalGold, "COMPLETED")
        status == TournamentStatus.PLAYING -> listOf(Color(0xFF2E0B16), ArenaRed, ArenaRed, "LIVE NOW")
        startAtMillis <= 0L -> listOf(Color(0xFF08221A), ArenaGreen, ArenaGreen, "OPEN LOBBY")
        remainingSec == 0L -> listOf(Color(0xFF2E0B16), ArenaRed, ArenaRed, "STARTING NOW")
        else -> {
            val (h, m, s) = formatCountdown(remainingSec)
            val text = if (h == "00") "$m:$s" else "$h:$m:$s"
            if (isUrgent) {
                listOf(Color(0xFF2E0B16), ArenaRed, ArenaRed, "T-$text")
            } else {
                listOf(ClassicObsidianVelvet, ClassicChampagneGold, ClassicRoyalGold, "T-$text")
            }
        }
    }
    val bgColor = bg as Color
    val fgColor = fg as Color
    val borderColor = border as Color
    val labelText = label as String

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.65f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (status == TournamentStatus.PLAYING || isUrgent || (startAtMillis > 0L && remainingSec == 0L && status == TournamentStatus.OPEN)) {
                LivePulseDot(color = fgColor, modifier = Modifier.size(6.dp))
                Spacer(Modifier.width(5.dp))
            } else {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = fgColor, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = labelText,
                color = fgColor,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                ),
            )
        }
    }
}

private data class NotifTypeStyle(
    val badgeLabel: String,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val cardBg: Color,
    val titleFont: androidx.compose.ui.text.font.FontFamily,
    val icon: ImageVector,
    val showLiveDot: Boolean,
)

/**
 * Classic Luxury Championship Split-Flap Countdown Board.
 * Deep obsidian velvet + champagne gold & brushed platinum trim, ticking at 1Hz locally.
 */
@Composable
fun FuturisticMatchTimerBoard(
    startAtMillis: Long,
    status: TournamentStatus,
    winnerTag: String = "",
    winnerPrize: Long = 0L,
    nowMillis: Long = rememberArenaClockMillis(status == TournamentStatus.OPEN && startAtMillis > 0L),
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val remainingSec = ((startAtMillis - nowMillis) / 1000L).coerceAtLeast(0L)
    val (hh, mm, ss) = formatCountdown(remainingSec)
    val isUrgent = status == TournamentStatus.OPEN && startAtMillis > 0L && remainingSec in 1L..300L
    val accent = when {
        status == TournamentStatus.COMPLETED -> ClassicChampagneGold
        status == TournamentStatus.PLAYING || isUrgent -> ArenaRed
        else -> ClassicChampagneGold
    }
    val secondaryAccent = when {
        status == TournamentStatus.COMPLETED -> ClassicRoyalGold
        status == TournamentStatus.PLAYING || isUrgent -> ArenaOrange
        else -> ClassicRoyalGold
    }
    val colonVisible = (nowMillis / 1000L) % 2L == 0L

    if (compact) {
        Surface(
            shape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp),
            color = ClassicObsidianVelvet,
            modifier = modifier
                .fillMaxWidth()
                .drawWithCache {
                    val topLineBrush = Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            secondaryAccent.copy(alpha = 0.65f),
                            accent,
                            secondaryAccent.copy(alpha = 0.65f),
                            Color.Transparent,
                        )
                    )
                    val topLineStroke = 1.8.dp.toPx()
                    onDrawBehind {
                        drawLine(
                            brush = topLineBrush,
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = topLineStroke,
                        )
                    }
                },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (status == TournamentStatus.PLAYING || isUrgent || (startAtMillis > 0L && remainingSec == 0L && status == TournamentStatus.OPEN)) {
                        LivePulseDot(color = accent, modifier = Modifier.size(7.dp))
                        Spacer(Modifier.width(7.dp))
                    } else {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = when {
                            status == TournamentStatus.COMPLETED -> "MATCH COMPLETED"
                            status == TournamentStatus.PLAYING -> "ARENA LIVE NOW"
                            startAtMillis <= 0L -> "OPEN LOBBY"
                            remainingSec == 0L -> "DEPLOYING ROOM"
                            isUrgent -> "FINAL MINUTES"
                            else -> "KICKOFF IN"
                        },
                        color = accent,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp,
                        ),
                    )
                }

                when {
                    status == TournamentStatus.COMPLETED -> {
                        Text(
                            text = if (winnerTag.isNotBlank()) "CHAMPION: $winnerTag" else "RESULTS POSTED",
                            color = ClassicChampagneGold,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                        )
                    }
                    status == TournamentStatus.PLAYING -> {
                        Text(
                            text = "IN PROGRESS",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                        )
                    }
                    startAtMillis <= 0L -> {
                        Text(
                            text = "CHECK DETAILS",
                            color = ClassicPlatinum,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                        )
                    }
                    else -> {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            HudDigitChip(hh, "H", accent)
                            Text(
                                text = ":",
                                color = accent.copy(alpha = if (colonVisible) 0.95f else 0.3f),
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                            )
                            HudDigitChip(mm, "M", accent)
                            Text(
                                text = ":",
                                color = accent.copy(alpha = if (colonVisible) 0.95f else 0.3f),
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                            )
                            HudDigitChip(ss, "S", secondaryAccent)
                        }
                    }
                }
            }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ClassicObsidianVelvet,
            border = BorderStroke(
                1.4.dp,
                Brush.linearGradient(listOf(accent.copy(alpha = 0.8f), ClassicPlatinum.copy(alpha = 0.35f), secondaryAccent.copy(alpha = 0.6f))),
            ),
            modifier = modifier
                .fillMaxWidth()
                .drawWithCache {
                    val bracketLen = 14.dp.toPx()
                    val stroke = 2.dp.toPx()
                    val glowCircle = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width / 2f, size.height * 0.55f),
                        radius = (size.width * 0.55f).coerceAtLeast(1f),
                    )
                    onDrawBehind {
                        drawCircle(brush = glowCircle)
                        // Classic championship gold corner brackets
                        drawLine(accent, Offset(0f, bracketLen), Offset(0f, 0f), stroke)
                        drawLine(accent, Offset(0f, 0f), Offset(bracketLen, 0f), stroke)
                        drawLine(secondaryAccent, Offset(size.width, size.height - bracketLen), Offset(size.width, size.height), stroke)
                        drawLine(secondaryAccent, Offset(size.width - bracketLen, size.height), Offset(size.width, size.height), stroke)
                    }
                },
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (status == TournamentStatus.PLAYING || isUrgent) {
                            LivePulseDot(color = accent, modifier = Modifier.size(8.dp))
                        } else {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
                        }
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = when {
                                status == TournamentStatus.COMPLETED -> "MATCH COMPLETED"
                                status == TournamentStatus.PLAYING -> "ARENA LIVE"
                                isUrgent -> "FINAL COUNTDOWN"
                                else -> "CHAMPIONSHIP CLOCK"
                            },
                            color = Color(0xFFF8FAFC),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = ChakraPetchFamily,
                                letterSpacing = 1.sp,
                            ),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    ) {
                        Text(
                            text = when {
                                status == TournamentStatus.COMPLETED -> "FINISHED"
                                status == TournamentStatus.PLAYING -> "IN BATTLE"
                                isUrgent -> "LOCKING SOON"
                                else -> "SCHEDULED"
                            },
                            color = accent,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }

                if (status == TournamentStatus.OPEN) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HudLargeDigitBlock(hh, "HRS", accent)
                        Text(
                            text = ":",
                            color = accent.copy(alpha = if (colonVisible) 0.95f else 0.28f),
                            style = MaterialTheme.typography.headlineLarge.copy(fontFamily = JetBrainsMonoFamily),
                            modifier = Modifier.padding(horizontal = 8.dp).padding(bottom = 18.dp),
                        )
                        HudLargeDigitBlock(mm, "MIN", accent)
                        Text(
                            text = ":",
                            color = accent.copy(alpha = if (colonVisible) 0.95f else 0.28f),
                            style = MaterialTheme.typography.headlineLarge.copy(fontFamily = JetBrainsMonoFamily),
                            modifier = Modifier.padding(horizontal = 8.dp).padding(bottom = 18.dp),
                        )
                        HudLargeDigitBlock(ss, "SEC", secondaryAccent)
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accent.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (status == TournamentStatus.PLAYING) {
                                arenaStr("ম্যাচ লাইভ চলছে · রেজিস্ট্রেশন বন্ধ", "Match is Live · Registration Closed")
                            } else {
                                arenaStr(
                                    "বিজয়ী: ${winnerTag.ifBlank { "যাচাইকৃত" }} · পুরস্কার ৳$winnerPrize",
                                    "Winner: ${winnerTag.ifBlank { "Verified" }} · Prize ৳$winnerPrize",
                                )
                            },
                            color = accent,
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = ChakraPetchFamily),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HudDigitChip(value: String, suffix: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = ClassicVelvetTile,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
    ) {
        Text(
            text = "$value$suffix",
            color = Color(0xFFFDF8EE),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
            ),
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun HudLargeDigitBlock(value: String, unit: String, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ClassicVelvetTile,
            border = BorderStroke(1.3.dp, accent.copy(alpha = 0.72f)),
            modifier = Modifier.size(width = 74.dp, height = 66.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.drawBehind {
                    drawLine(
                        color = accent.copy(alpha = 0.24f),
                        start = Offset(6.dp.toPx(), size.height / 2f),
                        end = Offset(size.width - 6.dp.toPx(), size.height / 2f),
                        strokeWidth = 1.dp.toPx(),
                    )
                },
            ) {
                Text(
                    text = value,
                    color = Color(0xFFFDF8EE),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 27.sp,
                    ),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = unit,
            color = accent,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = ChakraPetchFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
            ),
        )
    }
}

@Composable
fun ArenaSplashScreen(
    logoBitmap: ImageBitmap? = null,
) {
    val staticWordmark = remember {
        buildAnnotatedString {
            withStyle(SpanStyle(color = Color(0xFFF8FAFC), fontWeight = FontWeight.ExtraBold)) {
                append("BATTLE ")
            }
            withStyle(SpanStyle(color = ArenaOrange, fontWeight = FontWeight.ExtraBold)) {
                append("ARENA")
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF041028)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFF0A1D45),
                border = BorderStroke(2.dp, ArenaCyan.copy(alpha = 0.65f)),
                modifier = Modifier.size(112.dp),
            ) {
                if (logoBitmap != null) {
                    Image(
                        bitmap = logoBitmap,
                        contentDescription = "Battle Arena crest",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = "Battle Arena crest",
                            tint = ArenaOrange,
                            modifier = Modifier.size(54.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            Text(
                text = staticWordmark,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 30.sp,
                    letterSpacing = 1.2.sp,
                ),
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .width(114.dp)
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(ArenaCyan),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = arenaStr("প্রো ই-স্পোর্টস টুর্নামেন্ট অ্যারেনা", "Pro Esports Tournament Arena"),
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.sp,
                    color = ArenaCyan,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(Modifier.height(28.dp))
            Box(
                modifier = Modifier
                    .width(210.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(ArenaOrange),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = arenaStr("লাইভ লবি লোড হচ্ছে...", "Loading live lobby..."),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1),
            )
        }
    }
}

@Composable
fun SlotKickWarningBanner(
    slotNumber: Long?,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val slotText = if (slotNumber != null && slotNumber > 0L) " (#$slotNumber)" else ""
    val bgColor = if (isDark) Color(0xFF3B1206) else Color(0xFFFFF7ED)
    val borderBrush = Brush.horizontalGradient(
        colors = listOf(Color(0xFFF59E0B), Color(0xFFEF4444), Color(0xFFF59E0B)),
    )
    val badgeBg = if (isDark) Color(0xFF7C2D12) else Color(0xFFFED7AA)
    val iconTint = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
    val titleColor = if (isDark) Color(0xFFFDE68A) else Color(0xFF9A3412)
    val bodyColor = if (isDark) Color(0xFFFEF3C7) else Color(0xFF7C2D12)

    Surface(
        shape = RoundedCornerShape(if (compact) 11.dp else 14.dp),
        color = bgColor,
        border = BorderStroke(if (compact) 1.4.dp else 1.8.dp, borderBrush),
        modifier = modifier
            .fillMaxWidth()
            .testTag("slot_kick_warning_banner"),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 10.dp else 14.dp,
                vertical = if (compact) 8.dp else 12.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 28.dp else 36.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = "সতর্কতা",
                    tint = iconTint,
                    modifier = Modifier.size(if (compact) 16.dp else 20.dp),
                )
            }
            Spacer(Modifier.width(if (compact) 8.dp else 12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "গুরুত্বপূর্ণ সতর্কতা$slotText",
                    color = titleColor,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.3.sp,
                    ),
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = "যে স্লটে$slotText জয়েন করেছেন ওই স্লটেই থাকবেন, নয়তো কিক মারা হবে।",
                    color = bodyColor,
                    style = if (compact) {
                        MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    } else {
                        MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    },
                )
            }
        }
    }
}

@Composable
fun ProofUploadReminderBanner(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val bgColor = if (isDark) Color(0xFF072330) else Color(0xFFECFEFF)
    val borderColor = if (isDark) Color(0xFF22D3EE) else Color(0xFF0891B2)
    val badgeBg = if (isDark) Color(0xFF0E4A5C) else Color(0xFFCFFAFE)
    val iconTint = if (isDark) Color(0xFF22D3EE) else Color(0xFF0E7490)
    val titleColor = if (isDark) Color(0xFF67E8F9) else Color(0xFF155E75)
    val bodyColor = if (isDark) Color(0xFFE0F2FE) else Color(0xFF164E63)

    Surface(
        shape = RoundedCornerShape(if (compact) 11.dp else 14.dp),
        color = bgColor,
        border = BorderStroke(if (compact) 1.3.dp else 1.6.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .testTag("proof_upload_reminder_banner"),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 10.dp else 14.dp,
                vertical = if (compact) 8.dp else 11.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 28.dp else 34.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = "স্ক্রিনশট আপলোড নির্দেশনা",
                    tint = iconTint,
                    modifier = Modifier.size(if (compact) 16.dp else 18.dp),
                )
            }
            Spacer(Modifier.width(if (compact) 8.dp else 12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "স্ক্রিনশট প্রুফ রিমাইন্ডার",
                    color = titleColor,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.2.sp,
                    ),
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = "উইনিং দিতে দেরি হলে ম্যাচের স্ক্রিনশট আপলোড করবেন।",
                    color = bodyColor,
                    style = if (compact) {
                        MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    } else {
                        MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    },
                )
            }
        }
    }
}
