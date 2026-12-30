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

import system.Comparison_1;
import system.Console;
import system.Environment;
import system.Func_2;
import system.Int32;
import system.collections.generic.IEnumerable_1;
import system.collections.generic.IEnumerable_1Implementation;
import system.collections.generic.List_1;
import system.linq.Enumerable;

/** An exception thrown by a Java delegate must reach the .NET caller. */
public class DelegateExceptions {

    public static void main(java.lang.String[] args) throws Throwable {
        JCOReflector.init(args);
        try {
            testPredicate();
            testComparison();
            Console.WriteLine("Exiting with success");
            Environment.Exit(0);
        } catch (Throwable tre) {
            tre.printStackTrace();
            System.exit(-1);
        }
    }

    static void testPredicate() throws Throwable {
        List_1<Int32> list = numbers();
        IEnumerable_1 source = new IEnumerable_1Implementation(list.getJCOInstance());
        Func_2<Int32, system.Boolean> failing = new Func_2<Int32, system.Boolean>() {
            @Override
            public system.Boolean Invoke(Int32 value) {
                throw new IllegalStateException("thrown by the predicate");
            }
        };
        try {
            int count = Enumerable.Count(Enumerable.Where(source, failing));
            throw new AssertionError("The exception of the predicate was swallowed, Count returned " + count);
        } catch (Throwable expected) { // the mapped .NET exceptions are not java.lang.Exception
            check(expected, "thrown by the predicate");
        }
    }

    static void testComparison() throws Throwable {
        Comparison_1<Int32> failing = new Comparison_1<Int32>() {
            @Override
            public int Invoke(Int32 x, Int32 y) {
                throw new IllegalStateException("thrown by the comparison");
            }
        };
        try {
            numbers().Sort(failing);
            throw new AssertionError("The exception of the comparison was swallowed");
        } catch (Throwable expected) { // the mapped .NET exceptions are not java.lang.Exception
            check(expected, "thrown by the comparison");
        }
    }

    static List_1<Int32> numbers() throws Throwable {
        List_1<Int32> list = new List_1<Int32>() {};
        list.Add(Int32.valueOf(2));
        list.Add(Int32.valueOf(1));
        return list;
    }

    // another failure, as the conversion of a null result, is not enough
    static void check(Throwable received, java.lang.String text) throws Throwable {
        java.io.StringWriter description = new java.io.StringWriter();
        received.printStackTrace(new java.io.PrintWriter(description));
        if (!description.toString().contains(text)) throw received;
        System.out.println("Received: " + text);
    }
}
