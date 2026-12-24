package com.cyber004.masjidkutv.notification

import android.content.Context
import android.util.Log
import com.cyber004.masjidkutv.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.*
import java.net.HttpURLConnection
import java.net.URL
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*
import com.cyber004.masjidkutv.data.prayer.IndonesiaCityData

object TelegramBotManager {

    private const val TAG = "TelegramBotManager"
    private const val BASE_URL = "https://api.telegram.org/bot"

    /**
     * Parse various Indonesian currency input formats:
     * 500000, 500.000, 500rb, 500k, 1.5jt, 2juta, etc.
     */
    fun parseAmount(raw: String): Long? {
        val clean = raw.trim().lowercase()
        if (clean.isEmpty()) return null

        try {
            if (clean.endsWith("jt") || clean.endsWith("juta")) {
                val numStr = clean.replace("juta", "").replace("jt", "").replace(",", ".").trim()
                val num = numStr.toDoubleOrNull() ?: return null
                return (num * 1_000_000).toLong()
            }
            if (clean.endsWith("rb") || clean.endsWith("ribu") || clean.endsWith("k")) {
                val numStr = clean.replace("ribu", "").replace("rb", "").replace("k", "").replace(",", ".").trim()
                val num = numStr.toDoubleOrNull() ?: return null
                return (num * 1_000).toLong()
            }
            // Standard digits with optional dots
            val digitsOnly = clean.replace(".", "").replace(",", "")
            return digitsOnly.toLongOrNull()
        } catch (_: Exception) {
            return null
        }
    }

    fun formatRupiah(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
        return "Rp " + formatter.format(amount)
    }

    /**
     * Constructs the interactive Inline Keyboard JSON for main menu.
     */
    fun buildMainMenuKeyboard(): String {
        return JSONObject().apply {
            put("inline_keyboard", JSONArray().apply {
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🕌 Sholat & Waktu"); put("callback_data", "menu_sholat") })
                    put(JSONObject().apply { put("text", "🎨 Tampilan & Font"); put("callback_data", "menu_tampilan") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "💰 Keuangan & Kas"); put("callback_data", "menu_kas") })
                    put(JSONObject().apply { put("text", "🎧 Audio & Murottal"); put("callback_data", "menu_audio") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "📢 Informasi & Teks"); put("callback_data", "menu_info") })
                    put(JSONObject().apply { put("text", "⚡ Kontrol & Simulasi"); put("callback_data", "menu_kontrol") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "📋 Petugas Jum'at"); put("callback_data", "menu_jumat") })
                    put(JSONObject().apply { put("text", "🔄 Cek Status TV"); put("callback_data", "cmd_status") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "❓ Bantuan Command"); put("callback_data", "cmd_bantuan_all") })
                })
            })
        }.toString()
    }

    fun buildSholatMenuKeyboard(): String {
        return JSONObject().apply {
            put("inline_keyboard", JSONArray().apply {
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🕌 Jadwal Hari Ini"); put("callback_data", "cmd_jadwal") })
                    put(JSONObject().apply { put("text", "👳 Jadwal Imam Harian"); put("callback_data", "cmd_imam_info") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "📋 Petugas Sholat Jum'at"); put("callback_data", "menu_jumat") })
                    put(JSONObject().apply { put("text", "🔔 Atur Suara Beep Sholat"); put("callback_data", "menu_beep") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "⏳ Set Durasi Pra-Adzan"); put("callback_data", "cmd_set_preadzan") })
                    put(JSONObject().apply { put("text", "⏱️ Set Iqomah"); put("callback_data", "cmd_set_iqomah") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🕒 Format 24 Jam"); put("callback_data", "cmd_set_24h") })
                    put(JSONObject().apply { put("text", "🕤 Format 12 Jam (AM/PM)"); put("callback_data", "cmd_set_12h") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🔙 Kembali ke Menu Utama"); put("callback_data", "menu_main") })
                })
            })
        }.toString()
    }

    fun buildJumatMenuKeyboard(selectedWeek: Int = 1): String {
        val w = selectedWeek.coerceIn(1, 5)
        return JSONObject().apply {
            put("inline_keyboard", JSONArray().apply {
                // Baris 1: Pilihan Minggu 1 s/d 5
                put(JSONArray().apply {
                    for (i in 1..5) {
                        val label = if (i == w) "🔵 Mg $i" else "⚪ Mg $i"
                        put(JSONObject().apply {
                            put("text", label)
                            put("callback_data", "jumat_week_$i")
                        })
                    }
                })
                // Baris 2: Tombol Edit Khotib & Imam
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🎙️ Ubah Khotib"); put("callback_data", "jumat_edit_${w}_khotib") })
                    put(JSONObject().apply { put("text", "👳 Ubah Imam"); put("callback_data", "jumat_edit_${w}_imam") })
                })
                // Baris 3: Tombol Edit Muadzin & Bilal
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "📢 Ubah Muadzin"); put("callback_data", "jumat_edit_${w}_muadzin") })
                    put(JSONObject().apply { put("text", "🕋 Ubah Bilal"); put("callback_data", "jumat_edit_${w}_bilal") })
                })
                // Baris 4: Edit Cepat Sekaligus & Salin ke Semua
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "⚡ Edit Sekaligus"); put("callback_data", "jumat_edit_${w}_all") })
                    put(JSONObject().apply { put("text", "📋 Salin ke Semua Mg"); put("callback_data", "jumat_copy_all_$w") })
                })
                // Baris 5: Navigasi Kembali
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🕌 Menu Sholat"); put("callback_data", "menu_sholat") })
                    put(JSONObject().apply { put("text", "🔙 Menu Utama"); put("callback_data", "menu_main") })
                })
            })
        }.toString()
    }

    fun formatFridayScheduleMessage(
        mosqueName: String,
        schedules: List<FridaySchedule>,
        selectedWeek: Int = 1,
        activeWeek: Int = 1
    ): String {
        val w = selectedWeek.coerceIn(1, 5)
        val current = schedules.find { it.id == w.toLong() }
            ?: FridaySchedule(id = w.toLong(), date = "Jum'at Ke-$w", hijriDate = "", khotib = "-", imam = "-", muadzin = "-", bilal = "", khutbahTopic = "")

        val activeIndicator = if (w == activeWeek) " *(Jum'at Terdekat)*" else ""

        return """
            📋 *JADWAL PETUGAS SHOLAT JUM'AT*
            🏛️ *${mosqueName.ifBlank { "Masjid" }}*
            ━━━━━━━━━━━━━━━━━━━━
            📌 *PEKAN: MINGGU KE-$w*$activeIndicator
            • 🎙️ *Khotib:* ${current.khotib.ifBlank { "-" }}
            • 👳 *Imam:* ${current.imam.ifBlank { "-" }}
            • 📢 *Muadzin:* ${current.muadzin.ifBlank { "-" }}
            • 🕋 *Bilal / Muroqqi:* ${current.bilal.ifBlank { "-" }}
            ━━━━━━━━━━━━━━━━━━━━
            💡 *Cara Penggunaan:*
            • Tekan tombol *[Mg 1]* s/d *[Mg 5]* untuk melihat pekan lain.
            • Tekan tombol *Ubah* untuk mengganti nama petugas.
            • Atau ketik: `/setjumat $w <Khotib> | <Imam> | <Muadzin> | <Bilal>`
        """.trimIndent()
    }

    fun buildBeepMenuKeyboard(): String {
        return JSONObject().apply {
            put("inline_keyboard", JSONArray().apply {
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🎵 Preset Audio Khusus"); put("callback_data", "set_beep_custom_preset") })
                    put(JSONObject().apply { put("text", "🔔 Islamic Harp Chime"); put("callback_data", "set_beep_islamic") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🎶 Gentle Soft Beep"); put("callback_data", "set_beep_gentle") })
                    put(JSONObject().apply { put("text", "🔊 Tone Standar"); put("callback_data", "set_beep_default") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "▶️ Tes Suara Peringatan"); put("callback_data", "cmd_test_beep") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🔙 Menu Sholat"); put("callback_data", "menu_sholat") })
                })
            })
        }.toString()
    }

    fun buildTampilanMenuKeyboard(): String {
        return JSONObject().apply {
            put("inline_keyboard", JSONArray().apply {
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🌿 Tema Emerald Gold"); put("callback_data", "theme_emerald") })
                    put(JSONObject().apply { put("text", "🌌 Tema Midnight Kiswah"); put("callback_data", "theme_midnight") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🕌 Tema Ottoman Sapphire"); put("callback_data", "theme_sapphire") })
                    put(JSONObject().apply { put("text", "✨ Tema White Pearl"); put("callback_data", "theme_pearl") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "⏳ Font Pra-Adzan Normal"); put("callback_data", "font_pra_normal") })
                    put(JSONObject().apply { put("text", "⏳ Font Pra-Adzan Besar"); put("callback_data", "font_pra_besar") })
                    put(JSONObject().apply { put("text", "⏳ Jumbo"); put("callback_data", "font_pra_jumbo") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🕐 Font Jam Digital"); put("callback_data", "cmd_font_clock") })
                    put(JSONObject().apply { put("text", "🕌 Font Waktu Sholat"); put("callback_data", "cmd_font_prayer") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🔙 Kembali ke Menu Utama"); put("callback_data", "menu_main") })
                })
            })
        }.toString()
    }

    fun buildKasMenuKeyboard(): String {
        return JSONObject().apply {
            put("inline_keyboard", JSONArray().apply {
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "💰 Cek Saldo & Kas"); put("callback_data", "cmd_saldo") })
                    put(JSONObject().apply { put("text", "↩️ Batalkan Kas (Undo)"); put("callback_data", "cmd_batalkas") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "📊 Rekap Lengkap"); put("callback_data", "cmd_rekap_all") })
                    put(JSONObject().apply { put("text", "🟢 Rekap Masuk"); put("callback_data", "cmd_rekap_masuk") })
                    put(JSONObject().apply { put("text", "🔴 Rekap Keluar"); put("callback_data", "cmd_rekap_keluar") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "➕ Catat Masuk"); put("callback_data", "cmd_masuk") })
                    put(JSONObject().apply { put("text", "➖ Catat Keluar"); put("callback_data", "cmd_keluar") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🔙 Kembali ke Menu Utama"); put("callback_data", "menu_main") })
                })
            })
        }.toString()
    }

    fun buildAudioMenuKeyboard(): String {
        return JSONObject().apply {
            put("inline_keyboard", JSONArray().apply {
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🎧 Putar Murottal Sekarang"); put("callback_data", "cmd_murottal_on") })
                    put(JSONObject().apply { put("text", "⏹️ Matikan Semua Audio"); put("callback_data", "cmd_murottal_off") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🎙️ Ucapkan Kalimat (TTS)"); put("callback_data", "cmd_tts") })
                    put(JSONObject().apply { put("text", "🔊 Volume Audio TV"); put("callback_data", "cmd_volume_info") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🔙 Kembali ke Menu Utama"); put("callback_data", "menu_main") })
                })
            })
        }.toString()
    }

    fun buildInfoMenuKeyboard(): String {
        return JSONObject().apply {
            put("inline_keyboard", JSONArray().apply {
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "📢 Pengumuman Darurat"); put("callback_data", "cmd_darurat") })
                    put(JSONObject().apply { put("text", "❌ Tutup Darurat"); put("callback_data", "cmd_clear") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "📜 Tambah Running Text"); put("callback_data", "cmd_info") })
                    put(JSONObject().apply { put("text", "🕋 Berita Duka (Lelayu)"); put("callback_data", "cmd_lelayu") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🖼️ Kirim Foto Slide"); put("callback_data", "cmd_kirim_foto") })
                    put(JSONObject().apply { put("text", "📋 Kelola Slide TV"); put("callback_data", "cmd_slides") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "💐 Sambutan Tamu"); put("callback_data", "cmd_sambut_info") })
                    put(JSONObject().apply { put("text", "🔙 Kembali"); put("callback_data", "menu_main") })
                })
            })
        }.toString()
    }

    fun buildKontrolMenuKeyboard(): String {
        return JSONObject().apply {
            put("inline_keyboard", JSONArray().apply {
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "⏳ Tes Pra-Adzan (30s)"); put("callback_data", "cmd_sim_preadzan") })
                    put(JSONObject().apply { put("text", "🕌 Tes Pra-Adzan Jum'at"); put("callback_data", "cmd_sim_preadzan_friday") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "📢 Tes Layar Adzan"); put("callback_data", "cmd_sim_adhan") })
                    put(JSONObject().apply { put("text", "⏱️ Tes Layar Iqomah"); put("callback_data", "cmd_sim_iqomah") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🌙 Mode Standby"); put("callback_data", "cmd_standby") })
                    put(JSONObject().apply { put("text", "☀️ Mode Normal"); put("callback_data", "cmd_normal") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "💤 Mode Redup Malam"); put("callback_data", "cmd_malam") })
                    put(JSONObject().apply { put("text", "🔄 Restart / Cek TV"); put("callback_data", "cmd_status") })
                })
                put(JSONArray().apply {
                    put(JSONObject().apply { put("text", "🔙 Kembali ke Menu Utama"); put("callback_data", "menu_main") })
                })
            })
        }.toString()
    }

    /**
     * Deletes any active webhook to allow getUpdates long polling without 409 Conflict.
     */
    suspend fun deleteWebhook(token: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = URL("$BASE_URL$token/deleteWebhook?drop_pending_updates=false")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10000
                readTimeout = 10000
            }
            val ok = conn.responseCode == 200
            Log.i(TAG, "deleteWebhook result code: ${conn.responseCode}")
            ok
        } catch (e: Exception) {
            Log.e(TAG, "deleteWebhook error: ${e.message}")
            false
        }
    }

    /**
     * Calls getUpdates using long-polling.
     */
    suspend fun getUpdates(token: String, offset: Long, timeoutSeconds: Int = 20): String? = withContext(Dispatchers.IO) {
        try {
            val url = URL("$BASE_URL$token/getUpdates?offset=$offset&timeout=$timeoutSeconds")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15000
                readTimeout = (timeoutSeconds + 15) * 1000
            }

            val code = conn.responseCode
            if (code == 200) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                val err = conn.errorStream?.bufferedReader()?.readText() ?: ""
                Log.w(TAG, "getUpdates error $code: $err")
                if (code == 409) {
                    Log.i(TAG, "Detected webhook conflict (409). Clearing webhook...")
                    deleteWebhook(token)
                }
                null
            }
        } catch (e: Exception) {
            Log.d(TAG, "getUpdates poll notice: ${e.message}")
            null
        }
    }

    /**
     * Sends a text message to a specific Telegram chat with optional Inline Keyboard.
     */
    suspend fun sendMessage(
        token: String,
        chatId: Long,
        text: String,
        replyMarkupJson: String? = null,
        parseMode: String = "Markdown"
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = URL("$BASE_URL$token/sendMessage")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                doOutput = true
                connectTimeout = 10000
                readTimeout = 10000
            }

            val payload = JSONObject().apply {
                put("chat_id", chatId)
                put("text", text)
                if (parseMode.isNotBlank()) put("parse_mode", parseMode)
                if (!replyMarkupJson.isNullOrBlank()) {
                    put("reply_markup", JSONObject(replyMarkupJson))
                }
            }

            OutputStreamWriter(conn.outputStream, "UTF-8").use {
                it.write(payload.toString())
                it.flush()
            }

            val code = conn.responseCode
            if (code != 200) {
                val err = conn.errorStream?.bufferedReader()?.readText() ?: ""
                Log.w(TAG, "sendMessage error: $code - $err")
                // If failed due to Markdown formatting error (HTTP 400), retry as plain text!
                if (code == 400 && parseMode.isNotBlank()) {
                    Log.i(TAG, "Retrying sendMessage without Markdown parse_mode...")
                    return@withContext sendPlainMessage(token, chatId, text, replyMarkupJson)
                }
            }
            code == 200
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sendMessage: ${e.message}", e)
            false
        }
    }

    private suspend fun sendPlainMessage(
        token: String,
        chatId: Long,
        text: String,
        replyMarkupJson: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val cleanText = text.replace("*", "").replace("`", "").replace("_", "")
            val url = URL("$BASE_URL$token/sendMessage")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                doOutput = true
                connectTimeout = 10000
                readTimeout = 10000
            }
            val payload = JSONObject().apply {
                put("chat_id", chatId)
                put("text", cleanText)
                if (!replyMarkupJson.isNullOrBlank()) {
                    put("reply_markup", JSONObject(replyMarkupJson))
                }
            }
            OutputStreamWriter(conn.outputStream, "UTF-8").use {
                it.write(payload.toString())
                it.flush()
            }
            conn.responseCode == 200
        } catch (e: Exception) {
            Log.e(TAG, "sendPlainMessage error: ${e.message}")
            false
        }
    }

    /**
     * Answers callback query (removes loading clock in Telegram UI).
     */
    suspend fun answerCallbackQuery(
        token: String,
        callbackQueryId: String,
        text: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = URL("$BASE_URL$token/answerCallbackQuery")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                doOutput = true
                connectTimeout = 8000
                readTimeout = 8000
            }

            val payload = JSONObject().apply {
                put("callback_query_id", callbackQueryId)
                if (!text.isNullOrBlank()) put("text", text)
            }

            OutputStreamWriter(conn.outputStream, "UTF-8").use {
                it.write(payload.toString())
                it.flush()
            }

            conn.responseCode == 200
        } catch (e: Exception) {
            Log.e(TAG, "answerCallbackQuery error: ${e.message}")
            false
        }
    }

    /**
     * Downloads a photo sent via Telegram to app internal storage.
     */
    suspend fun downloadTelegramPhoto(
        context: Context,
        token: String,
        fileId: String
    ): String? = withContext(Dispatchers.IO) {
        try {
            // 1. getFile
            val getFileUrl = URL("$BASE_URL$token/getFile?file_id=$fileId")
            val conn1 = (getFileUrl.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10000
                readTimeout = 10000
            }
            if (conn1.responseCode != 200) return@withContext null
            val respStr = conn1.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(respStr)
            if (!json.optBoolean("ok", false)) return@withContext null
            val filePath = json.getJSONObject("result").getString("file_path")

            // 2. Download file stream
            val downloadUrl = URL("https://api.telegram.org/file/bot$token/$filePath")
            val conn2 = (downloadUrl.openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 30000
            }
            if (conn2.responseCode != 200) return@withContext null

            val slidesDir = File(context.filesDir, "media").apply { if (!exists()) mkdirs() }
            val ext = filePath.substringAfterLast(".", "jpg")
            val localFile = File(slidesDir, "tg_slide_${System.currentTimeMillis()}.$ext")

            conn2.inputStream.use { input ->
                FileOutputStream(localFile).use { output ->
                    input.copyTo(output)
                }
            }

            localFile.absolutePath
        } catch (e: Exception) {
            Log.e(TAG, "Failed to download Telegram photo: ${e.message}", e)
            null
        }
    }

    /**
     * Formats status message with complete TV information.
     */
    fun formatStatusMessage(
        config: MosqueConfig,
        schedule: PrayerSchedule?,
        nextPrayerInfo: NextPrayerInfo?,
        balance: Long,
        localIp: String
    ): String {
        val sdf = SimpleDateFormat("EEEE, d MMMM yyyy HH:mm", Locale("id", "ID"))
        sdf.timeZone = IndonesiaCityData.getTimeZone(config.timezone)
        val tzLabel = IndonesiaCityData.getTimezoneName(config.timezone)
        val nowStr = sdf.format(Date())
        val prayerTarget = nextPrayerInfo?.let { "${it.prayer.displayName} (${it.timeStr})" } ?: "-"
        val countdown = nextPrayerInfo?.formattedCountdown ?: "-"

        return """
            📺 *STATUS MASJIDKU-TV*
            🏛️ *${config.mosqueName.ifBlank { "Masjid" }}*
            ━━━━━━━━━━━━━━━━━━━━
            🕒 *Waktu TV:* $nowStr $tzLabel
            🌐 *IP Lokal TV:* `${localIp.ifBlank { "Offline" }}:8080`
            🕌 *Sholat Berikutnya:* $prayerTarget (⏳ $countdown)
            💰 *Saldo Kas:* ${formatRupiah(balance)}
            📢 *Pengumuman Darurat:* ${if (config.emergencyAlertText.isNotBlank()) config.emergencyAlertText else "Tidak ada (Normal)"}
            ━━━━━━━━━━━━━━━━━━━━
            Gunakan tombol menu atau ketik /menu untuk kontrol cepat.
        """.trimIndent()
    }
}
