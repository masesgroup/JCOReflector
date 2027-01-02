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

import org.mases.jcobridge.*;
import org.mases.jcobridge.netreflection.*;

/**
 * The base .NET class managing System.Object, mscorlib, Version=4.0.0.0, Culture=neutral, PublicKeyToken=b77a5c561934e089.
 * <p>
 * 
 * See:
 * <a href="https://docs.microsoft.com/en-us/dotnet/api/System.Object" target="_top">https://docs.microsoft.com/en-us/dotnet/api/System.Object</a>
 */
public class Object extends NetObject {
    /**
     * Fully assembly qualified name: mscorlib, Version=4.0.0.0, Culture=neutral,
     * PublicKeyToken=b77a5c561934e089
     */
    public static final String assemblyFullName = "mscorlib, Version=4.0.0.0, Culture=neutral, PublicKeyToken=b77a5c561934e089";
    /**
     * Assembly name: mscorlib
     */
    public static final String assemblyShortName = "mscorlib";
    /**
     * Qualified class name: System.Object
     */
    public static final String className = "System.Object";
    static JCOBridge bridge = JCOBridgeInstance.getInstance(assemblyFullName);
    /**
     * The type managed from JCOBridge. See {@link JCType}
     */
    public static JCType classType = createType();
    static JCEnum enumInstance = null;
    JCObject classInstance = null;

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
        } catch (JCException e) {
            JCOReflector.writeLog(e);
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

    /**
     * @param instance a {@code JCObject}, or a Java value returned by the bridge
     */
    public Object(java.lang.Object instance) throws Throwable {
        super(instance);
        if (instance instanceof JCObject) {
            classInstance = (JCObject) instance;
        } else if (!isValue(instance))
            throw new Exception("Cannot manage object, it is not a JCObject or a Java value");
    }

    /**
     * Wraps a Java value: the bridge boxes it into the corresponding .NET type.
     *
     * @param value a boxed primitive or a {@code java.lang.String}
     */
    public static Object valueOf(java.lang.Object value) throws Throwable {
        if (!isValue(value))
            throw new IllegalArgumentException("Not a boxed primitive or a string: " + value);
        return new Object(value);
    }

    /**
     * @return the Java value held by this instance
     * @throws UnsupportedOperationException if this instance refers to a .NET object
     */
    public java.lang.Object getValue() {
        java.lang.Object value = getJCOInstance();
        if (isValue(value))
            return value;
        throw new UnsupportedOperationException("The instance does not hold a Java value.");
    }

    private static boolean isValue(java.lang.Object value) {
        return value instanceof java.lang.Boolean || value instanceof java.lang.Byte
                || value instanceof java.lang.Character || value instanceof java.lang.Short
                || value instanceof java.lang.Integer || value instanceof java.lang.Long
                || value instanceof java.lang.Float || value instanceof java.lang.Double
                || value instanceof java.lang.String;
    }

    public Object() throws Throwable {
        try {
            // add reference to assemblyName.dll file
            addReference(JCOReflector.getUseFullAssemblyName() ? assemblyFullName : assemblyShortName);
            setJCOInstance((JCObject) classType.NewObject());
        } catch (JCNativeException jcne) {
            throw translateException(jcne);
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
        // a Java value is held by NetObject only
        return super.getJCOInstance();
    }

    public void setJCOInstance(JCObject instance) {
        classInstance = instance;
        super.setJCOInstance(classInstance);
    }

    public JCType getJCOType() {
        return classType;
    }
}