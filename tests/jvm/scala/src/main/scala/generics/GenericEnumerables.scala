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

package generics

import org.mases.jcobridge.netreflection.{JCOReflector, NetString}
import system.{Console, Environment, Int32}
import system.collections.generic.{IEnumerable_1, IEnumerable_1Implementation, IEnumerable_1Listener, List_1}
import system.linq.Enumerable
import scala.jdk.CollectionConverters._

/** Typed iteration of .NET enumerables, and Java collections seen by .NET as enumerables. */
object GenericEnumerables {

  @throws[Throwable]
  def main(args: Array[String]): Unit = {
    JCOReflector.init(args)
    try {
      testTypedIteration()
      testJavaSource()
      testJavaFailure()
      testEnumerationFailure()
      Console.WriteLine("Exiting with success")
      Environment.Exit(0)
    } catch {
      case tre: Throwable =>
        tre.printStackTrace()
        System.exit(-1)
    }
  }

  private def testTypedIteration(): Unit = {
    val list = new List_1[Int32]() {}
    for (i <- 1 to 3) list.Add(Int32.valueOf(i))
    val numbers: IEnumerable_1[Int32] = new IEnumerable_1Implementation[Int32](list.getJCOInstance)

    var sum = 0
    for (item <- numbers.asIterable().asScala) sum += item.getValue
    check(sum == 6, "Typed iteration: " + sum)

    // the result of a LINQ query
    val all = Enumerable.Concat[Int32](numbers, numbers).asInstanceOf[IEnumerable_1[Int32]]
    var count = 0
    for (_ <- all.asIterable().asScala) count += 1
    check(count == 6, "LINQ result: " + count)

    var raw = 0
    val items = all.iterator()
    while (items.hasNext) {
      items.next()
      raw += 1
    }
    check(raw == 6, "Untyped LINQ result: " + raw)
  }

  private def testJavaSource(): Unit = {
    val source = new IEnumerable_1Listener[Int32](java.util.Arrays.asList(Int32.valueOf(1), Int32.valueOf(2))) {}

    val list = new List_1[Int32]() {}
    list.AddRange(source)
    list.AddRange(source) // enumerated again
    check(list.getCount == 4, "AddRange: " + list.getCount)
    check(list.ToArray()(3).getValue == 2, "Wrong element")

    val names = new List_1[NetString]() {}
    names.AddRange(new IEnumerable_1Listener[NetString](java.util.Collections.singletonList(NetString.valueOf("abc"))) {})
    check(names.ToArray()(0).getValue == "abc", "String element")
  }

  // a failure of the .NET enumerator must not look like the end of the elements
  private def testEnumerationFailure(): Unit = {
    val list = new List_1[Int32]() {}
    list.Add(Int32.valueOf(1))
    list.Add(Int32.valueOf(2))
    val numbers: IEnumerable_1[Int32] = new IEnumerable_1Implementation[Int32](list.getJCOInstance)

    var failed = false
    try {
      for (item <- numbers.asIterable().asScala) list.Add(item)
    } catch {
      case _: RuntimeException => failed = true
    }
    check(failed, "Typed loop: the change of the list was not reported")

    failed = false
    try {
      val items = numbers.iterator()
      while (items.hasNext) {
        items.next()
        list.Add(Int32.valueOf(3))
      }
    } catch {
      case _: RuntimeException => failed = true
    }
    check(failed, "Untyped loop: the change of the list was not reported")
  }

  private def testJavaFailure(): Unit = {
    val failing = new java.lang.Iterable[Int32] {
      override def iterator(): java.util.Iterator[Int32] = throw new IllegalStateException("thrown by the Java source")
    }
    try {
      new List_1[Int32]() {}.AddRange(new IEnumerable_1Listener[Int32](failing) {})
    } catch {
      case expected: Throwable =>
        val description = new java.io.StringWriter()
        expected.printStackTrace(new java.io.PrintWriter(description))
        if (!description.toString.contains("thrown by the Java source")) throw expected
        println("Expected exception received from .NET")
        return
    }
    throw new AssertionError("The Java exception was swallowed")
  }

  private def check(condition: Boolean, message: String): Unit =
    if (!condition) throw new AssertionError(message)
}
