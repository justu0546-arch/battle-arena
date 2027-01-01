package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val ADMIN_EMAIL = "rifaddahned@gmail.com"

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "Player",
    val gamerTag: String = "PLAYER",
    val playerUid: String = "#00000",
    val phone: String = "",
    val freeFireUid: String = "",
    val referralCode: String = "BA00000",
    val balance: Long = 0L,
    val winningBalance: Long = 0L,
    val matchesPlayed: Long = 0L,
    val matchesWon: Long = 0L,
    val totalEarnings: Long = 0L,
    val notifyShop: Boolean = false,
    val notificationsEnabled: Boolean = false,
    val banned: Boolean = false,
    val banReason: String = "",
    val lastTrxRef: String = "",
    val deviceKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val winRatePercent: Int
        get() = if (matchesPlayed <= 0L) 0 else ((matchesWon * 100L) / matchesPlayed).toInt().coerceIn(0, 100)
}

enum class TxType(val label: String) {
    DEPOSIT("ডিপোজিট"),
    WITHDRAWAL("উইথড্র"),
    ENTRY_FEE("এন্ট্রি ফি"),
    WINNING("উইনিং"),
    REFERRAL("রেফারেল"),
    TRANSFER("ট্রান্সফার"),
    REFUND("রিফান্ড"),
    ;

    companion object {
        fun fromRaw(raw: String): TxType = entries.firstOrNull { it.name == raw } ?: DEPOSIT
    }
}

enum class TxStatus(val label: String) {
    PENDING("অপেক্ষমাণ"),
    COMPLETED("অনুমোদিত"),
    REJECTED("বাতিল"),
    ;

    companion object {
        fun fromRaw(raw: String): TxStatus = entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class WalletRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerTag: String = "",
    val txType: String = TxType.DEPOSIT.name,
    val amount: Long = 0L,
    val provider: String = "Arena",
    val reference: String = "",
    val accountNumber: String = "",
    val note: String = "",
    val status: String = TxStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedType: TxType get() = TxType.fromRaw(txType)
    val parsedStatus: TxStatus get() = TxStatus.fromRaw(status)
}

enum class TournamentStatus(val label: String) {
    OPEN("OPEN"),
    PLAYING("PLAYING"),
    COMPLETED("COMPLETED"),
    ;

    companion object {
        fun fromRaw(raw: String): TournamentStatus = entries.firstOrNull { it.name == raw } ?: OPEN
    }
}

@Keep
@IgnoreExtraProperties
data class Tournament(
    @DocumentId val id: String = "",
    val matchCode: String = "",
    val modeId: String = "br_solo",
    val title: String = "",
    val scheduleLabel: String = "",
    val mapName: String = "Bermuda",
    val matchType: String = "Solo",
    val platform: String = "Android",
    val totalPrize: Long = 0L,
    val perKill: Long = 0L,
    val entryFee: Long = 0L,
    val joinedCount: Long = 0L,
    val maxSlots: Long = 48L,
    val roomId: String = "",
    val roomPassword: String = "",
    val winnerTag: String = "",
    val winnerPrize: Long = 0L,
    val status: String = TournamentStatus.OPEN.name,
    val visibility: String = "PUBLIC",
    val startAtMillis: Long = 0L,
    val rankCount: Int = 5,
    val rankPrizes: List<Long> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedStatus: TournamentStatus get() = TournamentStatus.fromRaw(status)
    val isFull: Boolean get() = joinedCount >= maxSlots
    val isClosed: Boolean get() = parsedStatus != TournamentStatus.OPEN || isFull
    val isHidden: Boolean get() = visibility.equals("HIDDEN", ignoreCase = true)
}

enum class RegistrationStatus(val label: String) {
    UPCOMING("আসন্ন"),
    PLAYING("লাইভ চলছে"),
    COMPLETED("সম্পন্ন"),
    ;

    companion object {
        fun fromRaw(raw: String): RegistrationStatus = entries.firstOrNull { it.name == raw } ?: UPCOMING
    }
}

@Keep
@IgnoreExtraProperties
data class MatchRegistration(
    @DocumentId val id: String = "",
    val userId: String = "",
    val matchId: String = "",
    val modeId: String = "",
    val matchTitle: String = "",
    val mapName: String = "Bermuda",
    val matchType: String = "Solo",
    val entryFee: Long = 0L,
    val totalPrize: Long = 0L,
    val perKill: Long = 0L,
    val inGameName: String = "",
    val inGameUid: String = "",
    val slotNumber: Long = 1L,
    val slotCount: Long = 1L,
    val scheduleLabel: String = "",
    val roomId: String = "",
    val roomPassword: String = "",
    val status: String = RegistrationStatus.UPCOMING.name,
    val startAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedStatus: RegistrationStatus get() = RegistrationStatus.fromRaw(status)
}

enum class PaymentVerificationMode(val labelBn: String, val badge: String) {
    MANUAL_ADMIN("ম্যানুয়াল ভেরিফিকেশন", "Manual"),
    INCOMING_LEDGER("TrxID লেজার", "Ledger"),
    WEBHOOK_API("ওয়েবহুক API (ভবিষ্যৎ)", "Auto API");

    companion object {
        fun fromRaw(raw: String): PaymentVerificationMode =
            entries.firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) } ?: MANUAL_ADMIN
    }
}

@Keep
@IgnoreExtraProperties
data class PaymentConfig(
    @DocumentId val id: String = "payments",
    val bkashNumber: String = "",
    val bkashEnabled: Boolean = true,
    val bkashType: String = "Personal",
    val nagadNumber: String = "",
    val nagadEnabled: Boolean = true,
    val nagadType: String = "Personal",
    val rocketNumber: String = "",
    val rocketEnabled: Boolean = true,
    val rocketType: String = "Personal",
    val announcement: String = "",
    val autoDepositEnabled: Boolean = true,
    val autoDepositMaxLimit: Long = 5000L,
    val withdrawMaxLimit: Long = 2000L,
    val telegramSupportUrl: String = "",
    val depositGuideVideoUrl: String = "",
    val matchGuideVideoUrl: String = "",
    val gatewayMode: String = PaymentVerificationMode.MANUAL_ADMIN.name,
    val webhookEndpointUrl: String = "",
    val bkashAutoEnabled: Boolean = false,
    val nagadAutoEnabled: Boolean = false,
    val rocketAutoEnabled: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedGatewayMode: PaymentVerificationMode
        get() = PaymentVerificationMode.fromRaw(gatewayMode)

    fun numberFor(channel: PaymentChannel): String = when (channel) {
        PaymentChannel.BKASH -> bkashNumber
        PaymentChannel.NAGAD -> nagadNumber
        PaymentChannel.ROCKET -> rocketNumber
    }

    fun isEnabled(channel: PaymentChannel): Boolean = when (channel) {
        PaymentChannel.BKASH -> bkashEnabled
        PaymentChannel.NAGAD -> nagadEnabled
        PaymentChannel.ROCKET -> rocketEnabled
    }

    fun isAutoEnabled(channel: PaymentChannel): Boolean = when (channel) {
        PaymentChannel.BKASH -> bkashAutoEnabled
        PaymentChannel.NAGAD -> nagadAutoEnabled
        PaymentChannel.ROCKET -> rocketAutoEnabled
    }

    fun typeFor(channel: PaymentChannel): String = when (channel) {
        PaymentChannel.BKASH -> bkashType.ifBlank { "Personal" }
        PaymentChannel.NAGAD -> nagadType.ifBlank { "Personal" }
        PaymentChannel.ROCKET -> rocketType.ifBlank { "Personal" }
    }
}

@Keep
@IgnoreExtraProperties
data class IncomingPayment(
    @DocumentId val id: String = "",
    val trxId: String = "",
    val provider: String = "bKash",
    val amount: Long = 0L,
    val claimed: Boolean = false,
    val claimedBy: String = "",
    @ServerTimestamp val claimedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ArenaNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "ANNOUNCEMENT",
    val matchCode: String = "",
    val visibility: String = "PUBLIC",
    val targetUserIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ModeratorAccess(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val gamerTag: String = "",
    val active: Boolean = true,
    val addedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SquadMemberResult(
    val name: String = "",
    val kills: Long = 0L,
    val rank: Int = 0,
    val reward: Long = 0L,
)

data class PlayerSettlementInput(
    val userId: String,
    val gamerTag: String,
    val kills: Long,
    val rankPosition: Int = 0,
    val rankPrize: Long = 0L,
    val killBonusOverride: Long? = null,
    val memberSettlements: List<SquadMemberResult> = emptyList(),
)

data class DepositSubmitResult(
    val instantCredited: Boolean,
    val creditedAmount: Long,
    val provider: String,
    val trxId: String,
)

@Keep
@IgnoreExtraProperties
data class SupportMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerTag: String = "",
    val sender: String = "USER",
    val message: String = "",
    val category: String = "General",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gamerTag: String = "",
    val monthlyMatches: Long = 0L,
    val monthlyEarnings: Long = 0L,
    val lifetimeMatches: Long = 0L,
    val lifetimeEarnings: Long = 0L,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RecentWin(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gamerTag: String = "",
    val amount: Long = 0L,
    val modeLabel: String = "",
    val matchCode: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MatchParticipant(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gamerTag: String = "",
    val slotNumber: Long = 1L,
    val slotCount: Long = 1L,
    val teamNames: List<String> = emptyList(),
    val visibility: String = "PUBLIC",
    val settled: Boolean = false,
    val paidAmount: Long = 0L,
    val paidKills: Long = 0L,
    val paidRank: Int = 0,
    val memberResults: List<SquadMemberResult> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MatchProof(
    @DocumentId val id: String = "",
    val matchId: String = "",
    val matchTitle: String = "",
    val userId: String = "",
    val gamerTag: String = "",
    val slotNumber: Long = 1L,
    val proofImageBase64: String = "",
    val note: String = "",
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val rewardPaid: Boolean = false,
    val rewardAmount: Long = 0L,
    val rewardNote: String = "",
    val rewardedBy: String = "",
    @ServerTimestamp val rewardedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

enum class MatchDealStatus(val labelBn: String) {
    PENDING_INVITE("ইনভাইট বাকি"),
    OPEN("ওপেন"),
    NEGOTIATING("প্রাইভেট রুম"),
    ADMIN_REVIEW("অ্যাডমিন রিভিউ"),
    SCHEDULED("রুম ফিক্সড"),
    SETTLED("সম্পন্ন"),
    CANCELLED("বাতিল"),
    REFUNDED("রিফান্ড"),
    ;

    companion object {
        fun fromRaw(raw: String): MatchDealStatus =
            entries.firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) } ?: PENDING_INVITE
    }
}

/**
 * Automatic Match Deal commission & winning prize calculator:
 * Custom match deal commission calculation:
 * - Entry fee <= 70 BDT: Admin 20%, Winner 80% of total pot
 * - Entry fee > 70 BDT (30% & 40% tiers unified): Admin 25%, Winner 75% of total pot
 */
data class MatchDealPricing(
    val entryFee: Long,
    val totalPot: Long,
    val adminPercent: Int,
    val winnerPercent: Int,
    val adminCommission: Long,
    val winnerPrize: Long,
) {
    companion object {
        fun calculate(entryFee: Long): MatchDealPricing {
            val fee = entryFee.coerceAtLeast(0L)
            val pot = fee * 2L
            val adminPct = if (fee <= 70L) 20 else 25
            val winnerPct = 100 - adminPct
            val adminCut = (pot * adminPct) / 100L
            val winPrize = (pot - adminCut).coerceAtLeast(0L)
            return MatchDealPricing(
                entryFee = fee,
                totalPot = pot,
                adminPercent = adminPct,
                winnerPercent = winnerPct,
                adminCommission = adminCut,
                winnerPrize = winPrize,
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class MatchDealMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerTag: String = "",
    val senderRole: String = "PLAYER", // PLAYER, OWNER, MOD
    val messageType: String = "TEXT",
    val message: String = "",
    val dealId: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MatchDeal(
    @DocumentId val id: String = "",
    val dealCode: String = "",
    val creatorUid: String = "",
    val creatorTag: String = "",
    val opponentUid: String = "",
    val opponentTag: String = "",
    val targetOpponentTag: String = "",
    val gameCategory: String = "FREE_FIRE", // FREE_FIRE, EFOOTBALL
    val modeLabel: String = "1v1 CS",
    val mapName: String = "Bermuda",
    val entryFee: Long = 0L,
    val totalPot: Long = 0L,
    val adminWinningPrize: Long = 0L,
    val creatorPaidFromDeposit: Long = 0L,
    val creatorPaidFromWinning: Long = 0L,
    val opponentPaidFromDeposit: Long = 0L,
    val opponentPaidFromWinning: Long = 0L,
    val termsVersion: Long = 1L,
    val creatorApprovedVersion: Long = 0L,
    val opponentApprovedVersion: Long = 0L,
    val lastEditedByUid: String = "",
    val noRefundAccepted: Boolean = false,
    val rulesNote: String = "",
    val scheduleLabel: String = "",
    val startAtMillis: Long = 0L,
    val roomId: String = "",
    val roomPassword: String = "",
    val winnerUid: String = "",
    val winnerTag: String = "",
    val status: String = MatchDealStatus.OPEN.name,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedStatus: MatchDealStatus get() = MatchDealStatus.fromRaw(status)
    val pricing: MatchDealPricing get() = MatchDealPricing.calculate(entryFee)
    val effectiveWinningPrize: Long
        get() = if (adminWinningPrize > 0L) adminWinningPrize else pricing.winnerPrize
    val adminProfitEstimate: Long
        get() = (totalPot - effectiveWinningPrize).coerceAtLeast(0L)
    val hasCreatorApprovedCurrent: Boolean
        get() = creatorApprovedVersion == termsVersion && termsVersion > 0L
    val hasOpponentApprovedCurrent: Boolean
        get() = opponentApprovedVersion == termsVersion && termsVersion > 0L
    val hasLegacyCreatorEscrow: Boolean
        get() = (creatorPaidFromDeposit + creatorPaidFromWinning) > 0L
}

@Keep
@IgnoreExtraProperties
data class PublicUsernameEntry(
    @DocumentId val id: String = "",
    val tagDocId: String = "",
    val normalizedTag: String = "",
    val gamerTag: String = "",
    val userId: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChallengePrivateMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerTag: String = "",
    val senderRole: String = "PLAYER",
    val message: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MatchDealRoomCredentials(
    val roomId: String = "",
    val roomPassword: String = "",
    val scheduleLabel: String = "",
)

enum class PlayerReportStatus(val labelBn: String) {
    OPEN("রিভিউ বাকি"),
    REVIEWED("দেখা হয়েছে"),
    ACTION_TAKEN("অ্যাকশন নেওয়া হয়েছে"),
    DISMISSED("বাতিল"),
    ;

    companion object {
        fun fromRaw(raw: String): PlayerReportStatus =
            entries.firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) } ?: OPEN
    }
}

@Keep
@IgnoreExtraProperties
data class PlayerReport(
    @DocumentId val id: String = "",
    val reporterUid: String = "",
    val reporterTag: String = "",
    val reportedTag: String = "",
    val matchOrDealCode: String = "",
    val reasonCategory: String = "",
    val description: String = "",
    val durationMs: Long = 0L,
    val fileSizeBytes: Long = 0L,
    val chunkCount: Int = 0,
    val mimeType: String = "video/mp4",
    val thumbnailBase64: String = "",
    val status: String = PlayerReportStatus.OPEN.name,
    val adminNote: String = "",
    val expiresAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedStatus: PlayerReportStatus get() = PlayerReportStatus.fromRaw(status)
}


@Keep
@IgnoreExtraProperties
data class ModePrizePreset(
    @DocumentId val id: String = "",
    val modeId: String = "",
    val entryFee: Long = 20L,
    val perKill: Long = 10L,
    val maxSlots: Long = 48L,
    val mapName: String = "Bermuda",
    val matchType: String = "Solo",
    val rankCount: Int = 5,
    val rankPrizes: List<Long> = listOf(200L, 120L, 80L, 60L, 40L),
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val activeRankCount: Int get() = if (rankCount in listOf(1, 3, 5)) rankCount else 5
    val totalRankPool: Long get() = rankPrizes.take(activeRankCount).sum()
}

enum class PaymentChannel(
    val displayName: String,
    val banglaName: String,
    val ussdCode: String,
) {
    BKASH("bKash", "বিকাশ", "*247#"),
    NAGAD("Nagad", "নগদ", "*167#"),
    ROCKET("Rocket", "রকেট", "*322#"),
}

enum class BottomNavTab(val label: String) {
    SHOP("শপ"),
    HOME("হোম"),
    PROFILE("প্রোফাইল"),
}

sealed interface AppScreen {
    data class Main(val tab: BottomNavTab = BottomNavTab.HOME) : AppScreen
    data object FreeFireModes : AppScreen
    data object EFootballModes : AppScreen
    data class MatchList(val modeId: String) : AppScreen
    data class MatchDetail(val matchId: String) : AppScreen
    data class Wallet(val initialTab: Int = 0) : AppScreen
    data object AddMoney : AppScreen
    data class PaymentGateway(val amount: Long, val invoiceId: String) : AppScreen
    data object Withdraw : AppScreen
    data object Leaderboard : AppScreen
    data object MyJoinedMatches : AppScreen
    data object ReferEarn : AppScreen
    data object SupportChat : AppScreen
    data object MatchDeals : AppScreen
    data object VideoReport : AppScreen
    data object Terms : AppScreen
    data object AdminPanel : AppScreen
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class GameMode(
    val id: String,
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val accentHex: Long,
    val secondaryHex: Long,
    val bannerResId: Int,
    val category: String = "FREE_FIRE",
)

data class PrizeTier(
    val rankLabel: String,
    val prizeAmount: Long,
)

data class ShopPackPreview(
    val id: String,
    val title: String,
    val category: String,
    val priceBdt: Long,
    val tag: String,
)

data class HeroSlide(
    val title: String,
    val subtitle: String,
    val ctaLabel: String,
    val badge: String,
    val bannerResId: Int,
)
