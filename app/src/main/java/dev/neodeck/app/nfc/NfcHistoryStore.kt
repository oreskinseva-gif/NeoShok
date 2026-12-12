package dev.neodeck.app.nfc

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object NfcHistoryStore {

    private const val FILE = "neodeck_nfc"
    private const val KEY = "history"

    private fun prefs(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun load(context: Context): List<NfcBus.TagEvent> {
        val raw = prefs(context).getString(KEY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { i ->
                val o = array.optJSONObject(i) ?: return@mapNotNull null
                NfcBus.TagEvent(
                    uid = o.optString("uid"),
                    techs = o.optJSONArray("techs")
                        ?.let { a -> (0 until a.length()).map { a.optString(it) } }
                        ?: emptyList(),
                    atqa = o.optString("atqa").takeIf { it.isNotEmpty() },
                    sak = o.optString("sak").takeIf { it.isNotEmpty() },
                    ndef = o.optString("ndef").takeIf { it.isNotEmpty() },
                    ndefMaxSize = if (o.has("size")) o.optInt("size") else null,
                    timestamp = o.optLong("ts"),
                )
            }
        }.getOrDefault(emptyList())
    }

    fun add(context: Context, event: NfcBus.TagEvent) {
        val current = load(context)
        val head = current.firstOrNull()
        if (head != null && head.uid == event.uid && head.timestamp == event.timestamp) return
        save(context, (listOf(event) + current).take(100))
    }

    fun clear(context: Context) {
        prefs(context).edit().remove(KEY).apply()
    }

    private fun save(context: Context, events: List<NfcBus.TagEvent>) {
        val array = JSONArray()
        for (e in events) {
            array.put(
                JSONObject()
                    .put("uid", e.uid)
                    .put("techs", JSONArray(e.techs))
                    .put("atqa", e.atqa ?: "")
                    .put("sak", e.sak ?: "")
                    .put("ndef", e.ndef ?: "")
                    .put("size", e.ndefMaxSize ?: -1)
                    .put("ts", e.timestamp)
            )
        }
        prefs(context).edit().putString(KEY, array.toString()).apply()
    }
}
