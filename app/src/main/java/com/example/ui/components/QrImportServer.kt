package com.example.ui.components

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.util.concurrent.atomic.AtomicBoolean

class QrImportServer(private val ports: List<Int> = listOf(8080, 8081, 8888, 9090)) {

    private val running = AtomicBoolean(false)
    private var serverSocket: ServerSocket? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    suspend fun start(
        onPlaylist: suspend (name: String, url: String, epgUrl: String?) -> Unit
    ): Result<String> = runCatching {
        withContext(Dispatchers.IO) {
            var usedPort: Int? = null
            var lastError: Exception? = null
            for (port in ports) {
                val socket: ServerSocket
                try {
                    socket = ServerSocket(port)
                } catch (e: Exception) {
                    lastError = e
                    continue
                }
                usedPort = port
                serverSocket = socket
                running.set(true)
                scope.launch {
                    while (running.get()) {
                        val client = try {
                            socket.accept()
                        } catch (e: Exception) {
                            if (running.get()) continue else break
                        }
                        launch { handleClient(client, onPlaylist) }
                    }
                }
                return@withContext "http://${localIpAddress()}:$usedPort"
            }
            throw IllegalStateException("No free port. Last error: ${lastError?.message}")
        }
    }

    fun stop() {
        running.set(false)
        runCatching { serverSocket?.close() }
        serverSocket = null
        scope.cancel()
    }

    private suspend fun handleClient(
        client: Socket,
        onPlaylist: suspend (name: String, url: String, epgUrl: String?) -> Unit
    ) {
        client.use { sock ->
            try {
                sock.soTimeout = 10_000
                val input = sock.getInputStream()
                val output = sock.getOutputStream()

                val requestLine = readLine(input) ?: return
                val parts = requestLine.split(" ")
                if (parts.size < 2) {
                    respond(output, 400, "text/plain; charset=utf-8", "Bad request".toByteArray(Charsets.UTF_8))
                    return
                }
                val method = parts[0]
                val path = parts[1].substringBefore("?")

                var contentLength = 0
                while (true) {
                    val line = readLine(input) ?: break
                    if (line.isEmpty()) break
                    if (line.startsWith("Content-Length:", ignoreCase = true)) {
                        contentLength = line.substringAfter(":").trim().toIntOrNull() ?: 0
                    }
                }

                val body = if (contentLength > 0) readBody(input, contentLength) else ByteArray(0)

                when {
                    method == "GET" && path == "/" -> {
                        val html = formHtml().toByteArray(Charsets.UTF_8)
                        respond(output, 200, "text/html; charset=utf-8", html)
                    }
                    method == "POST" && path == "/api/playlist" -> {
                        val params = parseForm(body.toString(Charsets.UTF_8))
                        val name = params["name"].orEmpty().trim()
                        val url = params["url"].orEmpty().trim()
                        val epg = params["epgUrl"].orEmpty().trim()
                        if (url.isEmpty()) {
                            respond(output, 400, "text/plain; charset=utf-8", "URL обязателен".toByteArray(Charsets.UTF_8))
                        } else {
                            onPlaylist(name, url, epg.ifEmpty { null })
                            respond(output, 200, "text/plain; charset=utf-8", "OK".toByteArray(Charsets.UTF_8))
                        }
                    }
                    else -> respond(output, 404, "text/plain; charset=utf-8", "Not found".toByteArray(Charsets.UTF_8))
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun readLine(input: InputStream): String? {
        val buf = ByteArrayOutputStream()
        while (true) {
            val b = input.read()
            if (b == -1) {
                return if (buf.size() == 0) null else buf.toString(Charsets.UTF_8.name())
            }
            if (b == '\n'.code) break
            if (b != '\r'.code) buf.write(b)
        }
        return buf.toString(Charsets.UTF_8.name())
    }

    private fun readBody(input: InputStream, length: Int): ByteArray {
        val buf = ByteArray(length)
        var read = 0
        while (read < length) {
            val n = input.read(buf, read, length - read)
            if (n <= 0) break
            read += n
        }
        return if (read == length) buf else buf.copyOf(read)
    }

    private fun parseForm(body: String): Map<String, String> {
        val result = HashMap<String, String>()
        if (body.isBlank()) return result
        for (pair in body.split("&")) {
            val idx = pair.indexOf('=')
            if (idx <= 0) continue
            val key = URLDecoder.decode(pair.substring(0, idx), "UTF-8")
            val value = URLDecoder.decode(pair.substring(idx + 1), "UTF-8")
            result[key] = value
        }
        return result
    }

    private fun localIpAddress(): String {
        return runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return@runCatching "127.0.0.1"
            for (iface in interfaces) {
                if (!iface.isUp || iface.isLoopback) continue
                for (addr in iface.inetAddresses) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        val host = addr.hostAddress
                        if (!host.isNullOrBlank()) return@runCatching host
                    }
                }
            }
            "127.0.0.1"
        }.getOrDefault("127.0.0.1")
    }

    private fun respond(output: OutputStream, code: Int, contentType: String, body: ByteArray) {
        val status = when (code) {
            200 -> "OK"
            400 -> "Bad Request"
            404 -> "Not Found"
            else -> "OK"
        }
        val header = "HTTP/1.1 $code $status\r\n" +
            "Content-Type: $contentType\r\n" +
            "Content-Length: ${body.size}\r\n" +
            "Connection: close\r\n" +
            "\r\n"
        output.write(header.toByteArray(Charsets.UTF_8))
        output.write(body)
        output.flush()
    }

    private fun formHtml(): String = """
<!DOCTYPE html>
<html lang="ru">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>MelTiVi — импорт плейлиста</title>
<style>
body { font-family: sans-serif; background:#04121A; color:#E6F7FA; margin:0; padding:16px; }
h1 { font-size:20px; color:#4FC3E0; }
label { display:block; margin-top:14px; font-size:14px; color:#9CC9D6; }
input { width:100%; box-sizing:border-box; padding:12px; margin-top:6px; border-radius:10px; border:1px solid #2A4A5A; background:#0D2A38; color:#E6F7FA; font-size:16px; }
button { margin-top:20px; width:100%; padding:14px; border-radius:12px; border:none; background:#4FC3E0; color:#04121A; font-size:16px; font-weight:bold; }
</style>
</head>
<body>
<h1>Импорт плейлиста MelTiVi</h1>
<form method="post" action="/api/playlist">
<label>Название (необязательно)</label>
<input name="name" type="text" autocomplete="off">
<label>Ссылка на M3U-плейлист</label>
<input name="url" type="url" required autocomplete="off" placeholder="https://example.com/playlist.m3u8">
<label>Ссылка на телегид XMLTV (необязательно)</label>
<input name="epgUrl" type="url" autocomplete="off" placeholder="https://example.com/epg.xml.gz">
<button type="submit">Отправить на ТВ</button>
</form>
</body>
</html>
""".trimIndent()
}
