# JCOReflector (a .NET Java™ wrapper)

[![Java 8+](https://img.shields.io/badge/Java-8%2B-blue)](https://www.oracle.com/java/)
[![.NET 10+](https://img.shields.io/badge/.NET-10%2B-purple)](https://dotnet.microsoft.com/)

JCOReflector is a comprehensive suite of libraries and tools to use Java™/JVM™ APIs (Java, Scala, Kotlin, Clojure, ...) and .NET side-by-side.

## Libraries and Tools

### 🟢 Current Public Supported Maven Artifacts

| Target | Commercial users | Downloads | Maven Central | Javadoc |
|:--|:--:|:--:|:--:|:--:|
| **.NET Framework 4.6.2+** | ![.NET Framework 4.6.2+ commercial users](https://api.scarf.sh/v2/packages/Masesgroup/a8e43716-e06c-4a1c-ba5e-d2c5695d5e33/commercial-users-badge) | ![.NET Framework 4.6.2+ downloads](https://api.scarf.sh/v2/packages/Masesgroup/a8e43716-e06c-4a1c-ba5e-d2c5695d5e33/downloads-badge) | [![Maven Central](https://img.shields.io/maven-central/v/com.masesgroup/jcoreflector_net462.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/com.masesgroup/jcoreflector_net462) | [![.NET Framework 4.6.2+ Javadoc](https://img.shields.io/badge/Javadoc-view-blue?logo=openjdk&logoColor=white)](https://jcoreflector.masesgroup.com/net462/index.html) |
| **.NET 10** | ![.NET 10 commercial users](https://api.scarf.sh/v2/packages/Masesgroup/48418723-04ae-4b40-8cb4-573993e3e626/commercial-users-badge) | ![.NET 10 downloads](https://api.scarf.sh/v2/packages/Masesgroup/48418723-04ae-4b40-8cb4-573993e3e626/downloads-badge) | [![Maven Central](https://img.shields.io/maven-central/v/com.masesgroup/jcoreflector_net10.0.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/com.masesgroup/jcoreflector_net10.0) | [![.NET 10 Javadoc](https://img.shields.io/badge/Javadoc-view-blue?logo=openjdk&logoColor=white)](https://jcoreflector.masesgroup.com/net10.0/index.html) |
| **.NET 11** | ![.NET 11 commercial users](https://api.scarf.sh/v2/packages/Masesgroup/1ea9d698-586a-4b2a-9c5c-c6ca9035d155/commercial-users-badge) | ![.NET 11 downloads](https://api.scarf.sh/v2/packages/Masesgroup/1ea9d698-586a-4b2a-9c5c-c6ca9035d155/downloads-badge) | [![Maven Central](https://img.shields.io/maven-central/v/com.masesgroup/jcoreflector_net11.0.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/com.masesgroup/jcoreflector_net11.0) | [![.NET 11 Javadoc](https://img.shields.io/badge/Javadoc-view-blue?logo=openjdk&logoColor=white)](https://jcoreflector.masesgroup.com/net11.0/index.html) |

> [!NOTE]
> The snapshots of the artifacts are active: the latest changes can be used before the next release by selecting the `SNAPSHOT` version of the artifact. See [Using JCOReflector](src/documentation/articles/usage.md#using-the-latest-changes-snapshots).

### 🟡 Deprecated Maven Artifacts with Extended Support

| Target | Commercial users | Downloads | Maven Central | Javadoc |
|:--|:--:|:--:|:--:|:--:|
| **.NET Framework 4.6.1+** | ![.NET Framework 4.6.1+ commercial users](https://api.scarf.sh/v2/packages/Masesgroup/689d369f-1c29-4274-8936-63dc347a7410/commercial-users-badge) | ![.NET Framework 4.6.1+ downloads](https://api.scarf.sh/v2/packages/Masesgroup/689d369f-1c29-4274-8936-63dc347a7410/downloads-badge) | [![Maven Central](https://img.shields.io/maven-central/v/com.masesgroup/jcoreflector_net461.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/com.masesgroup/jcoreflector_net461) | [![.NET Framework 4.6.1+ Javadoc](https://img.shields.io/badge/Javadoc-view-blue?logo=openjdk&logoColor=white)](https://jcoreflector.masesgroup.com/net461/index.html) |
| **.NET 5** | ![.NET 5 commercial users](https://api.scarf.sh/v2/packages/Masesgroup/8e9dfb6b-67f6-4340-981e-341af2fba2c0/commercial-users-badge) | ![.NET 5 downloads](https://api.scarf.sh/v2/packages/Masesgroup/8e9dfb6b-67f6-4340-981e-341af2fba2c0/downloads-badge) | [![Maven Central](https://img.shields.io/maven-central/v/com.masesgroup/jcoreflector_net5.0.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/com.masesgroup/jcoreflector_net5.0) | [![.NET 5 Javadoc](https://img.shields.io/badge/Javadoc-view-blue?logo=openjdk&logoColor=white)](https://jcoreflector.masesgroup.com/net5.0/index.html) |
| **.NET 6** | ![.NET 6 commercial users](https://api.scarf.sh/v2/packages/Masesgroup/8c8cd59a-a84f-4205-ab7f-e74d8840a996/commercial-users-badge) | ![.NET 6 downloads](https://api.scarf.sh/v2/packages/Masesgroup/8c8cd59a-a84f-4205-ab7f-e74d8840a996/downloads-badge) | [![Maven Central](https://img.shields.io/maven-central/v/com.masesgroup/jcoreflector_net6.0.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/com.masesgroup/jcoreflector_net6.0) | [![.NET 6 Javadoc](https://img.shields.io/badge/Javadoc-view-blue?logo=openjdk&logoColor=white)](https://jcoreflector.masesgroup.com/net6.0/index.html) |
| **.NET 7** | ![.NET 7 commercial users](https://api.scarf.sh/v2/packages/Masesgroup/a5cd76d9-da23-4e80-84bb-bb0f526ba18d/commercial-users-badge) | ![.NET 7 downloads](https://api.scarf.sh/v2/packages/Masesgroup/a5cd76d9-da23-4e80-84bb-bb0f526ba18d/downloads-badge) | [![Maven Central](https://img.shields.io/maven-central/v/com.masesgroup/jcoreflector_net7.0.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/com.masesgroup/jcoreflector_net7.0) | [![.NET 7 Javadoc](https://img.shields.io/badge/Javadoc-view-blue?logo=openjdk&logoColor=white)](https://jcoreflector.masesgroup.com/net7.0/index.html) |
| **.NET 8** | ![.NET 8 commercial users](https://api.scarf.sh/v2/packages/Masesgroup/63e64356-68aa-4a33-bef5-56cb451c8d5e/commercial-users-badge) | ![.NET 8 downloads](https://api.scarf.sh/v2/packages/Masesgroup/63e64356-68aa-4a33-bef5-56cb451c8d5e/downloads-badge) | [![Maven Central](https://img.shields.io/maven-central/v/com.masesgroup/jcoreflector_net8.0.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/com.masesgroup/jcoreflector_net8.0) | [![.NET 8 Javadoc](https://img.shields.io/badge/Javadoc-view-blue?logo=openjdk&logoColor=white)](https://jcoreflector.masesgroup.com/net8.0/index.html) |
| **.NET 9** | ![.NET 9 commercial users](https://api.scarf.sh/v2/packages/Masesgroup/ac4af46b-2671-4c12-9c0d-31cf67bcf26a/commercial-users-badge) | ![.NET 9 downloads](https://api.scarf.sh/v2/packages/Masesgroup/ac4af46b-2671-4c12-9c0d-31cf67bcf26a/downloads-badge) | [![Maven Central](https://img.shields.io/maven-central/v/com.masesgroup/jcoreflector_net9.0.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/com.masesgroup/jcoreflector_net9.0) | [![.NET 9 Javadoc](https://img.shields.io/badge/Javadoc-view-blue?logo=openjdk&logoColor=white)](https://jcoreflector.masesgroup.com/net9.0/index.html) |

> [!NOTE]
> This project follows the target framework support of **JCOBridge**, which in turn follows the Microsoft .NET support lifecycle. Public releases do not take on the maintenance of runtimes that Microsoft no longer supports: when Microsoft ends support for a .NET version, that target is moved to the deprecated artifacts starting with the next JCOBridge release.
>
> Need a build for a legacy or out-of-support target, or expert help with .NET and JVM™ integration? See [Professional Support Options](src/documentation/articles/support.md).

### Reflection engine

|JCOReflectorEngine | JCOReflectorCLI |
|:---:	|:---:	|
|[![latest version](https://img.shields.io/nuget/v/MASES.JCOReflectorEngine)](https://www.nuget.org/packages/MASES.JCOReflectorEngine) [![downloads](https://img.shields.io/nuget/dt/MASES.JCOReflectorEngine)](https://www.nuget.org/packages/MASES.JCOReflectorEngine)|[![latest version](https://img.shields.io/nuget/v/MASES.JCOReflectorCLI)](https://www.nuget.org/packages/MASES.JCOReflectorCLI) [![downloads](https://img.shields.io/nuget/dt/MASES.JCOReflectorCLI)](https://www.nuget.org/packages/MASES.JCOReflectorCLI)|

### Pipelines

[![CI_REFLECT_TEST_COMMIT](https://github.com/masesgroup/JCOReflector/actions/workflows/reflect_test_commit.yaml/badge.svg)](https://github.com/masesgroup/JCOReflector/actions/workflows/reflect_test_commit.yaml)  [![CI_DOCS](https://github.com/masesgroup/JCOReflector/actions/workflows/docs.yaml/badge.svg)](https://github.com/masesgroup/JCOReflector/actions/workflows/docs.yaml)  [![CI_MAVEN](https://github.com/masesgroup/JCOReflector/actions/workflows/maven.yaml/badge.svg)](https://github.com/masesgroup/JCOReflector/actions/workflows/maven.yaml)  ![CI_RELEASE](https://github.com/masesgroup/JCOReflector/workflows/CI_RELEASE/badge.svg)

### Project disclaimer

JCOReflector is a comprehensive suite of libraries and tools to use Java™/JVM™ APIs (Java, Scala, Kotlin, Clojure, ...) and .NET side-by-side, maintained by MASES Group and open to community contributions.
Its primary scope is to support other MASES Group projects — both open-source and commercial — though it is freely available for any use. Dedicated community and commercial subscription plans are available.
The repository and releases may contain bugs. The release cycle depends on critical issues discovered and/or enhancement requests from this or other dependent projects.

Looking for expertise in applications mixing .NET and JVM™-enabled languages? MASES Group can help you design, build, deploy, and manage applications that run .NET and Java™/JVM™ side-by-side. [Find out more.](src/documentation/articles/support.md)

---

## Summary

- [The project](#the-project): what JCOReflector is and how it relies on the JCOBridge engine.
- [Why JCOReflector?](#why-jcoreflector): calling .NET libraries from any Java version, Java 8 included.
- [History of the project](#history-of-the-project): how the project started and evolved.
- [Simple example](#simple-example): a basic example in Java, Scala and Kotlin.
- [Current state](#current-state): what the reflector implements and its limitations, including the [generics support](#generics-support) with a worked example, and how [Java is called back from .NET](#interfaces-linq-and-enumerables).
- [Java 8 Integration Use Cases](#java-8-integration-use-cases): machine learning, Azure and PDF processing from legacy Java.
- [How to use the generator tool](#how-to-use-the-generator-tool-jcoreflector): building the reflection tool.
- [Reflected Assemblies](#reflected-assemblies): the reflected classes and their coverage statistics.
- [Runtime engine](#runtime-engine): JCOBridge features, supported Java and .NET versions and resources.

Articles:

- [Using JCOReflector](src/documentation/articles/usage.md): the artifacts published on Maven Central, how the runtime is initialized, native types, .NET interfaces implemented in Java, enumerables, and how to run the reflection tool with job files.
- [Generics support](src/documentation/articles/generics.md): how .NET generics are reflected, what is intentionally skipped, the known gaps, and how to use them from Java and Clojure.


## The project

JCOReflectorEngine produces a set of **.NET wrapper for Java™** as JARs that are available for download. It's simple to use: you only need to reference JCOReflector.jar in the class-path and use the .NET API within your Java™ projects like exposed in the example section. 

The core of the project is the innovative JCOReflector, a reflection engine which automatically writes Java™ classes using .NET class reflection.
JCOReflector can be used to reflects any .NET assembly (even assembly outside the Microsoft ones) into JARs.
The generated wrapper classes are based on the powerful [JCOBridge](https://www.jcobridge.com) engine and extends its use to simplify the use of .NET from Java™(JVM™).
It was created internally from us to support our customers, now we made it available for everyone.

This project adheres to the Contributor [Covenant code of conduct](CODE_OF_CONDUCT.md). By participating, you are expected to uphold this code. Please report unacceptable behavior to coc_reporting@masesgroup.com.

## Why JCOReflector?

**Access .NET from Any Java Version (8 through 25)**

JCOReflector enables Java applications—including **legacy Java 8 systems**—to call .NET libraries and frameworks directly:
```java
// Java 8 application calling .NET
import system.Console;
import microsoft.ml.*;

public class LegacyApp {
    public static void main(String[] args) {
        // Call .NET ML.NET from Java 8!
        var mlContext = new MLContext();
        var prediction = model.predict(data);
        
        Console.WriteLine("Prediction: " + prediction);
    }
}
```

**Key Benefits:**
- ✅ **Java 8+ Compatible** - Works with Java 8 through Java 25
- ✅ **No .NET Code Changes** - Generated wrappers for any .NET assembly
- ✅ **Legacy Modernization** - Add ML.NET, Azure SDKs to Java 8 apps
- ✅ **Gradual Migration** - Keep Java 8, modernize capabilities

> **Use Case:** Call modern .NET libraries (ML.NET, Azure SDK, etc.) from existing Java 8 applications without upgrading Java runtime.

## History of the project

This project started in 2019 with the aims to create a set of Java™ (JVM™) classes which mimic .NET (Framework/6/8) conterparts, in May 2020 the first commit in GitHub.
Using this project it is possible to use .NET API in Java™ and all JVM™ enabled languages (Scala, Kotlin, Clojure, and so on).
The final output of JCOReflector are JARs.
At its first stages no JARs was available: only the JCOBridge engine, the graphical UI that helps to manages reflection and the operations needed to finally build JARs was relased.
Starting from recent relases automated continous integration and verification process are in places, so the produced JARs are directly available for download and is no more needed to manually rebuils JARs before use it. 
Anyway still possible to use JCOReflector to reflects any .NET assembly (even assembly outside the Microsoft ones) into JARs, and because JCOReflector uses templates it is not necessary to manually manages the output, special needs can be addressed dirctly inside the templates.

## Simple example

```java

package mscorlib;

import system.*;
import system.io.*;

public class HelloNET {
    public static void main(String[] args) {
        try {
            String filename = "test.txt";
            String result = "";
            if (File.Exists(filename)) {
                result = File.ReadAllText(filename);
				Console.WriteLine(result);
                result = result + "Java Execution ";
                File.WriteAllText(filename, result);
            }
            Console.WriteLine(result);
            Console.WriteLine("Exiting");
        } catch (FileNotFoundException fnfe) {
            fnfe.printStackTrace();
        } catch (Throwable tre) {
            tre.printStackTrace();
        }
        return;
    }
}

```

This is the result:

```
prompt> This is a text file for read/write operation
prompt> This is a text file for read/write operation Java Execution
prompt> Exiting
```

To run it runs a command like the following one:

> java -cp JCOReflector.jar;. HelloNET

The full example code, and other ones, are in the project test folder.

A basic Scala examples is the following one:

```scala
package mscorlib

import system.Console
import system.Environment

object HelloIterator {
  def main(args: scala.Array[String]): Unit = {
    try {
      Environment.GetLogicalDrives.foreach(Console.WriteLine(_))
      Environment.Exit(0)
    } catch {
      case tre: Throwable =>
        tre.printStackTrace()
    }
  }
}
```

the same example written in Kotlin is the following one:

```kotlin
package mscorlib

import system.Console
import system.Environment

object HelloIterator {
    @JvmStatic
    fun main(args: Array<String>) {
        try {
            for (drive in Environment.GetLogicalDrives()) {
                Console.WriteLine(drive)
            }
            Environment.Exit(0)
        } catch (tre: Throwable) {
            tre.printStackTrace()
        }
    }
}
```

### Whats in .NET for Java™?

From the point of view of .NET it is very simple to use Java™ classes and it is not necessary to have some kind of reflection classes:
  1. [JCOBridge](https://www.jcobridge.com) is able to access and execute directly within a JVM™ using C# code, from C# it is possible to execute directly Java™ code with a similar syntax: look at the examples in [JCOBridge-Examples](https://github.com/masesgroup/JCOBridge-Examples).
  2. The project [JNet](https://github.com/masesgroup/JNet) uses [JCOBridge](https://www.jcobridge.com): a developer has some ready made Java™ classes to be used from .NET.

## Current state

The JCOBridge is a mature platform for .NET assembly reflection, the .NET wrapper JARs are available and cover most of the .NET framework functionality.  
The reflector executables, available for both Framework and CoreCLR, is limited in the following features:

### Implemented in the reflector

- Only public Types are available
- Classes and public accessible methods
- Interface
- Enum: enumeration and flags are available
- .NET exception are translated and thrown in code
- Static classes are managed
- Events
- Arrays: partial support
- Inheritance
- Out/Ref parameters
- Native types managed from JCOBridge are directly mapped to native Java™ type, and can be used as type arguments of the generic types through their wrappers
- Some .NET interfaces can be implemented in Java, and .NET enumerables can be iterated with their element type
- .NET tasks can be used as `CompletableFuture`, and Java futures passed to .NET as tasks
- Base types (System.Object, System.Type, System.Enum, System.Exception, System.Collections.ArrayList) are mapped to specific type into a support library (**JCOReflector.jar**)
- Management of thrown declaration as expected in Java™: a generic Throwable is used with all exceptions found in code (used the algorithm in https://stackoverflow.com/questions/986180/how-can-i-determine-which-exceptions-can-be-thrown-by-a-given-method and code from https://docs.microsoft.com/en-us/archive/blogs/haibo_luo/)
- Documentation

### Not implemented in reflector:

- Method decoration (Attributes)
- Unsafe methods
- Fields

### Interfaces, LINQ and enumerables

- [Implementing .NET interfaces in Java](src/documentation/articles/usage.md#implementing-net-interfaces-in-java): pass a Java comparer, equality comparer or disposable where .NET expects the interface.
- [Enumerables](src/documentation/articles/usage.md#enumerables): iterate a .NET enumerable with typed elements, and pass a Java collection as `IEnumerable<T>`.
- [Asynchronous methods](src/documentation/articles/usage.md#asynchronous-methods): use .NET tasks as `CompletableFuture`, and the other way round.
- [Static generic methods](src/documentation/articles/generics.md#static-generic-methods): call methods such as `Enumerable.Where`, `Select` or `OfType`.

### Generics support

.NET generic types and members (classes, interfaces, delegates) can optionally be reflected into parameterized Java generics, instead of being discarded as before. The feature is opt-in and has known limitations driven by real differences between .NET's reified generics and Java's type erasure (some .NET generic APIs — `ref struct`s, "generic math" interfaces, some members with method-level type parameters — have no representable Java equivalent and are intentionally skipped). See [Generics support](src/documentation/articles/generics.md) for the full picture.

A generic class is created with the anonymous subclass syntax, note the trailing `{}`: this is how the type arguments are recovered at runtime despite Java type erasure. The following example does two things with generics: it creates a `List<T>` and it passes a generic delegate, `Comparison<T>`, to `List<T>.Sort`. The full code is in the project test folder (`tests/jvm/java/src/generics/GenericComparisonDelegateSortsAList.java`).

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

The same example written in Scala is the following one:

```scala
val list = new List_1[system.Object]() {}
list.Add(new system.Object())
list.Add(new system.Object())

val calls = new java.util.concurrent.atomic.AtomicInteger()

val comparison = new Comparison_1[system.Object]() {
  override def Invoke(x: system.Object, y: system.Object): Int = {
    calls.incrementAndGet()
    0
  }
}
list.Sort(comparison)

if (calls.get() == 0) throw new AssertionError("Scala comparison never invoked")
```

In Clojure, where the anonymous subclass cannot be declared, a small helper generates it at runtime: see [Using generics from Clojure](src/documentation/articles/generics.md#using-generics-from-clojure).

### Limitations

C# and Java™ are different languages. The reflection process cannot reflects into Java™ some features available on C#: an example are properties where get/set is automatically choosed from C# compiler
Other limitations comes from some differences between the two engines (CLR and JVM™).
In all cases [JCOBridge](https://www.jcobridge.com) superside these limitations, but manual operations shall be made: do not change the reflected classes, override them in your code.

## Java 8 Integration Use Cases

### 1. Machine Learning in Legacy Java
```java
// Java 8 application using ML.NET
import microsoft.ml.*;
import microsoft.ml.data.*;

public class FraudDetection {
    public void detectFraud(Transaction transaction) {
        // ML.NET model trained in .NET
        MLContext mlContext = new MLContext();
        ITransformer model = mlContext.Model.Load("model.zip");
        
        // Predict from Java 8
        var prediction = model.Transform(transaction);
        
        if (prediction.isFraud()) {
            flagTransaction(transaction);
        }
    }
}
```

### 2. Azure Integration from Java 8
```java
// Java 8 app using Azure .NET SDK
import com.azure.storage.blob.*;

public class DocumentProcessor {
    public void uploadToAzure(byte[] document) {
        // Azure Storage .NET SDK from Java 8
        BlobClient blobClient = new BlobClient(connectionString);
        blobClient.upload(document);
    }
}
```

### 3. Modern PDF Processing
```java
// Java 8 using .NET PDF libraries
import itext7.*;

public class ReportGenerator {
    public void generateReport() {
        // Modern .NET PDF libraries from Java 8
        PdfWriter writer = new PdfWriter("report.pdf");
        // ... full .NET API available
    }
}
```

**Migration Path:**
```
Java 8 Legacy App
     ↓ JCOReflector
.NET Modern Libraries (ML.NET, Azure, etc.)
     ↓ Proven Value
Eventually migrate Java when ready
```

## How to use the generator tool (JCOReflector)

In the root folder execute:

> dotnet build JCOReflector\JCOReflector.sln

or

> dotnet build JCOReflector\JCOReflectorCLI.sln

Within the folder bin you will find four subfolders:

- **net462** (available only on Windows platform)
- **net10.0** (available on .NET 10 supported platforms)
- **net11.0** (available on .NET 11 supported platforms)

in each subfolder will be available two executables:

- **JCOReflectorCLI** the CLI tool;
- **JCOReflectorGUI** the GUI tool, below some screenshot:

![JCOReflector](/src/documentation/images/jcoreflector.png?raw=true "JCOReflector screenshot")
![JCOReflector](/src/documentation/images/jcoreflector2.png?raw=true "JCOReflector screenshot")

The reflection can also be driven by job files, one for each stage (reflect, build, JAR creation and POM creation): see [Job files](src/documentation/articles/usage.md#job-files) and [Running the jobs](src/documentation/articles/usage.md#running-the-jobs) in the usage article for the details and the command lines.

## Reflected Assemblies

The folder [src/jvm/src](/src/jvm/src) contains all reflected classes generated for **.NET** **Framework** (_net462_), **10** (_net10.0_) and **11** (_net11.0_). Below the coverage [statistics](#statistics):

### Statistics

|.NET Framework (4.6.2+) | .NET 10 | .NET 11 |
|:---:	|:---:	|:---:	|
|![FrameworkStatistic](https://docs.google.com/spreadsheets/d/e/2PACX-1vTe94B4KWTddOWDnIHGRkHHPq23g_oPzZUfmVU3ls1lEUwNQmG_T4Zi7xCCNkb0RMqkT8LblRNW7aT9/pubchart?oid=935306611&format=image) | ![Net10Statistic](https://docs.google.com/spreadsheets/d/e/2PACX-1vTe94B4KWTddOWDnIHGRkHHPq23g_oPzZUfmVU3ls1lEUwNQmG_T4Zi7xCCNkb0RMqkT8LblRNW7aT9/pubchart?oid=1926760119&format=image)| ![Net11Statistic](https://docs.google.com/spreadsheets/d/e/2PACX-1vTe94B4KWTddOWDnIHGRkHHPq23g_oPzZUfmVU3ls1lEUwNQmG_T4Zi7xCCNkb0RMqkT8LblRNW7aT9/pubchart?oid=54021714&format=image)|

> [!NOTE]
> The snapshots of the artifacts are active: the latest changes can be used before the next release by selecting the `SNAPSHOT` version of the artifact. See [Using JCOReflector](src/documentation/articles/usage.md#using-the-latest-changes-snapshots).

## Runtime engine

JCOReflector uses [JCOBridge](https://www.jcobridge.com), and its [features](https://www.jcobridge.com/features/), to obtain many benefits:
* **Cyber-security**: 
  * [JVM™](https://en.wikipedia.org/wiki/Java_virtual_machine) and [CLR, or CoreCLR,](https://en.wikipedia.org/wiki/Common_Language_Runtime) runs in the same process, but are insulated from each other;
  * JCOBridge does not make any code injection into CLR or JVM™;
  * JCOBridge does not use any other communication mechanism than JNI;
  * JVM™ inherently inherits the cyber-security levels of running .NET (CLR);
* **Direct access the CLR from any JVM™ application**:
  * No need to learn new APIs: we try to expose the same .NET APIs in Java™ style;
  * No extra validation cycle: bug fix, improvements, new features are immediately available;
  * Documentation is shared.

> [!NOTE]
> [JCOBridge 2.6.\*](https://www.jcobridge.com) can be used for free without any obligations. A commercial license must be purchased — or the software uninstalled — if you derive direct or indirect income from its usage.

### Supported Versions

**Java:**
- ✅ Java 8 (JRE 1.8.0_161 or later)
- ✅ Java 11 (LTS)
- ✅ Java 17 (LTS)
- ✅ Java 21 (LTS)
- ✅ Java 25 (LTS)

**Note:** Works with Oracle JDK, OpenJDK, Amazon Corretto, Azul Zulu, and other compatible distributions.

**.NET:**
- .NET Framework 4.6.2+
- .NET 10, 11

**Note for Java 8 Users:**
JCOReflector enables modernization of Java 8 applications by providing access 
to cutting-edge .NET libraries without requiring Java runtime upgrades. Oracle 
Extended Support for Java 8 runs until December 2030.

### JCOBridge resources

Have a look at the following JCOBridge resources:

|JCOBridge | 2.5.* series | 2.6.* series |
|:---:	|:---:	|:---:	|
|JCOReflector | > 1.12.* series | > 1.16.* series |
|Release notes|[Link](https://www.jcobridge.com/release-notes/)| [Link](https://www.jcobridge.com/release-notes/)|
|Community Edition|[Conditions](https://www.jcobridge.com/pricing-25/)|[Conditions](https://www.jcobridge.com/pricing-26/)|
|Commercial Edition|[Information](https://www.jcobridge.com/pricing-25/)|[Information](https://www.jcobridge.com/pricing-26/)|

Latest release: [![JCOBridge nuget](https://img.shields.io/nuget/v/MASES.JCOBridge)](https://www.nuget.org/packages/MASES.JCOBridge)
