package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.ui.auth.GoogleSignInButton
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.components.ArenaBrandLogoAnimated
import com.example.ui.components.BattleArenaWordmark
import com.example.ui.components.arenaCyberBackdrop
import com.example.ui.theme.ArenaCyan
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.ArenaPurpleBlob
import com.example.ui.theme.LocalArenaColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

@Composable
fun AuthScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { lazy(LazyThreadSafetyMode.NONE) { CredentialManager.create(context) } }
    val arenaColors = LocalArenaColors.current

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Log In, 1 = Create Account
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var autoSignInJob by remember { mutableStateOf<Job?>(null) }
    var hasUserInteracted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(1100L)
        androidx.compose.runtime.withFrameNanos { }
        if (!hasUserInteracted) {
            autoSignInJob = attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager.value,
                onAuthSuccess = onAuthSuccess,
                onUnauthenticated = {},
                scope = scope,
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            autoSignInJob?.cancel()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .arenaCyberBackdrop(arenaColors.isDark),
    ) {
        // Decorative ambient corner blobs matching screenshots
        if (arenaColors.isDark) {
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .offset(x = (-85).dp, y = (-80).dp)
                    .clip(CircleShape)
                    .background(ArenaPurpleBlob.copy(alpha = 0.72f))
                    .align(Alignment.TopStart),
            )
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .offset(x = 95.dp, y = 90.dp)
                    .clip(CircleShape)
                    .background(ArenaPurpleBlob.copy(alpha = 0.6f))
                    .align(Alignment.BottomEnd),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 480.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(10.dp))
                ArenaBrandLogoAnimated(
                    sizeDp = 88,
                    showCornerBrackets = true,
                )

                Spacer(Modifier.height(14.dp))
                BattleArenaWordmark(fontSize = 30)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (selectedTab == 0) "টুর্নামেন্ট অ্যারেনায় প্রবেশ করতে সাইন ইন করুন" else "অফিশিয়াল টুর্নামেন্টে খেলে পুরস্কার জিতুন",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, arenaColors.cardBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AuthMiniStat(Icons.Rounded.Groups, ArenaOrange, "লাইভ টুর্নামেন্ট")
                        Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        AuthMiniStat(Icons.Rounded.EmojiEvents, arenaColors.accentGold, "ডেইলি পুরস্কার")
                        Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        AuthMiniStat(Icons.Rounded.Bolt, arenaColors.accentGreen, "দ্রুত পেআউট")
                    }
                }

                Spacer(Modifier.height(20.dp))
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    border = BorderStroke(
                        1.2.dp,
                        Brush.linearGradient(
                            listOf(
                                ArenaCyan.copy(alpha = 0.45f),
                                arenaColors.cardBorder,
                                ArenaOrange.copy(alpha = 0.45f),
                            )
                        ),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Animated Segmented Toggle
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, arenaColors.cardBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(modifier = Modifier.padding(4.dp)) {
                                listOf("লগ ইন", "নতুন অ্যাকাউন্ট").forEachIndexed { idx, title ->
                                    val active = selectedTab == idx
                                    val tabBg by animateColorAsState(
                                        targetValue = if (active) ArenaOrange else Color.Transparent,
                                        animationSpec = tween(260, easing = FastOutSlowInEasing),
                                        label = "authTabBg_$idx",
                                    )
                                    val tabInk by animateColorAsState(
                                        targetValue = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        animationSpec = tween(220),
                                        label = "authTabInk_$idx",
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(tabBg)
                                            .clickable {
                                                selectedTab = idx
                                                errorMessage = null
                                            }
                                            .testTag("auth_tab_$idx"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = title,
                                            color = tabInk,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                val dir = if (targetState > initialState) 1 else -1
                                (slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 4 * dir } + fadeIn(tween(220)))
                                    .togetherWith(
                                        slideOutHorizontally(tween(200)) { -it / 4 * dir } + fadeOut(tween(180))
                                    )
                            },
                            label = "authModeCard",
                        ) { tab ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (tab == 0) arenaColors.accentGreenContainer else ArenaCyan.copy(alpha = 0.10f),
                                border = BorderStroke(
                                    1.dp,
                                    if (tab == 0) arenaColors.accentGreen.copy(alpha = 0.4f) else ArenaCyan.copy(alpha = 0.4f),
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (tab == 0) Icons.Rounded.VerifiedUser else Icons.Rounded.CloudDone,
                                        contentDescription = "নিরাপদ গুগল সাইন-ইন",
                                        tint = if (tab == 0) arenaColors.accentGreen else ArenaCyan,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = if (tab == 0) "ক্লাউড-ভেরিফায়েড ওয়ান-ট্যাপ লগ ইন" else "ইনস্ট্যান্ট নতুন প্লেয়ার অ্যাকাউন্ট",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (tab == 0) arenaColors.accentGreen else ArenaCyan,
                                        )
                                        Text(
                                            text = if (tab == 0) {
                                                "একবার Google দিয়ে সাইন ইন করলে আপনার ওয়ালেট, উইনিং ও ম্যাচ হিস্ট্রি আজীবন সুরক্ষিত থাকবে। অন্য ফোনেও একই Gmail দিয়ে ঢুকতে পারবেন।"
                                            } else {
                                                "আলাদা পাসওয়ার্ড মনে রাখার ঝামেলা নেই — আপনার Gmail দিয়েই অটোমেটিক ইউনিক Player UID তৈরি ও ক্লাউডে সেভ হবে। Google কখনো আপনার পাসওয়ার্ড শেয়ার করে না।"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }

                        if (errorMessage != null) {
                            Spacer(Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = arenaColors.accentRedContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = errorMessage ?: "",
                                    color = arenaColors.accentRed,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }

                        Spacer(Modifier.height(20.dp))
                        GoogleSignInButton(
                            label = if (selectedTab == 0) "গুগল দিয়ে লগ ইন করুন" else "গুগল দিয়ে অ্যাকাউন্ট তৈরি করুন",
                            isPrimary = true,
                            onBeforeSignIn = {
                                hasUserInteracted = true
                                autoSignInJob?.cancel()
                                errorMessage = null
                            },
                            onAuthSuccess = {
                                errorMessage = null
                                onAuthSuccess()
                            },
                            onAuthError = { msg -> errorMessage = msg },
                            onAuthCancelled = { errorMessage = "সাইন-ইন বাতিল হয়েছে। আবার চেষ্টা করতে উপরে ট্যাপ করুন।" },
                        )

                        Spacer(Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = arenaColors.accentTeal.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, arenaColors.accentTeal.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Protected session",
                                    tint = arenaColors.accentTeal,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "লাইভ ক্লাউড সিঙ্ক · সব ফোনেই একই একাউন্ট ব্যবহারযোগ্য",
                                    color = arenaColors.accentTeal,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = "সুরক্ষা",
                        tint = arenaColors.accentGreen,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "গুগল আইডেন্টিটি ও ফায়ারবেস সিকিউরিটি দ্বারা সুরক্ষিত",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(16.dp))
                Surface(
                    onClick = onToggleTheme,
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, arenaColors.cardBorder),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("auth_theme_toggle"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "থিম পরিবর্তন",
                            tint = arenaColors.accentGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isDarkTheme) "থিম পরিবর্তন (ডার্ক মোড)" else "থিম পরিবর্তন (লাইট মোড)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun AuthMiniStat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
