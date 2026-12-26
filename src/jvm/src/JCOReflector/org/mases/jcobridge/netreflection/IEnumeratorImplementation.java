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
 * The base .NET class managing System.Collections.IEnumerator, mscorlib,
 * Version=4.0.0.0, Culture=neutral, PublicKeyToken=b77a5c561934e089. Extends
 * {@link NetObject}.
 */
public class IEnumeratorImplementation extends NetObject implements IEnumerator {
    public static final String assemblyFullName = "mscorlib, Version=4.0.0.0, Culture=neutral, PublicKeyToken=b77a5c561934e089";
    public static final String assemblyShortName = "mscorlib";
    public static final String className = "System.Collections.IEnumerator";
    static JCOBridge bridge = JCOBridgeInstance.getInstance(assemblyFullName);
    public static JCType classType = createType();
    static JCEnum enumInstance = null;
    java.util.Iterator<?> classInstance = null;

    static JCType createType() {
        try {
            String classToCreate = className + ", "
                    + (JCOReflector.getUseFullAssemblyName() ? assemblyFullName : assemblyShortName);
            if (JCOReflector.getDebug())
                JCOReflector.writeLog("Creating %s", classToCreate);
            JCType typeCreated = bridge.GetType(classToCreate);
            if (JCOReflector.getDebug())
                JCOReflector.writeLog("Created: %s",
                        (typeCreated != null) ? typeCreated.toString() : "Returned null value");
            return typeCreated;
        } catch (JCException jce) {
            JCOReflector.writeLog(jce);
            return null;
        }
    }

    void addReference(String ref) throws Throwable {
        try {
            bridge.AddReference(ref);
        } catch (JCNativeException jcne) {
            throw translateException(jcne);
        }
    }

    public IEnumeratorImplementation(Object instance) {
        if (instance instanceof JCObject) {
            classInstance = ((JCObject) instance).iterator();
            if (classInstance == null) {
                // the bridge returns no iterator for some objects, as the results of LINQ
                try {
                    classInstance = NetEnumerables.cursor(instance);
                } catch (RuntimeException e) {
                    // the object is not an enumerable: it stays without iterator, as before
                    JCOReflector.writeLog(e);
                }
            }
        }
    }

    public String getJCOAssemblyName() {
        return assemblyFullName;
    }

    public String getJCOClassName() {
        return className;
    }

    public String getJCOObjectName() {
        return className + ", " + (JCOReflector.getUseFullAssemblyName() ? assemblyFullName : assemblyShortName);
    }

    public java.lang.Object getJCOInstance() {
        return classInstance;
    }

    public JCType getJCOType() {
        return classType;
    }

    public static IEnumerator ToIEnumerator(IJCOBridgeReflected from) throws Throwable {
        if (from.getJCOInstance() instanceof JCObject) {
            return new IEnumeratorImplementation((JCObject) from.getJCOInstance());
        }
        return null;
    }

    public boolean hasNext() {
        if (classInstance == null)
            throw new UnsupportedOperationException("classInstance is null.");
        return classInstance.hasNext();
    }

    public NetObject next() {
        if (classInstance == null)
            throw new UnsupportedOperationException("classInstance is null.");
        try {
            return new NetObject(classInstance.next());
        } catch (Throwable jce) {
            throw new java.util.NoSuchElementException(jce.getMessage());
        }
    }

}