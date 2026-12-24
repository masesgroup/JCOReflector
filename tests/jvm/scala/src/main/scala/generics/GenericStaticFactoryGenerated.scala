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
import system.{Comparison_1, Console, Environment, Int32}
import system.collections.generic.{Comparer_1, IComparer_1Implementation, List_1}

/** Uses the generated factories `Comparer<T>.Create(Comparison<T>)` (issue #496). */
object GenericStaticFactoryGenerated {

  @throws[Throwable]
  def main(args: Array[String]): Unit = {
    JCOReflector.init(args)
    try {
      testComparerCreate()
      Console.WriteLine("Exiting with success")
      Environment.Exit(0)
    } catch {
      case tre: Throwable =>
        tre.printStackTrace()
        System.exit(-1)
    }
  }

  private def testComparerCreate(): Unit = {
    val descending = new Comparison_1[Int32]() {
      override def Invoke(x: Int32, y: Int32): Int = java.lang.Integer.compare(y.getValue, x.getValue)
    }
    val comparer = Comparer_1.Create(classOf[Int32], descending)
    check(comparer.Compare(Int32.valueOf(1), Int32.valueOf(2)) > 0, "Compare did not use the Java comparison")

    // the type argument is inferred from the anonymous subclass of Comparison_1
    val inferred = Comparer_1.Create(descending)
    check(inferred.Compare(Int32.valueOf(1), Int32.valueOf(2)) > 0, "The inferred Create did not use the Java comparison")

    val list = new List_1[Int32]() {}
    list.Add(Int32.valueOf(1))
    list.Add(Int32.valueOf(2))
    // Comparer_1 does not declare IComparer_1 yet, so the handle is wrapped
    list.Sort(new IComparer_1Implementation[Int32](comparer.getJCOInstance))
    check(list.ToArray()(0).getValue == 2, "Sort ignored the comparer")
  }

  private def check(condition: Boolean, message: String): Unit =
    if (!condition) throw new AssertionError(message)
}
