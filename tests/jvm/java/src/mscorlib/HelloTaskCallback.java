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

package mscorlib;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.mases.jcobridge.netreflection.JCOReflector;

import system.Action_1;
import system.Console;
import system.Environment;
import system.threading.tasks.Task;

/** Probe for the asynchronous support: .NET calls Java from its thread pool. */
public class HelloTaskCallback {

    public static void main(java.lang.String[] args) throws Throwable {
        JCOReflector.init(args);
        try {
            testContinuations(1);
            testContinuations(50);
            Console.WriteLine("Exiting with success");
            Environment.Exit(0);
        } catch (Throwable tre) {
            tre.printStackTrace();
            System.exit(-1);
        }
    }

    static void testContinuations(int count) throws Throwable {
        final CountDownLatch done = new CountDownLatch(count);
        final AtomicInteger succeeded = new AtomicInteger();
        final AtomicInteger foreign = new AtomicInteger();
        final java.lang.Thread caller = java.lang.Thread.currentThread();
        // the delegates and the tasks must stay alive until the callbacks arrive
        java.util.List<java.lang.Object> alive = new java.util.ArrayList<>();

        for (int i = 0; i < count; i++) {
            Action_1<Task> continuation = new Action_1<Task>() {
                @Override
                public void Invoke(Task antecedent) {
                    try {
                        // a call back into .NET from the callback
                        if (antecedent.getIsCompleted() && !antecedent.getIsFaulted() && !antecedent.getIsCanceled()) succeeded.incrementAndGet();
                        if (java.lang.Thread.currentThread() != caller) foreign.incrementAndGet();
                    } catch (Throwable e) {
                        e.printStackTrace();
                    } finally {
                        done.countDown();
                    }
                }
            };
            Task delay = Task.Delay(200);
            alive.add(continuation);
            alive.add(delay);
            alive.add(delay.ContinueWith(continuation));
        }

        if (!done.await(60, TimeUnit.SECONDS))
            throw new AssertionError("Callbacks not received: " + done.getCount() + " of " + count);
        if (succeeded.get() != count) throw new AssertionError("Successful antecedents: " + succeeded.get() + " of " + count);
        System.out.println(count + " callbacks, " + foreign.get() + " from other threads, " + alive.size() + " objects kept");
        if (foreign.get() != count) throw new AssertionError("The callbacks did not come from the thread pool");
    }
}
