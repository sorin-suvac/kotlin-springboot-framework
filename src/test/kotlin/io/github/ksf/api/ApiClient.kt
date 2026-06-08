/*
 * Copyright (c) 2026 Sorin Suvac
 *
 * Author: Sorin Suvac <suvacsorin@gmail.com>
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to use,
 * copy, modify, and distribute the Software, subject to the following conditions:
 *
 * - The Software may not be sold or used for commercial purposes.
 * - The above copyright notice and this permission notice shall be included in all
 *   copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package io.github.ksf.api

import io.github.ksf.api.metrics.RequestDurationListener
import io.github.ksf.utils.PropertiesClient
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Component

@Component
class ApiClient(private val requestDurationListener: RequestDurationListener) {

    companion object {
        private val LOGGER = LogManager.getLogger(ApiClient::class.java)
        private val MEDIA_TYPE = PropertiesClient.getProperty("contentType").toMediaType()
    }

    private val client = OkHttpClient.Builder().eventListenerFactory { requestDurationListener }.build()
    private val response = ThreadLocal<ApiResponse>()
    private lateinit var baseUrl: String

    fun get(url: String): ApiResponse {
        val request = buildRequest("GET", url)
        val response = execute(request)
        return response
    }

    fun post(url: String, body: String): ApiResponse {
        val request = buildRequest("POST", url, body)
        val response = execute(request)
        return response
    }

    fun put(url: String, body: String): ApiResponse {
        val request = buildRequest("PUT", url, body)
        val response = execute(request)
        return response
    }

    fun delete(url: String): ApiResponse {
        val request = buildRequest("DELETE", url)
        val response = execute(request)
        return response
    }

    fun getResponse(): ApiResponse {
        return response.get()
    }

    fun setResponse(rs: ApiResponse) {
        response.set(rs)
    }

    fun getBaseUrl(): String {
        return baseUrl
    }

    fun setBaseUrl(url: String) {
        baseUrl = url
    }

    private fun buildRequest(verb: String, url: String, body: String = ""): Request {
        LOGGER.debug("buildRequest: {}, {}, {}", verb, url, body)
        var request = Request.Builder().url(url)
        when (verb) {
            "GET" -> request = request.get()
            "POST" -> request = request.post(body.toRequestBody(MEDIA_TYPE))
            "PUT" -> request = request.put(body.toRequestBody(MEDIA_TYPE))
            "DELETE" -> request = request.delete()
        }
        return request.build()
    }

    private fun execute(request: Request): ApiResponse {
        client.newCall(request).execute().use { response ->
            val rs = ApiResponse(response.code, response.body?.string() ?: "null")
            LOGGER.debug("execute: {}, {}", rs.code, rs.body)
            return rs
        }
    }
}
