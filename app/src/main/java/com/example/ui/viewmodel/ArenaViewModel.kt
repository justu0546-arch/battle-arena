package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import android.net.Uri
import com.example.data.ArenaRepository
import com.example.data.MatchDealRepository
import com.example.data.PreparedVideoReport
import com.example.data.VideoReportRepository
import com.example.data.model.ADMIN_EMAIL
import com.example.data.model.ArenaNotification
import com.example.data.model.ChallengePrivateMessage
import com.example.data.model.IncomingPayment
import com.example.data.model.LeaderboardEntry
import com.example.data.model.MatchDeal
import com.example.data.model.MatchDealMessage
import com.example.data.model.MatchDealRoomCredentials
import com.example.data.model.MatchDealStatus
import com.example.data.model.MatchParticipant
import com.example.data.model.MatchProof
import com.example.data.model.MatchRegistration
import com.example.data.model.ModePrizePreset
import com.example.data.model.ModeratorAccess
import com.example.data.model.PaymentConfig
import com.example.data.model.PaymentVerificationMode
import com.example.data.model.PlayerReport
import com.example.data.model.PlayerReportStatus
import com.example.data.model.PlayerSettlementInput
import com.example.data.model.PublicUsernameEntry
import com.example.data.model.RecentWin
import com.example.data.model.SquadMemberResult
import com.example.data.model.SupportMessage
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.WalletRequest
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ArenaViewModel(
    private val repository: ArenaRepository,
    val currentUserId: String,
    val userEmail: String?,
    googleDisplayName: String?,
    emailVerified: Boolean,
    private val deviceKey: String = "",
    private val matchDealRepository: MatchDealRepository = repository.createMatchDealRepository(),
    private val videoReportRepository: VideoReportRepository = repository.createVideoReportRepository(),
) : ViewModel() {

    val isPrimaryAdmin: Boolean =
        emailVerified && userEmail.equals(ADMIN_EMAIL, ignoreCase = true)

    val moderatorAccessState: StateFlow<ModeratorAccess?> =
        repository.observeMyModeratorAccess(currentUserId)
            .catch { emit(null) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), null)

    val isModerator: StateFlow<Boolean> =
        moderatorAccessState.map { !isPrimaryAdmin && it?.active == true }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), false)

    val hasAdminAccess: StateFlow<Boolean> =
        moderatorAccessState.map { isPrimaryAdmin || it?.active == true }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), isPrimaryAdmin)

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _deviceBannedMessage = MutableStateFlow<String?>(null)
    val deviceBannedMessage: StateFlow<String?> = _deviceBannedMessage.asStateFlow()

    private val _lastReadNotificationTime = MutableStateFlow(0L)

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { e -> handleStreamError("profile", e)?.let { emit(UiState.Error(it)) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val walletRequestsState: StateFlow<UiState<List<WalletRequest>>> =
        repository.observeMyWalletRequests(currentUserId)
            .map<List<WalletRequest>, UiState<List<WalletRequest>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("walletRequests", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val registrationsState: StateFlow<UiState<List<MatchRegistration>>> =
        repository.observeRegistrations(currentUserId)
            .map<List<MatchRegistration>, UiState<List<MatchRegistration>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("registrations", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val tournamentsState: StateFlow<UiState<List<Tournament>>> =
        repository.observeTournaments(currentUserId)
            .map<List<Tournament>, UiState<List<Tournament>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("tournaments", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val paymentConfigState: StateFlow<UiState<PaymentConfig>> =
        repository.observePaymentConfig(currentUserId)
            .map<PaymentConfig, UiState<PaymentConfig>> { UiState.Success(it) }
            .catch { e -> handleStreamError("paymentConfig", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Success(PaymentConfig()))

    val modePresetsState: StateFlow<UiState<Map<String, ModePrizePreset>>> =
        repository.observeModePresets(currentUserId)
            .map<Map<String, ModePrizePreset>, UiState<Map<String, ModePrizePreset>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("modePresets", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Success(emptyMap()))

    val notificationsState: StateFlow<UiState<List<ArenaNotification>>> =
        repository.observeNotifications(currentUserId)
            .map<List<ArenaNotification>, UiState<List<ArenaNotification>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("notifications", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val unreadNotificationsCount: StateFlow<Int> =
        combine(notificationsState, _lastReadNotificationTime) { state, lastRead ->
            val list = (state as? UiState.Success)?.data.orEmpty()
            list.count { (it.createdAt?.toDate()?.time ?: 0L) > lastRead }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), 0)

    fun markNotificationsRead() {
        val list = (notificationsState.value as? UiState.Success)?.data.orEmpty()
        val latest = list.maxOfOrNull { it.createdAt?.toDate()?.time ?: 0L } ?: System.currentTimeMillis()
        _lastReadNotificationTime.value = maxOf(latest, System.currentTimeMillis())
    }

    val supportMessagesState: StateFlow<UiState<List<SupportMessage>>> =
        repository.observeMySupportMessages(currentUserId)
            .map<List<SupportMessage>, UiState<List<SupportMessage>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("supportMessages", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard(currentUserId)
            .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("leaderboard", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val recentWinsState: StateFlow<UiState<List<RecentWin>>> =
        repository.observeRecentWins(currentUserId)
            .map<List<RecentWin>, UiState<List<RecentWin>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("recentWins", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val matchDealMessagesState: StateFlow<UiState<List<MatchDealMessage>>> =
        matchDealRepository.observeMatchDealMessages(currentUserId)
            .map<List<MatchDealMessage>, UiState<List<MatchDealMessage>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("matchDealMessages", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val matchDealsState: StateFlow<UiState<List<MatchDeal>>> =
        matchDealRepository.observeMyMatchDeals(currentUserId)
            .map<List<MatchDeal>, UiState<List<MatchDeal>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("matchDeals", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminMatchDealsState: StateFlow<UiState<List<MatchDeal>>> =
        hasAdminAccess.flatMapLatest { allowed ->
            if (allowed) matchDealRepository.observeAllMatchDealsForAdmin() else flowOf(emptyList())
        }
            .map<List<MatchDeal>, UiState<List<MatchDeal>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("adminMatchDeals", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Success(emptyList()))

    private val _activePrivateDealId = MutableStateFlow<String?>(null)

    fun selectPrivateDeal(dealId: String?) {
        _activePrivateDealId.value = dealId?.trim()?.takeIf { it.isNotBlank() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val privateDealMessagesState: StateFlow<UiState<List<ChallengePrivateMessage>>> =
        _activePrivateDealId.flatMapLatest { dealId ->
            if (dealId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                matchDealRepository.observePrivateDealMessages(dealId)
                    .map<List<ChallengePrivateMessage>, UiState<List<ChallengePrivateMessage>>> { UiState.Success(it) }
                    .catch { e -> handleStreamError("privateDealMsgs_$dealId", e)?.let { emit(UiState.Error(it)) } }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Success(emptyList()))

    private val _dealCredentialsMap = MutableStateFlow<Map<String, MatchDealRoomCredentials>>(emptyMap())
    val dealCredentialsMap: StateFlow<Map<String, MatchDealRoomCredentials>> = _dealCredentialsMap.asStateFlow()

    fun loadDealCredentialsIfAuthorized(deals: List<MatchDeal>, isAdmin: Boolean) {
        val authorizedIds = deals
            .filter {
                it.parsedStatus == MatchDealStatus.SCHEDULED &&
                    (isAdmin || it.creatorUid == currentUserId || it.opponentUid == currentUserId)
            }
            .map { it.id }
            .toSet()
        // Drop stale entries for deleted/completed deals
        val currentMap = _dealCredentialsMap.value
        val pruned = currentMap.filterKeys { it in authorizedIds }
        if (pruned.size != currentMap.size) {
            _dealCredentialsMap.value = pruned
        }
        val toFetch = authorizedIds.filter { it !in pruned }
        if (toFetch.isEmpty()) return
        viewModelScope.launch {
            toFetch.forEach { dealId ->
                matchDealRepository.fetchDealRoomCredentials(dealId)
                    .onSuccess { creds ->
                        if (creds != null) {
                            _dealCredentialsMap.value = _dealCredentialsMap.value + (dealId to creds)
                        }
                    }
            }
        }
    }

    val myVideoReportsState: StateFlow<UiState<List<PlayerReport>>> =
        videoReportRepository.observeMyReports(currentUserId)
            .map<List<PlayerReport>, UiState<List<PlayerReport>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("myVideoReports", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Success(emptyList()))

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminVideoReportsState: StateFlow<UiState<List<PlayerReport>>> =
        hasAdminAccess.flatMapLatest { allowed ->
            if (allowed) videoReportRepository.observeAllReportsForAdmin() else flowOf(emptyList())
        }
            .map<List<PlayerReport>, UiState<List<PlayerReport>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("adminVideoReports", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Success(emptyList()))

    private val _proofMatchParticipantsMap = MutableStateFlow<Map<String, List<MatchParticipant>>>(emptyMap())
    val proofMatchParticipantsMap: StateFlow<Map<String, List<MatchParticipant>>> = _proofMatchParticipantsMap.asStateFlow()

    fun loadParticipantsForProofMatch(matchId: String, forceRefresh: Boolean = false) {
        val cleanId = matchId.trim()
        if (cleanId.isBlank()) return
        if (!forceRefresh && _proofMatchParticipantsMap.value.containsKey(cleanId)) return
        viewModelScope.launch {
            repository.fetchMatchParticipants(cleanId)
                .onSuccess { list ->
                    _proofMatchParticipantsMap.value = _proofMatchParticipantsMap.value + (cleanId to list)
                }
                .onFailure { err ->
                    _messages.emit("প্লেয়ার তালিকা লোড করা যায়নি: ${err.message ?: "ত্রুটি"}")
                }
        }
    }

    // --- ADMIN & MODERATOR STREAMS (strictly empty when non-admin/non-moderator) ---

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminTournamentsState: StateFlow<UiState<List<Tournament>>> =
        hasAdminAccess.flatMapLatest { allowed ->
            if (allowed) repository.observeAllTournamentsForAdmin(currentUserId) else flowOf(emptyList())
        }
            .map<List<Tournament>, UiState<List<Tournament>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("adminTournaments", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminRequestsState: StateFlow<UiState<List<WalletRequest>>> =
        hasAdminAccess.flatMapLatest { allowed ->
            if (allowed) repository.observeAllWalletRequests(currentUserId) else flowOf(emptyList())
        }
            .map<List<WalletRequest>, UiState<List<WalletRequest>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("adminRequests", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminIncomingPaymentsState: StateFlow<UiState<List<IncomingPayment>>> =
        hasAdminAccess.flatMapLatest { allowed ->
            if (allowed) repository.observeIncomingPayments(currentUserId) else flowOf(emptyList())
        }
            .map<List<IncomingPayment>, UiState<List<IncomingPayment>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("adminIncomingPayments", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Success(emptyList()))

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminSupportState: StateFlow<UiState<List<SupportMessage>>> =
        hasAdminAccess.flatMapLatest { allowed ->
            if (allowed) repository.observeAllSupportMessages(currentUserId) else flowOf(emptyList())
        }
            .map<List<SupportMessage>, UiState<List<SupportMessage>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("adminSupport", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminUsersState: StateFlow<UiState<List<UserProfile>>> =
        hasAdminAccess.flatMapLatest { allowed ->
            if (allowed) repository.observeAllUsers(currentUserId) else flowOf(emptyList())
        }
            .map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("adminUsers", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val moderatorsState: StateFlow<UiState<List<ModeratorAccess>>> =
        (if (isPrimaryAdmin) repository.observeAllModerators(currentUserId) else flowOf(emptyList()))
            .map<List<ModeratorAccess>, UiState<List<ModeratorAccess>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("moderators", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Success(emptyList()))

    private val _selectedMatchId = MutableStateFlow<String?>(null)
    private val _adminSelectedMatchId = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedMatchParticipantsState: StateFlow<UiState<List<MatchParticipant>>> =
        combine(_selectedMatchId, tournamentsState, registrationsState) { matchId, toursState, regsState ->
            if (matchId.isNullOrBlank()) return@combine null
            val tournaments = (toursState as? UiState.Success)?.data.orEmpty()
            val match = tournaments.firstOrNull { it.id == matchId || it.matchCode == matchId } ?: return@combine null
            val regs = (regsState as? UiState.Success)?.data.orEmpty()
            val hasJoined = regs.any { it.matchId == match.matchCode || it.matchId == match.id }
            if (hasJoined || match.parsedStatus == TournamentStatus.COMPLETED) match.id else null
        }.flatMapLatest { authorizedMatchId ->
            if (authorizedMatchId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeMatchParticipants(currentUserId, authorizedMatchId)
                    .map<List<MatchParticipant>, UiState<List<MatchParticipant>>> { UiState.Success(it) }
                    .catch { e -> handleStreamError("participants_$authorizedMatchId", e)?.let { emit(UiState.Error(it)) } }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Success(emptyList()))

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminMatchParticipantsState: StateFlow<UiState<List<MatchParticipant>>> =
        combine(hasAdminAccess, _adminSelectedMatchId) { allowed, matchId ->
            if (allowed) matchId else null
        }
            .flatMapLatest { matchId ->
                if (matchId.isNullOrBlank()) {
                    flowOf<UiState<List<MatchParticipant>>>(UiState.Success(emptyList()))
                } else {
                    flow<UiState<List<MatchParticipant>>> {
                        emit(UiState.Loading)
                        emitAll(
                            repository.observeMatchParticipants(currentUserId, matchId)
                                .map<List<MatchParticipant>, UiState<List<MatchParticipant>>> { UiState.Success(it) }
                        )
                    }.catch { e -> handleStreamError("admin_participants_$matchId", e)?.let { emit(UiState.Error(it)) } }
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Success(emptyList()))

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedMatchProofsState: StateFlow<UiState<List<com.example.data.model.MatchProof>>> =
        combine(_selectedMatchId, tournamentsState, registrationsState) { matchId, toursState, regsState ->
            if (matchId.isNullOrBlank()) return@combine null
            val tournaments = (toursState as? UiState.Success)?.data.orEmpty()
            val match = tournaments.firstOrNull { it.id == matchId || it.matchCode == matchId } ?: return@combine null
            val regs = (regsState as? UiState.Success)?.data.orEmpty()
            val hasJoined = regs.any { it.matchId == match.matchCode || it.matchId == match.id }
            if (hasJoined) match.id else null
        }.flatMapLatest { authorizedMatchId ->
            if (authorizedMatchId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeMatchProofs(currentUserId, authorizedMatchId)
                    .map<List<com.example.data.model.MatchProof>, UiState<List<com.example.data.model.MatchProof>>> { UiState.Success(it) }
                    .catch { e -> handleStreamError("match_proofs_$authorizedMatchId", e)?.let { emit(UiState.Error(it)) } }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Success(emptyList()))

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminMatchProofsState: StateFlow<UiState<List<com.example.data.model.MatchProof>>> =
        hasAdminAccess.flatMapLatest { allowed ->
            if (allowed) repository.observeAllMatchProofsForAdmin(currentUserId) else flowOf(emptyList())
        }
            .map<List<com.example.data.model.MatchProof>, UiState<List<com.example.data.model.MatchProof>>> { UiState.Success(it) }
            .catch { e -> handleStreamError("admin_match_proofs", e)?.let { emit(UiState.Error(it)) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Success(emptyList()))

    fun submitMatchProof(
        matchId: String,
        matchTitle: String,
        userId: String,
        gamerTag: String,
        slotNumber: Long,
        base64Image: String,
        note: String,
        onDone: () -> Unit = {},
    ) = runMutation("ম্যাচ স্ক্রিনশট সফলভাবে সাবমিট করা হয়েছে!", onDone) {
        repository.submitMatchProof(matchId, matchTitle, userId, gamerTag, slotNumber, base64Image, note)
    }

    fun adminReviewMatchProof(
        matchId: String,
        proofId: String,
        newStatus: String,
        onDone: () -> Unit = {},
    ) = runMutation("স্ক্রিনশট প্রুফ স্ট্যাটাস আপডেট করা হয়েছে: $newStatus", onDone) {
        repository.adminReviewMatchProof(matchId, proofId, newStatus)
    }

    fun adminApproveMatchProofAndReward(
        proof: MatchProof,
        rewardAmount: Long,
        rewardNote: String,
        onDone: () -> Unit = {},
    ) = runMutation("স্ক্রিনশট অনুমোদিত! ${proof.gamerTag}-এর উইনিং ব্যালেন্সে ৳$rewardAmount যোগ হয়েছে।", onDone) {
        matchDealRepository.adminApproveMatchProofAndReward(proof, rewardAmount, rewardNote)
    }

    fun sendMatchDealMessage(
        playerTag: String,
        message: String,
        onDone: () -> Unit = {},
    ) {
        val role = when {
            isPrimaryAdmin -> "OWNER"
            isModerator.value -> "MOD"
            else -> "PLAYER"
        }
        viewModelScope.launch {
            matchDealRepository.sendChatMessage(playerTag, message, role)
                .onSuccess { onDone() }
                .onFailure { err -> _messages.emit(err.message ?: "মেসেজ পাঠানো যায়নি।") }
        }
    }

    suspend fun searchUsernames(query: String): List<PublicUsernameEntry> =
        matchDealRepository.searchPublicUsernames(query, currentUserId).getOrDefault(emptyList())

    fun sendPrivateDealMessage(
        dealId: String,
        playerTag: String,
        message: String,
        onDone: () -> Unit = {},
    ) {
        val role = when {
            isPrimaryAdmin -> "OWNER"
            isModerator.value -> "MOD"
            else -> "PLAYER"
        }
        viewModelScope.launch {
            matchDealRepository.sendPrivateDealMessage(dealId, playerTag, message, role)
                .onSuccess { onDone() }
                .onFailure { err -> _messages.emit(err.message ?: "প্রাইভেট মেসেজ পাঠানো যায়নি।") }
        }
    }

    fun sendUsernameChallenge(
        profile: UserProfile,
        targetGamerTag: String,
        gameCategory: String,
        modeLabel: String,
        mapName: String,
        entryFee: Long,
        rulesNote: String,
        scheduleLabel: String,
        onDone: () -> Unit = {},
    ) = runMutation("$targetGamerTag-কে প্রাইভেট ১v১ চ্যালেঞ্জ পাঠানো হয়েছে!", onDone) {
        matchDealRepository.sendUsernameChallenge(
            profile = profile,
            targetGamerTag = targetGamerTag,
            gameCategory = gameCategory,
            modeLabel = modeLabel,
            mapName = mapName,
            entryFee = entryFee,
            rulesNote = rulesNote,
            scheduleLabel = scheduleLabel,
        ).map { }
    }

    fun respondToChallengeInvite(
        profile: UserProfile,
        deal: MatchDeal,
        accept: Boolean,
        onAcceptedOpenRoom: (String) -> Unit = {},
        onDeclined: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                matchDealRepository.respondToChallengeInvite(profile, deal.id, accept)
                    .onSuccess { enteredRoom ->
                        if (enteredRoom) {
                            _messages.emit("চ্যালেঞ্জ গ্রহণ হয়েছে! প্রাইভেট রুম #${deal.dealCode} খোলা হয়েছে।")
                            onAcceptedOpenRoom(deal.id)
                        } else {
                            _messages.emit("ইনভাইট বাতিল করা হয়েছে।")
                            onDeclined()
                        }
                    }
                    .onFailure { err ->
                        _messages.emit(err.message ?: "ইনভাইট আপডেট করা যায়নি।")
                    }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun updateDealTerms(
        deal: MatchDeal,
        gameCategory: String,
        modeLabel: String,
        mapName: String,
        entryFee: Long,
        rulesNote: String,
        scheduleLabel: String,
        onDone: () -> Unit = {},
    ) = runMutation("ম্যাচ সেটিংস আপডেট হয়েছে! দুজনকে আবার কনফার্ম করতে হবে।", onDone) {
        matchDealRepository.updateDealTerms(
            dealId = deal.id,
            gameCategory = gameCategory,
            modeLabel = modeLabel,
            mapName = mapName,
            entryFee = entryFee,
            rulesNote = rulesNote,
            scheduleLabel = scheduleLabel,
        )
    }

    fun approveDealTerms(
        deal: MatchDeal,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                matchDealRepository.approveDealTerms(deal.id)
                    .onSuccess { finalized ->
                        if (finalized) {
                            _messages.emit("ম্যাচ #${deal.dealCode} ক্রিয়েট হয়েছে! দুজনের অ্যাকাউন্ট থেকে টাকা কাটা হয়েছে ও অ্যাডমিনের কাছে পাসওয়ার্ড নোটিফিকেশন গেছে।")
                        } else {
                            _messages.emit("আপনার সম্মতি সেভ হয়েছে! অপোনেন্ট কনফার্ম করলেই দুজনের টাকা কেটে ম্যাচ লক হবে।")
                        }
                        onDone()
                    }
                    .onFailure { err ->
                        _messages.emit(err.message ?: "অ্যাপ্রুভ করা যায়নি।")
                    }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun adminApproveAndFixDeal(
        deal: MatchDeal,
        winningPrize: Long,
        roomId: String,
        roomPassword: String,
        scheduleLabel: String,
        onDone: () -> Unit = {},
    ) = runMutation("ডিল #${deal.dealCode} অ্যাপ্রুভ ও রুম পাসওয়ার্ড পাঠানো হয়েছে! (প্রাইজ ৳$winningPrize)", onDone) {
        matchDealRepository.adminApproveAndFixDeal(
            deal = deal,
            winningPrize = winningPrize,
            roomId = roomId,
            roomPassword = roomPassword,
            scheduleLabel = scheduleLabel,
        ).onSuccess {
            _dealCredentialsMap.value = _dealCredentialsMap.value + (
                deal.id to MatchDealRoomCredentials(
                    roomId = roomId.trim().take(40),
                    roomPassword = roomPassword.trim().take(40),
                    scheduleLabel = scheduleLabel.trim().ifBlank { deal.scheduleLabel }.take(60),
                )
            )
        }
    }

    fun adminSettleMatchDeal(
        deal: MatchDeal,
        winnerUid: String,
        winnerTag: String,
        winningPrizeOverride: Long? = null,
        onDone: () -> Unit = {},
    ) {
        val displayAmt = winningPrizeOverride?.takeIf { it > 0L } ?: deal.effectiveWinningPrize
        runMutation("বিজয়ী $winnerTag-কে ৳$displayAmt দেওয়া হয়েছে এবং ডিল বোর্ড থেকে মুছে ফেলা হয়েছে!", onDone) {
            matchDealRepository.adminSettleMatchDeal(
                deal = deal,
                winnerUid = winnerUid,
                winnerTag = winnerTag,
                winningPrizeOverride = winningPrizeOverride,
            ).map { }
        }
    }

    fun adminRefundMatchDeal(
        deal: MatchDeal,
        reason: String,
        onDone: () -> Unit = {},
    ) = runMutation("ডিল #${deal.dealCode} রিফান্ড ও ডিল বোর্ড থেকে মুছে ফেলা হয়েছে।", onDone) {
        matchDealRepository.adminRefundMatchDeal(
            deal = deal,
            reason = reason,
        )
    }

    // --- 15s CHUNKED VIDEO REPORTS ---

    suspend fun inspectReportVideo(context: Context, uri: Uri): Result<PreparedVideoReport> =
        videoReportRepository.inspectSelectedVideo(context, uri)

    fun submitVideoReport(
        context: Context,
        prepared: PreparedVideoReport,
        reporterTag: String,
        reportedTag: String,
        matchOrDealCode: String,
        reasonCategory: String,
        description: String,
        onProgress: (Float) -> Unit,
        onDone: () -> Unit,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                videoReportRepository.submitVideoReport(
                    context = context,
                    prepared = prepared,
                    reporterTag = reporterTag,
                    reportedTag = reportedTag,
                    matchOrDealCode = matchOrDealCode,
                    reasonCategory = reasonCategory,
                    description = description,
                    onProgress = onProgress,
                )
                    .onSuccess {
                        _messages.emit("ভিডিও রিপোর্ট জমা হয়েছে! অ্যাডমিন শীঘ্রই রিভিউ করবেন।")
                        onDone()
                    }
                    .onFailure { err ->
                        _messages.emit(err.message ?: "রিপোর্ট পাঠানো যায়নি।")
                    }
            } finally {
                _isBusy.value = false
            }
        }
    }

    suspend fun downloadReportVideo(context: Context, report: PlayerReport): Result<File> =
        videoReportRepository.downloadVideoToTempFile(context, report)

    fun adminUpdateReportStatus(
        reportId: String,
        newStatus: PlayerReportStatus,
        adminNote: String,
        onDone: () -> Unit = {},
    ) = runMutation("রিপোর্ট স্ট্যাটাস আপডেট হয়েছে: ${newStatus.labelBn}", onDone) {
        videoReportRepository.updateReportStatus(reportId, newStatus, adminNote)
    }

    fun adminDeleteReport(reportId: String, onDone: () -> Unit = {}) =
        runMutation("রিপোর্ট ও ভিডিও মুছে ফেলা হয়েছে।", onDone) {
            videoReportRepository.deleteReportWithChunks(reportId)
        }

    fun adminPurgeExpiredReports(silent: Boolean = true, onDone: (Int) -> Unit = {}) {
        viewModelScope.launch {
            videoReportRepository.purgeExpiredReports()
                .onSuccess { count ->
                    if (!silent && count > 0) {
                        _messages.emit("২৪ ঘণ্টার পুরোনো ${count}টি ভিডিও রিপোর্ট অটো-ডিলিট হয়েছে।")
                    }
                    onDone(count)
                }
                .onFailure { onDone(0) }
        }
    }

    fun adminDeleteMatchProof(
        matchId: String,
        proofId: String,
        onDone: () -> Unit = {},
    ) = runMutation("স্ক্রিনশট প্রুফ মুছে ফেলা হয়েছে।", onDone) {
        repository.adminDeleteMatchProof(matchId, proofId)
    }

    fun adminPurgeExpiredMatchProofs(
        silent: Boolean = true,
        onDone: (Int) -> Unit = {},
    ) {
        if (!hasAdminAccess.value) return
        viewModelScope.launch {
            val result = repository.adminPurgeExpiredMatchProofs()
            result.onSuccess { count ->
                if (!silent && count > 0) {
                    _messages.emit("২৪ ঘণ্টার পুরনো $count টি স্ক্রিনশট অটো-ডিলিট হয়েছে।")
                } else if (!silent) {
                    _messages.emit("২৪ ঘণ্টার পুরনো কোনো স্ক্রিনশট পাওয়া যায়নি।")
                }
                onDone(count)
            }.onFailure { err ->
                if (!silent) {
                    _messages.emit(err.message ?: "পুরনো স্ক্রিনশট ডিলিট করা যায়নি।")
                }
            }
        }
    }

    fun adminDeleteAllMatchProofs(
        onDone: () -> Unit = {},
    ) = runMutation("সব স্ক্রিনশট প্রুফ সফলভাবে রিসেট করা হয়েছে!", onDone) {
        repository.adminDeleteAllMatchProofs().map { }
    }

    fun selectMatchForDetail(matchId: String?) {
        _selectedMatchId.value = matchId
    }

    fun selectMatchForAdmin(matchId: String?) {
        _adminSelectedMatchId.value = matchId
    }

    init {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            repository.ensureUserProfile(currentUserId, googleDisplayName, deviceKey)
                .onFailure { err ->
                    val msg = err.localizedMessage ?: "Failed to initialize player profile."
                    if (msg.contains("ডিভাইসটি ব্যান")) {
                        _deviceBannedMessage.value = msg
                    }
                    _messages.tryEmit(msg)
                }
        }
    }

    private fun handleStreamError(tag: String, error: Throwable): String? {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w(TAG, "Stream error in $tag", root)
        return root.localizedMessage ?: "Unable to sync live data."
    }

    fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }

    private fun runMutation(successMessage: String, onSuccess: () -> Unit = {}, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = block()
            _isBusy.value = false
            res.onSuccess {
                _messages.tryEmit(successMessage)
                onSuccess()
            }.onFailure {
                _messages.tryEmit(it.localizedMessage ?: "Action failed. Please try again.")
            }
        }
    }

    fun updateProfile(displayName: String, gamerTag: String, freeFireUid: String, onDone: () -> Unit = {}) =
        runMutation("Game ID Name সেভ হয়েছে!", onDone) {
            repository.updateProfileDetails(currentUserId, displayName, gamerTag, freeFireUid)
        }

    fun toggleShopNotify(enabled: Boolean) =
        runMutation(if (enabled) "ই-স্পোর্টস শপ অ্যালার্ট চালু হয়েছে।" else "শপ অ্যালার্ট বন্ধ করা হয়েছে।") {
            repository.setNotifyShop(currentUserId, enabled)
        }

    fun setNotificationsEnabled(enabled: Boolean) =
        runMutation(if (enabled) "ম্যাচ নোটিফিকেশন চালু হয়েছে!" else "ম্যাচ নোটিফিকেশন বন্ধ করা হয়েছে।") {
            repository.setNotificationsEnabled(currentUserId, enabled)
        }

    fun submitDeposit(
        playerTag: String,
        amount: Long?,
        provider: String,
        trxId: String,
        invoiceId: String,
        onDone: (Boolean) -> Unit,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitDepositRequest(currentUserId, playerTag, amount, provider, trxId, invoiceId)
            _isBusy.value = false
            res.onSuccess { result ->
                _messages.tryEmit(
                    if (result.instantCredited) {
                        "⚡ ভেরিফাইড ${result.provider} TrxID! আপনার ওয়ালেটে ৳${result.creditedAmount} যোগ হয়েছে!"
                    } else {
                        "TrxID ${result.trxId} যাচাইয়ের জন্য পাঠানো হয়েছে। অ্যাডমিন কনফার্ম করলেই ব্যালেন্স যোগ হবে।"
                    }
                )
                onDone(result.instantCredited)
            }.onFailure {
                _messages.tryEmit(it.localizedMessage ?: "পেমেন্ট যাচাই করা যায়নি। সঠিক TrxID দিন।")
            }
        }
    }

    fun transferWinningToDeposit(profile: UserProfile, amount: Long, onDone: () -> Unit = {}) =
        runMutation("উইনিং থেকে ডিপোজিট ব্যালেন্সে ৳$amount ট্রান্সফার হয়েছে!", onDone) {
            repository.transferWinningToDeposit(currentUserId, profile, amount)
        }

    fun submitWithdraw(profile: UserProfile, provider: String, walletNumber: String, amount: Long, onDone: () -> Unit) =
        runMutation("উইথড্র রিকোয়েস্ট পাঠানো হয়েছে! অ্যাডমিন পেমেন্ট পাঠিয়ে দেবেন।", onDone) {
            repository.submitWithdrawalRequest(currentUserId, profile, provider, walletNumber, amount)
        }

    fun joinTournament(
        profile: UserProfile,
        tournament: Tournament,
        slotCount: Int,
        playerNames: List<String>,
        ffUid: String,
        onDone: () -> Unit,
    ) = runMutation(
        "ম্যাচ #${tournament.matchCode}-এ জয়েন সম্পন্ন! সতর্কতা: যেই স্লটে জয়েন করেছেন অবশ্যই সেই স্লটেই থাকতে হবে, নয়তো কিক মারা হবে।",
        onDone,
    ) {
        repository.joinTournament(currentUserId, profile, tournament, slotCount, playerNames, ffUid)
    }

    fun sendSupportMessage(playerTag: String, category: String, text: String, onDone: () -> Unit) =
        runMutation("সাপোর্টে মেসেজ পাঠানো হয়েছে।", onDone) {
            repository.sendSupportMessage(currentUserId, playerTag, category, text)
        }

    // --- ADMIN ACTIONS ---

    fun adminApproveRequest(request: WalletRequest, confirmedAmount: Long? = null, onDone: () -> Unit = {}) {
        val labelAmount = confirmedAmount ?: request.amount
        runMutation("Approved ${request.parsedType.label} (৳$labelAmount) for ${request.playerTag}.", onDone) {
            repository.adminApproveRequest(request, confirmedAmount)
        }
    }

    fun adminRejectRequest(request: WalletRequest, reason: String) =
        runMutation("Rejected request for ${request.playerTag}.") {
            repository.adminRejectRequest(request, reason)
        }

    fun adminAddIncomingPayment(trxId: String, provider: String, amount: Long, onDone: () -> Unit = {}) =
        runMutation("Logged $provider TrxID $trxId (৳$amount) for instant claim!", onDone) {
            repository.adminAddIncomingPayment(trxId, provider, amount)
        }

    fun adminBroadcastNotification(title: String, message: String, type: String = "ANNOUNCEMENT", matchCode: String = "", onDone: () -> Unit = {}) =
        runMutation("Notification broadcast sent to all players!", onDone) {
            repository.adminBroadcastNotification(title, message, type, matchCode)
        }

    fun adminAdjustUserBalance(targetUser: UserProfile, walletBucket: String, amountDelta: Long, note: String, onDone: () -> Unit = {}) =
        runMutation(
            if (amountDelta > 0L) "Added ৳$amountDelta to ${targetUser.gamerTag}'s wallet!"
            else "Updated ${targetUser.gamerTag}'s wallet balance!",
            onDone,
        ) {
            repository.adminAdjustUserBalance(targetUser, walletBucket, amountDelta, note)
        }

    fun adminUpdatePlayerDetails(targetUser: UserProfile, displayName: String, gamerTag: String, freeFireUid: String, phone: String, onDone: () -> Unit = {}) =
        runMutation("Updated ${targetUser.gamerTag}'s account details!", onDone) {
            repository.adminUpdatePlayerDetails(targetUser, displayName, gamerTag, freeFireUid, phone)
        }

    fun adminSaveModePreset(preset: ModePrizePreset, onDone: () -> Unit = {}) =
        runMutation("মোডের প্রাইজ ও এন্ট্রি ফি সেটআপ সেভ হয়েছে!", onDone) {
            repository.adminSaveModePreset(preset)
        }

    fun adminCreateTournament(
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
        rankCount: Int = 5,
        rankPrizes: List<Long> = emptyList(),
        saveAsPreset: Boolean = true,
        onDone: () -> Unit,
    ) = runMutation("Tournament published live!", onDone) {
        repository.adminCreateTournament(
            modeId, title, scheduleLabel, mapName, matchType,
            totalPrize, perKill, entryFee, maxSlots, roomId, roomPassword, startAtMillis,
            rankCount, rankPrizes, saveAsPreset,
        )
    }

    fun adminUpdateTournament(
        tournamentId: String,
        status: TournamentStatus,
        roomId: String,
        roomPassword: String,
        scheduleLabel: String,
        startAtMillis: Long,
        onDone: () -> Unit,
    ) = runMutation("টুর্নামেন্ট আপডেট করা হয়েছে!", onDone) {
        repository.adminUpdateTournament(tournamentId, status, roomId, roomPassword, scheduleLabel, startAtMillis)
    }

    fun adminDeleteTournament(tournament: Tournament, onDone: () -> Unit = {}) =
        runMutation("ম্যাচ #${tournament.matchCode} ডিলিট করা হয়েছে!", onDone) {
            repository.adminDeleteTournament(tournament.id)
        }

    fun adminRefundPlayer(tournament: Tournament, participant: MatchParticipant, onDone: () -> Unit = {}) =
        runMutation("Refunded ${participant.gamerTag} & freed ${participant.slotCount} slot(s)!", onDone) {
            repository.adminRefundPlayer(tournament, participant)
        }

    fun adminAddModerator(targetUser: UserProfile, onDone: () -> Unit = {}) =
        runMutation("${targetUser.gamerTag} কে মডারেটর হিসেবে যুক্ত করা হয়েছে!", onDone) {
            repository.adminAddModerator(targetUser, userEmail ?: ADMIN_EMAIL)
        }

    fun adminRemoveModerator(modUid: String, gamerTag: String, onDone: () -> Unit = {}) =
        runMutation("$gamerTag-এর মডারেটর অ্যাক্সেস বাতিল করা হয়েছে।", onDone) {
            repository.adminRemoveModerator(modUid)
        }

    fun adminPaySingleParticipant(
        tournament: Tournament,
        participant: MatchParticipant,
        kills: Long,
        killBonusOverride: Long? = null,
        rankPosition: Int,
        rankPrize: Long,
        memberSettlements: List<SquadMemberResult> = emptyList(),
        onDone: () -> Unit = {},
    ) {
        val effectiveKills = if (memberSettlements.isNotEmpty()) memberSettlements.sumOf { it.kills } else kills
        val killMoney = (killBonusOverride ?: (effectiveKills.coerceAtLeast(0L) * tournament.perKill.coerceAtLeast(0L))).coerceAtLeast(0L)
        val total = if (memberSettlements.isNotEmpty()) {
            memberSettlements.sumOf { it.reward }.coerceAtLeast(0L)
        } else {
            killMoney + rankPrize.coerceAtLeast(0L)
        }
        val successMsg = if (total > 0L) {
            "${participant.gamerTag} কে ৳$total উইনিং দেওয়া হয়েছে ও নোটিফিকেশন পাঠানো হয়েছে!"
        } else {
            "${participant.gamerTag}-এর 0 কিল / ৳0 রেজাল্ট সেভ হয়েছে!"
        }
        runMutation(successMsg, onDone) {
            repository.adminPaySingleParticipant(
                tournament = tournament,
                participant = participant,
                kills = kills,
                rankPosition = rankPosition,
                rankPrize = rankPrize,
                killBonusOverride = killBonusOverride,
                memberSettlements = memberSettlements,
            )
        }
    }

    fun adminMarkMatchCompleted(
        tournament: Tournament,
        participants: List<MatchParticipant>,
        onDone: () -> Unit = {},
    ) = runMutation("ম্যাচ #${tournament.matchCode} সম্পন্ন হয়েছে!", onDone) {
        repository.adminMarkMatchCompleted(tournament, participants)
    }

    fun adminSettleMatchResults(
        tournament: Tournament,
        settlements: List<PlayerSettlementInput>,
        onDone: () -> Unit = {},
    ) = runMutation("ম্যাচ #${tournament.matchCode}-এর রেজাল্ট ও পুরস্কার দেওয়া সম্পন্ন!", onDone) {
        repository.adminSettleMatchResults(tournament, settlements)
    }

    fun adminToggleTournamentVisibility(tournament: Tournament, hide: Boolean, onDone: () -> Unit = {}) =
        runMutation(
            if (hide) "ম্যাচ #${tournament.matchCode} ইউজারদের কাছ থেকে হাইড করা হয়েছে।"
            else "ম্যাচ #${tournament.matchCode} আবার সবার জন্য দেখানো হচ্ছে।",
            onDone,
        ) {
            repository.adminToggleTournamentVisibility(tournament.id, hide)
        }

    fun adminSetUserBan(targetUser: UserProfile, banned: Boolean, reason: String = "", onDone: () -> Unit = {}) =
        runMutation(
            if (banned) "${targetUser.gamerTag} এবং এই ফোনটি ব্যান করা হয়েছে।" else "${targetUser.gamerTag} ও ডিভাইসের ব্যান তোলা হয়েছে।",
            onDone,
        ) {
            repository.adminSetUserBan(targetUser, banned, reason)
        }

    fun adminAwardWinner(tournament: Tournament, winner: UserProfile, prizeAmount: Long, onDone: () -> Unit) =
        runMutation("${winner.gamerTag} কে ৳$prizeAmount পুরস্কার দেওয়া হয়েছে!", onDone) {
            repository.adminAwardWinner(tournament, winner, prizeAmount)
        }

    fun adminAwardTournamentWinnerDirect(
        tournament: Tournament,
        winner: UserProfile,
        prizeAmount: Long,
        kills: Long = 0L,
        onDone: () -> Unit = {},
    ) = runMutation("${winner.gamerTag} কে ৳$prizeAmount উইনিং প্রাইজ দেওয়া হয়েছে ও ম্যাচ সম্পন্ন হয়েছে!", onDone) {
        repository.adminAwardTournamentWinnerDirect(tournament, winner, prizeAmount, kills)
    }

    fun adminSavePaymentConfig(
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
        gatewayMode: String = PaymentVerificationMode.MANUAL_ADMIN.name,
        webhookEndpointUrl: String = "",
        bkashAutoEnabled: Boolean = false,
        nagadAutoEnabled: Boolean = false,
        rocketAutoEnabled: Boolean = false,
    ) = runMutation("পেমেন্ট নাম্বার, গেটওয়ে ও ভিডিও সেটিংস সেভ হয়েছে!") {
        repository.adminSavePaymentConfig(
            bkashNumber = bkashNumber,
            bkashEnabled = bkashEnabled,
            bkashType = bkashType,
            nagadNumber = nagadNumber,
            nagadEnabled = nagadEnabled,
            nagadType = nagadType,
            rocketNumber = rocketNumber,
            rocketEnabled = rocketEnabled,
            rocketType = rocketType,
            announcement = announcement,
            autoDepositEnabled = autoDepositEnabled,
            autoDepositMaxLimit = autoDepositMaxLimit,
            withdrawMaxLimit = withdrawMaxLimit,
            telegramSupportUrl = telegramSupportUrl,
            depositGuideVideoUrl = depositGuideVideoUrl,
            matchGuideVideoUrl = matchGuideVideoUrl,
            gatewayMode = gatewayMode,
            webhookEndpointUrl = webhookEndpointUrl,
            bkashAutoEnabled = bkashAutoEnabled,
            nagadAutoEnabled = nagadAutoEnabled,
            rocketAutoEnabled = rocketAutoEnabled,
        )
    }

    fun adminReplySupport(targetUserId: String, playerTag: String, category: String, reply: String, onDone: () -> Unit) =
        runMutation("Reply sent to $playerTag.", onDone) {
            repository.adminReplySupport(targetUserId, playerTag, category, reply)
        }

    private companion object {
        const val TAG = "ArenaVM"
        const val STOP_TIMEOUT = 5000L
    }
}
