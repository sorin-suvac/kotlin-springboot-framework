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

package io.github.ksf.api.metrics

import okhttp3.Call
import okhttp3.EventListener
import java.io.IOException

class RequestDurationListener(private val requestMetricsComponent: RequestMetricsComponent) : EventListener() {

    private var callStartNanos: Long = 0

    override fun callStart(call: Call) {
        requestMetricsComponent.setRequestDuration(0)
        callStartNanos = System.nanoTime()
    }

    override fun callEnd(call: Call) {
        recordDuration()
    }

    override fun callFailed(call: Call, ioe: IOException) {
        recordDuration()
    }

    private fun recordDuration() {
        val durationMs = (System.nanoTime() - callStartNanos) / 1_000_000
        requestMetricsComponent.setRequestDuration(durationMs)
    }
}
