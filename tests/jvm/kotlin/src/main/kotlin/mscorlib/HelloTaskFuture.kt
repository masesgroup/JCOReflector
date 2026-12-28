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

import java.util.concurrent.CancellationException
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit
import org.mases.jcobridge.netreflection.JCOBridgeInstance
import org.mases.jcobridge.netreflection.JCOReflector
import org.mases.jcobridge.netreflection.NetGenericMethod
import org.mases.jcobridge.netreflection.NetString
import org.mases.jcobridge.netreflection.NetTasks
import system.Console
import system.Environment
import system.Int32
import system.threading.CancellationTokenSource
import system.threading.tasks.Task
import system.threading.tasks.Task_1
import kotlin.system.exitProcess

/** .NET tasks seen as CompletableFuture, and Java futures seen as tasks. */
object HelloTaskFuture {

    @Throws(Throwable::class)
    @JvmStatic
    fun main(args: Array<String>) {
        JCOReflector.init(args)
        try {
            testResults()
            testConcurrent()
            testFailure()
            testCancellation()
            testToTask()
            Console.WriteLine("Exiting with success")
            Environment.Exit(0)
        } catch (tre: Throwable) {
            tre.printStackTrace()
            exitProcess(-1)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun testResults() {
        NetTasks.toFuture(Task.Delay(100)).get(30, TimeUnit.SECONDS)

        val number = Task.FromResult<Int32>(Int32.valueOf(5)) as Task_1<Int32>
        val value = NetTasks.toFuture(number).get(30, TimeUnit.SECONDS).getValue()
        check(value == 5) { "Int32 result: $value" }

        val text = Task.FromResult<NetString>(NetString.valueOf("abc")) as Task_1<NetString>
        val read = NetTasks.toFuture(text).get(30, TimeUnit.SECONDS).getValue()
        check(read == "abc") { "String result: $read" }
    }

    private fun testConcurrent() {
        val futures = Array(50) { NetTasks.toFuture(Task.Delay(100 + it)) }
        System.gc() // the pending callbacks must survive
        CompletableFuture.allOf(*futures).get(60, TimeUnit.SECONDS)
    }

    private fun testFailure() {
        val exception = JCOBridgeInstance.getInstance("mscorlib")
            .GetType("System.InvalidOperationException, mscorlib").NewObject("failed in .NET")
        val handle = NetGenericMethod.invokeWithTypes(
            Task.className, Task.assemblyFullName, "FromException", arrayOf<Class<*>>(Int32::class.java), exception)
        val failed = Task_1<Int32>(handle)
        try {
            NetTasks.toFuture(failed).get(30, TimeUnit.SECONDS)
        } catch (expected: ExecutionException) {
            if (expected.cause?.message?.contains("failed in .NET") != true) throw expected
            return
        }
        throw AssertionError("The failure of the task was not reported")
    }

    private fun testCancellation() {
        val source = CancellationTokenSource()
        val task = Task.Delay(60000, source.getToken())
        val future = NetTasks.toFuture(task, source)
        future.cancel(false)
        var i = 0
        while (i++ < 100 && !task.getIsCanceled()) Thread.sleep(100)
        check(task.getIsCanceled()) { "The .NET task was not cancelled" }

        // and the other way round: a task cancelled by .NET cancels the future
        try {
            NetTasks.toFuture(task).get(30, TimeUnit.SECONDS)
        } catch (expected: CancellationException) {
            return
        }
        throw AssertionError("The cancellation of the task was not reported")
    }

    // the other way round: .NET sees a Java future as a task
    private fun testToTask() {
        val answer = Int32.valueOf(42)
        val number = NetTasks.toTask(CompletableFuture.supplyAsync { answer }, Int32::class.java)
        val value = NetTasks.toFuture(number).get(30, TimeUnit.SECONDS).getValue()
        check(value == 42) { "Result from Java: $value" }

        val pending = CompletableFuture<Any>()
        val task = NetTasks.toTask(pending)
        check(!task.getIsCompleted()) { "The task is completed before the future" }
        pending.completeExceptionally(IllegalStateException("failed in Java"))
        var reported = false
        try {
            NetTasks.toFuture(task).get(30, TimeUnit.SECONDS)
        } catch (expected: ExecutionException) {
            if (expected.cause?.message?.contains("failed in Java") != true) throw expected
            reported = true
        }
        check(reported) { "The failure of the future was not reported" }

        val abandoned = CompletableFuture<Any>()
        val cancelled = NetTasks.toTask(abandoned)
        abandoned.cancel(false)
        check(cancelled.getIsCanceled()) { "The task was not cancelled" }
    }
}
