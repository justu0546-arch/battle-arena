package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.ui.theme.LocalArenaColors
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun isFirebaseReady(context: Context): Boolean = runCatching {
    FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
}.getOrDefault(false)

private fun resolveDefaultWebClientId(context: Context): String? = runCatching {
    context.getString(R.string.default_web_client_id).trim().takeIf { it.isNotBlank() }
}.getOrNull()

internal fun classifyGoogleSignInFailure(message: String?): String? {
    val raw = message?.trim().orEmpty()
    if (raw.isEmpty()) return null
    val lower = raw.lowercase()
    val explicitCancelPhrases = setOf(
        "canceled",
        "cancelled",
        "user canceled",
        "user cancelled",
        "user dismissed",
        "activity is cancelled by the user",
        "activity is cancelled by the user.",
        "the user canceled the operation.",
        "the user cancelled the operation.",
    )
    if (lower in explicitCancelPhrases) return null

    val isPlayServicesConfigOrSha1 =
        lower.contains("sha") ||
            lower.contains("developer") ||
            lower.contains("whitelisted") ||
            lower.contains("caller") ||
            lower.contains("fingerprint") ||
            lower.contains("28444") ||
            lower.contains("[16]") ||
            lower.contains("16:") ||
            lower.contains("status code 16") ||
            lower.contains("10:") ||
            lower.contains("status code 10") ||
            lower.contains("blocked") ||
            lower.contains("reauth") ||
            lower.contains("apiexception") ||
            lower.contains("oauth") ||
            lower.contains("matching credential")

    if (isPlayServicesConfigOrSha1) {
        return "গুগল সাইন-ইন কনফিগারেশন বা SHA-1 মিলছে না (${raw.take(120)})। GitHub Secrets-এ DEBUG_KEYSTORE_BASE64 যোগ করে নতুন APK বিল্ড করুন।"
    }

    val isNetworkIssue =
        lower.contains("network") ||
            lower.contains("timeout") ||
            lower.contains("timed out") ||
            lower.contains("unable to resolve host") ||
            lower.contains("7:")
    if (isNetworkIssue) {
        return "ইন্টারনেট বা Google Play Services কানেকশন পাওয়া যায়নি (${raw.take(90)})। নেটওয়ার্ক চেক করে আবার চেষ্টা করুন।"
    }

    return "সাইন-ইন সম্পন্ন হয়নি (${raw.take(120)})। আবার চেষ্টা করুন।"
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope,
): Job? {
    if (!isFirebaseReady(context)) {
        onUnauthenticated()
        return null
    }
    if (runCatching { Firebase.auth.currentUser }.getOrNull() != null) {
        onAuthSuccess()
        return null
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return null
    }
    val clientId = resolveDefaultWebClientId(context) ?: run {
        onUnauthenticated()
        return null
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    return scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

private suspend fun signInWithCredentialResult(
    credential: androidx.credentials.Credential,
): Result<Unit> {
    if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
        Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        return Result.success(Unit)
    }
    return Result.failure(IllegalStateException("Unexpected credential type returned."))
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {},
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context.")
        return
    }
    if (!isFirebaseReady(context)) {
        onAuthError("সার্ভার কনফিগারেশন পাওয়া যায়নি। অ্যাডমিনকে google-services.json যোগ করতে বলুন।")
        return
    }
    val clientId = resolveDefaultWebClientId(context) ?: run {
        onAuthError("Google Sign-In কনফিগারেশন (default_web_client_id) পাওয়া যায়নি। GitHub Secrets-এ GOOGLE_SERVICES_JSON যোগ করে APK বিল্ড করুন।")
        return
    }
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(GetSignInWithGoogleOption.Builder(serverClientId = clientId).build())
        .build()

    scope.launch {
        try {
            val cred = try {
                credentialManager.getCredential(activity, primaryRequest).credential
            } catch (primaryEx: NoCredentialException) {
                Log.w("Auth", "Primary Google button found no credential, trying GetGoogleIdOption fallback", primaryEx)
                val fallbackOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(fallbackOption)
                    .build()
                credentialManager.getCredential(activity, fallbackRequest).credential
            }
            val result = signInWithCredentialResult(cred)
            if (result.isSuccess) {
                onAuthSuccess()
            } else {
                onAuthError(result.exceptionOrNull()?.localizedMessage ?: "সাইন-ইন সম্পন্ন হয়নি।")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            val diagnostic = classifyGoogleSignInFailure(e.message)
            if (diagnostic != null) {
                onAuthError(diagnostic)
            } else {
                onAuthCancelled()
            }
        } catch (e: NoCredentialException) {
            Log.w("Auth", "No Google credentials found on device: ${e.message}", e)
            onAuthError("ফোনে Google অ্যাকাউন্ট পাওয়া যায়নি। ফোনের Settings -> Google-এ লগইন করে আবার চেষ্টা করুন।")
        } catch (e: GetCredentialException) {
            Log.e("Auth", "Google CredentialException", e)
            onAuthError(
                classifyGoogleSignInFailure(e.message)
                    ?: e.localizedMessage
                    ?: "গুগল সাইন-ইন সম্পন্ন হয়নি। আবার চেষ্টা করুন।",
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(
                classifyGoogleSignInFailure(e.message)
                    ?: e.localizedMessage
                    ?: "সাইন ইন সম্পন্ন হয়নি। ইন্টারনেট চেক করে আবার চেষ্টা করুন।",
            )
        }
    }
}

fun performSignOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {},
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                runCatching { Firebase.auth.signOut() }
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun GoogleSignInButton(
    label: String,
    isPrimary: Boolean,
    modifier: Modifier = Modifier,
    onBeforeSignIn: () -> Unit = {},
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelled: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { lazy(LazyThreadSafetyMode.NONE) { CredentialManager.create(context) } }
    var isLoading by remember { mutableStateOf(false) }
    val arenaColors = LocalArenaColors.current

    Button(
        onClick = {
            if (!isLoading) {
                onBeforeSignIn()
                isLoading = true
                onGoogleSignInClicked(
                    context = context,
                    credentialManager = credentialManager.value,
                    onAuthSuccess = {
                        isLoading = false
                        onAuthSuccess()
                    },
                    onAuthError = { msg ->
                        isLoading = false
                        onAuthError(msg)
                    },
                    scope = scope,
                    onAuthCancelled = {
                        isLoading = false
                        onAuthCancelled()
                    },
                )
            }
        },
        enabled = !isLoading,
        shape = RoundedCornerShape(14.dp),
        colors = if (isPrimary) {
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
            )
        } else {
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
            )
        },
        border = if (isPrimary) null else BorderStroke(1.dp, arenaColors.cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag(if (isPrimary) "primary_google_sign_in" else "continue_google_button"),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = if (isPrimary) Color.White else MaterialTheme.colorScheme.primary,
                strokeWidth = 2.dp,
            )
            Spacer(Modifier.width(10.dp))
            Text("Signing in...", style = MaterialTheme.typography.titleSmall)
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "G",
                    color = if (isPrimary) Color.White else Color(0xFF4285F4),
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
