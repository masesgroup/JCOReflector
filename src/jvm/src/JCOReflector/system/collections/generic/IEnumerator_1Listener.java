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

/** A {@code java.util.Iterator} which .NET sees as {@code IEnumerator<T>}. */
public class IEnumerator_1Listener<T extends IJCOBridgeReflected> extends JavaInterfaceListener implements IEnumerator_1<T> {
    private final java.util.Iterator<T> source;
    private T current;

    IEnumerator_1Listener(Class<?> elementClass, java.util.Iterator<T> source) {
        super(new Class<?>[] { elementClass });
        this.source = source;
    }

    public java.lang.String getJCOAssemblyName() {
        return IEnumerator_1.assemblyFullName;
    }

    public java.lang.String getJCOClassName() {
        return IEnumerator_1.className;
    }

    @Override
    protected java.lang.Object invoke(java.lang.String signature, java.lang.Object[] args) throws Throwable {
        switch (signature) {
            case "Boolean MoveNext()":
                return MoveNext();
            case "T get_Current()":
            case "System.Object get_Current()":
                return current;
            case "Void Dispose()":
                Dispose();
                return null;
            default:
                throw new UnsupportedOperationException(signature);
        }
    }

    public boolean MoveNext() {
        if (!source.hasNext()) return false;
        current = source.next();
        return true;
    }

    public void Dispose() throws Throwable {
        close();
    }

    public boolean hasNext() {
        return source.hasNext();
    }

    public NetObject next() {
        T item = source.next();
        return item == null || item instanceof NetObject ? (NetObject) (java.lang.Object) item : new NetObject(item);
    }
}
