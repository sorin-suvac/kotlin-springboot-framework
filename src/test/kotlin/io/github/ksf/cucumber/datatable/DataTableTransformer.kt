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

package io.github.ksf.cucumber.datatable

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import io.cucumber.java.DataTableType
import io.cucumber.java.DefaultDataTableEntryTransformer
import io.github.ksf.model.Category
import io.github.ksf.model.Pet
import io.github.ksf.model.Tag
import java.lang.reflect.Type

class DataTableTransformer {

    private val objectMapper: ObjectMapper = jacksonObjectMapper()

    @DefaultDataTableEntryTransformer
    fun defaultDataTableEntry(fromValue: Map<String, String>, toValueType: Type): Any {
        return objectMapper.convertValue(fromValue, objectMapper.constructType(toValueType))
    }

    @DataTableType
    fun petEntry(entry: Map<String, String>): Pet {
        return Pet(
            name = entry["name"]!!,
            photoUrls = entry["photoUrls"]!!
                .split(",")
                .map { it.trim() },

            category = entry["category"]
                ?.takeIf { it.isNotBlank() }
                ?.let { Category(name = it) },

            tags = entry["tags"]
                ?.takeIf { it.isNotBlank() }
                ?.split(",")
                ?.map { Tag(name = it.trim()) },

            status = entry["status"]
                ?.takeIf { it.isNotBlank() }
                ?.let {
                    Pet.Status.entries.first { status ->
                        status.value.equals(it, ignoreCase = true)
                    }
                }
        )
    }
}
