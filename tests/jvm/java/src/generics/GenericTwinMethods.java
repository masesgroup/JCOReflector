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

package generics;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import org.mases.jcobridge.netreflection.JCOBridgeInstance;
import org.mases.jcobridge.netreflection.JCOReflector;
import org.mases.jcobridge.netreflection.NetException;
import org.mases.jcobridge.netreflection.NetTasks;

import system.Console;
import system.Environment;
import system.threading.CancellationTokenSource;
import system.threading.tasks.Task;

/** Methods which have a generic twin with the same parameters, as Task.FromException. */
public class GenericTwinMethods {

    public static void main(java.lang.String[] args) throws Throwable {
        JCOReflector.init(args);
        try {
            testFromException();
            testFromCanceled();
            Console.WriteLine("Exiting with success");
            Environment.Exit(0);
        } catch (Throwable tre) {
            tre.printStackTrace();
            System.exit(-1);
        }
    }

    static void testFromException() throws Throwable {
        java.lang.Object exception = JCOBridgeInstance.getInstance("mscorlib")
                .GetType("System.InvalidOperationException, mscorlib").NewObject("failed in .NET");
        Task failed = Task.FromException(new NetException(exception));
        try {
            NetTasks.toFuture(failed).get(30, TimeUnit.SECONDS);
        } catch (ExecutionException expected) {
            if (!expected.getCause().getMessage().contains("failed in .NET")) throw expected;
            return;
        }
        throw new AssertionError("The task did not receive the exception");
    }

    static void testFromCanceled() throws Throwable {
        CancellationTokenSource source = new CancellationTokenSource();
        source.Cancel();
        if (!Task.FromCanceled(source.getToken()).getIsCanceled()) throw new AssertionError("The task is not cancelled");
    }
}
