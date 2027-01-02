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

package generics

import org.mases.jcobridge.netreflection.JCOReflector
import org.mases.jcobridge.netreflection.NetString
import system.Console
import system.Environment
import system.Int32
import system.collections.generic.IEnumerable_1
import system.collections.generic.IEnumerable_1Implementation
import system.collections.generic.IEnumerable_1Listener
import system.collections.generic.List_1
import system.linq.Enumerable
import kotlin.system.exitProcess

/** Typed iteration of .NET enumerables, and Java collections seen by .NET as enumerables. */
object GenericEnumerables {

    @Throws(Throwable::class)
    @JvmStatic
    fun main(args: Array<String>) {
        JCOReflector.init(args)
        try {
            testTypedIteration()
            testJavaSource()
            testJavaFailure()
            testEnumerationFailure()
            Console.WriteLine("Exiting with success")
            Environment.Exit(0)
        } catch (tre: Throwable) {
            tre.printStackTrace()
            exitProcess(-1)
        }
    }

    private fun testTypedIteration() {
        val list = object : List_1<Int32>() {}
        for (i in 1..3) list.Add(Int32.valueOf(i))
        val numbers: IEnumerable_1<Int32> = IEnumerable_1Implementation<Int32>(list.getJCOInstance())

        var sum = 0
        for (item in numbers.asIterable()) sum += item.getValue()
        check(sum == 6) { "Typed iteration: $sum" }

        // the result of a LINQ query
        @Suppress("UNCHECKED_CAST")
        val all = Enumerable.Concat<Int32>(numbers, numbers) as IEnumerable_1<Int32>
        var count = 0
        for (item in all.asIterable()) count++
        check(count == 6) { "LINQ result: $count" }

        var raw = 0
        for (item in all) raw++
        check(raw == 6) { "Untyped LINQ result: $raw" }
    }

    private fun testJavaSource() {
        val source = object : IEnumerable_1Listener<Int32>(listOf(Int32.valueOf(1), Int32.valueOf(2))) {}

        val list = object : List_1<Int32>() {}
        list.AddRange(source)
        list.AddRange(source) // enumerated again
        check(list.getCount() == 4) { "AddRange: ${list.getCount()}" }
        check(list.ToArray()[3].getValue() == 2) { "Wrong element" }

        val names = object : List_1<NetString>() {}
        names.AddRange(object : IEnumerable_1Listener<NetString>(listOf(NetString.valueOf("abc"))) {})
        check(names.ToArray()[0].getValue() == "abc") { "String element" }
    }

    // a failure of the .NET enumerator must not look like the end of the elements
    private fun testEnumerationFailure() {
        val list = object : List_1<Int32>() {}
        list.Add(Int32.valueOf(1))
        list.Add(Int32.valueOf(2))
        val numbers: IEnumerable_1<Int32> = IEnumerable_1Implementation<Int32>(list.getJCOInstance())

        var failed = false
        try {
            for (item in numbers.asIterable()) list.Add(item)
        } catch (expected: RuntimeException) {
            failed = true
        }
        check(failed) { "Typed loop: the change of the list was not reported" }

        failed = false
        try {
            for (item in numbers) list.Add(Int32.valueOf(3))
        } catch (expected: RuntimeException) {
            failed = true
        }
        check(failed) { "Untyped loop: the change of the list was not reported" }
    }

    private fun testJavaFailure() {
        val failing = Iterable<Int32> { throw IllegalStateException("thrown by the Java source") }
        try {
            object : List_1<Int32>() {}.AddRange(object : IEnumerable_1Listener<Int32>(failing) {})
        } catch (expected: Throwable) {
            if (!expected.stackTraceToString().contains("thrown by the Java source")) throw expected
            println("Expected exception received from .NET")
            return
        }
        throw AssertionError("The Java exception was swallowed")
    }
}
