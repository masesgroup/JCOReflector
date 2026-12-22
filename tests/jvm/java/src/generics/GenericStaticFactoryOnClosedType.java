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

import java.util.concurrent.atomic.AtomicInteger;

import org.mases.jcobridge.JCObject;
import org.mases.jcobridge.JCType;
import org.mases.jcobridge.netreflection.JCOBridgeInstance;
import org.mases.jcobridge.netreflection.JCOReflector;

import system.Comparison_1;
import system.Console;
import system.Environment;
import system.collections.generic.Comparer_1;
import system.collections.generic.List_1;
import system.collections.generic.IComparer_1Implementation;

/**
 * Hand-written experiment for static members of generic classes (issue #496).
 * <p>
 * The reflector does not reflect {@code Comparer<T>.Create(Comparison<T>)}: it is static
 * and uses the class-level {@code T}, which a Java static context cannot see. The idea under
 * test is to make the caller pass the type argument explicitly (a {@code Class<T>}), build the
 * closed CLR type name from it, and invoke the static method on the closed {@link JCType}.
 * <p>
 * This test does by hand what a generated {@code Create(Class<T>, Comparison_1)} overload
 * would do. If it passes, generating those overloads is only a matter of code generation;
 * if it fails, the failing step tells where the bridge stops supporting the idea.
 * <p>
 * Only single-type imports are used on purpose: {@code import system.*} makes the unqualified
 * {@code Object} and {@code String} ambiguous with the java.lang ones.
 */
public class GenericStaticFactoryOnClosedType {

    public static void main(String[] args) throws Throwable {
        JCOReflector.init(args);
        try {
            testStaticFactoryOnClosedGenericType();
            Console.WriteLine("Exiting with success");
            Environment.Exit(0);
        } catch (Throwable tre) {
            tre.printStackTrace();
            System.exit(-1);
        }
    }

    static void testStaticFactoryOnClosedGenericType() throws Throwable {
        // Step 1: build the closed CLR type name from the explicit type argument, i.e. what
        // the generated code would do starting from a Class<T> parameter.
        // Example: System.Collections.Generic.Comparer`1[System.Object], <assembly>
        Class<?> typeArgument = system.Object.class;
        String closedTypeName = Comparer_1.className
                + "[" + readClassName(typeArgument) + "], "
                + Comparer_1.assemblyFullName;

        JCType closedType = JCOBridgeInstance.getInstance(Comparer_1.assemblyFullName).GetType(closedTypeName);
        if (closedType == null) throw new AssertionError("Cannot resolve the closed type " + closedTypeName);

        // The Java side of the Comparison<T> passed to Comparer<T>.Create
        final AtomicInteger calls = new AtomicInteger();
        Comparison_1<system.Object> comparison = new Comparison_1<system.Object>() {
            @Override
            public int Invoke(system.Object x, system.Object y) {
                calls.incrementAndGet();
                return 42;
            }
        };

        // Step 2: static call on the closed type: Comparer<object>.Create(Comparison<object>)
        java.lang.Object created = closedType.Invoke("Create", comparison.getJCOInstance());
        if (!(created instanceof JCObject))
            throw new AssertionError("Create did not return a JCObject: " + created);

        // Step 3: the returned handle must be accepted by the generated wrapper, as the
        // generated Create would do before returning it to the caller.
        Comparer_1<system.Object> wrapper = new Comparer_1<system.Object>(created);
        if (wrapper.getJCOInstance() != created)
            throw new AssertionError("The wrapper does not hold the handle returned by Create");

        // Step 4: calling Compare on the comparer must reach the Java Comparison and bring
        // its return value back.
        system.Object a = new system.Object();
        system.Object b = new system.Object();
        java.lang.Object compareResult = ((JCObject) created).Invoke("Compare", a.getJCOInstance(), b.getJCOInstance());
        int value = ((Number) compareResult).intValue();

        if (calls.get() != 1) throw new AssertionError("Expected 1 call of the Java comparison, got " + calls.get());
        if (value != 42) throw new AssertionError("Expected 42 from the Java comparison, got " + value);

        // Step 5: end to end. Create a Comparer<int> from a Java comparison, wrap the handle as
        // IComparer<int> and let .NET call it from List<int>.Sort. This also checks that the values
        // received by the Java callback are rebuilt as system.Int32 wrappers.
        JCType type = JCOBridgeInstance.getInstance(Comparer_1.assemblyFullName).GetType(
                Comparer_1.className + "[System.Int32], " + Comparer_1.assemblyFullName);
        Comparison_1<system.Int32> descending = new Comparison_1<system.Int32>() {
            @Override
            public int Invoke(system.Int32 x, system.Int32 y) {
                return java.lang.Integer.compare(y.getValue(), x.getValue());
            }
        };
        java.lang.Object handle = type.Invoke("Create", descending.getJCOInstance());
        
        List_1<system.Int32> list = new List_1<system.Int32>() {};
        list.Add(system.Int32.valueOf(1));
        list.Add(system.Int32.valueOf(2));
        list.Sort(new IComparer_1Implementation<system.Int32>(handle));
        if (list.ToArray()[0].getValue() != 2) throw new AssertionError("Sort ignored the comparer");
    }

    /** Reads the public static "className" field every reflected class exposes. */
    static String readClassName(Class<?> reflectedClass) throws Exception {
        return (String) reflectedClass.getField("className").get(null);
    }
}
