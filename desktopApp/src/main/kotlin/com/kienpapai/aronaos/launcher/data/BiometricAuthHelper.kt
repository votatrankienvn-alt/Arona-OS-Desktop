package com.kienpapai.aronaos.launcher.data

import android.content.Context
import com.kienpapai.aronaos.launcher.model.AuthMethod
import com.kienpapai.aronaos.launcher.model.BiometricAvailability

object BiometricAuthHelper {
    fun checkAvailability(context: Context, method: AuthMethod): BiometricAvailability =
        BiometricAvailability.Unavailable("Biometric sensor unavailable on Arona OS Desktop; use X.509 certificate or PIN/Password.")
}
