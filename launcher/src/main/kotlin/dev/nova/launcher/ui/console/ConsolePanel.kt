package dev.nova.launcher.ui.console

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nova.launcher.core.log.LogLevel
import dev.nova.launcher.core.log.LogLine
import dev.nova.launcher.ui.theme.NovaColors

@Composable
fun ConsolePanel(lines: List<LogLine>, onClear: () -> Unit, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) listState.scrollToItem(lines.lastIndex)
    }
    Column(
        modifier.fillMaxWidth().background(Color(0xFF05080C), RoundedCornerShape(14.dp)).padding(8.dp),
    ) {
        Row(Modifier.fillMaxWidth()) {
            Text("Konsol (${lines.size})", color = NovaColors.TextDim, fontSize = 12.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = onClear) { Text("Temizle") }
        }
        LazyColumn(Modifier.fillMaxSize(), state = listState) {
            items(lines) { l ->
                Text(
                    "[${l.tag}] ${l.message}",
                    color = when (l.level) {
                        LogLevel.ERROR -> NovaColors.Error
                        LogLevel.WARN -> NovaColors.Warn
                        LogLevel.GAME -> NovaColors.Game
                        LogLevel.INFO -> NovaColors.Text
                    },
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                )
            }
        }
    }
}
