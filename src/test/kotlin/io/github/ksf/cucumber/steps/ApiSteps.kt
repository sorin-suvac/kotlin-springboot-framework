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

import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import io.github.ksf.api.ApiService
import io.github.ksf.api.metrics.RequestMetricsComponent
import io.github.ksf.cucumber.context.ScenarioContext
import org.apache.logging.log4j.LogManager
import org.assertj.core.api.Assertions.assertThat
import org.springframework.beans.factory.annotation.Autowired

class ApiSteps {

    companion object {
        private val LOGGER = LogManager.getLogger(ApiSteps::class.java)
    }

    @Autowired
    private lateinit var apiService: ApiService

    @Autowired
    private lateinit var scenarioContext: ScenarioContext

    @Autowired
    private lateinit var requestMetricsComponent: RequestMetricsComponent

    @When("I send GET request to {string}")
    fun iSendGetRequestTo(endpoint: String) {
        LOGGER.debug("iSendGetRequestTo: {}", endpoint)
        apiService.get(endpoint)
    }

    @When("I send POST request to {string}")
    fun iSendPostRequestTo(endpoint: String, body: Any) {
        LOGGER.debug("iSendPostRequestTo: {}", endpoint)
        apiService.post(endpoint, body)
    }

    @When("I send PUT request to {string}")
    fun iSendPutRequestTo(endpoint: String, body: Any) {
        LOGGER.debug("iSendPutRequestTo: {}", endpoint)
        apiService.put(endpoint, body)
    }

    @When("I send DELETE request to {string}")
    fun iSendDeleteRequestTo(endpoint: String) {
        LOGGER.debug("iSendDeleteRequestTo: {}", endpoint)
        apiService.delete(endpoint)
    }

    @Then("the response code is {int}")
    fun theResponseCodeIs(code: Int) {
        val response = scenarioContext.getResponse()
        LOGGER.debug("theResponseCodeIs: {}", response.code)
        LOGGER.debug("requestDuration: {}", requestMetricsComponent.getRequestDuration())
        assertThat(response.code)
            .`as`("assert status code, response body: %s", response.body)
            .isEqualTo(code)
    }

    @Then("the request duration takes under {int} ms")
    fun theRequestDurationTakesUnder(maxDuration: Int) {
        LOGGER.debug("theRequestDurationTakesUnder - request duration={}", requestMetricsComponent.getRequestDuration())
        assertThat(requestMetricsComponent.getRequestDuration())
            .`as`("assert request duration")
            .isLessThan(maxDuration.toLong())
    }
}
