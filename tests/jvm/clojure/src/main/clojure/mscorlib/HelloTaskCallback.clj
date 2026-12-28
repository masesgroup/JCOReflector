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

(ns mscorlib.HelloTaskCallback
  "Probe for the asynchronous support: .NET calls Java from its thread pool."
  (:gen-class)
  (:require [generics.GenericSupport :as gs])
  (:import [java.util.concurrent CountDownLatch TimeUnit]
           [java.util.concurrent.atomic AtomicInteger]
           [org.mases.jcobridge.netreflection JCOReflector]
           [system Action_1 Console Environment]
           [system.threading.tasks Task]))

(defn- check [condition ^String message]
  (when-not condition
    (throw (AssertionError. message))))

(defn- test-continuations [n]
  (let [done (CountDownLatch. n)
        succeeded (AtomicInteger.)
        foreign (AtomicInteger.)
        caller (Thread/currentThread)
        continue (fn [_]
                   (let [continuation (gs/new-generic
                                        Action_1 [system.threading.tasks.Task]
                                        {"Invoke" (fn [^Task antecedent]
                                                    (try
                                                      ;; a call back into .NET from the callback
                                                      (when (and (.getIsCompleted antecedent)
                                                                 (not (.getIsFaulted antecedent))
                                                                 (not (.getIsCanceled antecedent)))
                                                        (.incrementAndGet succeeded))
                                                      (when-not (identical? (Thread/currentThread) caller)
                                                        (.incrementAndGet foreign))
                                                      (catch Throwable e
                                                        (.printStackTrace e))
                                                      (finally
                                                        (.countDown done))))})
                         ^Task delay-task (Task/Delay (int 200))]
                     [continuation delay-task (.ContinueWith delay-task ^Action_1 continuation)]))
        ;; the delegates and the tasks must stay alive until the callbacks arrive
        alive (vec (mapcat continue (range n)))]
    (check (.await done 60 TimeUnit/SECONDS) (str "Callbacks not received: " (.getCount done) " of " n))
    (check (= n (.get succeeded)) (str "Successful antecedents: " (.get succeeded) " of " n))
    (println (str n " callbacks, " (.get foreign) " from other threads, " (count alive) " objects kept"))
    (check (= n (.get foreign)) "The callbacks did not come from the thread pool")))

(defn -main [& args]
  (JCOReflector/init (into-array String args))
  (try
    (test-continuations 1)
    (test-continuations 50)
    (Console/WriteLine "Exiting with success")
    (Environment/Exit 0)
    (catch Throwable tre
      (.printStackTrace tre)
      (System/exit -1))))
