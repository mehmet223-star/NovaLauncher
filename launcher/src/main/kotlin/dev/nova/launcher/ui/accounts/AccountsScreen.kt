package dev.nova.launcher.ui.accounts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.nova.launcher.core.account.AccountType
import dev.nova.launcher.ui.theme.NovaColors

@Composable
fun AccountsScreen(vm: AccountsViewModel, onBack: () -> Unit) {
    val data by vm.accounts.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().background(NovaColors.Bg).statusBarsPadding().navigationBarsPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri") }
            Text("Hesaplar", style = MaterialTheme.typography.headlineSmall)
        }

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(data.accounts, key = { it.id }) { a ->
                Row(
                    Modifier.fillMaxWidth()
                        .background(NovaColors.Surface, RoundedCornerShape(14.dp))
                        .clickable { vm.select(a.id) }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = a.id == data.selectedId, onClick = { vm.select(a.id) })
                    Column(Modifier.weight(1f)) {
                        Text(a.username)
                        Text(
                            if (a.type == AccountType.OFFLINE) "Cevrimdisi" else "Microsoft",
                            color = NovaColors.TextDim, style = MaterialTheme.typography.labelSmall,
                        )
                    }
                    IconButton(onClick = { vm.remove(a.id) }) { Icon(Icons.Default.Delete, "Sil", tint = NovaColors.Error) }
                }
            }
        }

        OutlinedTextField(
            value = name, onValueChange = { name = it },
            label = { Text("Cevrimdisi kullanici adi") },
            singleLine = true, isError = error != null,
            supportingText = { error?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = { vm.addOffline(name); if (vm.error.value == null) name = "" }, Modifier.fillMaxWidth()) {
            Text("Cevrimdisi hesap ekle")
        }
        // TODO: MicrosoftAuthProvider baglaninca etkinlestir.
        OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
            Text("Microsoft ile giris (yakinda)")
        }
    }
}
