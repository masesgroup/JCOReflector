---
title: Using JCOReflector
_description: How to add the JCOReflector artifacts to a project, how the runtime starts, and how to run the reflection tool with job files.
---

# Using JCOReflector

This article covers the three things needed to work with JCOReflector: using the artifacts already published on Maven Central, what happens when the runtime starts, and how to generate the artifacts yourself with the reflection tool.

## Using the artifacts published on Maven Central

JCOReflector publishes one artifact for each .NET flavor, all in the `com.masesgroup` group. They differ only in the artifact id:

| .NET flavor | Artifact id | Maven Central | Javadoc |
|:---|:---|:--:|:--:|
| .NET Framework (Windows only) | `jcoreflector_net462` | [![Maven Central](https://img.shields.io/maven-central/v/com.masesgroup/jcoreflector_net462.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/com.masesgroup/jcoreflector_net462) | [![.NET Framework 4.6.2+ Javadoc](https://img.shields.io/badge/Javadoc-view-blue?logo=openjdk&logoColor=white)](https://jcoreflector.masesgroup.com/net462/index.html) |
| .NET 10 | `jcoreflector_net10.0` | [![Maven Central](https://img.shields.io/maven-central/v/com.masesgroup/jcoreflector_net10.0.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/com.masesgroup/jcoreflector_net10.0) | [![.NET 10 Javadoc](https://img.shields.io/badge/Javadoc-view-blue?logo=openjdk&logoColor=white)](https://jcoreflector.masesgroup.com/net10.0/index.html) |
| .NET 11 | `jcoreflector_net11.0` | [![Maven Central](https://img.shields.io/maven-central/v/com.masesgroup/jcoreflector_net11.0.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/com.masesgroup/jcoreflector_net11.0) | [![.NET 11 Javadoc](https://img.shields.io/badge/Javadoc-view-blue?logo=openjdk&logoColor=white)](https://jcoreflector.masesgroup.com/net11.0/index.html) |

With Maven, add the dependency for the flavor you want to use:

```xml
<dependency>
    <groupId>com.masesgroup</groupId>
    <artifactId>jcoreflector_net462</artifactId>
    <version>2.0.0.0</version>
</dependency>
```

and with Gradle:

```groovy
implementation 'com.masesgroup:jcoreflector_net462:2.0.0.0'
```

To work with another framework, change only the artifact id, for example to `jcoreflector_net10.0`. The Java code does not change, as long as the classes it uses exist in the framework you selected.

> [!NOTE]
> The version shown above is the one published when this article was written. The Maven Central badge in the table shows the latest one.

A few things to know:

- The artifacts embed the JCOBridge runtime (`JCOBridge.jar` and the native libraries) as resources, so JCOBridge does not have to be added as a separate dependency. The JVM cannot load a jar nested in another jar, so the runtime must be extracted once and `JCOBridge.jar` added to the classpath: see [Preparing the runtime](#preparing-the-runtime).
- The minimum Java version is Java 8, and a .NET runtime matching the artifact must be available on the machine. See the project README for the full list of supported versions.
- JCOBridge has its own licensing, independent of the MIT license of JCOReflector: [JCOBridge 2.6.\*](https://www.jcobridge.com) can be used for free without any obligations. A commercial license must be purchased — or the software uninstalled — if you derive direct or indirect income from its usage.

### Using the latest changes (snapshots)

The snapshots of the artifacts are active: the latest changes can be used before the next release by selecting the `SNAPSHOT` version of the artifact, for example `2.0.1.0-SNAPSHOT` for `jcoreflector_net10.0`. Snapshots are not published on Maven Central: add the snapshot repository to the project.

> [!NOTE]
> The current snapshot version is `2.0.1.0-SNAPSHOT`. It follows the version of the project and is updated every time the version changes.

With Maven:

```xml
<repositories>
    <repository>
        <id>central-snapshots</id>
        <url>https://central.sonatype.com/repository/maven-snapshots/</url>
        <releases><enabled>false</enabled></releases>
        <snapshots><enabled>true</enabled></snapshots>
    </repository>
</repositories>

<dependency>
    <groupId>com.masesgroup</groupId>
    <artifactId>jcoreflector_net10.0</artifactId>
    <version>2.0.1.0-SNAPSHOT</version>
</dependency>
```

and with Gradle:

```groovy
repositories {
    mavenCentral()
    maven { url 'https://central.sonatype.com/repository/maven-snapshots/' }
}

dependencies {
    implementation 'com.masesgroup:jcoreflector_net10.0:2.0.1.0-SNAPSHOT'
}
```

The available snapshot versions are listed in the `maven-metadata.xml` file of the artifact in the snapshot repository.

> [!WARNING]
> A snapshot can change at any time and it is not meant for production use.

## Initializing the runtime

All the examples of the project start with the same call:

```java
import org.mases.jcobridge.netreflection.JCOReflector;
import system.Console;

public class Hello {
    public static void main(String[] args) throws Throwable {
        JCOReflector.init(args);
        Console.WriteLine("Hello from .NET");
    }
}
```

Once the runtime files are available (see [Preparing the runtime](#preparing-the-runtime)), no other initialization is needed. JCOReflector starts everything the first time a reflected class is used: at that moment it initializes JCOBridge, which loads the CLR in the same process, and then serves every following request.

`init` stores the command-line arguments of the application, which are handed to JCOBridge when the runtime initializes, and applies the options it recognizes (see below). The call must come before the first use of a reflected class; once the runtime is initialized, the arguments are silently ignored. The call is optional: without it JCOBridge receives no arguments. `setCommandLineArgs(args)` only stores the arguments, without interpreting any option.

The same call is used in the other JVM languages:

```scala
JCOReflector.init(args)
```

```kotlin
JCOReflector.init(args)
```

```clojure
(JCOReflector/init (into-array String args))
```

### Command-line options

`init` interprets the following options and leaves the other arguments to the application. Each one has an equivalent setting that can be applied from code:

| Option | Effect | Equivalent setting |
|:---|:---|:---|
| `-debug` | Enables the flag that reports debug information | `setDebug(true)` |
| `-logging` | Enables the logging mechanism | `setLogging(true)` |
| `-logfilename <file>` | Name of the file used by the logging mechanism (`JCOBridge.log` by default) | `setLogFilename(file)` |
| `-instancebyassembly` | Creates a bridge instance for each assembly instead of a single global one | `setInstanceByAssembly(true)` |
| `-path <path>` | Adds a search path for the assemblies | `registerPath(path)` |
| `-scopedon <name>`, `-scopedonversion <version>` | ScopedOn name and version handed to JCOBridge: see the [JCOBridge](https://www.jcobridge.com) documentation | `setScopedOn(name)`, `setScopedOnVersion(version)` |
| `-prepare...` | Prepares the runtime, see [Preparing the runtime](#preparing-the-runtime) | `initRT(folder)`, `initTempRT()`, `initDefaultRT()` |
| `-init...` | Deprecated since 2.0.1 | `initRT(folder)`, `initTempRT()` |

The options are processed in the order they are given. `-logfilename`, `-instancebyassembly` and `-path` have effect only before the runtime initializes, and are silently ignored afterwards. A `-prepare...` option ends the process (except the `andrun` variants), so the other options must come before it.

The options are meant for the applications that pass their arguments to `init`: the flags are applied to the process that will use the reflected classes. When `JCOReflector` is started directly as the main class, the process ends right after the options are processed, so only the `-prepare...` ones have a visible effect.

### Other settings

`JCOReflector` offers a few more static settings. Some of them can be applied only before the runtime initializes, and are silently ignored afterwards:

| Setting | Purpose |
|:---|:---|
| `setCommandLineArgs(String[])` | Command-line arguments handed to JCOBridge |
| `registerPath(String)` | Registers a search path within the engine |
| `setInstanceByAssembly(boolean)` | Uses one JCOBridge instance per assembly instead of a single global one |
| `setUseFullAssemblyName(boolean)` | Uses the full assembly name, instead of the short one, when creating .NET types |

The following ones can be changed at any time:

| Setting | Purpose |
|:---|:---|
| `setDebug(boolean)` | Enables debug messages |
| `setLogging(boolean)` | Enables the logging of the JCOBridge events (to `JCOBridge.log` by default) |
| `setConsoleLog(boolean)` | Writes the JCOReflector log messages also to the console |

JCOReflector writes its own messages to a `JCOReflector.log` file, created in the working directory of the application.

## Preparing the runtime

> [!NOTE]
> The `-prepare...` options and the `initDefaultRT` method are not available in version 2.0.0.0: use a [snapshot](#using-the-latest-changes-snapshots) until the next release.

The JCOBridge runtime is embedded in the artifact as a set of files (`JCOBridge.jar`, native libraries, ...). They must be extracted to a folder, and `JCOBridge.jar` must be in the classpath when the application starts. This is done in two steps.

### Step 1: prepare the runtime

Run it once, with the JCOReflector jar only:

```
java -cp jcoreflector_net10.0-2.0.0.0.jar org.mases.jcobridge.netreflection.JCOReflector -preparedefaultrt
```

The command extracts the runtime into the `runtime` folder of the working directory, prints the absolute path of the folder (and nothing else) and exits. The exit code is 0 only if the runtime is ready, so the output can be captured by a script:

```bash
RT_DIR=$(java -cp jcoreflector_net10.0-2.0.0.0.jar org.mases.jcobridge.netreflection.JCOReflector -preparedefaultrt)
```

```powershell
$rtDir = (& java -cp jcoreflector_net10.0-2.0.0.0.jar org.mases.jcobridge.netreflection.JCOReflector -preparedefaultrt | Out-String).Trim()
if ($LASTEXITCODE -ne 0 -or -not $rtDir) { throw "JCOReflector -preparedefaultrt failed" }
```

The option has the form `-prepare[default|temp](rt|jar|rtjar)[andrun]`:

| Part | Meaning |
|:---|:---|
| *(nothing)* | The folder follows as the next argument: `-preparert <folder>` |
| `default` | The `runtime` folder of the working directory |
| `temp` | A new temporary folder (not with `rtjar`) |
| `rt` | The whole runtime: `JCOBridge.jar` and the native libraries |
| `jar` | Only `JCOBridge.jar` |
| `rtjar` | Both, in the same folder |
| `andrun` | After the preparation the process continues and initializes the runtime (only with `rt`): `JCOBridge.jar` must already be in the classpath |

The preparation can be repeated: if the folder already contains the runtime of the same artifact nothing is written; if it contains the runtime of another version only the files extracted by the previous run are replaced, and the other files of the folder are never touched.

> [!NOTE]
> A `-prepare...` option given to `init` ends with the process exit, except for the `andrun` variants.

### Step 2: run the application

Add `JCOBridge.jar` of the prepared folder to the classpath (`;` instead of `:` on Windows):

```
java -cp "app.jar:jcoreflector_net10.0-2.0.0.0.jar:runtime/JCOBridge.jar" Hello
```

The same classpath is needed to compile the sources that use the reflected classes:

```
javac -cp "jcoreflector_net10.0-2.0.0.0.jar:$RT_DIR/JCOBridge.jar" Hello.java
```

The runtime can also be prepared from code, when `JCOBridge.jar` is already in the classpath: `JCOReflector.initDefaultRT()`, `JCOReflector.initTempRT()` and `JCOReflector.initRT(folder)` prepare the runtime and initialize it. They return `false` if the preparation fails (see `JCOReflector.log`).

### Maven projects

In a Maven project the two steps are two executions of the `exec-maven-plugin`, both run on request (they have no phase, so the build does not run them), and `JCOBridge.jar` is added to the compile classpath by a profile that is active only when the jar has already been extracted:

1. `mvn exec:exec@prepare-jar` extracts `JCOBridge.jar` into the `jcobridge` folder of the project, once;
2. `mvn compile exec:exec@run` compiles the project, with `JCOBridge.jar` in the classpath, and runs the main class with `-preparedefaultrtandrun`: its first run extracts the runtime into the `runtime` folder.

The preparation runs in a forked JVM (`exec:exec`, not `exec:java`) because the `-prepare...` options end the process. A profile is evaluated when Maven starts, so the jar cannot be extracted and used in the same build: run step 1 again when the version of the JCOReflector artifact changes. The main class is yours, and it calls `JCOReflector.init(args)`:

```java
package com.yourpackage;

import org.mases.jcobridge.netreflection.JCOReflector;
import system.Console;

public class YourMainClass {
    public static void main(String[] args) throws Throwable {
        JCOReflector.init(args);
        Console.WriteLine("Hello from .NET");
    }
}
```

This is the `pom.xml` of the project:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.yourpackage</groupId>
    <artifactId>your-artifact</artifactId>
    <version>1.0.0-SNAPSHOT</version>


    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <jcoreflector.version>2.0.1.0-SNAPSHOT</jcoreflector.version>
    </properties>

    <!-- Needed only for a SNAPSHOT version: remove it when using a released version -->
    <repositories>
        <repository>
            <id>central-snapshots</id>
            <url>https://central.sonatype.com/repository/maven-snapshots/</url>
            <releases><enabled>false</enabled></releases>
            <snapshots><enabled>true</enabled></snapshots>
        </repository>
    </repositories>

    <dependencies>
        <dependency>
            <groupId>com.masesgroup</groupId>
            <artifactId>jcoreflector_net10.0</artifactId>
            <version>${jcoreflector.version}</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <!-- Builds the Maven dependency classpath string into ${maven.runtime.classpath} -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-dependency-plugin</artifactId>
                <version>3.8.1</version>
                <executions>
                    <execution>
                        <id>build-classpath</id>
                        <phase>validate</phase>
                        <goals>
                            <goal>build-classpath</goal>
                        </goals>
                        <configuration>
                            <outputProperty>maven.runtime.classpath</outputProperty>
                        </configuration>
                    </execution>
                </executions>
            </plugin>

            <!--
              Both executions have no phase: they run only when requested (mvn exec:exec@id).
              They fork a JVM: the "-prepare..." options end the process with System.exit, which
              would stop Maven if they were run in its own JVM (exec:java).
            -->
            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>exec-maven-plugin</artifactId>
                <version>3.5.0</version>
                <executions>
                    <!-- Step 1: extracts the embedded JCOBridge.jar; it prints the folder and exits -->
                    <execution>
                        <id>prepare-jar</id>
                        <goals>
                            <goal>exec</goal>
                        </goals>
                        <configuration>
                            <executable>java</executable>
                            <arguments>
                                <argument>-cp</argument>
                                <classpath/>
                                <argument>org.mases.jcobridge.netreflection.JCOReflector</argument>
                                <argument>-preparejar</argument>
                                <argument>${project.basedir}/jcobridge</argument>
                            </arguments>
                        </configuration>
                    </execution>

                    <!-- Step 2: runs YOUR main class, which calls JCOReflector.init(args): -->
                    <!-- -preparedefaultrtandrun extracts the runtime into ./runtime and goes on -->
                    <execution>
                        <id>run</id>
                        <goals>
                            <goal>exec</goal>
                        </goals>
                        <configuration>
                            <executable>java</executable>
                            <arguments>
                                <argument>-cp</argument>
                                <argument>${project.build.outputDirectory}${path.separator}${maven.runtime.classpath}${path.separator}${project.basedir}/runtime/JCOBridge.jar</argument>
                                <argument>com.yourpackage.YourMainClass</argument>
                                <argument>-preparedefaultrtandrun</argument>
                            </arguments>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>

    <profiles>
        <!--
          Active only when step 1 has already extracted the jar (a profile is evaluated when Maven
          starts, so the jar cannot be created and used in the same build). The system scope
          dependency is part of the compile classpath.
          Maven warns about system paths inside the project: it is expected.
        -->
        <profile>
            <id>jcobridge-prepared</id>
            <activation>
                <file>
                    <exists>${basedir}/jcobridge/JCOBridge.jar</exists>
                </file>
            </activation>
            <dependencies>
                <dependency>
                    <groupId>JCOBridge</groupId>
                    <artifactId>JCOBridge</artifactId>
                    <version>prepared</version>
                    <scope>system</scope>
                    <systemPath>${project.basedir}/jcobridge/JCOBridge.jar</systemPath>
                </dependency>
            </dependencies>
        </profile>
    </profiles>
</project>
```

> [!NOTE]
> Maven warns about the system path inside the project directory: it is expected. Add `jcobridge/`, `runtime/` and `JCOReflector.log` to the files ignored by the version control.

## Native types

Members which use a native .NET type take and return the Java type directly: the bridge converts the value.

| .NET type | C# name | Java type | Wrapper class |
|---|---|---|---|
| `System.Boolean` | `bool` | `boolean` | `system.Boolean` |
| `System.Byte` | `byte` | `byte` | `system.Byte` |
| `System.Char` | `char` | `char` | `system.Char` |
| `System.Int16` | `short` | `short` | `system.Int16` |
| `System.Int32` | `int` | `int` | `system.Int32` |
| `System.Int64` | `long` | `long` | `system.Int64` |
| `System.Single` | `float` | `float` | `system.Single` |
| `System.Double` | `double` | `double` | `system.Double` |
| `System.String` | `string` | `java.lang.String` | `org.mases.jcobridge.netreflection.NetString` |

`System.Byte` is unsigned, the Java `byte` is signed: `(byte) 200` is 200 in .NET, but reads as -56 in Java. Use `java.lang.Byte.toUnsignedInt(value)` to get 200.

`System.Single` and `float` are the same .NET type: `float` is the C# name of `System.Single`. The wrapper is named after the .NET type, so use `system.Single`. `system.Float` is deprecated and its constructor throws an exception, because .NET has no `System.Float`.

### Wrapper classes

Java does not allow primitives where a reflected object is needed, for example as a type argument of a generic type, and it has no user-defined implicit conversions. Create the wrapper with `valueOf` and read the value with `getValue`:

```java
List_1<system.Int32> numbers = new List_1<system.Int32>() {};
numbers.Add(system.Int32.valueOf(5));
int first = numbers.ToArray()[0].getValue();

Dictionary_2<NetString, system.Single> map = new Dictionary_2<NetString, system.Single>() {};
map.Add(NetString.valueOf("one"), system.Single.valueOf(1.0f));
```

A wrapper created with `valueOf` holds the Java value, not a .NET object: `Equals` and `CompareTo` with a value of the same type are computed in Java (`NetString` has no local `CompareTo`), and members such as `ToString(String format)` are not available.

### Casting returned values

A member declared to return `System.Object` returns a `NetObject`. Use the `cast` method of the wrapper to get the value:

```java
Queue queue = new Queue();
queue.Enqueue(system.Int32.valueOf(5));
queue.Enqueue(NetString.valueOf("abc"));

int number = system.Int32.cast(queue.Dequeue()).getValue();
java.lang.String text = NetString.cast(queue.Dequeue()).getValue();
```

`GetType` on a `NetObject` which holds a Java value returns the .NET type of the table above, for example `System.Int32` for a `java.lang.Integer`.

> [!NOTE]
> `system.Boolean`, `system.Byte` and `system.Double` have the same simple name of classes in `java.lang`: with `import system.*;` write their full name.

## Implementing .NET interfaces in Java

For some interfaces the reflected library has a listener: an abstract class named as the interface plus `Listener`. Implement its methods and pass the instance where the interface is expected.

```java
try (IComparer_1Listener<system.Int32> descending = new IComparer_1Listener<system.Int32>() {
    @Override
    public int Compare(system.Int32 x, system.Int32 y) {
        return java.lang.Integer.compare(y.getValue(), x.getValue());
    }
}) {
    list.Sort(descending);
}
```

A generic listener has to be written with the anonymous subclass syntax, or as a named subclass, which fixes the type arguments. An exception thrown in Java reaches the .NET caller. `close` releases the .NET proxy held by the library: do not call it while you still need the listener, for example the comparer of a dictionary.

The listeners generated in the published libraries are `IComparer<T>`, `IEqualityComparer<T>` and `IDisposable`.

When you reflect your own libraries, list the CLR names of the interfaces in the `InterfaceListeners` property of the job. A name which cannot be honoured stops the generation. In this version an interface cannot have inherited members, properties, events or generic methods, and its members can use only its type arguments, primitive types and strings. `IEnumerable<T>` has a listener written by hand, described below.

## Enumerables

### Iterating a generic enumerable

`IEnumerable_1<T>` is an `IEnumerable`, so iterating it directly gives `NetObject` elements. Use `asIterable()` to get elements of type `T`:

```java
IEnumerable_1<system.Int32> numbers = new IEnumerable_1Implementation<system.Int32>(list.getJCOInstance());

for (NetObject item : numbers) { }                    // untyped
for (system.Int32 item : numbers.asIterable()) {      // typed
    int value = item.getValue();
}
```

- The elements are not copied: they are read from .NET while the loop runs.
- Each loop asks .NET for a new enumerator, so the source is enumerated again. A LINQ query, for example, is executed again.
- Changing a collection while you iterate it with `asIterable()` fails, as it does in .NET. The untyped loop uses the iterator of JCOBridge, which may end without an exception.
- The .NET enumerator is disposed when a loop reaches the end, not when you leave it earlier.
- A generic class such as `List_1<T>` does not declare `IEnumerable_1<T>`: wrap its .NET object, as above.
- A LINQ method returns a raw `IEnumerable_1`: assign it to an `IEnumerable_1<T>` variable to have typed elements.

> [!NOTE]
> In **Clojure** `doseq` and `seq` may read up to 32 elements ahead of the one in use. When the loop has to follow the .NET enumerator step by step, for example because it changes the collection, use the iterator:
>
> ```clojure
> (let [iterator (.iterator (.asIterable numbers))]
>   (while (.hasNext iterator)
>     (.next iterator)))
> ```

### Passing a Java collection to .NET

`IEnumerable_1Listener<T>` makes a `java.lang.Iterable<T>` an `IEnumerable<T>`. Create it with the anonymous subclass syntax, which tells the type of the elements:

```java
list.AddRange(new IEnumerable_1Listener<system.Int32>(javaList) {});
```

The elements are read while .NET enumerates, and each enumeration asks the Java collection for a new iterator. An exception thrown in Java reaches the .NET caller.

## Asynchronous methods

The `...Async` methods return `Task` or `Task_1<T>`. `NetTasks` sees them as `java.util.concurrent.CompletableFuture`:

```java
Task_1<system.Int32> task = Task.FromResult(system.Int32.valueOf(5));
CompletableFuture<system.Int32> future = NetTasks.toFuture(task);
future.thenAccept(value -> System.out.println(value.getValue()));
```

- A task without a result gives a `CompletableFuture<Void>`.
- A failed task completes the future with a `NetTaskException`, whose message is the description of the .NET exception. A cancelled task cancels the future.
- Cancelling the future does not stop the task. Pass the `CancellationTokenSource` of the task, `NetTasks.toFuture(task, source)`, to cancel it too.
- The future is completed by a thread of the .NET thread pool: actions attached without an executor, such as `thenAccept`, may run there. Use `thenAcceptAsync` to move them.
- A `ValueTask` is converted with its `AsTask` method first.

The other way round, `toTask` gives .NET a task which completes as a Java future does:

```java
Task_1<system.Int32> task = NetTasks.toTask(future, system.Int32.class);
Task plain = NetTasks.toTask(anyFuture);
```

An exception of the future fails the task with a `JavaImplementationException`, and a cancelled future cancels the task.

## Reflecting assemblies with the JCOReflector tool

The published artifacts are produced by the reflection tool, and the same tool can reflect other assemblies or other framework versions.

### Getting the tool

In the root folder of the repository execute:

> dotnet build JCOReflector\JCOReflector.sln

or

> dotnet build JCOReflector\JCOReflectorCLI.sln

Within the folder bin you will find three subfolders:

- **net462** (available only on Windows platform)
- **net10.0** (available on .NET 10 supported platforms)
- **net11.0** (available on .NET 11 supported platforms)

in each subfolder will be available two executables:

- **JCOReflectorCLI** the CLI tool;
- **JCOReflectorGUI** the GUI tool, below some screenshot:

![JCOReflector](../images/jcoreflector.png "JCOReflector screenshot")
![JCOReflector](../images/jcoreflector2.png "JCOReflector screenshot")

The CLI is also available as a .NET tool:

> dotnet tool install --global MASES.JCOReflectorCLI

### Job files

The work of the tool is described by XML job files, one for each stage of the process. The `.github/workflows` folder of the repository contains the ones used by its own pipelines, one per stage and per framework:

| Stage | Root element | Job files | What it does |
|:---|:---|:---|:---|
| Reflect | `ReflectorEventArgs` | `reflect_net462.job`, `reflect_net10_0.job`, `reflect_net11_0.job` | Generates the Java sources from the .NET assemblies |
| Build | `JavaBuilderEventArgs` | `build_linux.job`, `build_win19.job` | Compiles the generated sources with a JDK |
| Create JARs | `JARBuilderEventArgs` | `createjars_<framework>_<os>.job` | Packages the compiled classes into JARs, one for each assembly |
| Create POM | `POMBuilderEventArgs` | `createpom_win19.job` | Generates the Maven POM used to publish the artifacts |

The stages work on the same source folder (`src/jvm`), so the output of one is the input of the next. The `win19` files are the Windows variants, with backslash paths and the location of the JDK on the CI runner; the `linux` ones use forward slashes and a relative `jdk` folder. When running a job on your machine, adapt these paths to your environment.

#### Reflect

The reflect job lists the assemblies to start from and the generator options. This is the one for .NET 10 (the .NET 11 one differs only in the assembly version):

```xml
<?xml version="1.0" encoding="utf-8"?>
<ReflectorEventArgs xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
  <LogLevel>Error</LogLevel>
  <AssemblyNames>
    <string>PresentationFramework, Version=10.0.0.0</string>
  </AssemblyNames>
  <SourceFolder>src/jvm</SourceFolder>
  <SplitFolderByAssembly>true</SplitFolderByAssembly>
  <ForceRebuild>true</ForceRebuild>
  <UseParallelBuild>true</UseParallelBuild>
  <CreateExceptionThrownClause>true</CreateExceptionThrownClause>
  <ExceptionThrownClauseDepth>10</ExceptionThrownClauseDepth>
  <EnableAbstract>true</EnableAbstract>
  <EnableArray>true</EnableArray>
  <EnableDuplicateMethodNativeArrayWithJCRefOut>true</EnableDuplicateMethodNativeArrayWithJCRefOut>
  <EnableInheritance>true</EnableInheritance>
  <EnableInterfaceInheritance>true</EnableInterfaceInheritance>
  <EnableRefOutParameters>true</EnableRefOutParameters>
  <EnableGenerics>true</EnableGenerics>
  <DryRun>false</DryRun>
</ReflectorEventArgs>
```

- **`AssemblyNames`** is the list of assemblies to reflect. The .NET Framework job uses full assembly names, including culture and public key token, for six assemblies. The published `net462` artifact contains many more assemblies than the ones named in the job, so the assemblies referenced by the listed ones are reflected too.
- **`SourceFolder`** is the folder where the Java sources are written, and **`SplitFolderByAssembly`** puts the sources of each assembly in its own folder.
- The **`Enable*`** options switch the corresponding features of the generator on (see "Implemented in the reflector" in the README). `EnableGenerics` activates the [experimental generics support](generics.md).
- **`CreateExceptionThrownClause`** and **`ExceptionThrownClauseDepth`** control the `throws` declarations added to the generated methods.

#### Build

The build job compiles the generated sources:

```xml
<?xml version="1.0" encoding="utf-8"?>
<JavaBuilderEventArgs xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
  <LogLevel>Info</LogLevel>
  <SourceFolder>src/jvm</SourceFolder>
  <SplitFolderByAssembly>true</SplitFolderByAssembly>
  <JDKFolder>jdk</JDKFolder>
  <JDKTarget>Version8</JDKTarget>
  <JDKToolExtraOptions></JDKToolExtraOptions>
</JavaBuilderEventArgs>
```

`JDKFolder` is the JDK to use and must be changed to point to the JDK installed on your machine; it can also be supplied with the `-JDKFolder` switch of the CLI, as the project pipelines do. `JDKTarget` is the Java version targeted by the compilation: all the project jobs use `Version8`, matching the Java 8 baseline of the artifacts. `JDKToolExtraOptions` can carry extra options for the JDK tools.

#### Create JARs

The JAR job packages the compiled classes, and there is one for each framework and operating system (`createjars_net462_win19.job` is the only .NET Framework one, because that framework is available only on Windows):

```xml
<?xml version="1.0" encoding="utf-8"?>
<JARBuilderEventArgs xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
  <CancellationToken />
  <LogLevel>Error</LogLevel>
  <SourceFolder>src/jvm</SourceFolder>
  <SplitFolderByAssembly>true</SplitFolderByAssembly>
  <JDKFolder>jdk</JDKFolder>
  <JDKTarget>Version8</JDKTarget>
  <JDKToolExtraOptions></JDKToolExtraOptions>
  <JarDestinationFolder>bin/net10.0</JarDestinationFolder>
  <WithJARSource>false</WithJARSource>
  <EmbeddingJCOBridge>true</EmbeddingJCOBridge>
</JARBuilderEventArgs>
```

The jobs of the different frameworks differ only in the platform paths and in `JarDestinationFolder`, which is `bin/net462`, `bin/net10.0` or `bin/net11.0`. `EmbeddingJCOBridge` embeds the JCOBridge runtime in the JARs, which is why the published artifacts do not need a separate JCOBridge dependency. `WithJARSource` controls whether the sources are included in the JARs.

#### Create POM

The POM job is the one used by the `maven.yaml` and `release.yaml` pipelines to publish the artifacts on Maven Central:

```xml
<?xml version="1.0" encoding="utf-8"?>
<POMBuilderEventArgs xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
  <CancellationToken />
  <LogLevel>Error</LogLevel>
  <SourceFolder>src\jvm</SourceFolder>
  <SplitFolderByAssembly>true</SplitFolderByAssembly>
  <JDKTarget>Version8</JDKTarget>
</POMBuilderEventArgs>
```

The POM it generates is the one published with each artifact on Maven Central. It adds the source folder of every reflected assembly to the build, takes the JCOBridge runtime files from the `bin/<framework>` folder, attaches sources and Javadoc, signs the artifacts with GPG and publishes them with the Central Publishing plugin.

### Running the jobs

A job is run with the CLI tool: the `-JobType` switch selects the stage, `-JobFile` the job file, and `-JDKFolder` the JDK to use. This is how the project pipelines run the build, JAR and POM stages on Windows, here for .NET 10:

```
bin\net10.0\MASES.JCOReflectorCLI -JobType Build -JobFile .github\workflows\build_win19.job -JDKFolder <path to a JDK>
bin\net10.0\MASES.JCOReflectorCLI -JobType CreateJars -JobFile .github\workflows\createjars_net10_0_win19.job -JDKFolder <path to a JDK>
bin\net10.0\MASES.JCOReflectorCLI -JobType CreatePOM -JobFile .github\workflows\createpom_win19.job
```

On .NET 10 or later the tool can also be started through the `dotnet` host:

```
dotnet bin\net10.0\MASES.JCOReflectorCLI.dll -JobType Build -JobFile .github\workflows\build_win19.job -JDKFolder <path to a JDK>
```

On Linux the build and JAR stages have their own `linux` job files, while the POM stage has only the `win19` one.
