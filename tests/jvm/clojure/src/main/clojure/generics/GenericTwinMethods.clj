;;  MIT License
;;
;;  Copyright (c) 2020-2026 MASES s.r.l.
;;
;;  Permission is hereby granted, free of charge, to any person obtaining a copy
;;  of this software and associated documentation files (the "Software"), to deal
;;  in the Software without restriction, including without limitation the rights
;;  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
;;  copies of the Software, and to permit persons to whom the Software is
;;  furnished to do so, subject to the following conditions:
;;
;;  The above copyright notice and this permission notice shall be included in all
;;  copies or substantial portions of the Software.
;;
;;  THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
;;  IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
;;  FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
;;  AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
;;  LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
;;  OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
;;  SOFTWARE.

(ns generics.GenericTwinMethods
  "Methods which have a generic twin with the same parameters, as Task.FromException."
  (:gen-class)
  (:import [java.util.concurrent CompletableFuture ExecutionException TimeUnit]
           [org.mases.jcobridge.netreflection JCOBridgeInstance JCOReflector NetException NetTasks]
           [system Console Environment]
           [system.threading CancellationTokenSource]
           [system.threading.tasks Task]))

(defn- check [condition ^String message]
  (when-not condition
    (throw (AssertionError. message))))

(defn- test-from-exception []
  (let [exception (.NewObject (.GetType (JCOBridgeInstance/getInstance "mscorlib")
                                        "System.InvalidOperationException, mscorlib")
                              (object-array ["failed in .NET"]))
        ^Task failed (Task/FromException (NetException. ^Object exception))]
    (check (try
             (.get ^CompletableFuture (NetTasks/toFuture failed) 30 TimeUnit/SECONDS)
             false
             (catch ExecutionException expected
               (.contains (str (.getMessage (.getCause expected))) "failed in .NET")))
           "The task did not receive the exception")))

(defn- test-from-canceled []
  (let [^CancellationTokenSource source (CancellationTokenSource.)]
    (.Cancel source)
    (check (.getIsCanceled ^Task (Task/FromCanceled (.getToken source))) "The task is not cancelled")))

(defn -main [& args]
  (JCOReflector/init (into-array String args))
  (try
    (test-from-exception)
    (test-from-canceled)
    (Console/WriteLine "Exiting with success")
    (Environment/Exit 0)
    (catch Throwable tre
      (.printStackTrace tre)
      (System/exit -1))))
