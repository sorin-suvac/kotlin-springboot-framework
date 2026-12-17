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
import io.github.ksf.api.PetService
import io.github.ksf.cucumber.context.ScenarioContext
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
    private lateinit var petService: PetService

    @Autowired
    private lateinit var scenarioContext: ScenarioContext

    @When("I get pet with id {string}")
    fun iGetPetWithId(id: String) {
        LOGGER.debug("iGetPetWithId: {}", id)
        petService.getPet(id)
    }

    @Then("the pet is available")
    fun thePetIsAvailable() {
        val pet = JsonUtils.fromJson<Pet>(scenarioContext.getResponse().body)
        assertThat(pet.status).`as`("assert pet status").isEqualTo(Pet.Status.AVAILABLE)
    }

    @When("I create a new pet")
    fun createNewPet(pets: List<Pet>) {
        petService.createPets(pets)
    }

    @Then("the response matches the pet")
    fun theResponseMatchesThePet(expectedPet: Pet) {
        val actualPet = JsonUtils.fromJson<Pet>(scenarioContext.getResponse().body)
        assertThat(actualPet.id).`as`("assert server assigned pet id").isNotNull()
        assertThat(actualPet.name).isEqualTo(expectedPet.name)
        assertThat(actualPet.photoUrls).isEqualTo(expectedPet.photoUrls)
        assertThat(actualPet.category?.name).isEqualTo(expectedPet.category?.name)
        assertThat(actualPet.tags.orEmpty().map { it.name })
            .containsExactlyElementsOf(expectedPet.tags.orEmpty().map { it.name })
        assertThat(actualPet.status).isEqualTo(expectedPet.status)
    }
}
