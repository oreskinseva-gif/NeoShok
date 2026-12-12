package dev.neodeck.app.net

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.neodeck.app.ui.ScreenHeader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.util.Collections

private data class Host(val ip: String, val name: String?)

@Composable
fun LanScanScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val localIp = remember { localIpv4() }

    var prefix by remember { mutableStateOf(localIp?.substringBeforeLast('.') ?: "192.168.1") }
    var scanning by remember { mutableStateOf(false) }
    var done by remember { mutableIntStateOf(0) }
    var found by remember { mutableStateOf<List<Host>>(emptyList()) }
    var job by remember { mutableStateOf<Job?>(null) }

    fun stop() {
        job?.cancel()
        job = null
        scanning = false
    }

    fun start() {
        if (scanning) return
        val p = prefix.trim().trimEnd('.')
        if (!Regex("^\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}$").matches(p)) {
            Toast.makeText(context, "Введите первые три числа IP, например 192.168.1", Toast.LENGTH_SHORT).show()
            return
        }
        found = emptyList()
        done = 0
        scanning = true
        job = scope.launch {
            val semaphore = Semaphore(32)
            coroutineScope {
                for (i in 1..254) {
                    launch(Dispatchers.IO) {
                        semaphore.withPermit {
                            val ip = "$p.$i"
                            val alive = runCatching {
                                val address = InetAddress.getByName(ip)
                                address.isReachable(600)
                            }.getOrDefault(false)
                            if (alive) {
                                val name = runCatching {
                                    InetAddress.getByName(ip).canonicalHostName
                                }.getOrNull()?.takeIf { it != ip }
                                withContext(Dispatchers.Main) {
                                    found = found + Host(ip, name)
                                    done += 1
                                }
                            } else {
                                withContext(Dispatchers.Main) { done += 1 }
                            }
                        }
                    }
                }
            }
            withContext(Dispatchers.Main) { scanning = false }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        ScreenHeader(
            title = "Сканер сети",
            subtitle = "Устройства в локальной сети",
            onBack = { navController.popBackStack() },
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Мой IP: ${localIp ?: "не определён"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = prefix,
                    onValueChange = { prefix = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Подсеть") },
                    placeholder = { Text("192.168.1") },
                    singleLine = true,
                    enabled = !scanning,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { start() },
                        enabled = !scanning,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Сканировать")
                    }
                    OutlinedButton(
                        onClick = { stop() },
                        enabled = scanning,
                    ) {
                        Text("Стоп")
                    }
                }
                if (scanning) {
                    LinearProgressIndicator(
                        progress = { done / 254f },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = "Проверено $done из 254",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Найдено: ${found.size}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "ping 600 мс",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(found) { host ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = host.ip,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (host.name != null) {
                            Text(
                                text = host.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            item {
                Text(
                    text = "Некоторые устройства не отвечают на ping и могут не появиться в списке.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            }
        }
    }
}

private fun localIpv4(): String? = runCatching {
    Collections.list(NetworkInterface.getNetworkInterfaces())
        .filter { it.isUp && !it.isLoopback }
        .flatMap { Collections.list(it.inetAddresses) }
        .filterIsInstance<Inet4Address>()
        .firstOrNull()
        ?.hostAddress
}.getOrNull()
