package com.example.data

import com.example.R
import com.example.data.model.GameMode
import com.example.data.model.HeroSlide
import com.example.data.model.ModePrizePreset
import com.example.data.model.PrizeTier
import com.example.data.model.ShopPackPreview
import com.example.data.model.Tournament

/**
 * Pure structural catalog (game modes, hero slides, store pack structure).
 * Contains ZERO fake players, ZERO fake leaderboard entries, ZERO fake wins, and ZERO phone numbers.
 * All player records, matches, winners, requests, and payment numbers come live from Firestore.
 */
object ArenaCatalog {

    val heroSlides: List<HeroSlide> = listOf(
        HeroSlide(
            title = "সহজেই ডিপোজিট ও উইথড্র",
            subtitle = "বিকাশ, নগদ ও রকেট দিয়ে দ্রুত ডিপোজিট এবং উইনিং ব্যালেন্স থেকে সরাসরি উইথড্র",
            ctaLabel = "ভিডিও দেখুন",
            badge = "গাইড",
            bannerResId = R.drawable.img_hero_deposit_guide,
        ),
        HeroSlide(
            title = "ফ্রি ফায়ার ও ই-ফুটবল লাইভ",
            subtitle = "অফিসিয়াল কাস্টম রুম, ৪৮ স্লট বিআর, ১ভ১ / ২ভ২ ক্লাশ স্কোয়াড ও ই-ফুটবল ম্যাচ",
            ctaLabel = "ম্যাচ দেখুন",
            badge = "লাইভ অ্যারেনা",
            bannerResId = R.drawable.img_hero_tournament,
        ),
        HeroSlide(
            title = "ফ্রি ম্যাচ ও ডেইলি পুরস্কার",
            subtitle = "প্রতিদিনের ফ্রি ম্যাচ, র‍্যাংক প্রাইজ এবং টপ প্লেয়ারদের রিয়াল লিডারবোর্ড",
            ctaLabel = "জয়েন করুন",
            badge = "পুরস্কার",
            bannerResId = R.drawable.img_hero_giveaway,
        ),
    )

    val gameModes: List<GameMode> = listOf(
        GameMode("br_solo", "BR SOLO", "প্রতি কিল পুরস্কার", "ব্যাটল রয়্যাল", 0xFF0EA5E9, 0xFF1D4ED8, R.drawable.img_mode_br_solo, "FREE_FIRE"),
        GameMode("br_duo", "BR DUO", "২-জন সারভাইভাল", "ডুও রয়্যাল", 0xFF2563EB, 0xFF0EA5E9, R.drawable.img_mode_br_duo, "FREE_FIRE"),
        GameMode("daily_scrims", "DAILY SCRIMS", "স্কোয়াড প্র্যাকটিস", "ডেইলি স্ক্রিম", 0xFF06B6D4, 0xFF0F172A, R.drawable.img_mode_daily_scrims, "FREE_FIRE"),
        GameMode("lone_wolf_2v2", "LONE WOLF 2V2", "ট্যাকটিক্যাল কেজ ডুয়েল", "২ভ২ মোড", 0xFF3B82F6, 0xFF1D4ED8, R.drawable.img_mode_lone_wolf_2v2, "FREE_FIRE"),
        GameMode("lost_to_win", "LOST TO WIN", "রিভার্স চ্যালেঞ্জ", "ফান মোড", 0xFF6366F1, 0xFF0EA5E9, R.drawable.img_mode_lost_to_win, "FREE_FIRE"),
        GameMode("lone_wolf", "LONE WOLF", "১ভ১ রিফ্লেক্স ব্যাটল", "১ভ১ ডুয়েল", 0xFF0EA5E9, 0xFF4F46E5, R.drawable.img_mode_lone_wolf, "FREE_FIRE"),
        GameMode("cs_headshot", "C'S HEADSHOT", "হেডশট অনলি ২ভ২", "হেডশট", 0xFF3B82F6, 0xFF06B6D4, R.drawable.img_mode_cs_headshot, "FREE_FIRE"),
        GameMode("special_match", "SPECIAL MATCH", "মেগা ইভেন্ট লবি", "স্পেশাল ইভেন্ট", 0xFF10B981, 0xFF3B82F6, R.drawable.img_mode_special_match, "FREE_FIRE"),
        GameMode("free_match", "FREE MATCH", "ফ্রি এন্ট্রি রুম", "ফ্রি রুম", 0xFF22C55E, 0xFF0284C7, R.drawable.img_mode_free_match, "FREE_FIRE"),
        GameMode("efootball_1v1", "EFOOTBALL 1V1", "১ভ১ অনলাইন ম্যাচ", "ই-ফুটবল ১ভ১", 0xFF10B981, 0xFF0EA5E9, R.drawable.img_efootball_banner, "EFOOTBALL"),
        GameMode("efootball_2v2", "EFOOTBALL 2V2", "২ভ২ কো-অপ ম্যাচ", "ই-ফুটবল ২ভ২", 0xFF0EA5E9, 0xFF2563EB, R.drawable.img_efootball_banner, "EFOOTBALL"),
    )

    val freeFireModes: List<GameMode> get() = gameModes.filter { it.category == "FREE_FIRE" }
    val eFootballModes: List<GameMode> get() = gameModes.filter { it.category == "EFOOTBALL" }

    fun modeById(id: String): GameMode =
        gameModes.firstOrNull { it.id == id } ?: gameModes.first()

    val shopPreviews: List<ShopPackPreview> = listOf(
        ShopPackPreview("d_115", "১১৫ ডায়মন্ড", "ইনস্ট্যান্ট টপ-আপ", 85L, "শীঘ্রই আসছে"),
        ShopPackPreview("d_240", "২৪০ ডায়মন্ড", "ইনস্ট্যান্ট টপ-আপ", 170L, "শীঘ্রই আসছে"),
        ShopPackPreview("d_610", "৬১০ ডায়মন্ড", "ইনস্ট্যান্ট টপ-আপ", 420L, "শীঘ্রই আসছে"),
        ShopPackPreview("w_pass", "উইকলি মেম্বারশিপ", "গেম পাস", 160L, "শীঘ্রই আসছে"),
        ShopPackPreview("m_pass", "মান্থলি মেম্বারশিপ", "গেম পাস", 790L, "শীঘ্রই আসছে"),
        ShopPackPreview("evo_pass", "ইভো অ্যাক্সেস পাস", "এক্সক্লুসিভ", 95L, "শীঘ্রই আসছে"),
    )

    fun isBrMode(modeId: String): Boolean =
        modeId !in listOf("cs_headshot", "lone_wolf", "lone_wolf_2v2", "efootball_1v1", "efootball_2v2")

    fun isEFootballMode(modeId: String): Boolean =
        modeId.startsWith("efootball")

    fun defaultMaxSlotsFor(modeId: String, matchType: String): Long {
        if (isBrMode(modeId)) return 48L
        if (modeId == "efootball_1v1") return 2L
        if (modeId == "efootball_2v2") return 4L
        return when {
            matchType.equals("Duo", true) || matchType.equals("2v2", true) || modeId in listOf("lone_wolf_2v2", "cs_headshot") -> 4L
            matchType.equals("Squad", true) -> 8L
            else -> 2L
        }
    }

    fun defaultPresetFor(modeId: String): ModePrizePreset = when (modeId) {
        "br_solo" -> ModePrizePreset(modeId, modeId, 20L, 10L, 48L, "Bermuda", "Solo", 5, listOf(200L, 120L, 80L, 60L, 40L))
        "br_duo" -> ModePrizePreset(modeId, modeId, 40L, 15L, 48L, "Bermuda", "Duo", 5, listOf(300L, 180L, 120L, 80L, 60L))
        "daily_scrims" -> ModePrizePreset(modeId, modeId, 60L, 20L, 48L, "Bermuda", "Squad", 5, listOf(500L, 300L, 200L, 120L, 80L))
        "lost_to_win" -> ModePrizePreset(modeId, modeId, 20L, 5L, 48L, "Bermuda", "Solo", 3, listOf(200L, 120L, 80L))
        "special_match" -> ModePrizePreset(modeId, modeId, 50L, 20L, 48L, "Bermuda", "Solo", 5, listOf(450L, 250L, 150L, 100L, 50L))
        "free_match" -> ModePrizePreset(modeId, modeId, 0L, 2L, 48L, "Bermuda", "Solo", 3, listOf(50L, 30L, 20L))
        "lone_wolf" -> ModePrizePreset(modeId, modeId, 30L, 5L, 2L, "Iron Cage", "Solo", 1, listOf(50L))
        "lone_wolf_2v2" -> ModePrizePreset(modeId, modeId, 50L, 10L, 4L, "Bermuda", "Duo", 1, listOf(90L))
        "cs_headshot" -> ModePrizePreset(modeId, modeId, 50L, 10L, 4L, "Bermuda", "Duo", 1, listOf(90L))
        "efootball_1v1" -> ModePrizePreset(modeId, modeId, 50L, 0L, 2L, "eFootball Arena", "1v1", 1, listOf(90L))
        "efootball_2v2" -> ModePrizePreset(modeId, modeId, 100L, 0L, 4L, "eFootball Arena", "2v2", 1, listOf(180L))
        else -> ModePrizePreset(modeId, modeId, 20L, 10L, 48L, "Bermuda", "Solo", 5, listOf(200L, 120L, 80L, 60L, 40L))
    }

    fun resolvedPresetFor(modeId: String, savedPresets: Map<String, ModePrizePreset>): ModePrizePreset =
        savedPresets[modeId] ?: defaultPresetFor(modeId)

    fun prizeBreakdownFor(
        tournament: Tournament,
        language: ArenaLanguage = ArenaLanguage.BN,
    ): List<PrizeTier> {
        if (!isBrMode(tournament.modeId) || tournament.maxSlots <= 8L) {
            val winnerPrize = tournament.rankPrizes.firstOrNull()?.takeIf { it > 0L } ?: tournament.totalPrize
            return listOf(
                PrizeTier(arenaText(language, "বিজয়ী (#১)", "Winner (#1)"), winnerPrize),
                PrizeTier(
                    if (isEFootballMode(tournament.modeId)) {
                        arenaText(language, "প্রতি গোল বোনাস", "Per Goal Bonus")
                    } else {
                        arenaText(language, "প্রতি কিল বোনাস", "Per Kill Bonus")
                    },
                    tournament.perKill
                ),
            )
        }
        val activeRanks = if (tournament.rankCount == 3) 3 else 5
        val labels = if (language == ArenaLanguage.EN) {
            listOf("Booyah (#1)", "2nd Place (#2)", "3rd Place (#3)", "4th Place (#4)", "5th Place (#5)")
        } else {
            listOf("বইয়াহ (#১)", "২য় স্থান (#২)", "৩য় স্থান (#৩)", "৪র্থ স্থান (#৪)", "৫ম স্থান (#৫)")
        }
        val rankTiers = if (tournament.rankPrizes.isNotEmpty()) {
            (0 until activeRanks).map { idx ->
                PrizeTier(labels[idx], tournament.rankPrizes.getOrElse(idx) { 0L })
            }
        } else if (activeRanks == 3) {
            listOf(
                PrizeTier(labels[0], (tournament.totalPrize * 0.50).toLong()),
                PrizeTier(labels[1], (tournament.totalPrize * 0.30).toLong()),
                PrizeTier(labels[2], (tournament.totalPrize * 0.20).toLong()),
            )
        } else {
            listOf(
                PrizeTier(labels[0], (tournament.totalPrize * 0.40).toLong()),
                PrizeTier(labels[1], (tournament.totalPrize * 0.22).toLong()),
                PrizeTier(labels[2], (tournament.totalPrize * 0.14).toLong()),
                PrizeTier(labels[3], (tournament.totalPrize * 0.10).toLong()),
                PrizeTier(labels[4], (tournament.totalPrize * 0.06).toLong()),
            )
        }
        return rankTiers + PrizeTier(arenaText(language, "প্রতি কিল বোনাস", "Per Kill Bonus"), tournament.perKill)
    }

    val ARENA_TIME_ZONE: java.util.TimeZone = java.util.TimeZone.getTimeZone("Asia/Dhaka")

    private val matchDateFmt: ThreadLocal<java.text.SimpleDateFormat> = object : ThreadLocal<java.text.SimpleDateFormat>() {
        override fun initialValue(): java.text.SimpleDateFormat =
            java.text.SimpleDateFormat("MMM d, yyyy, h:mm a", java.util.Locale.US).apply {
                timeZone = ARENA_TIME_ZONE
            }
    }

    private val arenaClockFmt: ThreadLocal<java.text.SimpleDateFormat> = object : ThreadLocal<java.text.SimpleDateFormat>() {
        override fun initialValue(): java.text.SimpleDateFormat =
            java.text.SimpleDateFormat("h:mm:ss a", java.util.Locale.US).apply {
                timeZone = ARENA_TIME_ZONE
            }
    }

    fun arenaCalendar(millis: Long = System.currentTimeMillis()): java.util.Calendar =
        java.util.Calendar.getInstance(ARENA_TIME_ZONE).apply { timeInMillis = millis }

    fun formatMatchDateTime(
        startAtMillis: Long,
        fallback: String,
        language: ArenaLanguage = ArenaLanguage.BN,
    ): String {
        if (startAtMillis <= 0L) return fallback.ifBlank { arenaText(language, "শীঘ্রই শুরু হবে", "Starting Soon") }
        return "${matchDateFmt.get()!!.format(java.util.Date(startAtMillis))} BD"
    }

    fun HeroSlide.localizedTitle(language: ArenaLanguage): String = when (bannerResId) {
        R.drawable.img_hero_deposit_guide -> arenaText(language, title, "Easy Deposit & Withdraw")
        R.drawable.img_hero_tournament -> arenaText(language, title, "Free Fire & eFootball Live")
        R.drawable.img_hero_giveaway -> arenaText(language, title, "Free Matches & Daily Prizes")
        else -> title
    }

    fun HeroSlide.localizedSubtitle(language: ArenaLanguage): String = when (bannerResId) {
        R.drawable.img_hero_deposit_guide -> arenaText(
            language,
            subtitle,
            "Fast deposits via bKash, Nagad & Rocket and instant withdrawal from Winning Wallet",
        )
        R.drawable.img_hero_tournament -> arenaText(
            language,
            subtitle,
            "Official custom rooms, 48-slot BR, 1v1 / 2v2 Clash Squad & eFootball matches",
        )
        R.drawable.img_hero_giveaway -> arenaText(
            language,
            subtitle,
            "Daily free matches, rank prizes and live verified player leaderboard",
        )
        else -> subtitle
    }

    fun HeroSlide.localizedCtaLabel(language: ArenaLanguage): String = when (bannerResId) {
        R.drawable.img_hero_deposit_guide -> arenaText(language, ctaLabel, "Watch Guide")
        R.drawable.img_hero_tournament -> arenaText(language, ctaLabel, "View Matches")
        R.drawable.img_hero_giveaway -> arenaText(language, ctaLabel, "Join Now")
        else -> ctaLabel
    }

    fun HeroSlide.localizedBadge(language: ArenaLanguage): String = when (bannerResId) {
        R.drawable.img_hero_deposit_guide -> arenaText(language, badge, "GUIDE")
        R.drawable.img_hero_tournament -> arenaText(language, badge, "LIVE ARENA")
        R.drawable.img_hero_giveaway -> arenaText(language, badge, "REWARDS")
        else -> badge
    }

    fun GameMode.localizedSubtitle(language: ArenaLanguage): String =
        if (language == ArenaLanguage.BN) subtitle
        else when (id) {
            "br_solo" -> "Per-Kill Rewards"
            "br_duo" -> "2-Player Survival"
            "daily_scrims" -> "Squad Practice"
            "lone_wolf_2v2" -> "Tactical Cage Duel"
            "lost_to_win" -> "Reverse Challenge"
            "lone_wolf" -> "1v1 Reflex Battle"
            "cs_headshot" -> "Headshot Only 2v2"
            "special_match" -> "Mega Event Lobby"
            "free_match" -> "Free Entry Room"
            "efootball_1v1" -> "1v1 Online Match"
            "efootball_2v2" -> "2v2 Co-Op Match"
            else -> subtitle
        }

    fun GameMode.localizedBadge(language: ArenaLanguage): String =
        if (language == ArenaLanguage.BN) badgeText
        else when (id) {
            "br_solo" -> "BATTLE ROYALE"
            "br_duo" -> "DUO ROYALE"
            "daily_scrims" -> "DAILY SCRIM"
            "lone_wolf_2v2" -> "2V2 MODE"
            "lost_to_win" -> "FUN MODE"
            "lone_wolf" -> "1V1 DUEL"
            "cs_headshot" -> "HEADSHOT"
            "special_match" -> "SPECIAL EVENT"
            "free_match" -> "FREE ROOM"
            "efootball_1v1" -> "EFOOTBALL 1V1"
            "efootball_2v2" -> "EFOOTBALL 2V2"
            else -> badgeText
        }

    fun ShopPackPreview.localizedTitle(language: ArenaLanguage): String =
        if (language == ArenaLanguage.BN) title
        else when (id) {
            "d_115" -> "115 Diamonds"
            "d_240" -> "240 Diamonds"
            "d_610" -> "610 Diamonds"
            "w_pass" -> "Weekly Membership"
            "m_pass" -> "Monthly Membership"
            "evo_pass" -> "Evo Access Pass"
            else -> title
        }

    fun ShopPackPreview.localizedSubtitle(language: ArenaLanguage): String =
        if (language == ArenaLanguage.BN) category
        else when (id) {
            "d_115", "d_240", "d_610" -> "Instant Top-Up"
            "w_pass", "m_pass" -> "Game Pass"
            "evo_pass" -> "Exclusive"
            else -> category
        }

    fun ShopPackPreview.localizedStatusTag(language: ArenaLanguage): String =
        arenaText(language, tag, "Coming Soon")

    fun formatCurrentArenaTime(nowMillis: Long = System.currentTimeMillis()): String {
        return "${arenaClockFmt.get()!!.format(java.util.Date(nowMillis))} BD"
    }

    /** Supported slot counts for a tournament based on its mode/type. */
    fun allowedSlotCountsFor(tournament: Tournament): List<Int> {
        return when {
            tournament.matchType.equals("Squad", true) || tournament.modeId == "daily_scrims" -> listOf(1, 2, 4)
            tournament.matchType.equals("Duo", true) || tournament.matchType.equals("2v2", true) || tournament.modeId in listOf("br_duo", "lone_wolf_2v2", "cs_headshot", "efootball_2v2") -> listOf(1, 2)
            else -> listOf(1)
        }
    }

    fun defaultSlotCountFor(tournament: Tournament): Int {
        return when {
            tournament.matchType.equals("Squad", true) || tournament.modeId == "daily_scrims" -> 4
            tournament.matchType.equals("Duo", true) || tournament.matchType.equals("2v2", true) || tournament.modeId in listOf("br_duo", "lone_wolf_2v2", "cs_headshot", "efootball_2v2") -> 2
            else -> 1
        }
    }

    /** Bengali Match Joining Terms & Instructions adapted strictly for BATTLE ARENA. */
    fun joiningTermsFor(tournament: Tournament): List<String> {
        if (isEFootballMode(tournament.modeId)) {
            return listOf(
                "📌 ম্যাচে জয়েন করার পর অবশ্যই আপনার সঠিক ইন-গেম eFootball নাম / ইউজারনেম ব্যবহার করবেন। ✅",
                "📌 নির্ধারিত সময়ের ৫ মিনিট আগে রুম আইডি ও পাসওয়ার্ড পেয়ে যাবেন। 🔑",
                "📌 ম্যাচ চলাকালীন ল্যাগ বা ডিসকানেক্ট হলে পুনরায় রিকানেক্ট করতে হবে; নিজস্ব নেটওয়ার্ক সমস্যার জন্য রিফান্ড দেওয়া হবে না। 📶",
                "📌 ম্যাচ শেষে বিজয়ী স্ক্রিনশট বা রেজাল্ট প্রুফ সংরক্ষণ করুন এবং সাপোর্টে প্রয়োজনে জমা দিন। ✅",
                "📌 অ্যাডমিন রেজাল্ট ভেরিফাই করে ১০-২০ মিনিটের মধ্যে উইনিং ব্যালেন্সে পুরস্কার যোগ করবেন। 🏆",
            )
        }
        val isCsOrCage = tournament.modeId in listOf("cs_headshot", "lone_wolf_2v2", "lone_wolf")
        return if (isCsOrCage) {
            listOf(
                "📌 যেই নাম্বার স্লটে জয়েন দিবে, কাস্টম রুমে ঠিক সেই নাম্বার স্লটেই থাকতে হবে — অন্য স্লটে বসলে বা স্লট পরিবর্তন করলে কিক দেওয়া হবে (কোনো রিফান্ড দেওয়া হবে না)। 🚫",
                "📌 ম্যাচে জয়েন করার সময় অবশ্যই আপনার গেম আইডির নাম সঠিকভাবে মিলিয়ে নেবেন। ➡️ গেম আইডির নাম ব্যতিত অন্য কিছু লিখে জয়েন করলে ম্যাচ খেলতে দেওয়া হবে না। 🚫",
                "📌 আপনি যে আইডি নিয়ে খেলবেন, সেই আইডির লেভেল কমপক্ষে ৪০ হতে হবে। ➡️ এর কম লেভেলের হলে আপনাকে ম্যাচ খেলতে দেওয়া হবে না। 🚫",
                "📌 ক্লাস স্কোয়াড / কেজ ম্যাচে ঘরের ওপরে ওঠা সম্পূর্ণ নিষেধ। ❌",
                "📌 কাস্টম ম্যাচ শুরু হওয়ার পর নেটওয়ার্ক সমস্যা বা গেম গ্লিচের কারণে কোনো প্লেয়ার ঢুকতে না পারলে, তার জন্য BATTLE ARENA বা প্রতিপক্ষ টিম দায়ী থাকবে না। এর জন্য কোনো প্রকার Refund দেওয়া হবে না। 🚫",
                "📌 আপনি একবার Room-এ Join করার পর বের হয়ে যান বা Network সমস্যা হয়, তাহলে কোনো প্রকার Refund দেওয়া হবে না। 🚫",
                "📌 কাস্টম ম্যাচ শুরুর পর কোনো টিমের প্লেয়ার ঢুকতে না পারলে ফেয়ার প্লে বজায় রাখতে প্রতিপক্ষ টিম থেকে সমসংখ্যক প্লেয়ার Zone-এ গিয়ে Eliminate হবে। ✅ ম্যাচ শেষ না হওয়া পর্যন্ত তারা লিভ নিতে পারবে না। ❌",
                "📌 ম্যাচ স্টার্ট হওয়ার ৫ মিনিট আগে রুম আইডি ও পাসওয়ার্ড পেয়ে যাবেন। 🔑",
            )
        } else {
            listOf(
                "📌 যেই নাম্বার স্লটে জয়েন দিবে, কাস্টম রুমে ঠিক সেই নাম্বার স্লটেই থাকতে হবে — অন্য স্লটে বসলে বা স্লট পরিবর্তন করলে কিক দেওয়া হবে (কোনো রিফান্ড দেওয়া হবে না)। 🚫",
                "📌 যদি ম্যাচ ফুল না হয় পজিশন প্রাইস এডজাস্ট করা হবে।",
                "📌 ম্যাচে জয়েন করার সময় অবশ্যই আপনার গেম আইডির নাম সঠিকভাবে মিলিয়ে নেবেন। ➡️ গেম আইডির নাম ব্যতিত অন্য কিছু লিখে জয়েন করলে ম্যাচ খেলতে দেওয়া হবে না। 🚫",
                "📌 আপনি যে আইডি নিয়ে খেলবেন, সেই আইডির লেভেল কমপক্ষে ৪০ হতে হবে। ➡️ এর কম লেভেলের হলে আপনাকে ম্যাচ খেলতে দেওয়া হবে না। 🚫",
                "📌 Solo: একাই Custom Room-এ Join করতে পারবেন।",
                "📌 Duo / Squad: টিমের প্লেয়াররা আগে Group-এ একসাথে Join করে তারপর Custom Room-এ Join করবেন।",
                "📌 আলাদাভাবে Join হওয়ার কারণে টিমকে নিয়ে খেলতে না পারলে তার জন্য BATTLE ARENA কোনো Reward/Refund দেবে না। 🚫",
                "📌 ম্যাচ বা অ্যাপ সংক্রান্ত কোনো সমস্যার ক্ষেত্রে অবশ্যই ভিডিও বা স্পষ্ট প্রমাণ সংরক্ষণ করে রাখবেন। ➡️ প্রমাণ না থাকলে কোনো অভিযোগ গ্রহণ করা হবে না। 🚫",
                "📌 যদি আপনি নির্ধারিত সময়ের মধ্যে ম্যাচে ঢুকে দেখেন ${tournament.maxSlots} স্লট Full বা ম্যাচ ইতিমধ্যেই Playing হয়ে গেছে, ➡️ তখন ফোনের বর্তমান সময়সহ একটি ছোট ভিডিও রেকর্ড করবেন। ✅",
                "📌 Custom Room-এ প্রবেশ করার পর নেটওয়ার্ক সমস্যার কারণে ম্যাচে ঢুকতে না পারলে BATTLE ARENA দায়ী থাকবে না। 📶",
                "📌 নিজের জয়েন করা ম্যাচে বাইরের প্লেয়ার ঢুকিয়ে নিজেই কিল করলে অ্যাকাউন্টের সকল ব্যালেন্স কেটে নেওয়া হবে। ❗",
                "📌 ম্যাচের মধ্যে কোনো ধরনের Sniper / Vector বন্দুক এবং Female ক্যারেক্টার ব্যবহার করা নিষেধ। 🚫",
                "📌 ম্যাচ স্টার্ট হওয়ার ৫ মিনিট আগে রুম আইডি ও পাসওয়ার্ড পেয়ে যাবেন। 🔑",
            )
        }
    }

    fun rulesForTournament(tournament: Tournament): List<String> {
        if (isEFootballMode(tournament.modeId)) {
            return listOf(
                "📌 নির্ধারিত সময়ে ফ্রেন্ড ম্যাচ রুমে প্রবেশ করতে হবে; ৫ মিনিট আগে রুম আইডি ও পাসওয়ার্ড দেওয়া হবে। 🔑",
                "📌 ফেয়ার প্লে বজায় রাখুন — কোনো ধরনের ল্যাগ সুইচ, ব্যাক-আউট বা স্ক্রিপ্ট ব্যবহার করলে অ্যাকাউন্ট ব্যান হবে। 🚫",
                "📌 স্ট্যান্ডার্ড ম্যাচ টাইম ও এক্সট্রা টাইম / পেনাল্টি নিয়ম অনুযায়ী বিজয়ী নির্ধারিত হবে। ⚽",
                "📌 ম্যাচের ফলাফলের পূর্ণ স্ক্রিনশট বা রেকর্ডিং সংরক্ষণ করুন। ✅",
                "📌 ম্যাচ শেষ হওয়ার ১০-২০ মিনিটের মধ্যে অ্যাডমিন রেজাল্ট যাচাই করে উইনিং ব্যালেন্সে পুরস্কার প্রদান করবেন। 🏆",
            )
        }
        return listOf(
            "📌 যেই নাম্বার স্লটে জয়েন দিবে, কাস্টম রুমে ঠিক সেই নাম্বার স্লটেই থাকতে হবে — অন্য স্লটে বসলে বা স্লট পরিবর্তন করলে কিক দেওয়া হবে (কোনো রিফান্ড দেওয়া হবে না)। 🚫",
            "📌 যদি ম্যাচ ফুল না হয় পজিশন প্রাইস এডজাস্ট করা হবে",
            "📌 ম্যাচে জয়েন করার সময় অবশ্যই আপনার গেম আইডির নাম সঠিকভাবে মিলিয়ে নেবেন। ➡️ গেম আইডির নাম ব্যতিত অন্য কিছু লিখে জয়েন করলে ম্যাচ খেলতে দেওয়া হবে না। 🚫",
            "📌 আপনি যে আইডি নিয়ে খেলবেন, সেই আইডির লেভেল কমপক্ষে ৪০ হতে হবে। ➡️ এর কম লেভেলের হলে আপনাকে ম্যাচ খেলতে দেওয়া হবে না। 🚫",
            "📌 ম্যাচ বা অ্যাপ সংক্রান্ত কোনো সমস্যার ক্ষেত্রে অবশ্যই ভিডিও বা স্পষ্ট প্রমাণ সংরক্ষণ করে রাখবেন। ➡️ কারণ প্রমাণ ছাড়া আমরা সমস্যাটি যাচাই করতে পারি না, তাই প্রমাণ না থাকলে কোনো অভিযোগ গ্রহণ বা সমাধান করা হবে না। 🚫",
            "📌 যদি আপনি নির্ধারিত সময়ের মধ্যে ম্যাচে ঢুকে দেখেন ${tournament.maxSlots} স্লট Full বা ম্যাচ ইতিমধ্যেই playing হয়ে গেছে, ➡️ তখন আপনার ফোনের বর্তমান সময়সহ একটি ছোট ভিডিও রেকর্ড করবেন। এই ভিডিও আপনার ম্যাচ জয়েন করার সময় যাচাইয়ের জন্য আমাদের প্রয়োজন হবে। ✅ অন্যথায় সময় পার হলে রিফান্ড দেওয়া হবে না। 🚫",
            "📌 Custom Room-এ প্রবেশ করার পর ম্যাচ Start হওয়ার সময় কোনো কারণে আপনি যদি ম্যাচে প্রবেশ করতে না পারেন, ➡️ তাহলে তার জন্য BATTLE ARENA দায়ী থাকবে না, 🚫 কারণ এটি সাধারণত আপনার নেটওয়ার্ক সমস্যার কারণে হতে পারে। 📶",
            "📌 আপনি যদি নিজের জয়েন করা ম্যাচে বাইরের প্লেয়ার ঢুকিয়ে নিজেই কিল করেন, তাহলে আপনার অ্যাকাউন্ট এর সকল ব্যালেন্স কেটে নেওয়া হবে। ❗",
            "📌 ম্যাচের মধ্যে কোনো ধরনের Sniper বন্দুক ব্যবহার করা যাবে না। 🚫",
            "📌 ম্যাচের মধ্যে কোনো ধরনের Vector বন্দুক ব্যবহার করা যাবে না। 🚫",
            "📌 ম্যাচের ভিতরে ফিমেল ( মেয়ে ) ক্যারেক্টার ব্যবহার করা নিষেধ 🚫",
            "📌 BR ম্যাচের কোন প্লেয়ার যদি ৮ কিলের বেশি কিল করে তাহলে তাকে শুধুমাত্র ৮ কিলের টাকায় দেওয়া হবে। ✅",
            "📌 ম্যাচের মধ্যে কোনো ধরনের গাড়ি ব্যবহার করা যাবে না। 🚫 তবে আপনি যদি এমন কোনো কঠিন জোনে আটকে যান, সেখান থেকে হেঁটে বের হওয়া অসম্ভব, তাহলে সেখানে গাড়ি ব্যবহার করা যাবে - ✅ কিন্তু জোনে ঢোকার আগেই গাড়ি থেকে নেমে যেতে হবে। ✅",
            "📌 ম্যাচ চলাকালে কেউ যদি আমাদের উল্লেখিত রুলস ভঙ্গ করে আপনাকে কিল করে, তাহলে আপনি ইন-গেম থেকে বা রেকর্ড চালু থাকলে সেই ভিডিওটি সাপোর্ট-Helpline এ পাঠাবেন। আপনার সমস্যার সমাধান করা হবে। ✅",
            "📌 ম্যাচের মধ্যে কেউ কারও সাথে টিম আপ করলে, তাদের সবার অ্যাকাউন্টের ব্যালেন্স 0 করে দেওয়া হবে। ❗",
            "📌 ম্যাচের মধ্যে কেউ যদি হ্যাক বা অস্বাভাবিক কিছু ব্যবহার করে ধরা পড়ে, তাহলে তার অ্যাকাউন্টের সব ব্যালেন্সসহ অ্যাকাউন্টটি ব্যান করা হবে। 🚫",
            "📌 ম্যাচ চলাকালীন কোনো প্লেয়ার রুলস ভেঙে অন্য প্লেয়ারকে ড্যামেজ বা কিল করলে, ক্ষতিগ্রস্ত প্লেয়ারকে ইন-গেম থেকে ভিডিও প্রুফ নিয়ে জমা দিতে হবে; ✅ প্রুফ ছাড়া অভিযোগ গ্রহণযোগ্য হবে না। 🚫",
            "📌 একটি ম্যাচ শেষ হওয়ার ১০-২০ মিনিটের মধ্যে আপনার রেওয়ার্ড আপনার একাউন্টে এড হয়ে যাবে ✅",
            "📌 ম্যাচ স্টার্ট হওয়ার ৫ মিনিট আগে রুম আইডি ও পাসওয়ার্ড পেয়ে যাবেন। 🔑",
        )
    }
}
