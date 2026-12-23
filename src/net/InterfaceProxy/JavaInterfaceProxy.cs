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

using System;
using System.Linq;
using System.Reflection;
using MASES.JCOBridge.C2JBridge;

namespace MASES.JCOReflector.Proxy
{
    /// <summary>The single entry point of the Java side: the method name selects what to run.</summary>
    public delegate object JavaInterfaceHandler(string methodName, object[] args);

    /// <summary>Implements any public interface forwarding its members to a <see cref="JavaInterfaceHandler"/>.</summary>
    public class JavaInterfaceProxy : DispatchProxy
    {
        // Convert<TReturn>(object): the type is known only at runtime
        static readonly MethodInfo ConvertMethod = typeof(JCOBridgeExtensions).GetMethods()
            .Single(m => m.Name == "Convert" && m.IsGenericMethodDefinition
                         && m.GetParameters().Length == 1
                         && m.GetParameters()[0].ParameterType == typeof(object));

        JavaInterfaceHandler _handler;

        /// <summary>Creates the proxy of an interface. Not generic, so that it can be invoked from Java.</summary>
        public static object Create(string interfaceTypeName, JavaInterfaceHandler handler)
        {
            var interfaceType = Type.GetType(interfaceTypeName, true);
            var create = typeof(DispatchProxy).GetMethods()
                .Single(m => m.Name == nameof(DispatchProxy.Create) && m.IsGenericMethodDefinition);
            var proxy = create.MakeGenericMethod(interfaceType, typeof(JavaInterfaceProxy)).Invoke(null, null);
            ((JavaInterfaceProxy)proxy)._handler = handler ?? throw new ArgumentNullException(nameof(handler));
            return proxy;
        }

        protected override object Invoke(MethodInfo targetMethod, object[] args)
        {
            var result = _handler(targetMethod.Name, args ?? Array.Empty<object>());
            var returnType = targetMethod.ReturnType;
            if (returnType == typeof(void)) return null;
            if (result == null)
            {
                if (returnType.IsValueType && Nullable.GetUnderlyingType(returnType) == null)
                    throw new InvalidOperationException($"The Java implementation of {targetMethod.Name} returned no value.");
                return null;
            }
            if (returnType.IsInstanceOfType(result)) return result;
            // a value from Java arrives as a JavaObject, which only the bridge can convert
            return ConvertMethod.MakeGenericMethod(returnType).Invoke(null, new[] { result });
        }
    }
}
