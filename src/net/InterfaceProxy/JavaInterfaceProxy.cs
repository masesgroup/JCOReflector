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
using System.Collections.Concurrent;
using System.Linq;
using System.Reflection;
using MASES.JCOBridge.C2JBridge;

namespace MASES.JCOReflector.Proxy
{
    /// <summary>The single entry point of the Java side: the method signature selects what to run.</summary>
    public delegate object JavaInterfaceHandler(string signature, object[] args);

    /// <summary>Thrown to the .NET caller when the Java implementation of a member fails.</summary>
    public class JavaImplementationException : Exception
    {
        /// <summary>Initializes the exception with the description received from Java.</summary>
        public JavaImplementationException(string message) : base(message) { }
    }

    /// <summary>Implements any public interface forwarding its members to a <see cref="JavaInterfaceHandler"/>.</summary>
    public class JCOReflectorProxy
    {
        static readonly MethodInfo CreateMethod = typeof(DispatchProxy).GetMethods()
                .Single(m => m.Name == nameof(DispatchProxy.Create) && m.IsGenericMethodDefinition);

        static MethodInfo FromInterfaceType(Type interfaceType) => CreateMethod.MakeGenericMethod(interfaceType, typeof(JavaInnerInterfaceProxy));
        static readonly ConcurrentDictionary<Type, MethodInfo> _proxyTypeMapper = new();
        static readonly ConcurrentDictionary<long, object> _proxies = new();

        // The .NET object returned by the Java method which is running on this thread
        [ThreadStatic] static object _returnValue;

        /// <summary>
        /// Used by Java to return a .NET object: as an argument of an invocation the bridge unwraps it,
        /// as the result of a delegate it arrives as a Java object.
        /// </summary>
        public static void SetReturnValue(object value) => _returnValue = value;

        internal static object TakeReturnValue()
        {
            var value = _returnValue;
            _returnValue = null;
            return value;
        }

        // The failure of the Java method which is running on this thread
        [ThreadStatic] static string _failure;

        /// <summary>Used by Java to report an exception, which the bridge does not carry back from a delegate.</summary>
        public static void SetException(string description) => _failure = description;

        internal static string TakeException()
        {
            var failure = _failure;
            _failure = null;
            return failure;
        }

        /// <summary>Creates the proxy of an interface. Not generic, so that it can be invoked from Java.</summary>
        public static object CreateInterfaceProxy(long index, string interfaceTypeName, JavaInterfaceHandler handler)
        {
            if (handler == null) throw new ArgumentNullException(nameof(handler));
            var interfaceType = Type.GetType(interfaceTypeName, true);
            var proxy = _proxyTypeMapper.GetOrAdd(interfaceType, FromInterfaceType).Invoke(null, null) as JavaInnerInterfaceProxy;
            proxy.SetHandler(handler);
            if (!_proxies.TryAdd(index, proxy))
            {
                throw new InvalidOperationException($"Index {index} has duplicates, cannot store the geenrated proxy.");
            }
            return proxy;
        }

        public static void ReleaseInterfaceProxy(long index)
        {
            if (!_proxies.TryRemove(index, out var proxy))
            {
                throw new InvalidOperationException($"Proxy at index {index} was never registered or just released.");
            }
        }
    }

    /// <summary>Implements any public interface forwarding its members to a <see cref="JavaInterfaceHandler"/>.</summary>
    public class JavaInnerInterfaceProxy : DispatchProxy
    {
        // Convert<TReturn>(object): the type is known only at runtime
        static readonly MethodInfo ConvertMethod = typeof(JCOBridgeExtensions).GetMethods()
            .Single(m => m.Name == "Convert" && m.IsGenericMethodDefinition
                         && m.GetParameters().Length == 1
                         && m.GetParameters()[0].ParameterType == typeof(object));

        static MethodInfo FromReturnType(Type returnType) => ConvertMethod.MakeGenericMethod(returnType);
        static readonly ConcurrentDictionary<Type, MethodInfo> _methodsTypeMapper = new();

        JavaInterfaceHandler _handler;

        static readonly ConcurrentDictionary<MethodInfo, string> _signatures = new();

        // The signature of the generic definition, "Int32 Compare(T, T)": the one the generator sees
        static string SignatureOf(MethodInfo targetMethod) => _signatures.GetOrAdd(targetMethod, method =>
        {
            var type = method.DeclaringType;
            if (type.IsGenericType)
            {
                method = type.GetGenericTypeDefinition().GetMethods().Single(m => m.MetadataToken == method.MetadataToken);
            }
            return method.ToString();
        });

        internal void SetHandler(JavaInterfaceHandler handler)
        {
            _handler = handler;
        }

        protected override object Invoke(MethodInfo targetMethod, object[] args)
        {
            JCOReflectorProxy.TakeReturnValue(); // discard what a failed call may have left
            JCOReflectorProxy.TakeException();
            var result = _handler(SignatureOf(targetMethod), args ?? Array.Empty<object>());
            var failure = JCOReflectorProxy.TakeException();
            if (failure != null) throw new JavaImplementationException(failure);
            var returned = JCOReflectorProxy.TakeReturnValue();
            if (returned != null) return returned;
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
            return _methodsTypeMapper.GetOrAdd(returnType, FromReturnType).Invoke(null, new[] { result });
        }
    }
}
