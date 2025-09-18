package com.example.memestreamapp

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

// Change this to extend Fragment
class BiometricAuthHelper : Fragment() {

    // Properties for callbacks
    private var onAuthSuccess: (() -> Unit)? = null
    private var onAuthError: ((errorCode: Int, errString: CharSequence) -> Unit)? = null
    private var onAuthFailed: (() -> Unit)? = null

    // Method to set up the callbacks
    fun setAuthenticationCallbacks(
        onSuccess: () -> Unit,
        onError: (errorCode: Int, errString: CharSequence) -> Unit,
        onFailed: () -> Unit
    ) {
        this.onAuthSuccess = onSuccess
        this.onAuthError = onError
        this.onAuthFailed = onFailed
    }

    // Check if biometric authentication is available and enrolled
    fun canAuthenticateWithBiometrics(): Boolean {
        val biometricManager = BiometricManager.from(requireActivity())
        return when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS -> true
            else -> false
        }
    }

    // Show the biometric authentication prompt
    fun showBiometricPrompt() {
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Biometric Login")
            .setSubtitle("Log in using your fingerprint or face.")
            .setNegativeButtonText("Use account password")
            .build()

        val biometricPrompt = BiometricPrompt(
            this, // Use 'this' as the fragment instance
            ContextCompat.getMainExecutor(requireActivity()),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    onAuthError?.invoke(errorCode, errString)
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onAuthSuccess?.invoke()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    onAuthFailed?.invoke()
                }
            })

        biometricPrompt.authenticate(promptInfo)
    }

    // You can remove the constructor and use a factory method with arguments if needed
    companion object {
        fun newInstance(): BiometricAuthHelper = BiometricAuthHelper()
    }
}