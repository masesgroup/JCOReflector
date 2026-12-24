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

import org.mases.jcobridge.*;
import org.mases.jcobridge.netreflection.*;

/**
 * Prototype (issue #496): the Java side of {@code MASES.JCOReflector.Proxy.JCOReflectorProxy}.
 * The assembly is read from the runtime folder.
 */
public abstract class JavaInterfaceHandler extends JCDelegate implements IJCEventEmit, AutoCloseable {
    static final java.lang.String ASSEMBLY = "MASES.JCOReflectorProxy";
    static final JCOBridge bridge = load();
	static final JCType proxyType = createProxyType();
    static final java.util.concurrent.atomic.AtomicLong indexes = new java.util.concurrent.atomic.AtomicLong(0L);

    // one handler can create more proxies, each with its own index
    private final java.util.List<java.lang.Long> myIndexes = new java.util.ArrayList<>();

    private static JCOBridge load() {
        try {
            JCOBridge instance = JCOBridgeInstance.getInstance(ASSEMBLY);
            instance.AddPath(JCOReflector.getRTFolder());
            instance.AddReference(ASSEMBLY);
            return instance;
        } catch (Throwable e) {
            throw new IllegalStateException("Cannot load " + ASSEMBLY, e);
        }
    }
	
    private static JCType createProxyType() {
        try {
            return bridge.GetType("MASES.JCOReflector.Proxy.JCOReflectorProxy, " + ASSEMBLY);
        } catch (Throwable e) {
            throw new IllegalStateException("Cannot load " + ASSEMBLY, e);
        }
    }

    protected JavaInterfaceHandler() {
        super("MASES.JCOReflector.Proxy.JavaInterfaceHandler, " + ASSEMBLY);
    }

    /** Returns the .NET object which implements the interface and calls this instance. */
    public JCObject createProxy(java.lang.String interfaceTypeName) throws Throwable {
        long index = indexes.incrementAndGet();
        JCObject proxy = (JCObject) proxyType.Invoke("CreateInterfaceProxy", index, interfaceTypeName, this);
        myIndexes.add(index);
        return proxy;
    }

    public void release() throws Throwable {
        for (java.lang.Long index : myIndexes) {
            proxyType.Invoke("ReleaseInterfaceProxy", index.longValue());
        }
        myIndexes.clear();
    }

    @Override
    public void close() throws Exception {
        try {
            release();
        } catch (Exception e) {
            throw e;
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }

    /** Runs the method of the interface with the given signature, as "Int32 Compare(T, T)". */
    protected abstract java.lang.Object invoke(java.lang.String signature, java.lang.Object[] args) throws Throwable;

    public final java.lang.Object EventRaised(java.lang.Object... argsFromJCOBridge) {
        return DelegateInvoked(argsFromJCOBridge);
    }

    public final java.lang.Object DelegateInvoked(java.lang.Object... argsFromJCOBridge) {
        try {
            java.lang.Object result = invoke((java.lang.String) argsFromJCOBridge[0], toArray(argsFromJCOBridge[1]));
            if (result instanceof IJCOBridgeReflected)
                result = ((IJCOBridgeReflected) result).getJCOInstance();
            if (result instanceof JCObject) {
                // a .NET object: handed over as an argument, not as the result
                proxyType.Invoke("SetReturnValue", result);
                return null;
            }
            return result;
        } catch (Throwable e) {
            // an exception thrown here does not reach .NET: report it, the proxy throws there
            report(e);
            return null;
        }
    }

    private static void report(Throwable failure) {
        java.io.StringWriter description = new java.io.StringWriter();
        failure.printStackTrace(new java.io.PrintWriter(description));
        try {
            proxyType.Invoke("SetException", description.toString());
        } catch (Throwable e) {
            JCOReflector.writeLog("Cannot report %s: %s", failure.toString(), e.toString());
        }
    }

    // the object[] may arrive as a Java array or as the .NET array
    private static java.lang.Object[] toArray(java.lang.Object value) {
        if (value instanceof java.lang.Object[]) return (java.lang.Object[]) value;
        java.util.List<java.lang.Object> items = new java.util.ArrayList<>();
        for (java.lang.Object item : (JCObject) value) items.add(item);
        return items.toArray();
    }
}
