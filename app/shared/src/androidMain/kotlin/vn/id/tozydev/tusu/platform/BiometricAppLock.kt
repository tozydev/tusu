package vn.id.tozydev.tusu.platform

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString
import vn.id.tozydev.tusu.domain.error.AppLockError
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.lock_biometric_title
import vn.id.tozydev.tusu.generated.resources.lock_biometric_use_pin

/** Fingerprint or face through BiometricPrompt; the PIN is the fallback, so no device credential. */
@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
class BiometricAppLock(private val context: Context, private val current: CurrentActivity) : AppLock {
    override suspend fun isAvailable(): Boolean =
        BiometricManager.from(context).canAuthenticate(BIOMETRIC_WEAK) ==
            BiometricManager.BIOMETRIC_SUCCESS

    override suspend fun authenticate(): Outcome<Unit, AppLockError> {
        if (!isAvailable()) return Outcome.Failure(AppLockError.Unavailable)
        val activity = current.activity ?: return Outcome.Failure(AppLockError.Unavailable)
        val info =
            BiometricPrompt.PromptInfo.Builder()
                .setTitle(getString(Res.string.lock_biometric_title))
                .setNegativeButtonText(getString(Res.string.lock_biometric_use_pin))
                .setAllowedAuthenticators(BIOMETRIC_WEAK)
                .build()
        return withContext(Dispatchers.Main) {
            suspendCancellableCoroutine { continuation ->
                val callback =
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(
                            result: BiometricPrompt.AuthenticationResult,
                        ) {
                            if (continuation.isActive) continuation.resume(Outcome.Success(Unit))
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                            if (continuation.isActive) {
                                continuation.resume(Outcome.Failure(errorCode.toAppLockError()))
                            }
                        }
                        // A single unrecognised finger is not final; the prompt lets the user try
                        // again, so onAuthenticationFailed has nothing to report.
                    }
                val prompt =
                    BiometricPrompt(activity, ContextCompat.getMainExecutor(context), callback)
                prompt.authenticate(info)
                continuation.invokeOnCancellation { prompt.cancelAuthentication() }
            }
        }
    }
}

private fun Int.toAppLockError(): AppLockError =
    when (this) {
        BiometricPrompt.ERROR_USER_CANCELED,
        BiometricPrompt.ERROR_NEGATIVE_BUTTON,
        BiometricPrompt.ERROR_CANCELED -> AppLockError.Cancelled
        BiometricPrompt.ERROR_HW_NOT_PRESENT,
        BiometricPrompt.ERROR_HW_UNAVAILABLE,
        BiometricPrompt.ERROR_NO_BIOMETRICS,
        BiometricPrompt.ERROR_NO_DEVICE_CREDENTIAL -> AppLockError.Unavailable
        else -> AppLockError.Failed
    }
