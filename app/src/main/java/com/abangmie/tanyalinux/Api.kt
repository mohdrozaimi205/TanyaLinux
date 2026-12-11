package com.abangmie.tanyalinux

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Hasil hantar soalan: nombor tiket, atau mesej ralat. */
sealed class Hasil {
    data class Berjaya(val nombor: Int) : Hasil()
    data class Gagal(val mesej: String) : Hasil()
}

object Api {
    private var workerUrl: String? = null

    /** Ambil link Worker dari config.json di GitHub Pages (sama dengan web app). */
    private fun dapatkanWorkerUrl(): String {
        workerUrl?.let { return it }
        val conn = URL(BuildConfig.CONFIG_URL + "?t=" + System.currentTimeMillis()).openConnection() as HttpURLConnection
        conn.connectTimeout = 15000
        conn.readTimeout = 15000
        try {
            val teks = conn.inputStream.bufferedReader().use { it.readText() }
            val url = JSONObject(teks).optString("workerUrl").trim()
            if (url.isEmpty() || url.contains("GANTI")) throw IllegalStateException("belum siap")
            workerUrl = url
            return url
        } finally {
            conn.disconnect()
        }
    }

    suspend fun hantar(soalan: String, distro: String, nama: String, ms: Long): Hasil = withContext(Dispatchers.IO) {
        val url = try {
            dapatkanWorkerUrl()
        } catch (e: Exception) {
            return@withContext Hasil.Gagal(
                if (e is IllegalStateException) "Sistem belum siap disambung. Cuba lagi nanti."
                else "Tiada sambungan internet. Cuba lagi."
            )
        }
        try {
            val badan = JSONObject()
                .put("soalan", soalan)
                .put("distro", distro)
                .put("nama", nama)
                .put("website", "")
                .put("ms", ms)
                .put("sumber", "apk")
                .toString()
            val conn = URL(url).openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.connectTimeout = 20000
            conn.readTimeout = 20000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            conn.outputStream.use { it.write(badan.toByteArray(Charsets.UTF_8)) }
            val kod = conn.responseCode
            val teks = (if (kod in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader()?.use { it.readText() } ?: "{}"
            conn.disconnect()
            val json = JSONObject(teks)
            if (kod in 200..299 && json.optBoolean("ok")) {
                Hasil.Berjaya(json.optInt("nombor"))
            } else {
                Hasil.Gagal(json.optString("ralat", "Gagal menghantar. Cuba lagi."))
            }
        } catch (e: Exception) {
            Hasil.Gagal("Tiada sambungan internet. Cuba lagi.")
        }
    }
}
