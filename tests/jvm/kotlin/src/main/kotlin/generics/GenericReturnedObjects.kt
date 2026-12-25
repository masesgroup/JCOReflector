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
import system.Console
import system.Environment
import system.Int32
import system.UInt32
import system.collections.generic.IEnumerable_1Implementation
import system.collections.generic.List_1
import system.linq.Enumerable
import kotlin.system.exitProcess

/** Generic objects created by .NET, and methods whose type arguments are explicit (sub-issues of #509). */
object GenericReturnedObjects {

    @Throws(Throwable::class)
    @JvmStatic
    fun main(args: Array<String>) {
        JCOReflector.init(args)
        try {
            testReturnedObjects()
            testExplicitTypeArguments()
            Console.WriteLine("Exiting with success")
            Environment.Exit(0)
        } catch (tre: Throwable) {
            tre.printStackTrace()
            exitProcess(-1)
        }
    }

    private fun testReturnedObjects() {
        val list = object : List_1<Int32>() {}
        list.Add(Int32.valueOf(1))
        list.Add(Int32.valueOf(2))

        check(list.GetRange(1, 1).ToArray()[0].getValue() == 2) { "GetRange" }
        check(list.GetRange(0, 0).ToArray().isEmpty()) { "Empty GetRange" }

        val copy = Enumerable.ToList<Int32>(IEnumerable_1Implementation<Int32>(list.getJCOInstance()))
        check(copy.ToArray().size == 2) { "ToList" }
    }

    private fun testExplicitTypeArguments() {
        check(Enumerable.Count<UInt32>(Enumerable.Empty<UInt32>(UInt32::class.java)) == 0) { "Empty" }

        val numbers = object : List_1<UInt32>() {}
        numbers.Add(UInt32.Parse("7"))
        val source = IEnumerable_1Implementation<UInt32>(numbers.getJCOInstance())
        check(Enumerable.Count<UInt32>(Enumerable.OfType<UInt32>(UInt32::class.java, source)) == 1) { "OfType" }
        check(Enumerable.Count<UInt32>(Enumerable.Cast<UInt32>(UInt32::class.java, source)) == 1) { "Cast" }
    }
}
