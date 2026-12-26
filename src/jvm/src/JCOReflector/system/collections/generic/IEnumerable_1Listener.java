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

package system.collections.generic;

import org.mases.jcobridge.netreflection.*;

/**
 * A Java {@code Iterable} which .NET sees as {@code IEnumerable<T>}. Create it with the anonymous
 * subclass syntax, which tells the type of the elements:
 * {@code new IEnumerable_1Listener<system.Int32>(list) {}}.
 */
public class IEnumerable_1Listener<T extends IJCOBridgeReflected> extends JavaInterfaceListener implements IEnumerable_1<T> {
    private final java.lang.Iterable<T> source;

    public IEnumerable_1Listener(java.lang.Iterable<T> source) {
        super(true);
        this.source = source;
    }

    public java.lang.String getJCOAssemblyName() {
        return IEnumerable_1.assemblyFullName;
    }

    public java.lang.String getJCOClassName() {
        return IEnumerable_1.className;
    }

    @Override
    protected java.lang.Object invoke(java.lang.String signature, java.lang.Object[] args) throws Throwable {
        switch (signature) {
            case "System.Collections.Generic.IEnumerator`1[T] GetEnumerator()":
            case "System.Collections.IEnumerator GetEnumerator()":
                return GetEnumerator();
            default:
                throw new UnsupportedOperationException(signature);
        }
    }

    public IEnumerator_1<T> GetEnumerator() throws Throwable {
        // each enumeration starts from a new iterator
        return new IEnumerator_1Listener<T>(getTypeArgument(0), source.iterator());
    }

    public java.util.Iterator<NetObject> iterator() {
        final java.util.Iterator<T> items = source.iterator();
        return new java.util.Iterator<NetObject>() {
            public boolean hasNext() {
                return items.hasNext();
            }

            public NetObject next() {
                T item = items.next();
                return item == null || item instanceof NetObject ? (NetObject) (java.lang.Object) item : new NetObject(item);
            }
        };
    }
}
