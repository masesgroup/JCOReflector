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

/** Typed iteration of the .NET enumerables. */
public final class NetEnumerables {
    private NetEnumerables() {
    }

    private static final java.lang.String DEFINITION = "System.Collections.Generic.IEnumerable`1";

    // JCObject.iterator() returns null for some objects, as the results of LINQ: a .NET cursor is used
    private static final class Cursor {
        static final JCType TYPE = load();

        private static JCType load() {
            try {
                return JavaInterfaceHandler.bridge.GetType(
                        "MASES.JCOReflector.Proxy.EnumeratorCursor, " + JavaInterfaceHandler.ASSEMBLY);
            } catch (Throwable e) {
                throw new IllegalStateException("Cannot load the enumerator cursor", e);
            }
        }
    }

    public static <T> java.lang.Iterable<T> typed(final IJCOBridgeReflected source) {
        return new java.lang.Iterable<T>() {
            private Class<?> elementClass;

            @Override
            public java.util.Iterator<T> iterator() {
                try {
                    if (elementClass == null) {
                        Class<?>[] classes = NetGenericTypes.resolve(source.getJCOInstance(), DEFINITION,
                                source.getClass().getClassLoader());
                        if (classes == null) throw new IllegalStateException("The object is not an " + DEFINITION);
                        elementClass = classes[0];
                    }
                } catch (Throwable e) {
                    throw failure(e);
                }
                // the iterator of the bridge drives the .NET enumerator: here only the type is added
                final java.util.Iterator<?> items = ((JCObject) source.getJCOInstance()).iterator();

                return new java.util.Iterator<T>() {
                    @Override
                    public boolean hasNext() {
                        return items.hasNext();
                    }

                    @Override
                    @SuppressWarnings("unchecked")
                    public T next() {
                        java.lang.Object value = items.next();
                        try {
                            return value == null ? null
                                    : (T) elementClass.getConstructor(java.lang.Object.class).newInstance(value);
                        } catch (Throwable e) {
                            throw failure(e);
                        }
                    }
                };
            }
        };
    }

    private static RuntimeException failure(Throwable e) {
        return e instanceof RuntimeException ? (RuntimeException) e : new IllegalStateException(e.getMessage(), e);
    }
}
