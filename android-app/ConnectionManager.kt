

package com.nexo.phone

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class ConnectionManager {

    @Volatile
    private var tvAddress: String? = null

    @Volatile
    var isConnected: Boolean = false
        private set

    suspend fun connect(ipAddress: String, port: Int = 8765): Boolean {
        val cleanIp = ipAddress.trim()
        if (cleanIp.isBlank() || port !in 1..65535) {
            return false
        }

        val baseUrl = "http://$cleanIp:$port"

        return withContext(Dispatchers.IO) {
            try {
                val connection = URL("$baseUrl/api/status")
                    .openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.connectTimeout = 4000
                connection.readTimeout = 4000

                val success = connection.responseCode in 200..299
                connection.disconnect()

                if (success) {
                    tvAddress = baseUrl
                    isConnected = true
                }

                success
            } catch (_: Exception) {
                isConnected = false
                tvAddress = null
                false
            }
        }
    }

    suspend fun sendCommand(
        action: String,
        data: JSONObject = JSONObject()
    ): Boolean {
        val baseUrl = tvAddress ?: return false

        return withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null

            try {
                connection = URL("$baseUrl/api/command")
                    .openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                connection.doOutput = true
                connection.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=utf-8"
                )

                val body = JSONObject().apply {
                    put("action", action)
                    put("data", data)
                }

                OutputStreamWriter(
                    connection.outputStream,
                    Charsets.UTF_8
                ).use {
                    it.write(body.toString())
                }

                connection.responseCode in 200..299
            } catch (_: Exception) {
                false
            } finally {
                connection?.disconnect()
            }
        }
    }

    suspend fun getStatus(): JSONObject? {
        val baseUrl = tvAddress ?: return null

        return withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null

            try {
                connection = URL("$baseUrl/api/status")
                    .openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.connectTimeout = 4000
                connection.readTimeout = 4000

                if (connection.responseCode !in 200..299) {
                    return@withContext null
                }

                BufferedReader(
                    InputStreamReader(connection.inputStream)
                ).use { reader ->
                    JSONObject(reader.readText())
                }
            } catch (_: Exception) {
                null
            } finally {
                connection?.disconnect()
            }
        }
    }

    fun disconnect() {
        tvAddress = null
        isConnected = false
    }
}
