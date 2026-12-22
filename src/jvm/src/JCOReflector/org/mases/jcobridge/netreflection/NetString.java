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
 * The base .NET class managing System.String, mscorlib, Version=4.0.0.0, Culture=neutral, PublicKeyToken=b77a5c561934e089.
 * <p>
 * 
 * See: <a href="https://docs.microsoft.com/en-us/dotnet/api/System.String" target="_top">https://docs.microsoft.com/en-us/dotnet/api/System.String</a>
 */
public class NetString extends NetObject  {
    /**
     * Fully assembly qualified name: mscorlib, Version=4.0.0.0, Culture=neutral, PublicKeyToken=b77a5c561934e089
     */
    public static final java.lang.String assemblyFullName = "mscorlib, Version=4.0.0.0, Culture=neutral, PublicKeyToken=b77a5c561934e089";
    /**
     * Assembly name: mscorlib
     */
    public static final java.lang.String assemblyShortName = "mscorlib";
    /**
     * Qualified class name: System.String
     */
    public static final java.lang.String className = "System.String";
    static JCOBridge bridge = JCOBridgeInstance.getInstance(assemblyFullName);
    /**
     * The type managed from JCOBridge. See {@link JCType}
     */
    public static JCType classType = createType();
    static JCEnum enumInstance = null;
    JCObject classInstance = null;

    static JCType createType() {
        try {
            java.lang.String classToCreate = className + ", "
                    + (JCOReflector.getUseFullAssemblyName() ? assemblyFullName : assemblyShortName);
            if (JCOReflector.getDebug())
                JCOReflector.writeLog("Creating %s", classToCreate);
            JCType typeCreated = bridge.GetType(classToCreate);
            if (JCOReflector.getDebug())
                JCOReflector.writeLog("Created: %s",
                        (typeCreated != null) ? typeCreated.toString() : "Returned null value");
            return typeCreated;
        } catch (JCException e) {
            JCOReflector.writeLog(e);
            return null;
        }
    }

    void addReference(java.lang.String ref) throws Throwable {
        try {
            bridge.AddReference(ref);
        } catch (JCNativeException jcne) {
            throw translateException(jcne);
        }
    }

    public NetString(java.lang.Object instance) throws Throwable {
        super(instance);
        if (instance instanceof JCObject) {
            classInstance = (JCObject) instance;
        } else if (!(instance instanceof java.lang.String))
            throw new Exception("Cannot manage object, it is not a JCObject or a java.lang.String");
    }

    /**
     * Wraps a Java value: the bridge converts it to {@code System} type when it is passed to .NET.
     */
    public static NetString valueOf(java.lang.String value) throws Throwable {
        return new NetString(value);
    }

    public java.lang.String getValue() {
        java.lang.Object value = getJCOInstance();
        if (value instanceof java.lang.String)
            return (java.lang.String) value;
        throw new UnsupportedOperationException("The instance does not hold a Java value.");
    }

    public java.lang.String getJCOAssemblyName() {
        return assemblyFullName;
    }

    public java.lang.String getJCOClassName() {
        return className;
    }

    public java.lang.String getJCOObjectName() {
        return className + ", " + (JCOReflector.getUseFullAssemblyName() ? assemblyFullName : assemblyShortName);
    }

    public java.lang.Object getJCOInstance() {
        return super.getJCOInstance();
    }

    public void setJCOInstance(JCObject instance) {
        classInstance = instance;
        super.setJCOInstance(classInstance);
    }

    public JCType getJCOType() {
        return classType;
    }
    /**
     * Try to cast the {@link IJCOBridgeReflected} instance into {@link NetString}, a cast assert is made to check if types are compatible.
     * @param from {@link IJCOBridgeReflected} instance to be casted
     * @return {@link NetString} instance
     * @throws java.lang.Throwable in case of error during cast operation
     */
    public static NetString cast(IJCOBridgeReflected from) throws Throwable {
        java.lang.Object value = from.getJCOInstance();
        // a Java value, for example held by a NetObject, has no .NET object to check
        if (!(value instanceof java.lang.String))
            NetType.AssertCast(classType, from);
        return new NetString(value);
    }

    // Methods section

    public boolean Equals(java.lang.String obj) throws Throwable {
        if (classInstance == null) {
            return getValue().equals(obj);
        }
        try {
            return (boolean)classInstance.Invoke("Equals", obj);
        } catch (JCNativeException jcne) {
            throw translateException(jcne);
        }
    }
}
