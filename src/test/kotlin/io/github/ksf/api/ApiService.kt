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

import io.github.ksf.cucumber.context.ScenarioContext
import io.github.ksf.utils.JsonUtils
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
class ApiService(
    private val apiClient: ApiClient,
    private val scenarioContext: ScenarioContext,
    @Value($$"${baseUrl}")
    baseUrl: String
) {

    private val baseUrl: HttpUrl = baseUrl.toHttpUrl()

    fun get(endpoint: String): ApiResponse {
        return record(apiClient.get(resolve(endpoint)))
    }

    fun post(endpoint: String, body: Any): ApiResponse {
        return record(apiClient.post(resolve(endpoint), JsonUtils.toJson(body)))
    }

    fun put(endpoint: String, body: Any): ApiResponse {
        return record(apiClient.put(resolve(endpoint), JsonUtils.toJson(body)))
    }

    fun delete(endpoint: String): ApiResponse {
        return record(apiClient.delete(resolve(endpoint)))
    }

    private fun resolve(endpoint: String): String {
        require(endpoint.isNotBlank()) { "API endpoint must not be blank" }
        return checkNotNull(baseUrl.resolve(endpoint.trimStart('/'))) {
            "Invalid API endpoint: $endpoint"
        }.toString()
    }

    private fun record(response: ApiResponse): ApiResponse {
        scenarioContext.recordResponse(response)
        return response
    }
}