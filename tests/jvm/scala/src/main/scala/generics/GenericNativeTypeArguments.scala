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

import org.mases.jcobridge.netreflection._
import system.{Console, Environment, Int32}
import system.collections.generic._

object GenericNativeTypeArguments {
  @throws[Throwable]
  def main(args: Array[String]): Unit = {
    JCOReflector.init(args)
    try {
      testInt32List()
      testStringList()
      testDictionary()
      testReadBack()
      testSecondInstance()
      Console.WriteLine("Exiting with success")
      Environment.Exit(0)
    } catch {
      case tre: Throwable =>
        tre.printStackTrace()
        System.exit(-1)
    }
  }

  def testInt32List(): Unit = {
    val list = new List_1[Int32]() {}
    list.Add(Int32.valueOf(5))
    list.Add(Int32.valueOf(7))
    check(list.getCount == 2, "Expected 2 elements")
    check(list.Contains(Int32.valueOf(7)), "Contains")
    check(list.IndexOf(Int32.valueOf(7)) == 1, "IndexOf")
  }

  def testStringList(): Unit = {
    val list = new List_1[NetString]() {}
    list.Add(NetString.valueOf("abc"))
    check(list.Contains(NetString.valueOf("abc")), "Contains")
  }

  def testDictionary(): Unit = {
    val map = new Dictionary_2[NetString, Int32]() {}
    map.Add(NetString.valueOf("one"), Int32.valueOf(1))
    check(map.ContainsKey(NetString.valueOf("one")), "ContainsKey")
    check(map.ContainsValue(Int32.valueOf(1)), "ContainsValue")
  }

  // the two lists come from the same anonymous class
  def testSecondInstance(): Unit = {
    for (i <- 0 to 1) {
      val numbers = new List_1[Int32]() {}
      numbers.Add(Int32.valueOf(i))
      check(numbers.ToArray()(0).getValue == i, "Read back from instance " + i)
    }
  }

  def testReadBack(): Unit = {
    val numbers = new List_1[Int32]() {}
    numbers.Add(Int32.valueOf(42))
    check(numbers.ToArray()(0).getValue == 42, "Int32 read back")

    val names = new List_1[NetString]() {}
    names.Add(NetString.valueOf("abc"))
    check(names.ToArray()(0).getValue == "abc", "String read back")
  }

  private def check(condition: scala.Boolean, message: String): Unit =
    if (!condition) throw new AssertionError(message)
}
