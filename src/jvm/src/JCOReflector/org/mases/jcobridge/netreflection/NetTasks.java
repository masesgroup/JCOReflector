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

package org.mases.jcobridge.netreflection;

import java.util.concurrent.CompletableFuture;

import org.mases.jcobridge.*;

import system.Action_1;
import system.threading.CancellationTokenSource;
import system.threading.tasks.Task;
import system.threading.tasks.Task_1;

/**
 * Sees the .NET tasks as {@link CompletableFuture}.
 * <p>
 * A future is completed by a thread of the .NET thread pool, which also runs the actions attached
 * to it without an executor.
 */
public final class NetTasks {
    private NetTasks() {
    }

    // .NET does not keep the Java delegates alive: they are held here until their task completes
    private static final java.util.Set<java.lang.Object> pending =
            java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<java.lang.Object, java.lang.Boolean>());

    private interface Result<R> {
        R read(JCObject task) throws java.lang.Throwable;
    }

    /** The future of a task without a result. */
    public static CompletableFuture<java.lang.Void> toFuture(Task task) {
        return observe(task, new Result<java.lang.Void>() {
            public java.lang.Void read(JCObject handle) {
                return null;
            }
        });
    }

    /** The future of a task with a result. */
    public static <T extends IJCOBridgeReflected> CompletableFuture<T> toFuture(final Task_1<T> task) {
        return observe(task, new Result<T>() {
            @SuppressWarnings("unchecked")
            public T read(JCObject handle) throws java.lang.Throwable {
                java.lang.Object value = handle.Get("Result");
                if (value == null) return null;
                Class<?>[] classes = NetGenericTypes.resolve(handle, "System.Threading.Tasks.Task`1",
                        task.getClass().getClassLoader());
                return (T) classes[0].getConstructor(java.lang.Object.class).newInstance(value);
            }
        });
    }

    /** As {@link #toFuture(Task)}: cancelling the future also cancels the source of the task. */
    public static CompletableFuture<java.lang.Void> toFuture(Task task, CancellationTokenSource source) {
        return cancelling(toFuture(task), source);
    }

    /** As {@link #toFuture(Task_1)}: cancelling the future also cancels the source of the task. */
    public static <T extends IJCOBridgeReflected> CompletableFuture<T> toFuture(Task_1<T> task, CancellationTokenSource source) {
        return cancelling(toFuture(task), source);
    }

    /**
     * A .NET task which completes as the future does.
     *
     * @param future the Java future
     * @param resultClass the reflected class of the result
     */
    public static <T extends IJCOBridgeReflected> Task_1<T> toTask(CompletableFuture<T> future, Class<T> resultClass)
            throws java.lang.Throwable {
        java.lang.String typeArgument = (java.lang.String) resultClass.getField("className").get(null) + ", "
                + (java.lang.String) resultClass.getField("assemblyFullName").get(null);
        final JCObject source = newSource(typeArgument);
        future.whenComplete((value, failure) -> complete(source, failure, value == null ? null : value.getJCOInstance()));
        return new Task_1<T>(source.Get("Task"));
    }

    /** A .NET task without a result which completes as the future does. */
    public static Task toTask(CompletableFuture<?> future) throws java.lang.Throwable {
        final JCObject source = newSource("System.Object, " + CORE);
        future.whenComplete((value, failure) -> complete(source, failure, null));
        return new Task(source.Get("Task"));
    }

    private static final java.lang.String CORE =
            "mscorlib, Version=4.0.0.0, Culture=neutral, PublicKeyToken=b77a5c561934e089";

    // a TaskCompletionSource closed over the type of the result
    private static JCObject newSource(java.lang.String typeArgument) throws java.lang.Throwable {
        return (JCObject) JCOBridgeInstance.getInstance(CORE)
                .GetType("System.Threading.Tasks.TaskCompletionSource`1[[" + typeArgument + "]], " + CORE)
                .NewObject();
    }

    private static void complete(JCObject source, java.lang.Throwable failure, java.lang.Object value) {
        try {
            if (failure instanceof java.util.concurrent.CompletionException && failure.getCause() != null) {
                failure = failure.getCause();
            }
            if (failure == null) {
                source.Invoke("TrySetResult", new java.lang.Object[] { value });
            } else if (failure instanceof java.util.concurrent.CancellationException) {
                source.Invoke("TrySetCanceled");
            } else {
                java.io.StringWriter description = new java.io.StringWriter();
                failure.printStackTrace(new java.io.PrintWriter(description));
                java.lang.Object exception = JavaInterfaceHandler.bridge
                        .GetType("MASES.JCOReflector.Proxy.JavaImplementationException, " + JavaInterfaceHandler.ASSEMBLY)
                        .NewObject(description.toString());
                source.Invoke("TrySetException", exception);
            }
        } catch (java.lang.Throwable e) {
            JCOReflector.writeLog("Cannot complete the .NET task: %s", e.toString());
        }
    }

    private static <R> CompletableFuture<R> cancelling(final CompletableFuture<R> future, final CancellationTokenSource source) {
        future.whenComplete((result, failure) -> {
            if (future.isCancelled()) {
                try {
                    source.Cancel();
                } catch (java.lang.Throwable e) {
                    JCOReflector.writeLog("Cannot cancel the .NET task: %s", e.toString());
                }
            }
        });
        return future;
    }

    private static <R> CompletableFuture<R> observe(Task task, final Result<R> result) {
        final CompletableFuture<R> future = new CompletableFuture<R>();
        try {
            final JCObject handle = (JCObject) task.getJCOInstance();
            Action_1<Task> continuation = new Action_1<Task>() {
                @Override
                public void Invoke(Task antecedent) {
                    try {
                        if ((java.lang.Boolean) handle.Get("IsCanceled")) {
                            future.cancel(false);
                        } else if ((java.lang.Boolean) handle.Get("IsFaulted")) {
                            JCObject aggregate = (JCObject) handle.Get("Exception");
                            future.completeExceptionally(new NetTaskException(aggregate.Invoke("GetBaseException").toString()));
                        } else {
                            future.complete(result.read(handle));
                        }
                    } catch (java.lang.Throwable e) {
                        future.completeExceptionally(e);
                    } finally {
                        pending.remove(this);
                    }
                }
            };
            pending.add(continuation);
            handle.Invoke("ContinueWith", continuation);
        } catch (java.lang.Throwable e) {
            future.completeExceptionally(new NetTaskException("Cannot observe the .NET task: " + e, e));
        }
        return future;
    }
}
