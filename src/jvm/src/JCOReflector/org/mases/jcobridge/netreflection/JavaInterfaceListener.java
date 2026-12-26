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

/**
 * The base class of the generated listeners: a .NET interface implemented in Java.
 * <p>
 * To .NET the instance is the proxy returned by {@link #getJCOInstance()}, which forwards
 * each member to {@link #invoke(java.lang.String, java.lang.Object[])}.
 */
public abstract class JavaInterfaceListener implements IJCOBridgeReflected, AutoCloseable {
    private final Class<?>[] typeArguments;
    private final JavaInterfaceHandler handler;
    private JCObject proxy;

    /**
     * @param isGeneric true if the interface is generic: the type arguments are read from the subclass,
     *                  which must be written with the anonymous subclass syntax
     */
    protected JavaInterfaceListener(boolean isGeneric) {
        typeArguments = isGeneric ? NetGenericHelper.resolveTypeArguments(getClass()) : new Class<?>[0];
        handler = createHandler();
    }

    /**
     * @param typeArguments the reflected classes of the type arguments, for a listener created by another one
     */
    protected JavaInterfaceListener(Class<?>[] typeArguments) {
        this.typeArguments = typeArguments;
        handler = createHandler();
    }

    private JavaInterfaceHandler createHandler() {
        return new JavaInterfaceHandler() {
            @Override
            protected java.lang.Object invoke(java.lang.String signature, java.lang.Object[] args) throws Throwable {
                return JavaInterfaceListener.this.invoke(signature, args);
            }
        };
    }

    /** Runs the member of the interface with the given signature. */
    protected abstract java.lang.Object invoke(java.lang.String signature, java.lang.Object[] args) throws Throwable;

    /** Builds the wrapper of an argument whose type is the type argument in the given position. */
    @SuppressWarnings("unchecked")
    protected final <T> T toArgument(int position, java.lang.Object value) throws Throwable {
        if (value == null) return null;
        return (T) typeArguments[position].getConstructor(java.lang.Object.class).newInstance(value);
    }

    /** Returns the class of the type argument in the given position. */
    protected final Class<?> getTypeArgument(int position) {
        return typeArguments[position];
    }

    private java.lang.String getInterfaceName() throws Throwable {
        StringBuilder name = new StringBuilder(getJCOClassName());
        for (int i = 0; i < typeArguments.length; i++) {
            name.append(i == 0 ? "[" : ", ").append((java.lang.String) typeArguments[i].getField("className").get(null));
        }
        if (typeArguments.length != 0) name.append(']');
        return name.append(", ").append(getAssemblyName()).toString();
    }

    private java.lang.String getAssemblyName() {
        java.lang.String fullName = getJCOAssemblyName();
        return JCOReflector.getUseFullAssemblyName() ? fullName : fullName.split(",")[0];
    }

    /** Returns the .NET proxy, which is created on the first request. */
    public synchronized java.lang.Object getJCOInstance() {
        if (proxy == null) {
            try {
                proxy = handler.createProxy(getInterfaceName());
            } catch (Throwable e) {
                throw new IllegalStateException("Cannot create the proxy of " + getJCOClassName(), e);
            }
        }
        return proxy;
    }

    public java.lang.String getJCOObjectName() {
        return getJCOClassName() + ", " + getAssemblyName();
    }

    public JCType getJCOType() {
        try {
            return JCOBridgeInstance.getInstance(getJCOAssemblyName()).GetType(getInterfaceName());
        } catch (Throwable e) {
            throw new IllegalStateException("Cannot find the type of " + getJCOClassName(), e);
        }
    }

    @Override
    public synchronized void close() throws Exception {
        handler.close();
        proxy = null;
    }
}
