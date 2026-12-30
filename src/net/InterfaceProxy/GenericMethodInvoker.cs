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

        public static object InvokeStaticWithTypes(string typeName, string methodName, string typeArguments) => RunWithTypes(typeName, methodName, typeArguments);
        public static object InvokeStaticWithTypes(string typeName, string methodName, string typeArguments, object a0) => RunWithTypes(typeName, methodName, typeArguments, a0);
        public static object InvokeStaticWithTypes(string typeName, string methodName, string typeArguments, object a0, object a1) => RunWithTypes(typeName, methodName, typeArguments, a0, a1);
        public static object InvokeStaticWithTypes(string typeName, string methodName, string typeArguments, object a0, object a1, object a2) => RunWithTypes(typeName, methodName, typeArguments, a0, a1, a2);
        public static object InvokeStaticWithTypes(string typeName, string methodName, string typeArguments, object a0, object a1, object a2, object a3) => RunWithTypes(typeName, methodName, typeArguments, a0, a1, a2, a3);
        public static object InvokeStaticWithTypes(string typeName, string methodName, string typeArguments, object a0, object a1, object a2, object a3, object a4) => RunWithTypes(typeName, methodName, typeArguments, a0, a1, a2, a3, a4);
        public static object InvokeStaticWithTypes(string typeName, string methodName, string typeArguments, object a0, object a1, object a2, object a3, object a4, object a5) => RunWithTypes(typeName, methodName, typeArguments, a0, a1, a2, a3, a4, a5);

        static readonly ConcurrentDictionary<Tuple<string, string, string, int>, MethodInfo[]> _explicit = new();

        static object RunWithTypes(string typeName, string methodName, string typeArguments, params object[] args)
        {
            var candidates = _explicit.GetOrAdd(Tuple.Create(typeName, methodName, typeArguments, args.Length), key =>
            {
                var types = key.Item3.Split('|').Select(name => Type.GetType(name, true)).ToArray();
                return Type.GetType(key.Item1, true).GetMethods(BindingFlags.Public | BindingFlags.Static)
                    .Where(m => m.Name == key.Item2 && m.IsGenericMethodDefinition
                                && m.GetParameters().Length == key.Item4 && m.GetGenericArguments().Length == types.Length)
                    .Select(m => m.MakeGenericMethod(types))
                    .ToArray();
            });

            var matches = candidates.Where(m => Accepts(m, args)).ToArray();
            if (matches.Length != 1)
            {
                throw new MissingMethodException($"{matches.Length} methods {methodName}<{typeArguments}> of {typeName} accept the arguments.");
            }
            return InvokeMethod(matches[0], args);
        }

        static bool Accepts(MethodInfo method, object[] args)
        {
            var parameters = method.GetParameters();
            for (int i = 0; i < args.Length; i++)
            {
                var parameterType = parameters[i].ParameterType;
                if (args[i] == null)
                {
                    if (parameterType.IsValueType && Nullable.GetUnderlyingType(parameterType) == null) return false;
                }
                else if (!parameterType.IsInstanceOfType(args[i])) return false;
            }
            return true;
        }

        static object InvokeMethod(MethodInfo method, object[] args, object instance = null)
        {
            try
            {
                return method.Invoke(instance, args);
            }
            catch (TargetInvocationException e) when (e.InnerException != null)
            {
                ExceptionDispatchInfo.Capture(e.InnerException).Throw();
                throw;
            }
        }

        public static object InvokeNonGeneric(string typeName, string methodName, string parameterTypes, object instance) => RunNonGeneric(typeName, methodName, parameterTypes, instance);
        public static object InvokeNonGeneric(string typeName, string methodName, string parameterTypes, object instance, object a0) => RunNonGeneric(typeName, methodName, parameterTypes, instance, a0);
        public static object InvokeNonGeneric(string typeName, string methodName, string parameterTypes, object instance, object a0, object a1) => RunNonGeneric(typeName, methodName, parameterTypes, instance, a0, a1);
        public static object InvokeNonGeneric(string typeName, string methodName, string parameterTypes, object instance, object a0, object a1, object a2) => RunNonGeneric(typeName, methodName, parameterTypes, instance, a0, a1, a2);
        public static object InvokeNonGeneric(string typeName, string methodName, string parameterTypes, object instance, object a0, object a1, object a2, object a3) => RunNonGeneric(typeName, methodName, parameterTypes, instance, a0, a1, a2, a3);
        public static object InvokeNonGeneric(string typeName, string methodName, string parameterTypes, object instance, object a0, object a1, object a2, object a3, object a4) => RunNonGeneric(typeName, methodName, parameterTypes, instance, a0, a1, a2, a3, a4);
        public static object InvokeNonGeneric(string typeName, string methodName, string parameterTypes, object instance, object a0, object a1, object a2, object a3, object a4, object a5) => RunNonGeneric(typeName, methodName, parameterTypes, instance, a0, a1, a2, a3, a4, a5);

        static readonly ConcurrentDictionary<Tuple<string, string, string>, MethodInfo> _nonGeneric = new();

        // A method with a generic twin, as Task.FromException, is ambiguous for the binder of the bridge
        static object RunNonGeneric(string typeName, string methodName, string parameterTypes, object instance, params object[] args)
        {
            var method = _nonGeneric.GetOrAdd(Tuple.Create(typeName, methodName, parameterTypes), key =>
            {
                var type = Type.GetType(key.Item1, true);
                var matches = type.GetMethods(BindingFlags.Public | BindingFlags.Static | BindingFlags.Instance)
                    .Where(m => m.Name == key.Item2 && !m.IsGenericMethod
                                && string.Join("|", m.GetParameters().Select(p => p.ParameterType.ToString())) == key.Item3)
                    .ToArray();
                if (matches.Length == 0) throw new MissingMethodException($"{key.Item1}: no method {key.Item2}({key.Item3}).");
                // a member redeclared with "new" hides the inherited one
                return matches.FirstOrDefault(m => m.DeclaringType == type) ?? matches[0];
            });
            return InvokeMethod(method, args, instance);
        }

        // the generic definitions with a name and a number of parameters
        static readonly ConcurrentDictionary<Tuple<string, string, int>, MethodInfo[]> _definitions = new();
        // the closed method depends only on the types of the arguments, so it is inferred once for them
        static readonly ConcurrentDictionary<Call, MethodInfo> _closed = new();

        sealed class Call : IEquatable<Call>
        {
            public readonly string TypeName;
            public readonly string MethodName;
            public readonly Type[] ArgumentTypes; // null for a null argument

            public Call(string typeName, string methodName, object[] args)
            {
                TypeName = typeName;
                MethodName = methodName;
                ArgumentTypes = args.Select(a => a?.GetType()).ToArray();
            }

            public bool Equals(Call other) => other != null && TypeName == other.TypeName && MethodName == other.MethodName
                                              && ArgumentTypes.SequenceEqual(other.ArgumentTypes);

            public override bool Equals(object obj) => Equals(obj as Call);

            public override int GetHashCode() => ArgumentTypes.Aggregate(unchecked(TypeName.GetHashCode() * 31 + MethodName.GetHashCode()),
                                                                         (hash, type) => unchecked(hash * 31 + (type?.GetHashCode() ?? 0)));
        }

        static MethodInfo Resolve(Call call, object[] args)
        {
            var definitions = _definitions.GetOrAdd(Tuple.Create(call.TypeName, call.MethodName, args.Length), key =>
                Type.GetType(key.Item1, true).GetMethods(BindingFlags.Public | BindingFlags.Static)
                    .Where(m => m.Name == key.Item2 && m.IsGenericMethodDefinition && m.GetParameters().Length == key.Item3)
                    .ToArray());

            var matches = definitions.Select(m => Close(m, args)).Where(m => m != null).ToArray();
            if (matches.Length == 1) return matches[0];

            var shown = $"{call.TypeName}: {call.MethodName}({string.Join(", ", call.ArgumentTypes.Select(t => t?.ToString() ?? "null"))})";
            if (matches.Length == 0) throw new MissingMethodException($"No generic method can be inferred for {shown}.");
            throw new AmbiguousMatchException($"{shown} matches: {string.Join("; ", matches.Select(m => m.ToString()))}.");
        }

        static object Run(string typeName, string methodName, params object[] args)
        {
            var call = new Call(typeName, methodName, args);
            var method = _closed.GetOrAdd(call, key => Resolve(key, args));
            return InvokeMethod(method, args);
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

            return Accepts(closed, args) ? closed : null;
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
