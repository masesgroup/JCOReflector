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

(ns generics.DelegateExceptions
  "An exception thrown by a Java delegate must reach the .NET caller."
  (:gen-class)
  (:require [generics.GenericSupport :as gs])
  (:import [org.mases.jcobridge.netreflection IJCOBridgeReflected JCOReflector]
           [system Comparison_1 Console Environment Func_2 Int32]
           [system.collections.generic IEnumerable_1 IEnumerable_1Implementation List_1]
           [system.linq Enumerable]))

(defn- numbers []
  (let [^List_1 lst (gs/new-generic List_1 [system.Int32])]
    (.Add lst ^IJCOBridgeReflected (Int32/valueOf 2))
    (.Add lst ^IJCOBridgeReflected (Int32/valueOf 1))
    lst))

;; another failure, as the conversion of a null result, is not enough
(defn- check [^Throwable received ^String text]
  (let [description (java.io.StringWriter.)]
    (.printStackTrace received (java.io.PrintWriter. description))
    (when-not (.contains (str description) text)
      (throw received))
    (println "Received:" text)))

(defn- test-predicate []
  (let [^IEnumerable_1 source (IEnumerable_1Implementation. (.getJCOInstance ^List_1 (numbers)))
        ^Func_2 failing (gs/new-generic Func_2 [system.Int32 system.Boolean]
                                        {"Invoke" (fn [_] (throw (IllegalStateException. "thrown by the predicate")))})]
    (try
      (let [total (Enumerable/Count ^IEnumerable_1 (Enumerable/Where source failing))]
        (throw (AssertionError. (str "The exception of the predicate was swallowed, Count returned " total))))
      ;; the mapped .NET exceptions are not java.lang.Exception
      (catch Throwable expected
        (check expected "thrown by the predicate")))))

(defn- test-comparison []
  (let [^Comparison_1 failing (gs/new-generic Comparison_1 [system.Int32]
                                              {"Invoke" (fn [_ _] (throw (IllegalStateException. "thrown by the comparison")))})]
    (try
      (.Sort ^List_1 (numbers) failing)
      (throw (AssertionError. "The exception of the comparison was swallowed"))
      (catch Throwable expected
        (check expected "thrown by the comparison")))))

(defn -main [& args]
  (JCOReflector/init (into-array String args))
  (try
    (test-predicate)
    (test-comparison)
    (Console/WriteLine "Exiting with success")
    (Environment/Exit 0)
    (catch Throwable tre
      (.printStackTrace tre)
      (System/exit -1))))
