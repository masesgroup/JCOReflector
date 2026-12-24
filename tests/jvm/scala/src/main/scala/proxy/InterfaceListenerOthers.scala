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

package proxy

import org.mases.jcobridge.netreflection._
import system.{Console, Environment, IDisposableImplementation, IDisposableListener, Int32}
import system.collections.generic.{Dictionary_2, IEqualityComparer_1Listener}

/** The generated listeners of IEqualityComparer<T> and IDisposable (issue #496). */
object InterfaceListenerOthers {

  @throws[Throwable]
  def main(args: Array[String]): Unit = {
    JCOReflector.init(args)
    try {
      testEqualityComparer()
      testDisposable()
      Console.WriteLine("Exiting with success")
      Environment.Exit(0)
    } catch {
      case tre: Throwable =>
        tre.printStackTrace()
        System.exit(-1)
    }
  }

  // .NET keeps the comparer and uses it after a Java garbage collection
  private def testEqualityComparer(): Unit = {
    val map = newIgnoreCaseDictionary()
    map.Add(NetString.valueOf("abc"), Int32.valueOf(1))
    System.gc()
    Thread.sleep(500)
    System.gc()
    check(map.ContainsKey(NetString.valueOf("ABC")), "The Java comparer was not used")
  }

  // only .NET refers to the listener once this method returns
  private def newIgnoreCaseDictionary(): Dictionary_2[NetString, Int32] = {
    val ignoreCase = new IEqualityComparer_1Listener[NetString]() {
      override def EqualsGeneric(x: NetString, y: NetString): Boolean = x.getValue.equalsIgnoreCase(y.getValue)

      override def GetHashCode(value: NetString): Int = value.getValue.toLowerCase(java.util.Locale.ROOT).hashCode
    }
    new Dictionary_2[NetString, Int32](ignoreCase) {}
  }

  private def testDisposable(): Unit = {
    var calls = 0
    val listener = new IDisposableListener() {
      override def Dispose(): Unit = calls += 1
    }
    // the call goes through .NET
    try new IDisposableImplementation(listener.getJCOInstance).Dispose()
    finally listener.close()
    check(calls == 1, s"Expected 1 call of Dispose, got $calls")
  }

  private def check(condition: Boolean, message: String): Unit =
    if (!condition) throw new AssertionError(message)
}
