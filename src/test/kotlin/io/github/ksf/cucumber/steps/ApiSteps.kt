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

package io.github.ksf.cucumber.steps

import io.cucumber.java.Before
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import io.github.ksf.api.ApiClient
import io.github.ksf.api.metrics.RequestMetricsComponent
import io.github.ksf.utils.JsonUtils
import io.github.ksf.utils.PropertiesClient
import org.apache.logging.log4j.LogManager
import org.assertj.core.api.Assertions.assertThat
import org.springframework.beans.factory.annotation.Autowired

class ApiSteps {

    companion object {
        private val LOGGER = LogManager.getLogger(ApiSteps::class.java)
    }

    @Autowired
    private lateinit var apiClient: ApiClient

    @Autowired
    private lateinit var requestMetricsComponent: RequestMetricsComponent

    @Before("@api")
    fun setBaseUrl() {
        apiClient.setBaseUrl(PropertiesClient.getProperty("baseUrl"))
    }

    @When("I send GET request to {string}")
    fun iSendGetRequestTo(endpoint: String) {
        val url = apiClient.getBaseUrl() + endpoint
        LOGGER.debug("iSendGetRequestTo: {}", url)
        val response = apiClient.get(url)
        apiClient.setResponse(response)
    }

    @When("I send POST request to {string}")
    fun iSendPostRequestTo(endpoint: String, body: Any) {
        val url = apiClient.getBaseUrl() + endpoint
        val bodyJson = JsonUtils.toJson(body)
        LOGGER.debug("iSendPostRequestTo: {}, {}", url, bodyJson)
        val response = apiClient.post(url, bodyJson)
        apiClient.setResponse(response)
    }

    @When("I send PUT request to {string}")
    fun iSendPutRequestTo(endpoint: String, body: Any) {
        val url = apiClient.getBaseUrl() + endpoint
        val bodyJson = JsonUtils.toJson(body)
        LOGGER.debug("iSendPutRequestTo: {}, {}", url, bodyJson)
        val response = apiClient.put(url, bodyJson)
        apiClient.setResponse(response)
    }

    @When("I send DELETE request to {string}")
    fun iSendDeleteRequestTo(endpoint: String) {
        val url = apiClient.getBaseUrl() + endpoint
        LOGGER.debug("iSendDeleteRequestTo: {}", url)
        val response = apiClient.delete(url)
        apiClient.setResponse(response)
    }

    @Then("the response code is {int}")
    fun theResponseCodeIs(code: Int) {
        LOGGER.debug("theResponseCodeIs: {}", apiClient.getResponse().code)
        LOGGER.debug("requestDuration: {}", requestMetricsComponent.getRequestDuration())
        assertThat(apiClient.getResponse().code)
            .`as`("assert status code, response body: %s", apiClient.getResponse().body)
            .isEqualTo(code)
    }

    @Then("the response body contains {string}")
    fun theResponseBodyContains(text: String) {
        LOGGER.debug("theResponseBodyContains: {}", apiClient.getResponse().body)
        assertThat(apiClient.getResponse().body).`as`("assert response body contains %s", text).contains(text)
    }

    @Then("the request duration takes under {int} ms")
    fun theRequestDurationTakesUnder(maxDuration: Int) {
        LOGGER.debug("theRequestDurationTakesUnder - request duration={}", requestMetricsComponent.getRequestDuration())
        assertThat(requestMetricsComponent.getRequestDuration()).`as`("assert request duration").isLessThan(maxDuration)
    }
}
