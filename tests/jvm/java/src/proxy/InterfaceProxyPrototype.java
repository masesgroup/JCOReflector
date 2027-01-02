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

import org.mases.jcobridge.JCObject;
import org.mases.jcobridge.netreflection.JCOReflector;
import org.mases.jcobridge.netreflection.JavaInterfaceHandler;

import system.Console;
import system.Environment;
import system.collections.generic.IComparer_1Implementation;
import system.collections.generic.IEnumerable_1Implementation;
import system.collections.generic.List_1;

/** Prototype (issue #496): .NET calls two interfaces implemented in Java. */
public class InterfaceProxyPrototype {

    public static void main(java.lang.String[] args) throws Throwable {
        JCOReflector.init(args);
        try {
            testComparer();
            testDisposable();
            testEnumerable();
            testException();
            Console.WriteLine("Exiting with success");
            Environment.Exit(0);
        } catch (Throwable tre) {
            tre.printStackTrace();
            System.exit(-1);
        }
    }

    // a value goes back to .NET
    static void testComparer() throws Throwable {
        try (JavaInterfaceHandler handler = new JavaInterfaceHandler() {
            @Override
            protected java.lang.Object invoke(java.lang.String method, java.lang.Object[] args) {
                switch (method) {
                    case "Int32 Compare(T, T)":
                        return java.lang.Integer.compare(((Number) args[1]).intValue(), ((Number) args[0]).intValue());
                    default:
                        throw new UnsupportedOperationException(method);
                }
            }
        }) {
			JCObject proxy = handler.createProxy("System.Collections.Generic.IComparer`1[System.Int32], mscorlib");
            List_1<system.Int32> list = new List_1<system.Int32>() {};
            list.Add(system.Int32.valueOf(1));
            list.Add(system.Int32.valueOf(2));
            list.Sort(new IComparer_1Implementation<system.Int32>(proxy));
            if (list.ToArray()[0].getValue() != 2) throw new AssertionError("Sort ignored the Java comparer");
        }
    }

    // an interface goes back to .NET: GetEnumerator returns a second proxy
    static void testEnumerable() throws Throwable {
        try (JavaInterfaceHandler enumerator = new JavaInterfaceHandler() {
                 private int current = 0;

                 @Override
                 protected java.lang.Object invoke(java.lang.String method, java.lang.Object[] args) {
                     switch (method) {
                         case "Boolean MoveNext()":
                             return ++current <= 2;
                         case "T get_Current()":
                             return current;
                         case "Void Dispose()":
                             return null;
                         default:
                             throw new UnsupportedOperationException(method);
                     }
                 }
             };
             JavaInterfaceHandler enumerable = new JavaInterfaceHandler() {
                 @Override
                 protected java.lang.Object invoke(java.lang.String method, java.lang.Object[] args) throws Throwable {
                     if (method.equals("System.Collections.Generic.IEnumerator`1[T] GetEnumerator()"))
                         return enumerator.createProxy("System.Collections.Generic.IEnumerator`1[System.Int32], mscorlib");
                     throw new UnsupportedOperationException(method);
                 }
             }) {
            JCObject proxy = enumerable.createProxy("System.Collections.Generic.IEnumerable`1[System.Int32], mscorlib");
            List_1<system.Int32> list = new List_1<system.Int32>() {};
            list.AddRange(new IEnumerable_1Implementation<system.Int32>(proxy));
            if (list.getCount() != 2) throw new AssertionError("Expected 2 elements, got " + list.getCount());
            if (list.ToArray()[1].getValue() != 2) throw new AssertionError("Wrong elements");
        }
    }

    // a Java exception must reach the .NET caller, and come back to Java
    static void testException() throws Throwable {
        try (JavaInterfaceHandler handler = new JavaInterfaceHandler() {
            @Override
            protected java.lang.Object invoke(java.lang.String method, java.lang.Object[] args) {
                throw new IllegalStateException("thrown by Java");
            }
        }) {
            try {
                handler.createProxy("System.IDisposable, mscorlib").Invoke("Dispose");
            } catch (Throwable expected) {
                java.io.StringWriter description = new java.io.StringWriter();
                expected.printStackTrace(new java.io.PrintWriter(description));
                if (!description.toString().contains("thrown by Java")) throw expected;
                return;
            }
            throw new AssertionError("The Java exception was swallowed");
        }
    }

    // nothing goes back to .NET
    static void testDisposable() throws Throwable {
        final java.util.concurrent.atomic.AtomicInteger calls = new java.util.concurrent.atomic.AtomicInteger();
        JavaInterfaceHandler handler = new JavaInterfaceHandler() {
            @Override
            protected java.lang.Object invoke(java.lang.String method, java.lang.Object[] args) {
                if (method.equals("Void Dispose()")) calls.incrementAndGet();
                return null;
            }
        };
        handler.createProxy("System.IDisposable, mscorlib").Invoke("Dispose");
        if (calls.get() != 1) throw new AssertionError("Expected 1 call of Dispose, got " + calls.get());
    }
}
