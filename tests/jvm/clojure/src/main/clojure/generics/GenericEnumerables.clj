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

(ns generics.GenericEnumerables
  "Typed iteration of .NET enumerables, and Java collections seen by .NET as enumerables."
  (:gen-class)
  (:require [generics.GenericSupport :as gs])
  (:import [org.mases.jcobridge.netreflection IJCOBridgeReflected JCOReflector NetString]
           [system Console Environment Int32]
           [system.collections.generic IEnumerable_1 IEnumerable_1Implementation IEnumerable_1Listener List_1]
           [system.linq Enumerable]))

(defn- check [condition ^String message]
  (when-not condition
    (throw (AssertionError. message))))

;; counts with the iterator itself: a seq would read ahead
(defn- count-items [^Iterable items]
  (let [iterator (.iterator items)]
    (loop [n 0]
      (if (.hasNext iterator)
        (do (.next iterator) (recur (inc n)))
        n))))

(defn- test-typed-iteration []
  (let [^List_1 lst (gs/new-generic List_1 [system.Int32])]
    (doseq [i [1 2 3]]
      (.Add lst ^IJCOBridgeReflected (Int32/valueOf i)))
    (let [^IEnumerable_1 numbers (IEnumerable_1Implementation. (.getJCOInstance lst))
          total (reduce (fn [sum ^Int32 item] (+ sum (.getValue item))) 0 (.asIterable numbers))
          ;; the result of a LINQ query
          ^IEnumerable_1 all (Enumerable/Concat numbers numbers)]
      (check (= 6 total) (str "Typed iteration: " total))
      (check (= 6 (count-items (.asIterable all))) "LINQ result")
      (check (= 6 (count-items all)) "Untyped LINQ result"))))

(defn- new-source [element-class items]
  (gs/new-generic-with IEnumerable_1Listener [element-class] [Iterable] [items]))

(defn- test-java-source []
  (let [^List_1 lst (gs/new-generic List_1 [system.Int32])
        ^IEnumerable_1 source (new-source system.Int32 (java.util.Arrays/asList (object-array [(Int32/valueOf 1) (Int32/valueOf 2)])))
        ^List_1 names (gs/new-generic List_1 [NetString])
        ^IEnumerable_1 name-source (new-source NetString (java.util.Collections/singletonList (NetString/valueOf "abc")))]
    (.AddRange lst source)
    (.AddRange lst source) ; enumerated again
    (check (= 4 (.getCount lst)) "AddRange")
    (check (= 2 (.getValue ^Int32 (aget ^objects (.ToArray lst) 3))) "Wrong element")
    (.AddRange names name-source)
    (check (= "abc" (.getValue ^NetString (aget ^objects (.ToArray names) 0))) "String element")))

;; changes the list at each element: true if the loop fails instead of ending
(defn- fails-on-change? [^Iterable items ^List_1 lst]
  (let [iterator (.iterator items)]
    (try
      (while (.hasNext iterator)
        (.next iterator)
        (.Add lst ^IJCOBridgeReflected (Int32/valueOf 3)))
      false
      (catch RuntimeException _ true))))

;; a failure of the .NET enumerator must not look like the end of the elements
(defn- test-enumeration-failure []
  (let [^List_1 lst (gs/new-generic List_1 [system.Int32])]
    (.Add lst ^IJCOBridgeReflected (Int32/valueOf 1))
    (.Add lst ^IJCOBridgeReflected (Int32/valueOf 2))
    (let [^IEnumerable_1 numbers (IEnumerable_1Implementation. (.getJCOInstance lst))]
      (check (fails-on-change? (.asIterable numbers) lst) "Typed loop: the change of the list was not reported")
      (check (fails-on-change? numbers lst) "Untyped loop: the change of the list was not reported"))))

(defn- test-java-failure []
  (let [failing (reify Iterable
                  (iterator [_] (throw (IllegalStateException. "thrown by the Java source"))))
        ^List_1 lst (gs/new-generic List_1 [system.Int32])
        ^IEnumerable_1 source (new-source system.Int32 failing)
        received (try
                   (.AddRange lst source)
                   false
                   (catch Throwable expected
                     (let [description (java.io.StringWriter.)]
                       (.printStackTrace expected (java.io.PrintWriter. description))
                       (when-not (.contains (str description) "thrown by the Java source")
                         (throw expected)))
                     true))]
    (check received "The Java exception was swallowed")
    (println "Expected exception received from .NET")))

(defn -main [& args]
  (JCOReflector/init (into-array String args))
  (try
    (test-typed-iteration)
    (test-java-source)
    (test-java-failure)
    (test-enumeration-failure)
    (Console/WriteLine "Exiting with success")
    (Environment/Exit 0)
    (catch Throwable tre
      (.printStackTrace tre)
      (System/exit -1))))
