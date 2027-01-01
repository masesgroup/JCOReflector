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
import system.collections.generic.IEnumerable_1;
import system.collections.generic.IEnumerable_1Implementation;
import system.collections.generic.IEnumerable_1Listener;
import system.collections.generic.List_1;
import system.linq.Enumerable;

/** Typed iteration of .NET enumerables, and Java collections seen by .NET as enumerables. */
public class GenericEnumerables {

    public static void main(java.lang.String[] args) throws Throwable {
        JCOReflector.init(args);
        try {
            testTypedIteration();
            testJavaSource();
            testJavaFailure();
            testEnumerationFailure();
            Console.WriteLine("Exiting with success");
            Environment.Exit(0);
        } catch (Throwable tre) {
            tre.printStackTrace();
            System.exit(-1);
        }
    }

    static void testTypedIteration() throws Throwable {
        List_1<Int32> list = new List_1<Int32>() {};
        for (int i = 1; i <= 3; i++) list.Add(Int32.valueOf(i));
        IEnumerable_1<Int32> numbers = new IEnumerable_1Implementation<Int32>(list.getJCOInstance());

        int sum = 0;
        for (Int32 item : numbers.asIterable()) sum += item.getValue();
        if (sum != 6) throw new AssertionError("Typed iteration: " + sum);

        // the result of a LINQ query
        IEnumerable_1<Int32> all = Enumerable.Concat(numbers, numbers);
        int count = 0;
        for (Int32 item : all.asIterable()) count++;
        if (count != 6) throw new AssertionError("LINQ result: " + count);

        int raw = 0;
        for (org.mases.jcobridge.netreflection.NetObject item : all) raw++;
        if (raw != 6) throw new AssertionError("Untyped LINQ result: " + raw);
    }

    static void testJavaSource() throws Throwable {
        java.util.List<Int32> numbers = java.util.Arrays.asList(Int32.valueOf(1), Int32.valueOf(2));
        IEnumerable_1Listener<Int32> source = new IEnumerable_1Listener<Int32>(numbers) {};

        List_1<Int32> list = new List_1<Int32>() {};
        list.AddRange(source);
        list.AddRange(source); // enumerated again
        if (list.getCount() != 4) throw new AssertionError("AddRange: " + list.getCount());
        if (list.ToArray()[3].getValue() != 2) throw new AssertionError("Wrong element");

        List_1<NetString> names = new List_1<NetString>() {};
        names.AddRange(new IEnumerable_1Listener<NetString>(java.util.Collections.singletonList(NetString.valueOf("abc"))) {});
        if (!"abc".equals(names.ToArray()[0].getValue())) throw new AssertionError("String element");
    }

    // a failure of the .NET enumerator must not look like the end of the elements
    static void testEnumerationFailure() throws Throwable {
        List_1<Int32> list = new List_1<Int32>() {};
        list.Add(Int32.valueOf(1));
        list.Add(Int32.valueOf(2));
        IEnumerable_1<Int32> numbers = new IEnumerable_1Implementation<Int32>(list.getJCOInstance());

        boolean failed = false;
        try {
            for (Int32 item : numbers.asIterable()) list.Add(item);
        } catch (RuntimeException expected) {
            failed = true;
        }
        if (!failed) throw new AssertionError("Typed loop: the change of the list was not reported");

        failed = false;
        try {
            for (org.mases.jcobridge.netreflection.NetObject item : numbers) list.Add(Int32.valueOf(3));
        } catch (RuntimeException expected) {
            failed = true;
        }
        if (!failed) throw new AssertionError("Untyped loop: the change of the list was not reported");
    }

    static void testJavaFailure() throws Throwable {
        java.lang.Iterable<Int32> failing = () -> {
            throw new IllegalStateException("thrown by the Java source");
        };
        try {
            new List_1<Int32>() {}.AddRange(new IEnumerable_1Listener<Int32>(failing) {});
        } catch (Throwable expected) {
            java.io.StringWriter description = new java.io.StringWriter();
            expected.printStackTrace(new java.io.PrintWriter(description));
            if (!description.toString().contains("thrown by the Java source")) throw expected;
            System.out.println("Expected exception received from .NET");
            return;
        }
        throw new AssertionError("The Java exception was swallowed");
    }
}
