package io.freetubeapp.freetube.helpers

import android.util.Base64
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Sends the video (SABR) requests natively, so that they carry YouTube's Origin and Referer.
 * The WebView can't set those itself and its request interception can't read POST bodies,
 * so the page hands over the body first and then fetches https://HOST/id
 */
object SabrProxy {
  const val HOST = "sabr.pepehtube.invalid"

  private class Pending(val url: String, val body: ByteArray)

  private val pending = ConcurrentHashMap<String, Pending>()

  fun prepare(url: String, base64Body: String): String {
    val id = UUID.randomUUID().toString()
    pending[id] = Pending(url, Base64.decode(base64Body, Base64.DEFAULT))
    return id
  }

  fun handle(id: String, userAgent: String): WebResourceResponse {
    val request = pending.remove(id) ?: return failure()

    return try {
      val url = URL(request.url)
      // only ever talk to YouTube's video servers
      if (url.protocol != "https" || !url.host.endsWith(".googlevideo.com")) {
        return failure()
      }

      val connection = url.openConnection() as HttpURLConnection
      connection.connectTimeout = 15000
      connection.readTimeout = 30000
      // ne pas suivre une redirection hors de googlevideo.com
      connection.instanceFollowRedirects = false
      connection.requestMethod = "POST"
      connection.doOutput = true
      connection.setRequestProperty("User-Agent", userAgent)
      connection.setRequestProperty("Origin", "https://www.youtube.com")
      connection.setRequestProperty("Referer", "https://www.youtube.com/")
      connection.setRequestProperty("Content-Type", "application/x-protobuf")
      connection.setRequestProperty("Accept", "application/vnd.yt-ump")
      connection.setRequestProperty("Accept-Encoding", "identity")
      connection.outputStream.use { it.write(request.body) }

      val status = connection.responseCode
      // WebResourceResponse refuses redirect codes
      if (status in 300..399) {
        return failure()
      }

      val stream = (if (status >= 400) connection.errorStream else connection.inputStream)
        ?: ByteArrayInputStream(ByteArray(0))

      WebResourceResponse(
        "application/vnd.yt-ump",
        null,
        status,
        connection.responseMessage?.ifBlank { null } ?: "Status",
        corsHeaders,
        stream
      )
    } catch (_: Exception) {
      failure()
    }
  }

  private val corsHeaders = mapOf("Access-Control-Allow-Origin" to "*")

  private fun failure() = WebResourceResponse(
    "text/plain", null, 502, "Bad Gateway", corsHeaders, ByteArrayInputStream(ByteArray(0))
  )
}
