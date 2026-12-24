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
using System.IO;
using System.Linq;
using System.Reflection;
using System.Text;

namespace MASES.JCOReflector.Engine
{
    static partial class Reflector
    {
        // Each name stops the generation if it cannot be honoured: a listener silently missing
        // would be noticed only when the code which uses it fails to compile
        static void ExportListeners(IEnumerable<string> interfaceNames)
        {
            foreach (var name in interfaceNames ?? Enumerable.Empty<string>())
            {
                var type = AppDomain.CurrentDomain.GetAssemblies().Select(a => a.GetType(name)).FirstOrDefault(t => t != null);
                if (type == null) throw new InvalidOperationException($"InterfaceListeners: type {name} not found in the reflected assemblies.");
                if (!type.IsInterface || !type.IsPublic) throw new InvalidOperationException($"InterfaceListeners: {name} is not a public interface.");
                if (type.IsGenericType && !EnableGenerics) throw new InvalidOperationException($"InterfaceListeners: {name} is generic and generics are disabled.");

                var destFolder = assemblyDestinationFolder(SourceDestinationFolder, new AssemblyName(type.Assembly.FullName), SplitByAssembly);
                var folder = Path.Combine(destFolder, type.ToPackageName().Replace('.', '\\'));
                var fileName = Path.Combine(folder, type.GetJavaClassName(type.Assembly) + "Listener.java");
                writeFile(fileName, BuildListener(type));
            }
        }

        static string BuildListener(Type type)
        {
            var cases = new StringBuilder();
            var methods = new StringBuilder();
            var javaSignatures = new HashSet<string>();
            var typeArguments = type.GetGenericArguments();

            foreach (var method in new[] { type }.Concat(type.GetInterfaces()).SelectMany(t => t.GetMethods()).Where(m => m.IsAbstract && !m.IsStatic))
            {
                Func<string, Exception> unsupported = reason =>
                    new InvalidOperationException($"InterfaceListeners: {type.FullName} cannot be generated, member \"{method}\" of {method.DeclaringType.Name} {reason}.");

                if (method.DeclaringType != type) throw unsupported("is inherited, which is not supported yet");
                if (method.IsSpecialName) throw unsupported("is a property or event accessor, which is not supported yet");
                if (method.IsGenericMethod) throw unsupported("is a generic method");

                var parameters = method.GetParameters();
                var declarations = new List<string>();
                var values = new List<string>();
                for (int i = 0; i < parameters.Length; i++)
                {
                    var javaType = ListenerJavaType(parameters[i].ParameterType);
                    if (javaType == null) throw unsupported($"has a parameter of type {parameters[i].ParameterType}, which is not supported yet");
                    declarations.Add($"{javaType} {ReplaceSinglekeyword(parameters[i].Name)}");
                    values.Add(ListenerArgument(parameters[i].ParameterType, javaType, i));
                }

                var returnType = method.ReturnType == typeof(void) ? "void" : ListenerJavaType(method.ReturnType);
                if (returnType == null) throw unsupported($"returns {method.ReturnType}, which is not supported yet");

                // as the generated interface does, to avoid the clash with Equals of the reflected objects
                var javaName = method.Name == "Equals" && parameters.All(p => p.ParameterType.IsGenericParameter) ? "EqualsGeneric" : method.Name;
                if (!javaSignatures.Add($"{javaName}({string.Join(",", parameters.Select(p => ListenerJavaType(p.ParameterType)))})"))
                {
                    throw unsupported("differs from another member only for the return type");
                }

                var call = $"{javaName}({string.Join(", ", values)})";
                cases.AppendLine($"            case \"{method}\":");
                cases.AppendLine(returnType == "void" ? $"                {call};\n                return null;" : $"                return {call};");
                methods.AppendLine($"    public abstract {returnType} {javaName}({string.Join(", ", declarations)}) throws Throwable;");
                methods.AppendLine();
            }

            var isGeneric = type.IsGenericTypeDefinition;
            var bounds = isGeneric ? "<" + string.Join(", ", typeArguments.Select(t => $"{t.Name} extends IJCOBridgeReflected")) + ">" : string.Empty;
            var arguments = isGeneric ? "<" + string.Join(", ", typeArguments.Select(t => t.Name)) + ">" : string.Empty;

            return Const.Templates.GetTemplate(Const.Templates.ReflectorInterfaceListenerTemplate)
                                  .Replace("LISTENER_TYPE_PARAMETERS", bounds)
                                  .Replace("LISTENER_TYPE_ARGUMENTS", arguments)
                                  .Replace("LISTENER_IS_GENERIC", isGeneric ? "true" : "false")
                                  .Replace("LISTENER_CLR_NAME", type.FullName)
                                  .Replace("LISTENER_CASES", cases.ToString().TrimEnd())
                                  .Replace("LISTENER_METHODS", methods.ToString())
                                  .Replace(Const.Class.PACKAGE_NAME, type.ToPackageName())
                                  .Replace(Const.Class.PACKAGE_CLASS_NAME, type.GetJavaClassName(type.Assembly))
                                  .Replace(Const.Class.FULLYQUALIFIED_CLASS_NAME, type.FullName)
                                  .Replace(Const.Class.FULL_ASSEMBLY_CLASS_NAME, type.Assembly.FullName);
        }

        // null means not supported
        static string ListenerJavaType(Type type)
        {
            if (type.IsGenericParameter) return type.Name;
            switch (type.FullName)
            {
                case "System.Boolean": return "boolean";
                case "System.Byte": return "byte";
                case "System.Char": return "char";
                case "System.Int16": return "short";
                case "System.Int32": return "int";
                case "System.Int64": return "long";
                case "System.Single": return "float";
                case "System.Double": return "double";
                case "System.String": return "java.lang.String";
                default: return null;
            }
        }

        static string ListenerArgument(Type type, string javaType, int position)
        {
            if (type.IsGenericParameter) return $"this.<{javaType}>toArgument({type.GenericParameterPosition}, args[{position}])";
            var boxed = javaType == "int" ? "java.lang.Integer" : javaType == "char" ? "java.lang.Character"
                        : javaType == "java.lang.String" ? javaType : "java.lang." + char.ToUpperInvariant(javaType[0]) + javaType.Substring(1);
            return $"({boxed}) args[{position}]";
        }
    }
}
