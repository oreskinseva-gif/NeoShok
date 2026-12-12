package dev.neodeck.app.ui

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun HomeScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("🐬", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "NeoDeck",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Инструменты для твоего телефона",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { SectionTitle("Пульт") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ToolCard("📺", "ИК-пульт", "ТВ и техника", Modifier.weight(1f)) {
                        navController.navigate("ir_brands")
                    }
                    ToolCard("⭐", "Избранное", "Свои пульты", Modifier.weight(1f)) {
                        navController.navigate("ir_favorites")
                    }
                }
            }

            item { SectionTitle("Метки") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ToolCard("📡", "NFC", "Чтение меток", Modifier.weight(1f)) {
                        navController.navigate("nfc_read")
                    }
                    ToolCard("🕘", "История", "Прочитанные метки", Modifier.weight(1f)) {
                        navController.navigate("nfc_history")
                    }
                }
            }

            item { SectionTitle("Сеть") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ToolCard("🛰️", "Сканер LAN", "Кто в моей сети", Modifier.weight(1f)) {
                        navController.navigate("lan_scan")
                    }
                    ToolCard("📺", "SmartTV Cast", "Видео на телевизор", Modifier.weight(1f), enabled = false) {}
                }
            }

            item { SectionTitle("Эфир") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ToolCard("📶", "BLE-сканер", "Устройства вокруг", Modifier.weight(1f), enabled = false) {}
                    ToolCard("⌨️", "HID-клавиатура", "Телефон как клавиатура", Modifier.weight(1f), enabled = false) {}
                }
            }

            item { SectionTitle("Устройство") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ToolCard("🔧", "Инфо и тесты", "Железо телефона", Modifier.weight(1f)) {
                        navController.navigate("device_info")
                    }
                    ToolCard("⚙️", "Настройки", "Тема и о приложении", Modifier.weight(1f)) {
                        navController.navigate("settings")
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp, start = 4.dp),
    )
}

@Composable
private fun ToolCard(
    icon: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    Card(
        modifier = modifier
            .height(112.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .clickable {
                if (enabled) {
                    onClick()
                } else {
                    Toast.makeText(context, "Модуль скоро появится", Toast.LENGTH_SHORT).show()
                }
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(icon, style = MaterialTheme.typography.headlineSmall)
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (enabled) subtitle else "скоро",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
