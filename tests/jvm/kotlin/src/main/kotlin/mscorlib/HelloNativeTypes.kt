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

import org.mases.jcobridge.JCType
import org.mases.jcobridge.netreflection.*
import system.*
import system.collections.Queue
import kotlin.system.exitProcess

object HelloNativeTypes {
    @Throws(Throwable::class)
    @JvmStatic
    fun main(args: Array<kotlin.String>) {
        JCOReflector.init(args)
        try {
            testStaticMembers()
            testValueWrappers()
            testWrappersCrossTheBridge()
            testFloatIsRejected()
            testReturnedAsNetObject()
            testDotNetTypes()
            testGetType()
            Console.WriteLine("Exiting with success")
            Environment.Exit(0)
        } catch (tre: Throwable) {
            tre.printStackTrace()
            exitProcess(-1)
        }
    }

    fun testStaticMembers() {
        check(Int32.Parse("42") == 42) { "Int32.Parse" }
        check(Int64.Parse("5000000000") == 5000000000L) { "Int64.Parse" }
        check(system.Boolean.Parse("True")) { "Boolean.Parse" }
    }

    fun testValueWrappers() {
        check(Int32.valueOf(5).getValue() == 5) { "Int32 value" }
        check(Int16.valueOf(1.toShort()).CompareTo(2.toShort()) < 0) { "Int16.CompareTo" }
        check(system.Byte.valueOf(200.toByte()).CompareTo(1.toByte()) > 0) { "System.Byte is unsigned" }
        check(system.Double.valueOf(kotlin.Double.NaN).Equals(kotlin.Double.NaN)) { "NaN equals NaN in .NET" }
        check(NetString.valueOf("abc").Equals("abc")) { "NetString.Equals" }
    }

    fun testWrappersCrossTheBridge() {
        val queue = Queue()
        queue.Enqueue(Int32.valueOf(5))
        queue.Enqueue(NetString.valueOf("abc"))
        check(queue.getCount() == 2) { "Queue count" }
        // a different wrapper instance with the same value: the comparison happens in .NET
        check(queue.Contains(Int32.valueOf(5))) { "Int32 not found" }
        check(queue.Contains(NetString.valueOf("abc"))) { "String not found" }
        check(!queue.Contains(Int64.valueOf(5L))) { "the value must reach .NET as Int32, not Int64" }
    }

    fun testReturnedAsNetObject() {
        check(NetObject(Int32.valueOf(5)).getJCOInstance() != null) { "NetObject lost the value" }

        val queue = Queue()
        queue.Enqueue(Int32.valueOf(5))
        queue.Enqueue(NetString.valueOf("abc"))
        check(Int32.cast(queue.Dequeue()).getValue() == 5) { "Int32 dequeued" }
        check(NetString.cast(queue.Dequeue()).getValue() == "abc") { "String dequeued" }
    }

    // .NET itself reads the value: it shows what the bridge created
    fun testDotNetTypes() {
        check(system.Char.Parse("a") == 'a') { "Char.Parse" }
        check(system.Char.valueOf('a').CompareTo('b') < 0) { "Char.CompareTo" }
        check(Convert.ToInt32(NetObject(system.Char.valueOf('\u00e8'))) == 232) { "System.Char" }
        check(Convert.ToInt32(NetObject(system.Byte.valueOf(200.toByte()))) == 200) { "System.Byte above 127" }
    }

    fun testGetType() {
        checkType(Int32.valueOf(5), Int32.classType)
        checkType(NetString.valueOf("abc"), NetString.classType)
        checkType(system.Byte.valueOf(200.toByte()), system.Byte.classType)
        checkType(system.Char.valueOf('a'), system.Char.classType)
        checkType(system.Single.valueOf(1.0f), system.Single.classType)
    }

    // a plain NetObject knows nothing but the value it holds
    private fun checkType(wrapper: NetObject, expected: JCType) {
        val actual = NetObject(wrapper.getJCOInstance()).GetType().getJCOInstance() as JCType
        check(NetType.IsAssignableFrom(expected, actual)) { "GetType of " + wrapper.getJCOClassName() }
    }

    fun testFloatIsRejected() {
        try {
            system.Float(1.0f)
        } catch (expected: UnsupportedOperationException) {
            return
        }
        throw AssertionError("system.Float must be rejected")
    }
}
