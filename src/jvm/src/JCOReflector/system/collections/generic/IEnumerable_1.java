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

/** .NET {@code System.Collections.Generic.IEnumerable<T>}: written by hand, not reflected. */
public interface IEnumerable_1<T extends IJCOBridgeReflected> extends IJCOBridgeReflected, org.mases.jcobridge.netreflection.IEnumerable {
    public static final java.lang.String assemblyFullName = "mscorlib, Version=4.0.0.0, Culture=neutral, PublicKeyToken=b77a5c561934e089";
    public static final java.lang.String assemblyShortName = "mscorlib";
    public static final java.lang.String className = "System.Collections.Generic.IEnumerable`1";

    public static IEnumerable_1 ToIEnumerable_1(IJCOBridgeReflected from) throws Throwable {
        JCOBridge bridge = JCOBridgeInstance.getInstance(assemblyFullName);
        JCType classType = bridge.GetType(className + ", " + (JCOReflector.getUseFullAssemblyName() ? assemblyFullName : assemblyShortName));
        NetType.AssertCast(classType, from);
        return new IEnumerable_1Implementation(from.getJCOInstance());
    }

    /**
     * The elements as {@code T}: iterating this object itself gives {@link NetObject}.
     * Use it in a try-with-resources statement if the loop may not reach the end.
     */
    default NetIterable<T> asIterable() {
        return NetEnumerables.typed(this);
    }
}
