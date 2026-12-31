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
import system.Action_1
import system.Comparison_1
import system.Console
import system.Environment
import system.Func_2
import system.Int32
import system.collections.generic.IEnumerable_1Implementation
import system.collections.generic.List_1
import system.linq.Enumerable
import kotlin.system.exitProcess

/** Delegates created from functions of the language. */
object DelegateLambdas {

    @Throws(Throwable::class)
    @JvmStatic
    fun main(args: Array<String>) {
        JCOReflector.init(args)
        try {
            testLambdas()
            Console.WriteLine("Exiting with success")
            Environment.Exit(0)
        } catch (tre: Throwable) {
            tre.printStackTrace()
            exitProcess(-1)
        }
    }

    private fun testLambdas() {
        val list = object : List_1<Int32>() {}
        for (i in 1..3) list.Add(Int32.valueOf(i))

        val greaterThanOne = Func_2.of(Int32::class.java, system.Boolean::class.java) { value ->
            system.Boolean.valueOf(value.getValue() > 1)
        }
        val source = IEnumerable_1Implementation<Int32>(list.getJCOInstance())
        val count = Enumerable.Count<Int32>(Enumerable.Where<Int32>(source, greaterThanOne))
        check(count == 2) { "Func: $count" }

        list.Sort(Comparison_1.of(Int32::class.java) { x, y -> y.getValue().compareTo(x.getValue()) })
        check(list.ToArray()[0].getValue() == 3) { "Comparison" }

        var sum = 0
        list.ForEach(Action_1.of(Int32::class.java) { value -> sum += value.getValue() })
        check(sum == 6) { "Action: $sum" }
    }
}
