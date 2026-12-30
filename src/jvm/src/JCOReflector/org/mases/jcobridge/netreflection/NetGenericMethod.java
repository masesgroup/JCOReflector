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

package org.mases.jcobridge.netreflection;

import org.mases.jcobridge.*;

/** Used by the generated code to invoke static generic methods, whose type arguments .NET has to infer. */
public final class NetGenericMethod {
    private NetGenericMethod() {
    }

    // resolved on the first invocation, then shared
    private static final class Invoker {
        static final JCType TYPE = load();

        private static JCType load() {
            try {
                return JavaInterfaceHandler.bridge.GetType(
                        "MASES.JCOReflector.Proxy.GenericMethodInvoker, " + JavaInterfaceHandler.ASSEMBLY);
            } catch (Throwable e) {
                throw new IllegalStateException("Cannot load the generic method invoker", e);
            }
        }
    }

    /** As invoke, for a method whose type arguments cannot be inferred and are given by their classes. */
    public static java.lang.Object invokeWithTypes(java.lang.String typeName, java.lang.String assemblyName, java.lang.String method,
            Class<?>[] typeArguments, java.lang.Object... args) throws Throwable {
        StringBuilder names = new StringBuilder();
        for (Class<?> typeArgument : typeArguments) {
            if (names.length() != 0) names.append('|');
            names.append((java.lang.String) typeArgument.getField("className").get(null)).append(", ")
                    .append((java.lang.String) typeArgument.getField("assemblyFullName").get(null));
        }
        java.lang.Object[] all = new java.lang.Object[args.length + 3];
        all[0] = typeName + ", " + assemblyName;
        all[1] = method;
        all[2] = names.toString();
        java.lang.System.arraycopy(args, 0, all, 3, args.length);
        return Invoker.TYPE.Invoke("InvokeStaticWithTypes", all);
    }

    /**
     * Invokes the non generic overload of a method which has a generic twin with the same parameters,
     * as {@code Task.FromException}: the binder of the bridge finds both.
     */
    public static java.lang.Object invokeNonGeneric(java.lang.String typeName, java.lang.String assemblyName,
            java.lang.String method, java.lang.String parameterTypes, java.lang.Object instance, java.lang.Object... args)
            throws Throwable {
        java.lang.Object[] all = new java.lang.Object[args.length + 4];
        all[0] = typeName + ", " + assemblyName;
        all[1] = method;
        all[2] = parameterTypes;
        all[3] = instance;
        java.lang.System.arraycopy(args, 0, all, 4, args.length);
        return Invoker.TYPE.Invoke("InvokeNonGeneric", all);
    }

    public static java.lang.Object invoke(java.lang.String typeName, java.lang.String assemblyName, java.lang.String method,
            java.lang.Object... args) throws Throwable {
        java.lang.Object[] all = new java.lang.Object[args.length + 2];
        all[0] = typeName + ", " + assemblyName;
        all[1] = method;
        java.lang.System.arraycopy(args, 0, all, 2, args.length);
        return Invoker.TYPE.Invoke("InvokeStatic", all);
    }
}
