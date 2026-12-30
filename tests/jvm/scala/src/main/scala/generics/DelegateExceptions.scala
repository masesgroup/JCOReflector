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

import org.mases.jcobridge.netreflection.JCOReflector
import system.{Comparison_1, Console, Environment, Func_2, Int32}
import system.collections.generic.{IEnumerable_1Implementation, List_1}
import system.linq.Enumerable

/** An exception thrown by a Java delegate must reach the .NET caller. */
object DelegateExceptions {

  @throws[Throwable]
  def main(args: Array[String]): Unit = {
    JCOReflector.init(args)
    try {
      testPredicate()
      testComparison()
      Console.WriteLine("Exiting with success")
      Environment.Exit(0)
    } catch {
      case tre: Throwable =>
        tre.printStackTrace()
        System.exit(-1)
    }
  }

  private def testPredicate(): Unit = {
    val source = new IEnumerable_1Implementation[Int32](numbers().getJCOInstance)
    val failing = new Func_2[Int32, system.Boolean]() {
      override def Invoke(value: Int32): system.Boolean = throw new IllegalStateException("thrown by the predicate")
    }
    try {
      val count = Enumerable.Count[Int32](Enumerable.Where[Int32](source, failing))
      throw new AssertionError("The exception of the predicate was swallowed, Count returned " + count)
    } catch {
      // the mapped .NET exceptions are not java.lang.Exception
      case expected: Throwable => check(expected, "thrown by the predicate")
    }
  }

  private def testComparison(): Unit = {
    val failing = new Comparison_1[Int32]() {
      override def Invoke(x: Int32, y: Int32): Int = throw new IllegalStateException("thrown by the comparison")
    }
    try {
      numbers().Sort(failing)
      throw new AssertionError("The exception of the comparison was swallowed")
    } catch {
      case expected: Throwable => check(expected, "thrown by the comparison")
    }
  }

  private def numbers(): List_1[Int32] = {
    val list = new List_1[Int32]() {}
    list.Add(Int32.valueOf(2))
    list.Add(Int32.valueOf(1))
    list
  }

  // another failure, as the conversion of a null result, is not enough
  private def check(received: Throwable, text: String): Unit = {
    val description = new java.io.StringWriter()
    received.printStackTrace(new java.io.PrintWriter(description))
    if (!description.toString.contains(text)) throw received
    println("Received: " + text)
  }
}
