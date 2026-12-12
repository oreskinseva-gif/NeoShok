package dev.neodeck.app.nfc

import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.nfc.tech.NfcA
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.nio.charset.StandardCharsets

object NfcBus {

    data class TagEvent(
        val uid: String,
        val techs: List<String>,
        val atqa: String?,
        val sak: String?,
        val ndef: String?,
        val ndefMaxSize: Int?,
        val timestamp: Long,
    )

    private val _lastTag = MutableStateFlow<TagEvent?>(null)
    val lastTag: StateFlow<TagEvent?> = _lastTag

    fun onTag(tag: Tag) {
        val uid = tag.id?.joinToString(" ") { hex(it) } ?: "?"
        val techs = tag.techList?.map { it.substringAfterLast('.') } ?: emptyList()

        val nfcA = NfcA.get(tag)
        val atqa = runCatching {
            nfcA?.atqa?.joinToString("") { hex(it) }
        }.getOrNull()
        val sak = runCatching {
            nfcA?.sak?.let { String.format("%02X", it.toInt() and 0xFF) }
        }.getOrNull()

        var ndefText: String? = null
        var ndefMaxSize: Int? = null
        runCatching {
            val ndef = Ndef.get(tag) ?: return@runCatching
            ndefMaxSize = ndef.maxSize
            val message = ndef.cachedNdefMessage ?: ndef.ndefMessage
            if (message != null) ndefText = describe(message)
        }

        _lastTag.value = TagEvent(
            uid = uid,
            techs = techs,
            atqa = atqa,
            sak = sak,
            ndef = ndefText,
            ndefMaxSize = ndefMaxSize,
            timestamp = System.currentTimeMillis(),
        )
    }

    private fun hex(value: Byte): String = String.format("%02X", value.toInt() and 0xFF)

    private fun describe(message: NdefMessage): String {
        return message.records.map { record ->
            when {
                record.tnf == NdefRecord.TNF_WELL_KNOWN &&
                    record.type.contentEquals(NdefRecord.RTD_TEXT) -> {
                    val payload = record.payload
                    if (payload.isEmpty()) {
                        "Текст: (пусто)"
                    } else {
                        val status = payload[0].toInt()
                        val langLength = status and 0x3F
                        val encoding =
                            if (status and 0x80 != 0) StandardCharsets.UTF_16
                            else StandardCharsets.UTF_8
                        val lang = String(payload, 1, langLength, StandardCharsets.US_ASCII)
                        val text = String(
                            payload,
                            1 + langLength,
                            payload.size - 1 - langLength,
                            encoding,
                        )
                        "Текст ($lang): $text"
                    }
                }
                record.tnf == NdefRecord.TNF_WELL_KNOWN &&
                    record.type.contentEquals(NdefRecord.RTD_URI) -> {
                    "Ссылка: " + uriFrom(record.payload)
                }
                else -> "Запись: TNF=${record.tnf}, тип=" +
                    record.type.joinToString("") { hex(it) } +
                    ", ${record.payload.size} байт"
            }
        }.joinToString("\n")
    }

    private fun uriFrom(payload: ByteArray): String {
        if (payload.isEmpty()) return ""
        val prefixes = arrayOf(
            "", "http://www.", "https://www.", "http://", "https://",
            "tel:", "mailto:", "ftp://anonymous:anonymous@", "ftp://ftp.",
            "ftps://", "sftp://", "smb://", "nfs://", "ftp://", "dav://",
            "news:", "telnet://", "imap:", "rtsp://", "urn:", "pop:",
            "sip:", "sips:", "tftp:", "btspp://", "btl2cap://", "btgoep://",
            "tcpobex://", "irdaobex://", "file://", "urn:epc:id:", "urn:epc:tag:",
            "urn:epc:pat:", "urn:epc:raw:", "urn:epc:", "urn:nfc:",
        )
        val index = payload[0].toInt() and 0xFF
        val prefix = prefixes.getOrElse(index) { "" }
        return prefix + String(payload, 1, payload.size - 1, StandardCharsets.UTF_8)
    }
}
