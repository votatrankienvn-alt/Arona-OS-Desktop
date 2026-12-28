package android.security.keystore

import java.security.spec.AlgorithmParameterSpec

object KeyProperties {
    const val KEY_ALGORITHM_RSA = "RSA"
    const val KEY_ALGORITHM_EC = "EC"
    const val PURPOSE_SIGN = 4
    const val PURPOSE_VERIFY = 8
    const val DIGEST_SHA256 = "SHA-256"
    const val SIGNATURE_PADDING_RSA_PKCS1 = "PKCS1"
}

class KeyGenParameterSpec private constructor() : AlgorithmParameterSpec {
    class Builder(private val alias: String, private val purposes: Int) {
        fun setAlgorithmParameterSpec(spec: AlgorithmParameterSpec) = this
        fun setDigests(vararg digests: String) = this
        fun setSignaturePaddings(vararg paddings: String) = this
        fun setKeySize(keySize: Int) = this
        fun build(): KeyGenParameterSpec = KeyGenParameterSpec()
    }
}
