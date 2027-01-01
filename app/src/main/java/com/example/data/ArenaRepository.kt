package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.model.ADMIN_EMAIL
import com.example.data.model.ArenaNotification
import com.example.data.model.DepositSubmitResult
import com.example.data.model.IncomingPayment
import com.example.data.model.LeaderboardEntry
import com.example.data.model.MatchParticipant
import com.example.data.model.MatchRegistration
import com.example.data.model.ModePrizePreset
import com.example.data.model.ModeratorAccess
import com.example.data.model.PaymentConfig
import com.example.data.model.PaymentVerificationMode
import com.example.data.model.PlayerSettlementInput
import com.example.data.model.RecentWin
import com.example.data.model.RegistrationStatus
import com.example.data.model.SquadMemberResult
import com.example.data.model.SupportMessage
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.data.model.TxStatus
import com.example.data.model.TxType
import com.example.data.model.UserProfile
import com.example.data.model.WalletRequest
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.WriteBatch
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import kotlin.math.abs

class ArenaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before continuing.")

    fun createMatchDealRepository(): MatchDealRepository = MatchDealRepository(db, auth)

    fun createVideoReportRepository(): VideoReportRepository = VideoReportRepository(db, auth)

    /** On-demand fetch of all registered players for a match (used in Screenshot Proof winner selector). */
    suspend fun fetchMatchParticipants(matchId: String): Result<List<MatchParticipant>> = try {
        val cleanId = matchId.trim()
        if (cleanId.isBlank()) return Result.success(emptyList())
        val snap = db.collection("tournaments")
            .document(cleanId)
            .collection("participants")
            .orderBy("slotNumber", Query.Direction.ASCENDING)
            .get()
            .await()
        val list = snap.documents.mapNotNull { it.toObject(MatchParticipant::class.java) }
        Result.success(list)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("ArenaRepository", "fetchMatchParticipants failed for $matchId", e)
        Result.failure(e)
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun usernameDocId(uid: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(uid.toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }.take(24)
        return "u_$hex"
    }

    private fun usernameLookupRef(uid: String) =
        db.collection("playerUsernames").document(usernameDocId(uid))

    private fun normalizeGamerTag(gamerTag: String): String =
        gamerTag.trim().lowercase(java.util.Locale.ROOT).take(30)

    private fun deterministicSevenDigitId(uid: String): Int {
        val digest = MessageDigest.getInstance("SHA-256").digest(uid.toByteArray(Charsets.UTF_8))
        val raw = ((digest[0].toInt() and 0x7F) shl 24) or
            ((digest[1].toInt() and 0xFF) shl 16) or
            ((digest[2].toInt() and 0xFF) shl 8) or
            (digest[3].toInt() and 0xFF)
        return (raw % 9_000_000) + 1_000_000
    }

    private suspend fun commitOpsInChunks(ops: List<(WriteBatch) -> Unit>, chunkSize: Int = 400) {
        if (ops.isEmpty()) return
        for (chunk in ops.chunked(chunkSize)) {
            val batch = db.batch()
            chunk.forEach { op -> op(batch) }
            batch.commit().await()
        }
    }

    // --- PLAYER REAL-TIME STREAMS ---

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            userDoc(userId).snapshots()
                .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeMyWalletRequests(userId: String): Flow<List<WalletRequest>> = flow {
        val path = "walletRequests"
        emitAll(
            db.collection("walletRequests")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WalletRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeRegistrations(userId: String): Flow<List<MatchRegistration>> = flow {
        val path = "users/$userId/registrations"
        emitAll(
            userDoc(userId).collection("registrations").snapshots()
                .map { snap ->
                    snap.toObjects(MatchRegistration::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeTournaments(userId: String): Flow<List<Tournament>> = flow {
        val path = "tournaments"
        emitAll(
            db.collection("tournaments")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Tournament::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    /** Admin/Moderator stream returning both PUBLIC and HIDDEN tournaments. */
    fun observeAllTournamentsForAdmin(adminUid: String): Flow<List<Tournament>> = flow {
        val path = "tournaments"
        emitAll(
            db.collection("tournaments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Tournament::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, adminUid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeMatchParticipants(userId: String, matchId: String): Flow<List<MatchParticipant>> = flow {
        val path = "tournaments/$matchId/participants"
        emitAll(
            db.collection("tournaments")
                .document(matchId)
                .collection("participants")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MatchParticipant::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.slotNumber }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observePaymentConfig(userId: String): Flow<PaymentConfig> = flow {
        val path = "config/payments"
        emitAll(
            db.collection("config").document("payments").snapshots()
                .map { snap ->
                    snap.toObject(PaymentConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: PaymentConfig()
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeModePresets(userId: String): Flow<Map<String, ModePrizePreset>> = flow {
        val path = "modePresets"
        emitAll(
            db.collection("modePresets").snapshots()
                .map { snap ->
                    snap.toObjects(ModePrizePreset::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .associateBy { it.modeId.ifBlank { it.id } }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeNotifications(userId: String): Flow<List<ArenaNotification>> = flow {
        val path = "notifications"
        val publicFlow = db.collection("notifications")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap -> snap.toObjects(ArenaNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        val targetedFlow = db.collection("notifications")
            .whereEqualTo("visibility", "TARGETED")
            .whereArrayContains("targetUserIds", userId)
            .snapshots()
            .map { snap -> snap.toObjects(ArenaNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        emitAll(
            combine(publicFlow, targetedFlow) { pub, targeted ->
                (pub + targeted)
                    .distinctBy { it.id }
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeMySupportMessages(userId: String): Flow<List<SupportMessage>> = flow {
        val path = "supportMessages"
        emitAll(
            db.collection("supportMessages")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeLeaderboard(userId: String): Flow<List<LeaderboardEntry>> = flow {
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeRecentWins(userId: String): Flow<List<RecentWin>> = flow {
        val path = "recentWins"
        emitAll(
            db.collection("recentWins")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(RecentWin::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    // --- ADMIN REAL-TIME STREAMS (only collected when isAdmin == true) ---

    fun observeAllWalletRequests(adminUid: String): Flow<List<WalletRequest>> = flow {
        val path = "walletRequests"
        emitAll(
            db.collection("walletRequests").snapshots()
                .map { snap ->
                    snap.toObjects(WalletRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, adminUid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeIncomingPayments(adminUid: String): Flow<List<IncomingPayment>> = flow {
        val path = "incomingPayments"
        emitAll(
            db.collection("incomingPayments").snapshots()
                .map { snap ->
                    snap.toObjects(IncomingPayment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, adminUid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAllSupportMessages(adminUid: String): Flow<List<SupportMessage>> = flow {
        val path = "supportMessages"
        emitAll(
            db.collection("supportMessages").snapshots()
                .map { snap ->
                    snap.toObjects(SupportMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, adminUid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeMyModeratorAccess(userId: String): Flow<ModeratorAccess?> = flow {
        val path = "moderators/$userId"
        emitAll(
            db.collection("moderators").document(userId).snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(ModeratorAccess::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                        emit(null)
                    } else {
                        logStreamErrorIfActive(error, userId, OperationType.GET, path)
                        throw error
                    }
                }
        )
    }

    fun observeAllModerators(adminUid: String): Flow<List<ModeratorAccess>> = flow {
        val path = "moderators"
        emitAll(
            db.collection("moderators").snapshots()
                .map { snap ->
                    snap.toObjects(ModeratorAccess::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, adminUid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAllUsers(adminUid: String): Flow<List<UserProfile>> = flow {
        val path = "users"
        emitAll(
            db.collection("users").snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, adminUid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        expectedUid: String,
        op: OperationType,
        path: String,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    // --- PLAYER MUTATIONS ---

    suspend fun ensureUserProfile(
        userId: String,
        googleDisplayName: String?,
        deviceKey: String = "",
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val safeDeviceKey = deviceKey.trim().take(64)
            if (safeDeviceKey.length >= 16) {
                val bannedDevSnap = db.collection("bannedDevices").document(safeDeviceKey).get().await()
                if (bannedDevSnap.exists()) {
                    auth.signOut()
                    return Result.failure(IllegalStateException(DeviceIdentity.DEVICE_BANNED_MESSAGE_BN))
                }
            }
            val ref = userDoc(uid)
            val snap = ref.get().await()
            val userEmail = auth.currentUser?.email.orEmpty().trim().take(120)
            if (!snap.exists()) {
                val safeName = googleDisplayName?.trim()?.takeIf { it.isNotEmpty() }?.take(40) ?: "Player"
                val gamerTag = safeName.replace(Regex("[^A-Za-z0-9_ ]"), "").trim().take(24).ifBlank { "PLAYER" }
                val numericHash = deterministicSevenDigitId(uid)
                val batch = db.batch()
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "email" to userEmail,
                        "displayName" to safeName,
                        "gamerTag" to gamerTag,
                        "playerUid" to "#$numericHash",
                        "phone" to "",
                        "freeFireUid" to "",
                        "referralCode" to "BA$numericHash",
                        "balance" to 0L,
                        "winningBalance" to 0L,
                        "matchesPlayed" to 0L,
                        "matchesWon" to 0L,
                        "totalEarnings" to 0L,
                        "notifyShop" to false,
                        "notificationsEnabled" to false,
                        "deviceKey" to safeDeviceKey,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                val lbRef = db.collection("leaderboard").document(uid)
                batch.set(
                    lbRef,
                    mapOf(
                        "userId" to uid,
                        "gamerTag" to gamerTag,
                        "monthlyMatches" to 0L,
                        "monthlyEarnings" to 0L,
                        "lifetimeMatches" to 0L,
                        "lifetimeEarnings" to 0L,
                        "visibility" to "PUBLIC",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                val tagDocId = usernameDocId(uid)
                batch.set(
                    usernameLookupRef(uid),
                    mapOf(
                        "tagDocId" to tagDocId,
                        "normalizedTag" to normalizeGamerTag(gamerTag),
                        "gamerTag" to gamerTag.take(30),
                        "userId" to uid,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                batch.commit().await()
            } else {
                val profileUpdates = mutableMapOf<String, Any>()
                if (userEmail.isNotEmpty() && snap.getString("email").isNullOrBlank()) {
                    profileUpdates["email"] = userEmail
                }
                if (safeDeviceKey.length >= 16 && snap.getString("deviceKey").isNullOrBlank() && snap.getBoolean("banned") != true) {
                    profileUpdates["deviceKey"] = safeDeviceKey
                }
                if (profileUpdates.isNotEmpty()) {
                    profileUpdates["updatedAt"] = FieldValue.serverTimestamp()
                    ref.update(profileUpdates).await()
                }
                val lbRef = db.collection("leaderboard").document(uid)
                val currentTag = snap.getString("gamerTag")?.takeIf { it.isNotBlank() } ?: "PLAYER"
                if (!lbRef.get().await().exists()) {
                    val played = snap.getLong("matchesPlayed") ?: 0L
                    lbRef.set(
                        mapOf(
                            "userId" to uid,
                            "gamerTag" to currentTag.take(30),
                            "monthlyMatches" to played,
                            "monthlyEarnings" to 0L,
                            "lifetimeMatches" to played,
                            "lifetimeEarnings" to 0L,
                            "visibility" to "PUBLIC",
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
                val uLookupRef = usernameLookupRef(uid)
                val uLookupSnap = uLookupRef.get().await()
                val desiredNorm = normalizeGamerTag(currentTag)
                if (!uLookupSnap.exists() ||
                    uLookupSnap.getString("normalizedTag") != desiredNorm ||
                    uLookupSnap.getString("gamerTag") != currentTag.take(30)
                ) {
                    uLookupRef.set(
                        mapOf(
                            "tagDocId" to usernameDocId(uid),
                            "normalizedTag" to desiredNorm,
                            "gamerTag" to currentTag.take(30),
                            "userId" to uid,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileDetails(
        userId: String,
        displayName: String,
        gamerTag: String,
        freeFireUid: String,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cleanDisplay = displayName.trim().take(50)
            val cleanTag = gamerTag.trim().take(30)
            require(cleanDisplay.isNotEmpty()) { "Game ID Name cannot be empty." }
            require(cleanTag.isNotEmpty()) { "Game ID Name cannot be empty." }
            userDoc(uid).update(
                mapOf(
                    "displayName" to cleanDisplay,
                    "gamerTag" to cleanTag,
                    "freeFireUid" to freeFireUid.trim().take(24),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            val lbRef = db.collection("leaderboard").document(uid)
            if (lbRef.get().await().exists()) {
                lbRef.update(
                    mapOf("gamerTag" to cleanTag, "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }
            usernameLookupRef(uid).set(
                mapOf(
                    "tagDocId" to usernameDocId(uid),
                    "normalizedTag" to normalizeGamerTag(cleanTag),
                    "gamerTag" to cleanTag,
                    "userId" to uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setNotifyShop(userId: String, enabled: Boolean): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            userDoc(uid).update(
                mapOf("notifyShop" to enabled, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setNotificationsEnabled(userId: String, enabled: Boolean): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            userDoc(uid).update(
                mapOf("notificationsEnabled" to enabled, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Strict Zero-Trust Deposit Queue:
     * Players can NEVER auto-credit their own balance. Every deposit submission
     * strictly creates a PENDING request that can ONLY be credited after explicit
     * Primary Admin / Moderator verification & approval.
     */
    suspend fun submitDepositRequest(
        userId: String,
        playerTag: String,
        amount: Long?,
        provider: String,
        trxId: String,
        invoiceId: String,
    ): Result<DepositSubmitResult> {
        val path = "walletRequests"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            if (amount != null) {
                require(amount in 50L..100000L) { "ডিপোজিট পরিমাণ সর্বনিম্ন ৳৫০ থেকে ৳১,০০,০০০ হতে হবে।" }
            }
            val cleanProvider = provider.trim().take(30)
            require(cleanProvider in listOf("bKash", "Nagad", "Rocket")) { "বিকাশ, নগদ অথবা রকেট নির্বাচন করুন।" }
            val cleanTrx = TrxIdUtils.normalize(trxId)
            require(TrxIdUtils.isValidFormat(cleanTrx)) {
                "সঠিক ট্রানজেকশন আইডি (TrxID) লিখুন (৬–২৪ অক্ষর, যেমন: BKD94A7X2Q)।"
            }

            val queuedAmount = (amount ?: 0L).coerceAtLeast(0L)
            val lockKey = TrxIdUtils.buildLockKey(cleanTrx, queuedAmount)
            val usedTrxRef = db.collection("usedTrxIds").document(lockKey)
            val reqRef = db.collection("walletRequests").document()
            val safeTag = playerTag.trim().take(40).ifBlank { "PLAYER" }
            val noteText = if (queuedAmount == 0L) {
                "TrxID submitted · Admin will verify & approve"
            } else {
                "Send Money submitted · awaiting Admin payment approval"
            }

            db.runTransaction { tx ->
                val usedSnap = tx.get(usedTrxRef)
                if (usedSnap.exists()) {
                    throw IllegalStateException(TrxIdUtils.DUPLICATE_ERROR_BN)
                }
                tx.set(
                    usedTrxRef,
                    mapOf(
                        "userId" to uid,
                        "amount" to queuedAmount,
                        "provider" to cleanProvider,
                        "trxId" to cleanTrx,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.set(
                    reqRef,
                    mapOf(
                        "userId" to uid,
                        "playerTag" to safeTag,
                        "txType" to TxType.DEPOSIT.name,
                        "amount" to queuedAmount,
                        "provider" to cleanProvider,
                        "reference" to cleanTrx,
                        "accountNumber" to invoiceId.take(24),
                        "note" to noteText,
                        "status" to TxStatus.PENDING.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }.await()

            Result.success(
                DepositSubmitResult(
                    instantCredited = false,
                    creditedAmount = queuedAmount,
                    provider = cleanProvider,
                    trxId = cleanTrx,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: IllegalStateException) {
            Result.failure(e)
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        } catch (e: Exception) {
            val cleanTrx = TrxIdUtils.normalize(trxId)
            val lockKey = TrxIdUtils.buildLockKey(cleanTrx, (amount ?: 0L).coerceAtLeast(0L))
            val alreadyLocked = try {
                TrxIdUtils.isValidFormat(cleanTrx) &&
                    db.collection("usedTrxIds").document(lockKey).get().await().exists()
            } catch (_: Exception) {
                false
            }
            if (alreadyLocked) {
                Result.failure(IllegalStateException(TrxIdUtils.DUPLICATE_ERROR_BN))
            } else {
                handleFirestoreError(e, OperationType.CREATE, path)
                Result.failure(e)
            }
        }
    }

    /** Zero-sum 1:1 transfer from Winning Balance -> Deposit Balance so players can use winnings to join matches. */
    suspend fun transferWinningToDeposit(
        userId: String,
        profile: UserProfile,
        amount: Long,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(amount in 10L..1000000L) { "Transfer amount must be at least ৳10." }
            val uRef = userDoc(uid)
            val freshSnap = uRef.get().await()
            val freshWinning = freshSnap.getLong("winningBalance") ?: profile.winningBalance
            require(freshWinning >= amount) { "Insufficient winning balance (৳$freshWinning available)." }

            val batch = db.batch()
            batch.update(
                uRef,
                mapOf(
                    "balance" to FieldValue.increment(amount),
                    "winningBalance" to FieldValue.increment(-amount),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.set(
                db.collection("walletRequests").document(),
                mapOf(
                    "userId" to uid,
                    "playerTag" to profile.gamerTag.ifBlank { profile.displayName }.take(40),
                    "txType" to TxType.TRANSFER.name,
                    "amount" to amount,
                    "provider" to "Wallet",
                    "reference" to "TRF-${System.currentTimeMillis().toString().takeLast(6)}",
                    "accountNumber" to profile.playerUid.take(24),
                    "note" to "Transferred ৳$amount from Winning Balance to Deposit Balance",
                    "status" to TxStatus.COMPLETED.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /** Reserves winning balance (Deposit balance cannot be withdrawn) and creates a PENDING withdrawal request. */
    suspend fun submitWithdrawalRequest(
        userId: String,
        profile: UserProfile,
        provider: String,
        walletNumber: String,
        amount: Long,
    ): Result<Unit> {
        val path = "walletRequests"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val userRef = userDoc(uid)
            val freshUserSnap = userRef.get().await()
            require(freshUserSnap.getBoolean("banned") != true && !profile.banned) {
                "Your account is suspended. Contact Admin Support."
            }
            val cfgSnap = db.collection("config").document("payments").get().await()
            val configuredMax = if (cfgSnap.exists()) (cfgSnap.getLong("withdrawMaxLimit") ?: 2000L) else 2000L
            val effectiveMax = if (configuredMax == 0L) 100000L else configuredMax.coerceIn(100L, 100000L)
            require(amount >= 100L) { "Minimum withdrawal is ৳100." }
            require(amount <= effectiveMax) {
                if (configuredMax == 0L) "Maximum withdrawal per request is ৳100,000."
                else "Maximum withdrawal limit is ৳$effectiveMax."
            }
            require(walletNumber.trim().length >= 8) { "Enter a valid mobile banking number." }
            val freshWin = freshUserSnap.getLong("winningBalance") ?: profile.winningBalance
            require(freshWin >= amount) { "Insufficient winning balance (৳$freshWin available). Deposit balance cannot be withdrawn." }

            val reqRef = db.collection("walletRequests").document()
            val batch = db.batch()
            batch.set(
                reqRef,
                mapOf(
                    "userId" to uid,
                    "playerTag" to profile.gamerTag.ifBlank { profile.displayName }.take(40),
                    "txType" to TxType.WITHDRAWAL.name,
                    "amount" to amount,
                    "provider" to provider.take(30),
                    "reference" to "WD-${System.currentTimeMillis().toString().takeLast(6)}",
                    "accountNumber" to walletNumber.trim().take(24),
                    "note" to "Withdrawal request · awaiting admin payout",
                    "status" to TxStatus.PENDING.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "winningBalance" to FieldValue.increment(-amount),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /** Multi-slot Solo (1) / Duo (2) / Squad (4) join spending Deposit Balance first, then Winning Balance. */
    suspend fun joinTournament(
        userId: String,
        profile: UserProfile,
        tournament: Tournament,
        slotCount: Int,
        playerNames: List<String>,
        inGameUid: String,
    ): Result<Unit> {
        val path = "users/$userId/registrations"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(tournament.id.isNotBlank()) { "Invalid tournament ID." }
            require(slotCount in listOf(1, 2, 4)) { "Select Solo (1), Duo (2), or Squad (4) slots." }
            val cleanNames = playerNames.map { it.trim().take(30) }.filter { it.isNotEmpty() }
            require(cleanNames.size == slotCount) { "Enter exact Game ID Names for all $slotCount players." }
            val cleanIgn = cleanNames.joinToString(" + ").take(80)

            val userRef = userDoc(uid)
            val tRef = db.collection("tournaments").document(tournament.id)
            val regRef = userRef.collection("registrations").document("reg_${tournament.id}")
            val partRef = tRef.collection("participants").document(uid)
            val lbRef = db.collection("leaderboard").document(uid)
            val txRef = db.collection("walletRequests").document()

            db.runTransaction { tx ->
                val regSnap = tx.get(regRef)
                if (regSnap.exists()) {
                    throw IllegalStateException("আপনি ইতিমধ্যেই ম্যাচ #${tournament.matchCode}-এ জয়েন করেছেন।")
                }

                val freshUserSnap = tx.get(userRef)
                if (freshUserSnap.getBoolean("banned") == true || profile.banned) {
                    throw IllegalStateException("আপনার অ্যাকাউন্ট সাসপেন্ড করা হয়েছে, ম্যাচে জয়েন করা যাবে না।")
                }

                val freshTourneySnap = tx.get(tRef)
                if (!freshTourneySnap.exists()) {
                    throw IllegalStateException("টুর্নামেন্ট পাওয়া যায়নি।")
                }

                val lbSnap = tx.get(lbRef)

                val freshStatus = freshTourneySnap.getString("status") ?: TournamentStatus.OPEN.name
                val freshJoined = freshTourneySnap.getLong("joinedCount") ?: tournament.joinedCount
                val freshMax = freshTourneySnap.getLong("maxSlots") ?: tournament.maxSlots
                val freshEntryFee = freshTourneySnap.getLong("entryFee") ?: tournament.entryFee
                val freshBal = freshUserSnap.getLong("balance") ?: profile.balance
                val freshWin = freshUserSnap.getLong("winningBalance") ?: profile.winningBalance

                if (freshStatus != TournamentStatus.OPEN.name) {
                    throw IllegalStateException("এই ম্যাচের রেজিস্ট্রেশন ইতিমধ্যে বন্ধ হয়ে গেছে।")
                }
                if (freshJoined + slotCount > freshMax) {
                    throw IllegalStateException("ম্যাচে আর মাত্র ${(freshMax - freshJoined).coerceAtLeast(0L)}টি স্লট খালি আছে।")
                }

                val totalFee = freshEntryFee * slotCount.toLong()
                val totalAvailable = freshBal + freshWin
                if (totalAvailable < totalFee) {
                    throw IllegalStateException("পর্যাপ্ত ব্যালেন্স নেই (ব্যবহারযোগ্য ৳$totalAvailable)। জয়েন করতে আরও ৳${totalFee - totalAvailable} যোগ করুন।")
                }

                val fromDep = minOf(freshBal, totalFee)
                val fromWin = totalFee - fromDep
                val slotNumber = (freshJoined + 1L).coerceIn(1L, freshMax)

                tx.set(
                    regRef,
                    mapOf(
                        "userId" to uid,
                        "matchId" to tournament.matchCode.take(64),
                        "modeId" to tournament.modeId.take(32),
                        "matchTitle" to tournament.title.take(120),
                        "mapName" to tournament.mapName.take(40),
                        "matchType" to tournament.matchType.take(20),
                        "entryFee" to totalFee,
                        "totalPrize" to tournament.totalPrize,
                        "perKill" to tournament.perKill,
                        "inGameName" to cleanIgn,
                        "inGameUid" to inGameUid.trim().take(24),
                        "slotNumber" to slotNumber,
                        "slotCount" to slotCount.toLong(),
                        "scheduleLabel" to tournament.scheduleLabel.take(60),
                        "roomId" to tournament.roomId.take(40),
                        "roomPassword" to tournament.roomPassword.take(40),
                        "status" to RegistrationStatus.UPCOMING.name,
                        "startAtMillis" to tournament.startAtMillis,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                tx.set(
                    partRef,
                    mapOf(
                        "userId" to uid,
                        "gamerTag" to cleanIgn,
                        "slotNumber" to slotNumber,
                        "slotCount" to slotCount.toLong(),
                        "teamNames" to cleanNames,
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
                tx.update(
                    tRef,
                    mapOf(
                        "joinedCount" to FieldValue.increment(slotCount.toLong()),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                if (totalFee > 0L) {
                    tx.set(
                        txRef,
                        mapOf(
                            "userId" to uid,
                            "playerTag" to cleanIgn.take(40),
                            "txType" to TxType.ENTRY_FEE.name,
                            "amount" to totalFee,
                            "provider" to "Arena",
                            "reference" to "MATCH-#${tournament.matchCode}",
                            "note" to "Joined ${tournament.title.take(45)} ($slotCount slot${if (slotCount > 1) "s" else ""})",
                            "status" to TxStatus.COMPLETED.name,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
                val userUpdates = mutableMapOf<String, Any>(
                    "matchesPlayed" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (fromDep > 0L) userUpdates["balance"] = FieldValue.increment(-fromDep)
                if (fromWin > 0L) userUpdates["winningBalance"] = FieldValue.increment(-fromWin)
                tx.update(userRef, userUpdates)

                val safeTag = profile.gamerTag.ifBlank { cleanNames.first() }.take(30)
                if (lbSnap.exists()) {
                    tx.update(
                        lbRef,
                        mapOf(
                            "gamerTag" to safeTag,
                            "monthlyMatches" to FieldValue.increment(1L),
                            "lifetimeMatches" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                } else {
                    tx.set(
                        lbRef,
                        mapOf(
                            "userId" to uid,
                            "gamerTag" to safeTag,
                            "monthlyMatches" to 1L,
                            "monthlyEarnings" to 0L,
                            "lifetimeMatches" to 1L,
                            "lifetimeEarnings" to 0L,
                            "visibility" to "PUBLIC",
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        } catch (e: IllegalStateException) {
            Result.failure(e)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun sendSupportMessage(
        userId: String,
        playerTag: String,
        category: String,
        message: String,
    ): Result<Unit> {
        val path = "supportMessages"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val clean = message.trim().take(500)
            require(clean.isNotEmpty()) { "Type a message first." }
            db.collection("supportMessages").document().set(
                mapOf(
                    "userId" to uid,
                    "playerTag" to playerTag.trim().take(40).ifBlank { "PLAYER" },
                    "sender" to "USER",
                    "message" to clean,
                    "category" to category.take(40).ifBlank { "General" },
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN CONTROL PANEL MUTATIONS ---

    suspend fun adminApproveRequest(request: WalletRequest, confirmedAmount: Long? = null): Result<Unit> {
        val path = "walletRequests/${request.id}"
        return try {
            requireUserId()
            val reqRef = db.collection("walletRequests").document(request.id)
            val freshSnap = reqRef.get().await()
            require(freshSnap.exists() && freshSnap.getString("status") == TxStatus.PENDING.name) {
                "This request has already been processed."
            }
            val finalAmount = confirmedAmount ?: request.amount
            if (request.parsedType == TxType.DEPOSIT) {
                require(finalAmount in 50L..1000000L) { "সর্বনিম্ন ৳৫০ ডিপোজিট পরিমাণ নিশ্চিত করুন।" }
            } else {
                require(finalAmount in 1L..1000000L) { "অবৈধ পরিমাণ।" }
            }

            val userRef = userDoc(request.userId)
            val batch = db.batch()
            batch.update(
                reqRef,
                mapOf(
                    "status" to TxStatus.COMPLETED.name,
                    "amount" to finalAmount,
                    "note" to "Approved by Admin (৳$finalAmount)",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            if (request.parsedType == TxType.DEPOSIT) {
                val cleanTrx = TrxIdUtils.normalize(request.reference)
                if (TrxIdUtils.isValidFormat(cleanTrx)) {
                    val lockKey = TrxIdUtils.buildLockKey(cleanTrx, finalAmount)
                    val usedRef = db.collection("usedTrxIds").document(lockKey)
                    val usedSnap = usedRef.get().await()
                    if (usedSnap.exists()) {
                        val lockedBy = usedSnap.getString("userId").orEmpty()
                        val alreadyApprovedSame = (request.amount == finalAmount && lockedBy == request.userId)
                        if (!alreadyApprovedSame && lockedBy.isNotBlank()) {
                            return Result.failure(IllegalStateException(TrxIdUtils.DUPLICATE_ERROR_BN))
                        }
                    } else {
                        batch.set(
                            usedRef,
                            mapOf(
                                "userId" to request.userId,
                                "amount" to finalAmount,
                                "provider" to request.provider.take(30).let {
                                    if (it in listOf("bKash", "Nagad", "Rocket")) it else "bKash"
                                },
                                "trxId" to cleanTrx,
                                "createdAt" to FieldValue.serverTimestamp(),
                            )
                        )
                    }
                }
                batch.update(
                    userRef,
                    mapOf(
                        "balance" to FieldValue.increment(finalAmount),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                batch.set(
                    db.collection("notifications").document(),
                    mapOf(
                        "title" to "DEPOSIT CREDITED · +৳$finalAmount",
                        "message" to "আপনার ${request.provider} ডিপোজিট (TrxID: ${request.reference.ifBlank { "Verified" }}) অ্যাপ্রুভ হয়েছে! ডিপোজিট ওয়ালেটে ৳$finalAmount যোগ করা হয়েছে।",
                        "type" to "DEPOSIT_ADDED",
                        "visibility" to "TARGETED",
                        "targetUserIds" to listOf(request.userId),
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            } else if (request.parsedType == TxType.WITHDRAWAL) {
                batch.set(
                    db.collection("notifications").document(),
                    mapOf(
                        "title" to "WITHDRAW COMPLETED · ৳$finalAmount",
                        "message" to "আপনার ৳$finalAmount উইথড্রয়াল রিকোয়েস্ট (${request.provider} · ${request.accountNumber.ifBlank { request.reference }}) সফলভাবে পেমেন্ট করা হয়েছে!",
                        "type" to "WITHDRAW_COMPLETED",
                        "visibility" to "TARGETED",
                        "targetUserIds" to listOf(request.userId),
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteTournament(tournamentId: String): Result<Unit> {
        val path = "tournaments/$tournamentId"
        return try {
            requireUserId()
            require(tournamentId.isNotBlank()) { "ম্যাচ আইডি পাওয়া যায়নি।" }
            val tRef = db.collection("tournaments").document(tournamentId)
            val participantDocs = tRef.collection("participants").get().await().documents
            val refsToDelete = participantDocs.map { it.reference } + tRef
            refsToDelete.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminRejectRequest(request: WalletRequest, reason: String): Result<Unit> {
        val path = "walletRequests/${request.id}"
        return try {
            requireUserId()
            val reqRef = db.collection("walletRequests").document(request.id)
            val freshSnap = reqRef.get().await()
            require(freshSnap.exists() && freshSnap.getString("status") == TxStatus.PENDING.name) {
                "This request has already been processed."
            }
            val userRef = userDoc(request.userId)
            val batch = db.batch()
            batch.update(
                reqRef,
                mapOf(
                    "status" to TxStatus.REJECTED.name,
                    "note" to reason.trim().ifBlank { "Rejected by Admin" }.take(140),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            if (request.parsedType == TxType.WITHDRAWAL) {
                batch.update(
                    userRef,
                    mapOf(
                        "winningBalance" to FieldValue.increment(request.amount),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddIncomingPayment(
        trxId: String,
        provider: String,
        amount: Long,
    ): Result<Unit> {
        val path = "incomingPayments"
        return try {
            requireUserId()
            val cleanProvider = provider.trim().take(30)
            require(cleanProvider in listOf("bKash", "Nagad", "Rocket")) { "Select bKash, Nagad, or Rocket." }
            val cleanTrx = TrxIdUtils.normalize(trxId)
            require(TrxIdUtils.isValidFormat(cleanTrx)) {
                "Enter a valid Transaction ID (6–24 chars)."
            }
            require(amount in 50L..50000L) { "পরিমাণ সর্বনিম্ন ৳৫০ থেকে ৳৫০,০০০ হতে হবে।" }
            val lockKey = TrxIdUtils.buildLockKey(cleanTrx, amount)
            if (db.collection("usedTrxIds").document(lockKey).get().await().exists()) {
                return Result.failure(IllegalStateException(TrxIdUtils.DUPLICATE_ERROR_BN))
            }
            val ref = db.collection("incomingPayments").document(cleanTrx)
            if (ref.get().await().exists()) {
                return Result.failure(IllegalStateException(TrxIdUtils.DUPLICATE_ERROR_BN))
            }
            ref.set(
                mapOf(
                    "trxId" to cleanTrx,
                    "provider" to cleanProvider,
                    "amount" to amount,
                    "claimed" to false,
                    "claimedBy" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminBroadcastNotification(
        title: String,
        message: String,
        type: String = "ANNOUNCEMENT",
        matchCode: String = "",
    ): Result<Unit> {
        val path = "notifications"
        return try {
            requireUserId()
            val cleanTitle = title.trim().take(100)
            val cleanMessage = message.trim().take(400)
            require(cleanTitle.isNotEmpty() && cleanMessage.isNotEmpty()) {
                "Enter both notification title and message."
            }
            val safeType = if (type in listOf("ANNOUNCEMENT", "ROOM_ALERT", "BONUS")) type else "ANNOUNCEMENT"
            val data = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "message" to cleanMessage,
                "type" to safeType,
                "visibility" to "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp(),
            )
            val cleanCode = matchCode.trim().take(32)
            if (cleanCode.isNotEmpty()) data["matchCode"] = cleanCode
            db.collection("notifications").document().set(data).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddModerator(targetUser: UserProfile, addedByEmail: String): Result<Unit> {
        val path = "moderators/${targetUser.userId}"
        return try {
            requireUserId()
            require(targetUser.userId.isNotBlank()) { "অবৈধ প্লেয়ার আইডি।" }
            require(!targetUser.email.equals(ADMIN_EMAIL, ignoreCase = true)) {
                "প্রাইমারি অ্যাডমিন ইতিমধ্যেই পূর্ণ ক্ষমতাপ্রাপ্ত।"
            }
            val modsRef = db.collection("moderators")
            val existingDocs = modsRef.get().await().documents
            val alreadyExists = existingDocs.any { it.id == targetUser.userId }
            val activeCount = existingDocs.count { it.getBoolean("active") == true }
            require(alreadyExists || activeCount < 3) {
                "সর্বোচ্চ ৩ জন মডারেটর রাখা যাবে। নতুন যোগ করতে আগে একজন রিমুভ করুন।"
            }
            modsRef.document(targetUser.userId).set(
                mapOf(
                    "userId" to targetUser.userId,
                    "email" to targetUser.email.trim().take(120),
                    "gamerTag" to targetUser.gamerTag.ifBlank { targetUser.displayName }.trim().take(40),
                    "active" to true,
                    "addedBy" to addedByEmail.trim().ifBlank { ADMIN_EMAIL }.take(120),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminRemoveModerator(modUid: String): Result<Unit> {
        val path = "moderators/$modUid"
        return try {
            requireUserId()
            require(modUid.isNotBlank()) { "মডারেটর আইডি পাওয়া যায়নি।" }
            db.collection("moderators").document(modUid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAdjustUserBalance(
        targetUser: UserProfile,
        walletBucket: String,
        amountDelta: Long,
        note: String,
    ): Result<Unit> {
        val path = "users/${targetUser.userId}"
        return try {
            requireUserId()
            val callerEmail = auth.currentUser?.email.orEmpty()
            if (targetUser.email.equals(ADMIN_EMAIL, ignoreCase = true) && !callerEmail.equals(ADMIN_EMAIL, ignoreCase = true)) {
                return Result.failure(IllegalStateException("মডারেটর প্রাইমারি অ্যাডমিনের ব্যালেন্স পরিবর্তন করতে পারবেন না।"))
            }
            require(amountDelta != 0L) { "Enter a non-zero amount." }
            val uRef = userDoc(targetUser.userId)
            val freshSnap = uRef.get().await()
            val currentBal = freshSnap.getLong(walletBucket)
                ?: if (walletBucket == "winningBalance") targetUser.winningBalance else targetUser.balance
            val newBal = (currentBal + amountDelta).coerceAtLeast(0L)
            val actualDelta = newBal - currentBal
            require(actualDelta != 0L) { "Balance is already ৳0." }

            val batch = db.batch()
            batch.update(
                uRef,
                mapOf(
                    walletBucket to newBal,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            val txRef = db.collection("walletRequests").document()
            batch.set(
                txRef,
                mapOf(
                    "userId" to targetUser.userId,
                    "playerTag" to targetUser.gamerTag.ifBlank { targetUser.displayName }.take(40),
                    "txType" to if (walletBucket == "winningBalance") TxType.WINNING.name else TxType.DEPOSIT.name,
                    "amount" to abs(actualDelta),
                    "provider" to "Admin Panel",
                    "reference" to "ADM-${System.currentTimeMillis().toString().takeLast(6)}",
                    "accountNumber" to targetUser.playerUid.take(24),
                    "note" to note.trim().ifBlank {
                        if (actualDelta > 0L) "Added ৳$actualDelta by Admin" else "Adjusted ৳$actualDelta by Admin"
                    }.take(140),
                    "status" to TxStatus.COMPLETED.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            if (actualDelta > 0L) {
                val isWinning = walletBucket == "winningBalance"
                val notifTitle = if (isWinning) {
                    "WINNING BONUS ADDED · +৳$actualDelta"
                } else {
                    "DEPOSIT BALANCE ADDED · +৳$actualDelta"
                }
                val notifMessage = note.trim().ifBlank {
                    if (isWinning) {
                        "অভিনন্দন! আপনার উইনিং ওয়ালেটে ৳$actualDelta যোগ করা হয়েছে।"
                    } else {
                        "আপনার ডিপোজিট ওয়ালেটে ৳$actualDelta অ্যাড করা হয়েছে। এখনই ম্যাচে জয়েন করতে পারেন!"
                    }
                }.take(300)
                batch.set(
                    db.collection("notifications").document(),
                    mapOf(
                        "title" to notifTitle,
                        "message" to notifMessage,
                        "type" to if (isWinning) "WINNING_REWARD" else "DEPOSIT_ADDED",
                        "visibility" to "TARGETED",
                        "targetUserIds" to listOf(targetUser.userId),
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdatePlayerDetails(
        targetUser: UserProfile,
        displayName: String,
        gamerTag: String,
        freeFireUid: String,
        phone: String,
    ): Result<Unit> {
        val path = "users/${targetUser.userId}"
        return try {
            requireUserId()
            val cleanDisplay = displayName.trim().take(50)
            val cleanTag = gamerTag.trim().take(30)
            require(cleanDisplay.isNotEmpty()) { "Display name cannot be empty." }
            require(cleanTag.isNotEmpty()) { "Gamer tag cannot be empty." }
            userDoc(targetUser.userId).update(
                mapOf(
                    "displayName" to cleanDisplay,
                    "gamerTag" to cleanTag,
                    "freeFireUid" to freeFireUid.trim().take(24),
                    "phone" to phone.trim().take(20),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            val lbRef = db.collection("leaderboard").document(targetUser.userId)
            if (lbRef.get().await().exists()) {
                lbRef.update(
                    mapOf("gamerTag" to cleanTag, "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }
            usernameLookupRef(targetUser.userId).set(
                mapOf(
                    "tagDocId" to usernameDocId(targetUser.userId),
                    "normalizedTag" to normalizeGamerTag(cleanTag),
                    "gamerTag" to cleanTag,
                    "userId" to targetUser.userId,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetUserBan(
        targetUser: UserProfile,
        banned: Boolean,
        reason: String,
    ): Result<Unit> {
        val path = "users/${targetUser.userId}"
        return try {
            val adminUid = requireUserId()
            val callerEmail = auth.currentUser?.email.orEmpty()
            if (targetUser.email.equals(ADMIN_EMAIL, ignoreCase = true) && !callerEmail.equals(ADMIN_EMAIL, ignoreCase = true)) {
                return Result.failure(IllegalStateException("প্রাইমারি অ্যাডমিন অ্যাকাউন্ট ব্যান করা যাবে না।"))
            }
            val uRef = userDoc(targetUser.userId)
            val freshSnap = uRef.get().await()
            val deviceKey = (freshSnap.getString("deviceKey").orEmpty().ifBlank { targetUser.deviceKey }).trim().take(64)
            val cleanReason = if (banned) reason.trim().ifBlank { "Fair-play violation" }.take(160) else ""
            val batch = db.batch()
            batch.update(
                uRef,
                mapOf(
                    "banned" to banned,
                    "banReason" to cleanReason,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            if (deviceKey.length >= 16) {
                val devRef = db.collection("bannedDevices").document(deviceKey)
                if (banned) {
                    batch.set(
                        devRef,
                        mapOf(
                            "deviceKey" to deviceKey,
                            "userId" to targetUser.userId,
                            "gamerTag" to targetUser.gamerTag.ifBlank { "PLAYER" }.take(40),
                            "reason" to cleanReason,
                            "bannedBy" to adminUid,
                            "createdAt" to FieldValue.serverTimestamp(),
                        )
                    )
                } else {
                    batch.delete(devRef)
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveModePreset(preset: ModePrizePreset): Result<Unit> {
        val cleanModeId = preset.modeId.trim().take(32)
        val path = "modePresets/$cleanModeId"
        return try {
            requireUserId()
            require(cleanModeId.isNotEmpty()) { "Invalid game mode ID." }
            val safeRankCount = if (preset.rankCount in listOf(1, 3, 5)) preset.rankCount else 5
            val cleanPrizes = preset.rankPrizes.take(safeRankCount).map { it.coerceIn(0L, 1_000_000L) }
                .ifEmpty { listOf(preset.totalRankPool.coerceIn(0L, 1_000_000L)) }
            db.collection("modePresets").document(cleanModeId).set(
                mapOf(
                    "modeId" to cleanModeId,
                    "entryFee" to preset.entryFee.coerceIn(0L, 100_000L),
                    "perKill" to preset.perKill.coerceIn(0L, 100_000L),
                    "maxSlots" to preset.maxSlots.coerceIn(2L, 500L),
                    "mapName" to preset.mapName.trim().ifBlank { "Bermuda" }.take(40),
                    "matchType" to preset.matchType.trim().ifBlank { "Solo" }.take(20),
                    "rankCount" to safeRankCount,
                    "rankPrizes" to cleanPrizes,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminCreateTournament(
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
    ): Result<Unit> {
        val path = "tournaments"
        return try {
            requireUserId()
            require(title.trim().isNotEmpty()) { "Match title is required." }
            require(maxSlots in 2L..500L) { "Slots must be between 2 and 500." }
            val safeRankCount = if (rankCount in listOf(1, 3, 5)) rankCount else 5
            val cleanRankPrizes = rankPrizes.take(safeRankCount).map { it.coerceIn(0L, 1_000_000L) }
            val matchCode = (System.currentTimeMillis() % 89999L + 10000L).toString()
            val cleanMap = mapName.trim().ifBlank { "Bermuda" }.take(40)
            val cleanType = matchType.trim().ifBlank { "Solo" }.take(20)
            val batch = db.batch()
            val tData = mutableMapOf<String, Any>(
                "matchCode" to matchCode,
                "modeId" to modeId,
                "title" to title.trim().take(120),
                "scheduleLabel" to scheduleLabel.trim().ifBlank { "Starting Soon" }.take(60),
                "mapName" to cleanMap,
                "matchType" to cleanType,
                "platform" to "Android",
                "totalPrize" to totalPrize.coerceAtLeast(0L),
                "perKill" to perKill.coerceAtLeast(0L),
                "entryFee" to entryFee.coerceAtLeast(0L),
                "joinedCount" to 0L,
                "maxSlots" to maxSlots,
                "roomId" to roomId.trim().take(40),
                "roomPassword" to roomPassword.trim().take(40),
                "status" to TournamentStatus.OPEN.name,
                "visibility" to "PUBLIC",
                "startAtMillis" to startAtMillis.coerceAtLeast(0L),
                "rankCount" to safeRankCount,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (cleanRankPrizes.isNotEmpty()) {
                tData["rankPrizes"] = cleanRankPrizes
            }
            val uniqueDocId = "m_${System.currentTimeMillis()}_${(100..999).random()}"
            batch.set(db.collection("tournaments").document(uniqueDocId), tData)

            if (saveAsPreset) {
                val presetPrizes = cleanRankPrizes.ifEmpty { listOf(totalPrize.coerceIn(0L, 1_000_000L)) }
                batch.set(
                    db.collection("modePresets").document(modeId),
                    mapOf(
                        "modeId" to modeId,
                        "entryFee" to entryFee.coerceIn(0L, 100_000L),
                        "perKill" to perKill.coerceIn(0L, 100_000L),
                        "maxSlots" to maxSlots,
                        "mapName" to cleanMap,
                        "matchType" to cleanType,
                        "rankCount" to safeRankCount,
                        "rankPrizes" to presetPrizes,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateTournament(
        tournamentId: String,
        status: TournamentStatus,
        roomId: String,
        roomPassword: String,
        scheduleLabel: String,
        startAtMillis: Long,
    ): Result<Unit> {
        val path = "tournaments/$tournamentId"
        return try {
            requireUserId()
            val tRef = db.collection("tournaments").document(tournamentId)
            val snap = tRef.get().await()
            val oldRoomId = snap.getString("roomId").orEmpty()
            val oldRoomPass = snap.getString("roomPassword").orEmpty()
            val matchCode = snap.getString("matchCode").orEmpty()
            val title = snap.getString("title").orEmpty()
            val cleanRoomId = roomId.trim().take(40)
            val cleanRoomPass = roomPassword.trim().take(40)
            val cleanSched = scheduleLabel.trim().ifBlank { "Check Room" }.take(60)
            val safeStartAt = startAtMillis.coerceAtLeast(0L)

            val roomCredentialsUpdated = (cleanRoomId.isNotBlank() || cleanRoomPass.isNotBlank()) &&
                (cleanRoomId != oldRoomId || cleanRoomPass != oldRoomPass)

            val joinedUids = tRef.collection("participants").get().await().documents
                .mapNotNull { it.getString("userId")?.takeIf { uid -> uid.isNotBlank() } }
                .distinct()

            val mappedRegStatus = when (status) {
                TournamentStatus.OPEN -> RegistrationStatus.UPCOMING.name
                TournamentStatus.PLAYING -> RegistrationStatus.PLAYING.name
                TournamentStatus.COMPLETED -> RegistrationStatus.COMPLETED.name
            }

            val ops = mutableListOf<(WriteBatch) -> Unit>()
            ops += { b ->
                b.update(
                    tRef,
                    mapOf(
                        "status" to status.name,
                        "roomId" to cleanRoomId,
                        "roomPassword" to cleanRoomPass,
                        "scheduleLabel" to cleanSched,
                        "startAtMillis" to safeStartAt,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            // Keep joined players' personal registration cards synced with the updated Room ID, Password & Status
            joinedUids.forEach { uid ->
                val regRef = userDoc(uid).collection("registrations").document("reg_$tournamentId")
                if (regRef.get().await().exists()) {
                    ops += { b ->
                        b.update(
                            regRef,
                            mapOf(
                                "roomId" to cleanRoomId,
                                "roomPassword" to cleanRoomPass,
                                "scheduleLabel" to cleanSched,
                                "startAtMillis" to safeStartAt,
                                "status" to mappedRegStatus,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        )
                    }
                }
            }
            // Automatically notify ONLY players who joined this match whenever Room ID or Password is added/changed
            if (roomCredentialsUpdated && joinedUids.isNotEmpty()) {
                val roomText = cleanRoomId.ifBlank { "Set in App" }
                val passText = cleanRoomPass.ifBlank { "No Pass" }
                val safeNotifTitle = "ROOM ID & PASS LIVE · #$matchCode".take(100)
                val safeNotifMsg = "${title.take(100)}\nRoom ID: $roomText · Pass: $passText\nম্যাচ শুরু হওয়ার আগে দ্রুত কাস্টম রুমে প্রবেশ করুন!".take(390)
                joinedUids.chunked(500).forEach { uidChunk ->
                    ops += { b ->
                        b.set(
                            db.collection("notifications").document(),
                            mapOf(
                                "title" to safeNotifTitle,
                                "message" to safeNotifMsg,
                                "type" to "ROOM_ALERT",
                                "matchCode" to matchCode.take(32),
                                "visibility" to "TARGETED",
                                "targetUserIds" to uidChunk,
                                "createdAt" to FieldValue.serverTimestamp(),
                            )
                        )
                    }
                }
            }
            commitOpsInChunks(ops)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /** Hides or unhides a tournament from regular players while keeping joined players' Room IDs intact. */
    suspend fun adminToggleTournamentVisibility(
        tournamentId: String,
        hide: Boolean,
    ): Result<Unit> {
        val path = "tournaments/$tournamentId"
        return try {
            requireUserId()
            db.collection("tournaments").document(tournamentId).update(
                mapOf(
                    "visibility" to if (hide) "HIDDEN" else "PUBLIC",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /** Refunds a single joined player back to their Deposit Balance and frees their match slots. */
    suspend fun adminRefundPlayer(
        tournament: Tournament,
        participant: MatchParticipant,
    ): Result<Unit> {
        val path = "tournaments/${tournament.id}/participants/${participant.userId}"
        return try {
            requireUserId()
            val tRef = db.collection("tournaments").document(tournament.id)
            val partRef = tRef.collection("participants").document(participant.userId)
            val uRef = userDoc(participant.userId)
            val regRef = uRef.collection("registrations").document("reg_${tournament.id}")

            val tSnap = tRef.get().await()
            val uSnap = uRef.get().await()
            val regSnap = regRef.get().await()

            val slotsToFree = participant.slotCount.coerceAtLeast(1L)
            val currentJoined = tSnap.getLong("joinedCount") ?: tournament.joinedCount
            val refundAmount = regSnap.getLong("entryFee")
                ?: (tournament.entryFee * slotsToFree).coerceAtLeast(0L)
            val currentPlayed = uSnap.getLong("matchesPlayed") ?: 0L

            val batch = db.batch()
            batch.delete(partRef)
            if (regSnap.exists()) {
                batch.delete(regRef)
            }
            batch.update(
                tRef,
                mapOf(
                    "joinedCount" to (currentJoined - slotsToFree).coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            if (uSnap.exists()) {
                batch.update(
                    uRef,
                    mapOf(
                        "balance" to FieldValue.increment(refundAmount),
                        "matchesPlayed" to (currentPlayed - 1L).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            if (refundAmount > 0L) {
                batch.set(
                    db.collection("walletRequests").document(),
                    mapOf(
                        "userId" to participant.userId,
                        "playerTag" to participant.gamerTag.ifBlank { "PLAYER" }.take(40),
                        "txType" to TxType.REFUND.name,
                        "amount" to refundAmount,
                        "provider" to "Arena",
                        "reference" to "REF-#${tournament.matchCode}",
                        "note" to "Refunded Match #${tournament.matchCode} by Admin",
                        "status" to TxStatus.COMPLETED.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            val refundTitle = if (refundAmount > 0L) {
                "MATCH REFUND CREDITED · +৳$refundAmount"
            } else {
                "MATCH SLOT REFUNDED · #${tournament.matchCode}"
            }
            val refundMsg = if (refundAmount > 0L) {
                "ম্যাচ #${tournament.matchCode} (${tournament.title.take(40)}) থেকে আপনার এন্ট্রি ফি ৳$refundAmount ডিপোজিট ওয়ালেটে রিফান্ড করা হয়েছে।"
            } else {
                "ম্যাচ #${tournament.matchCode} (${tournament.title.take(40)}) থেকে আপনার স্লট রিফান্ড ও বাতিল করা হয়েছে।"
            }
            batch.set(
                db.collection("notifications").document(),
                mapOf(
                    "title" to refundTitle.take(100),
                    "message" to refundMsg.take(300),
                    "type" to "REFUND",
                    "matchCode" to tournament.matchCode.take(32),
                    "visibility" to "TARGETED",
                    "targetUserIds" to listOf(participant.userId),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /** Pay a single joined player/squad inside a match without forcibly closing the match so Admin/Moderator can pay winners one-by-one. */
    suspend fun adminPaySingleParticipant(
        tournament: Tournament,
        participant: MatchParticipant,
        kills: Long,
        rankPosition: Int,
        rankPrize: Long,
        killBonusOverride: Long? = null,
        memberSettlements: List<SquadMemberResult> = emptyList(),
    ): Result<Unit> {
        val path = "tournaments/${tournament.id}/participants/${participant.userId}"
        return try {
            requireUserId()
            val sanitizedMembers = MatchResultCalculator.sanitizeMembers(memberSettlements)
            val safeKills = if (sanitizedMembers.isNotEmpty()) {
                sanitizedMembers.sumOf { it.kills }.coerceIn(0L, 100L)
            } else {
                kills.coerceIn(0L, 100L)
            }
            val safeRank = if (sanitizedMembers.isNotEmpty()) {
                (sanitizedMembers.map { it.rank }.filter { it > 0 }.minOrNull() ?: rankPosition).coerceIn(0, 5)
            } else {
                rankPosition.coerceIn(0, 5)
            }
            val safeRankPrize = rankPrize.coerceAtLeast(0L)
            val killBonus = (killBonusOverride ?: (safeKills * tournament.perKill.coerceAtLeast(0L))).coerceAtLeast(0L)
            val total = if (sanitizedMembers.isNotEmpty()) {
                sanitizedMembers.sumOf { it.reward }.coerceAtLeast(0L)
            } else {
                killBonus + safeRankPrize
            }

            val tRef = db.collection("tournaments").document(tournament.id)
            val partRef = tRef.collection("participants").document(participant.userId)
            val partSnap = partRef.get().await()
            require(partSnap.exists()) {
                "এই প্লেয়ার ম্যাচ #${tournament.matchCode}-এ জয়েন করেনি। শুধুমাত্র জয়েন করা প্লেয়ারকেই পুরস্কার দেওয়া যাবে।"
            }
            require(partSnap.getBoolean("settled") != true) {
                "${participant.gamerTag} কে এই ম্যাচের রেজাল্ট ও পুরস্কার আগেই দেওয়া হয়েছে।"
            }
            val uRef = userDoc(participant.userId)
            val uSnap = uRef.get().await()
            val batch = db.batch()

            if (uSnap.exists()) {
                if (total > 0L || (safeRank == 1 && participant.paidRank != 1)) {
                    val updates = mutableMapOf<String, Any>(
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    if (total > 0L) {
                        updates["winningBalance"] = FieldValue.increment(total)
                        updates["totalEarnings"] = FieldValue.increment(total)
                    }
                    if (safeRank == 1 && participant.paidRank != 1) {
                        updates["matchesWon"] = FieldValue.increment(1L)
                    }
                    batch.update(uRef, updates)
                }

                if (total > 0L) {
                    val detailParts = MatchResultCalculator.formatDetailSummary(
                        kills = safeKills,
                        killBonus = killBonus,
                        rankPosition = safeRank,
                        rankPrize = safeRankPrize,
                        members = sanitizedMembers,
                    )

                    batch.set(
                        db.collection("walletRequests").document(),
                        mapOf(
                            "userId" to participant.userId,
                            "playerTag" to participant.gamerTag.ifBlank { "PLAYER" }.take(40),
                            "txType" to TxType.WINNING.name,
                            "amount" to total,
                            "provider" to "Arena",
                            "reference" to "WIN-#${tournament.matchCode}",
                            "note" to "$detailParts · ${tournament.title.take(50)}",
                            "status" to TxStatus.COMPLETED.name,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )

                    batch.set(
                        db.collection("notifications").document(),
                        mapOf(
                            "title" to "MATCH REWARD WON · +৳$total",
                            "message" to "অভিনন্দন ${participant.gamerTag.ifBlank { "Player" }}! ম্যাচ #${tournament.matchCode} ($detailParts) থেকে আপনার উইনিং ওয়ালেটে ৳$total যোগ হয়েছে!",
                            "type" to "WINNING_REWARD",
                            "matchCode" to tournament.matchCode.take(32),
                            "visibility" to "TARGETED",
                            "targetUserIds" to listOf(participant.userId),
                            "createdAt" to FieldValue.serverTimestamp(),
                        )
                    )

                    val lbRef = db.collection("leaderboard").document(participant.userId)
                    val safeTag = participant.gamerTag.ifBlank { "PLAYER" }.take(30)
                    if (lbRef.get().await().exists()) {
                        batch.update(
                            lbRef,
                            mapOf(
                                "gamerTag" to safeTag,
                                "monthlyEarnings" to FieldValue.increment(total),
                                "lifetimeEarnings" to FieldValue.increment(total),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        )
                    } else {
                        val played = uSnap.getLong("matchesPlayed") ?: 1L
                        batch.set(
                            lbRef,
                            mapOf(
                                "userId" to participant.userId,
                                "gamerTag" to safeTag,
                                "monthlyMatches" to played,
                                "monthlyEarnings" to total,
                                "lifetimeMatches" to played,
                                "lifetimeEarnings" to total,
                                "visibility" to "PUBLIC",
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        )
                    }
                }
            }

            val nextPaidRank = if (safeRank > 0) safeRank else participant.paidRank
            val partUpdates = mutableMapOf<String, Any>(
                "settled" to true,
                "paidAmount" to FieldValue.increment(total),
                "paidKills" to (participant.paidKills + safeKills).coerceAtMost(100L),
                "paidRank" to nextPaidRank,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (sanitizedMembers.isNotEmpty()) {
                partUpdates["memberResults"] = MatchResultCalculator.toFirestoreMaps(sanitizedMembers)
            }
            batch.update(partRef, partUpdates)

            if (safeRank == 1 || (tournament.winnerTag.isBlank() && total > 0L)) {
                batch.update(
                    tRef,
                    mapOf(
                        "winnerTag" to participant.gamerTag.ifBlank { "PLAYER" }.take(40),
                        "winnerPrize" to (if (safeRank == 1) total else maxOf(tournament.winnerPrize, total)),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        } catch (e: IllegalStateException) {
            Result.failure(e)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /** Finalizes a match as COMPLETED after players have been paid individually inside the match. */
    suspend fun adminMarkMatchCompleted(
        tournament: Tournament,
        participants: List<MatchParticipant>,
    ): Result<Unit> {
        val path = "tournaments/${tournament.id}"
        return try {
            requireUserId()
            val tRef = db.collection("tournaments").document(tournament.id)
            val ops = mutableListOf<(WriteBatch) -> Unit>()
            val topPaid = participants.firstOrNull { it.paidRank == 1 }
                ?: participants.filter { it.paidAmount > 0L }.maxByOrNull { it.paidAmount }

            val winnerTag = topPaid?.gamerTag?.ifBlank { "PLAYER" } ?: tournament.winnerTag
            val winnerPrize = topPaid?.paidAmount?.takeIf { it > 0L } ?: tournament.winnerPrize

            if (topPaid != null && winnerPrize > 0L && tournament.parsedStatus != TournamentStatus.COMPLETED) {
                ops += { b ->
                    b.set(
                        db.collection("recentWins").document(),
                        mapOf(
                            "userId" to topPaid.userId,
                            "gamerTag" to winnerTag.take(40),
                            "amount" to winnerPrize,
                            "modeLabel" to ArenaCatalog.modeById(tournament.modeId).title,
                            "matchCode" to tournament.matchCode,
                            "visibility" to "PUBLIC",
                            "createdAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
            }
            participants.forEach { p ->
                val regRef = userDoc(p.userId).collection("registrations").document("reg_${tournament.id}")
                if (regRef.get().await().exists()) {
                    ops += { b ->
                        b.update(
                            regRef,
                            mapOf(
                                "status" to RegistrationStatus.COMPLETED.name,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        )
                    }
                }
            }
            val tUpdates = mutableMapOf<String, Any>(
                "status" to TournamentStatus.COMPLETED.name,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (winnerTag.isNotBlank()) tUpdates["winnerTag"] = winnerTag.take(40)
            if (winnerPrize > 0L) tUpdates["winnerPrize"] = winnerPrize
            ops += { b -> b.update(tRef, tUpdates) }
            commitOpsInChunks(ops)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /** Multi-player match result settlement: credits per-player Kills * perKill + Rank Prize (1st-5th in BR). */
    suspend fun adminSettleMatchResults(
        tournament: Tournament,
        settlements: List<PlayerSettlementInput>,
    ): Result<Unit> {
        val path = "tournaments/${tournament.id}"
        return try {
            requireUserId()
            val payouts = settlements.map { input ->
                val sanitizedMembers = MatchResultCalculator.sanitizeMembers(input.memberSettlements)
                val effectiveKills = if (sanitizedMembers.isNotEmpty()) {
                    sanitizedMembers.sumOf { it.kills }.coerceIn(0L, 100L)
                } else {
                    input.kills.coerceIn(0L, 100L)
                }
                val killBonus = (input.killBonusOverride ?: (effectiveKills * tournament.perKill.coerceAtLeast(0L))).coerceAtLeast(0L)
                val total = if (sanitizedMembers.isNotEmpty()) {
                    sanitizedMembers.sumOf { it.reward }.coerceAtLeast(0L)
                } else {
                    killBonus + input.rankPrize.coerceAtLeast(0L)
                }
                Triple(
                    input.copy(kills = effectiveKills, memberSettlements = sanitizedMembers),
                    killBonus,
                    total,
                )
            }
            require(payouts.isNotEmpty()) {
                "কমপক্ষে একজন প্লেয়ারের ফলাফল সেভ করুন।"
            }

            val tRef = db.collection("tournaments").document(tournament.id)
            val existingParts = tRef.collection("participants").get().await().documents.associateBy { it.id }
            val joinedUserIds = existingParts.keys
            val invalidNonJoined = payouts.filter { (input, _, _) ->
                input.userId.isBlank() || input.userId !in joinedUserIds
            }
            require(invalidNonJoined.isEmpty()) {
                "ম্যাচে জয়েন করেনি এমন প্লেয়ারকে পুরস্কার বা রেজাল্ট দেওয়া যাবে না।"
            }
            val alreadySettledUserIds = existingParts
                .filterValues { it.getBoolean("settled") == true }
                .keys
            val eligibleIds = MatchResultCalculator.filterEligibleJoinedParticipants(
                settlements = payouts.map { it.first },
                joinedUserIds = joinedUserIds,
                alreadySettledUserIds = alreadySettledUserIds,
            ).map { it.userId }.toSet()
            val eligiblePayouts = payouts.filter { (input, _, _) ->
                input.userId in eligibleIds
            }
            val ops = mutableListOf<(WriteBatch) -> Unit>()
            for ((input, killBonus, total) in eligiblePayouts) {
                val uRef = userDoc(input.userId)
                val uSnap = uRef.get().await()
                if (uSnap.exists()) {
                    if (total > 0L || input.rankPosition == 1) {
                        val updates = mutableMapOf<String, Any>(
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                        if (total > 0L) {
                            updates["winningBalance"] = FieldValue.increment(total)
                            updates["totalEarnings"] = FieldValue.increment(total)
                        }
                        if (input.rankPosition == 1) {
                            updates["matchesWon"] = FieldValue.increment(1L)
                        }
                        ops += { b -> b.update(uRef, updates) }
                    }

                    if (total > 0L) {
                        val detailParts = MatchResultCalculator.formatDetailSummary(
                            kills = input.kills,
                            killBonus = killBonus,
                            rankPosition = input.rankPosition,
                            rankPrize = input.rankPrize,
                            members = input.memberSettlements,
                        )

                        ops += { b ->
                            b.set(
                                db.collection("walletRequests").document(),
                                mapOf(
                                    "userId" to input.userId,
                                    "playerTag" to input.gamerTag.ifBlank { "PLAYER" }.take(40),
                                    "txType" to TxType.WINNING.name,
                                    "amount" to total,
                                    "provider" to "Arena",
                                    "reference" to "WIN-#${tournament.matchCode}",
                                    "note" to "$detailParts · ${tournament.title.take(50)}",
                                    "status" to TxStatus.COMPLETED.name,
                                    "createdAt" to FieldValue.serverTimestamp(),
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                )
                            )
                        }

                        ops += { b ->
                            b.set(
                                db.collection("notifications").document(),
                                mapOf(
                                    "title" to "MATCH REWARD WON · +৳$total",
                                    "message" to "অভিনন্দন ${input.gamerTag.ifBlank { "Player" }}! ম্যাচ #${tournament.matchCode} ($detailParts) থেকে আপনার উইনিং ওয়ালেটে ৳$total যোগ হয়েছে!",
                                    "type" to "WINNING_REWARD",
                                    "matchCode" to tournament.matchCode.take(32),
                                    "visibility" to "TARGETED",
                                    "targetUserIds" to listOf(input.userId),
                                    "createdAt" to FieldValue.serverTimestamp(),
                                )
                            )
                        }

                        val lbRef = db.collection("leaderboard").document(input.userId)
                        val safeTag = input.gamerTag.ifBlank { "PLAYER" }.take(30)
                        if (lbRef.get().await().exists()) {
                            ops += { b ->
                                b.update(
                                    lbRef,
                                    mapOf(
                                        "gamerTag" to safeTag,
                                        "monthlyEarnings" to FieldValue.increment(total),
                                        "lifetimeEarnings" to FieldValue.increment(total),
                                        "updatedAt" to FieldValue.serverTimestamp(),
                                    )
                                )
                            }
                        } else {
                            val played = uSnap.getLong("matchesPlayed") ?: 1L
                            ops += { b ->
                                b.set(
                                    lbRef,
                                    mapOf(
                                        "userId" to input.userId,
                                        "gamerTag" to safeTag,
                                        "monthlyMatches" to played,
                                        "monthlyEarnings" to total,
                                        "lifetimeMatches" to played,
                                        "lifetimeEarnings" to total,
                                        "visibility" to "PUBLIC",
                                        "updatedAt" to FieldValue.serverTimestamp(),
                                    )
                                )
                            }
                        }
                    }
                }
                if (existingParts.containsKey(input.userId)) {
                    val partRef = tRef.collection("participants").document(input.userId)
                    val partUpdates = mutableMapOf<String, Any>(
                        "settled" to true,
                        "paidAmount" to FieldValue.increment(total),
                        "paidKills" to input.kills.coerceIn(0L, 100L),
                        "paidRank" to input.rankPosition.coerceIn(0, 5),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    if (input.memberSettlements.isNotEmpty()) {
                        partUpdates["memberResults"] = MatchResultCalculator.toFirestoreMaps(input.memberSettlements)
                    }
                    ops += { b -> b.update(partRef, partUpdates) }
                }
                val regRef = uRef.collection("registrations").document("reg_${tournament.id}")
                if (regRef.get().await().exists()) {
                    ops += { b ->
                        b.update(
                            regRef,
                            mapOf(
                                "status" to RegistrationStatus.COMPLETED.name,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        )
                    }
                }
            }

            val topWinner = eligiblePayouts.firstOrNull { it.first.rankPosition == 1 }
                ?: eligiblePayouts.maxByOrNull { it.third }
            if (topWinner != null && topWinner.third > 0L) {
                ops += { b ->
                    b.set(
                        db.collection("recentWins").document(),
                        mapOf(
                            "userId" to topWinner.first.userId,
                            "gamerTag" to topWinner.first.gamerTag.ifBlank { "PLAYER" }.take(40),
                            "amount" to topWinner.third,
                            "modeLabel" to ArenaCatalog.modeById(tournament.modeId).title,
                            "matchCode" to tournament.matchCode,
                            "visibility" to "PUBLIC",
                            "createdAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
            }
            val tUpdates = mutableMapOf<String, Any>(
                "status" to TournamentStatus.COMPLETED.name,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (topWinner != null) {
                if (topWinner.third > 0L || topWinner.first.rankPosition == 1) {
                    tUpdates["winnerTag"] = topWinner.first.gamerTag.ifBlank { "PLAYER" }.take(40)
                    tUpdates["winnerPrize"] = topWinner.third
                } else if (tournament.winnerTag.isBlank()) {
                    tUpdates["winnerTag"] = topWinner.first.gamerTag.ifBlank { "PLAYER" }.take(40)
                    tUpdates["winnerPrize"] = 0L
                }
            }
            ops += { b -> b.update(tRef, tUpdates) }
            commitOpsInChunks(ops)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        } catch (e: IllegalStateException) {
            Result.failure(e)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAwardWinner(
        tournament: Tournament,
        winner: UserProfile,
        prizeAmount: Long,
    ): Result<Unit> = adminSettleMatchResults(
        tournament = tournament,
        settlements = listOf(
            PlayerSettlementInput(
                userId = winner.userId,
                gamerTag = winner.gamerTag,
                kills = 0L,
                rankPosition = 1,
                rankPrize = prizeAmount,
            )
        ),
    )

    /**
     * Direct winner payout fallback for matches whose participant roster is empty or was managed externally.
     * Credits the picked user's winningBalance, records transaction + leaderboard + recentWins, and marks match COMPLETED.
     */
    suspend fun adminAwardTournamentWinnerDirect(
        tournament: Tournament,
        winner: UserProfile,
        prizeAmount: Long,
        kills: Long = 0L,
    ): Result<Unit> {
        val path = "tournaments/${tournament.id}"
        return try {
            requireUserId()
            val safePrize = prizeAmount.coerceIn(0L, 1_000_000L)
            val safeKills = kills.coerceIn(0L, 100L)
            val safeTag = winner.gamerTag.ifBlank { winner.displayName.ifBlank { "PLAYER" } }.take(40)
            require(winner.userId.isNotBlank()) { "সঠিক প্লেয়ার সিলেক্ট করুন।" }

            val tRef = db.collection("tournaments").document(tournament.id)
            val partRef = tRef.collection("participants").document(winner.userId)
            val partSnap = partRef.get().await()
            if (partSnap.exists()) {
                return adminSettleMatchResults(
                    tournament = tournament,
                    settlements = listOf(
                        PlayerSettlementInput(
                            userId = winner.userId,
                            gamerTag = safeTag,
                            kills = safeKills,
                            rankPosition = 1,
                            rankPrize = safePrize,
                            killBonusOverride = 0L,
                        )
                    ),
                )
            }

            val uRef = userDoc(winner.userId)
            val uSnap = uRef.get().await()
            require(uSnap.exists()) { "নির্বাচিত ইউজারের প্রোফাইল পাওয়া যায়নি।" }

            val lbRef = db.collection("leaderboard").document(winner.userId)
            val lbExists = lbRef.get().await().exists()
            val regRef = uRef.collection("registrations").document("reg_${tournament.id}")
            val regExists = regRef.get().await().exists()

            val batch = db.batch()
            val userUpdates = mutableMapOf<String, Any>(
                "matchesWon" to FieldValue.increment(1L),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (safePrize > 0L) {
                userUpdates["winningBalance"] = FieldValue.increment(safePrize)
                userUpdates["totalEarnings"] = FieldValue.increment(safePrize)
            }
            batch.update(uRef, userUpdates)

            if (safePrize > 0L) {
                batch.set(
                    db.collection("walletRequests").document(),
                    mapOf(
                        "userId" to winner.userId,
                        "playerTag" to safeTag,
                        "txType" to TxType.WINNING.name,
                        "amount" to safePrize,
                        "provider" to "Arena",
                        "reference" to "WIN-#${tournament.matchCode}".take(64),
                        "note" to "Direct Winner #1 ($safeKills Kills) · ${tournament.title.take(50)}".take(160),
                        "status" to TxStatus.COMPLETED.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )

                batch.set(
                    db.collection("notifications").document(),
                    mapOf(
                        "title" to "MATCH REWARD WON · +৳$safePrize".take(100),
                        "message" to "অভিনন্দন $safeTag! ম্যাচ #${tournament.matchCode} থেকে আপনার উইনিং ওয়ালেটে ৳$safePrize যোগ হয়েছে!".take(390),
                        "type" to "WINNING_REWARD",
                        "matchCode" to tournament.matchCode.take(32),
                        "visibility" to "TARGETED",
                        "targetUserIds" to listOf(winner.userId),
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )

                if (lbExists) {
                    batch.update(
                        lbRef,
                        mapOf(
                            "gamerTag" to safeTag.take(30),
                            "monthlyEarnings" to FieldValue.increment(safePrize),
                            "lifetimeEarnings" to FieldValue.increment(safePrize),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                } else {
                    val played = uSnap.getLong("matchesPlayed") ?: 1L
                    batch.set(
                        lbRef,
                        mapOf(
                            "userId" to winner.userId,
                            "gamerTag" to safeTag.take(30),
                            "monthlyMatches" to played,
                            "monthlyEarnings" to safePrize,
                            "lifetimeMatches" to played,
                            "lifetimeEarnings" to safePrize,
                            "visibility" to "PUBLIC",
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }

                batch.set(
                    db.collection("recentWins").document(),
                    mapOf(
                        "userId" to winner.userId,
                        "gamerTag" to safeTag,
                        "amount" to safePrize,
                        "modeLabel" to ArenaCatalog.modeById(tournament.modeId).title,
                        "matchCode" to tournament.matchCode,
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            }

            if (regExists) {
                batch.update(
                    regRef,
                    mapOf(
                        "status" to RegistrationStatus.COMPLETED.name,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }

            batch.update(
                tRef,
                mapOf(
                    "winnerTag" to safeTag,
                    "winnerPrize" to safePrize,
                    "status" to TournamentStatus.COMPLETED.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSavePaymentConfig(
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
    ): Result<Unit> {
        val path = "config/payments"
        return try {
            requireUserId()
            val safeWithdrawLimit = if (withdrawMaxLimit <= 0L) 0L else withdrawMaxLimit.coerceIn(100L, 100000L)
            val safeMode = PaymentVerificationMode.fromRaw(gatewayMode).name
            val safeWebhook = webhookEndpointUrl.trim().take(240)
            require(safeWebhook.isEmpty() || RemoteWebhookPaymentVerifier.isSafeHttpsEndpoint(safeWebhook)) {
                "ওয়েবহুক URL অবশ্যই নিরাপদ https:// দিয়ে শুরু হতে হবে।"
            }
            db.collection("config").document("payments").set(
                mapOf(
                    "bkashNumber" to bkashNumber.trim().take(30),
                    "bkashEnabled" to bkashEnabled,
                    "bkashType" to bkashType.trim().ifBlank { "Personal" }.take(20),
                    "nagadNumber" to nagadNumber.trim().take(30),
                    "nagadEnabled" to nagadEnabled,
                    "nagadType" to nagadType.trim().ifBlank { "Personal" }.take(20),
                    "rocketNumber" to rocketNumber.trim().take(30),
                    "rocketEnabled" to rocketEnabled,
                    "rocketType" to rocketType.trim().ifBlank { "Personal" }.take(20),
                    "announcement" to announcement.trim().take(200),
                    "autoDepositEnabled" to autoDepositEnabled,
                    "autoDepositMaxLimit" to autoDepositMaxLimit.coerceIn(50L, 50000L),
                    "withdrawMaxLimit" to safeWithdrawLimit,
                    "telegramSupportUrl" to telegramSupportUrl.trim().take(180),
                    "depositGuideVideoUrl" to depositGuideVideoUrl.trim().take(240),
                    "matchGuideVideoUrl" to matchGuideVideoUrl.trim().take(240),
                    "gatewayMode" to safeMode,
                    "webhookEndpointUrl" to safeWebhook,
                    "bkashAutoEnabled" to bkashAutoEnabled,
                    "nagadAutoEnabled" to nagadAutoEnabled,
                    "rocketAutoEnabled" to rocketAutoEnabled,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminReplySupport(
        targetUserId: String,
        playerTag: String,
        category: String,
        replyText: String,
    ): Result<Unit> {
        val path = "supportMessages"
        return try {
            requireUserId()
            val clean = replyText.trim().take(500)
            require(clean.isNotEmpty()) { "Enter a reply message." }
            db.collection("supportMessages").document().set(
                mapOf(
                    "userId" to targetUserId,
                    "playerTag" to playerTag.ifBlank { "PLAYER" }.take(40),
                    "sender" to "SUPPORT",
                    "message" to clean,
                    "category" to category.take(40).ifBlank { "General" },
                    "status" to "RESOLVED",
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    companion object {
        const val MATCH_PROOF_TTL_MS = 24L * 60L * 60L * 1000L
        const val ADMIN_PROOF_STREAM_LIMIT = 120L
    }

    fun observeMatchProofs(userId: String, matchId: String): Flow<List<com.example.data.model.MatchProof>> = flow {
        val path = "tournaments/$matchId/matchProofs"
        emitAll(
            db.collection("tournaments")
                .document(matchId)
                .collection("matchProofs")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    val cutoff = System.currentTimeMillis() - MATCH_PROOF_TTL_MS
                    snap.documents.mapNotNull { doc ->
                        runCatching {
                            doc.toObject(com.example.data.model.MatchProof::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        }.getOrNull()
                    }.filter { proof ->
                        val ts = proof.createdAt?.toDate()?.time ?: 0L
                        ts == 0L || ts >= cutoff
                    }.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAllMatchProofsForAdmin(adminUid: String): Flow<List<com.example.data.model.MatchProof>> = flow {
        val path = "tournaments/*/matchProofs (collectionGroup)"
        emitAll(
            db.collectionGroup("matchProofs")
                .limit(ADMIN_PROOF_STREAM_LIMIT)
                .snapshots()
                .map { snap ->
                    val cutoff = System.currentTimeMillis() - MATCH_PROOF_TTL_MS
                    snap.documents.mapNotNull { doc ->
                        val proof = runCatching {
                            doc.toObject(com.example.data.model.MatchProof::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        }.getOrNull() ?: return@mapNotNull null
                        val ts = proof.createdAt?.toDate()?.time ?: 0L
                        if (ts > 0L && ts < cutoff) return@mapNotNull null
                        val resolvedMatchId = proof.matchId.ifBlank { doc.reference.parent.parent?.id.orEmpty() }
                        proof.copy(id = proof.id.ifBlank { doc.id }, matchId = resolvedMatchId)
                    }.sortedByDescending { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                }
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    logStreamErrorIfActive(error, adminUid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun adminPurgeExpiredMatchProofs(): Result<Int> {
        val path = "tournaments/*/matchProofs (purgeExpired)"
        return try {
            requireUserId()
            val cutoff = System.currentTimeMillis() - MATCH_PROOF_TTL_MS
            val pageSize = 50L
            val expiredRefs = mutableListOf<com.google.firebase.firestore.DocumentReference>()
            var lastDoc: DocumentSnapshot? = null
            var scanned = 0
            while (scanned < 2000) {
                var query = db.collectionGroup("matchProofs").limit(pageSize)
                if (lastDoc != null) {
                    query = query.startAfter(lastDoc)
                }
                val snap = query.get().await()
                if (snap.isEmpty) break
                for (doc in snap.documents) {
                    val ts = doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                    if (ts > 0L && ts < cutoff) {
                        expiredRefs.add(doc.reference)
                    }
                }
                scanned += snap.size()
                lastDoc = snap.documents.lastOrNull()
                if (snap.size() < pageSize.toInt()) break
            }
            if (expiredRefs.isEmpty()) return Result.success(0)
            val ops = expiredRefs.map { ref ->
                val op: (WriteBatch) -> Unit = { batch -> batch.delete(ref) }
                op
            }
            commitOpsInChunks(ops, chunkSize = 400)
            Result.success(expiredRefs.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteAllMatchProofs(): Result<Int> {
        val path = "tournaments/*/matchProofs (deleteAll)"
        return try {
            requireUserId()
            val pageSize = 50L
            var totalDeleted = 0
            var iterations = 0
            while (iterations < 40) {
                val snap = db.collectionGroup("matchProofs").limit(pageSize).get().await()
                if (snap.isEmpty) break
                val ops = snap.documents.map { doc ->
                    val ref = doc.reference
                    val op: (WriteBatch) -> Unit = { batch -> batch.delete(ref) }
                    op
                }
                commitOpsInChunks(ops, chunkSize = 400)
                totalDeleted += snap.size()
                iterations += 1
                if (snap.size() < pageSize.toInt()) break
            }
            Result.success(totalDeleted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteMatchProof(matchId: String, proofId: String): Result<Unit> {
        val path = "tournaments/$matchId/matchProofs/$proofId"
        return try {
            requireUserId()
            db.collection("tournaments").document(matchId).collection("matchProofs").document(proofId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun submitMatchProof(
        matchId: String,
        matchTitle: String,
        userId: String,
        gamerTag: String,
        slotNumber: Long,
        base64Image: String,
        note: String,
    ): Result<Unit> {
        val path = "tournaments/$matchId/matchProofs"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val cleanMatchId = matchId.trim()
            require(cleanMatchId.isNotBlank()) { "ম্যাচ আইডি পাওয়া যায়নি।" }
            require(base64Image.isNotBlank() && base64Image.startsWith("data:image/")) {
                "প্রথমে গ্যালারি বা ফাইল থেকে ম্যাচের স্ক্রিনশট নির্বাচন করুন।"
            }
            require(base64Image.length <= 750_000) {
                "স্ক্রিনশটটি অনেক বড়। অনুগ্রহ করে ছোট বা পরিষ্কার স্ক্রিনশট দিন।"
            }
            val proofRef = db.collection("tournaments").document(cleanMatchId).collection("matchProofs").document()
            val payload = mapOf(
                "matchId" to cleanMatchId,
                "matchTitle" to matchTitle.trim().take(120),
                "userId" to uid,
                "gamerTag" to gamerTag.trim().take(40).ifBlank { "PLAYER" },
                "slotNumber" to slotNumber.coerceAtLeast(1L),
                "proofImageBase64" to base64Image,
                "note" to note.trim().take(160),
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
            )
            proofRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminReviewMatchProof(
        matchId: String,
        proofId: String,
        newStatus: String,
    ): Result<Unit> {
        val path = "tournaments/$matchId/matchProofs/$proofId"
        return try {
            requireUserId()
            val cleanStatus = newStatus.trim().uppercase()
            require(cleanStatus in setOf("PENDING", "APPROVED", "REJECTED")) {
                "অবৈধ স্ট্যাটাস।"
            }
            val pRef = db.collection("tournaments").document(matchId).collection("matchProofs").document(proofId)
            pRef.update(
                mapOf(
                    "status" to cleanStatus,
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}

object MatchResultCalculator {
    fun sanitizeMembers(members: List<SquadMemberResult>): List<SquadMemberResult> =
        members.mapNotNull { member ->
            val cleanName = member.name.trim().take(36)
            if (cleanName.isBlank()) {
                null
            } else {
                SquadMemberResult(
                    name = cleanName,
                    kills = member.kills.coerceIn(0L, 100L),
                    rank = member.rank.coerceIn(0, 5),
                    reward = member.reward.coerceIn(0L, 1_000_000L),
                )
            }
        }.take(4)

    fun toFirestoreMaps(members: List<SquadMemberResult>): List<Map<String, Any>> =
        sanitizeMembers(members).map { m ->
            mapOf(
                "name" to m.name,
                "kills" to m.kills,
                "rank" to m.rank,
                "reward" to m.reward,
            )
        }

    fun formatDetailSummary(
        kills: Long,
        killBonus: Long,
        rankPosition: Int,
        rankPrize: Long,
        members: List<SquadMemberResult>,
    ): String {
        if (members.size > 1) {
            val parts = members.map { m ->
                val tag = buildString {
                    append(m.name)
                    if (m.kills > 0L) append(" ${m.kills}K")
                    if (m.rank > 0) append(" #${m.rank}")
                    append(": ৳${m.reward}")
                }
                tag
            }
            return parts.joinToString(", ").take(140)
        }
        return buildList {
            if (rankPosition > 0 && rankPrize > 0L) {
                add(if (rankPosition == 1) "Rank #1 Booyah (৳$rankPrize)" else "Rank #$rankPosition (৳$rankPrize)")
            }
            if (kills > 0L || killBonus > 0L) {
                add("${kills} Kill${if (kills != 1L) "s" else ""} (৳$killBonus)")
            }
        }.joinToString(" + ").ifBlank { "Match Reward" }
    }

    /**
     * Computes itemized Duo/Squad teammate rewards where a single team rank prize
     * is shared across teammates ONCE (never multiplied by team size), while each
     * teammate keeps their individual kill bonus (or optional admin override).
     */
    fun calculateTeamMemberResults(
        memberNames: List<String>,
        memberKills: List<Long>,
        memberRanks: List<Int>,
        perKill: Long,
        rankPrizeLookup: (Int) -> Long,
        rewardOverrides: List<Long?> = emptyList(),
        fallbackRank: Int = 0,
    ): List<SquadMemberResult> {
        if (memberNames.isEmpty()) return emptyList()
        val count = memberNames.size.coerceAtMost(4)
        val safePerKill = perKill.coerceAtLeast(0L)
        val sharedRank = memberRanks.take(count).filter { it > 0 }.minOrNull()
            ?: fallbackRank.coerceAtLeast(0)
        val totalTeamRankPrize = if (sharedRank > 0) rankPrizeLookup(sharedRank).coerceAtLeast(0L) else 0L
        val baseRankShare = totalTeamRankPrize / count
        val remainder = (totalTeamRankPrize % count).toInt()

        return (0 until count).map { idx ->
            val kills = memberKills.getOrElse(idx) { 0L }.coerceIn(0L, 100L)
            val rankShare = baseRankShare + if (idx < remainder) 1L else 0L
            val autoReward = (kills * safePerKill) + rankShare
            val finalReward = rewardOverrides.getOrNull(idx)?.coerceAtLeast(0L) ?: autoReward
            val displayRank = if (sharedRank > 0) sharedRank else memberRanks.getOrElse(idx) { 0 }.coerceIn(0, 5)
            SquadMemberResult(
                name = memberNames[idx].trim().take(36),
                kills = kills,
                rank = displayRank.coerceIn(0, 5),
                reward = finalReward.coerceAtLeast(0L),
            )
        }
    }

    fun filterJoinedRoster(participants: List<MatchParticipant>): List<MatchParticipant> =
        participants
            .filter { it.userId.isNotBlank() }
            .distinctBy { it.userId }

    fun filterEligibleJoinedParticipants(
        settlements: List<PlayerSettlementInput>,
        joinedUserIds: Set<String>,
        alreadySettledUserIds: Set<String> = emptySet(),
    ): List<PlayerSettlementInput> =
        settlements
            .filter { input ->
                input.userId.isNotBlank() &&
                    input.userId in joinedUserIds &&
                    input.userId !in alreadySettledUserIds
            }
            .distinctBy { it.userId }

    /**
     * Sorts ALL participants for public scoreboard display once results are published:
     * Ranked winners (1..5) first, then highest earnings, then highest kills, then slot order.
     * Ensures 0-kill / ৳0 players always remain visible after winners!
     */
    fun sortParticipantsForScoreboard(participants: List<MatchParticipant>): List<MatchParticipant> =
        participants.sortedWith(
            compareBy<MatchParticipant>(
                { if (it.paidRank in 1..5) it.paidRank else Int.MAX_VALUE },
                { -it.paidAmount },
                { -it.paidKills },
                { it.slotNumber },
            )
        )

    data class MatchResultRow(
        val key: String,
        val userId: String,
        val displayName: String,
        val rank: Int,
        val kills: Long,
        val reward: Long,
        val slotNumber: Long,
        val isTeamMember: Boolean = false,
    )

    /**
     * Expands joined participants (including Duo/Squad teammates) into sorted individual
     * leaderboard rows so every joined player's result (ranked, kill-only, and 0-kill) is shown.
     */
    fun buildLeaderboardRows(participants: List<MatchParticipant>): List<MatchResultRow> {
        val roster = filterJoinedRoster(participants)
        val rows = buildList {
            roster.forEach { p ->
                val cleanMembers = sanitizeMembers(p.memberResults)
                if (cleanMembers.isNotEmpty()) {
                    cleanMembers.forEachIndexed { idx, member ->
                        val effectiveRank = if (member.rank > 0) member.rank else p.paidRank
                        add(
                            MatchResultRow(
                                key = "${p.userId}_m_$idx",
                                userId = p.userId,
                                displayName = member.name,
                                rank = effectiveRank.coerceIn(0, 5),
                                kills = member.kills.coerceAtLeast(0L),
                                reward = member.reward.coerceAtLeast(0L),
                                slotNumber = p.slotNumber,
                                isTeamMember = cleanMembers.size > 1,
                            )
                        )
                    }
                } else {
                    val display = p.gamerTag.ifBlank {
                        p.teamNames.firstOrNull().orEmpty().ifBlank { "PLAYER" }
                    }
                    add(
                        MatchResultRow(
                            key = "${p.userId}_solo",
                            userId = p.userId,
                            displayName = display,
                            rank = p.paidRank.coerceIn(0, 5),
                            kills = p.paidKills.coerceAtLeast(0L),
                            reward = p.paidAmount.coerceAtLeast(0L),
                            slotNumber = p.slotNumber,
                            isTeamMember = false,
                        )
                    )
                }
            }
        }
        return rows.sortedWith(
            compareBy<MatchResultRow>(
                { if (it.rank in 1..5) it.rank else Int.MAX_VALUE },
                { -it.reward },
                { -it.kills },
                { it.slotNumber },
                { it.displayName.lowercase() },
            )
        )
    }
}
