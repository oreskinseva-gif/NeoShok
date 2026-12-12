package dev.neodeck.app

import android.util.Base64

/**
 * Безопасная передача строк в маршрутах навигации: только буквы, цифры, '-' и '_'.
 */
object NavArgs {

    private const val FLAGS = Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING

    fun encode(value: String): String =
        Base64.encodeToString(value.toByteArray(Charsets.UTF_8), FLAGS)

    fun decode(value: String): String = runCatching {
        String(Base64.decode(value, FLAGS), Charsets.UTF_8)
    }.getOrDefault(value)
}
