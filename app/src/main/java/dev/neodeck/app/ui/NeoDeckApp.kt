package dev.neodeck.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.neodeck.app.NavArgs
import dev.neodeck.app.ir.IrBrandsScreen
import dev.neodeck.app.ir.IrFavoritesScreen
import dev.neodeck.app.ir.IrRemoteScreen
import dev.neodeck.app.ir.IrRemotesScreen
import dev.neodeck.app.net.LanScanScreen
import dev.neodeck.app.nfc.NfcHistoryScreen
import dev.neodeck.app.nfc.NfcReadScreen

@Composable
fun NeoDeckApp() {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = "home") {
        composable("home") { HomeScreen(nav) }

        composable("ir_brands") { IrBrandsScreen(nav) }
        composable("ir_remotes/{brand}") { entry ->
            IrRemotesScreen(nav, NavArgs.decode(entry.arguments?.getString("brand").orEmpty()))
        }
        composable("ir_remote/{brand}/{remote}") { entry ->
            IrRemoteScreen(
                nav,
                NavArgs.decode(entry.arguments?.getString("brand").orEmpty()),
                NavArgs.decode(entry.arguments?.getString("remote").orEmpty()),
            )
        }
        composable("ir_favorites") { IrFavoritesScreen(nav) }

        composable("nfc_read") { NfcReadScreen(nav) }
        composable("nfc_history") { NfcHistoryScreen(nav) }

        composable("lan_scan") { LanScanScreen(nav) }

        composable("device_info") { DeviceInfoScreen(nav) }
        composable("settings") { SettingsScreen(nav) }
    }
}
