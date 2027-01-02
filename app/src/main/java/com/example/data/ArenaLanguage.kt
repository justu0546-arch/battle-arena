package com.example.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import com.example.data.model.BottomNavTab
import com.example.data.model.MatchDealStatus
import com.example.data.model.PaymentChannel
import com.example.data.model.PlayerReportStatus
import com.example.data.model.TxStatus
import com.example.data.model.TxType

enum class ArenaLanguage(val code: String) {
    BN("bn"),
    EN("en"),
    ;

    companion object {
        fun fromCode(raw: String?): ArenaLanguage =
            if (raw?.trim().equals("en", ignoreCase = true)) EN else BN
    }
}

val LocalArenaLanguage = compositionLocalOf { ArenaLanguage.BN }

@Composable
fun arenaStr(bn: String, en: String): String =
    if (LocalArenaLanguage.current == ArenaLanguage.EN) en else bn

fun arenaText(language: ArenaLanguage, bn: String, en: String): String =
    if (language == ArenaLanguage.EN) en else bn

fun BottomNavTab.localizedLabel(language: ArenaLanguage): String = when (this) {
    BottomNavTab.SHOP -> arenaText(language, "শপ", "Shop")
    BottomNavTab.HOME -> arenaText(language, "হোম", "Home")
    BottomNavTab.PROFILE -> arenaText(language, "প্রোফাইল", "Profile")
}

fun TxType.localizedLabel(language: ArenaLanguage): String = when (this) {
    TxType.DEPOSIT -> arenaText(language, "ডিপোজিট", "Deposit")
    TxType.WITHDRAWAL -> arenaText(language, "উইথড্র", "Withdrawal")
    TxType.ENTRY_FEE -> arenaText(language, "এন্ট্রি ফি", "Entry Fee")
    TxType.WINNING -> arenaText(language, "উইনিং", "Winning")
    TxType.REFERRAL -> arenaText(language, "রেফারেল", "Referral")
    TxType.TRANSFER -> arenaText(language, "ট্রান্সফার", "Transfer")
    TxType.REFUND -> arenaText(language, "রিফান্ড", "Refund")
}

fun TxStatus.localizedLabel(language: ArenaLanguage): String = when (this) {
    TxStatus.PENDING -> arenaText(language, "অপেক্ষমাণ", "Pending")
    TxStatus.COMPLETED -> arenaText(language, "অনুমোদিত", "Completed")
    TxStatus.REJECTED -> arenaText(language, "বাতিল", "Rejected")
}

fun MatchDealStatus.localizedLabel(language: ArenaLanguage): String = when (this) {
    MatchDealStatus.PENDING_INVITE -> arenaText(language, "ইনভাইট বাকি", "Pending Invite")
    MatchDealStatus.OPEN -> arenaText(language, "ওপেন", "Open")
    MatchDealStatus.NEGOTIATING -> arenaText(language, "প্রাইভেট রুম", "Private Room")
    MatchDealStatus.ADMIN_REVIEW -> arenaText(language, "অ্যাডমিন রিভিউ", "Admin Review")
    MatchDealStatus.SCHEDULED -> arenaText(language, "রুম ফিক্সড", "Room Ready")
    MatchDealStatus.SETTLED -> arenaText(language, "সম্পন্ন", "Settled")
    MatchDealStatus.CANCELLED -> arenaText(language, "বাতিল", "Cancelled")
    MatchDealStatus.REFUNDED -> arenaText(language, "রিফান্ড", "Refunded")
}

fun PlayerReportStatus.localizedLabel(language: ArenaLanguage): String = when (this) {
    PlayerReportStatus.OPEN -> arenaText(language, "রিভিউ বাকি", "Pending Review")
    PlayerReportStatus.REVIEWED -> arenaText(language, "দেখা হয়েছে", "Reviewed")
    PlayerReportStatus.ACTION_TAKEN -> arenaText(language, "অ্যাকশন নেওয়া হয়েছে", "Action Taken")
    PlayerReportStatus.DISMISSED -> arenaText(language, "বাতিল", "Dismissed")
}

fun PaymentChannel.localizedName(language: ArenaLanguage): String =
    if (language == ArenaLanguage.EN) displayName else banglaName

/**
 * Translates ViewModel/Repository toast, alert, and error strings into English when
 * the app is in English mode, preserving dynamic codes, amounts, and player tags.
 */
object ArenaToastLocalizer {
    private val exactPairs: Map<String, String> = mapOf(
        "প্রোফাইল লোড হচ্ছে, অনুগ্রহ করে একটু অপেক্ষা করুন।" to "Loading your profile, please wait a moment.",
        "প্রোফাইল লোড হয়নি। একটু অপেক্ষা করুন।" to "Profile is still loading. Please wait.",
        "ভিডিও লিঙ্ক ওপেন করা যায়নি।" to "Could not open video link.",
        "সঠিক ভিডিও লিঙ্ক পাওয়া যায়নি।" to "Valid video link not found.",
        "মেসেজ পাঠানো যায়নি।" to "Could not send message.",
        "প্রাইভেট মেসেজ পাঠানো যায়নি।" to "Could not send private message.",
        "ইনভাইট বাতিল করা হয়েছে।" to "Challenge invite declined.",
        "ইনভাইট আপডেট করা যায়নি।" to "Could not update invite.",
        "ম্যাচ সেটিংস আপডেট হয়েছে! দুজনকে আবার কনফার্ম করতে হবে।" to "Match settings updated! Both players must confirm again.",
        "আপনার সম্মতি সেভ হয়েছে! অপোনেন্ট কনফার্ম করলেই দুজনের টাকা কেটে ম্যাচ লক হবে।" to "Approval saved! Once your opponent confirms, balances deduct and match locks.",
        "অ্যাপ্রুভ করা যায়নি।" to "Could not approve match deal.",
        "ভিডিও রিপোর্ট জমা হয়েছে! অ্যাডমিন শীঘ্রই রিভিউ করবেন।" to "Video report submitted! Admin will review it shortly.",
        "রিপোর্ট পাঠানো যায়নি।" to "Could not submit video report.",
        "রিপোর্ট ও ভিডিও মুছে ফেলা হয়েছে।" to "Report and video deleted.",
        "স্ক্রিনশট প্রুফ মুছে ফেলা হয়েছে।" to "Match proof deleted.",
        "সব স্ক্রিনশট প্রুফ সফলভাবে রিসেট করা হয়েছে!" to "All match proofs reset successfully!",
        "২৪ ঘণ্টার পুরোনো কোনো স্ক্রিনশট পাওয়া যায়নি।" to "No expired match proofs older than 24h found.",
        "পুরনো স্ক্রিনশট ডিলিট করা যায়নি।" to "Could not delete expired proofs.",
        "Game ID Name সেভ হয়েছে!" to "Game ID Name saved!",
        "ই-স্পোর্টস শপ অ্যালার্ট চালু হয়েছে।" to "Esports Shop launch alerts enabled.",
        "শপ অ্যালার্ট বন্ধ করা হয়েছে।" to "Shop alerts turned off.",
        "ম্যাচ নোটিফিকেশন চালু হয়েছে!" to "Match alerts enabled!",
        "ম্যাচ নোটিফিকেশন বন্ধ করা হয়েছে।" to "Match alerts disabled.",
        "পেমেন্ট যাচাই করা যায়নি। সঠিক TrxID দিন।" to "Could not verify payment. Please enter a valid TrxID.",
        "উইথড্র রিকোয়েস্ট পাঠানো হয়েছে! অ্যাডমিন পেমেন্ট পাঠিয়ে দেবেন।" to "Withdrawal request submitted! Admin will process payout.",
        "সাপোর্টে মেসেজ পাঠানো হয়েছে।" to "Support message sent.",
        "মোডের প্রাইজ ও এন্ট্রি ফি সেটআপ সেভ হয়েছে!" to "Mode prize & entry fee setup saved!",
        "রুম আইডি কপি হয়েছে!" to "Room ID copied!",
        "রুম পাসওয়ার্ড কপি হয়েছে!" to "Room Password copied!",
        "পাসওয়ার্ড কপি হয়েছে!" to "Password copied!",
        "Password কপি হয়েছে" to "Password copied!",
        "লগইন পপআপ সাপোর্ট করতে ব্যর্থ হয়েছে।" to "Could not launch Google Sign-In prompt.",
        "টুর্নামেন্ট পাওয়া যায়নি।" to "Tournament not found.",
        "আপনার অ্যাকাউন্ট সাসপেন্ড করা হয়েছে, ম্যাচে জয়েন করা যাবে না।" to "Your account is suspended and cannot join matches.",
        "এই ম্যাচের রেজিস্ট্রেশন ইতিমধ্যে বন্ধ হয়ে গেছে।" to "Registration for this match is already closed.",
        "ভিডিও যাচাই করা যায়নি।" to "Could not inspect selected video.",
        "স্ক্রিনশট প্রসেস করা যায়নি।" to "Could not process screenshot.",
        "স্ক্রিনশট জমা দেওয়া গেছে!" to "Match proof screenshot submitted!",
        "সাইন-ইন বাতিল হয়েছে। আবার চেষ্টা করতে উপরে ট্যাপ করুন।" to "Sign-in cancelled. Tap above to try again.",
        "সঠিক ১৫ সেকেন্ড বা ২০ MB-এর ভিডিও সিলেক্ট করুন।" to "Select a video up to 20 MB.",
        "অনুগ্রহ করে আগে ম্যাচ আইডি ও অভিযোগের ধরন নির্বাচন করুন।" to "Please select a match ID and report reason first.",
    )

    fun localize(raw: String, language: ArenaLanguage): String {
        if (language == ArenaLanguage.BN || raw.isBlank()) return raw
        exactPairs[raw]?.let { return it }

        // Dynamic pattern translations while keeping IDs/codes/amounts intact
        Regex("""^(.+)-কে প্রাইভেট ১v১ চ্যালেঞ্জ পাঠানো হয়েছে!$""").matchEntire(raw)?.let { m ->
            return "Private 1v1 challenge sent to ${m.groupValues[1]}!"
        }
        Regex("""^চ্যালেঞ্জ গ্রহণ হয়েছে! প্রাইভেট রুম #(.+) খোলা হয়েছে।$""").matchEntire(raw)?.let { m ->
            return "Challenge accepted! Private room #${m.groupValues[1]} opened."
        }
        Regex("""^ম্যাচ #(.+) ক্রিয়েট হয়েছে! দুজনের অ্যাকাউন্ট থেকে টাকা কাটা হয়েছে ও অ্যাডমিনের কাছে পাসওয়ার্ড নোটিফিকেশন গেছে।$""").matchEntire(raw)?.let { m ->
            return "Match #${m.groupValues[1]} created! Entry fees deducted from both wallets & admin notified for room password."
        }
        Regex("""^ডিল #(.+) অ্যাপ্রুভ ও রুম পাসওয়ার্ড পাঠানো হয়েছে! \(প্রাইজ ৳(\d+)\)$""").matchEntire(raw)?.let { m ->
            return "Deal #${m.groupValues[1]} approved & room password sent! (Prize ৳${m.groupValues[2]})"
        }
        Regex("""^বিজয়ী (.+)-কে ৳(\d+) দেওয়া হয়েছে এবং ডিল বোর্ড থেকে মুছে ফেলা হয়েছে!$""").matchEntire(raw)?.let { m ->
            return "Awarded ৳${m.groupValues[2]} to winner ${m.groupValues[1]} and cleared deal from board!"
        }
        Regex("""^ডিল #(.+) রিফান্ড ও ডিল বোর্ড থেকে মুছে ফেলা হয়েছে।$""").matchEntire(raw)?.let { m ->
            return "Deal #${m.groupValues[1]} refunded and cleared from board."
        }
        Regex("""^স্ক্রিনশট অনুমোদিত! (.+)-এর উইনিং ব্যালেন্সে ৳(\d+) যোগ হয়েছে।$""").matchEntire(raw)?.let { m ->
            return "Proof approved! Added ৳${m.groupValues[2]} to ${m.groupValues[1]}'s winning balance."
        }
        Regex("""^⚡ ভেরিফাইড (.+) TrxID! আপনার ওয়ালেটে ৳(\d+) যোগ হয়েছে!$""").matchEntire(raw)?.let { m ->
            return "⚡ Verified ${m.groupValues[1]} TrxID! ৳${m.groupValues[2]} added to your wallet!"
        }
        Regex("""^TrxID (.+) যাচাইয়ের জন্য পাঠানো হয়েছে। অ্যাডমিন কনফার্ম করলেই ব্যালেন্স যোগ হবে।$""").matchEntire(raw)?.let { m ->
            return "TrxID ${m.groupValues[1]} submitted for verification. Balance credits once confirmed."
        }
        Regex("""^উইনিং থেকে ডিপোজিট ব্যালেন্সে ৳(\d+) ট্রান্সফার হয়েছে!$""").matchEntire(raw)?.let { m ->
            return "Transferred ৳${m.groupValues[1]} from Winning to Deposit balance!"
        }
        Regex("""^ম্যাচ #(.+)-এ জয়েন সম্পন্ন! সতর্কতা: (.+)$""").matchEntire(raw)?.let { m ->
            return "Joined Match #${m.groupValues[1]}! সতর্কতা: ${m.groupValues[2]}"
        }
        Regex("""^গেম আইডি নাম (.+) কপি হয়েছে!$""").matchEntire(raw)?.let { m ->
            return "Game ID Name ${m.groupValues[1]} copied!"
        }
        Regex("""^রেফার(?:েল)? কোড (.+) কপি হয়েছে!$""").matchEntire(raw)?.let { m ->
            return "Referral code ${m.groupValues[1]} copied!"
        }
        Regex("""^Room ID কপি হয়েছে: (.+)$""").matchEntire(raw)?.let { m ->
            return "Room ID copied: ${m.groupValues[1]}"
        }
        Regex("""^রুম আইডি (.+) কপি হয়েছে!$""").matchEntire(raw)?.let { m ->
            return "Room ID ${m.groupValues[1]} copied!"
        }
        Regex("""^(.+) নাম্বার কপি হয়েছে!$""").matchEntire(raw)?.let { m ->
            return "${m.groupValues[1]} number copied!"
        }
        Regex("""^পরিমাণ ৳(\d+) কপি হয়েছে!$""").matchEntire(raw)?.let { m ->
            return "Amount ৳${m.groupValues[1]} copied!"
        }
        Regex("""^ম্যাচে আর মাত্র (\d+)টি স্লট খালি আছে।$""").matchEntire(raw)?.let { m ->
            return "Only ${m.groupValues[1]} slot(s) remaining in this match."
        }
        Regex("""^আপনি ইতিমধ্যেই ম্যাচ #(.+)-এ জয়েন করেছেন।$""").matchEntire(raw)?.let { m ->
            return "You have already joined Match #${m.groupValues[1]}."
        }
        Regex("""^পর্যাপ্ত ব্যালেন্স নেই \(ব্যবহারযোগ্য ৳(\d+)\)। জয়েন করতে আরও ৳(\d+) যোগ করুন।$""").matchEntire(raw)?.let { m ->
            return "Insufficient balance (Available ৳${m.groupValues[1]}). Add ৳${m.groupValues[2]} to join."
        }
        Regex("""^আপনার অ্যাকাউন্টে পর্যাপ্ত ব্যালেন্স নেই \(প্রয়োজন ৳(\d+), বর্তমান ব্যালেন্স ৳(\d+)\)। চ্যালেঞ্জ পাঠাতে আগে ওয়ালেটে ডিপোজিট করুন।$""").matchEntire(raw)?.let { m ->
            return "Insufficient balance (Required ৳${m.groupValues[1]}, Current ৳${m.groupValues[2]}). Please deposit to your wallet before sending a challenge."
        }
        Regex("""^২৪ ঘণ্টার পুরোনো (\d+)টি ভিডিও রিপোর্ট অটো-ডিলিট হয়েছে।$""").matchEntire(raw)?.let { m ->
            return "Auto-deleted ${m.groupValues[1]} expired video report(s) older than 24h."
        }
        Regex("""^২৪ ঘণ্টার পুরনো (\d+) টি স্ক্রিনশট অটো-ডিলিট হয়েছে।$""").matchEntire(raw)?.let { m ->
            return "Auto-deleted ${m.groupValues[1]} expired proof(s) older than 24h."
        }
        Regex("""^রিপোর্ট স্ট্যাটাস আপডেট হয়েছে: (.+)$""").matchEntire(raw)?.let { m ->
            return "Report status updated: ${m.groupValues[1]}"
        }
        if (raw.contains("TrxID") && raw.contains("ব্যবহৃত")) {
            return "This TrxID has already been used. Duplicate TrxID is not allowed."
        }
        if (raw.contains("ডাউনলোড হয়েছে:") || raw.contains("সেভ হয়েছে:")) {
            return raw.replace("ভিডিও ডাউনলোড হয়েছে:", "Video saved:")
        }
        return raw
    }
}
