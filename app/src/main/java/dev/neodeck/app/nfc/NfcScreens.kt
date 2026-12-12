package dev.neodeck.app.nfc

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.neodeck.app.ui.EmptyText
import dev.neodeck.app.ui.ScreenHeader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NfcReadScreen(navController: NavController) {
    val context = LocalContext.current
    val tag by NfcBus.lastTag.collectAsState()

    LaunchedEffect(tag?.timestamp) {
        tag?.let { NfcHistoryStore.add(context, it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        ScreenHeader(
            title = "NFC",
            subtitle = "Чтение меток",
            onBack = { navController.popBackStack() },
            actions = {
                TextButton(onClick = { navController.navigate("nfc_history") }) {
                    Text("История")
                }
            },
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("📡", style = MaterialTheme.typography.displaySmall)
                Text(
                    text = if (tag == null) "Поднеси метку к задней панели телефона"
                    else "Метка прочитана",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Читаются NFC-A / B / F / V. Данные сохраняются в историю автоматически.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        val current = tag
        if (current == null) {
            EmptyText(
                "Здесь появятся UID, технологии и NDEF-данные метки",
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    InfoCard(
                        title = "UID",
                        value = current.uid,
                    )
                }
                item {
                    InfoCard(
                        title = "Технологии",
                        value = current.techs.joinToString(", ").ifBlank { "—" },
                    )
                }
                if (current.atqa != null || current.sak != null) {
                    item {
                        InfoCard(
                            title = "ATQA / SAK",
                            value = listOfNotNull(current.atqa, current.sak).joinToString(" / "),
                        )
                    }
                }
                if (current.ndef != null) {
                    item {
                        InfoCard(
                            title = "NDEF" + (current.ndefMaxSize?.let { " (до $it байт)" } ?: ""),
                            value = current.ndef ?: "",
                        )
                    }
                }
                item {
                    InfoCard(
                        title = "Время",
                        value = formatTime(current.timestamp),
                    )
                }
            }
        }
    }
}

@Composable
fun NfcHistoryScreen(navController: NavController) {
    val context = LocalContext.current
    var history by remember { mutableStateOf(NfcHistoryStore.load(context)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        ScreenHeader(
            title = "История NFC",
            subtitle = "${history.size} записей",
            onBack = { navController.popBackStack() },
            actions = {
                if (history.isNotEmpty()) {
                    TextButton(onClick = {
                        NfcHistoryStore.clear(context)
                        history = emptyList()
                        Toast.makeText(context, "История очищена", Toast.LENGTH_SHORT).show()
                    }) {
                        Text("Очистить")
                    }
                }
            },
        )

        if (history.isEmpty()) {
            EmptyText(
                "Пока пусто. Прочитай метку в разделе NFC.",
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(history) { event ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = event.uid,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = formatTime(event.timestamp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = event.techs.joinToString(", "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (event.ndef != null) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = event.ndef,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

private fun formatTime(timestamp: Long): String =
    SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
