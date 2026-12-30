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

import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import org.mases.jcobridge.netreflection.JCOBridgeInstance;
import org.mases.jcobridge.netreflection.JCOReflector;
import org.mases.jcobridge.netreflection.NetString;
import org.mases.jcobridge.netreflection.NetTasks;

import system.Console;
import system.Environment;
import system.Int32;
import system.threading.CancellationTokenSource;
import system.threading.tasks.Task;
import system.threading.tasks.Task_1;

/** .NET tasks seen as {@code CompletableFuture}. */
public class HelloTaskFuture {

    public static void main(java.lang.String[] args) throws Throwable {
        JCOReflector.init(args);
        try {
            testResults();
            testConcurrent();
            testFailure();
            testCancellation();
            testToTask();
            Console.WriteLine("Exiting with success");
            Environment.Exit(0);
        } catch (Throwable tre) {
            tre.printStackTrace();
            System.exit(-1);
        }
    }

    @SuppressWarnings("unchecked")
    static void testResults() throws Throwable {
        NetTasks.toFuture(Task.Delay(100)).get(30, TimeUnit.SECONDS);

        Task_1<Int32> number = Task.FromResult(Int32.valueOf(5));
        int value = NetTasks.toFuture(number).thenApply(Int32::getValue).get(30, TimeUnit.SECONDS);
        if (value != 5) throw new AssertionError("Int32 result: " + value);

        Task_1<NetString> text = Task.FromResult(NetString.valueOf("abc"));
        java.lang.String read = NetTasks.toFuture(text).get(30, TimeUnit.SECONDS).getValue();
        if (!"abc".equals(read)) throw new AssertionError("String result: " + read);
    }

    static void testConcurrent() throws Throwable {
        CompletableFuture<?>[] futures = new CompletableFuture<?>[50];
        for (int i = 0; i < futures.length; i++) {
            futures[i] = NetTasks.toFuture(Task.Delay(100 + i));
        }
        System.gc(); // the pending callbacks must survive
        CompletableFuture.allOf(futures).get(60, TimeUnit.SECONDS);
    }

    static void testFailure() throws Throwable {
        java.lang.Object exception = JCOBridgeInstance.getInstance("mscorlib")
                .GetType("System.InvalidOperationException, mscorlib").NewObject("failed in .NET");
        java.lang.Object handle = org.mases.jcobridge.netreflection.NetGenericMethod.invokeWithTypes(
                Task.className, Task.assemblyFullName, "FromException", new Class<?>[] { Int32.class }, exception);
        Task_1<Int32> failed = new Task_1<Int32>(handle);
        try {
            NetTasks.toFuture(failed).get(30, TimeUnit.SECONDS);
        } catch (ExecutionException expected) {
            if (!expected.getCause().getMessage().contains("failed in .NET")) throw expected;
            return;
        }
        throw new AssertionError("The failure of the task was not reported");
    }

    // the other way round: .NET sees a Java future as a task
    static void testToTask() throws Throwable {
        final Int32 answer = Int32.valueOf(42);
        Task_1<Int32> number = NetTasks.toTask(CompletableFuture.supplyAsync(() -> answer), Int32.class);
        int value = NetTasks.toFuture(number).get(30, TimeUnit.SECONDS).getValue();
        if (value != 42) throw new AssertionError("Result from Java: " + value);

        CompletableFuture<java.lang.Object> pending = new CompletableFuture<>();
        Task task = NetTasks.toTask(pending);
        if (task.getIsCompleted()) throw new AssertionError("The task is completed before the future");
        pending.completeExceptionally(new IllegalStateException("failed in Java"));
        try {
            NetTasks.toFuture(task).get(30, TimeUnit.SECONDS);
            throw new AssertionError("The failure of the future was not reported");
        } catch (ExecutionException expected) {
            if (!expected.getCause().getMessage().contains("failed in Java")) throw expected;
        }

        CompletableFuture<java.lang.Object> abandoned = new CompletableFuture<>();
        Task cancelled = NetTasks.toTask(abandoned);
        abandoned.cancel(false);
        if (!cancelled.getIsCanceled()) throw new AssertionError("The task was not cancelled");
    }

    static void testCancellation() throws Throwable {
        CancellationTokenSource source = new CancellationTokenSource();
        Task task = Task.Delay(60000, source.getToken());
        CompletableFuture<Void> future = NetTasks.toFuture(task, source);
        future.cancel(false);
        for (int i = 0; i < 100 && !task.getIsCanceled(); i++) Thread.sleep(100);
        if (!task.getIsCanceled()) throw new AssertionError("The .NET task was not cancelled");

        // and the other way round: a task cancelled by .NET cancels the future
        try {
            NetTasks.toFuture(task).get(30, TimeUnit.SECONDS);
        } catch (CancellationException expected) {
            return;
        }
        throw new AssertionError("The cancellation of the task was not reported");
    }
}
