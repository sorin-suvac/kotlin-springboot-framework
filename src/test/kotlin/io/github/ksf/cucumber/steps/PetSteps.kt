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

package io.github.ksf.cucumber.steps;

import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import io.github.ksf.api.ApiClient
import io.github.ksf.model.Pet
import io.github.ksf.utils.JsonUtils
import org.apache.logging.log4j.LogManager
import org.assertj.core.api.Assertions.assertThat
import org.springframework.beans.factory.annotation.Autowired

class PetSteps {

    companion object {
        private val LOGGER = LogManager.getLogger(PetSteps::class.java)
    }

    @Autowired
    private lateinit var apiClient: ApiClient

    @When("I get pet with id {string}")
    fun iGetPetWithId(id: String) {
        val url = apiClient.getBaseUrl() + "pet/" + id
        LOGGER.debug("iGetPetWithId: {}", url)
        val response = apiClient.get(url)
        apiClient.setResponse(response)
    }

    @Then("the pet is available")
    fun thePetIsAvailable() {
        assertThat(apiClient.getResponse().body).`as`("assert pet is available").contains("available")
    }

    @When("I create a new pet")
    fun createNewPet(pets: List<Pet>) {
        val url = apiClient.getBaseUrl() + "pet/"
        for (pet in pets) {
            apiClient.post(url, JsonUtils.toJson(pet))
            val response = apiClient.get(url)
            apiClient.setResponse(response)
        }
    }
}
