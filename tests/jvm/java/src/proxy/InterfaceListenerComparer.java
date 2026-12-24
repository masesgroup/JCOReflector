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

package proxy;

import org.mases.jcobridge.netreflection.JCOReflector;

import system.Console;
import system.Environment;
import system.collections.generic.IComparer_1Listener;
import system.collections.generic.List_1;

/** The generated listener of {@code IComparer<T>} (issue #496). */
public class InterfaceListenerComparer {

    public static void main(java.lang.String[] args) throws Throwable {
        JCOReflector.init(args);
        try {
            testSort();
            Console.WriteLine("Exiting with success");
            Environment.Exit(0);
        } catch (Throwable tre) {
            tre.printStackTrace();
            System.exit(-1);
        }
    }

    static void testSort() throws Throwable {
        try (IComparer_1Listener<system.Int32> descending = new IComparer_1Listener<system.Int32>() {
            @Override
            public int Compare(system.Int32 x, system.Int32 y) {
                return java.lang.Integer.compare(y.getValue(), x.getValue());
            }
        }) {
            List_1<system.Int32> list = new List_1<system.Int32>() {};
            list.Add(system.Int32.valueOf(1));
            list.Add(system.Int32.valueOf(2));
            list.Sort(descending);
            if (list.ToArray()[0].getValue() != 2) throw new AssertionError("Sort ignored the Java comparer");
        }
    }
}
