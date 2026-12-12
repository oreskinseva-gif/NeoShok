package dev.neodeck.app.ir

import android.content.Context

object IrFavorites {

    private const val FILE = "neodeck_ir"
    private const val KEY = "favorites"
    private const val SEP = "\u0001"

    private fun prefs(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    private fun key(brand: String, remote: String) = brand + SEP + remote

    fun all(context: Context): Set<String> =
        prefs(context).getStringSet(KEY, emptySet())?.toSet() ?: emptySet()

    fun contains(context: Context, brand: String, remote: String): Boolean =
        all(context).contains(key(brand, remote))

    fun toggle(context: Context, brand: String, remote: String): Boolean {
        val k = key(brand, remote)
        val set = all(context).toMutableSet()
        val added = if (set.contains(k)) {
            set.remove(k)
            false
        } else {
            set.add(k)
            true
        }
        prefs(context).edit().putStringSet(KEY, set).apply()
        return added
    }

    fun decode(entry: String): Pair<String, String> {
        val i = entry.indexOf(SEP)
        return if (i < 0) entry to "" else entry.substring(0, i) to entry.substring(i + 1)
    }
}
