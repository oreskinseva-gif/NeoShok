package dev.neodeck.app.ui

import android.bluetooth.BluetoothManager
import android.content.pm.PackageManager
import android.hardware.ConsumerIrManager
import android.nfc.NfcAdapter
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

private data class InfoItem(val label: String, val value: String)

@Composable
fun DeviceInfoScreen(navController: NavController) {
    val context = LocalContext.current
    val pm = context.packageManager

    val ir = remember {
        context.getSystemService(ConsumerIrManager::class.java)?.hasIrEmitter() == true
    }
    val nfc = remember { NfcAdapter.getDefaultAdapter(context) }
    val bluetooth = remember {
        runCatching { context.getSystemService(BluetoothManager::class.java)?.adapter }.getOrNull()
    }
    val usbHost = remember { pm.hasSystemFeature(PackageManager.FEATURE_USB_HOST) }
    val wifi = remember { pm.hasSystemFeature(PackageManager.FEATURE_WIFI) }

    val chip = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        listOf(Build.SOC_MANUFACTURER, Build.SOC_MODEL)
            .filter { it.isNotBlank() && it != "unknown" }
            .joinToString(" ")
            .ifBlank { Build.HARDWARE }
    } else {
        Build.HARDWARE
    }

    val phone = listOf(
        InfoItem("Модель", Build.MODEL),
        InfoItem("Бренд", Build.BRAND),
        InfoItem("Android", "${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})"),
        InfoItem("Чип", chip),
        InfoItem("ABI", Build.SUPPORTED_ABIS.firstOrNull() ?: "?"),
    )

    val hardware = listOf(
        InfoItem("ИК-бластер", if (ir) "✅ есть" else "❌ нет"),
        InfoItem(
            "NFC",
            when {
                nfc == null -> "❌ нет"
                nfc.isEnabled -> "✅ есть, включён"
                else -> "⚠️ есть, выключен"
            },
        ),
        InfoItem("Bluetooth", if (bluetooth != null) "✅ есть" else "❌ нет"),
        InfoItem("USB OTG", if (usbHost) "✅ есть" else "❌ нет"),
        InfoItem("Wi-Fi", if (wifi) "✅ есть" else "❌ нет"),
    )

    val sensors = listOf(
        InfoItem("Акселерометр", yesNo(pm.hasSystemFeature(PackageManager.FEATURE_SENSOR_ACCELEROMETER))),
        InfoItem("Гироскоп", yesNo(pm.hasSystemFeature(PackageManager.FEATURE_SENSOR_GYROSCOPE))),
        InfoItem("Компас", yesNo(pm.hasSystemFeature(PackageManager.FEATURE_SENSOR_COMPASS))),
        InfoItem("Датчик света", yesNo(pm.hasSystemFeature(PackageManager.FEATURE_SENSOR_LIGHT))),
        InfoItem("Приближение", yesNo(pm.hasSystemFeature(PackageManager.FEATURE_SENSOR_PROXIMITY))),
        InfoItem("Шагомер", yesNo(pm.hasSystemFeature(PackageManager.FEATURE_SENSOR_STEP_COUNTER))),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        ScreenHeader(
            title = "Устройство",
            subtitle = "Инфо и тесты железа",
            onBack = { navController.popBackStack() },
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { InfoCard("Телефон", phone) }
            item { InfoCard("Железо", hardware) }
            item { InfoCard("Датчики", sensors) }
            item {
                Text(
                    text = "Данные читаются через PackageManager и системные сервисы прямо на телефоне. Ничего никуда не отправляется.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun yesNo(value: Boolean) = if (value) "✅ есть" else "❌ нет"

@Composable
private fun InfoCard(title: String, items: List<InfoItem>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = item.value,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1.4f),
                    )
                }
            }
        }
    }
}
