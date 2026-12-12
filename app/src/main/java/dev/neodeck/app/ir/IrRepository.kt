package dev.neodeck.app.ir

import android.content.Context

class IrRepository(private val context: Context) {

    private val root = "tv_best_remotes"

    fun brands(): List<String> =
        context.assets.list(root)
            ?.filter { !it.startsWith(".") }
            ?.sorted()
            ?: emptyList()

    fun remotes(brand: String): List<String> =
        context.assets.list("$root/$brand")
            ?.filter { it.endsWith(".ir", ignoreCase = true) }
            ?.sorted()
            ?: emptyList()

    fun buttons(brand: String, remote: String): List<IrButton> {
        val text = context.assets.open("$root/$brand/$remote")
            .bufferedReader()
            .use { it.readText() }
        return IrParser.parse(text)
    }
}
