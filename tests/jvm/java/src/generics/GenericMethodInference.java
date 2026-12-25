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
import system.Func_2;
import system.Int32;
import system.UInt32;
import system.collections.generic.IEnumerable_1;
import system.collections.generic.IEnumerable_1Implementation;
import system.collections.generic.List_1;
import system.linq.Enumerable;

/** Static generic methods whose type arguments .NET has to infer (issue #509). */
public class GenericMethodInference {

    public static void main(java.lang.String[] args) throws Throwable {
        JCOReflector.init(args);
        try {
            testWhereAndSelect();
            Console.WriteLine("Exiting with success");
            Environment.Exit(0);
        } catch (Throwable tre) {
            tre.printStackTrace();
            System.exit(-1);
        }
    }

    static void testWhereAndSelect() throws Throwable {
        List_1<UInt32> list = new List_1<UInt32>() {};
        list.Add(UInt32.Parse("1"));
        list.Add(UInt32.Parse("2"));
        list.Add(UInt32.Parse("3"));
        IEnumerable_1 source = new IEnumerable_1Implementation(list.getJCOInstance());
        final UInt32 one = UInt32.Parse("1");

        Func_2<UInt32, system.Boolean> greaterThanOne = new Func_2<UInt32, system.Boolean>() {
            @Override
            public system.Boolean Invoke(UInt32 value) {
                try {
                    return system.Boolean.valueOf(value.CompareTo(one) > 0);
                } catch (Throwable e) {
                    throw new IllegalStateException(e);
                }
            }
        };
        int count = Enumerable.Count(Enumerable.Where(source, greaterThanOne));
        if (count != 2) throw new AssertionError("Where: expected 2 elements, got " + count);

        Func_2<UInt32, Int32> toTen = new Func_2<UInt32, Int32>() {
            @Override
            public Int32 Invoke(UInt32 value) {
                try {
                    return Int32.valueOf(10);
                } catch (Throwable e) {
                    throw new IllegalStateException(e);
                }
            }
        };
        if (!Enumerable.Contains(Enumerable.Select(source, toTen), Int32.valueOf(10)))
            throw new AssertionError("Select: the selector was not used");
    }
}
