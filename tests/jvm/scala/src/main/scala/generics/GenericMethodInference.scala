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
import system.{Console, Environment, Func_2, Int32, UInt32}
import system.collections.generic.{IEnumerable_1Implementation, List_1}
import system.linq.Enumerable

/** Static generic methods whose type arguments .NET has to infer (issue #509). */
object GenericMethodInference {

  @throws[Throwable]
  def main(args: Array[String]): Unit = {
    JCOReflector.init(args)
    try {
      testWhereAndSelect()
      Console.WriteLine("Exiting with success")
      Environment.Exit(0)
    } catch {
      case tre: Throwable =>
        tre.printStackTrace()
        System.exit(-1)
    }
  }

  // the type arguments are written because the generated parameters are raw: .NET still infers its own
  private def testWhereAndSelect(): Unit = {
    val list = new List_1[UInt32]() {}
    list.Add(UInt32.Parse("1"))
    list.Add(UInt32.Parse("2"))
    list.Add(UInt32.Parse("3"))
    val source = new IEnumerable_1Implementation[UInt32](list.getJCOInstance)
    val one = UInt32.Parse("1")

    val greaterThanOne = new Func_2[UInt32, system.Boolean]() {
      override def Invoke(value: UInt32): system.Boolean = system.Boolean.valueOf(value.CompareTo(one) > 0)
    }
    val count = Enumerable.Count[UInt32](Enumerable.Where[UInt32](source, greaterThanOne))
    check(count == 2, "Where: expected 2 elements, got " + count)

    val toTen = new Func_2[UInt32, Int32]() {
      override def Invoke(value: UInt32): Int32 = Int32.valueOf(10)
    }
    check(Enumerable.Contains[Int32](Enumerable.Select[UInt32, Int32](source, toTen), Int32.valueOf(10)),
      "Select: the selector was not used")
  }

  private def check(condition: Boolean, message: String): Unit =
    if (!condition) throw new AssertionError(message)
}
