package dev.nova.launcher.core.account

import dev.nova.launcher.core.storage.JsonStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import java.io.File
import java.util.UUID

@Serializable
data class AccountStoreData(
    val accounts: List<Account> = emptyList(),
    val selectedId: String? = null,
)

/**
 * TODO(Microsoft): MS OAuth (device code flow) -> Xbox Live -> XSTS -> Minecraft
 * services akisi burada [MicrosoftAuthProvider] arkasina yazilacak. Cevrimdisi
 * hesap sadece yerel/LAN ve cevrimdisi sunucular icindir.
 */
interface MicrosoftAuthProvider {
    suspend fun signIn(): Result<Account>
    suspend fun refresh(account: Account): Result<Account>
}

class AccountRepository(rootDir: File) {
    private val store = JsonStore(
        File(rootDir, "accounts.json"), AccountStoreData.serializer(), AccountStoreData(),
    )
    private val _state = MutableStateFlow(store.read())
    val state: StateFlow<AccountStoreData> = _state.asStateFlow()

    private fun commit(d: AccountStoreData) {
        store.write(d)
        _state.value = d
    }

    fun addOffline(name: String): Result<Account> {
        val n = name.trim()
        if (!Regex("^[A-Za-z0-9_]{3,16}$").matches(n))
            return Result.failure(IllegalArgumentException("Kullanici adi 3-16 karakter (harf, rakam, _) olmali"))
        val uuid = UUID.nameUUIDFromBytes("OfflinePlayer:$n".toByteArray()).toString()
        val acc = Account(UUID.randomUUID().toString(), n, uuid, AccountType.OFFLINE)
        val cur = _state.value
        commit(cur.copy(accounts = cur.accounts + acc, selectedId = cur.selectedId ?: acc.id))
        return Result.success(acc)
    }

    fun select(id: String) = commit(_state.value.copy(selectedId = id))

    fun remove(id: String) {
        val cur = _state.value
        val list = cur.accounts.filterNot { it.id == id }
        commit(cur.copy(accounts = list, selectedId = cur.selectedId.takeIf { it != id } ?: list.firstOrNull()?.id))
    }
}
