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

import org.mases.jcobridge.netreflection.*;

import system.*;
import system.collections.generic.*;

public class GenericNativeTypeArguments {

    public static void main(String[] args) throws Throwable {
        JCOReflector.init(args);
        try {
            testInt32List();
            testStringList();
            testDictionary();
            testReadBack();
            testSecondInstance();
            Console.WriteLine("Exiting with success");
            Environment.Exit(0);
        } catch (Throwable tre) {
            tre.printStackTrace();
            System.exit(-1);
        }
    }

    static void testInt32List() throws Throwable {
        List_1<Int32> list = new List_1<Int32>() {};
        list.Add(Int32.valueOf(5));
        list.Add(Int32.valueOf(7));
        check(list.getCount() == 2, "Expected 2 elements");
        check(list.Contains(Int32.valueOf(7)), "Contains");
        check(list.IndexOf(Int32.valueOf(7)) == 1, "IndexOf");
    }

    static void testStringList() throws Throwable {
        List_1<NetString> list = new List_1<NetString>() {};
        list.Add(NetString.valueOf("abc"));
        check(list.Contains(NetString.valueOf("abc")), "Contains");
    }

    static void testDictionary() throws Throwable {
        Dictionary_2<NetString, Int32> map = new Dictionary_2<NetString, Int32>() {};
        map.Add(NetString.valueOf("one"), Int32.valueOf(1));
        check(map.ContainsKey(NetString.valueOf("one")), "ContainsKey");
        check(map.ContainsValue(Int32.valueOf(1)), "ContainsValue");
    }

    // Kept last: it is the only check that goes from .NET back to a wrapper of a native value
    static void testReadBack() throws Throwable {
        List_1<Int32> numbers = new List_1<Int32>() {};
        numbers.Add(Int32.valueOf(42));
        check(numbers.ToArray()[0].getValue() == 42, "Int32 read back");

        List_1<NetString> names = new List_1<NetString>() {};
        names.Add(NetString.valueOf("abc"));
        check("abc".equals(names.ToArray()[0].getValue()), "String read back");
    }

    // the two lists come from the same anonymous class
    static void testSecondInstance() throws Throwable {
        for (int i = 0; i < 2; i++) {
            List_1<Int32> numbers = new List_1<Int32>() {};
            numbers.Add(Int32.valueOf(i));
            check(numbers.ToArray()[0].getValue() == i, "Read back from instance " + i);
        }
    }

    static void check(boolean condition, java.lang.String message) {
        if (!condition) throw new AssertionError(message);
    }
}
