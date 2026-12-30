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
import system.UInt32
import system.collections.generic.KeyValuePair_2
import system.collections.generic.LinkedList_1
import system.threading.tasks.Task
import system.threading.tasks.Task_1
import kotlin.system.exitProcess

/** Properties whose type is a type parameter of the class. */
object GenericTypedProperties {

    @Throws(Throwable::class)
    @JvmStatic
    fun main(args: Array<String>) {
        JCOReflector.init(args)
        try {
            testTaskResult()
            testKeyValuePair()
            testSetterAndNull()
            Console.WriteLine("Exiting with success")
            Environment.Exit(0)
        } catch (tre: Throwable) {
            tre.printStackTrace()
            exitProcess(-1)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun testTaskResult() {
        val number = Task.FromResult<Int32>(Int32.valueOf(5)) as Task_1<Int32>
        check(number.getResult().getValue() == 5) { "Int32 result" }

        val text = Task.FromResult<NetString>(NetString.valueOf("abc")) as Task_1<NetString>
        check(text.getResult().getValue() == "abc") { "String result" }
    }

    private fun testKeyValuePair() {
        val pair = object : KeyValuePair_2<NetString, UInt32>(NetString.valueOf("seven"), UInt32.Parse("7")) {}
        check(pair.getKey().getValue() == "seven") { "Key" }
        val value: UInt32 = pair.getValue() // a .NET object
        check(value.CompareTo(UInt32.Parse("7")) == 0) { "Value" }
    }

    private fun testSetterAndNull() {
        val list = object : LinkedList_1<Int32>() {}
        val node = list.AddLast(Int32.valueOf(1)) // created by .NET
        check(node.getValue().getValue() == 1) { "Value of the node" }
        node.setValue(Int32.valueOf(9))
        check(node.getValue().getValue() == 9) { "Value after the setter" }

        val names = object : LinkedList_1<NetString>() {}
        val name = names.AddLast(NetString.valueOf("abc"))
        name.setValue(null)
        check(name.getValue() == null) { "A null value must stay null" }
    }
}
