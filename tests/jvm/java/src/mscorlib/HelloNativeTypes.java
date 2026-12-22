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

package mscorlib;

import org.mases.jcobridge.JCType;
import org.mases.jcobridge.netreflection.*;

import system.*;
import system.collections.Queue;

public class HelloNativeTypes {

    public static void main(String[] args) throws Throwable {
        JCOReflector.init(args);
        try {
            testStaticMembers();
            testValueWrappers();
            testWrappersCrossTheBridge();
            testFloatIsRejected();
            testReturnedAsNetObject();
            testDotNetTypes();
            testGetType();
            Console.WriteLine("Exiting with success");
            Environment.Exit(0);
        } catch (Throwable tre) {
            tre.printStackTrace();
            System.exit(-1);
        }
    }

    static void testStaticMembers() throws Throwable {
        check(Int32.Parse("42") == 42, "Int32.Parse");
        check(Int64.Parse("5000000000") == 5000000000L, "Int64.Parse");
        check(system.Boolean.Parse("True"), "Boolean.Parse");
    }

    static void testValueWrappers() throws Throwable {
        check(Int32.valueOf(5).getValue() == 5, "Int32 value");
        check(Int16.valueOf((short) 1).CompareTo((short) 2) < 0, "Int16.CompareTo");
        check(system.Byte.valueOf((byte) 200).CompareTo((byte) 1) > 0, "System.Byte is unsigned");
        check(system.Double.valueOf(java.lang.Double.NaN).Equals(java.lang.Double.NaN), "NaN equals NaN in .NET");
        check(NetString.valueOf("abc").Equals("abc"), "NetString.Equals");
    }

    static void testWrappersCrossTheBridge() throws Throwable {
        Queue queue = new Queue();
        queue.Enqueue(Int32.valueOf(5));
        queue.Enqueue(NetString.valueOf("abc"));
        check(queue.getCount() == 2, "Queue count");
        // a different wrapper instance with the same value: the comparison happens in .NET
        check(queue.Contains(Int32.valueOf(5)), "Int32 not found");
        check(queue.Contains(NetString.valueOf("abc")), "String not found");
        check(!queue.Contains(Int64.valueOf(5)), "the value must reach .NET as Int32, not Int64");
    }

    static void testReturnedAsNetObject() throws Throwable {
        check(new NetObject(Int32.valueOf(5)).getJCOInstance() != null, "NetObject lost the value");

        Queue queue = new Queue();
        queue.Enqueue(Int32.valueOf(5));
        queue.Enqueue(NetString.valueOf("abc"));
        check(Int32.cast(queue.Dequeue()).getValue() == 5, "Int32 dequeued");
        check("abc".equals(NetString.cast(queue.Dequeue()).getValue()), "String dequeued");
    }

    // .NET itself reads the value: it shows what the bridge created
    static void testDotNetTypes() throws Throwable {
        check(system.Char.Parse("a") == 'a', "Char.Parse");
        check(system.Char.valueOf('a').CompareTo('b') < 0, "Char.CompareTo");
        check(Convert.ToInt32(new NetObject(system.Char.valueOf('\u00e8'))) == 232, "System.Char");
        check(Convert.ToInt32(new NetObject(system.Byte.valueOf((byte) 200))) == 200, "System.Byte above 127");
    }

    static void testGetType() throws Throwable {
        checkType(Int32.valueOf(5), Int32.classType);
        checkType(NetString.valueOf("abc"), NetString.classType);
        checkType(system.Byte.valueOf((byte) 200), system.Byte.classType);
        checkType(system.Char.valueOf('a'), system.Char.classType);
        checkType(system.Single.valueOf(1f), system.Single.classType);
    }

    // a plain NetObject knows nothing but the value it holds
    static void checkType(NetObject wrapper, JCType expected) throws Throwable {
        JCType actual = (JCType) new NetObject(wrapper.getJCOInstance()).GetType().getJCOInstance();
        check(NetType.IsAssignableFrom(expected, actual), "GetType of " + wrapper.getJCOClassName());
    }

    static void testFloatIsRejected() throws Throwable {
        try {
            new system.Float(java.lang.Float.valueOf(1f));
        } catch (UnsupportedOperationException expected) {
            return;
        }
        throw new AssertionError("system.Float must be rejected");
    }

    static void check(boolean condition, java.lang.String message) {
        if (!condition) throw new AssertionError(message);
    }
}
