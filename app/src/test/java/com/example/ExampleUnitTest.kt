package com.example

import com.example.data.ArenaCatalog
import com.example.data.DailyLedgerCalculator
import com.example.data.DeviceIdentity
import com.example.data.MatchResultCalculator
import com.example.data.RemoteWebhookPaymentVerifier
import com.example.data.TrxIdUtils
import com.example.data.model.MatchParticipant
import com.example.data.model.ModePrizePreset
import com.example.data.model.PaymentVerificationMode
import com.example.data.model.PlayerSettlementInput
import com.example.data.model.SquadMemberResult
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

    @Test
    fun matchResultCalculatorSanitizesSquadMembersAndFormatsPerPlayerRewards() {
        val raw = listOf(
            SquadMemberResult(name = "  Alpha  ", kills = 4L, rank = 1, reward = 240L),
            SquadMemberResult(name = "   ", kills = 2L, rank = 0, reward = 50L), // blank dropped
            SquadMemberResult(name = "Bravo", kills = -5L, rank = 9, reward = 80L), // clamped
            SquadMemberResult(name = "Charlie", kills = 1L, rank = 0, reward = -10L), // clamped
            SquadMemberResult(name = "Delta", kills = 0L, rank = 0, reward = 0L),
            SquadMemberResult(name = "Extra5th", kills = 3L, rank = 1, reward = 99L), // capped at 4
        )
        val clean = MatchResultCalculator.sanitizeMembers(raw)
        assertEquals(4, clean.size)
        assertEquals("Alpha", clean[0].name)
        assertEquals(0L, clean[1].kills)
        assertEquals(5, clean[1].rank)
        assertEquals(0L, clean[2].reward)
        assertEquals(0L, clean[3].reward)

        val maps = MatchResultCalculator.toFirestoreMaps(clean)
        assertEquals(4, maps.size)
        assertEquals("Alpha", maps[0]["name"])
        assertEquals(240L, maps[0]["reward"])

        val squadSummary = MatchResultCalculator.formatDetailSummary(
            kills = 5L,
            killBonus = 100L,
            rankPosition = 1,
            rankPrize = 220L,
            members = clean,
        )
        assertTrue(squadSummary.contains("Alpha"))
        assertTrue(squadSummary.contains("৳240"))
        assertTrue(squadSummary.contains("Bravo"))
    }

    @Test
    fun matchScoreboardSortsWinnersFirstAndKeepsZeroKillParticipantsVisible() {
        val zeroWinnerSlot5 = MatchParticipant(
            id = "p5", userId = "u5", gamerTag = "ZeroKillPlayer",
            slotNumber = 5L, settled = true, paidAmount = 0L, paidKills = 0L, paidRank = 0,
        )
        val killOnlySlot2 = MatchParticipant(
            id = "p2", userId = "u2", gamerTag = "Hunter",
            slotNumber = 2L, settled = true, paidAmount = 40L, paidKills = 2L, paidRank = 0,
        )
        val rank1Slot9 = MatchParticipant(
            id = "p9", userId = "u9", gamerTag = "BooyahSquad",
            slotNumber = 9L, settled = true, paidAmount = 320L, paidKills = 6L, paidRank = 1,
        )
        val rank2Slot3 = MatchParticipant(
            id = "p3", userId = "u3", gamerTag = "RunnerUp",
            slotNumber = 3L, settled = true, paidAmount = 180L, paidKills = 3L, paidRank = 2,
        )
        val zeroSlot1 = MatchParticipant(
            id = "p1", userId = "u1", gamerTag = "EarlyExit",
            slotNumber = 1L, settled = true, paidAmount = 0L, paidKills = 0L, paidRank = 0,
        )

        val sorted = MatchResultCalculator.sortParticipantsForScoreboard(
            listOf(zeroWinnerSlot5, killOnlySlot2, rank1Slot9, rank2Slot3, zeroSlot1),
        )

        assertEquals(5, sorted.size) // All 5 remain visible!
        assertEquals("u9", sorted[0].userId) // Rank #1
        assertEquals("u3", sorted[1].userId) // Rank #2
        assertEquals("u2", sorted[2].userId) // Kill earner
        assertEquals("u1", sorted[3].userId) // ৳0 sorted by slot 1
        assertEquals("u5", sorted[4].userId) // ৳0 sorted by slot 5
    }

    @Test
    fun duoAndSquadTeamsShareSingleRankPrizeWithoutInflation() {
        val rankPool = mapOf(1 to 100L, 2 to 60L, 3 to 40L)

        // Duo joined together: entering Rank #1 on EITHER or BOTH members gives total rank prize = ৳100 (never ৳200!)
        val duoOneEntry = MatchResultCalculator.calculateTeamMemberResults(
            memberNames = listOf("PlayerOne", "PlayerTwo"),
            memberKills = listOf(2L, 1L), // 3 kills * 10 = 30
            memberRanks = listOf(1, 0),
            perKill = 10L,
            rankPrizeLookup = { rankPool[it] ?: 0L },
        )
        assertEquals(2, duoOneEntry.size)
        assertEquals(1, duoOneEntry[0].rank)
        assertEquals(1, duoOneEntry[1].rank)
        assertEquals(70L, duoOneEntry[0].reward) // 20 + 50
        assertEquals(60L, duoOneEntry[1].reward) // 10 + 50
        assertEquals(130L, duoOneEntry.sumOf { it.reward }) // 30 kills + 100 rank = 130 EXACT

        // Entering Rank #1 on BOTH Duo teammates gives the EXACT same ৳130 (never ৳230!)
        val duoBothEntered = MatchResultCalculator.calculateTeamMemberResults(
            memberNames = listOf("PlayerOne", "PlayerTwo"),
            memberKills = listOf(2L, 1L),
            memberRanks = listOf(1, 1),
            perKill = 10L,
            rankPrizeLookup = { rankPool[it] ?: 0L },
        )
        assertEquals(130L, duoBothEntered.sumOf { it.reward })
        assertEquals(duoOneEntry, duoBothEntered)

        // Squad 4 members with uneven rank prize (৳105) splits cleanly without losing or adding 1 taka
        val squadUneven = MatchResultCalculator.calculateTeamMemberResults(
            memberNames = listOf("S1", "S2", "S3", "S4"),
            memberKills = listOf(0L, 2L, 0L, 1L), // 3 kills * 10 = 30
            memberRanks = listOf(0, 1, 0, 0), // entered on S2 only
            perKill = 10L,
            rankPrizeLookup = { if (it == 1) 105L else 0L },
        )
        assertTrue(squadUneven.all { it.rank == 1 })
        assertEquals(135L, squadUneven.sumOf { it.reward }) // 30 + 105 = 135 exact
    }

    @Test
    fun nonJoinedPlayersAreExcludedFromMatchResultRosterAndPayouts() {
        val rawRoster = listOf(
            MatchParticipant(id = "u1", userId = "u1", gamerTag = "JoinedOne", slotNumber = 1L),
            MatchParticipant(id = "u1_dup", userId = "u1", gamerTag = "JoinedOneDup", slotNumber = 1L),
            MatchParticipant(id = "blank", userId = "", gamerTag = "InvalidBlank", slotNumber = 2L),
            MatchParticipant(id = "u2", userId = "u2", gamerTag = "JoinedTwo", slotNumber = 3L),
        )
        val filteredRoster = MatchResultCalculator.filterJoinedRoster(rawRoster)
        assertEquals(listOf("u1", "u2"), filteredRoster.map { it.userId })

        val settlements = listOf(
            PlayerSettlementInput(userId = "u1", gamerTag = "JoinedOne", kills = 3L, rankPosition = 1, rankPrize = 100L),
            PlayerSettlementInput(userId = "u2", gamerTag = "JoinedTwo", kills = 1L, rankPosition = 0, rankPrize = 0L),
            PlayerSettlementInput(userId = "outsider_99", gamerTag = "NonJoinedUser", kills = 5L, rankPosition = 1, rankPrize = 500L),
            PlayerSettlementInput(userId = "   ", gamerTag = "BlankUser", kills = 2L, rankPosition = 0, rankPrize = 0L),
        )
        val eligible = MatchResultCalculator.filterEligibleJoinedParticipants(
            settlements = settlements,
            joinedUserIds = setOf("u1", "u2"),
            alreadySettledUserIds = setOf("u2"),
        )
        assertEquals(listOf("u1"), eligible.map { it.userId })
        assertFalse(eligible.any { it.userId == "outsider_99" })
    }

    @Test
    fun leaderboardRowsExpandTeamsAndKeepZeroKillPlayers() {
        val participants = listOf(
            MatchParticipant(id = "z1", userId = "z1", gamerTag = "ZeroKillPlayer", slotNumber = 4L, settled = true, paidKills = 0L, paidRank = 0, paidAmount = 0L),
            MatchParticipant(
                id = "t1",
                userId = "t1",
                gamerTag = "DuoCaptain & DuoWing",
                slotNumber = 2L,
                slotCount = 2L,
                settled = true,
                paidKills = 5L,
                paidRank = 1,
                paidAmount = 150L,
                memberResults = listOf(
                    SquadMemberResult(name = "DuoCaptain", kills = 3L, rank = 1, reward = 90L),
                    SquadMemberResult(name = "DuoWing", kills = 2L, rank = 1, reward = 60L),
                ),
            ),
            MatchParticipant(id = "s2", userId = "s2", gamerTag = "SecondPlace", slotNumber = 1L, settled = true, paidKills = 2L, paidRank = 2, paidAmount = 60L),
        )

        val rows = MatchResultCalculator.buildLeaderboardRows(participants)
        assertEquals(listOf("DuoCaptain", "DuoWing", "SecondPlace", "ZeroKillPlayer"), rows.map { it.displayName })
        assertEquals(listOf(1, 1, 2, 0), rows.map { it.rank })
        assertEquals(listOf(90L, 60L, 60L, 0L), rows.map { it.reward })
    }
}
