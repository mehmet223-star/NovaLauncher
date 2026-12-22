package dev.nova.launcher.core.account

import kotlinx.serialization.Serializable

enum class AccountType { OFFLINE, MICROSOFT }

@Serializable
data class Account(
    val id: String,
    val username: String,
    val uuid: String,
    val type: AccountType,
    /** Sadece MICROSOFT. TODO: duz JSON yerine EncryptedSharedPreferences/Keystore. */
    val accessToken: String? = null,
)
