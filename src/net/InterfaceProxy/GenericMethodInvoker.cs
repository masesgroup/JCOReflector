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
using System.Collections.Generic;
using System.Linq;
using System.Reflection;
using System.Runtime.ExceptionServices;

namespace MASES.JCOReflector.Proxy
{
    /// <summary>
    /// Invokes static generic methods inferring their type arguments from the arguments, which the
    /// binder of the bridge does not do. Each argument is a separate parameter so that the bridge unwraps it.
    /// </summary>
    public static class GenericMethodInvoker
    {
        public static object InvokeStatic(string typeName, string methodName) => Run(typeName, methodName);
        public static object InvokeStatic(string typeName, string methodName, object a0) => Run(typeName, methodName, a0);
        public static object InvokeStatic(string typeName, string methodName, object a0, object a1) => Run(typeName, methodName, a0, a1);
        public static object InvokeStatic(string typeName, string methodName, object a0, object a1, object a2) => Run(typeName, methodName, a0, a1, a2);
        public static object InvokeStatic(string typeName, string methodName, object a0, object a1, object a2, object a3) => Run(typeName, methodName, a0, a1, a2, a3);
        public static object InvokeStatic(string typeName, string methodName, object a0, object a1, object a2, object a3, object a4) => Run(typeName, methodName, a0, a1, a2, a3, a4);
        public static object InvokeStatic(string typeName, string methodName, object a0, object a1, object a2, object a3, object a4, object a5) => Run(typeName, methodName, a0, a1, a2, a3, a4, a5);

        static object Run(string typeName, string methodName, params object[] args)
        {
            var type = Type.GetType(typeName, true);
            var matches = type.GetMethods(BindingFlags.Public | BindingFlags.Static)
                              .Where(m => m.Name == methodName && m.IsGenericMethodDefinition && m.GetParameters().Length == args.Length)
                              .Select(m => Close(m, args))
                              .Where(m => m != null)
                              .ToArray();
            var shown = $"{type.FullName}.{methodName}({string.Join(", ", args.Select(a => a?.GetType().ToString() ?? "null"))})";
            if (matches.Length == 0) throw new MissingMethodException($"No generic method can be inferred for {shown}.");
            if (matches.Length > 1) throw new AmbiguousMatchException($"{shown} matches: {string.Join("; ", matches.Select(m => m.ToString()))}.");
            try
            {
                return matches[0].Invoke(null, args);
            }
            catch (TargetInvocationException e) when (e.InnerException != null)
            {
                ExceptionDispatchInfo.Capture(e.InnerException).Throw();
                throw;
            }
        }

        // returns the method closed over the inferred types, or null if it does not accept the arguments
        static MethodInfo Close(MethodInfo definition, object[] args)
        {
            var bindings = new Type[definition.GetGenericArguments().Length];
            var parameters = definition.GetParameters();
            for (int i = 0; i < args.Length; i++)
            {
                if (args[i] != null && !Unify(parameters[i].ParameterType, args[i].GetType(), bindings)) return null;
            }
            if (bindings.Any(b => b == null)) return null;

            MethodInfo closed;
            try
            {
                closed = definition.MakeGenericMethod(bindings);
            }
            catch (ArgumentException)
            {
                return null; // a constraint is not satisfied
            }

            var expected = closed.GetParameters();
            for (int i = 0; i < args.Length; i++)
            {
                var parameterType = expected[i].ParameterType;
                if (args[i] == null)
                {
                    if (parameterType.IsValueType && Nullable.GetUnderlyingType(parameterType) == null) return null;
                }
                else if (!parameterType.IsInstanceOfType(args[i])) return null;
            }
            return closed;
        }

        static bool Unify(Type parameter, Type argument, Type[] bindings)
        {
            if (parameter.IsGenericParameter)
            {
                var bound = bindings[parameter.GenericParameterPosition];
                if (bound == null || argument.IsAssignableFrom(bound)) bindings[parameter.GenericParameterPosition] = argument;
                else if (!bound.IsAssignableFrom(argument)) return false;
                return true;
            }
            // what does not depend on the method is verified on the closed method
            if (!parameter.ContainsGenericParameters) return true;
            if (parameter.IsArray) return argument.IsArray && Unify(parameter.GetElementType(), argument.GetElementType(), bindings);
            if (!parameter.IsGenericType) return false;

            var definition = parameter.GetGenericTypeDefinition();
            var found = Hierarchy(argument).Where(t => t.IsGenericType && t.GetGenericTypeDefinition() == definition).Distinct().ToArray();
            if (found.Length != 1) return false;

            var expected = parameter.GetGenericArguments();
            var actual = found[0].GetGenericArguments();
            for (int i = 0; i < expected.Length; i++)
            {
                if (!Unify(expected[i], actual[i], bindings)) return false;
            }
            return true;
        }

        static IEnumerable<Type> Hierarchy(Type type)
        {
            for (var current = type; current != null; current = current.BaseType) yield return current;
            foreach (var implemented in type.GetInterfaces()) yield return implemented;
        }
    }
}
