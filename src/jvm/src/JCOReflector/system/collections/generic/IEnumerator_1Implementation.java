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

import org.mases.jcobridge.*;
import org.mases.jcobridge.netreflection.*;

/** A .NET object seen as {@link IEnumerator_1}. */
public class IEnumerator_1Implementation<T extends IJCOBridgeReflected> extends IEnumeratorImplementation implements IEnumerator_1<T> {
    public static final java.lang.String assemblyFullName = "mscorlib, Version=4.0.0.0, Culture=neutral, PublicKeyToken=b77a5c561934e089";
    public static final java.lang.String assemblyShortName = "mscorlib";
    public static final java.lang.String className = "System.Collections.Generic.IEnumerator`1";

    static JCOBridge bridge = JCOBridgeInstance.getInstance(assemblyFullName);
    public static JCType classType = createType();
    private JCObject instance;

    static JCType createType() {
        try {
            return bridge.GetType(className + ", " + (JCOReflector.getUseFullAssemblyName() ? assemblyFullName : assemblyShortName));
        } catch (JCException e) {
            JCOReflector.writeLog(e);
            return null;
        }
    }

    public IEnumerator_1Implementation(java.lang.Object instance) throws Throwable {
        super(instance);
        if (!(instance instanceof JCObject))
            throw new Exception("Cannot manage object, it is not a JCObject");
        this.instance = (JCObject) instance;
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
        return instance;
    }

    public JCType getJCOType() {
        return classType;
    }

    public static IEnumerator_1Implementation cast(IJCOBridgeReflected from) throws Throwable {
        NetType.AssertCast(classType, from);
        return new IEnumerator_1Implementation(from.getJCOInstance());
    }

    public boolean MoveNext() throws Throwable {
        try {
            return (boolean) instance.Invoke("MoveNext");
        } catch (JCNativeException jcne) {
            throw translateException(jcne);
        }
    }

    public void Dispose() throws Throwable {
        try {
            instance.Invoke("Dispose");
        } catch (JCNativeException jcne) {
            throw translateException(jcne);
        }
    }

    public void Reset() throws Throwable {
        try {
            instance.Invoke("Reset");
        } catch (JCNativeException jcne) {
            throw translateException(jcne);
        }
    }

    public NetObject getCurrent() throws Throwable {
        try {
            return new NetObject(instance.Get("Current"));
        } catch (JCNativeException jcne) {
            throw translateException(jcne);
        }
    }
}
