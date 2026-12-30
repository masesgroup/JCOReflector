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

/** Finds the classes of the type arguments of a generic object which was created by .NET. */
final class NetGenericTypes {
    private NetGenericTypes() {
    }

    // resolved on the first use, then shared
    private static final class Inspector {
        static final JCType TYPE = load();

        private static JCType load() {
            try {
                return JavaInterfaceHandler.bridge.GetType(
                        "MASES.JCOReflector.Proxy.GenericTypeInspector, " + JavaInterfaceHandler.ASSEMBLY);
            } catch (Throwable e) {
                throw new IllegalStateException("Cannot load the generic type inspector", e);
            }
        }
    }

    private static final java.util.concurrent.ConcurrentHashMap<java.lang.String, Class<?>> classes =
            new java.util.concurrent.ConcurrentHashMap<>();

    static Class<?>[] resolve(NetObject object) throws Throwable {
        return resolve(object.getJCOInstance(), object.getJCOClassName(), object.getClass().getClassLoader());
    }

    static Class<?>[] resolve(java.lang.Object instance, java.lang.String definitionName, ClassLoader loader) throws Throwable {
        java.lang.String names = (java.lang.String) Inspector.TYPE.Invoke("GetTypeArguments", instance, definitionName);
        if (names == null) return null;
        java.lang.String[] clrNames = names.split("\\|");
        Class<?>[] result = new Class<?>[clrNames.length];
        for (int i = 0; i < clrNames.length; i++) {
            result[i] = classOf(clrNames[i], loader);
        }
        return result;
    }

    private static Class<?> classOf(java.lang.String clrName, ClassLoader loader) throws ClassNotFoundException {
        Class<?> found = classes.get(clrName);
        if (found != null) return found;
        if (clrName.equals("System.String")) {
            found = NetString.class;
        } else {
            // the packages of the reflected classes are the namespaces in lower case
            int dot = clrName.lastIndexOf('.');
            java.lang.String packageName = dot < 0 ? "" : clrName.substring(0, dot + 1).toLowerCase(java.util.Locale.ROOT);
            found = Class.forName(packageName + clrName.substring(dot + 1).replace('`', '_'), true, loader);
        }
        classes.put(clrName, found);
        return found;
    }
}
