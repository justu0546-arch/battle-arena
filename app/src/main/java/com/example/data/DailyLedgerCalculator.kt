package com.example.data

import com.example.data.model.TxStatus
import com.example.data.model.TxType
import com.example.data.model.WalletRequest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DailyLedgerEntry(
    val dateKey: String,
    val displayDate: String,
    val depositTotal: Long,
    val depositCount: Int,
    val withdrawTotal: Long,
    val withdrawCount: Int,
) {
    val netTotal: Long get() = depositTotal - withdrawTotal
}

data class DailyLedgerOverview(
    val todayKey: String,
    val todayDeposit: Long,
    val todayDepositCount: Int,
    val todayWithdraw: Long,
    val todayWithdrawCount: Int,
    val pendingDepositCount: Int,
    val pendingDepositAmount: Long,
    val pendingWithdrawCount: Int,
    val pendingWithdrawAmount: Long,
    val allTimeDeposit: Long,
    val allTimeWithdraw: Long,
    val dailyRows: List<DailyLedgerEntry>,
) {
    val todayNet: Long get() = todayDeposit - todayWithdraw
    val allTimeNet: Long get() = allTimeDeposit - allTimeWithdraw
}

object DailyLedgerCalculator {
    private const val ONE_DAY_MS = 24L * 60L * 60L * 1000L

    private fun newKeyFormatter(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = ArenaCatalog.ARENA_TIME_ZONE
        }

    private fun newDisplayFormatter(): SimpleDateFormat =
        SimpleDateFormat("dd MMM yyyy", Locale.US).apply {
            timeZone = ArenaCatalog.ARENA_TIME_ZONE
        }

    private fun newShortDayFormatter(): SimpleDateFormat =
        SimpleDateFormat("dd MMM", Locale.US).apply {
            timeZone = ArenaCatalog.ARENA_TIME_ZONE
        }

    private fun newTimeFormatter(): SimpleDateFormat =
        SimpleDateFormat("dd MMM · hh:mm a", Locale.US).apply {
            timeZone = ArenaCatalog.ARENA_TIME_ZONE
        }

    fun formatRequestTime(request: WalletRequest): String {
        val millis = request.createdAt?.toDate()?.time ?: request.updatedAt?.toDate()?.time ?: return "সময় নির্ধারিত নয়"
        return "${newTimeFormatter().format(Date(millis))} BD"
    }

    fun compute(
        requests: List<WalletRequest>,
        nowMillis: Long = System.currentTimeMillis(),
    ): DailyLedgerOverview {
        val keyFmt = newKeyFormatter()
        val displayFmt = newDisplayFormatter()
        val shortDayFmt = newShortDayFormatter()

        val todayKey = keyFmt.format(Date(nowMillis))
        val yesterdayCal = Calendar.getInstance(ArenaCatalog.ARENA_TIME_ZONE).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val yesterdayKey = keyFmt.format(yesterdayCal.time)

        var pendingDepositCount = 0
        var pendingDepositAmount = 0L
        var pendingWithdrawCount = 0
        var pendingWithdrawAmount = 0L

        var allTimeDeposit = 0L
        var allTimeWithdraw = 0L

        data class DayBucket(
            var depositTotal: Long = 0L,
            var depositCount: Int = 0,
            var withdrawTotal: Long = 0L,
            var withdrawCount: Int = 0,
            var sampleMillis: Long = 0L,
        )

        val buckets = mutableMapOf<String, DayBucket>()

        for (req in requests) {
            val type = req.parsedType
            if (type != TxType.DEPOSIT && type != TxType.WITHDRAWAL) continue
            val status = req.parsedStatus
            val safeAmount = req.amount.coerceAtLeast(0L)

            when (status) {
                TxStatus.PENDING -> {
                    if (type == TxType.DEPOSIT) {
                        pendingDepositCount++
                        pendingDepositAmount += safeAmount
                    } else {
                        pendingWithdrawCount++
                        pendingWithdrawAmount += safeAmount
                    }
                }
                TxStatus.COMPLETED -> {
                    val eventMillis = req.updatedAt?.toDate()?.time
                        ?: req.createdAt?.toDate()?.time
                        ?: nowMillis
                    val key = keyFmt.format(Date(eventMillis))
                    val bucket = buckets.getOrPut(key) { DayBucket(sampleMillis = eventMillis) }
                    if (type == TxType.DEPOSIT) {
                        bucket.depositTotal += safeAmount
                        bucket.depositCount++
                        allTimeDeposit += safeAmount
                    } else {
                        bucket.withdrawTotal += safeAmount
                        bucket.withdrawCount++
                        allTimeWithdraw += safeAmount
                    }
                }
                TxStatus.REJECTED -> Unit
            }
        }

        val todayBucket = buckets[todayKey]
        val dailyRows = buckets.entries
            .sortedByDescending { it.key }
            .map { (key, bucket) ->
                val dateLabel = when (key) {
                    todayKey -> "আজ · ${shortDayFmt.format(Date(nowMillis))}"
                    yesterdayKey -> "গতকাল · ${shortDayFmt.format(Date(nowMillis - ONE_DAY_MS))}"
                    else -> displayFmt.format(Date(bucket.sampleMillis))
                }
                DailyLedgerEntry(
                    dateKey = key,
                    displayDate = dateLabel,
                    depositTotal = bucket.depositTotal,
                    depositCount = bucket.depositCount,
                    withdrawTotal = bucket.withdrawTotal,
                    withdrawCount = bucket.withdrawCount,
                )
            }

        return DailyLedgerOverview(
            todayKey = todayKey,
            todayDeposit = todayBucket?.depositTotal ?: 0L,
            todayDepositCount = todayBucket?.depositCount ?: 0,
            todayWithdraw = todayBucket?.withdrawTotal ?: 0L,
            todayWithdrawCount = todayBucket?.withdrawCount ?: 0,
            pendingDepositCount = pendingDepositCount,
            pendingDepositAmount = pendingDepositAmount,
            pendingWithdrawCount = pendingWithdrawCount,
            pendingWithdrawAmount = pendingWithdrawAmount,
            allTimeDeposit = allTimeDeposit,
            allTimeWithdraw = allTimeWithdraw,
            dailyRows = dailyRows,
        )
    }
}
