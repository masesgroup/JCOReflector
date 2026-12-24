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

(ns proxy.InterfaceListenerComparer
  "The generated listener of IComparer<T> (issue #496)."
  (:gen-class)
  (:require [generics.GenericSupport :as gs])
  (:import [org.mases.jcobridge.netreflection IJCOBridgeReflected JCOReflector]
           [system Console Environment Int32]
           [system.collections.generic IComparer_1 IComparer_1Listener List_1]))

(defn- check [condition ^String message]
  (when-not condition
    (throw (AssertionError. message))))

(defn- test-sort []
  (with-open [descending ^java.lang.AutoCloseable (gs/new-generic IComparer_1Listener [system.Int32]
                                                                  {"Compare" (fn [^Int32 x ^Int32 y]
                                                                               (Integer/compare (.getValue y) (.getValue x)))})]
    (let [^List_1 lst (gs/new-generic List_1 [system.Int32])
          ^IComparer_1 comparer descending]
      (.Add lst ^IJCOBridgeReflected (Int32/valueOf 1))
      (.Add lst ^IJCOBridgeReflected (Int32/valueOf 2))
      (.Sort lst comparer)
      (check (= 2 (.getValue ^Int32 (aget ^objects (.ToArray lst) 0))) "Sort ignored the Java comparer"))))

(defn -main [& args]
  (JCOReflector/init (into-array String args))
  (try
    (test-sort)
    (Console/WriteLine "Exiting with success")
    (Environment/Exit 0)
    (catch Throwable tre
      (.printStackTrace tre)
      (System/exit -1))))
