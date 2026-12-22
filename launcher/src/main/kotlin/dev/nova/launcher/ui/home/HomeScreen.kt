package dev.nova.launcher.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.nova.launcher.core.engine.EngineState
import dev.nova.launcher.core.engine.RendererType
import dev.nova.launcher.ui.console.ConsolePanel
import dev.nova.launcher.ui.theme.NovaColors

@Composable
fun HomeScreen(vm: HomeViewModel, onOpenAccounts: () -> Unit) {
    val s by vm.ui.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NovaColors.Bg, Color0F1722)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Ust cubuk
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("NOVA", style = MaterialTheme.typography.headlineMedium, color = NovaColors.Accent)
            Spacer(Modifier.weight(1f))
            Row(
                Modifier.clickable(onClick = onOpenAccounts)
                    .background(NovaColors.SurfaceHi, RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.AccountCircle, null, tint = NovaColors.Accent)
                Spacer(Modifier.padding(3.dp))
                Text(s.account?.username ?: "Hesap ekle")
            }
        }

        // Ayar karti
        Card(colors = CardDefaults.cardColors(containerColor = NovaColors.Surface), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                NovaDropdown(
                    label = "Profil",
                    value = s.selected?.name ?: "Profil yok",
                    options = s.profiles,
                    optionLabel = { it.name },
                    onSelect = { vm.selectProfile(it.id) },
                )
                s.selected?.let { p ->
                    var ram by remember(p.id, p.ramMb) { mutableFloatStateOf(p.ramMb.toFloat()) }
                    Text("RAM: ${ram.toInt()} MB", style = MaterialTheme.typography.labelMedium, color = NovaColors.TextDim)
                    Slider(
                        value = ram,
                        onValueChange = { ram = (it / 128).toInt() * 128f },
                        onValueChangeFinished = { vm.setRam(ram.toInt()) },
                        valueRange = 512f..s.maxRamMb.toFloat(),
                    )
                    NovaDropdown(
                        label = "Java runtime",
                        value = s.runtimes.firstOrNull { it.id == p.runtimeId }?.label ?: "Otomatik",
                        options = listOf<dev.nova.launcher.core.runtime.JavaRuntime?>(null) + s.runtimes,
                        optionLabel = { it?.label ?: "Otomatik" },
                        onSelect = { vm.setRuntime(it?.id) },
                    )
                    NovaDropdown(
                        label = "Renderer",
                        value = p.renderer.label,
                        options = RendererType.entries,
                        optionLabel = { it.label },
                        onSelect = vm::setRenderer,
                    )
                }
            }
        }

        // Konsol
        Row(
            Modifier.fillMaxWidth().clickable { vm.toggleConsole() },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.Terminal, null, tint = NovaColors.TextDim)
            Spacer(Modifier.padding(3.dp))
            Text(if (s.consoleOpen) "Konsolu gizle" else "Konsolu ac", color = NovaColors.TextDim)
        }
        AnimatedVisibility(s.consoleOpen, Modifier.weight(1f, fill = false)) {
            ConsolePanel(s.log, onClear = vm::clearLog, modifier = Modifier.height(240.dp))
        }

        Spacer(Modifier.weight(1f))

        // Durum + Oyna
        when (val st = s.engineState) {
            is EngineState.Preparing -> {
                Text(st.phase, color = NovaColors.TextDim)
                st.progress?.let { LinearProgressIndicator(progress = { it }, Modifier.fillMaxWidth()) }
                    ?: LinearProgressIndicator(Modifier.fillMaxWidth())
            }
            is EngineState.Failed -> Text(st.reason, color = NovaColors.Error)
            is EngineState.Exited -> Text("Oyun kapandi (kod ${st.code})", color = NovaColors.TextDim)
            else -> {}
        }
        if (s.engineState is EngineState.Running) {
            OutlinedButton(onClick = vm::stop, Modifier.fillMaxWidth().height(56.dp)) { Text("Durdur") }
        } else {
            Button(
                onClick = vm::play,
                enabled = !s.busy,
                modifier = Modifier.fillMaxWidth().height(72.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NovaColors.Accent),
            ) {
                Icon(Icons.Default.PlayArrow, null)
                Spacer(Modifier.padding(4.dp))
                Text("OYNA", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

private val Color0F1722 = androidx.compose.ui.graphics.Color(0xFF0F1722)
