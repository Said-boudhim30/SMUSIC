package com.example.core

/**
 * Immutable application and owner identity constants.
 * These values cannot be overridden by persisted state, backups, or remote metadata.
 */
object AppIdentity {
    const val APP_NAME: String = "SMUSIC"
    const val OWNER_NAME: String = "SAID BOUDHIM"
    const val OWNER_EMAIL: String = "saidboudhim0@gmail.com"
    const val VERSION_NAME: String = "1.0"
    const val PACKAGE_ID: String = "com.aistudio.smusic.sbkmpq"

    fun verifyImmutableIdentity(): Boolean {
        return APP_NAME == "SMUSIC" &&
            OWNER_NAME == "SAID BOUDHIM" &&
            OWNER_EMAIL == "saidboudhim0@gmail.com"
    }
}
