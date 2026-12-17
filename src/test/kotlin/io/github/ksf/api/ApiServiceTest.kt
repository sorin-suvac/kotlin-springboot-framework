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

import io.github.ksf.api.metrics.RequestMetricsComponent
import io.github.ksf.cucumber.context.ScenarioContext
import io.github.ksf.model.Category
import io.github.ksf.model.Pet
import io.github.ksf.model.Tag
import io.github.ksf.utils.JsonUtils
import io.github.ksf.utils.PropertiesClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.assertj.core.api.Assertions.assertThat
import org.testng.annotations.AfterMethod
import org.testng.annotations.BeforeMethod
import org.testng.annotations.Test

class ApiServiceTest {

    private lateinit var server: MockWebServer
    private lateinit var originalBaseUrl: String
    private lateinit var scenarioContext: ScenarioContext
    private lateinit var requestMetricsComponent: RequestMetricsComponent
    private lateinit var petService: PetService

    @BeforeMethod
    fun setUp() {
        originalBaseUrl = PropertiesClient.getProperty("baseUrl")
        server = MockWebServer()
        server.start()
        scenarioContext = ScenarioContext()
        requestMetricsComponent = RequestMetricsComponent()
        val apiClient = ApiClient(requestMetricsComponent)
        petService = PetService(ApiService(apiClient, scenarioContext, server.url("/v2/").toString()))
    }

    @AfterMethod
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `pet service posts a pet and stores its typed response`() {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """{"id":42,"name":"Luna","photoUrls":["https://example.com/photo1.jpg"],"category":{"name":"dog"},"tags":[{"name":"t1"},{"name":"t2"}],"status":"available"}"""
                )
        )
        val pet = Pet(
            name = "Luna",
            photoUrls = listOf("https://example.com/photo1.jpg"),
            category = Category(name = "dog"),
            tags = listOf(Tag(name = "t1"), Tag(name = "t2")),
            status = Pet.Status.AVAILABLE
        )

        petService.createPets(listOf(pet))

        val request = server.takeRequest()
        assertThat(request.method).isEqualTo("POST")
        assertThat(request.path).isEqualTo("/v2/pet")
        val requestJson = JsonUtils.mapper.readTree(request.body.readUtf8())
        assertThat(requestJson["name"].asText()).isEqualTo("Luna")
        assertThat(requestJson["status"].asText()).isEqualTo("available")

        val response = scenarioContext.getResponse()
        assertThat(response.code).isEqualTo(200)
        val actualPet = JsonUtils.fromJson<Pet>(response.body)
        assertThat(actualPet.id).isEqualTo(42L)
        assertThat(actualPet.name).isEqualTo(pet.name)
        assertThat(actualPet.photoUrls).isEqualTo(pet.photoUrls)
        assertThat(actualPet.category?.name).isEqualTo(pet.category?.name)
        assertThat(actualPet.tags.orEmpty().map { it.name }).containsExactly("t1", "t2")
        assertThat(actualPet.status).isEqualTo(Pet.Status.AVAILABLE)
        assertThat(requestMetricsComponent.getRequestDuration()).isGreaterThanOrEqualTo(0L)
        assertThat(PropertiesClient.getProperty("baseUrl")).isEqualTo(originalBaseUrl)
    }
}