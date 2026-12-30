package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import java.security.MessageDigest

/**
 * Generates a Play-Policy-compliant, permissionless SHA-256 device fingerprint derived from
 * Android's app-signing-key-scoped ANDROID_ID so banned devices cannot re-register new accounts
 * without ever collecting IMEI, MAC address, or any sensitive hardware identifier.
 */
object DeviceIdentity {
    private const val SALT = "battle_arena_device_guard_v1"

    @SuppressLint("HardwareIds")
    fun computeDeviceKey(context: Context): String {
        val rawId = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        }.getOrNull().orEmpty().trim()
        if (rawId.isEmpty() || rawId == "9774d56d682e549c") return ""
        return hashDeviceKey(rawId)
    }

    internal fun hashDeviceKey(rawId: String): String {
        val clean = rawId.trim()
        if (clean.isEmpty()) return ""
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$SALT:$clean".toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }.take(40)
        return "dev_$hex"
    }

    const val DEVICE_BANNED_MESSAGE_BN =
        "এই ডিভাইসটি ব্যান করা হয়েছে। এই ফোন দিয়ে নতুন অ্যাকাউন্ট খোলা বা লগইন করা যাবে না।"
}
