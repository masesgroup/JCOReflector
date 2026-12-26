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

    public static <T> NetIterable<T> typed(final IJCOBridgeReflected source) {
        return new NetIterable<T>() {
            private final java.util.Set<JCObject> open =
                    java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<JCObject, java.lang.Boolean>());
            private Class<?> elementClass;

            @Override
            public java.util.Iterator<T> iterator() {
                final JCObject cursor;
                try {
                    if (elementClass == null) {
                        Class<?>[] classes = NetGenericTypes.resolve(source.getJCOInstance(), DEFINITION,
                                source.getClass().getClassLoader());
                        if (classes == null) throw new IllegalStateException("The object is not an " + DEFINITION);
                        elementClass = classes[0];
                    }
                    cursor = (JCObject) Cursor.TYPE.Invoke("Open", source.getJCOInstance());
                } catch (Throwable e) {
                    throw failure(e);
                }
                open.add(cursor);

                return new java.util.Iterator<T>() {
                    private java.lang.Boolean available; // null until the cursor has been moved
                    private boolean finished;

                    @Override
                    public boolean hasNext() {
                        if (finished) return false;
                        if (available == null) {
                            if (!open.contains(cursor)) throw new IllegalStateException("The enumeration was closed");
                            try {
                                available = (java.lang.Boolean) cursor.Invoke("MoveNext");
                            } catch (Throwable e) {
                                throw failure(e);
                            }
                            if (!available) {
                                finished = true;
                                dispose(cursor);
                            }
                        }
                        return !finished;
                    }

                    @Override
                    @SuppressWarnings("unchecked")
                    public T next() {
                        if (!hasNext()) throw new java.util.NoSuchElementException();
                        available = null;
                        try {
                            java.lang.Object value = cursor.Get("Current");
                            return value == null ? null
                                    : (T) elementClass.getConstructor(java.lang.Object.class).newInstance(value);
                        } catch (Throwable e) {
                            throw failure(e);
                        }
                    }
                };
            }

            private void dispose(JCObject cursor) {
                if (!open.remove(cursor)) return;
                try {
                    cursor.Invoke("Dispose");
                } catch (Throwable e) {
                    throw failure(e);
                }
            }

            @Override
            public void close() {
                for (JCObject cursor : new java.util.ArrayList<>(open)) {
                    dispose(cursor);
                }
            }
        };
    }

    private static RuntimeException failure(Throwable e) {
        return e instanceof RuntimeException ? (RuntimeException) e : new IllegalStateException(e.getMessage(), e);
    }
}
