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

import org.mases.jcobridge.JCType
import org.mases.jcobridge.netreflection.{JCOReflector, NetString, NetType}
import system.{Console, Environment, Int32}
import system.collections.generic.{KeyValuePair_2, List_1}

/** system.Object as type argument, holding both .NET objects and Java values. */
object GenericSystemObject {

  @throws[Throwable]
  def main(args: Array[String]): Unit = {
    JCOReflector.init(args)
    try {
      testMixedList()
      testValueOfPair()
      Console.WriteLine("Exiting with success")
      Environment.Exit(0)
    } catch {
      case tre: Throwable =>
        tre.printStackTrace()
        System.exit(-1)
    }
  }

  private def testMixedList(): Unit = {
    val list = new List_1[system.Object]() {}
    list.Add(system.Object.valueOf(Int.box(5)))
    list.Add(system.Object.valueOf("abc"))
    list.Add(system.Object.valueOf(Double.box(2.5)))
    list.Add(system.Object.valueOf(Boolean.box(true)))
    list.Add(new system.Object())
    list.Add(null: system.Object)
    check(list.Contains(system.Object.valueOf(Int.box(5))), "Contains a number")
    check(list.Contains(system.Object.valueOf("abc")), "Contains a string")

    val items = list.ToArray()
    check(items.length == 6, "Length: " + items.length)
    check(Int32.cast(items(0)).getValue == 5, "Int32")
    check(NetString.cast(items(1)).getValue == "abc", "String")
    check(system.Double.cast(items(2)).getValue == 2.5, "Double")
    check(system.Boolean.cast(items(3)).getValue, "Boolean")
    check(items(4) != null, "The .NET object")
    check(items(5) == null, "A null element must stay null")

    val itemType = items(0).GetType().getJCOInstance.asInstanceOf[JCType]
    check(NetType.IsAssignableFrom(Int32.classType, itemType), "GetType")
  }

  private def testValueOfPair(): Unit = {
    val pair = new KeyValuePair_2[NetString, system.Object](
      NetString.valueOf("answer"), system.Object.valueOf(Int.box(42))) {}
    check(pair.getValue.getValue == Int.box(42), "Value of the pair")
  }

  private def check(condition: scala.Boolean, message: String): Unit =
    if (!condition) throw new AssertionError(message)
}
