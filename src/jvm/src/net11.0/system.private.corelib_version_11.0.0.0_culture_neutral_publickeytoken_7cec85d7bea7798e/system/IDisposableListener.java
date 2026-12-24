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

package system;

import org.mases.jcobridge.netreflection.*;

/**
 * Implements the .NET interface {@code System.IDisposable} in Java.
 * Extend it and pass the instance where the interface is expected.
 */
public abstract class IDisposableListener extends JavaInterfaceListener implements IDisposable {

    protected IDisposableListener() {
        super(false);
    }

    public java.lang.String getJCOAssemblyName() {
        return "System.Private.CoreLib, Version=11.0.0.0, Culture=neutral, PublicKeyToken=7cec85d7bea7798e";
    }

    public java.lang.String getJCOClassName() {
        return "System.IDisposable";
    }

    @Override
    protected final java.lang.Object invoke(java.lang.String signature, java.lang.Object[] args) throws Throwable {
        switch (signature) {
            case "Void Dispose()":
                Dispose();
                return null;
            default:
                throw new UnsupportedOperationException(signature);
        }
    }

    public abstract void Dispose() throws Throwable;

}
