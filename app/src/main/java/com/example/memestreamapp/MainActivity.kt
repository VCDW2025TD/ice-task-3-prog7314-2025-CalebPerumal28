package com.example.memestreamapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.memestreamapp.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.example.memestreamapp.data.prefs.UserPrefs
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController



class MainActivity : AppCompatActivity() {
    private lateinit var vb: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // If user not logged in, finish and let LoginActivity handle it
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            finish()
            return
        }

        // Optional biometric gate
        if (UserPrefs.isBiometricEnabled(this) && canUseBiometrics()) {
            showBiometric {
                // on success → continue
                initUi()
            }
        } else {
            // First time: ask once after login to enable biometrics
            if (canUseBiometrics() && !UserPrefs.isBiometricEnabled(this)) {
                showBiometric {
                    UserPrefs.setBiometricEnabled(this, true)
                    initUi()
                }
            } else {
                initUi()
            }
        }
    }

    private fun initUi() {
        vb = ActivityMainBinding.inflate(layoutInflater)
        setContentView(vb.root)
        val navController = findNavController(R.id.nav_host_fragment)
        vb.bottomNav.setupWithNavController(navController)
    }

    private fun canUseBiometrics(): Boolean {
        val bm = BiometricManager.from(this)
        return bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
                BiometricManager.BIOMETRIC_SUCCESS
    }


    private fun showBiometric(onSuccess: () -> Unit) {
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }
        })
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock MemeStream")
            .setSubtitle("Confirm it’s you")
            .setNegativeButtonText("Cancel")
            .build()
        prompt.authenticate(info)
    }
}
