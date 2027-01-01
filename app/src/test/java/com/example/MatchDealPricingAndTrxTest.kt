package com.example

import com.example.data.TrxIdUtils
import com.example.data.model.MatchDealPricing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class MatchDealPricingAndTrxTest {

    @Test
    fun dealCommission_underOrEqual50_takes20Percent() {
        val p50 = MatchDealPricing.calculate(50L)
        assertEquals(100L, p50.totalPot)
        assertEquals(20, p50.adminPercent)
        assertEquals(80, p50.winnerPercent)
        assertEquals(20L, p50.adminCommission)
        assertEquals(80L, p50.winnerPrize)
    }

    @Test
    fun dealCommission_51To70_takes20Percent() {
        val p70 = MatchDealPricing.calculate(70L)
        assertEquals(140L, p70.totalPot)
        assertEquals(20, p70.adminPercent)
        assertEquals(80, p70.winnerPercent)
        assertEquals(28L, p70.adminCommission)
        assertEquals(112L, p70.winnerPrize)
    }

    @Test
    fun dealCommission_71To400_takes25Percent() {
        val p71 = MatchDealPricing.calculate(71L)
        assertEquals(142L, p71.totalPot)
        assertEquals(25, p71.adminPercent)
        assertEquals(75, p71.winnerPercent)
        assertEquals(35L, p71.adminCommission)
        assertEquals(107L, p71.winnerPrize)

        val p100 = MatchDealPricing.calculate(100L)
        assertEquals(200L, p100.totalPot)
        assertEquals(25, p100.adminPercent)
        assertEquals(75, p100.winnerPercent)
        assertEquals(50L, p100.adminCommission)
        assertEquals(150L, p100.winnerPrize)

        val p400 = MatchDealPricing.calculate(400L)
        assertEquals(800L, p400.totalPot)
        assertEquals(25, p400.adminPercent)
        assertEquals(75, p400.winnerPercent)
        assertEquals(200L, p400.adminCommission)
        assertEquals(600L, p400.winnerPrize)
    }

    @Test
    fun dealCommission_above400_takes25Percent() {
        val p401 = MatchDealPricing.calculate(401L)
        assertEquals(802L, p401.totalPot)
        assertEquals(25, p401.adminPercent)
        assertEquals(75, p401.winnerPercent)
        assertEquals(200L, p401.adminCommission)
        assertEquals(602L, p401.winnerPrize)

        val p500 = MatchDealPricing.calculate(500L)
        assertEquals(1000L, p500.totalPot)
        assertEquals(25, p500.adminPercent)
        assertEquals(75, p500.winnerPercent)
        assertEquals(250L, p500.adminCommission)
        assertEquals(750L, p500.winnerPrize)
    }

    @Test
    fun trxLockKey_blocksSameIdAndAmount_allowsDifferentAmount() {
        val clean = TrxIdUtils.normalize("  trx9ab12c ")
        val key100a = TrxIdUtils.buildLockKey(clean, 100L)
        val key100b = TrxIdUtils.buildLockKey("TRX9AB12C", 100L)
        val key200 = TrxIdUtils.buildLockKey(clean, 200L)
        assertEquals("TRX9AB12C_100", key100a)
        assertEquals(key100a, key100b)
        assertNotEquals(key100a, key200)
    }
}
