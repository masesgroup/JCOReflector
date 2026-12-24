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

package proxy

import org.mases.jcobridge.netreflection.*
import system.IDisposableImplementation
import system.IDisposableListener
import system.collections.generic.Dictionary_2
import system.collections.generic.IEqualityComparer_1Listener
import system.Console
import system.Environment
import system.Int32
import kotlin.system.exitProcess

/** The generated listeners of IEqualityComparer<T> and IDisposable (issue #496). */
object InterfaceListenerOthers {

    @Throws(Throwable::class)
    @JvmStatic
    fun main(args: Array<String>) {
        JCOReflector.init(args)
        try {
            testEqualityComparer()
            testDisposable()
            Console.WriteLine("Exiting with success")
            Environment.Exit(0)
        } catch (tre: Throwable) {
            tre.printStackTrace()
            exitProcess(-1)
        }
    }

    // .NET keeps the comparer and uses it after a Java garbage collection
    private fun testEqualityComparer() {
        val map = newIgnoreCaseDictionary()
        map.Add(NetString.valueOf("abc"), Int32.valueOf(1))
        System.gc()
        Thread.sleep(500)
        System.gc()
        check(map.ContainsKey(NetString.valueOf("ABC"))) { "The Java comparer was not used" }
    }

    // only .NET refers to the listener once this function returns
    private fun newIgnoreCaseDictionary(): Dictionary_2<NetString, Int32> {
        val ignoreCase = object : IEqualityComparer_1Listener<NetString>() {
            override fun EqualsGeneric(x: NetString, y: NetString): Boolean = x.getValue().equals(y.getValue(), ignoreCase = true)

            override fun GetHashCode(value: NetString): Int = value.getValue().lowercase().hashCode()
        }
        return object : Dictionary_2<NetString, Int32>(ignoreCase) {}
    }

    private fun testDisposable() {
        var calls = 0
        object : IDisposableListener() {
            override fun Dispose() {
                calls++
            }
        }.use { listener ->
            // the call goes through .NET
            IDisposableImplementation(listener.getJCOInstance()).Dispose()
        }
        check(calls == 1) { "Expected 1 call of Dispose, got $calls" }
    }
}
