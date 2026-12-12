package dev.neodeck.app.ir

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.neodeck.app.NavArgs
import dev.neodeck.app.ui.EmptyText
import dev.neodeck.app.ui.ScreenHeader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun IrBrandsScreen(navController: NavController) {
    val context = LocalContext.current
    val repository = remember { IrRepository(context) }
    val brands = remember { repository.brands() }
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, brands) {
        if (query.isBlank()) brands
        else brands.filter { it.contains(query, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        ScreenHeader(
            title = "ИК-пульты",
            subtitle = "${brands.size} брендов",
            onBack = { navController.popBackStack() },
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            placeholder = { Text("Поиск бренда…") },
            singleLine = true,
        )
        if (filtered.isEmpty()) {
            EmptyText("Ничего не найдено")
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                items(filtered) { brand ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                navController.navigate("ir_remotes/${NavArgs.encode(brand)}")
                            }
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("📺", modifier = Modifier.padding(end = 14.dp))
                        Text(
                            text = brand,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "›",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IrRemotesScreen(navController: NavController, brand: String) {
    val context = LocalContext.current
    val repository = remember { IrRepository(context) }
    val remotes = remember(brand) { repository.remotes(brand) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        ScreenHeader(
            title = brand,
            subtitle = "${remotes.size} пультов",
            onBack = { navController.popBackStack() },
        )
        if (remotes.isEmpty()) {
            EmptyText("В этой папке нет .ir файлов")
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                items(remotes) { remote ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                navController.navigate(
                                    "ir_remote/${NavArgs.encode(brand)}/${NavArgs.encode(remote)}"
                                )
                            }
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("🎛️", modifier = Modifier.padding(end = 14.dp))
                        Text(
                            text = remote.removeSuffix(".ir"),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "›",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IrRemoteScreen(navController: NavController, brand: String, remote: String) {
    val context = LocalContext.current
    val repository = remember { IrRepository(context) }
    val transmitter = remember { IrTransmitter(context) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val irAvailable = remember { transmitter.available }

    var buttons by remember { mutableStateOf<List<IrButton>?>(null) }
    var favorite by remember { mutableStateOf(IrFavorites.contains(context, brand, remote)) }

    LaunchedEffect(brand, remote) {
        buttons = withContext(Dispatchers.IO) { repository.buttons(brand, remote) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        ScreenHeader(
            title = remote.removeSuffix(".ir"),
            subtitle = brand,
            onBack = { navController.popBackStack() },
            actions = {
                TextButton(onClick = {
                    favorite = IrFavorites.toggle(context, brand, remote)
                }) {
                    Text(
                        text = if (favorite) "★" else "☆",
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            },
        )

        if (!irAvailable) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "ИК-передатчик не найден на этом устройстве",
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        val list = buttons
        when {
            list == null -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            list.isEmpty() -> EmptyText(
                "В этом пульте нет кнопок, которые умеет передавать NeoDeck",
                modifier = Modifier.weight(1f),
            )
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(list.size) { index ->
                    val button = list[index]
                    FilledTonalButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            scope.launch {
                                val ok = withContext(Dispatchers.Default) {
                                    transmitter.transmit(button)
                                }
                                if (!ok) {
                                    Toast.makeText(
                                        context,
                                        "Не удалось отправить ИК-сигнал",
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = button.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IrFavoritesScreen(navController: NavController) {
    val context = LocalContext.current
    var entries by remember { mutableStateOf(IrFavorites.all(context).sorted()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        ScreenHeader(
            title = "Избранное",
            subtitle = "${entries.size} пультов",
            onBack = { navController.popBackStack() },
        )
        if (entries.isEmpty()) {
            EmptyText("Добавляй пульты звёздочкой на экране пульта")
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                items(entries) { entry ->
                    val (brand, remote) = IrFavorites.decode(entry)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                navController.navigate(
                                    "ir_remote/${NavArgs.encode(brand)}/${NavArgs.encode(remote)}"
                                )
                            }
                            .padding(start = 20.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = remote.removeSuffix(".ir"),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = brand,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        TextButton(onClick = {
                            IrFavorites.toggle(context, brand, remote)
                            entries = IrFavorites.all(context).sorted()
                        }) {
                            Text("✕")
                        }
                    }
                }
            }
        }
    }
}
