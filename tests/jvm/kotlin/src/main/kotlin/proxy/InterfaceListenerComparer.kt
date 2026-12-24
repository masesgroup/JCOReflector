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
import system.collections.generic.IComparer_1Listener
import system.collections.generic.List_1
import system.Console
import system.Environment
import system.Int32
import kotlin.system.exitProcess

/** The generated listener of IComparer<T> (issue #496). */
object InterfaceListenerComparer {

    @Throws(Throwable::class)
    @JvmStatic
    fun main(args: Array<String>) {
        JCOReflector.init(args)
        try {
            testSort()
            Console.WriteLine("Exiting with success")
            Environment.Exit(0)
        } catch (tre: Throwable) {
            tre.printStackTrace()
            exitProcess(-1)
        }
    }

    private fun testSort() {
        object : IComparer_1Listener<Int32>() {
            override fun Compare(x: Int32, y: Int32): Int = y.getValue().compareTo(x.getValue())
        }.use { descending ->
            val list = object : List_1<Int32>() {}
            list.Add(Int32.valueOf(1))
            list.Add(Int32.valueOf(2))
            list.Sort(descending)
            check(list.ToArray()[0].getValue() == 2) { "Sort ignored the Java comparer" }
        }
    }
}
