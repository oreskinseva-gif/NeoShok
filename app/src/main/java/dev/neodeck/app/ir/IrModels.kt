package dev.neodeck.app.ir

data class IrButton(
    val name: String,
    val frequency: Int,
    val pattern: IntArray,
    val protocol: String,
)
