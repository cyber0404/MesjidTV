package com.cyber004.masjidkutv.notification

import com.cyber004.masjidkutv.data.model.FridaySchedule
import com.cyber004.masjidkutv.data.model.MosqueActivity
import com.cyber004.masjidkutv.data.model.MosqueConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class WaSendResult(
    val success: Boolean,
    val message: String,
    val target: String = "",
    val detail: String = ""
)

data class WaDeviceStatus(
    val success: Boolean,
    val status: String, // "connect", "disconnect", "error"
    val deviceName: String = "",
    val devicePhone: String = "",
    val quota: String = "",
    val expired: String = "",
    val message: String = ""
)

object WhatsAppGatewayManager {

    private const val FONNTE_SEND_URL = "https://api.fonnte.com/send"
    private const val FONNTE_DEVICE_URL = "https://api.fonnte.com/device"
    const val DEFAULT_MPWA_URL = ""

    fun isConfigured(config: MosqueConfig): Boolean {
        return if (config.waGatewayProvider.equals("MPWA", ignoreCase = true)) {
            val key = config.mpwaApiKey.ifBlank { config.waGatewayToken }
            config.mpwaBaseUrl.isNotBlank() && key.isNotBlank() && config.mpwaSenderNumber.isNotBlank()
        } else {
            config.waGatewayToken.isNotBlank()
        }
    }

    fun getMissingConfigMessage(config: MosqueConfig): String {
        return if (config.waGatewayProvider.equals("MPWA", ignoreCase = true)) {
            val key = config.mpwaApiKey.ifBlank { config.waGatewayToken }
            when {
                config.mpwaBaseUrl.isBlank() -> "URL Server MPWA belum diisi di Pengaturan WhatsApp Gateway"
                key.isBlank() -> "API Key MPWA belum diisi di Pengaturan WhatsApp Gateway"
                config.mpwaSenderNumber.isBlank() -> "Nomor Pengirim (Sender) MPWA belum diisi di Pengaturan WhatsApp Gateway"
                else -> ""
            }
        } else {
            if (config.waGatewayToken.isBlank()) "Token Fonnte belum diisi di Pengaturan WhatsApp Gateway" else ""
        }
    }

    val DEFAULT_TEMPLATE_THURSDAY = """
Assalamu'alaikum Warahmatullahi Wabarakatuh,

Yth. *{nama_petugas}*,
Mengingatkan jadwal antum besok sebagai *{peran}* pada Sholat Jum'at di *{nama_masjid}*:

📅 *Hari/Tgl:* {tanggal} ({hijriah})
⏰ *Waktu Sholat:* {waktu_sholat}

Mohon konfirmasi kehadirannya. Jazakumullahu khairan katsiran.

— *Takmir {nama_masjid}*
    """.trimIndent()

    val DEFAULT_TEMPLATE_FRIDAY = """
Assalamu'alaikum Warahmatullahi Wabarakatuh,

Yth. *{nama_petugas}*,
Mengingatkan kembali jadwal tugas Sholat Jum'at hari ini di *{nama_masjid}* sebagai *{peran}*.

📅 *Hari/Tgl:* {tanggal}
⏰ *Waktu Sholat:* {waktu_sholat}

Diharapkan hadir 15-20 menit sebelum waktu adzan. Terima kasih.

— *Takmir {nama_masjid}*
    """.trimIndent()

    val DEFAULT_TEMPLATE_KAJIAN = """
Assalamu'alaikum Warahmatullahi Wabarakatuh,

Yth. *{pemateri}*,
Mengingatkan jadwal agenda dakwah / kajian di *{nama_masjid}*:

📖 *Tema:* {nama_kajian}
📅 *Waktu:* {waktu_kajian}
📍 *Tempat:* {tempat_kajian}

Mohon konfirmasi kehadirannya. Jazakumullahu khairan katsiran.

— *Takmir {nama_masjid}*
    """.trimIndent()

    val DEFAULT_TEMPLATE_TARAWIH = """
Assalamu'alaikum Warahmatullahi Wabarakatuh,

Yth. *{nama_petugas}*,
Mengingatkan jadwal antum pada Sholat Tarawih & Witir *Malam ke-{malam} Ramadhan* di *{nama_masjid}*:

📋 *Tugas:* {peran}
📅 *Tanggal:* {tanggal} ({malam_ramadhan})
⏰ *Waktu:* Ba'da Sholat Isya' ({waktu_isya})
📖 *Judul Kultum:* {judul_kultum}

Mohon konfirmasi kehadirannya dan hadir sebelum Sholat Isya'. Jazakumullahu khairan katsiran.

— *Panitia Ramadhan {nama_masjid}*
    """.trimIndent()

    /**
     * Normalizes Indonesian phone numbers into standard international format without '+' (e.g. 628123456789)
     */
    fun normalizePhoneNumber(phone: String): String {
        var clean = phone.replace(Regex("[^0-9]"), "").trim()
        if (clean.startsWith("0")) {
            clean = "62" + clean.substring(1)
        } else if (clean.startsWith("8")) {
            clean = "62" + clean
        }
        return clean
    }

    /**
     * Renders a Friday Officer message template with contextual values.
     */
    fun formatFridayMessage(
        template: String,
        config: MosqueConfig,
        schedule: FridaySchedule,
        officerName: String,
        roleName: String,
        prayerTimeStr: String = "11:50 WIB"
    ): String {
        val tpl = if (template.isNotBlank()) template else DEFAULT_TEMPLATE_THURSDAY
        return tpl
            .replace("{nama_masjid}", config.mosqueName.ifBlank { "Masjid" })
            .replace("{nama_petugas}", officerName.ifBlank { "Petugas Sholat" })
            .replace("{peran}", roleName)
            .replace("{tanggal}", schedule.date.ifBlank { "Jum'at" })
            .replace("{hijriah}", schedule.hijriDate.ifBlank { "Jum'at Barakah" })
            .replace("{judul_khutbah}", schedule.khutbahTopic.ifBlank { "" })
            .replace("{waktu_sholat}", prayerTimeStr)
    }

    /**
     * Renders a Kajian / Activity message template.
     */
    fun formatKajianMessage(
        template: String,
        config: MosqueConfig,
        activity: MosqueActivity
    ): String {
        val tpl = if (template.isNotBlank()) template else DEFAULT_TEMPLATE_KAJIAN
        val waktu = "${activity.date} pukul ${activity.time}".trim()
        return tpl
            .replace("{nama_masjid}", config.mosqueName.ifBlank { "Masjid" })
            .replace("{pemateri}", activity.speaker.ifBlank { "Ustadz Pemateri" })
            .replace("{nama_kajian}", activity.title.ifBlank { "Kajian Masjid" })
            .replace("{waktu_kajian}", waktu)
            .replace("{tempat_kajian}", activity.location.ifBlank { "Ruang Utama Masjid" })
    }

    /**
     * Renders a Tarawih Officer message template.
     */
    fun formatTarawihMessage(
        template: String = DEFAULT_TEMPLATE_TARAWIH,
        config: MosqueConfig,
        schedule: com.cyber004.masjidkutv.data.model.TarawihSchedule,
        officerName: String,
        roleName: String,
        isyaTimeStr: String = "19:15 WIB"
    ): String {
        val tpl = if (template.isNotBlank()) template else DEFAULT_TEMPLATE_TARAWIH
        val judul = if (schedule.judulKultum.isNotBlank()) schedule.judulKultum else "-"
        return tpl
            .replace("{nama_masjid}", config.mosqueName.ifBlank { "Masjid" })
            .replace("{nama_petugas}", officerName.ifBlank { "Petugas Sholat" })
            .replace("{peran}", roleName)
            .replace("{malam}", schedule.night.toString())
            .replace("{malam_ramadhan}", "Malam ke-${schedule.night} Ramadhan")
            .replace("{tanggal}", schedule.date.ifBlank { "Malam ke-${schedule.night}" })
            .replace("{judul_kultum}", judul)
            .replace("{waktu_isya}", isyaTimeStr)
    }

    /**
     * Send a single WhatsApp message via Fonnte API Gateway.
     */
    suspend fun sendMessage(
        token: String,
        targetPhone: String,
        messageText: String
    ): WaSendResult = withContext(Dispatchers.IO) {
        val cleanPhone = normalizePhoneNumber(targetPhone)
        if (cleanPhone.length < 9) {
            return@withContext WaSendResult(
                success = false,
                message = "Nomor WhatsApp ($targetPhone) tidak valid",
                target = targetPhone
            )
        }
        if (token.isBlank()) {
            return@withContext WaSendResult(
                success = false,
                message = "Token Fonnte belum diisi di Pengaturan",
                target = cleanPhone
            )
        }

        var connection: HttpURLConnection? = null
        try {
            val url = URL(FONNTE_SEND_URL)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 20000
                doOutput = true
                doInput = true
                setRequestProperty("Authorization", token.trim())
                setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
            }

            val postData = "target=" + URLEncoder.encode(cleanPhone, "UTF-8") +
                    "&message=" + URLEncoder.encode(messageText, "UTF-8") +
                    "&countryCode=62"

            OutputStreamWriter(connection.outputStream, "UTF-8").use { writer ->
                writer.write(postData)
                writer.flush()
            }

            val responseCode = connection.responseCode
            val inputStream = if (responseCode in 200..299) connection.inputStream else connection.errorStream
            val responseBody = BufferedReader(InputStreamReader(inputStream ?: connection.inputStream, "UTF-8")).use {
                it.readText()
            }

            val json = try { JSONObject(responseBody) } catch (_: Exception) { JSONObject() }
            val status = json.optBoolean("status", false)
            val reason = json.optString("reason", json.optString("detail", json.optString("message", "")))

            if (responseCode in 200..299 && status) {
                WaSendResult(
                    success = true,
                    message = "Pesan berhasil dikirim ke $cleanPhone",
                    target = cleanPhone,
                    detail = responseBody
                )
            } else {
                val errMsg = if (reason.isNotBlank()) reason else "Gagal kirim (HTTP $responseCode)"
                WaSendResult(
                    success = false,
                    message = "Gagal kirim ke $cleanPhone: $errMsg",
                    target = cleanPhone,
                    detail = responseBody
                )
            }
        } catch (e: Exception) {
            WaSendResult(
                success = false,
                message = "Koneksi ke Fonnte terputus: ${e.message}",
                target = cleanPhone,
                detail = e.toString()
            )
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Check Fonnte Account & Device Status.
     */
    suspend fun checkDeviceStatus(token: String): WaDeviceStatus = withContext(Dispatchers.IO) {
        if (token.isBlank()) {
            return@withContext WaDeviceStatus(
                success = false,
                status = "error",
                message = "API Token Fonnte belum diisi"
            )
        }

        var connection: HttpURLConnection? = null
        try {
            val url = URL(FONNTE_DEVICE_URL)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 20000
                doInput = true
                setRequestProperty("Authorization", token.trim())
            }

            val responseCode = connection.responseCode
            val inputStream = if (responseCode in 200..299) connection.inputStream else connection.errorStream
            val responseBody = BufferedReader(InputStreamReader(inputStream ?: connection.inputStream, "UTF-8")).use {
                it.readText()
            }

            val json = try { JSONObject(responseBody) } catch (_: Exception) { JSONObject() }
            val status = json.optBoolean("status", false)
            val devStatus = json.optString("device_status", if (status) "connect" else "disconnect")
            val name = json.optString("name", json.optString("device", ""))
            val devicePhone = json.optString("device", "")
            val quota = json.optString("quota", "-")
            val expired = json.optString("expired", "-")
            val msg = json.optString("message", json.optString("reason", ""))

            if (status) {
                WaDeviceStatus(
                    success = true,
                    status = devStatus,
                    deviceName = name,
                    devicePhone = devicePhone,
                    quota = quota,
                    expired = expired,
                    message = if (devStatus.equals("connect", true)) "WhatsApp Terhubung & Siap Digunakan" else "WhatsApp $devStatus"
                )
            } else {
                WaDeviceStatus(
                    success = false,
                    status = "error",
                    message = if (msg.isNotBlank()) msg else "Token tidak valid (HTTP $responseCode)"
                )
            }
        } catch (e: Exception) {
            WaDeviceStatus(
                success = false,
                status = "error",
                message = "Gagal menghubungi server Fonnte: ${e.message}"
            )
        } finally {
            connection?.disconnect()
        }
    }

    suspend fun sendAttendanceNotification(
        token: String,
        targetPhone: String,
        studentName: String,
        className: String,
        status: String,
        time: String,
        date: String,
        institutionName: String,
        customTemplate: String = ""
    ): WaSendResult {
        val cleanPhone = normalizePhoneNumber(targetPhone)
        if (cleanPhone.isBlank()) {
            return WaSendResult(false, "Nomor WhatsApp orang tua kosong", targetPhone)
        }
        if (token.isBlank()) {
            return WaSendResult(false, "Token Fonnte belum diatur", cleanPhone)
        }

        val template = customTemplate.ifBlank {
            """
Assalamu'alaikum Warahmatullahi Wabarakatuh,

Yth. Orang Tua / Wali dari *{nama}*,
Diberitahukan bahwa ananda:
👤 *Nama:* {nama}
🏫 *Kelas:* {kelas}
📅 *Tanggal:* {tanggal}
⏰ *Waktu:* {waktu} WIB
📋 *Status:* *{status}*

Terima kasih atas perhatian dan kerjasama Bapak/Ibu.
Wassalamu'alaikum Warahmatullahi Wabarakatuh.

— *Sistem Presensi {lembaga}*
            """.trimIndent()
        }

        val message = template
            .replace("{nama}", studentName)
            .replace("{kelas}", className)
            .replace("{tanggal}", date)
            .replace("{waktu}", time)
            .replace("{status}", status)
            .replace("{lembaga}", institutionName)

        return sendMessage(token, cleanPhone, message)
    }

    /**
     * Unified dispatcher: sends message via active provider in MosqueConfig (FONNTE or MPWA).
     */
    suspend fun sendMessage(
        config: MosqueConfig,
        targetPhone: String,
        messageText: String
    ): WaSendResult {
        return if (config.waGatewayProvider.equals("MPWA", ignoreCase = true)) {
            val apiKey = config.mpwaApiKey.ifBlank { config.waGatewayToken }
            sendViaMpwa(
                baseUrl = config.mpwaBaseUrl.ifBlank { DEFAULT_MPWA_URL },
                apiKey = apiKey,
                sender = config.mpwaSenderNumber,
                targetPhone = targetPhone,
                messageText = messageText
            )
        } else {
            sendMessage(config.waGatewayToken, targetPhone, messageText)
        }
    }

    /**
     * Unified device status check via active provider in MosqueConfig (FONNTE or MPWA).
     */
    suspend fun checkDeviceStatus(config: MosqueConfig): WaDeviceStatus {
        return if (config.waGatewayProvider.equals("MPWA", ignoreCase = true)) {
            val apiKey = config.mpwaApiKey.ifBlank { config.waGatewayToken }
            checkMpwaDeviceStatus(
                baseUrl = config.mpwaBaseUrl.ifBlank { DEFAULT_MPWA_URL },
                apiKey = apiKey,
                sender = config.mpwaSenderNumber
            )
        } else {
            checkDeviceStatus(config.waGatewayToken)
        }
    }

    /**
     * Send WhatsApp text message via MPWA Gateway (POST /api/send-message).
     */
    suspend fun sendViaMpwa(
        baseUrl: String,
        apiKey: String,
        sender: String,
        targetPhone: String,
        messageText: String
    ): WaSendResult = withContext(Dispatchers.IO) {
        val cleanPhone = normalizePhoneNumber(targetPhone)
        val cleanSender = normalizePhoneNumber(sender)
        val cleanUrl = baseUrl.trim().trimEnd('/')

        if (cleanUrl.isBlank()) {
            return@withContext WaSendResult(false, "URL Server MPWA belum diisi", targetPhone)
        }
        if (apiKey.isBlank()) {
            return@withContext WaSendResult(false, "API Key MPWA belum diisi", cleanPhone)
        }
        if (cleanSender.length < 9) {
            return@withContext WaSendResult(false, "Nomor Pengirim (Sender) MPWA tidak valid ($sender)", cleanPhone)
        }
        if (cleanPhone.length < 9) {
            return@withContext WaSendResult(false, "Nomor WhatsApp tujuan ($targetPhone) tidak valid", targetPhone)
        }

        var connection: HttpURLConnection? = null
        try {
            val url = URL("$cleanUrl/api/send-message")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 20000
                doOutput = true
                doInput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("x-api-key", apiKey.trim())
            }

            val payload = JSONObject().apply {
                put("api_key", apiKey.trim())
                put("sender", cleanSender)
                put("number", cleanPhone)
                put("message", messageText)
            }

            OutputStreamWriter(connection.outputStream, "UTF-8").use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            val responseCode = connection.responseCode
            val inputStream = if (responseCode in 200..299) connection.inputStream else connection.errorStream
            val responseBody = BufferedReader(InputStreamReader(inputStream ?: connection.inputStream, "UTF-8")).use {
                it.readText()
            }

            val json = try { JSONObject(responseBody) } catch (_: Exception) { JSONObject() }
            val statusVal = json.opt("status")
            val isOkStatus = when (statusVal) {
                is Boolean -> statusVal
                is String -> statusVal.equals("true", true) || statusVal.equals("ok", true) || statusVal.equals("success", true)
                else -> json.optBoolean("success", responseCode in 200..299)
            }
            val msg = json.optString("msg", json.optString("message", json.optString("error", "")))

            if (responseCode in 200..299 && isOkStatus) {
                WaSendResult(
                    success = true,
                    message = "Pesan MPWA berhasil dikirim ke $cleanPhone",
                    target = cleanPhone,
                    detail = responseBody
                )
            } else {
                val errMsg = if (msg.isNotBlank()) msg else "Gagal kirim via MPWA (HTTP $responseCode)"
                WaSendResult(
                    success = false,
                    message = "Gagal kirim ke $cleanPhone: $errMsg",
                    target = cleanPhone,
                    detail = responseBody
                )
            }
        } catch (e: Exception) {
            WaSendResult(
                success = false,
                message = "Koneksi ke MPWA ($cleanUrl) terputus: ${e.message}",
                target = cleanPhone,
                detail = e.toString()
            )
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Send WhatsApp media message via MPWA Gateway (POST /api/send-media).
     */
    suspend fun sendMediaViaMpwa(
        baseUrl: String,
        apiKey: String,
        sender: String,
        targetPhone: String,
        mediaUrl: String,
        caption: String = ""
    ): WaSendResult = withContext(Dispatchers.IO) {
        val cleanPhone = normalizePhoneNumber(targetPhone)
        val cleanSender = normalizePhoneNumber(sender)
        val cleanUrl = baseUrl.trim().trimEnd('/')

        if (cleanUrl.isBlank() || apiKey.isBlank() || cleanSender.length < 9 || cleanPhone.length < 9 || mediaUrl.isBlank()) {
            return@withContext WaSendResult(false, "Parameter pengiriman media MPWA belum lengkap", targetPhone)
        }

        var connection: HttpURLConnection? = null
        try {
            val url = URL("$cleanUrl/api/send-media")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 25000
                doOutput = true
                doInput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("x-api-key", apiKey.trim())
            }

            val payload = JSONObject().apply {
                put("api_key", apiKey.trim())
                put("sender", cleanSender)
                put("number", cleanPhone)
                put("url", mediaUrl.trim())
                if (caption.isNotBlank()) put("caption", caption)
            }

            OutputStreamWriter(connection.outputStream, "UTF-8").use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            val responseCode = connection.responseCode
            val inputStream = if (responseCode in 200..299) connection.inputStream else connection.errorStream
            val responseBody = BufferedReader(InputStreamReader(inputStream ?: connection.inputStream, "UTF-8")).use {
                it.readText()
            }

            val json = try { JSONObject(responseBody) } catch (_: Exception) { JSONObject() }
            val statusVal = json.opt("status")
            val isOkStatus = when (statusVal) {
                is Boolean -> statusVal
                is String -> statusVal.equals("true", true) || statusVal.equals("ok", true) || statusVal.equals("success", true)
                else -> json.optBoolean("success", responseCode in 200..299)
            }
            val msg = json.optString("msg", json.optString("message", ""))

            if (responseCode in 200..299 && isOkStatus) {
                WaSendResult(true, "Media MPWA berhasil dikirim ke $cleanPhone", cleanPhone, responseBody)
            } else {
                WaSendResult(false, if (msg.isNotBlank()) msg else "Gagal kirim media MPWA (HTTP $responseCode)", cleanPhone, responseBody)
            }
        } catch (e: Exception) {
            WaSendResult(false, "Koneksi ke MPWA terputus: ${e.message}", cleanPhone, e.toString())
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Check MPWA Device Status via GET /api/devices.
     */
    suspend fun checkMpwaDeviceStatus(
        baseUrl: String,
        apiKey: String,
        sender: String = ""
    ): WaDeviceStatus = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().trimEnd('/')
        if (cleanUrl.isBlank()) {
            return@withContext WaDeviceStatus(false, "error", message = "URL Server MPWA belum diisi")
        }
        if (apiKey.isBlank()) {
            return@withContext WaDeviceStatus(false, "error", message = "API Key MPWA belum diisi")
        }

        var connection: HttpURLConnection? = null
        try {
            val encodedKey = URLEncoder.encode(apiKey.trim(), "UTF-8")
            val url = URL("$cleanUrl/api/devices?api_key=$encodedKey")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15000
                readTimeout = 20000
                doInput = true
                setRequestProperty("x-api-key", apiKey.trim())
            }

            val responseCode = connection.responseCode
            val inputStream = if (responseCode in 200..299) connection.inputStream else connection.errorStream
            val responseBody = BufferedReader(InputStreamReader(inputStream ?: connection.inputStream, "UTF-8")).use {
                it.readText()
            }

            if (responseCode !in 200..299) {
                val errJson = try { JSONObject(responseBody) } catch (_: Exception) { JSONObject() }
                val errMsg = errJson.optString("message", errJson.optString("msg", "HTTP $responseCode"))
                return@withContext WaDeviceStatus(false, "error", message = "MPWA Error: $errMsg")
            }

            val cleanSender = normalizePhoneNumber(sender)
            val json = try { JSONObject(responseBody) } catch (_: Exception) { null }
            val arr = when {
                json != null && json.has("data") && json.optJSONArray("data") != null -> json.getJSONArray("data")
                json != null && json.has("devices") && json.optJSONArray("devices") != null -> json.getJSONArray("devices")
                responseBody.trim().startsWith("[") -> org.json.JSONArray(responseBody)
                else -> null
            }

            if (arr != null && arr.length() > 0) {
                var matchedObj: JSONObject? = null
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val devNum = normalizePhoneNumber(item.optString("body", item.optString("number", item.optString("sender", item.optString("device", item.optString("phone", ""))))))
                    if (cleanSender.isNotBlank() && devNum == cleanSender) {
                        matchedObj = item
                        break
                    }
                    if (matchedObj == null) matchedObj = item
                }
                val dev = matchedObj!!
                val rawStatus = dev.optString("status", dev.optString("state", dev.optString("connection", "")))
                val isConnected = rawStatus.equals("connect", true) ||
                    rawStatus.equals("connected", true) ||
                    rawStatus.equals("open", true) ||
                    rawStatus.equals("authenticated", true) ||
                    rawStatus.equals("ready", true) ||
                    dev.optBoolean("connected", false)
                val devName = dev.optString("name", dev.optString("pushName", "MPWA Device"))
                val devPhone = dev.optString("body", dev.optString("number", dev.optString("sender", dev.optString("phone", cleanSender))))

                WaDeviceStatus(
                    success = true,
                    status = if (isConnected) "connect" else rawStatus.ifBlank { "disconnect" },
                    deviceName = devName,
                    devicePhone = devPhone,
                    quota = "Unlimited (MPWA)",
                    expired = "Server Aktif",
                    message = if (isConnected) "MPWA Terhubung & Siap Digunakan" else "MPWA Status: ${rawStatus.ifBlank { "Terputus" }}"
                )
            } else {
                val ok = json?.optBoolean("status", true) ?: true
                WaDeviceStatus(
                    success = ok,
                    status = if (ok) "connect" else "disconnect",
                    deviceName = "MPWA Server",
                    devicePhone = cleanSender.ifBlank { "-" },
                    quota = "Unlimited (MPWA)",
                    expired = "-",
                    message = if (ok) "API Key MPWA Valid (Belum ada device terdeteksi di /api/devices)" else (json?.optString("message", "Device tidak ditemukan") ?: "Error")
                )
            }
        } catch (e: Exception) {
            WaDeviceStatus(
                success = false,
                status = "error",
                message = "Gagal menghubungi server MPWA ($cleanUrl): ${e.message}"
            )
        } finally {
            connection?.disconnect()
        }
    }
}
