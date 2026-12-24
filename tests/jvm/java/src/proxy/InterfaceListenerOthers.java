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
import org.mases.jcobridge.netreflection.NetString;

import system.Console;
import system.Environment;
import system.IDisposableImplementation;
import system.IDisposableListener;
import system.Int32;
import system.collections.generic.Dictionary_2;
import system.collections.generic.IEqualityComparer_1Listener;

/** The generated listeners of {@code IEqualityComparer<T>} and {@code IDisposable} (issue #496). */
public class InterfaceListenerOthers {

    public static void main(java.lang.String[] args) throws Throwable {
        JCOReflector.init(args);
        try {
            testEqualityComparer();
            testDisposable();
            Console.WriteLine("Exiting with success");
            Environment.Exit(0);
        } catch (Throwable tre) {
            tre.printStackTrace();
            System.exit(-1);
        }
    }

    // .NET keeps the comparer and uses it after a Java garbage collection
    static void testEqualityComparer() throws Throwable {
        Dictionary_2<NetString, Int32> map = newIgnoreCaseDictionary();
        map.Add(NetString.valueOf("abc"), Int32.valueOf(1));
        System.gc();
        Thread.sleep(500);
        System.gc();
        if (!map.ContainsKey(NetString.valueOf("ABC"))) throw new AssertionError("The Java comparer was not used");
    }

    // only .NET refers to the listener once this method returns
    static Dictionary_2<NetString, Int32> newIgnoreCaseDictionary() throws Throwable {
        IEqualityComparer_1Listener<NetString> ignoreCase = new IEqualityComparer_1Listener<NetString>() {
            @Override
            public boolean EqualsGeneric(NetString x, NetString y) {
                return x.getValue().equalsIgnoreCase(y.getValue());
            }

            @Override
            public int GetHashCode(NetString value) {
                return value.getValue().toLowerCase(java.util.Locale.ROOT).hashCode();
            }
        };
        return new Dictionary_2<NetString, Int32>(ignoreCase) {};
    }

    static void testDisposable() throws Throwable {
        final java.util.concurrent.atomic.AtomicInteger calls = new java.util.concurrent.atomic.AtomicInteger();
        try (IDisposableListener listener = new IDisposableListener() {
            @Override
            public void Dispose() {
                calls.incrementAndGet();
            }
        }) {
            // the call goes through .NET
            new IDisposableImplementation(listener.getJCOInstance()).Dispose();
        }
        if (calls.get() != 1) throw new AssertionError("Expected 1 call of Dispose, got " + calls.get());
    }
}
