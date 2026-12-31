package com.example

import com.example.data.ArenaCatalog
import com.example.data.DailyLedgerCalculator
import com.example.data.DeviceIdentity
import com.example.data.RemoteWebhookPaymentVerifier
import com.example.data.TrxIdUtils
import com.example.data.model.ModePrizePreset
import com.example.data.model.PaymentVerificationMode
import com.example.data.model.Tournament
import com.example.data.model.TxStatus
import com.example.data.model.TxType
import com.example.data.model.WalletRequest
import com.example.ui.components.formatCountdown
import com.google.firebase.Timestamp
import java.util.Date
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun countdownFormattingPadsHoursMinutesSeconds() {
        val (h, m, s) = formatCountdown(3665L)
        assertEquals("01", h)
        assertEquals("01", m)
        assertEquals("05", s)
        val (zh, zm, zs) = formatCountdown(-10L)
        assertEquals("00", zh)
        assertEquals("00", zm)
        assertEquals("00", zs)
    }

    @Test
    fun arenaCatalogSupportsFreeFireAndEFootballModes() {
        assertEquals(9, ArenaCatalog.freeFireModes.size)
        assertEquals(2, ArenaCatalog.eFootballModes.size)
        assertTrue(ArenaCatalog.isEFootballMode("efootball_1v1"))
        assertFalse(ArenaCatalog.isEFootballMode("br_solo"))
        assertEquals(2L, ArenaCatalog.defaultMaxSlotsFor("efootball_1v1", "1v1"))
        assertEquals(48L, ArenaCatalog.defaultMaxSlotsFor("br_solo", "Solo"))
    }

    @Test
    fun matchDateFormatterUsesBangladeshTimezone() {
        val formatted = ArenaCatalog.formatMatchDateTime(1798367400000L, "Fallback")
        assertTrue(formatted.endsWith(" BD"))
        val efTournament = Tournament(id = "t1", modeId = "efootball_1v1", totalPrize = 200L, perKill = 20L)
        val prizes = ArenaCatalog.prizeBreakdownFor(efTournament)
        assertEquals(2, prizes.size)
        assertTrue(prizes[1].rankLabel.contains("গোল"))
    }

    @Test
    fun modePresetsAndBrRankBreakdownsWorkForTop3AndTop5() {
        val brSoloDefault = ArenaCatalog.defaultPresetFor("br_solo")
        assertEquals(5, brSoloDefault.activeRankCount)
        assertEquals(500L, brSoloDefault.totalRankPool)

        val customPreset = ModePrizePreset(
            id = "br_duo",
            modeId = "br_duo",
            entryFee = 60L,
            perKill = 25L,
            maxSlots = 48L,
            mapName = "Purgatory",
            matchType = "Duo",
            rankCount = 3,
            rankPrizes = listOf(400L, 250L, 150L),
        )
        val resolved = ArenaCatalog.resolvedPresetFor("br_duo", mapOf("br_duo" to customPreset))
        assertEquals(60L, resolved.entryFee)
        assertEquals(800L, resolved.totalRankPool)

        val top3Br = Tournament(
            id = "t_top3",
            modeId = "br_duo",
            maxSlots = 48L,
            perKill = 25L,
            rankCount = 3,
            rankPrizes = listOf(400L, 250L, 150L),
        )
        val top3Breakdown = ArenaCatalog.prizeBreakdownFor(top3Br)
        assertEquals(4, top3Breakdown.size)
        assertEquals(400L, top3Breakdown[0].prizeAmount)
        assertEquals(150L, top3Breakdown[2].prizeAmount)
        assertEquals(25L, top3Breakdown[3].prizeAmount)

        val top5Br = Tournament(
            id = "t_top5",
            modeId = "br_solo",
            maxSlots = 48L,
            perKill = 10L,
            rankCount = 5,
            rankPrizes = listOf(300L, 200L, 100L, 60L, 40L),
        )
        val top5Breakdown = ArenaCatalog.prizeBreakdownFor(top5Br)
        assertEquals(6, top5Breakdown.size)
        assertEquals(40L, top5Breakdown[4].prizeAmount)
        assertEquals(10L, top5Breakdown[5].prizeAmount)
    }

    @Test
    fun brModesEnforceSlotKickRule() {
        val brModeIds = listOf("br_solo", "br_duo", "daily_scrims", "lost_to_win", "special_match", "free_match")
        brModeIds.forEach { modeId ->
            val t = Tournament(id = "t_$modeId", modeId = modeId, maxSlots = 48L)
            val terms = ArenaCatalog.joiningTermsFor(t)
            val rules = ArenaCatalog.rulesForTournament(t)
            assertTrue(
                "Expected BR joiningTermsFor($modeId) to mention slot adherence & kick",
                terms.any { it.contains("স্লট") && it.contains("কিক") },
            )
            assertTrue(
                "Expected BR rulesForTournament($modeId) to mention slot adherence & kick",
                rules.any { it.contains("স্লট") && it.contains("কিক") },
            )
        }
    }

    @Test
    fun allowedSlotCountsMatchEachModeType() {
        assertEquals(listOf(1), ArenaCatalog.allowedSlotCountsFor(Tournament(modeId = "br_solo", matchType = "Solo")))
        assertEquals(listOf(1, 2), ArenaCatalog.allowedSlotCountsFor(Tournament(modeId = "br_duo", matchType = "Duo")))
        assertEquals(listOf(1, 2, 4), ArenaCatalog.allowedSlotCountsFor(Tournament(modeId = "daily_scrims", matchType = "Squad")))
        assertEquals(listOf(1), ArenaCatalog.allowedSlotCountsFor(Tournament(modeId = "efootball_1v1", matchType = "1v1")))
        assertEquals(listOf(1, 2), ArenaCatalog.allowedSlotCountsFor(Tournament(modeId = "efootball_2v2", matchType = "2v2")))
    }

    @Test
    fun trxIdNormalizationAndDuplicateMessageAreConsistent() {
        assertEquals("BKD94A-7X2Q", TrxIdUtils.normalize("  bkd 94a-7x2q! "))
        assertTrue(TrxIdUtils.isValidFormat("BKD94A7X2Q"))
        assertFalse(TrxIdUtils.isValidFormat("12345"))
        assertFalse(TrxIdUtils.isValidFormat("AAAAAA"))
        assertTrue(TrxIdUtils.DUPLICATE_ERROR_BN.contains("ট্রানজ্যাকশন"))
        assertTrue(TrxIdUtils.DUPLICATE_ERROR_BN.contains("ব্যবহার"))
    }

    @Test
    fun paymentVerificationModeAndWebhookHttpsGuard() {
        assertEquals(PaymentVerificationMode.MANUAL_ADMIN, PaymentVerificationMode.fromRaw("UNKNOWN"))
        assertEquals(PaymentVerificationMode.WEBHOOK_API, PaymentVerificationMode.fromRaw("webhook_api"))
        assertTrue(RemoteWebhookPaymentVerifier.isSafeHttpsEndpoint("https://api.battlearena.app/pay/verify"))
        assertFalse(RemoteWebhookPaymentVerifier.isSafeHttpsEndpoint("http://insecure.example.com/hook"))
        assertFalse(RemoteWebhookPaymentVerifier.isSafeHttpsEndpoint("https://localhost"))
        assertFalse(RemoteWebhookPaymentVerifier.isSafeHttpsEndpoint(""))
    }

    @Test
    fun deviceKeyHashingAndTournamentVisibilityWork() {
        val k1 = DeviceIdentity.hashDeviceKey("abc123def456")
        val k2 = DeviceIdentity.hashDeviceKey("abc123def456")
        val k3 = DeviceIdentity.hashDeviceKey("xyz789")
        assertEquals(k1, k2)
        assertTrue(k1.startsWith("dev_"))
        assertTrue(k1.length in 16..64)
        assertFalse(k1 == k3)
        assertEquals("", DeviceIdentity.hashDeviceKey("   "))
        assertTrue(Tournament(id = "h1", visibility = "HIDDEN").isHidden)
        assertFalse(Tournament(id = "p1", visibility = "PUBLIC").isHidden)
    }

    @Test
    fun dailyLedgerSeparatesDepositWithdrawAndGroupsByDay() {
        val now = 1798624800000L // Fixed BD timestamp (Dec 30, 2026)
        val yesterday = now - 24L * 60L * 60L * 1000L
        val requests = listOf(
            WalletRequest(id = "d1", txType = TxType.DEPOSIT.name, status = TxStatus.COMPLETED.name, amount = 500L, updatedAt = Timestamp(Date(now))),
            WalletRequest(id = "d2", txType = TxType.DEPOSIT.name, status = TxStatus.COMPLETED.name, amount = 300L, updatedAt = Timestamp(Date(now))),
            WalletRequest(id = "w1", txType = TxType.WITHDRAWAL.name, status = TxStatus.COMPLETED.name, amount = 250L, updatedAt = Timestamp(Date(now))),
            WalletRequest(id = "dp", txType = TxType.DEPOSIT.name, status = TxStatus.PENDING.name, amount = 400L, createdAt = Timestamp(Date(now))),
            WalletRequest(id = "wp", txType = TxType.WITHDRAWAL.name, status = TxStatus.PENDING.name, amount = 150L, createdAt = Timestamp(Date(now))),
            WalletRequest(id = "dr", txType = TxType.DEPOSIT.name, status = TxStatus.REJECTED.name, amount = 999L, updatedAt = Timestamp(Date(now))),
            WalletRequest(id = "dy", txType = TxType.DEPOSIT.name, status = TxStatus.COMPLETED.name, amount = 700L, updatedAt = Timestamp(Date(yesterday))),
            WalletRequest(id = "wy", txType = TxType.WITHDRAWAL.name, status = TxStatus.COMPLETED.name, amount = 900L, updatedAt = Timestamp(Date(yesterday))),
        )

        val overview = DailyLedgerCalculator.compute(requests, nowMillis = now)
        assertEquals(800L, overview.todayDeposit)
        assertEquals(2, overview.todayDepositCount)
        assertEquals(250L, overview.todayWithdraw)
        assertEquals(1, overview.todayWithdrawCount)
        assertEquals(550L, overview.todayNet)
        assertEquals(1, overview.pendingDepositCount)
        assertEquals(400L, overview.pendingDepositAmount)
        assertEquals(1, overview.pendingWithdrawCount)
        assertEquals(150L, overview.pendingWithdrawAmount)
        assertEquals(1500L, overview.allTimeDeposit)
        assertEquals(1150L, overview.allTimeWithdraw)
        assertEquals(350L, overview.allTimeNet)
        assertEquals(2, overview.dailyRows.size)
        assertTrue(overview.dailyRows[0].displayDate.startsWith("আজ"))
        assertTrue(overview.dailyRows[1].displayDate.startsWith("গতকাল"))
        assertEquals(-200L, overview.dailyRows[1].netTotal)

        val empty = DailyLedgerCalculator.compute(emptyList(), nowMillis = now)
        assertEquals(0L, empty.todayDeposit)
        assertEquals(0L, empty.todayWithdraw)
        assertTrue(empty.dailyRows.isEmpty())
    }

    @Test
    fun googleSignInFailureClassifierDistinguishesUserCancelFromConfigErrors() {
        assertEquals(null, com.example.ui.auth.classifyGoogleSignInFailure(null))
        assertEquals(null, com.example.ui.auth.classifyGoogleSignInFailure("   "))
        assertEquals(null, com.example.ui.auth.classifyGoogleSignInFailure("activity is cancelled by the user."))
        assertEquals(null, com.example.ui.auth.classifyGoogleSignInFailure("User cancelled"))

        val shaMismatch = com.example.ui.auth.classifyGoogleSignInFailure("[16] Account reauth failed / SHA-1 caller not whitelisted")
        assertTrue(shaMismatch != null && shaMismatch.contains("DEBUG_KEYSTORE_BASE64"))

        val devError = com.example.ui.auth.classifyGoogleSignInFailure("10: Developer console is not set up correctly")
        assertTrue(devError != null && devError.contains("SHA-1"))

        val netError = com.example.ui.auth.classifyGoogleSignInFailure("7: Network error while contacting Google Play Services")
        assertTrue(netError != null && netError.contains("ইন্টারনেট"))
    }
}
