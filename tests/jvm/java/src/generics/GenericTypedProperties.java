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

package generics;

import org.mases.jcobridge.netreflection.JCOReflector;
import org.mases.jcobridge.netreflection.NetString;

import system.Console;
import system.Environment;
import system.Int32;
import system.UInt32;
import system.collections.generic.KeyValuePair_2;
import system.collections.generic.LinkedListNode_1;
import system.collections.generic.LinkedList_1;
import system.threading.tasks.Task;
import system.threading.tasks.Task_1;

/** Properties whose type is a type parameter of the class. */
public class GenericTypedProperties {

    public static void main(java.lang.String[] args) throws Throwable {
        JCOReflector.init(args);
        try {
            testTaskResult();
            testKeyValuePair();
            testSetterAndNull();
            Console.WriteLine("Exiting with success");
            Environment.Exit(0);
        } catch (Throwable tre) {
            tre.printStackTrace();
            System.exit(-1);
        }
    }

    @SuppressWarnings("unchecked")
    static void testTaskResult() throws Throwable {
        Task_1<Int32> number = Task.FromResult(Int32.valueOf(5));
        if (number.getResult().getValue() != 5) throw new AssertionError("Int32 result");

        Task_1<NetString> text = Task.FromResult(NetString.valueOf("abc"));
        if (!"abc".equals(text.getResult().getValue())) throw new AssertionError("String result");
    }

    static void testKeyValuePair() throws Throwable {
        KeyValuePair_2<NetString, UInt32> pair =
                new KeyValuePair_2<NetString, UInt32>(NetString.valueOf("seven"), UInt32.Parse("7")) {};
        if (!"seven".equals(pair.getKey().getValue())) throw new AssertionError("Key");
        UInt32 value = pair.getValue(); // a .NET object
        if (value.CompareTo(UInt32.Parse("7")) != 0) throw new AssertionError("Value");
    }

    static void testSetterAndNull() throws Throwable {
        LinkedList_1<Int32> list = new LinkedList_1<Int32>() {};
        LinkedListNode_1<Int32> node = list.AddLast(Int32.valueOf(1)); // created by .NET
        if (node.getValue().getValue() != 1) throw new AssertionError("Value of the node");
        node.setValue(Int32.valueOf(9));
        if (node.getValue().getValue() != 9) throw new AssertionError("Value after the setter");

        LinkedList_1<NetString> names = new LinkedList_1<NetString>() {};
        LinkedListNode_1<NetString> name = names.AddLast(NetString.valueOf("abc"));
        name.setValue(null);
        if (name.getValue() != null) throw new AssertionError("A null value must stay null");
    }
}
