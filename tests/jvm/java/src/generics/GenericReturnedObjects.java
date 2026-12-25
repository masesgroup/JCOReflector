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

import system.Console;
import system.Environment;
import system.Int32;
import system.UInt32;
import system.collections.generic.IEnumerable_1;
import system.collections.generic.IEnumerable_1Implementation;
import system.collections.generic.List_1;
import system.linq.Enumerable;

/** Generic objects created by .NET, and methods whose type arguments are explicit (sub-issues of #509). */
public class GenericReturnedObjects {

    public static void main(java.lang.String[] args) throws Throwable {
        JCOReflector.init(args);
        try {
            testReturnedObjects();
            testExplicitTypeArguments();
            Console.WriteLine("Exiting with success");
            Environment.Exit(0);
        } catch (Throwable tre) {
            tre.printStackTrace();
            System.exit(-1);
        }
    }

    static void testReturnedObjects() throws Throwable {
        List_1<Int32> list = new List_1<Int32>() {};
        list.Add(Int32.valueOf(1));
        list.Add(Int32.valueOf(2));

        List_1 range = list.GetRange(1, 1);
        if (((Int32) range.ToArray()[0]).getValue() != 2) throw new AssertionError("GetRange");
        if (list.GetRange(0, 0).ToArray().length != 0) throw new AssertionError("Empty GetRange");

        List_1 copy = Enumerable.ToList(new IEnumerable_1Implementation(list.getJCOInstance()));
        if (copy.ToArray().length != 2) throw new AssertionError("ToList");
    }

    static void testExplicitTypeArguments() throws Throwable {
        if (Enumerable.Count(Enumerable.Empty(UInt32.class)) != 0) throw new AssertionError("Empty");

        List_1<UInt32> numbers = new List_1<UInt32>() {};
        numbers.Add(UInt32.Parse("7"));
        IEnumerable_1 source = new IEnumerable_1Implementation(numbers.getJCOInstance());
        if (Enumerable.Count(Enumerable.OfType(UInt32.class, source)) != 1) throw new AssertionError("OfType");
        if (Enumerable.Count(Enumerable.Cast(UInt32.class, source)) != 1) throw new AssertionError("Cast");
    }
}
