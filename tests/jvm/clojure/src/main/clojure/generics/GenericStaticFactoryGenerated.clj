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

(ns generics.GenericStaticFactoryGenerated
  (:gen-class)
  (:require [generics.GenericSupport :as gs])
  (:import [org.mases.jcobridge.netreflection IJCOBridgeReflected JCOReflector]
           [system Comparison_1 Console Environment Int32]
           [system.collections.generic Comparer_1 IComparer_1 IComparer_1Implementation List_1]))

(defn- check [condition ^String message]
  (when-not condition
    (throw (AssertionError. message))))

(defn- uses-descending? [^Comparer_1 comparer]
  (pos? (.Compare comparer
                  ^IJCOBridgeReflected (Int32/valueOf 1)
                  ^IJCOBridgeReflected (Int32/valueOf 2))))

(defn- test-comparer-create []
  (let [^Comparison_1 descending (gs/new-generic Comparison_1 [system.Int32]
                                                 {"Invoke" (fn [^Int32 x ^Int32 y]
                                                             (Integer/compare (.getValue y) (.getValue x)))})
        ^Comparer_1 comparer (Comparer_1/Create system.Int32 descending)
        ;; the type argument is inferred from the generated subclass of Comparison_1
        ^Comparer_1 inferred (Comparer_1/Create descending)
        ^List_1 lst (gs/new-generic List_1 [system.Int32])]
    (check (uses-descending? comparer) "Compare did not use the Java comparison")
    (check (uses-descending? inferred) "The inferred Create did not use the Java comparison")
    (.Add lst ^IJCOBridgeReflected (Int32/valueOf 1))
    (.Add lst ^IJCOBridgeReflected (Int32/valueOf 2))
    ;; Comparer_1 does not declare IComparer_1 yet, so the handle is wrapped
    (let [^IComparer_1 wrapped (IComparer_1Implementation. (.getJCOInstance comparer))]
      (.Sort lst wrapped))
    (check (= 2 (.getValue ^Int32 (aget ^objects (.ToArray lst) 0))) "Sort ignored the comparer")))

(defn -main [& args]
  (JCOReflector/init (into-array String args))
  (try
    (test-comparer-create)
    (Console/WriteLine "Exiting with success")
    (Environment/Exit 0)
    (catch Throwable tre
      (.printStackTrace tre)
      (System/exit -1))))
