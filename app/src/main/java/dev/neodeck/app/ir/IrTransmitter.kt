package dev.neodeck.app.ir

import android.content.Context
import android.hardware.ConsumerIrManager

class IrTransmitter(context: Context) {

    private val manager: ConsumerIrManager? =
        context.getSystemService(ConsumerIrManager::class.java)

    val available: Boolean
        get() = manager?.hasIrEmitter() == true

    fun transmit(button: IrButton): Boolean {
        val ir = manager ?: return false
        if (!ir.hasIrEmitter()) return false
        if (button.frequency <= 0 || button.pattern.isEmpty()) return false
        if (button.pattern.any { it <= 0 }) return false
        return try {
            ir.transmit(button.frequency, button.pattern)
            true
        } catch (_: Throwable) {
            false
        }
    }
}
