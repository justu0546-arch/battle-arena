package com.example.data

import com.example.data.model.PaymentChannel
import com.example.data.model.PaymentConfig
import com.example.data.model.PaymentVerificationMode

/** Shared TrxID normalization and validation helpers to keep global locks consistent. */
object TrxIdUtils {
    private val INVALID_CHARS = Regex("[^A-Z0-9_-]")

    fun normalize(raw: String): String =
        raw.trim().uppercase().replace(INVALID_CHARS, "").take(24)

    fun isValidFormat(cleanTrx: String): Boolean =
        cleanTrx.length in 6..24 && cleanTrx.toSet().size >= 3

    /** Composite key blocks reusing the same TrxID for the same amount while allowing different amounts. */
    fun buildLockKey(cleanTrx: String, amount: Long): String =
        if (amount > 0L) "${cleanTrx}_${amount}" else cleanTrx

    const val DUPLICATE_ERROR_BN = "এই অ্যামাউন্টে একই ট্রানজ্যাকশন আইডি ইতিমধ্যে ব্যবহার হয়েছে।"
}

data class PaymentVerificationRequest(
    val userId: String,
    val provider: String,
    val cleanTrxId: String,
    val amount: Long?,
    val invoiceId: String,
)

sealed interface PaymentVerificationResult {
    data class QueuedForManualApproval(
        val messageBn: String = "রিকোয়েস্ট জমা হয়েছে। অ্যাডমিন যাচাই করে ব্যালেন্স যোগ করবেন।",
    ) : PaymentVerificationResult

    data class WebhookReady(
        val endpointUrl: String,
        val messageBn: String,
    ) : PaymentVerificationResult

    data class Rejected(
        val reasonBn: String,
    ) : PaymentVerificationResult
}

/**
 * Extensible zero-trust payment verification contract.
 * Right now only manual Admin/Moderator approval credits user balances.
 * In the future, a verified merchant Cloud Function / server webhook can plug into
 * [RemoteWebhookPaymentVerifier] without ever shipping API secret keys inside the APK.
 */
interface PaymentVerifier {
    val mode: PaymentVerificationMode
    fun evaluateSubmission(request: PaymentVerificationRequest, config: PaymentConfig): PaymentVerificationResult
}

class ManualTrxVerifier : PaymentVerifier {
    override val mode: PaymentVerificationMode = PaymentVerificationMode.MANUAL_ADMIN

    override fun evaluateSubmission(
        request: PaymentVerificationRequest,
        config: PaymentConfig,
    ): PaymentVerificationResult {
        if (!TrxIdUtils.isValidFormat(request.cleanTrxId)) {
            return PaymentVerificationResult.Rejected(
                "সঠিক ট্রানজেকশন আইডি (TrxID) লিখুন (৬–২৪ অক্ষর, যেমন: BKD94A7X2Q)।"
            )
        }
        return PaymentVerificationResult.QueuedForManualApproval()
    }
}

class RemoteWebhookPaymentVerifier : PaymentVerifier {
    override val mode: PaymentVerificationMode = PaymentVerificationMode.WEBHOOK_API

    override fun evaluateSubmission(
        request: PaymentVerificationRequest,
        config: PaymentConfig,
    ): PaymentVerificationResult {
        if (!TrxIdUtils.isValidFormat(request.cleanTrxId)) {
            return PaymentVerificationResult.Rejected(
                "সঠিক ট্রানজেকশন আইডি (TrxID) লিখুন (৬–২৪ অক্ষর, যেমন: BKD94A7X2Q)।"
            )
        }
        val endpoint = config.webhookEndpointUrl.trim()
        if (!isSafeHttpsEndpoint(endpoint)) {
            return PaymentVerificationResult.QueuedForManualApproval(
                "সুরক্ষিত HTTPS ওয়েবহুক সেট করা নেই—তাই ম্যানুয়াল অ্যাডমিন যাচাইয়ের জন্য কিউতে রাখা হয়েছে।"
            )
        }
        val channel = PaymentChannel.entries.firstOrNull {
            it.displayName.equals(request.provider.trim(), ignoreCase = true) ||
                it.name.equals(request.provider.trim(), ignoreCase = true)
        } ?: PaymentChannel.BKASH
        if (!config.isAutoEnabled(channel)) {
            return PaymentVerificationResult.QueuedForManualApproval(
                "${channel.displayName} অটো-পে বর্তমানে বন্ধ—অ্যাডমিন ম্যানুয়ালি যাচাই করবেন।"
            )
        }
        // Zero-trust rule: even with a configured endpoint, the Android client never self-credits.
        // The backend server / Cloud Function must verify with the merchant API and credit via Admin SDK.
        return PaymentVerificationResult.WebhookReady(
            endpointUrl = endpoint,
            messageBn = "রিকোয়েস্ট নিরাপদে কিউতে আছে; ভেরিফাইড সার্ভার/অ্যাডমিন কনফার্ম করলে ব্যালেন্স যোগ হবে।",
        )
    }

    companion object {
        fun isSafeHttpsEndpoint(url: String): Boolean {
            val trimmed = url.trim()
            if (trimmed.isEmpty()) return false
            if (!trimmed.startsWith("https://", ignoreCase = true)) return false
            val host = trimmed.removePrefix("https://").removePrefix("HTTPS://").substringBefore("/").substringBefore("?")
            return host.contains(".") && !host.contains(" ") && host.length >= 4 && trimmed.length <= 240
        }
    }
}
