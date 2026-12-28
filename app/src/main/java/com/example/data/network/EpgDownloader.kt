package com.example.data.network

import android.content.Context
import com.example.R
import com.example.data.parser.ParsedEpgProgram
import com.example.data.parser.XmltvParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import java.util.zip.GZIPInputStream

class EpgLoadException(message: String, cause: Throwable? = null) : Exception(message, cause)

class EpgDownloader(
    private val context: Context,
    private val parser: XmltvParser = XmltvParser()
) {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .protocols(listOf(Protocol.HTTP_1_1))
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    suspend fun downloadAndParse(
        rawUrl: String,
        onProgress: ((bytesRead: Long, totalBytes: Long) -> Unit)? = null,
        onChannelIcons: (suspend (Map<String, String>) -> Unit)? = null,
        onBatch: suspend (batch: List<ParsedEpgProgram>, channelDisplayNames: Map<String, List<String>>) -> Unit
    ): Map<String, List<String>> = withContext(Dispatchers.IO) {
        val url = rawUrl.trim()
        if (url.isEmpty()) throw EpgLoadException(context.getString(R.string.error_empty_epg_url))
        val lower = url.lowercase()
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            throw EpgLoadException(context.getString(R.string.error_invalid_url))
        }

        val file = File(context.cacheDir, "epg_download.tmp")
        try {
            // 1) Надёжная загрузка в файл (докачка + повторы)
            downloadToFile(url, file) { done, total ->
                onProgress?.invoke(if (total > 0) done * 150L / total else 0L, 1000L)
            }

            // 2) Разбор уже полностью скачанного файла
            try {
                openXml(file, onProgress).use { xml ->
                    parser.parseStreaming(xml, onBatch = onBatch, onChannelIcons = onChannelIcons)
                }
            } catch (e: IOException) {
                // битый gzip — файл мог докачаться криво
                file.delete()
                throw e
            }
        } catch (e: EpgLoadException) {
            throw e
        } catch (e: SocketTimeoutException) {
            throw EpgLoadException(context.getString(R.string.error_timeout_playlist), e)
        } catch (e: UnknownHostException) {
            throw EpgLoadException(context.getString(R.string.error_network_epg), e)
        } catch (e: IOException) {
            throw EpgLoadException(context.getString(R.string.error_network_epg), e)
        } catch (e: IllegalArgumentException) {
            throw EpgLoadException(context.getString(R.string.error_invalid_url), e)
        } catch (e: Exception) {
            throw EpgLoadException(context.getString(R.string.error_parse_epg), e)
        } finally {
            file.delete()
        }
    }

    private suspend fun downloadToFile(
        url: String,
        file: File,
        onProgress: ((Long, Long) -> Unit)?
    ) {
        file.delete() // каждый новый запуск начинается с чистого файла
        var lastError: Exception? = null
        for (attempt in 1..MAX_ATTEMPTS) {
            try {
                val have = if (file.exists()) file.length() else 0L
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "MelTiVi/1.0 (Android IPTV Player)")
                    .header("Accept-Encoding", "identity")
                    .apply { if (have > 0) header("Range", "bytes=$have-") }
                    .get()
                    .build()

                client.newCall(request).execute().use { resp ->
                    if (resp.code == 416) return // файл уже полный
                    if (!resp.isSuccessful) {
                        if (resp.code in 400..499 && resp.code != 408 && resp.code != 429) {
                            throw EpgLoadException(context.getString(R.string.error_http_epg, resp.code))
                        }
                        throw IOException("HTTP ${resp.code}")
                    }
                    val body = resp.body ?: throw IOException("empty body")
                    val append = resp.code == 206 && have > 0
                    if (!append) file.delete()
                    val base = if (append) have else 0L
                    val len = body.contentLength()
                    val total = if (len > 0) len + base else -1L

                    FileOutputStream(file, append).use { out ->
                        body.byteStream().use { input ->
                            val buf = ByteArray(64 * 1024)
                            var done = base
                            while (true) {
                                val n = input.read(buf)
                                if (n < 0) break
                                out.write(buf, 0, n)
                                done += n
                                onProgress?.invoke(done, total)
                            }
                        }
                    }
                    if (total > 0 && file.length() < total) {
                        throw IOException("Обрыв: ${file.length()}/$total")
                    }
                }
                return
            } catch (e: EpgLoadException) {
                throw e
            } catch (e: Exception) {
                lastError = e
                delay(minOf(2000L * attempt, 15000L))
            }
        }
        throw lastError ?: IOException("EPG download failed")
    }

    private fun openXml(file: File, onProgress: ((Long, Long) -> Unit)?): InputStream {
        val counting = CountingInputStream(FileInputStream(file), file.length().coerceAtLeast(1L), onProgress)
        val raw = counting.buffered(256 * 1024)
        raw.mark(2)
        val b1 = raw.read()
        val b2 = raw.read()
        raw.reset()
        return if (b1 == 0x1f && b2 == 0x8b) GZIPInputStream(raw, 64 * 1024) else raw
    }

    private companion object {
        const val MAX_ATTEMPTS = 8
    }
}

/** Считает прочитанные байты файла и переводит их в шкалу 150..950 из 1000. */
private class CountingInputStream(
    input: InputStream,
    private val size: Long,
    private val callback: ((Long, Long) -> Unit)?
) : java.io.FilterInputStream(input) {
    private var consumed = 0L
    private var last = -1L

    private fun report(n: Long) {
        if (n <= 0) return
        consumed += n
        val p = minOf(150L + consumed * 800L / size, 950L)
        if (p != last) {
            last = p
            callback?.invoke(p, 1000L)
        }
    }

    override fun read(): Int {
        val b = super.read()
        if (b >= 0) report(1)
        return b
    }

    override fun read(b: ByteArray, off: Int, len: Int): Int {
        val n = super.read(b, off, len)
        if (n > 0) report(n.toLong())
        return n
    }
}
