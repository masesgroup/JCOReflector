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

import system.Action_1;
import system.Comparison_1;
import system.Console;
import system.Environment;
import system.Func_2;
import system.Int32;
import system.collections.generic.IEnumerable_1Implementation;
import system.collections.generic.List_1;
import system.linq.Enumerable;

/** Delegates created from Java lambdas. */
public class DelegateLambdas {

    public static void main(java.lang.String[] args) throws Throwable {
        JCOReflector.init(args);
        try {
            testLambdas();
            Console.WriteLine("Exiting with success");
            Environment.Exit(0);
        } catch (Throwable tre) {
            tre.printStackTrace();
            System.exit(-1);
        }
    }

    static void testLambdas() throws Throwable {
        List_1<Int32> list = new List_1<Int32>() {};
        for (int i = 1; i <= 3; i++) list.Add(Int32.valueOf(i));

        // Int32.valueOf and Boolean.valueOf are declared to throw: a lambda needs no try
        Func_2<Int32, system.Boolean> greaterThanOne =
                Func_2.of(Int32.class, system.Boolean.class, value -> system.Boolean.valueOf(value.getValue() > 1));
        int count = Enumerable.Count(Enumerable.Where(new IEnumerable_1Implementation(list.getJCOInstance()), greaterThanOne));
        if (count != 2) throw new AssertionError("Func: " + count);

        list.Sort(Comparison_1.of(Int32.class, (x, y) -> java.lang.Integer.compare(y.getValue(), x.getValue())));
        if (list.ToArray()[0].getValue() != 3) throw new AssertionError("Comparison");

        final int[] sum = { 0 };
        list.ForEach(Action_1.of(Int32.class, value -> sum[0] += value.getValue()));
        if (sum[0] != 6) throw new AssertionError("Action: " + sum[0]);
    }
}
