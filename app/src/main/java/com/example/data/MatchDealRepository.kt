package com.example.data

import android.util.Log
import com.example.data.model.ChallengePrivateMessage
import com.example.data.model.MatchDeal
import com.example.data.model.MatchDealMessage
import com.example.data.model.MatchDealPricing
import com.example.data.model.MatchDealRoomCredentials
import com.example.data.model.MatchDealStatus
import com.example.data.model.MatchProof
import com.example.data.model.PublicUsernameEntry
import com.example.data.model.TxStatus
import com.example.data.model.TxType
import com.example.data.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.tasks.await

/**
 * Private 1v1 Challenge Deal & Pure Global Player Chat repository.
 * - Global chat contains ONLY TEXT messages + Challenge-by-Username triggers.
 * - Private deals follow:
 *   PENDING_INVITE (creator challenges opponent by Game ID Name)
 *   -> NEGOTIATING (opponent accepts -> both enter isolated Private 1v1 Room with private chat & terms)
 *   -> ADMIN_REVIEW (both confirm -> immediate atomic debit on both wallets + locked + Admin alert)
 *   -> SCHEDULED (Admin sets Room ID/Pass + auto tier prize)
 *   -> SETTLED / REFUNDED (Admin-only settlement or refund, cleaning up deal & subcollections).
 */
class MatchDealRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("অনুগ্রহ করে আগে গুগল দিয়ে সাইন ইন করুন।")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    /** Pure player-to-player global text chat stream (filters out any legacy non-TEXT docs). */
    fun observeMatchDealMessages(currentUserId: String): Flow<List<MatchDealMessage>> = callbackFlow {
        if (currentUserId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val listener = db.collection("matchDealMessages")
            .whereEqualTo("visibility", "PUBLIC")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .limitToLast(100)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(err)
                    return@addSnapshotListener
                }
                val items = snap?.documents.orEmpty()
                    .mapNotNull { it.toObject(MatchDealMessage::class.java) }
                    .filter { it.messageType == "TEXT" }
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    private fun observeDealsWhereField(field: String, uid: String): Flow<List<MatchDeal>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val listener = db.collection("matchDeals")
            .whereEqualTo(field, uid)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(err)
                    return@addSnapshotListener
                }
                val items = snap?.documents.orEmpty()
                    .mapNotNull { it.toObject(MatchDeal::class.java) }
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    /** Participant-only stream returning ONLY private 1v1 deals involving the signed-in player. */
    fun observeMyMatchDeals(currentUserId: String): Flow<List<MatchDeal>> =
        combine(
            observeDealsWhereField("creatorUid", currentUserId),
            observeDealsWhereField("opponentUid", currentUserId),
        ) { created, invited ->
            (created + invited)
                .distinctBy { it.id }
                .filter {
                    it.parsedStatus != MatchDealStatus.CANCELLED &&
                        it.parsedStatus != MatchDealStatus.SETTLED &&
                        it.parsedStatus != MatchDealStatus.REFUNDED
                }
                .sortedByDescending {
                    it.updatedAt?.toDate()?.time ?: it.createdAt?.toDate()?.time ?: 0L
                }
        }

    /** Admin-only stream returning ALL active private 1v1 deals for moderation, room pass & payout control. */
    fun observeAllMatchDealsForAdmin(): Flow<List<MatchDeal>> = callbackFlow {
        val listener = db.collection("matchDeals")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(err)
                    return@addSnapshotListener
                }
                val items = snap?.documents.orEmpty()
                    .mapNotNull { it.toObject(MatchDeal::class.java) }
                    .filter {
                        it.parsedStatus != MatchDealStatus.CANCELLED &&
                            it.parsedStatus != MatchDealStatus.SETTLED &&
                            it.parsedStatus != MatchDealStatus.REFUNDED
                    }
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    /** Participant-only private 1v1 mini-chat inside matchDeals/{dealId}/messages. */
    fun observePrivateDealMessages(dealId: String): Flow<List<ChallengePrivateMessage>> = callbackFlow {
        val cleanId = dealId.trim()
        if (cleanId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val listener = db.collection("matchDeals")
            .document(cleanId)
            .collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .limitToLast(100)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(err)
                    return@addSnapshotListener
                }
                val items = snap?.documents.orEmpty()
                    .mapNotNull { it.toObject(ChallengePrivateMessage::class.java) }
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    suspend fun sendPrivateDealMessage(
        dealId: String,
        playerTag: String,
        message: String,
        senderRole: String,
    ): Result<Unit> = try {
        val uid = requireUserId()
        val cleanId = dealId.trim()
        require(cleanId.isNotBlank()) { "রুম পাওয়া যায়নি।" }
        val cleanMsg = message.trim()
        require(cleanMsg.isNotEmpty()) { "মেসেজ লিখুন।" }
        require(cleanMsg.length <= 500) { "মেসেজ সর্বোচ্চ ৫০০ অক্ষর হতে পারে।" }
        val safeRole = if (senderRole in listOf("PLAYER", "OWNER", "MOD")) senderRole else "PLAYER"
        db.collection("matchDeals")
            .document(cleanId)
            .collection("messages")
            .document()
            .set(
                mapOf(
                    "userId" to uid,
                    "playerTag" to playerTag.trim().ifBlank { "PLAYER" }.take(40),
                    "senderRole" to safeRole,
                    "message" to cleanMsg,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            .await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "sendPrivateDealMessage failed", e)
        Result.failure(e)
    }

    /** Privacy-safe username lookup (UI reads ONLY gamerTag, never exposes userId). */
    suspend fun searchPublicUsernames(
        query: String,
        excludeUid: String,
    ): Result<List<PublicUsernameEntry>> = try {
        requireUserId()
        val cleanNorm = query.trim().lowercase(Locale.ROOT)
        val snap = if (cleanNorm.isEmpty()) {
            db.collection("playerUsernames")
                .limit(30)
                .get()
                .await()
        } else {
            db.collection("playerUsernames")
                .orderBy("normalizedTag")
                .startAt(cleanNorm)
                .endAt("$cleanNorm\uf8ff")
                .limit(20)
                .get()
                .await()
        }
        val items = snap.documents
            .mapNotNull { it.toObject(PublicUsernameEntry::class.java) }
            .filter { it.userId.isNotBlank() && it.userId != excludeUid && it.gamerTag.isNotBlank() }
        Result.success(items)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "searchPublicUsernames failed", e)
        Result.failure(e)
    }

    /** Private participant-only fetch of Room ID & Password from matchDeals/{dealId}/roomAccess/credentials. */
    suspend fun fetchDealRoomCredentials(dealId: String): Result<MatchDealRoomCredentials?> = try {
        val cleanId = dealId.trim()
        if (cleanId.isBlank()) return Result.success(null)
        val snap = db.collection("matchDeals")
            .document(cleanId)
            .collection("roomAccess")
            .document("credentials")
            .get()
            .await()
        if (!snap.exists()) return Result.success(null)
        Result.success(snap.toObject(MatchDealRoomCredentials::class.java))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.success(null)
    }

    suspend fun sendChatMessage(
        playerTag: String,
        message: String,
        senderRole: String,
    ): Result<Unit> = try {
        val uid = requireUserId()
        val cleanMsg = message.trim()
        require(cleanMsg.isNotEmpty()) { "মেসেজ লিখুন।" }
        require(cleanMsg.length <= 500) { "মেসেজ সর্বোচ্চ ৫০০ অক্ষর হতে পারে।" }
        val safeRole = if (senderRole in listOf("PLAYER", "OWNER", "MOD")) senderRole else "PLAYER"
        db.collection("matchDealMessages").document()
            .set(
                mapOf(
                    "userId" to uid,
                    "playerTag" to playerTag.trim().ifBlank { "PLAYER" }.take(40),
                    "senderRole" to safeRole,
                    "messageType" to "TEXT",
                    "message" to cleanMsg,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            .await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "sendChatMessage failed", e)
        Result.failure(e)
    }

    /**
     * Sends a PRIVATE 1v1 challenge directly to another player by their Game ID Name (gamerTag).
     * Creates a PENDING_INVITE deal visible ONLY to the two players + Admin and notifies the target player.
     */
    suspend fun sendUsernameChallenge(
        profile: UserProfile,
        targetGamerTag: String,
        gameCategory: String,
        modeLabel: String,
        mapName: String,
        entryFee: Long,
        rulesNote: String,
        scheduleLabel: String,
    ): Result<String> = try {
        val uid = requireUserId()
        check(uid == profile.userId)
        require(!profile.banned) { "আপনার অ্যাকাউন্ট স্থগিত থাকায় চ্যালেঞ্জ পাঠানো যাবে না।" }
        val cleanTargetInput = targetGamerTag.trim()
        require(cleanTargetInput.isNotEmpty()) { "প্রতিপক্ষের গেম আইডি নাম লিখুন।" }
        val targetNorm = cleanTargetInput.lowercase(Locale.ROOT).take(30)

        val exactSnap = db.collection("playerUsernames")
            .whereEqualTo("normalizedTag", targetNorm)
            .limit(5)
            .get()
            .await()
        val matched = exactSnap.documents
            .mapNotNull { it.toObject(PublicUsernameEntry::class.java) }
            .firstOrNull { it.userId != uid && it.userId.isNotBlank() }
            ?: run {
                val allOther = exactSnap.documents.mapNotNull { it.toObject(PublicUsernameEntry::class.java) }
                if (allOther.any { it.userId == uid }) {
                    throw IllegalArgumentException("নিজেকে চ্যালেঞ্জ পাঠানো যাবে না।")
                }
                throw IllegalArgumentException("\"$cleanTargetInput\" নামে কোনো প্লেয়ার পাওয়া যায়নি। সঠিক গেম আইডি নাম লিখুন।")
            }

        require(entryFee in 10L..50_000L) { "এন্ট্রি ফি সর্বনিম্ন ৳১০ থেকে সর্বোচ্চ ৳৫০,০০০ হতে হবে।" }
        val totalAvail = profile.balance + profile.winningBalance
        require(totalAvail >= entryFee) {
            "আপনার অ্যাকাউন্টে পর্যাপ্ত ব্যালেন্স নেই (প্রয়োজন ৳$entryFee, বর্তমান ব্যালেন্স ৳$totalAvail)। চ্যালেঞ্জ পাঠাতে আগে ওয়ালেটে ডিপোজিট করুন।"
        }
        val cleanCat = if (gameCategory == "EFOOTBALL") "EFOOTBALL" else "FREE_FIRE"
        val cleanMode = modeLabel.trim().ifBlank { if (cleanCat == "EFOOTBALL") "1v1 Match" else "1v1 CS" }.take(32)
        val cleanMap = mapName.trim().ifBlank { if (cleanCat == "EFOOTBALL") "eFootball Arena" else "Bermuda" }.take(40)
        val cleanRules = rulesNote.trim().take(240)
        val cleanSched = scheduleLabel.trim().ifBlank { "অ্যাডমিন সময় ফিক্স করবে" }.take(60)
        val safeCreatorTag = profile.gamerTag.trim().ifBlank { profile.displayName.trim() }.ifBlank { "PLAYER" }.take(40)
        val safeOpponentTag = matched.gamerTag.trim().ifBlank { cleanTargetInput }.take(40)

        val dealId = "md_${System.currentTimeMillis()}_${(100..999).random()}"
        val dealCode = "MD-${(1000..9999).random()}"

        val batch = db.batch()
        batch.set(
            db.collection("matchDeals").document(dealId),
            mapOf(
                "dealCode" to dealCode,
                "creatorUid" to uid,
                "creatorTag" to safeCreatorTag,
                "opponentUid" to matched.userId,
                "opponentTag" to safeOpponentTag,
                "targetOpponentTag" to safeOpponentTag,
                "gameCategory" to cleanCat,
                "modeLabel" to cleanMode,
                "mapName" to cleanMap,
                "entryFee" to entryFee,
                "totalPot" to entryFee * 2L,
                "adminWinningPrize" to 0L,
                "creatorPaidFromDeposit" to 0L,
                "creatorPaidFromWinning" to 0L,
                "opponentPaidFromDeposit" to 0L,
                "opponentPaidFromWinning" to 0L,
                "termsVersion" to 1L,
                "creatorApprovedVersion" to 0L,
                "opponentApprovedVersion" to 0L,
                "lastEditedByUid" to uid,
                "noRefundAccepted" to false,
                "rulesNote" to cleanRules,
                "scheduleLabel" to cleanSched,
                "roomId" to "",
                "roomPassword" to "",
                "winnerUid" to "",
                "winnerTag" to "",
                "status" to MatchDealStatus.PENDING_INVITE.name,
                "visibility" to "PRIVATE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        )
        batch.set(
            db.collection("notifications").document(),
            mapOf(
                "title" to "নতুন ১v১ চ্যালেঞ্জ ইনভাইট · #$dealCode".take(100),
                "message" to "$safeCreatorTag আপনাকে $cleanMode ($cleanMap · ৳$entryFee) প্রাইভেট ম্যাচে চ্যালেঞ্জ করেছে! অ্যাকসেপ্ট করে প্রাইভেট রুমে যান।".take(390),
                "type" to "CHALLENGE_INVITE",
                "matchCode" to dealId,
                "visibility" to "TARGETED",
                "targetUserIds" to listOf(matched.userId),
                "createdAt" to FieldValue.serverTimestamp(),
            ),
        )
        batch.commit().await()
        Result.success(dealId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "sendUsernameChallenge failed", e)
        Result.failure(e)
    }

    /**
     * Opponent accepts PENDING_INVITE -> opens isolated Private 1v1 Room (NEGOTIATING).
     * Or opponent declines / creator withdraws PENDING_INVITE before acceptance -> CANCELLED.
     * Once accepted into NEGOTIATING or locked in ADMIN_REVIEW, players CANNOT cancel or delete.
     */
    suspend fun respondToChallengeInvite(
        profile: UserProfile,
        dealId: String,
        accept: Boolean,
    ): Result<Boolean> = try {
        val uid = requireUserId()
        check(uid == profile.userId)
        if (accept) {
            require(!profile.banned) { "আপনার অ্যাকাউন্ট স্থগিত থাকায় চ্যালেঞ্জ গ্রহণ করা যাবে না।" }
        }
        val safeTag = profile.gamerTag.trim().ifBlank { profile.displayName.trim() }.ifBlank { "PLAYER" }.take(40)
        val dealRef = db.collection("matchDeals").document(dealId)

        val accepted = db.runTransaction { tx ->
            val snap = tx.get(dealRef)
            if (!snap.exists()) throw IllegalStateException("চ্যালেঞ্জটি পাওয়া যায়নি।")
            val status = snap.getString("status").orEmpty()
            if (status != MatchDealStatus.PENDING_INVITE.name) {
                throw IllegalStateException("এই ইনভাইটটি আগেই গ্রহণ বা বাতিল করা হয়েছে।")
            }
            val creatorUid = snap.getString("creatorUid").orEmpty()
            val opponentUid = snap.getString("opponentUid").orEmpty()
            if (accept) {
                if (uid != opponentUid) {
                    throw IllegalStateException("শুধুমাত্র চ্যালেঞ্জপ্রাপ্ত প্লেয়ার এই ইনভাইট গ্রহণ করতে পারবে।")
                }
                val fee = snap.getLong("entryFee") ?: 0L
                val code = snap.getString("dealCode").orEmpty()
                val modeLabel = snap.getString("modeLabel").orEmpty()
                val creatorTag = snap.getString("creatorTag").orEmpty().ifBlank { "PLAYER" }

                val cUserRef = userDoc(creatorUid)
                val oUserRef = userDoc(opponentUid)
                val cSnap = tx.get(cUserRef)
                val oSnap = tx.get(oUserRef)

                val cDepBal = cSnap.getLong("balance") ?: 0L
                val cWinBal = cSnap.getLong("winningBalance") ?: 0L
                if (cDepBal + cWinBal < fee) {
                    throw IllegalStateException("$creatorTag-এর ওয়ালেটে পর্যাপ্ত ব্যালেন্স নেই (প্রয়োজন ৳$fee)।")
                }
                val oDepBal = oSnap.getLong("balance") ?: 0L
                val oWinBal = oSnap.getLong("winningBalance") ?: 0L
                if (oDepBal + oWinBal < fee) {
                    throw IllegalStateException("আপনার অ্যাকাউন্টে পর্যাপ্ত ব্যালেন্স নেই (প্রয়োজন ৳$fee)। ডিপোজিট করে জয়েন করুন।")
                }

                val cFromDep = minOf(cDepBal, fee)
                val cFromWin = fee - cFromDep
                val oFromDep = minOf(oDepBal, fee)
                val oFromWin = fee - oFromDep

                val pricing = MatchDealPricing.calculate(fee)

                tx.update(
                    dealRef,
                    mapOf(
                        "opponentTag" to safeTag,
                        "creatorApprovedVersion" to 1L,
                        "opponentApprovedVersion" to 1L,
                        "noRefundAccepted" to true,
                        "creatorPaidFromDeposit" to cFromDep,
                        "creatorPaidFromWinning" to cFromWin,
                        "opponentPaidFromDeposit" to oFromDep,
                        "opponentPaidFromWinning" to oFromWin,
                        "status" to MatchDealStatus.ADMIN_REVIEW.name,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.update(
                    cUserRef,
                    mapOf(
                        "balance" to (cDepBal - cFromDep),
                        "winningBalance" to (cWinBal - cFromWin),
                        "lastTrxRef" to dealId,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.update(
                    oUserRef,
                    mapOf(
                        "balance" to (oDepBal - oFromDep),
                        "winningBalance" to (oWinBal - oFromWin),
                        "lastTrxRef" to dealId,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.set(
                    db.collection("walletRequests").document(),
                    mapOf(
                        "userId" to creatorUid,
                        "playerTag" to creatorTag.take(40),
                        "txType" to TxType.ENTRY_FEE.name,
                        "amount" to fee,
                        "provider" to "Match Deal",
                        "reference" to dealId,
                        "accountNumber" to code,
                        "note" to "Deal #$code ($modeLabel) Instant 1v1 vs $safeTag",
                        "status" to TxStatus.COMPLETED.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.set(
                    db.collection("walletRequests").document(),
                    mapOf(
                        "userId" to opponentUid,
                        "playerTag" to safeTag.take(40),
                        "txType" to TxType.ENTRY_FEE.name,
                        "amount" to fee,
                        "provider" to "Match Deal",
                        "reference" to dealId,
                        "accountNumber" to code,
                        "note" to "Deal #$code ($modeLabel) Instant 1v1 vs $creatorTag",
                        "status" to TxStatus.COMPLETED.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.set(
                    db.collection("notifications").document(),
                    mapOf(
                        "title" to "নতুন ১v১ ম্যাচ ডিল রুম রেডি করুন · #$code",
                        "message" to "$creatorTag vs $safeTag · ৳$fee ($modeLabel) · উইনিং ৳${pricing.winnerPrize} (${pricing.adminPercent}% অ্যাডমিন ফি)। রুম আইডি/পাসওয়ার্ড দিন।",
                        "type" to "DEAL_APPROVAL_REQUEST",
                        "matchCode" to dealId,
                        "visibility" to "TARGETED",
                        "targetUserIds" to emptyList<String>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.set(
                    db.collection("notifications").document(),
                    mapOf(
                        "title" to "চ্যালেঞ্জ গৃহীত ও ম্যাচ নিশ্চিত! · #$code",
                        "message" to "$safeTag আপনার চ্যালেঞ্জ গ্রহণ করেছে! দুজনের অ্যাকাউন্ট থেকে ৳$fee কাটা হয়েছে। অ্যাডমিন রুম আইডি ও পাসওয়ার্ড দিচ্ছেন।",
                        "type" to "CHALLENGE_ACCEPTED",
                        "matchCode" to dealId,
                        "visibility" to "TARGETED",
                        "targetUserIds" to listOf(creatorUid),
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
                true
            } else {
                if (uid != opponentUid && uid != creatorUid) {
                    throw IllegalStateException("আপনার এই ইনভাইটটি বাতিল করার অনুমতি নেই।")
                }
                tx.update(
                    dealRef,
                    mapOf(
                        "status" to MatchDealStatus.CANCELLED.name,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                false
            }
        }.await()
        Result.success(accepted)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "respondToChallengeInvite failed", e)
        Result.failure(e)
    }

    /** Either player proposes customized match terms; bumps termsVersion & resets both approvals. */
    suspend fun updateDealTerms(
        dealId: String,
        gameCategory: String,
        modeLabel: String,
        mapName: String,
        entryFee: Long,
        rulesNote: String,
        scheduleLabel: String,
    ): Result<Unit> = try {
        val uid = requireUserId()
        require(entryFee in 10L..50_000L) { "এন্ট্রি ফি ৳১০–৳৫০,০০০ এর মধ্যে হতে হবে।" }
        val cleanCat = if (gameCategory == "EFOOTBALL") "EFOOTBALL" else "FREE_FIRE"
        val cleanMode = modeLabel.trim().ifBlank { "1v1 CS" }.take(32)
        val cleanMap = mapName.trim().ifBlank { "Bermuda" }.take(40)
        val cleanRules = rulesNote.trim().take(240)
        val cleanSched = scheduleLabel.trim().ifBlank { "অ্যাডমিন সময় ফিক্স করবে" }.take(60)
        val dealRef = db.collection("matchDeals").document(dealId)

        db.runTransaction { tx ->
            val snap = tx.get(dealRef)
            if (!snap.exists()) throw IllegalStateException("ডিলটি পাওয়া যায়নি।")
            if (snap.getString("status") != MatchDealStatus.NEGOTIATING.name) {
                throw IllegalStateException("এই ডিলটি এখন আর কাস্টমাইজ করা যাবে না।")
            }
            val creatorUid = snap.getString("creatorUid").orEmpty()
            val opponentUid = snap.getString("opponentUid").orEmpty()
            if (uid != creatorUid && uid != opponentUid) {
                throw IllegalStateException("শুধু এই ডিলের দুই প্লেয়ার কাস্টমাইজ করতে পারবে।")
            }
            val nextVersion = (snap.getLong("termsVersion") ?: 1L) + 1L
            tx.update(
                dealRef,
                mapOf(
                    "gameCategory" to cleanCat,
                    "modeLabel" to cleanMode,
                    "mapName" to cleanMap,
                    "entryFee" to entryFee,
                    "totalPot" to entryFee * 2L,
                    "rulesNote" to cleanRules,
                    "scheduleLabel" to cleanSched,
                    "termsVersion" to nextVersion,
                    "creatorApprovedVersion" to 0L,
                    "opponentApprovedVersion" to 0L,
                    "lastEditedByUid" to uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }.await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "updateDealTerms failed", e)
        Result.failure(e)
    }

    /**
     * Approves the current termsVersion.
     * - First approver: saves approval flag (zero money deducted yet).
     * - Second approver: atomically verifies both wallets, deducts entry fees from BOTH players,
     *   auto-joins both into ADMIN_REVIEW, writes both ENTRY_FEE ledger entries, and sends an
     *   instant DEAL_APPROVAL_REQUEST notification to Admin!
     */
    suspend fun approveDealTerms(
        dealId: String,
    ): Result<Boolean> = try {
        val uid = requireUserId()
        val dealRef = db.collection("matchDeals").document(dealId)

        val finalized = db.runTransaction { tx ->
            val dealSnap = tx.get(dealRef)
            if (!dealSnap.exists()) throw IllegalStateException("ডিলটি পাওয়া যায়নি।")
            val status = dealSnap.getString("status").orEmpty()
            if (status != MatchDealStatus.NEGOTIATING.name) {
                throw IllegalStateException("ডিলটি এখন অ্যাপ্রুভাল ধাপে নেই।")
            }
            val creatorUid = dealSnap.getString("creatorUid").orEmpty()
            val opponentUid = dealSnap.getString("opponentUid").orEmpty()
            val creatorTag = dealSnap.getString("creatorTag").orEmpty().ifBlank { "PLAYER" }
            val opponentTag = dealSnap.getString("opponentTag").orEmpty().ifBlank { "PLAYER" }
            if (uid != creatorUid && uid != opponentUid) {
                throw IllegalStateException("আপনি এই ডিলের অংশ নন।")
            }
            val tv = dealSnap.getLong("termsVersion") ?: 1L
            val cApp = dealSnap.getLong("creatorApprovedVersion") ?: 0L
            val oApp = dealSnap.getLong("opponentApprovedVersion") ?: 0L
            val fee = dealSnap.getLong("entryFee") ?: 0L
            val code = dealSnap.getString("dealCode").orEmpty()
            val modeLabel = dealSnap.getString("modeLabel").orEmpty()

            val isCreator = uid == creatorUid
            val otherAlreadyApproved = if (isCreator) oApp == tv else cApp == tv

            if (!otherAlreadyApproved) {
                // First player approval — no money deducted yet
                val field = if (isCreator) "creatorApprovedVersion" else "opponentApprovedVersion"
                tx.update(
                    dealRef,
                    mapOf(
                        field to tv,
                        "noRefundAccepted" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                false
            } else {
                // Second player approval — read BOTH wallets & deduct entry fees atomically
                val cUserRef = userDoc(creatorUid)
                val oUserRef = userDoc(opponentUid)
                val cSnap = tx.get(cUserRef)
                val oSnap = tx.get(oUserRef)

                val cDepBal = cSnap.getLong("balance") ?: 0L
                val cWinBal = cSnap.getLong("winningBalance") ?: 0L
                if (cDepBal + cWinBal < fee) {
                    throw IllegalStateException("$creatorTag-এর ওয়ালেটে পর্যাপ্ত ব্যালেন্স নেই (প্রয়োজন ৳$fee)।")
                }
                val oDepBal = oSnap.getLong("balance") ?: 0L
                val oWinBal = oSnap.getLong("winningBalance") ?: 0L
                if (oDepBal + oWinBal < fee) {
                    throw IllegalStateException("$opponentTag-এর ওয়ালেটে পর্যাপ্ত ব্যালেন্স নেই (প্রয়োজন ৳$fee)।")
                }

                val cFromDep = minOf(cDepBal, fee)
                val cFromWin = fee - cFromDep
                val oFromDep = minOf(oDepBal, fee)
                val oFromWin = fee - oFromDep

                val pricing = MatchDealPricing.calculate(fee)

                // Write phase
                tx.update(
                    dealRef,
                    mapOf(
                        "creatorApprovedVersion" to tv,
                        "opponentApprovedVersion" to tv,
                        "noRefundAccepted" to true,
                        "creatorPaidFromDeposit" to cFromDep,
                        "creatorPaidFromWinning" to cFromWin,
                        "opponentPaidFromDeposit" to oFromDep,
                        "opponentPaidFromWinning" to oFromWin,
                        "status" to MatchDealStatus.ADMIN_REVIEW.name,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.update(
                    cUserRef,
                    mapOf(
                        "balance" to (cDepBal - cFromDep),
                        "winningBalance" to (cWinBal - cFromWin),
                        "lastTrxRef" to dealId,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.update(
                    oUserRef,
                    mapOf(
                        "balance" to (oDepBal - oFromDep),
                        "winningBalance" to (oWinBal - oFromWin),
                        "lastTrxRef" to dealId,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.set(
                    db.collection("walletRequests").document(),
                    mapOf(
                        "userId" to creatorUid,
                        "playerTag" to creatorTag.take(40),
                        "txType" to TxType.ENTRY_FEE.name,
                        "amount" to fee,
                        "provider" to "Match Deal",
                        "reference" to dealId,
                        "accountNumber" to code,
                        "note" to "Deal #$code ($modeLabel) Auto-Join vs $opponentTag",
                        "status" to TxStatus.COMPLETED.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.set(
                    db.collection("walletRequests").document(),
                    mapOf(
                        "userId" to opponentUid,
                        "playerTag" to opponentTag.take(40),
                        "txType" to TxType.ENTRY_FEE.name,
                        "amount" to fee,
                        "provider" to "Match Deal",
                        "reference" to dealId,
                        "accountNumber" to code,
                        "note" to "Deal #$code ($modeLabel) Auto-Join vs $creatorTag",
                        "status" to TxStatus.COMPLETED.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                // Notify Admin immediately for room password & approval
                tx.set(
                    db.collection("notifications").document(),
                    mapOf(
                        "title" to "নতুন ম্যাচ ডিল অ্যাপ্রুভাল · #$code",
                        "message" to "$creatorTag vs $opponentTag · ৳$fee ($modeLabel) · উইনিং ৳${pricing.winnerPrize} (${pricing.adminPercent}% অ্যাডমিন ফি)। রুম আইডি/পাসওয়ার্ড দিন।",
                        "type" to "DEAL_APPROVAL_REQUEST",
                        "matchCode" to dealId,
                        "visibility" to "TARGETED",
                        "targetUserIds" to emptyList<String>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
                true
            }
        }.await()

        Result.success(finalized)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "approveDealTerms failed", e)
        Result.failure(e)
    }

    /** Only Admin or pre-acceptance cleanup; players cannot cancel or delete after entering Private Room. */

    /** Admin approves deal, auto-applies tier commission prize if blank, delivers Room ID/Pass + no-refund notice. */
    suspend fun adminApproveAndFixDeal(
        deal: MatchDeal,
        winningPrize: Long,
        roomId: String,
        roomPassword: String,
        scheduleLabel: String,
    ): Result<Unit> = try {
        requireUserId()
        val autoPrize = if (winningPrize > 0L) winningPrize else deal.pricing.winnerPrize
        require(autoPrize in 1L..200_000L) { "সঠিক উইনিং প্রাইজ নির্ধারণ করুন।" }
        val cleanRoomId = roomId.trim().take(40)
        require(cleanRoomId.isNotEmpty()) { "রুম আইডি দিন।" }
        val cleanPass = roomPassword.trim().take(40)
        val cleanSched = scheduleLabel.trim().ifBlank { deal.scheduleLabel }.ifBlank { "শীঘ্রই শুরু হবে" }.take(60)

        val dealRef = db.collection("matchDeals").document(deal.id)
        val credRef = dealRef.collection("roomAccess").document("credentials")
        val batch = db.batch()
        // Keep roomId & roomPassword strictly EMPTY on the public parent doc!
        batch.update(
            dealRef,
            mapOf(
                "adminWinningPrize" to autoPrize,
                "roomId" to "",
                "roomPassword" to "",
                "scheduleLabel" to cleanSched,
                "status" to MatchDealStatus.SCHEDULED.name,
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        )
        // Store live credentials strictly in the private subcollection readable ONLY by joined players & Admin
        batch.set(
            credRef,
            mapOf(
                "roomId" to cleanRoomId,
                "roomPassword" to cleanPass,
                "scheduleLabel" to cleanSched,
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        )
        val targets = listOf(deal.creatorUid, deal.opponentUid).filter { it.isNotBlank() }.distinct()
        if (targets.isNotEmpty()) {
            batch.set(
                db.collection("notifications").document(),
                mapOf(
                    "title" to "ম্যাচ ডিল রুম রেডি · #${deal.dealCode}",
                    "message" to "Room ID: $cleanRoomId · Pass: ${cleanPass.ifBlank { "None" }} · প্রাইজ ৳$autoPrize · সময়: $cleanSched। ⚠️ না খেললে কোনো টাকা রিফান্ড হবে না।",
                    "type" to "ROOM_ALERT",
                    "matchCode" to deal.dealCode.take(32),
                    "visibility" to "TARGETED",
                    "targetUserIds" to targets,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
        }
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "adminApproveAndFixDeal failed", e)
        Result.failure(e)
    }

    /**
     * Admin awards winner (uses editable winningPrizeOverride OR saved adminWinningPrize OR auto tier prize),
     * saves wallet/stats/leaderboard/recentWins/ledger/notification atomically, and DELETES the finished deal
     * from the Deal Board so lists stay clean and fast!
     */
    suspend fun adminSettleMatchDeal(
        deal: MatchDeal,
        winnerUid: String,
        winnerTag: String,
        winningPrizeOverride: Long? = null,
    ): Result<Long> = try {
        requireUserId()
        require(winnerUid.isNotBlank()) { "বিজয়ী প্লেয়ার নির্বাচন করুন।" }
        val dealRef = db.collection("matchDeals").document(deal.id)
        val winnerRef = userDoc(winnerUid)
        val lbRef = db.collection("leaderboard").document(winnerUid)
        val recentWinRef = db.collection("recentWins").document()
        val ledgerRef = db.collection("walletRequests").document()
        val notifRef = db.collection("notifications").document()

        val msgRefs = dealRef.collection("messages").limit(200).get().await().documents.map { it.reference }

        val paidPrize = db.runTransaction { tx ->
            val dealSnap = tx.get(dealRef)
            val winnerSnap = tx.get(winnerRef)
            val lbSnap = tx.get(lbRef)
            if (!dealSnap.exists()) throw IllegalStateException("ডিলটি আগেই নিষ্পত্তি ও মুছে ফেলা হয়েছে।")
            val currentStatus = dealSnap.getString("status").orEmpty()
            if (currentStatus !in listOf(MatchDealStatus.SCHEDULED.name, MatchDealStatus.ADMIN_REVIEW.name)) {
                throw IllegalStateException("পেআউট দিতে ডিলটি কনফার্ম অবস্থায় থাকতে হবে।")
            }
            val entryFee = dealSnap.getLong("entryFee") ?: deal.entryFee
            val savedPrize = dealSnap.getLong("adminWinningPrize") ?: 0L
            val autoTierPrize = MatchDealPricing.calculate(entryFee).winnerPrize
            val prize = when {
                winningPrizeOverride != null && winningPrizeOverride > 0L -> winningPrizeOverride
                savedPrize > 0L -> savedPrize
                else -> autoTierPrize
            }
            if (prize <= 0L) throw IllegalStateException("সঠিক উইনিং পরিমাণ লিখুন।")
            val code = dealSnap.getString("dealCode").orEmpty().ifBlank { deal.dealCode }
            val modeLabel = dealSnap.getString("modeLabel").orEmpty().ifBlank { deal.modeLabel }
            val cleanWinnerTag = winnerTag.ifBlank { winnerSnap.getString("gamerTag").orEmpty() }.ifBlank { "WINNER" }.take(40)

            val curWinBal = winnerSnap.getLong("winningBalance") ?: 0L
            val curWon = winnerSnap.getLong("matchesWon") ?: 0L
            val curEarn = winnerSnap.getLong("totalEarnings") ?: 0L
            val curPlayed = winnerSnap.getLong("matchesPlayed") ?: 0L

            // Save all financial & history records first, then atomically delete the deal doc & subcollections
            tx.update(
                winnerRef,
                mapOf(
                    "winningBalance" to curWinBal + prize,
                    "matchesWon" to curWon + 1L,
                    "matchesPlayed" to curPlayed + 1L,
                    "totalEarnings" to curEarn + prize,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            if (lbSnap.exists()) {
                tx.update(
                    lbRef,
                    mapOf(
                        "gamerTag" to cleanWinnerTag.take(30),
                        "monthlyMatches" to (lbSnap.getLong("monthlyMatches") ?: 0L) + 1L,
                        "monthlyEarnings" to (lbSnap.getLong("monthlyEarnings") ?: 0L) + prize,
                        "lifetimeMatches" to (lbSnap.getLong("lifetimeMatches") ?: 0L) + 1L,
                        "lifetimeEarnings" to (lbSnap.getLong("lifetimeEarnings") ?: 0L) + prize,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            } else {
                tx.set(
                    lbRef,
                    mapOf(
                        "userId" to winnerUid,
                        "gamerTag" to cleanWinnerTag.take(30),
                        "monthlyMatches" to 1L,
                        "monthlyEarnings" to prize,
                        "lifetimeMatches" to 1L,
                        "lifetimeEarnings" to prize,
                        "visibility" to "PUBLIC",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            tx.set(
                recentWinRef,
                mapOf(
                    "userId" to winnerUid,
                    "gamerTag" to cleanWinnerTag,
                    "amount" to prize,
                    "modeLabel" to "Deal $modeLabel".take(40),
                    "matchCode" to code.take(32),
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            tx.set(
                ledgerRef,
                mapOf(
                    "userId" to winnerUid,
                    "playerTag" to cleanWinnerTag,
                    "txType" to TxType.WINNING.name,
                    "amount" to prize,
                    "provider" to "Match Deal",
                    "reference" to deal.id,
                    "accountNumber" to code,
                    "note" to "Match Deal #$code Winner Prize",
                    "status" to TxStatus.COMPLETED.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            tx.set(
                notifRef,
                mapOf(
                    "title" to "অভিনন্দন! ম্যাচ ডিল বিজয়ী · +৳$prize",
                    "message" to "ডিল #$code ($modeLabel) জয়ের জন্য ৳$prize আপনার উইনিং ব্যালেন্সে যোগ করা হয়েছে।",
                    "type" to "WINNING_REWARD",
                    "matchCode" to code,
                    "visibility" to "TARGETED",
                    "targetUserIds" to listOf(winnerUid),
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            msgRefs.forEach { tx.delete(it) }
            tx.delete(dealRef.collection("roomAccess").document("credentials"))
            tx.delete(dealRef)
            prize
        }.await()

        Result.success(paidPrize)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "adminSettleMatchDeal failed", e)
        Result.failure(e)
    }

    /** Admin refunds held escrow (only if pre-match dispute/cancellation by Admin) and removes the deal. */
    suspend fun adminRefundMatchDeal(
        deal: MatchDeal,
        reason: String,
    ): Result<Unit> = try {
        requireUserId()
        val dealRef = db.collection("matchDeals").document(deal.id)
        val creatorRef = userDoc(deal.creatorUid)
        val hasOpponent = deal.opponentUid.isNotBlank()
        val opponentRef = if (hasOpponent) userDoc(deal.opponentUid) else null
        val cleanReason = reason.trim().ifBlank { "অ্যাডমিন কর্তৃক রিফান্ড" }.take(120)

        val msgRefs = dealRef.collection("messages").limit(200).get().await().documents.map { it.reference }

        db.runTransaction { tx ->
            val dealSnap = tx.get(dealRef)
            val creatorSnap = tx.get(creatorRef)
            val opponentSnap = if (opponentRef != null) tx.get(opponentRef) else null
            if (!dealSnap.exists()) throw IllegalStateException("ডিলটি পাওয়া যায়নি।")
            val code = dealSnap.getString("dealCode").orEmpty().ifBlank { deal.dealCode }
            val cDep = dealSnap.getLong("creatorPaidFromDeposit") ?: 0L
            val cWin = dealSnap.getLong("creatorPaidFromWinning") ?: 0L
            val oDep = dealSnap.getLong("opponentPaidFromDeposit") ?: 0L
            val oWin = dealSnap.getLong("opponentPaidFromWinning") ?: 0L

            if ((cDep + cWin) > 0L) {
                tx.update(
                    creatorRef,
                    mapOf(
                        "balance" to (creatorSnap.getLong("balance") ?: 0L) + cDep,
                        "winningBalance" to (creatorSnap.getLong("winningBalance") ?: 0L) + cWin,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.set(
                    db.collection("walletRequests").document(),
                    mapOf(
                        "userId" to deal.creatorUid,
                        "playerTag" to deal.creatorTag.ifBlank { "PLAYER" }.take(40),
                        "txType" to TxType.REFUND.name,
                        "amount" to (cDep + cWin),
                        "provider" to "Match Deal",
                        "reference" to deal.id,
                        "accountNumber" to code,
                        "note" to "Deal #$code Refund: $cleanReason".take(150),
                        "status" to TxStatus.COMPLETED.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            val notifTargets = mutableListOf(deal.creatorUid)
            if (opponentRef != null && opponentSnap != null && opponentSnap.exists()) {
                notifTargets.add(deal.opponentUid)
                if ((oDep + oWin) > 0L) {
                    tx.update(
                        opponentRef,
                        mapOf(
                            "balance" to (opponentSnap.getLong("balance") ?: 0L) + oDep,
                            "winningBalance" to (opponentSnap.getLong("winningBalance") ?: 0L) + oWin,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    tx.set(
                        db.collection("walletRequests").document(),
                        mapOf(
                            "userId" to deal.opponentUid,
                            "playerTag" to deal.opponentTag.ifBlank { "PLAYER" }.take(40),
                            "txType" to TxType.REFUND.name,
                            "amount" to (oDep + oWin),
                            "provider" to "Match Deal",
                            "reference" to deal.id,
                            "accountNumber" to code,
                            "note" to "Deal #$code Refund: $cleanReason".take(150),
                            "status" to TxStatus.COMPLETED.name,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            }
            tx.set(
                db.collection("notifications").document(),
                mapOf(
                    "title" to "ম্যাচ ডিল বাতিল · #$code",
                    "message" to "ডিল #$code বাতিল হয়েছে ($cleanReason)। হোল্ড থাকা এন্ট্রি ফি ওয়ালেটে ফেরত দেওয়া হয়েছে।".take(390),
                    "type" to "REFUND",
                    "matchCode" to code,
                    "visibility" to "TARGETED",
                    "targetUserIds" to notifTargets.distinct(),
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            msgRefs.forEach { tx.delete(it) }
            tx.delete(dealRef.collection("roomAccess").document("credentials"))
            tx.delete(dealRef)
        }.await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "adminRefundMatchDeal failed", e)
        Result.failure(e)
    }

    /** Atomically approves a screenshot proof AND credits winner reward with double-payout lock. */
    suspend fun adminApproveMatchProofAndReward(
        proof: MatchProof,
        rewardAmount: Long,
        rewardNote: String,
    ): Result<Unit> = try {
        val adminUid = requireUserId()
        require(rewardAmount in 1L..200_000L) { "সঠিক পুরস্কারের পরিমাণ লিখুন (৳১–৳২,০০,০০০)।" }
        val cleanNote = rewardNote.trim().ifBlank { "স্ক্রিনশট ভেরিফাইড উইনার পুরস্কার" }.take(150)

        val proofRef = db.collection("tournaments").document(proof.matchId)
            .collection("matchProofs").document(proof.id)
        val winnerRef = userDoc(proof.userId)
        val lbRef = db.collection("leaderboard").document(proof.userId)
        val recentWinRef = db.collection("recentWins").document()
        val ledgerRef = db.collection("walletRequests").document()
        val notifRef = db.collection("notifications").document()

        db.runTransaction { tx ->
            val proofSnap = tx.get(proofRef)
            val winnerSnap = tx.get(winnerRef)
            val lbSnap = tx.get(lbRef)
            if (!proofSnap.exists()) throw IllegalStateException("স্ক্রিনশটটি পাওয়া যায়নি।")
            if (proofSnap.getBoolean("rewardPaid") == true) {
                throw IllegalStateException("এই স্ক্রিনশটে ইতিমধ্যে উইনিং পেমেন্ট দেওয়া হয়ে গেছে।")
            }
            val safeTag = proof.gamerTag.ifBlank { winnerSnap.getString("gamerTag").orEmpty() }.ifBlank { "WINNER" }.take(40)
            val curWinBal = winnerSnap.getLong("winningBalance") ?: 0L
            val curWon = winnerSnap.getLong("matchesWon") ?: 0L
            val curEarn = winnerSnap.getLong("totalEarnings") ?: 0L

            tx.update(
                proofRef,
                mapOf(
                    "status" to "APPROVED",
                    "rewardPaid" to true,
                    "rewardAmount" to rewardAmount,
                    "rewardNote" to cleanNote,
                    "rewardedBy" to adminUid,
                    "rewardedAt" to FieldValue.serverTimestamp(),
                ),
            )
            tx.update(
                winnerRef,
                mapOf(
                    "winningBalance" to curWinBal + rewardAmount,
                    "matchesWon" to curWon + 1L,
                    "totalEarnings" to curEarn + rewardAmount,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            if (lbSnap.exists()) {
                tx.update(
                    lbRef,
                    mapOf(
                        "gamerTag" to safeTag.take(30),
                        "monthlyEarnings" to (lbSnap.getLong("monthlyEarnings") ?: 0L) + rewardAmount,
                        "lifetimeEarnings" to (lbSnap.getLong("lifetimeEarnings") ?: 0L) + rewardAmount,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            } else {
                tx.set(
                    lbRef,
                    mapOf(
                        "userId" to proof.userId,
                        "gamerTag" to safeTag.take(30),
                        "monthlyMatches" to 1L,
                        "monthlyEarnings" to rewardAmount,
                        "lifetimeMatches" to 1L,
                        "lifetimeEarnings" to rewardAmount,
                        "visibility" to "PUBLIC",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            tx.set(
                recentWinRef,
                mapOf(
                    "userId" to proof.userId,
                    "gamerTag" to safeTag,
                    "amount" to rewardAmount,
                    "modeLabel" to proof.matchTitle.ifBlank { "Match" }.take(40),
                    "matchCode" to proof.matchId.take(32),
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            tx.set(
                ledgerRef,
                mapOf(
                    "userId" to proof.userId,
                    "playerTag" to safeTag,
                    "txType" to TxType.WINNING.name,
                    "amount" to rewardAmount,
                    "provider" to "Screenshot Proof",
                    "reference" to proof.id,
                    "accountNumber" to proof.matchTitle.take(24),
                    "note" to cleanNote,
                    "status" to TxStatus.COMPLETED.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            tx.set(
                notifRef,
                mapOf(
                    "title" to "অভিনন্দন! উইনিং পুরস্কার · +৳$rewardAmount",
                    "message" to "আপনার \"${proof.matchTitle}\" স্ক্রিনশট অ্যাপ্রুভ হয়েছে ও ৳$rewardAmount উইনিং ব্যালেন্সে যোগ করা হয়েছে।",
                    "type" to "WINNING_REWARD",
                    "matchCode" to proof.matchId.take(32),
                    "visibility" to "TARGETED",
                    "targetUserIds" to listOf(proof.userId),
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
        }.await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "adminApproveMatchProofAndReward failed", e)
        Result.failure(e)
    }

    companion object {
        private const val TAG = "MatchDealRepo"
    }
}
