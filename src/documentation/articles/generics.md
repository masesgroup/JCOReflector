---
title: Generics support
_description: Current state of .NET generics support in JCOReflector — what is reflected, what is intentionally skipped, and the Java-language limits behind those choices.
---

# Generics support

> [!NOTE]
> Support for .NET generic types and members is controlled by an engine-level `EnableGenerics` switch. The switch is off by default in the tool, while the CI that generates the published artifacts, runs the tests and deploys keeps it on. Enabling it changes the shape of the generated Java code (see [Impact on non-generic output](#impact-on-non-generic-output) below).

## Why generics needed dedicated work

Before this feature, JCOReflector discarded every .NET generic type and member during reflection: a generic class, interface, delegate, or method was simply not reflected. This kept the generated Java code simple, but excluded a large and important part of the .NET surface — collections (`List<T>`, `Dictionary<TKey,TValue>`), `Task<TResult>`, LINQ, and most modern .NET APIs are generic.

The core difficulty is that **.NET generics and Java generics work differently at runtime**. .NET generics are *reified*: `List<int>` and `List<string>` are distinct types at runtime, each with its own compiled code and static state. Java generics are implemented via *type erasure*: `List<Integer>` and `List<String>` share a single compiled class, and all type-parameter information is erased by the time the code runs. Mapping the former onto the latter means working around erasure everywhere it would otherwise cause a compile error, and accepting that some .NET APIs simply have no equivalent Java representation.

## How reflected generic types work

- A reflected generic .NET type (e.g. `List<T>`) becomes a parameterized Java class or interface (`List_1<T extends IJCOBridgeReflected>`), following the naming convention `<Name>_<arity>` (arity-based suffix) to avoid collisions between same-named types of different arity (`Lazy_1<T>`, `Lazy_2<T,TMetadata>`, and so on).
- Every type parameter is bounded by `IJCOBridgeReflected`, the marker interface implemented by every JCOReflector-generated class. This is what lets the generated code marshal a type argument back and forth across the bridge — and it is also the source of the most common limitation (see [Bound limitations](#bound-limitations) below).
- Creating an instance of a generated generic class requires the Java "anonymous subclass" idiom, e.g. `new List_1<Foo>(nativeHandle){}` (note the trailing `{}`). This is a deliberate, well-established Java pattern (the same "super type token" trick used by libraries such as Gson and Guava) for recovering a type argument's `Class<?>` at runtime despite erasure: the JVM retains generic information on an anonymous subclass's supertype, even though it discards it everywhere else. Constructing an instance without the trailing `{}` throws a clear `IllegalArgumentException` explaining the required syntax.
- The `Class<?>` recovered this way is cached on the instance (`genericArgumentClasses` in the shared `NetObject` base class) and reused whenever the generated code needs to build a new instance of a type parameter — for example when marshalling a returned array of `T`, or a `ref T` return value from newer .NET APIs — via a helper method (`instantiateGenericArgument`) that builds the instance reflectively instead of writing `new T(...)`, which Java forbids outright.
- Generic **delegates** (`Comparison<T>`, `Func<T>`, and similar) work the same way from the caller's point of view, even though they extend `JCDelegate` rather than `NetObject`: a shared helper (`NetGenericHelper`) recovers the type argument from the anonymous subclass and lazily resolves the closed CLR delegate type the first time it's needed, instead of requiring the caller to build the closed type name by hand. See the [example](#example-sorting-a-list-with-a-generic-comparison-delegate) below.

## What is intentionally not reflected

Several categories of .NET generic APIs are excluded on purpose, because there is no correct way to represent them in Java — not because of a missing feature, but because of a hard language or runtime limit:

- **`ref struct` types** (`Span<T>`, `ReadOnlySpan<T>`, and similar). These wrap a native pointer or stack reference that cannot be boxed, cannot cross the bridge as an object, and have no JVM equivalent. The type itself, and any member that uses it as a parameter or return type, is skipped entirely.
- **"Generic math" interfaces** (`System.Numerics.INumber<TSelf>` and the whole family: `IBinaryInteger`, `IFloatingPointIeee754`, the `I*Operators` interfaces, plus `IParsable`/`ISpanParsable`/`IUtf8SpanParsable`). These rely on C# **static abstract interface members**, a language feature with no Java counterpart at all — a Java interface can never declare a static abstract member. Their operator interfaces are also bound to `TResult = bool`, which can never satisfy the `IJCOBridgeReflected` bound. The whole family is excluded: in practice every generic interface of `System.Numerics`, plus `IParsable`, `ISpanParsable` and `IUtf8SpanParsable`, is matched by pattern.
- **Some method-level type parameters.** A class-level type parameter (e.g. the `T` in `List<T>`) is captured when the instance is built, a type parameter of a single **method** is not. Members whose signature cannot be written in Java for this reason, such as `MemoryMarshal.GetArrayDataReference<T>(T[])`, are skipped. The static generic methods which are reflected infer the type arguments, or receive their classes: see [Static generic methods](#static-generic-methods).
- **A generic class-level parameter used from a `static` member.** In .NET, each closed generic instantiation (`Foo<int>`, `Foo<string>`) has its own independent static state, so a static member can reference the class's own type parameter. In Java there is exactly one shared class per raw type regardless of how many parameterizations exist, so a static context can never see a class-level type parameter. Such members are skipped, except the factories described in [Static factories of generic types](#static-factories-of-generic-types).
- **Genuine erasure collisions.** Some pairs of distinct .NET members become identical once Java erasure removes their type arguments — two overloads (`Task.WhenAny(IEnumerable<Task>)` vs `WhenAny<TResult>(IEnumerable<Task<TResult>>)`), an array parameter next to a `params T[]` (`ImmutableArray<T>.AddRange`), or an inherited member whose erased signature collides with one from a base type or interface. Where a rename keeps both members usable (see [Renaming](#renaming-to-avoid-erasure-collisions) below) that is preferred; where no rename is possible without misrepresenting the API (e.g. two overloads whose only difference disappears entirely under erasure), the losing member is skipped.

## Static factories of generic types

A static method is reflected even if it uses the class-level type parameter when all of these are true:

- it is not itself a generic method;
- it returns the class which declares it;
- all its parameters are delegates.

`Comparer<T>.Create(Comparison<T>)` is an example. The generated method takes the class of each type argument explicitly. When a delegate parameter is typed with the same type arguments, a second overload reads them from the delegate:

```java
Comparison_1<system.Int32> descending = new Comparison_1<system.Int32>() {
    @Override
    public int Invoke(system.Int32 x, system.Int32 y) {
        return java.lang.Integer.compare(y.getValue(), x.getValue());
    }
};

Comparer_1<system.Int32> explicit = Comparer_1.Create(system.Int32.class, descending);
Comparer_1<system.Int32> inferred = Comparer_1.Create(descending);
```

The second overload needs a delegate whose class fixes the type arguments, as the anonymous subclass above does: otherwise it throws `IllegalArgumentException`. `EqualityComparer<T>.Create` has only the explicit overload, because its `Func` parameters are raw, and it exists only for the frameworks which declare it (.NET 8 or later).

`Comparer_1` does not declare `IComparer_1`. To pass it where an `IComparer_1` is expected, wrap its .NET object:

```java
list.Sort(new IComparer_1Implementation<system.Int32>(explicit.getJCOInstance()));
```

## Static generic methods

The type arguments of a static generic method, such as `Enumerable.Where<TSource>`, are not written in Java: .NET infers them from the arguments of the call.

```java
IEnumerable_1 source = new IEnumerable_1Implementation(list.getJCOInstance());
IEnumerable_1 filtered = Enumerable.Where(source, greaterThanOne); // a Func_2<UInt32, system.Boolean>
int count = Enumerable.Count(filtered);
```

The inference applies when:

- every type parameter of the method appears in the type of a parameter;
- the method has no `ref` or `out` parameter, and at most six parameters;
- the class which declares the method is not generic.

> [!NOTE]
> The parameters of these methods are raw (`IEnumerable_1`, `Func_2`), so the **Kotlin** compiler cannot deduce the Java type arguments: write them, as in `Enumerable.Where<UInt32>(source, greaterThanOne)`. They satisfy the compiler only, .NET still infers its own from the arguments.

It is based on the runtime types of the arguments, so a delegate has to declare its own type arguments, as `Func_2<UInt32, system.Boolean>` does. A call which matches no method throws `MissingMethodException`, and a call which matches more than one throws `AmbiguousMatchException`.

A method whose type parameters cannot be deduced, such as `Enumerable.OfType<TResult>` or `Enumerable.Empty<TResult>`, has an overload which receives their classes first:

```java
IEnumerable_1 numbers = Enumerable.OfType(system.UInt32.class, source);
```

## Generic objects returned by .NET

An object created by .NET, such as the list returned by `List<T>.GetRange` or `Enumerable.ToList`, finds the classes of its type arguments from its .NET type, the first time it has to build a `T`. This works for type arguments which have a Java class: the primitive wrappers, `NetString` and the reflected classes, but not nested .NET types.

Properties of type `T`, such as `Task_1.getResult()` or `KeyValuePair_2.getKey()`, build the `T` in the same way, and a `null` value stays `null`. A type argument which is `system.Object` wraps both .NET objects and the values which the bridge returns as Java values, such as strings and numbers. Create one with `system.Object.valueOf`, and read it with `getValue` or with the `cast` of a wrapper, such as `system.Int32.cast`.

Some methods have a generic twin with the very same parameters, as `Task.FromException` and `Task.FromException<TResult>`. As in C#, the call without type arguments invokes the non generic method, and the overload which receives the classes invokes the generic one.

## Delegates from lambdas

A generic delegate can be created with its `of` method, which receives the class of each type argument and a lambda, instead of writing an anonymous subclass:

```java
Func_2<system.Int32, system.Boolean> greaterThanOne =
        Func_2.of(system.Int32.class, system.Boolean.class, value -> system.Boolean.valueOf(value.getValue() > 1));

list.Sort(Comparison_1.of(system.Int32.class, (x, y) -> java.lang.Integer.compare(y.getValue(), x.getValue())));
```

The lambda implements the nested `Lambda` interface of the delegate, which can throw checked exceptions. Kotlin and Scala pass their lambdas in the same way. In Clojure implement the interface with `reify`:

```clojure
(Comparison_1/of system.Int32 (reify Comparison_1$Lambda
                                (Invoke [_ x y] (compare (.getValue x) (.getValue y)))))
```

## Implementing generic interfaces

A generic interface which has a listener can be implemented in Java, as `IComparer<T>` through `IComparer_1Listener<T>`. The listener reads its type arguments from the subclass, like the generic classes and delegates, and it can be passed where the interface is expected:

```java
try (IComparer_1Listener<system.Int32> comparer = new IComparer_1Listener<system.Int32>() {
    @Override
    public int Compare(system.Int32 x, system.Int32 y) {
        return java.lang.Integer.compare(y.getValue(), x.getValue());
    }
}) {
    list.Sort(comparer);
}
```

See [Implementing .NET interfaces in Java](usage.md#implementing-net-interfaces-in-java) for the available listeners and their limits.

## Bound limitations

Every type parameter is declared as `<T extends IJCOBridgeReflected>`. This is necessary for the generated code to marshal `T` across the bridge, but it means a type parameter **cannot** be filled with:

- a plain Java type: `java.lang.String`, or a Java primitive (`int`, `boolean`, ...). These are the types onto which `System.String` and the native-mapped .NET primitives are mapped, and none of them implements `IJCOBridgeReflected`, so using one as a type argument is a compile-time error.

A reflected class is always a valid type argument, so the native-mapped .NET primitives can be used through their wrapper classes. The wrappers of the primitives mapped onto Java types are hand-written classes (`system.Boolean`, `system.Byte`, `system.Char`, `system.Double`, `system.Int16`, `system.Int32`, `system.Int64` and `system.Single`), and a .NET value type that has no Java equivalent, such as `UInt32`, is generated like any other class. For example `List_1<system.Int32>` and `Dictionary_2<UInt32, UInt32>` are valid, and the CLR compares the keys by value, not by wrapper (see the [native types example](#example-native-types-with-generics) below). `System.String` is mapped onto `java.lang.String`: as a type argument use `org.mases.jcobridge.netreflection.NetString` (see [Native types](usage.md#native-types)).

When a .NET type fixes one of its own base type's parameters to such a type — the most common real-world case is `KeyedCollection<string, TItem>`, i.e. any "keyed by name" collection — the affected `extends`/`implements` reference is generated **raw** (unparameterized) instead of failing to compile. This is the same trade-off already accepted elsewhere (see below): the class remains usable, but loses compile-time type-safety on that specific reference. The same rule applies to the type arguments of a generic type used in a member signature, see [Constructed generic types in member signatures](#constructed-generic-types-in-member-signatures).

## Constructed generic types in member signatures

A member signature can mention a generic type built from the type parameters in scope, or from reflected classes: `List<T>.AddRange(IEnumerable<T>)`, `List<T>.GetRange` (which returns `List<T>`), `IDictionary<TKey,TValue>.Keys` (an `ICollection<TKey>`), the `ConcurrentDictionary<TKey,TValue>` constructor taking an `IEnumerable<KeyValuePair<TKey,TValue>>`, or `Assembly.DefinedTypes` (an `IEnumerable<TypeInfo>`). The generated Java signature keeps the type arguments, recursively, for example `IEnumerable_1<KeyValuePair_2<TKey, TValue>>`, instead of the raw `IEnumerable_1`. This applies to:

- the parameters and the return type of methods;
- the parameters of constructors;
- properties, for both the getter and the setter;
- **events whose handler is a generic delegate**, either open on a class-level type parameter (`Progress<T>.ProgressChanged` is an `EventHandler<T>`) or closed (`AppDomain.FirstChanceException` is an `EventHandler<FirstChanceExceptionEventArgs>`). Events with a generic handler used to be dropped altogether, only non-generic delegate types were accepted: now `addProgressChanged` and `removeProgressChanged` are generated and take an `EventHandler_1<T>`.

Only the declared type is parameterized. The instance that wraps a returned object is still created from the raw class name (for example `new ICollection_1Implementation(val)`), so the assignment is an unchecked conversion and javac reports a warning, not an error.

A member declared by a generic base interface is declared in the same way by the interface itself and by the `...Implementation` class of a derived interface: otherwise the two would clash after erasure as soon as another parameter of the member is a type variable.

### When the type stays raw

The following cases keep the raw type, exactly as before, because a parameterized type would not compile or would not override the member it has to override:

- A type argument that does not satisfy the `IJCOBridgeReflected` bound: `String` and the native primitives, as in `List<string>` (see [Bound limitations](#bound-limitations)).
- An **array** used as a type argument, for example `Func<Task[],TResult>` or `Predicate<T[]>`.
- A **nested** type, or a type argument that is a nested type (`ConditionalWeakTable<TKey,TValue>.CreateValueCallback`): nested types are not generated as classes of their own.
- A type argument that is not generated as a class: a `ref struct`, a non-public type, or a delegate that is not exported.
- An **exception** used as a type argument (`IEnumerable<Exception>`, `InArgument<Exception>`). Exceptions are generated as Java throwables, they do not implement `IJCOBridgeReflected`, and `System.Exception` itself has no generated class. The members of an exception class are never parameterized either, since the class cannot declare type variables (see [Exceptions cannot be generic classes](#exceptions-cannot-be-generic-classes)).
- A type argument that is a **method-level** type parameter.
- A member whose name (and, for methods, number of parameters) is already declared by a **base class**. A parameterized override of a raw base member does not override it and Java reports a name clash (`Task<TResult>.ContinueWith(Action<Task<TResult>>)` next to `Task.ContinueWith(Action<Task>)`). The same rule applies to properties and events.
- A type that **implements the same generic interface more than once** with different type arguments (`AspNetMemoryMonitor` implements `IObservable<RecycleLimitInfo>` and `IObservable<LowPhysicalMemoryInfo>`). A Java class can implement a generic interface only once, so the members of that interface keep the raw parameter.
- The members that are generated as deprecated stubs for an interface the class does not implement, and the `Invoke` signature of delegates, which have no constructed type in their own parameters in the .NET base class library.

## Renaming to avoid erasure collisions

Where two members would otherwise collide only because of erasure — not because they are truly the same member — the generated one is renamed with a descriptive suffix rather than dropped, so both remain available:

- `Equals(T)` / `Equals(T, T)` on `IEquatable<T>` / `IEqualityComparer<T>` implementations, which would otherwise erase to the same signature as `NetObject.Equals(IJCOBridgeReflected[, IJCOBridgeReflected])`, are generated as `EqualsGeneric(...)`.
- `Remove(TKey)` / `Contains(TKey)` on `KeyedCollection<TKey,TItem>` and similar types, which would otherwise erase to the same signature as the inherited `Collection<TItem>.Remove(TItem)` / `Contains(TItem)`, are generated as `RemoveByKey(...)` / `ContainsByKey(...)`.

## Exceptions cannot be generic classes

Java forbids a generic class from extending `java.lang.Throwable`, without exception (JLS §8.1.2) — this is not something JCOReflector can work around. A .NET generic exception type (e.g. `FaultException<TDetail>`) is therefore always generated as a **plain, non-generic** Java class. Its class-level type parameter is exposed everywhere as its bound, `IJCOBridgeReflected`, instead of a real type variable — for example `FaultException_1.getDetail()` returns `IJCOBridgeReflected`, not `TDetail`. This is the one case where the generic parameter is always erased to its bound in the public API, by necessity rather than by choice. An exception can neither be used as a type argument of another generic type, for the reasons listed in [Constructed generic types in member signatures](#constructed-generic-types-in-member-signatures).

## `ref` and `out` parameters

Parameters declared as `ref` or `out` in .NET are passed through `JCORefOut<T>`. Generics do not change how it works, and no type-argument information is needed to use it: for a reflected instance, `JCORefOut` passes the underlying .NET instance to the bridge, and the result of the call comes back through the instance supplied by the caller, exactly as in the non-generic `UInt32.TryParse(valueStr, JCORefOut.Create(i))` example. As a consequence, the caller must supply an existing, non-null instance.

An instance member that has a `ref` or `out` parameter of a class-level type parameter is therefore reflected normally. For example, `Dictionary<TKey,TValue>.TryGetValue` is generated as `TryGetValue(TKey key, JCORefOut<TValue> value)`.

Generics affect `ref` and `out` parameters only through the general limits described above:

- A **static** member that uses a class-level type parameter, including as a `ref` or `out` parameter, is not reflected, unless it is one of the [static factories](#static-factories-of-generic-types).
- A method whose return type is a **method-level** type parameter is not reflected, even if it has `ref` parameters. For example, the generic `Interlocked.CompareExchange<T>(ref T, T, T)` and `Interlocked.Exchange<T>(ref T, T)` are skipped, and only the `object` overloads, taking a `JCORefOut<NetObject>`, are generated.
- Two overloads that differ only by what is inside a `JCORefOut<...>` have the same signature after Java erasure, because `JCORefOut<T>` and `JCORefOut<NetObject>` both erase to `JCORefOut`. Only the first one is generated.

## Using generics from Clojure

The anonymous-subclass idiom described above (`new List_1<Foo>(){}`) cannot be written in Clojure. `proxy`, `reify` and `gen-class` generate classes, but none of them writes the generic `Signature` attribute of the superclass, which is exactly what JCOReflector reads to recover the type arguments. A subclass produced by those forms looks, to the reflection code, like a raw `List_1`, so the type argument is lost and instantiating a generic class fails the same way it does in Java when the trailing `{}` is omitted.

To fill that gap, the Clojure tests ship a small helper namespace, `generics.GenericSupport` (currently in `tests/jvm/clojure/src/main/clojure/generics/GenericSupport.clj`). It generates, at runtime, the same kind of class `javac` emits for an anonymous generic subclass.

### The `new-generic` function

```clojure
(gs/new-generic super type-args)
(gs/new-generic super type-args impls)
```

- `super` is the generated generic class to instantiate (for example `List_1`, `Comparison_1` or `IComparer_1Listener`).
- `type-args` is a vector of classes, one per type parameter (for example `[system.Object]`). Each one must satisfy the `IJCOBridgeReflected` bound, so the [bound limitations](#bound-limitations) apply unchanged.
- `impls` is an optional map from a method name to the Clojure function that implements it, for example `{"Invoke" (fn [x y] 0)}`. It is meant for delegates and for classes whose virtual methods must be overridden from Clojure.

The return value is an instance of a public, no-argument subclass of `super`, whose `Signature` attribute is `Super<TypeArg1, ...>`.

### The `new-generic-with` function

```clojure
(gs/new-generic-with super type-args ctor-types ctor-args)
```

It creates the subclass for a constructor which takes arguments: `ctor-types` is the vector of the parameter classes, which must be reference types, and `ctor-args` the vector of the values. For example, a dictionary with a custom comparer:

```clojure
(gs/new-generic-with Dictionary_2 [NetString system.Int32] [IEqualityComparer_1] [comparer])
```

It does not override methods.

A listener of a non-generic interface has no type argument to record: `proxy` is enough, as in `(proxy [IDisposableListener] [] (Dispose [] nil))`.

### How it works

The helper builds the subclass bytecode with the ASM copy that ships inside Clojure (`clojure.asm`), so no extra dependency is needed:

- The class has a public constructor that passes its arguments, none for `new-generic`, to the superclass constructor, and a public field `impl` that holds a Clojure function.
- For every method named in `impls`, the helper looks up the overridable method in the superclass hierarchy (public or protected, not static, not final, bridge and synthetic methods skipped) and overrides it. The override boxes the arguments, calls `impl` with the method name and the argument array, and converts the result back to the declared return type: `void` discards it, `boolean` and `char` are unboxed, the other primitives go through `java.lang.Number`, and reference types are cast.
- The Clojure function receives the **boxed** arguments of the method, so a `Comparison<T>` delegate receives two objects and must return a number that is converted to `int`.
- Generated classes are cached per combination of superclass, type arguments, overridden method names and constructor parameter types, so repeated calls with the same shape reuse one class.
- **Generic classes and generic delegates need nothing different.** `NetObject` (generic classes) and `NetGenericHelper` (generic delegates, which extend `JCDelegate` instead) both read the type arguments from `getGenericSuperclass()` of the instance's class. The generated `Signature` is therefore all they require, whichever base class is involved.
- **The generated class is defined in the same package and class loader as the superclass**, and is named `<package of super>.DynamicGeneratedN` (for example `system.collections.generic.DynamicGenerated1`). This is required: when an instance crosses the bridge, JCOBridge resolves the class by name to read its generic signature and decide which .NET type to allocate. A class that lives only in a private class loader cannot be resolved and the call fails with an exception whose message is just the generated class name. On Java 9 and later the class is defined with `MethodHandles.Lookup.defineClass`; a reflective fallback on `ClassLoader.defineClass` exists for Java 8.

### Example

```clojure
(ns example
  (:require [generics.GenericSupport :as gs])
  (:import [org.mases.jcobridge.netreflection IJCOBridgeReflected]
           [system Comparison_1]
           [system.collections.generic List_1]))

;; a List<System.Object>
(let [^List_1 lst (gs/new-generic List_1 [system.Object])
      a (system.Object.)]
  ;; see "Overload resolution" below for the type hint
  (.Add lst ^IJCOBridgeReflected a))

;; a Comparison<System.Object> delegate implemented by a Clojure function
(def comparison
  (gs/new-generic Comparison_1 [system.Object]
                  {"Invoke" (fn [x y] 0)}))
```

### Limits of the helper

- **Plain type arguments only.** The generated `Signature` lists each type argument as a simple class, so a type argument that is itself parameterized (`List<List<Foo>>`) cannot be expressed. The runtime side agrees: `NetGenericHelper` throws an `IllegalArgumentException` ("unsupported generic argument") for anything that is not a plain class.
- **Overrides are selected by name.** If several overridable methods share the same name, the helper picks the first non-bridge one it finds in the hierarchy. A single entry in `impls` cannot target a specific overload.
- **Overload resolution is done by Clojure, not by `javac`.** Clojure sees only the erased signatures, so a call that `javac` resolves through the generic parameter (`Add(T)`) can be bound by Clojure to a more specific overload, for example an explicit-interface `Add(...)`, which throws `UnsupportedOperationException`. Hinting the arguments as `IJCOBridgeReflected`, as in the example above, forces the intended overload. When no hint is enough (for example `List_1.Sort` with a `Comparison_1`), select the method by reflection.
- **Instances only.** The helper does not make static members or method-level type parameters reachable; the [exclusions listed above](#what-is-intentionally-not-reflected) are the same for every language.
- **Java versions.** The Clojure generics tests pass on Java 8, 11, 17, 21 and 25.
- **Test-only helper.** The helper lives in the test sources and may change.

## Generic constraints

The constraints a .NET generic declares with `where` (`class`, `struct`, `new()`, `notnull`, a base class or interfaces, `allows ref struct`) are not reflected. The generator does not read them: every type parameter of a class, an interface, a delegate, an enumerator or a method is declared in Java as `T extends IJCOBridgeReflected` and nothing else. Java therefore accepts any reflected type as a type argument, including types that .NET would refuse. The constraint is still enforced by the CLR when the closed type is built, so a violation is reported at runtime and not at compile time.

Carrying the constraints to the Java bound of the type parameter was tried, and it does not work for the constraints that name a class:

- **The enum wrappers do not extend `ValueType`.** `where T : struct` is recorded by the compiler as a `ValueType` constraint, and a bound on that class would reject `Nullable<T>` over an enum, which is the most common use of `struct` in the base class library: the generated enum classes extend `NetEnum`, not `Enum` or `ValueType`. The same applies to `where T : Enum`.
- **A class bound changes the erasure of the type parameter.** With `T extends IJCOBridgeReflected` the erasure is `IJCOBridgeReflected`. With a base class bound it is that class, so a member such as `CopyTo(T[], int)` of a generic collection collides with the `CopyTo(ConfigurationElement[], int)` of its non-generic base class, and javac reports a name clash.

The other constraints have no usable Java counterpart:

- **Interface constraints** could be added as further bounds after `IJCOBridgeReflected` (`T extends IJCOBridgeReflected & IComparable_1<T>`), which does not change the erasure. A generated wrapper implements an interface only if all its members are public, so a valid type argument could still be rejected by javac. A use-site check repeating the decision made for the `implements` clause would be needed.
- **`class`, `new()` and `notnull`** say nothing Java can express.

## Known gaps

A number of types and members are excluded through the exporting avoidance map. Each is either a genuine Java erasure limit (two .NET members that cannot coexist once type arguments are erased) or a consequence of the type arguments the bound allows (see [Bound limitations](#bound-limitations)). The types involved are rarely used, so the entries stay in the list for now and are revisited only if a real need comes up.

Whole types:

- `System.Windows.Markup.INameScopeDictionary` — it extends `IDictionary<string, object>`. The type arguments are native types, which the bound does not allow, so the Java interface extends the raw `IDictionary_2`. Its `Implementation` class declares the members with the native types and does not implement the erased abstract methods of the raw base interface: javac reports that `INameScopeDictionaryImplementation` does not override `Add(IJCOBridgeReflected,IJCOBridgeReflected)` of `IDictionary_2`. It is a WPF/XAML markup interface.

Members:

- `SyndicationElementExtensionCollection.Add`
- `ICollection<T>.Add` and `ICollection<T>.Remove` — they affect `IDictionary<TKey,TValue>`, `ISet<T>`, `IMessageFilterTable<T>` and their `Implementation` classes. The entry is kept pending review: see the first item of [Root causes still open](#root-causes-still-open).
- `ImmutableArray<T>.AddRange`
- `Sse41.Extract`
- `TryFormat` on `Guid`, `Version`, `Rune`, `IPAddress` and `IPNetwork`

`SyndicationElementExtensionCollection.Add`, `ImmutableArray<T>.AddRange`, `Sse41.Extract` and `TryFormat` are genuine Java erasure collisions between distinct .NET overloads or members (an array next to a `params T[]`, or an inherited explicit-interface member next to a real public one). They cannot be fixed without misrepresenting the .NET API and are expected to stay, unless a better approach turns up.

A whole-type entry (one without a member list) also stops the type itself from being exported as its own file. Skipping only its members would leave the type's `Implementation` class generated anyway, still missing members inherited from non-excluded interfaces such as `IComparable` or `IFormattable`.

### Interfaces without a listener

A Java class which only implements a generated interface has no .NET object, so it cannot be passed to .NET. Interfaces are implemented through their [listeners](#implementing-generic-interfaces), and not every interface can have one. `IEnumerable<T>` has one written by hand, see [Enumerables](usage.md#enumerables).

### Root causes still open

- **`ICollection<T>.Add` and `ICollection<T>.Remove`.** Resolving constructed type arguments recursively is now done for member signatures (see [Constructed generic types in member signatures](#constructed-generic-types-in-member-signatures)), and it does not remove the need for these entries. They appear to hide a Java erasure collision between a member of the derived interface and one inherited from `ICollection<KeyValuePair<TKey,TValue>>`: `IDictionary<TKey,TValue>.Remove(TKey)` and `ICollection<T>.Remove(T)` both erase to `Remove(IJCOBridgeReflected)`. The collision is not detected today, because the inherited interface exposes the substituted parameter (`KeyValuePair<TKey,TValue>`) rather than a type parameter, and the rename logic described in [Renaming](#renaming-to-avoid-erasure-collisions) is applied to classes only. `ISet<T>.Add` adds a different return type to the same signature.
- **Interfaces that extend a generic interface closed over native types.** An interface such as `INameScopeDictionary : IDictionary<string, object>` cannot name its base interface with type arguments, because `string` and `object` are not allowed by the bound, so the Java interface extends the raw one and the generated `Implementation` class would have to implement the erased abstract methods of that raw base. It is the same trade-off described in [Bound limitations](#bound-limitations), and the type is left out of the reflected ones.

## Impact on non-generic output

Regenerating with `EnableGenerics` disabled reproduces the pre-generics output, with one cosmetic difference: some references are written with their fully-qualified class name where a simple name used to be. This has no effect on the behavior of the generated code, but it means the output is not byte-for-byte identical to a pre-generics build. The resolution of constructed generic types in member signatures and the generation of events with a generic handler are part of the same switch: with `EnableGenerics` disabled they are not applied.

## Example: sorting a list with a generic `Comparison` delegate

This example exercises three mechanisms described above together: constructing a generic class (`List<T>`), passing a generic **delegate** as a synchronous, value-returning callback (`Comparison<T>`), and the anonymous-subclass idiom used for both. The full source lives at `tests/jvm/java/src/generics/GenericComparisonDelegateSortsAList.java`.

```java
List_1<system.Object> list = new List_1<system.Object>() {};
list.Add(new system.Object());
list.Add(new system.Object());

final java.util.concurrent.atomic.AtomicInteger calls = new java.util.concurrent.atomic.AtomicInteger();

Comparison_1<system.Object> comparison = new Comparison_1<system.Object>() {
    @Override
    public int Invoke(system.Object x, system.Object y) {
        calls.incrementAndGet();
        return 0;
    }
};
list.Sort(comparison);

if (calls.get() == 0) throw new AssertionError("Java comparison never invoked");
```

Note that, exactly as for `List_1<T>` itself, the delegate is constructed with the trailing `{}` and only `Invoke` needs to be overridden — the generated `Comparison_1` class resolves its own closed CLR delegate type (`System.Comparison\`1[System.Object]`) lazily, via the same anonymous-subclass capture used everywhere else, instead of requiring the caller to build that name by hand.

## Example: native types with generics

The same test class, `tests/jvm/java/src/generics/GenericComparisonDelegateSortsAList.java`, also checks how native types behave with generics. It covers the cases below.

**Native values in the members of a generic class.** A native `int` can be a constructor argument, and `boolean` and `int` values come back from the members of a generic class as plain Java values:

```java
Dictionary_2<system.Object, system.Object> dict = new Dictionary_2<system.Object, system.Object>(16) {};
dict.Add(key, value);

boolean found = dict.ContainsKey(key);   // boolean result
int count = dict.getCount();             // int property
```

**Wrapper classes of value types as type arguments.** `UInt32` is a reflected class, so it can fill a type parameter, and so can the hand-written wrappers of the primitives such as `system.Int32` (the test uses `UInt32`). The CLR works on the values, and an `out` parameter of a type-argument type returns its result through the instance supplied, as described in [`ref` and `out` parameters](#ref-and-out-parameters):

```java
Dictionary_2<UInt32, UInt32> dict = new Dictionary_2<UInt32, UInt32>() {};
dict.Add(UInt32.Parse("1"), UInt32.Parse("10"));

// a different wrapper holding the same number is the same key
boolean found = dict.ContainsKey(UInt32.Parse("1"));   // true

// the out value comes back through the instance supplied
UInt32 value = UInt32.Parse("0");
dict.TryGetValue(UInt32.Parse("1"), JCORefOut.Create(value));   // value now holds 10
```

A `Comparison_1<UInt32>` delegate can also be passed to `List_1<UInt32>.Sort`, exactly as in the `system.Object` example above.

**Plain Java types.** A plain Java type cannot be a type argument. The test checks the bound of the type parameter by reflection, because using such a type is a compile-time error: `List_1`'s type parameter is bounded by `IJCOBridgeReflected`, and `String`, `Integer` and `Boolean` do not implement it.

> [!NOTE]
> The members of a reflected class mirror the framework the artifact was generated from. `Dictionary<TKey,TValue>.TryAdd` and `EnsureCapacity` do not exist on .NET Framework, so the `net462` artifact does not offer them. The test works on every framework because it uses `Add` and catches the `ArgumentException` thrown for a duplicate key.
