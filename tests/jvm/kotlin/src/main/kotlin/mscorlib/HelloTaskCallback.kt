/*
 *  MIT License
 *
 *  Copyright (c) 2020-2026 MASES s.r.l.
 *
 *  Permission is hereby granted, free of charge, to any person obtaining a copy
 *  of this software and associated documentation files (the "Software"), to deal
 *  in the Software without restriction, including without limitation the rights
 *  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *  copies of the Software, and to permit persons to whom the Software is
 *  furnished to do so, subject to the following conditions:
 *
 *  The above copyright notice and this permission notice shall be included in all
 *  copies or substantial portions of the Software.
 *
 *  THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *  IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *  FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *  AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *  LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *  OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 *  SOFTWARE.
 */

package mscorlib

import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import org.mases.jcobridge.netreflection.JCOReflector
import system.Action_1
import system.Console
import system.Environment
import system.threading.tasks.Task
import kotlin.system.exitProcess

/** Probe for the asynchronous support: .NET calls Java from its thread pool. */
object HelloTaskCallback {

    @Throws(Throwable::class)
    @JvmStatic
    fun main(args: Array<String>) {
        JCOReflector.init(args)
        try {
            testContinuations(1)
            testContinuations(50)
            Console.WriteLine("Exiting with success")
            Environment.Exit(0)
        } catch (tre: Throwable) {
            tre.printStackTrace()
            exitProcess(-1)
        }
    }

    private fun testContinuations(count: Int) {
        val done = CountDownLatch(count)
        val succeeded = AtomicInteger()
        val foreign = AtomicInteger()
        val caller = Thread.currentThread()
        // the delegates and the tasks must stay alive until the callbacks arrive
        val alive = mutableListOf<Any>()

        repeat(count) {
            val continuation = object : Action_1<Task>() {
                override fun Invoke(antecedent: Task) {
                    try {
                        // a call back into .NET from the callback
                        if (antecedent.getIsCompleted() && !antecedent.getIsFaulted() && !antecedent.getIsCanceled()) succeeded.incrementAndGet()
                        if (Thread.currentThread() !== caller) foreign.incrementAndGet()
                    } catch (e: Throwable) {
                        e.printStackTrace()
                    } finally {
                        done.countDown()
                    }
                }
            }
            val delay = Task.Delay(200)
            alive.add(continuation)
            alive.add(delay)
            alive.add(delay.ContinueWith(continuation))
        }

        check(done.await(60, TimeUnit.SECONDS)) { "Callbacks not received: ${done.count} of $count" }
        check(succeeded.get() == count) { "Successful antecedents: ${succeeded.get()} of $count" }
        println("$count callbacks, ${foreign.get()} from other threads, ${alive.size} objects kept")
        check(foreign.get() == count) { "The callbacks did not come from the thread pool" }
    }
}
