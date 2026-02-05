import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.util.concurrent.Executors

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080

    val server = HttpServer.create(InetSocketAddress(port), 0)
    server.executor = Executors.newFixedThreadPool(
        (Runtime.getRuntime().availableProcessors().coerceAtLeast(2))
    )

    server.createContext("/health") { ex ->
        ex.respondText(200, "ok\n", contentType = "text/plain; charset=utf-8")
    }

    server.createContext("/") { ex ->
        val body =
            """{"service":"kotlin-server","time":"${Instant.now()}","path":"${ex.requestURI.path}"}""" + "\n"
        ex.respondText(200, body, contentType = "application/json; charset=utf-8")
    }

    server.start()
    println("Listening on http://0.0.0.0:$port")
}

private fun HttpExchange.respondText(
    status: Int,
    body: String,
    contentType: String,
) {
    val bytes = body.toByteArray(StandardCharsets.UTF_8)
    responseHeaders.set("Content-Type", contentType)
    sendResponseHeaders(status, bytes.size.toLong())
    responseBody.use { it.write(bytes) }
}

