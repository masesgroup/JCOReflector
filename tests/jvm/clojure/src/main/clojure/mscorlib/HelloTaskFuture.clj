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

(ns mscorlib.HelloTaskFuture
  ".NET tasks seen as CompletableFuture, and Java futures seen as tasks."
  (:gen-class)
  (:import [java.util.concurrent CancellationException CompletableFuture ExecutionException TimeUnit]
           [java.util.function Supplier]
           [org.mases.jcobridge.netreflection JCOBridgeInstance JCOReflector NetGenericMethod NetString NetTasks]
           [system Console Environment Int32]
           [system.threading CancellationTokenSource]
           [system.threading.tasks Task Task_1]))

(defn- check [condition ^String message]
  (when-not condition
    (throw (AssertionError. message))))

(defn- await-future [^CompletableFuture future]
  (.get future 30 TimeUnit/SECONDS))

;; true if the future fails with a cause which contains the text
(defn- fails-with? [^CompletableFuture future ^String text]
  (try
    (await-future future)
    false
    (catch ExecutionException expected
      (.contains (str (.getMessage (.getCause expected))) text))))

(defn- test-results []
  (await-future (NetTasks/toFuture ^Task (Task/Delay (int 100))))
  (let [^Task_1 number (Task/FromResult (Int32/valueOf 5))
        ^Task_1 text (Task/FromResult (NetString/valueOf "abc"))]
    (check (= 5 (.getValue ^Int32 (await-future (NetTasks/toFuture number)))) "Int32 result")
    (check (= "abc" (.getValue ^NetString (await-future (NetTasks/toFuture text)))) "String result")))

(defn- test-concurrent []
  (let [futures (mapv (fn [i] (NetTasks/toFuture ^Task (Task/Delay (int (+ 100 i))))) (range 50))]
    (System/gc) ; the pending callbacks must survive
    (.get (CompletableFuture/allOf (into-array CompletableFuture futures)) 60 TimeUnit/SECONDS)))

(defn- test-failure []
  (let [exception (.NewObject (.GetType (JCOBridgeInstance/getInstance "mscorlib")
                                        "System.InvalidOperationException, mscorlib")
                              (object-array ["failed in .NET"]))
        handle (NetGenericMethod/invokeWithTypes Task/className Task/assemblyFullName "FromException"
                                                 (into-array Class [system.Int32]) (object-array [exception]))
        ^Task_1 failed (Task_1. handle)]
    (check (fails-with? (NetTasks/toFuture failed) "failed in .NET") "The failure of the task was not reported")))

(defn- test-cancellation []
  (let [^CancellationTokenSource source (CancellationTokenSource.)
        ^Task task (Task/Delay (int 60000) (.getToken source))
        ^CompletableFuture future (NetTasks/toFuture task source)]
    (.cancel future false)
    (loop [i 0]
      (when (and (< i 100) (not (.getIsCanceled task)))
        (Thread/sleep 100)
        (recur (inc i))))
    (check (.getIsCanceled task) "The .NET task was not cancelled")
    ;; and the other way round: a task cancelled by .NET cancels the future
    (check (try
             (await-future (NetTasks/toFuture task))
             false
             (catch CancellationException _ true))
           "The cancellation of the task was not reported")))

;; the other way round: .NET sees a Java future as a task
(defn- test-to-task []
  (let [answer (Int32/valueOf 42)
        ^Task_1 number (NetTasks/toTask (CompletableFuture/supplyAsync (reify Supplier (get [_] answer))) system.Int32)]
    (check (= 42 (.getValue ^Int32 (await-future (NetTasks/toFuture number)))) "Result from Java"))
  (let [pending (CompletableFuture.)
        ^Task task (NetTasks/toTask pending)]
    (check (not (.getIsCompleted task)) "The task is completed before the future")
    (.completeExceptionally pending (IllegalStateException. "failed in Java"))
    (check (fails-with? (NetTasks/toFuture task) "failed in Java") "The failure of the future was not reported"))
  (let [abandoned (CompletableFuture.)
        ^Task cancelled (NetTasks/toTask abandoned)]
    (.cancel abandoned false)
    (check (.getIsCanceled cancelled) "The task was not cancelled")))

(defn -main [& args]
  (JCOReflector/init (into-array String args))
  (try
    (test-results)
    (test-concurrent)
    (test-failure)
    (test-cancellation)
    (test-to-task)
    (Console/WriteLine "Exiting with success")
    (Environment/Exit 0)
    (catch Throwable tre
      (.printStackTrace tre)
      (System/exit -1))))
