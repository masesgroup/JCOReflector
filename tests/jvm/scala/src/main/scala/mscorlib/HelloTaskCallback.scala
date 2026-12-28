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

package mscorlib

import java.util.concurrent.{CountDownLatch, TimeUnit}
import java.util.concurrent.atomic.AtomicInteger
import org.mases.jcobridge.netreflection.JCOReflector
import system.{Action_1, Console, Environment}
import system.threading.tasks.Task

/** Probe for the asynchronous support: .NET calls Java from its thread pool. */
object HelloTaskCallback {

  @throws[Throwable]
  def main(args: Array[String]): Unit = {
    JCOReflector.init(args)
    try {
      testContinuations(1)
      testContinuations(50)
      Console.WriteLine("Exiting with success")
      Environment.Exit(0)
    } catch {
      case tre: Throwable =>
        tre.printStackTrace()
        System.exit(-1)
    }
  }

  private def testContinuations(count: Int): Unit = {
    val done = new CountDownLatch(count)
    val succeeded = new AtomicInteger()
    val foreign = new AtomicInteger()
    val caller = Thread.currentThread()
    // the delegates and the tasks must stay alive until the callbacks arrive
    val alive = new java.util.ArrayList[AnyRef]()

    for (_ <- 0 until count) {
      val continuation = new Action_1[Task]() {
        override def Invoke(antecedent: Task): Unit = {
          try {
            // a call back into .NET from the callback
            if (antecedent.getIsCompleted && !antecedent.getIsFaulted && !antecedent.getIsCanceled) succeeded.incrementAndGet()
            if (Thread.currentThread() ne caller) foreign.incrementAndGet()
          } catch {
            case e: Throwable => e.printStackTrace()
          } finally {
            done.countDown()
          }
        }
      }
      val delay = Task.Delay(200)
      alive.add(continuation)
      alive.add(delay)
      alive.add(delay.ContinueWith(continuation))
    }

    check(done.await(60, TimeUnit.SECONDS), s"Callbacks not received: ${done.getCount} of $count")
    check(succeeded.get() == count, s"Successful antecedents: ${succeeded.get()} of $count")
    println(s"$count callbacks, ${foreign.get()} from other threads, ${alive.size} objects kept")
    check(foreign.get() == count, "The callbacks did not come from the thread pool")
  }

  private def check(condition: Boolean, message: String): Unit =
    if (!condition) throw new AssertionError(message)
}
