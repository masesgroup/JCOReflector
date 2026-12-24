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
 * Implements the .NET interface {@code System.Collections.Generic.IEqualityComparer`1} in Java.
 * Extend it and pass the instance where the interface is expected.
 */
public abstract class IEqualityComparer_1Listener<T extends IJCOBridgeReflected> extends JavaInterfaceListener implements IEqualityComparer_1<T> {

    protected IEqualityComparer_1Listener() {
        super(true);
    }

    public java.lang.String getJCOAssemblyName() {
        return "System.Private.CoreLib, Version=10.0.0.0, Culture=neutral, PublicKeyToken=7cec85d7bea7798e";
    }

    public java.lang.String getJCOClassName() {
        return "System.Collections.Generic.IEqualityComparer`1";
    }

    @Override
    protected final java.lang.Object invoke(java.lang.String signature, java.lang.Object[] args) throws Throwable {
        switch (signature) {
            case "Boolean Equals(T, T)":
                return EqualsGeneric(this.<T>toArgument(0, args[0]), this.<T>toArgument(0, args[1]));
            case "Int32 GetHashCode(T)":
                return GetHashCode(this.<T>toArgument(0, args[0]));
            default:
                throw new UnsupportedOperationException(signature);
        }
    }

    public abstract boolean EqualsGeneric(T x, T y) throws Throwable;

    public abstract int GetHashCode(T obj) throws Throwable;

}
