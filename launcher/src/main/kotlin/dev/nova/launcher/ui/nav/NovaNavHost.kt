package dev.nova.launcher.ui.nav

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.nova.launcher.AppContainer
import dev.nova.launcher.ui.accounts.AccountsScreen
import dev.nova.launcher.ui.accounts.AccountsViewModel
import dev.nova.launcher.ui.home.HomeScreen
import dev.nova.launcher.ui.home.HomeViewModel

private object Routes {
    const val HOME = "home"
    const val ACCOUNTS = "accounts"
}

inline fun <reified T : ViewModel> vmFactory(crossinline build: () -> T) =
    object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <V : ViewModel> create(modelClass: Class<V>): V = build() as V
    }

@Composable
fun NovaNavHost(container: AppContainer) {
    val nav = rememberNavController()
    NavHost(nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            val vm: HomeViewModel = viewModel(factory = vmFactory { HomeViewModel(container) })
            HomeScreen(vm, onOpenAccounts = { nav.navigate(Routes.ACCOUNTS) })
        }
        composable(Routes.ACCOUNTS) {
            val vm: AccountsViewModel = viewModel(factory = vmFactory { AccountsViewModel(container.accounts) })
            AccountsScreen(vm, onBack = { nav.popBackStack() })
        }
    }
}
