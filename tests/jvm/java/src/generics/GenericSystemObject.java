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

import org.mases.jcobridge.JCType;
import org.mases.jcobridge.netreflection.JCOReflector;
import org.mases.jcobridge.netreflection.NetString;
import org.mases.jcobridge.netreflection.NetType;

import system.Console;
import system.Environment;
import system.Int32;
import system.collections.generic.KeyValuePair_2;
import system.collections.generic.List_1;

/** {@code system.Object} as type argument, holding both .NET objects and Java values. */
public class GenericSystemObject {

    public static void main(java.lang.String[] args) throws Throwable {
        JCOReflector.init(args);
        try {
            testMixedList();
            testValueOfPair();
            Console.WriteLine("Exiting with success");
            Environment.Exit(0);
        } catch (Throwable tre) {
            tre.printStackTrace();
            System.exit(-1);
        }
    }

    static void testMixedList() throws Throwable {
        List_1<system.Object> list = new List_1<system.Object>() {};
        list.Add(system.Object.valueOf(5));
        list.Add(system.Object.valueOf("abc"));
        list.Add(system.Object.valueOf(2.5));
        list.Add(system.Object.valueOf(true));
        list.Add(new system.Object());
        list.Add((system.Object) null);
        if (!list.Contains(system.Object.valueOf(5))) throw new AssertionError("Contains a number");
        if (!list.Contains(system.Object.valueOf("abc"))) throw new AssertionError("Contains a string");

        system.Object[] items = (system.Object[]) list.ToArray();
        if (items.length != 6) throw new AssertionError("Length: " + items.length);
        if (Int32.cast(items[0]).getValue() != 5) throw new AssertionError("Int32");
        if (!"abc".equals(NetString.cast(items[1]).getValue())) throw new AssertionError("String");
        if (system.Double.cast(items[2]).getValue() != 2.5) throw new AssertionError("Double");
        if (!system.Boolean.cast(items[3]).getValue()) throw new AssertionError("Boolean");
        if (items[4] == null) throw new AssertionError("The .NET object");
        if (items[5] != null) throw new AssertionError("A null element must stay null");

        JCType type = (JCType) items[0].GetType().getJCOInstance();
        if (!NetType.IsAssignableFrom(Int32.classType, type)) throw new AssertionError("GetType");
    }

    static void testValueOfPair() throws Throwable {
        KeyValuePair_2<NetString, system.Object> pair = new KeyValuePair_2<NetString, system.Object>(
                NetString.valueOf("answer"), system.Object.valueOf(42)) {};
        if (!java.lang.Integer.valueOf(42).equals(pair.getValue().getValue())) throw new AssertionError("Value of the pair");
    }
}
