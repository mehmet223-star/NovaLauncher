package dev.nova.launcher.ui.accounts

import androidx.lifecycle.ViewModel
import dev.nova.launcher.core.account.AccountRepository
import dev.nova.launcher.core.account.AccountStoreData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AccountsViewModel(private val repo: AccountRepository) : ViewModel() {
    val accounts: StateFlow<AccountStoreData> = repo.state

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun addOffline(name: String) {
        _error.value = repo.addOffline(name).exceptionOrNull()?.message
    }

    fun select(id: String) = repo.select(id)
    fun remove(id: String) = repo.remove(id)
}
