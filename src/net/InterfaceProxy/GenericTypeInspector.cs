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

namespace MASES.JCOReflector.Proxy
{
    /// <summary>Tells Java the type arguments of an object which .NET created.</summary>
    public static class GenericTypeInspector
    {
        static readonly ConcurrentDictionary<Tuple<Type, string>, string> _cache = new();

        /// <summary>
        /// The names of the type arguments with which <paramref name="instance"/> is a
        /// <paramref name="definitionName"/>, separated by '|', or null if it is not one.
        /// </summary>
        public static string GetTypeArguments(object instance, string definitionName) =>
            _cache.GetOrAdd(Tuple.Create(instance.GetType(), definitionName), key =>
            {
                // the object may be of a private class which derives from, or implements, the definition
                var hierarchy = key.Item1.GetInterfaces().ToList();
                for (var current = key.Item1; current != null; current = current.BaseType) hierarchy.Add(current);

                var found = hierarchy.FirstOrDefault(t => t.IsGenericType && t.GetGenericTypeDefinition().FullName == key.Item2);
                return found == null ? null : string.Join("|", found.GetGenericArguments()
                    .Select(a => (a.IsGenericType ? a.GetGenericTypeDefinition() : a).FullName));
            });
    }
}
