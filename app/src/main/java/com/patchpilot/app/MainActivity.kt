package com.patchpilot.app

import android.Manifest
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.patchpilot.app.data.StorageManager
import com.patchpilot.app.ui.PatchPilotApp
import com.patchpilot.app.ui.theme.PatchPilotTheme

class MainActivity : FragmentActivity() {

    private var isAppLocked by mutableStateOf(false)
    private var lockEnabledInPrefs = false

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        requestHighestRefreshRate()

        val settings = StorageManager(this).loadSettings()
        applyScreenPrivacy(settings.screenPrivacyEnabled)
        lockEnabledInPrefs = settings.appLockEnabled
        if (lockEnabledInPrefs && canUseDeviceAuth()) {
            isAppLocked = true
            promptUnlock()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            PatchPilotTheme {
                PatchPilotApp(
                    isLocked = isAppLocked,
                    onRequestUnlock = { promptUnlock() },
                    onScreenPrivacyChanged = { enabled -> applyScreenPrivacy(enabled) },
                    onAppLockChanged = { enabled -> lockEnabledInPrefs = enabled }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        requestHighestRefreshRate()
    }

    override fun onStop() {
        super.onStop()
        if (lockEnabledInPrefs && canUseDeviceAuth()) {
            isAppLocked = true
        }
    }

    private fun requestHighestRefreshRate() {
        runCatching {
            val activeDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            } ?: return

            val currentMode = activeDisplay.mode
            val highestMode = activeDisplay.supportedModes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate }
                ?: activeDisplay.supportedModes.maxByOrNull { it.refreshRate }
                ?: return

            val params = window.attributes
            params.preferredDisplayModeId = highestMode.modeId
            params.preferredRefreshRate = highestMode.refreshRate
            window.attributes = params
        }
    }

    private fun applyScreenPrivacy(enabled: Boolean) {
        if (enabled) {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    private fun allowedAuthenticators(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        } else {
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        }
    }

    private fun canUseDeviceAuth(): Boolean {
        val manager = BiometricManager.from(this)
        return manager.canAuthenticate(allowedAuthenticators()) == BiometricManager.BIOMETRIC_SUCCESS
    }

    private fun promptUnlock() {
        if (!canUseDeviceAuth()) {
            isAppLocked = false
            return
        }
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    isAppLocked = false
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock PatchPilot")
            .setSubtitle("Verify your identity to access GitHub release controls")
            .setAllowedAuthenticators(allowedAuthenticators())
            .build()
        runCatching {
            prompt.authenticate(info)
        }.onFailure {
            isAppLocked = false
        }
    }
}
