package com.example

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.credentials.CredentialManager
import coil.imageLoader
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ArenaCatalog
import com.example.data.ArenaLanguage
import com.example.data.ArenaNotificationHelper
import com.example.data.ArenaNotificationScheduler
import com.example.data.ArenaRepository
import com.example.data.ArenaToastLocalizer
import com.example.data.DeviceIdentity
import com.example.data.LocalArenaLanguage
import com.example.data.ThemePreferences
import com.example.data.model.AppScreen
import com.example.data.model.BottomNavTab
import com.example.data.model.MatchDealStatus
import com.example.data.model.ModePrizePreset
import com.example.data.model.PaymentConfig
import com.example.data.model.TxStatus
import com.example.data.model.TxType
import com.example.data.model.UiState
import com.example.ui.auth.performSignOut
import com.example.ui.components.ArenaBottomBar
import com.example.ui.components.ArenaSplashScreen
import com.example.ui.components.NotificationPromptDialog
import com.example.ui.components.NotificationsInboxDialog
import com.example.ui.screens.AddMoneyScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GameModesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MatchDealScreen
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.MatchListScreen
import com.example.ui.screens.MyJoinedMatchesScreen
import com.example.ui.screens.PaymentGatewayScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReferEarnScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SupportChatScreen
import com.example.ui.screens.TermsScreen
import com.example.ui.screens.VideoReportScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WithdrawScreen
import com.example.ui.theme.BattleArenaTheme
import com.example.ui.viewmodel.ArenaViewModel
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private sealed interface RootStage {
    data object Splash : RootStage
    data object MissingConfig : RootStage
    data object Auth : RootStage
    data class SignedIn(val user: FirebaseUser) : RootStage
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        val themePrefs = ThemePreferences(applicationContext)

        setContent {
            val isDarkTheme by themePrefs.isDarkTheme.collectAsStateWithLifecycle(initialValue = true)
            val appLanguage by themePrefs.appLanguage.collectAsStateWithLifecycle(initialValue = ArenaLanguage.BN)
            val notifPromptShown by themePrefs.notifPromptShown.collectAsStateWithLifecycle(initialValue = true)
            val scope = rememberCoroutineScope()

            var repository by remember { mutableStateOf<ArenaRepository?>(null) }
            var currentUser by remember { mutableStateOf<FirebaseUser?>(null) }
            var deviceKey by remember { mutableStateOf("") }
            var splashLogoBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
            var splashTimerDone by remember { mutableStateOf(false) }
            var firebaseConfigMissing by remember { mutableStateOf(false) }
            var initAttempt by remember { mutableStateOf(0) }
            var appliedDarkBarStyle by remember { mutableStateOf(true) }

            // Update only light/dark system bar icon appearance on theme change without re-running
            // enableEdgeToEdge() (which forces a WMS SurfaceSyncGroup relayout mid-transition).
            LaunchedEffect(isDarkTheme, splashTimerDone) {
                if (!splashTimerDone) return@LaunchedEffect
                if (appliedDarkBarStyle != isDarkTheme) {
                    appliedDarkBarStyle = isDarkTheme
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    controller.isAppearanceLightStatusBars = !isDarkTheme
                    controller.isAppearanceLightNavigationBars = !isDarkTheme
                }
            }

            // Wait for first frames to commit before running Firebase/IO/Coil initialization
            // so WindowManager SurfaceSyncGroup finishes promptly on cold start.
            LaunchedEffect(initAttempt) {
                firebaseConfigMissing = false
                withFrameNanos { }
                withFrameNanos { }
                launch(Dispatchers.IO) {
                    // Warm Coil ImageLoader off the main thread before Auth/Home compose AsyncImages
                    runCatching { applicationContext.imageLoader }
                    val decodedLogo = runCatching {
                        val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                        BitmapFactory.decodeResource(
                            applicationContext.resources,
                            R.drawable.img_battle_arena_logo,
                            opts,
                        )?.asImageBitmap()
                    }.getOrNull()
                    if (decodedLogo != null) {
                        withContext(Dispatchers.Main) {
                            splashLogoBitmap = decodedLogo
                        }
                    }
                    runCatching { ArenaNotificationHelper.ensureChannel(applicationContext) }
                    val computedKey = runCatching {
                        DeviceIdentity.computeDeviceKey(applicationContext)
                    }.getOrDefault("")
                    val firebaseReady = runCatching {
                        FirebaseApp.getApps(applicationContext).isNotEmpty() ||
                            FirebaseApp.initializeApp(applicationContext) != null
                    }.getOrDefault(false)
                    if (!firebaseReady) {
                        withContext(Dispatchers.Main) {
                            deviceKey = computedKey
                            firebaseConfigMissing = true
                        }
                        return@launch
                    }
                    val initResult = runCatching {
                        val initialUser = Firebase.auth.currentUser
                        val repo = ArenaRepository(applicationContext)
                        initialUser to repo
                    }
                    withContext(Dispatchers.Main) {
                        deviceKey = computedKey
                        initResult.onSuccess { (user, repo) ->
                            currentUser = user
                            repository = repo
                            firebaseConfigMissing = false
                        }.onFailure {
                            firebaseConfigMissing = true
                        }
                    }
                }
                delay(420L)
                withFrameNanos { }
                splashTimerDone = true
            }

            DisposableEffect(repository) {
                if (repository == null) {
                    onDispose { }
                } else {
                    val listener = FirebaseAuth.AuthStateListener { auth ->
                        currentUser = auth.currentUser
                    }
                    val registered = runCatching {
                        Firebase.auth.addAuthStateListener(listener)
                    }.isSuccess
                    onDispose {
                        if (registered) {
                            runCatching { Firebase.auth.removeAuthStateListener(listener) }
                        }
                    }
                }
            }

            CompositionLocalProvider(LocalArenaLanguage provides appLanguage) {
                BattleArenaTheme(darkTheme = isDarkTheme) {
                    val stage: RootStage = when {
                        !splashTimerDone -> RootStage.Splash
                        firebaseConfigMissing -> RootStage.MissingConfig
                        repository == null -> RootStage.Splash
                        currentUser == null -> RootStage.Auth
                        else -> RootStage.SignedIn(currentUser!!)
                    }

                    when (stage) {
                        RootStage.Splash -> ArenaSplashScreen(logoBitmap = splashLogoBitmap)
                        RootStage.MissingConfig -> MissingFirebaseConfigScreen(
                            logoBitmap = splashLogoBitmap,
                            onRetry = {
                                splashTimerDone = false
                                initAttempt += 1
                            },
                        )
                        RootStage.Auth -> AuthScreen(
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = { scope.launch { themePrefs.setDarkTheme(!isDarkTheme) } },
                            onAuthSuccess = {
                                currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
                            },
                        )
                        is RootStage.SignedIn -> {
                            val activeRepo = repository
                            if (activeRepo != null) {
                                key(stage.user.uid) {
                                    AuthenticatedBattleArena(
                                        user = stage.user,
                                        repository = activeRepo,
                                        deviceKey = deviceKey,
                                        isDarkTheme = isDarkTheme,
                                        appLanguage = appLanguage,
                                        notifPromptShown = notifPromptShown,
                                        onToggleTheme = { scope.launch { themePrefs.setDarkTheme(!isDarkTheme) } },
                                        onSetAppLanguage = { lang -> scope.launch { themePrefs.setAppLanguage(lang) } },
                                        onMarkNotifPromptShown = { scope.launch { themePrefs.markNotifPromptShown() } },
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

@Composable
private fun AuthenticatedBattleArena(
    user: FirebaseUser,
    repository: ArenaRepository,
    deviceKey: String,
    isDarkTheme: Boolean,
    appLanguage: ArenaLanguage,
    notifPromptShown: Boolean,
    onToggleTheme: () -> Unit,
    onSetAppLanguage: (ArenaLanguage) -> Unit,
    onMarkNotifPromptShown: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { lazy(LazyThreadSafetyMode.NONE) { CredentialManager.create(context) } }

    val viewModel: ArenaViewModel = viewModel(
        key = user.uid,
        factory = remember(user.uid, deviceKey) {
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ArenaViewModel(
                        repository = repository,
                        currentUserId = user.uid,
                        userEmail = user.email,
                        googleDisplayName = user.displayName,
                        emailVerified = user.isEmailVerified,
                        deviceKey = deviceKey,
                    ) as T
                }
            }
        },
    )

    val hasAdminAccess by viewModel.hasAdminAccess.collectAsStateWithLifecycle()
    val isModerator by viewModel.isModerator.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val requestsState by viewModel.walletRequestsState.collectAsStateWithLifecycle()
    val registrationsState by viewModel.registrationsState.collectAsStateWithLifecycle()
    val tournamentsState by viewModel.tournamentsState.collectAsStateWithLifecycle()
    val paymentConfigState by viewModel.paymentConfigState.collectAsStateWithLifecycle()
    val modePresetsState by viewModel.modePresetsState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val unreadNotificationsCount by viewModel.unreadNotificationsCount.collectAsStateWithLifecycle()
    val recentWinsState by viewModel.recentWinsState.collectAsStateWithLifecycle()
    val adminRequestsState by viewModel.adminRequestsState.collectAsStateWithLifecycle()
    val adminTournamentsState by viewModel.adminTournamentsState.collectAsStateWithLifecycle()
    val adminMatchProofsState by viewModel.adminMatchProofsState.collectAsStateWithLifecycle()
    val matchDealMessagesState by viewModel.matchDealMessagesState.collectAsStateWithLifecycle()
    val matchDealsState by viewModel.matchDealsState.collectAsStateWithLifecycle()
    val adminMatchDealsState by viewModel.adminMatchDealsState.collectAsStateWithLifecycle()
    val privateDealMessagesState by viewModel.privateDealMessagesState.collectAsStateWithLifecycle()
    val dealCredentialsMap by viewModel.dealCredentialsMap.collectAsStateWithLifecycle()
    val myVideoReportsState by viewModel.myVideoReportsState.collectAsStateWithLifecycle()
    val adminVideoReportsState by viewModel.adminVideoReportsState.collectAsStateWithLifecycle()
    val proofMatchParticipantsMap by viewModel.proofMatchParticipantsMap.collectAsStateWithLifecycle()
    val deviceBannedMessage by viewModel.deviceBannedMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val myRequests = (requestsState as? UiState.Success)?.data.orEmpty()
    val registrations = (registrationsState as? UiState.Success)?.data.orEmpty()
    val tournaments = (tournamentsState as? UiState.Success)?.data.orEmpty()
    val paymentConfig = (paymentConfigState as? UiState.Success)?.data ?: PaymentConfig()
    val modePresets = (modePresetsState as? UiState.Success)?.data ?: emptyMap()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val recentWins = (recentWinsState as? UiState.Success)?.data.orEmpty()
    val adminRequests = (adminRequestsState as? UiState.Success)?.data.orEmpty()
    val adminMatchProofs = (adminMatchProofsState as? UiState.Success)?.data.orEmpty()
    val matchDealMessages = (matchDealMessagesState as? UiState.Success)?.data.orEmpty()
    val matchDeals = (matchDealsState as? UiState.Success)?.data.orEmpty()
    val adminMatchDeals = (adminMatchDealsState as? UiState.Success)?.data.orEmpty()
    val privateDealMessages = (privateDealMessagesState as? UiState.Success)?.data.orEmpty()
    val myVideoReports = (myVideoReportsState as? UiState.Success)?.data.orEmpty()
    val adminVideoReports = (adminVideoReportsState as? UiState.Success)?.data.orEmpty()

    var activePrivateDealId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(activePrivateDealId) {
        viewModel.selectPrivateDeal(activePrivateDealId)
    }

    LaunchedEffect(matchDeals, adminMatchDeals, hasAdminAccess) {
        val visibleForCredentials = if (hasAdminAccess) (matchDeals + adminMatchDeals).distinctBy { it.id } else matchDeals
        viewModel.loadDealCredentialsIfAuthorized(visibleForCredentials, hasAdminAccess)
    }

    val openDealsCount = remember(matchDeals, user.uid) {
        matchDeals.count {
            (it.parsedStatus == MatchDealStatus.PENDING_INVITE && it.opponentUid == user.uid) ||
                it.parsedStatus == MatchDealStatus.NEGOTIATING ||
                it.parsedStatus == MatchDealStatus.ADMIN_REVIEW ||
                it.parsedStatus == MatchDealStatus.SCHEDULED
        }
    }

    val pendingRequestsCount = remember(adminRequests) {
        adminRequests.count {
            it.parsedStatus == TxStatus.PENDING &&
                (it.parsedType == TxType.DEPOSIT || it.parsedType == TxType.WITHDRAWAL)
        }
    }

    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Main(BottomNavTab.HOME)) }
    var videoReportInitialCode by remember { mutableStateOf("") }
    var showNotifPromptDialog by remember { mutableStateOf(false) }
    var showNotifInboxDialog by remember { mutableStateOf(false) }
    val alertedAdminDealIds = remember { mutableSetOf<String>() }
    val snackbarHostState = remember { SnackbarHostState() }

    // Notify admin locally when a new dual-approved deal enters ADMIN_REVIEW
    LaunchedEffect(hasAdminAccess, adminMatchDeals, profile?.notificationsEnabled) {
        if (hasAdminAccess && profile?.notificationsEnabled == true) {
            adminMatchDeals.filter { it.parsedStatus == MatchDealStatus.ADMIN_REVIEW }.forEach { deal ->
                if (alertedAdminDealIds.add(deal.id)) {
                    withContext(Dispatchers.IO) {
                        ArenaNotificationHelper.showNotification(
                            context = context,
                            notifId = "deal_review_${deal.id}",
                            title = "নতুন ম্যাচ ডিল অ্যাপ্রুভাল #${deal.dealCode}",
                            message = "${deal.creatorTag} বনাম ${deal.opponentTag} · এন্ট্রি ৳${deal.entryFee} · রুম পাসওয়ার্ড দিন।",
                            type = "DEAL_APPROVAL_REQUEST",
                        )
                    }
                }
            }
        }
    }

    val latestLanguage by rememberUpdatedState(appLanguage)
    LaunchedEffect(viewModel) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(ArenaToastLocalizer.localize(msg, latestLanguage))
        }
    }

    val notifPrefs = remember(context) { ThemePreferences(context.applicationContext) }

    LaunchedEffect(deviceBannedMessage) {
        val banMsg = deviceBannedMessage
        if (!banMsg.isNullOrBlank()) {
            ArenaNotificationScheduler.cancelAllScheduled(context)
            android.widget.Toast.makeText(context, banMsg, android.widget.Toast.LENGTH_LONG).show()
            performSignOut(credentialManager.value, scope)
        }
    }

    // Keep persistent background WorkManager + pre-match AlarmManager checks synced when alerts are enabled
    LaunchedEffect(profile?.notificationsEnabled, profile?.banned) {
        val enabled = profile?.notificationsEnabled == true && profile.banned != true
        delay(300L)
        withContext(Dispatchers.IO) {
            notifPrefs.setNotificationsEnabledLocal(enabled)
            if (enabled) {
                ArenaNotificationScheduler.ensurePeriodicSync(context)
            } else {
                ArenaNotificationScheduler.cancelAllScheduled(context)
            }
        }
    }

    LaunchedEffect(registrations, profile?.notificationsEnabled, profile?.banned) {
        if (profile?.notificationsEnabled == true && profile.banned != true) {
            delay(350L)
            withContext(Dispatchers.IO) {
                ArenaNotificationScheduler.schedulePreMatchChecks(context, registrations)
            }
        }
    }

    // Fire local Android notifications reliably across foreground & background via shared DataStore deduplication
    LaunchedEffect(notificationsState, profile?.notificationsEnabled, profile?.userId) {
        val state = notificationsState
        val activeProfile = profile
        if (state is UiState.Success && activeProfile != null) {
            val alertsAllowed = activeProfile.notificationsEnabled && !activeProfile.banned
            val unseen = withContext(Dispatchers.IO) {
                notifPrefs.filterAndMarkUnseenNotifications(
                    userId = activeProfile.userId,
                    items = state.data,
                    canNotify = alertsAllowed,
                )
            }
            if (unseen.isNotEmpty() && alertsAllowed) {
                withContext(Dispatchers.IO) {
                    unseen.take(5).forEach { item ->
                        ArenaNotificationHelper.showNotification(
                            context = context,
                            notifId = item.id,
                            title = item.title,
                            message = item.message,
                            type = item.type,
                        )
                    }
                }
            }
        }
    }

    LaunchedEffect(notifPromptShown, profile?.userId) {
        if (profile == null) return@LaunchedEffect
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                if (!profile.notificationsEnabled) viewModel.setNotificationsEnabled(true)
                if (!notifPromptShown) onMarkNotifPromptShown()
            } else if (!notifPromptShown) {
                delay(1500L)
                showNotifPromptDialog = true
            }
        } else if (!notifPromptShown) {
            if (!profile.notificationsEnabled) viewModel.setNotificationsEnabled(true)
            onMarkNotifPromptShown()
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        onMarkNotifPromptShown()
        viewModel.setNotificationsEnabled(granted)
        if (granted) {
            ArenaNotificationScheduler.ensurePeriodicSync(context)
            ArenaNotificationScheduler.triggerImmediateSync(context)
        } else {
            ArenaNotificationScheduler.cancelAllScheduled(context)
        }
    }

    val goHome: () -> Unit = { currentScreen = AppScreen.Main(BottomNavTab.HOME) }
    val goProfile: () -> Unit = { currentScreen = AppScreen.Main(BottomNavTab.PROFILE) }

    val openTelegramDirect: () -> Unit = {
        val rawUrl = paymentConfig.telegramSupportUrl.trim()
        if (rawUrl.isNotBlank()) {
            val normalized = when {
                rawUrl.startsWith("http://", ignoreCase = true) ||
                    rawUrl.startsWith("https://", ignoreCase = true) ||
                    rawUrl.startsWith("tg://", ignoreCase = true) -> rawUrl
                rawUrl.startsWith("@") -> "https://t.me/${rawUrl.removePrefix("@")}"
                else -> "https://$rawUrl"
            }
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized))
                context.startActivity(intent)
            } catch (_: ActivityNotFoundException) {
                currentScreen = AppScreen.SupportChat
            } catch (_: Exception) {
                currentScreen = AppScreen.SupportChat
            }
        } else {
            currentScreen = AppScreen.SupportChat
        }
    }

    val openExternalVideoUrl: (String) -> Unit = { rawUrl ->
        val trimmed = rawUrl.trim()
        if (trimmed.isNotBlank()) {
            val normalized = when {
                trimmed.startsWith("http://", ignoreCase = true) ||
                    trimmed.startsWith("https://", ignoreCase = true) -> trimmed
                else -> "https://$trimmed"
            }
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized))
                context.startActivity(intent)
            } catch (_: ActivityNotFoundException) {
                viewModel.emitMessage("ভিডিও লিঙ্ক ওপেন করা যায়নি।")
            } catch (_: Exception) {
                viewModel.emitMessage("সঠিক ভিডিও লিঙ্ক পাওয়া যায়নি।")
            }
        }
    }

    // Hardware back handling for sub-screens
    if (currentScreen !is AppScreen.Main) {
        BackHandler {
            currentScreen = when (val cur = currentScreen) {
                is AppScreen.MatchDetail -> {
                    val modeId = tournaments.firstOrNull { it.id == cur.matchId }?.modeId
                    viewModel.selectMatchForDetail(null)
                    if (modeId != null) {
                        AppScreen.MatchList(modeId)
                    } else {
                        AppScreen.FreeFireModes
                    }
                }
                is AppScreen.MatchList -> {
                    if (ArenaCatalog.isEFootballMode(cur.modeId)) AppScreen.EFootballModes else AppScreen.FreeFireModes
                }
                is AppScreen.EFootballModes,
                is AppScreen.FreeFireModes -> AppScreen.Main(BottomNavTab.HOME)
                is AppScreen.PaymentGateway -> AppScreen.AddMoney
                is AppScreen.AddMoney -> AppScreen.Wallet(0)
                is AppScreen.Withdraw -> AppScreen.Wallet(1)
                is AppScreen.Wallet,
                is AppScreen.Leaderboard,
                is AppScreen.MyJoinedMatches,
                is AppScreen.ReferEarn,
                is AppScreen.Terms,
                is AppScreen.AdminPanel -> AppScreen.Main(BottomNavTab.PROFILE)
                else -> AppScreen.Main(BottomNavTab.HOME)
            }
        }
    } else {
        val tab = (currentScreen as AppScreen.Main).tab
        if (tab != BottomNavTab.HOME) {
            BackHandler { goHome() }
        }
    }

    val playerTag = profile?.gamerTag?.ifBlank { profile.displayName } ?: "PLAYER"

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    val isBothMain = initialState is AppScreen.Main && targetState is AppScreen.Main
                    if (isBothMain) {
                        fadeIn(tween(110)) togetherWith fadeOut(tween(90))
                    } else if (targetState is AppScreen.Main) {
                        (slideInHorizontally(tween(135)) { -it / 6 } + fadeIn(tween(115))) togetherWith
                            (slideOutHorizontally(tween(115)) { it / 6 } + fadeOut(tween(95)))
                    } else {
                        (slideInHorizontally(tween(135)) { it / 5 } + fadeIn(tween(115))) togetherWith
                            (slideOutHorizontally(tween(115)) { -it / 6 } + fadeOut(tween(95)))
                    }
                },
                label = "screenTransition",
            ) { screen ->
                when (screen) {
                    is AppScreen.Main -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(WindowInsets.safeDrawing),
                            ) {
                                when (screen.tab) {
                                    BottomNavTab.SHOP -> ShopScreen(
                                        notifyEnabled = profile?.notifyShop == true,
                                        isBusy = isBusy,
                                        onToggleNotify = { enabled -> viewModel.toggleShopNotify(enabled) },
                                    )
                                    BottomNavTab.HOME -> HomeScreen(
                                        balance = profile?.balance ?: 0L,
                                        isDarkTheme = isDarkTheme,
                                        tournaments = tournaments,
                                        recentWins = recentWins,
                                        announcement = paymentConfig.announcement,
                                        depositGuideVideoUrl = paymentConfig.depositGuideVideoUrl,
                                        isAdmin = hasAdminAccess,
                                        pendingRequestsCount = pendingRequestsCount,
                                        notificationsEnabled = profile?.notificationsEnabled == true,
                                        unreadNotificationsCount = unreadNotificationsCount,
                                        openDealsCount = openDealsCount,
                                        banned = profile?.banned == true,
                                        banReason = profile?.banReason.orEmpty(),
                                        onToggleTheme = onToggleTheme,
                                        onWalletClick = { currentScreen = AppScreen.Wallet(0) },
                                        onOpenFreeFireModes = { currentScreen = AppScreen.FreeFireModes },
                                        onOpenEFootballModes = { currentScreen = AppScreen.EFootballModes },
                                        onOpenLeaderboard = { currentScreen = AppScreen.Leaderboard },
                                        onOpenMatchDeals = { currentScreen = AppScreen.MatchDeals },
                                        onOpenVideoReport = {
                                            videoReportInitialCode = ""
                                            currentScreen = AppScreen.VideoReport
                                        },
                                        onOpenSupport = openTelegramDirect,
                                        onOpenVideoUrl = openExternalVideoUrl,
                                        onOpenNotifications = {
                                            viewModel.markNotificationsRead()
                                            showNotifInboxDialog = true
                                        },
                                        onOpenAdmin = {
                                            if (hasAdminAccess) currentScreen = AppScreen.AdminPanel
                                        },
                                    )
                                    BottomNavTab.PROFILE -> ProfileScreen(
                                        profile = profile,
                                        isDarkTheme = isDarkTheme,
                                        appLanguage = appLanguage,
                                        isAdmin = hasAdminAccess,
                                        isPrimaryAdmin = viewModel.isPrimaryAdmin,
                                        isModerator = isModerator,
                                        pendingRequestsCount = pendingRequestsCount,
                                        isBusy = isBusy,
                                        onWalletClick = { currentScreen = AppScreen.Wallet(0) },
                                        onAddMoney = { currentScreen = AppScreen.AddMoney },
                                        onAllStatements = { currentScreen = AppScreen.Wallet(2) },
                                        onReferEarn = { currentScreen = AppScreen.ReferEarn },
                                        onLeaderboard = { currentScreen = AppScreen.Leaderboard },
                                        onMyMatches = { currentScreen = AppScreen.MyJoinedMatches },
                                        onToggleTheme = onToggleTheme,
                                        onSetAppLanguage = onSetAppLanguage,
                                        onSupportChat = openTelegramDirect,
                                        onTerms = { currentScreen = AppScreen.Terms },
                                        onOpenAdmin = {
                                            if (hasAdminAccess) currentScreen = AppScreen.AdminPanel
                                        },
                                        onCopyToast = { viewModel.emitMessage(it) },
                                        onUpdateProfile = { name, tag, ffUid, done ->
                                            viewModel.updateProfile(name, tag, ffUid, done)
                                        },
                                        onLogout = {
                                            ArenaNotificationScheduler.cancelAllScheduled(context)
                                            performSignOut(credentialManager.value, scope)
                                        },
                                    )
                                }
                            }

                            ArenaBottomBar(
                                selectedTab = screen.tab,
                                onSelect = { tab -> currentScreen = AppScreen.Main(tab) },
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                        }
                    }

                    AppScreen.FreeFireModes -> GameModesScreen(
                        title = "FREE FIRE MATCHES",
                        modes = ArenaCatalog.freeFireModes,
                        tournaments = tournaments,
                        onBack = goHome,
                        onSelectMode = { mode -> currentScreen = AppScreen.MatchList(mode.id) },
                    )

                    AppScreen.EFootballModes -> GameModesScreen(
                        title = "E FOOTBALL",
                        modes = ArenaCatalog.eFootballModes,
                        tournaments = tournaments,
                        onBack = goHome,
                        onSelectMode = { mode -> currentScreen = AppScreen.MatchList(mode.id) },
                    )

                    is AppScreen.MatchList -> MatchListScreen(
                        mode = ArenaCatalog.modeById(screen.modeId),
                        tournaments = tournaments,
                        registrations = registrations,
                        profile = profile,
                        isBusy = isBusy,
                        isAdmin = hasAdminAccess,
                        modePresets = modePresets,
                        onCreateTournamentInMode = if (hasAdminAccess) {
                            { modeId, title, sched, map, type, prize, perKill, entry, slots, rId, rPass, startAtMillis, rankCount, rankPrizes, saveAsPreset, done ->
                                viewModel.adminCreateTournament(
                                    modeId, title, sched, map, type, prize, perKill, entry, slots, rId, rPass, startAtMillis, rankCount, rankPrizes, saveAsPreset, done,
                                )
                            }
                        } else null,
                        onBack = {
                            currentScreen = if (ArenaCatalog.isEFootballMode(screen.modeId)) {
                                AppScreen.EFootballModes
                            } else {
                                AppScreen.FreeFireModes
                            }
                        },
                        onWalletClick = { currentScreen = AppScreen.Wallet(0) },
                        onOpenAdmin = {
                            if (hasAdminAccess) currentScreen = AppScreen.AdminPanel
                        },
                        onCopyToast = { viewModel.emitMessage(it) },
                        onOpenMatchDetail = { match ->
                            viewModel.selectMatchForDetail(match.id)
                            currentScreen = AppScreen.MatchDetail(match.id)
                        },
                        onJoinMatch = { match, slotCount, playerNames, ffUid, done ->
                            if (profile != null) {
                                viewModel.joinTournament(profile, match, slotCount, playerNames, ffUid, done)
                            } else {
                                viewModel.emitMessage("প্রোফাইল লোড হচ্ছে, অনুগ্রহ করে একটু অপেক্ষা করুন।")
                            }
                        },
                    )

                    is AppScreen.MatchDetail -> {
                        LaunchedEffect(screen.matchId) {
                            viewModel.selectMatchForDetail(screen.matchId)
                        }
                        val selectedMatchParticipantsState by viewModel.selectedMatchParticipantsState.collectAsStateWithLifecycle()
                        val selectedMatchProofsState by viewModel.selectedMatchProofsState.collectAsStateWithLifecycle()
                        val selectedParticipants = (selectedMatchParticipantsState as? UiState.Success)?.data.orEmpty()
                        val selectedProofs = (selectedMatchProofsState as? UiState.Success)?.data.orEmpty()
                        val match = tournaments.firstOrNull { it.id == screen.matchId || it.matchCode == screen.matchId }
                        MatchDetailScreen(
                            tournament = match,
                            participants = selectedParticipants,
                            matchProofs = selectedProofs,
                            registrations = registrations,
                            profile = profile,
                            matchGuideVideoUrl = paymentConfig.matchGuideVideoUrl,
                            isBusy = isBusy,
                            isAdmin = hasAdminAccess,
                            onBack = {
                                val modeId = match?.modeId
                                viewModel.selectMatchForDetail(null)
                                currentScreen = if (modeId != null) AppScreen.MatchList(modeId) else AppScreen.FreeFireModes
                            },
                            onWalletClick = { currentScreen = AppScreen.Wallet(0) },
                            onCopyToast = { viewModel.emitMessage(it) },
                            onOpenVideoUrl = openExternalVideoUrl,
                            onSubmitProof = { mId, mTitle, uId, gTag, sNum, b64, note, done ->
                                viewModel.submitMatchProof(mId, mTitle, uId, gTag, sNum, b64, note, done)
                            },
                            onJoinMatch = { t, slotCount, playerNames, ffUid, done ->
                                if (profile != null) {
                                    viewModel.joinTournament(profile, t, slotCount, playerNames, ffUid, done)
                                } else {
                                    viewModel.emitMessage("প্রোফাইল লোড হচ্ছে, অনুগ্রহ করে একটু অপেক্ষা করুন।")
                                }
                            },
                        )
                    }

                    is AppScreen.Wallet -> WalletScreen(
                        profile = profile,
                        requests = myRequests,
                        isBusy = isBusy,
                        initialTab = screen.initialTab,
                        onBack = goProfile,
                        onAddMoney = { currentScreen = AppScreen.AddMoney },
                        onWithdraw = { currentScreen = AppScreen.Withdraw },
                        onTransferToDeposit = { amt, done ->
                            if (profile != null) {
                                viewModel.transferWinningToDeposit(profile, amt, done)
                            } else {
                                viewModel.emitMessage("প্রোফাইল লোড হচ্ছে, অনুগ্রহ করে একটু অপেক্ষা করুন।")
                            }
                        },
                    )

                    AppScreen.AddMoney -> AddMoneyScreen(
                        isBusy = isBusy,
                        onBack = { currentScreen = AppScreen.Wallet(0) },
                        onProceedToPayment = { amt ->
                            val invoice = "INV${System.currentTimeMillis().toString().takeLast(10)}"
                            currentScreen = AppScreen.PaymentGateway(amount = amt, invoiceId = invoice)
                        },
                    )

                    is AppScreen.PaymentGateway -> PaymentGatewayScreen(
                        playerTag = playerTag,
                        amount = screen.amount,
                        invoiceId = screen.invoiceId,
                        paymentConfig = paymentConfig,
                        isBusy = isBusy,
                        onClose = { currentScreen = AppScreen.AddMoney },
                        onCopyToast = { viewModel.emitMessage(it) },
                        onSubmitDeposit = { channel, trxId ->
                            viewModel.submitDeposit(
                                playerTag = playerTag,
                                amount = screen.amount,
                                provider = channel.displayName,
                                trxId = trxId,
                                invoiceId = screen.invoiceId,
                                onDone = { _ -> currentScreen = AppScreen.Wallet(0) },
                            )
                        },
                    )

                    AppScreen.Withdraw -> WithdrawScreen(
                        profile = profile,
                        paymentConfig = paymentConfig,
                        isBusy = isBusy,
                        onBack = { currentScreen = AppScreen.Wallet(1) },
                        onSubmitWithdraw = { channel, number, amount ->
                            if (profile != null) {
                                viewModel.submitWithdraw(
                                    profile = profile,
                                    provider = channel.displayName,
                                    walletNumber = number,
                                    amount = amount,
                                    onDone = { currentScreen = AppScreen.Wallet(1) },
                                )
                            } else {
                                viewModel.emitMessage("প্রোফাইল লোড হচ্ছে, অনুগ্রহ করে একটু অপেক্ষা করুন।")
                            }
                        },
                    )

                    AppScreen.Leaderboard -> {
                        val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
                        val leaderboard = (leaderboardState as? UiState.Success)?.data.orEmpty()
                        LeaderboardScreen(
                            entries = leaderboard,
                            onBack = goProfile,
                        )
                    }

                    AppScreen.MyJoinedMatches -> MyJoinedMatchesScreen(
                        registrations = registrations,
                        tournaments = tournaments,
                        onCopyToast = { viewModel.emitMessage(it) },
                        onBack = goProfile,
                    )

                    AppScreen.ReferEarn -> ReferEarnScreen(
                        profile = profile,
                        onCopyToast = { viewModel.emitMessage(it) },
                        onBack = goProfile,
                    )

                    AppScreen.SupportChat -> {
                        val supportState by viewModel.supportMessagesState.collectAsStateWithLifecycle()
                        val mySupport = (supportState as? UiState.Success)?.data.orEmpty()
                        SupportChatScreen(
                            messages = mySupport,
                            playerTag = playerTag,
                            isBusy = isBusy,
                            telegramSupportUrl = paymentConfig.telegramSupportUrl,
                            onOpenTelegram = openTelegramDirect,
                            onBack = goHome,
                            onSendMessage = { cat, text, done ->
                                viewModel.sendSupportMessage(playerTag, cat, text, done)
                            },
                        )
                    }

                    AppScreen.MatchDeals -> MatchDealScreen(
                        profile = profile,
                        messages = matchDealMessages,
                        deals = matchDeals,
                        privateRoomMessages = privateDealMessages,
                        activePrivateDealId = activePrivateDealId,
                        dealCredentialsMap = dealCredentialsMap,
                        isAdmin = hasAdminAccess,
                        isBusy = isBusy,
                        onBack = {
                            activePrivateDealId = null
                            goHome()
                        },
                        onSelectPrivateDeal = { dealId -> activePrivateDealId = dealId },
                        onCopyToast = { viewModel.emitMessage(it) },
                        onOpenVideoReport = { code ->
                            videoReportInitialCode = code
                            currentScreen = AppScreen.VideoReport
                        },
                        onSendMessage = { msg, done ->
                            viewModel.sendMatchDealMessage(playerTag, msg, done)
                        },
                        onSendPrivateMessage = { dealId, msg, done ->
                            viewModel.sendPrivateDealMessage(dealId, playerTag, msg, done)
                        },
                        onSearchUsernames = { q -> viewModel.searchUsernames(q) },
                        onSendUsernameChallenge = { targetTag, gameCategory, modeLabel, mapName, entryFee, rulesNote, scheduleLabel, done ->
                            val currentProfile = profile
                            if (currentProfile != null) {
                                viewModel.sendUsernameChallenge(
                                    profile = currentProfile,
                                    targetGamerTag = targetTag,
                                    gameCategory = gameCategory,
                                    modeLabel = modeLabel,
                                    mapName = mapName,
                                    entryFee = entryFee,
                                    rulesNote = rulesNote,
                                    scheduleLabel = scheduleLabel,
                                    onDone = done,
                                )
                            } else {
                                viewModel.emitMessage("প্রোফাইল লোড হয়নি। একটু অপেক্ষা করুন।")
                            }
                        },
                        onRespondInvite = { deal, accept, onAcceptedRoom, onDeclined ->
                            val currentProfile = profile
                            if (currentProfile != null) {
                                viewModel.respondToChallengeInvite(
                                    profile = currentProfile,
                                    deal = deal,
                                    accept = accept,
                                    onAcceptedOpenRoom = onAcceptedRoom,
                                    onDeclined = onDeclined,
                                )
                            } else {
                                viewModel.emitMessage("প্রোফাইল লোড হয়নি। একটু অপেক্ষা করুন।")
                            }
                        },
                        onUpdateDealTerms = { deal, gameCategory, modeLabel, mapName, entryFee, rulesNote, scheduleLabel, done ->
                            viewModel.updateDealTerms(
                                deal = deal,
                                gameCategory = gameCategory,
                                modeLabel = modeLabel,
                                mapName = mapName,
                                entryFee = entryFee,
                                rulesNote = rulesNote,
                                scheduleLabel = scheduleLabel,
                                onDone = done,
                            )
                        },
                        onApproveDeal = { deal, done ->
                            viewModel.approveDealTerms(deal, done)
                        },
                    )

                    AppScreen.VideoReport -> VideoReportScreen(
                        playerTag = playerTag,
                        myReports = myVideoReports,
                        isBusy = isBusy,
                        initialMatchOrDealCode = videoReportInitialCode,
                        onBack = goHome,
                        onInspectVideo = { ctx, uri -> viewModel.inspectReportVideo(ctx, uri) },
                        onSubmitReport = { ctx, prepared, reportedTag, matchCode, reason, desc, onProgress, onDone ->
                            viewModel.submitVideoReport(
                                context = ctx,
                                prepared = prepared,
                                reporterTag = playerTag,
                                reportedTag = reportedTag,
                                matchOrDealCode = matchCode,
                                reasonCategory = reason,
                                description = desc,
                                onProgress = onProgress,
                                onDone = onDone,
                            )
                        },
                    )

                    AppScreen.Terms -> TermsScreen(onBack = goProfile)

                    AppScreen.AdminPanel -> {
                        if (hasAdminAccess) {
                            val moderatorsState by viewModel.moderatorsState.collectAsStateWithLifecycle()
                            val adminIncomingPaymentsState by viewModel.adminIncomingPaymentsState.collectAsStateWithLifecycle()
                            val adminSupportState by viewModel.adminSupportState.collectAsStateWithLifecycle()
                            val adminUsersState by viewModel.adminUsersState.collectAsStateWithLifecycle()
                            val adminMatchParticipantsState by viewModel.adminMatchParticipantsState.collectAsStateWithLifecycle()

                            val moderators = (moderatorsState as? UiState.Success)?.data.orEmpty()
                            val adminIncomingPayments = (adminIncomingPaymentsState as? UiState.Success)?.data.orEmpty()
                            val adminSupport = (adminSupportState as? UiState.Success)?.data.orEmpty()
                            val adminUsers = (adminUsersState as? UiState.Success)?.data.orEmpty()
                            val adminMatchParticipants = (adminMatchParticipantsState as? UiState.Success)?.data.orEmpty()
                            val adminTournaments = (adminTournamentsState as? UiState.Success)?.data ?: tournaments
                            val adminSyncError = listOfNotNull(
                                (adminRequestsState as? UiState.Error)?.message,
                                (adminTournamentsState as? UiState.Error)?.message,
                                (adminMatchProofsState as? UiState.Error)?.message,
                                (adminUsersState as? UiState.Error)?.message,
                                (adminSupportState as? UiState.Error)?.message,
                            ).firstOrNull()

                            AdminPanelScreen(
                                allRequests = adminRequests,
                                incomingPayments = adminIncomingPayments,
                                tournaments = adminTournaments,
                                allUsers = adminUsers,
                                allSupport = adminSupport,
                                paymentConfig = paymentConfig,
                                modePresets = modePresets,
                                adminMatchParticipants = adminMatchParticipants,
                                adminMatchParticipantsLoading = adminMatchParticipantsState is UiState.Loading,
                                matchProofs = adminMatchProofs,
                                matchDeals = adminMatchDeals,
                                dealCredentialsMap = dealCredentialsMap,
                                videoReports = adminVideoReports,
                                proofMatchParticipantsMap = proofMatchParticipantsMap,
                                isPrimaryAdmin = viewModel.isPrimaryAdmin,
                                moderators = moderators,
                                isBusy = isBusy,
                                syncError = adminSyncError,
                                onBack = goProfile,
                                onCopyToast = { viewModel.emitMessage(it) },
                                onSelectMatchForAdmin = { viewModel.selectMatchForAdmin(it) },
                                onLoadParticipantsForProofMatch = { matchId ->
                                    viewModel.loadParticipantsForProofMatch(matchId)
                                },
                                onApproveRequest = { req, confirmedAmt, done ->
                                    viewModel.adminApproveRequest(req, confirmedAmt, done)
                                },
                                onRejectRequest = { req, reason -> viewModel.adminRejectRequest(req, reason) },
                                onReviewMatchProof = { matchId, proofId, newStatus, done ->
                                    viewModel.adminReviewMatchProof(matchId, proofId, newStatus, done)
                                },
                                onApproveProofAndReward = { proof, rewardAmt, rewardNote, done ->
                                    viewModel.adminApproveMatchProofAndReward(proof, rewardAmt, rewardNote, done)
                                },
                                onApproveAndFixDeal = { deal, winningPrize, roomId, roomPass, schedLabel, done ->
                                    viewModel.adminApproveAndFixDeal(deal, winningPrize, roomId, roomPass, schedLabel, done)
                                },
                                onSettleDealWinner = { deal, winnerUid, winnerTag, winningPrizeOverride, done ->
                                    viewModel.adminSettleMatchDeal(deal, winnerUid, winnerTag, winningPrizeOverride, done)
                                },
                                onRefundDeal = { deal, reason, done ->
                                    viewModel.adminRefundMatchDeal(deal, reason, done)
                                },
                                onDownloadReportVideo = { ctx, report ->
                                    viewModel.downloadReportVideo(ctx, report)
                                },
                                onUpdateReportStatus = { reportId, status, note, done ->
                                    viewModel.adminUpdateReportStatus(reportId, status, note, done)
                                },
                                onDeleteReport = { reportId, done ->
                                    viewModel.adminDeleteReport(reportId, done)
                                },
                                onPurgeExpiredReports = { silent, onDone ->
                                    viewModel.adminPurgeExpiredReports(silent, onDone)
                                },
                                onDeleteMatchProof = { matchId, proofId, done ->
                                    viewModel.adminDeleteMatchProof(matchId, proofId, done)
                                },
                                onPurgeExpiredProofs = { silent, onDone ->
                                    viewModel.adminPurgeExpiredMatchProofs(silent, onDone)
                                },
                                onClearAllProofs = { done ->
                                    viewModel.adminDeleteAllMatchProofs(done)
                                },
                                onAddIncomingPayment = { trxId, provider, amt, done ->
                                    viewModel.adminAddIncomingPayment(trxId, provider, amt, done)
                                },
                                onBroadcastNotification = { title, message, type, matchCode, done ->
                                    viewModel.adminBroadcastNotification(title, message, type, matchCode, done)
                                },
                                onAdjustUserBalance = { userProfile, bucket, delta, note, done ->
                                    viewModel.adminAdjustUserBalance(userProfile, bucket, delta, note, done)
                                },
                                onUpdatePlayerDetails = { userProfile, dName, gTag, ffUid, phone, done ->
                                    viewModel.adminUpdatePlayerDetails(userProfile, dName, gTag, ffUid, phone, done)
                                },
                                onSetUserBan = { userProfile, banFlag, reason, done ->
                                    viewModel.adminSetUserBan(userProfile, banFlag, reason, done)
                                },
                                onAddModerator = { targetUser, done ->
                                    viewModel.adminAddModerator(targetUser, done)
                                },
                                onRemoveModerator = { modUid, gamerTag, done ->
                                    viewModel.adminRemoveModerator(modUid, gamerTag, done)
                                },
                                onSaveModePreset = { preset, done ->
                                    viewModel.adminSaveModePreset(preset, done)
                                },
                                onCreateTournament = { modeId, title, sched, map, type, prize, perKill, entry, slots, rId, rPass, startAtMillis, rankCount, rankPrizes, saveAsPreset, done ->
                                    viewModel.adminCreateTournament(
                                        modeId, title, sched, map, type, prize, perKill, entry, slots, rId, rPass, startAtMillis, rankCount, rankPrizes, saveAsPreset, done,
                                    )
                                },
                                onUpdateTournament = { id, status, rId, rPass, schedLabel, startAtMillis, done ->
                                    viewModel.adminUpdateTournament(id, status, rId, rPass, schedLabel, startAtMillis, done)
                                },
                                onToggleTournamentVisibility = { t, hide, done ->
                                    viewModel.adminToggleTournamentVisibility(t, hide, done)
                                },
                                onDeleteTournament = { t, done ->
                                    viewModel.adminDeleteTournament(t, done)
                                },
                                onRefundPlayer = { t, p, done ->
                                    viewModel.adminRefundPlayer(t, p, done)
                                },
                                onPaySingleParticipant = { t, p, kills, killBonusOverride, rankPos, rankPrize, memberSettlements, done ->
                                    viewModel.adminPaySingleParticipant(t, p, kills, killBonusOverride, rankPos, rankPrize, memberSettlements, done)
                                },
                                onAwardTournamentWinnerDirect = { t, winner, prizeAmt, kills, done ->
                                    viewModel.adminAwardTournamentWinnerDirect(t, winner, prizeAmt, kills, done)
                                },
                                onMarkMatchCompleted = { t, participants, done ->
                                    viewModel.adminMarkMatchCompleted(t, participants, done)
                                },
                                onSettleMatchResults = { t, settlements, done ->
                                    viewModel.adminSettleMatchResults(t, settlements, done)
                                },
                                onSavePaymentConfig = { bNum, bOn, bType, nNum, nOn, nType, rNum, rOn, rType, ann, autoOn, autoLimit, wLimit, tgUrl, depVidUrl, matchVidUrl, gwMode, webhookUrl, bAuto, nAuto, rAuto ->
                                    viewModel.adminSavePaymentConfig(
                                        bNum, bOn, bType, nNum, nOn, nType, rNum, rOn, rType, ann, autoOn, autoLimit, wLimit, tgUrl, depVidUrl, matchVidUrl, gwMode, webhookUrl, bAuto, nAuto, rAuto,
                                    )
                                },
                                onReplySupport = { targetUid, tag, cat, reply, done ->
                                    viewModel.adminReplySupport(targetUid, tag, cat, reply, done)
                                },
                            )
                        } else {
                            goHome()
                        }
                    }
                }
            }
        }
    }

    if (showNotifPromptDialog) {
        NotificationPromptDialog(
            onEnable = {
                showNotifPromptDialog = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    onMarkNotifPromptShown()
                    viewModel.setNotificationsEnabled(true)
                }
            },
            onDismiss = {
                showNotifPromptDialog = false
                onMarkNotifPromptShown()
            },
        )
    }

    if (showNotifInboxDialog) {
        NotificationsInboxDialog(
            notifications = notifications,
            pushAlertsEnabled = profile?.notificationsEnabled == true,
            onEnablePushAlerts = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    viewModel.setNotificationsEnabled(true)
                }
            },
            onDismiss = { showNotifInboxDialog = false },
            onCopyToast = { viewModel.emitMessage(it) },
        )
    }
}

@Composable
private fun MissingFirebaseConfigScreen(
    logoBitmap: ImageBitmap?,
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (logoBitmap != null) {
                    Image(
                        bitmap = logoBitmap,
                        contentDescription = "Battle Arena logo",
                        modifier = Modifier.size(72.dp),
                    )
                }
                Text(
                    text = "Battle Arena",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "সার্ভার কনফিগারেশন এখনো যুক্ত করা হয়নি",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "এই APK-তে লাইভ Firebase ফাইল (google-services.json) যুক্ত না থাকায় লগইন ও ডাটাবেস এখন চালু হয়নি। অ্যাডমিন GitHub Secrets-এ GOOGLE_SERVICES_JSON যোগ করে পুনরায় বিল্ড করলেই সবকিছু আগের মতোই চালু হবে।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("retry_firebase_init_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(
                        text = "আবার চেষ্টা করুন",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

