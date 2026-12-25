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

(ns generics.GenericReturnedObjects
  "Generic objects created by .NET, and methods whose type arguments are explicit (sub-issues of #509)."
  (:gen-class)
  (:require [generics.GenericSupport :as gs])
  (:import [org.mases.jcobridge.netreflection IJCOBridgeReflected JCOReflector]
           [system Console Environment Int32 UInt32]
           [system.collections.generic IEnumerable_1 IEnumerable_1Implementation List_1]
           [system.linq Enumerable]))

(defn- check [condition ^String message]
  (when-not condition
    (throw (AssertionError. message))))

(defn- test-returned-objects []
  (let [^List_1 lst (gs/new-generic List_1 [system.Int32])]
    (.Add lst ^IJCOBridgeReflected (Int32/valueOf 1))
    (.Add lst ^IJCOBridgeReflected (Int32/valueOf 2))
    (let [^List_1 range (.GetRange lst 1 1)
          ^List_1 nothing (.GetRange lst 0 0)
          ^IEnumerable_1 source (IEnumerable_1Implementation. (.getJCOInstance lst))
          ^List_1 copy (Enumerable/ToList source)]
      (check (= 2 (.getValue ^Int32 (aget ^objects (.ToArray range) 0))) "GetRange")
      (check (zero? (alength ^objects (.ToArray nothing))) "Empty GetRange")
      (check (= 2 (alength ^objects (.ToArray copy))) "ToList"))))

(defn- test-explicit-type-arguments []
  (let [^List_1 numbers (gs/new-generic List_1 [system.UInt32])]
    (.Add numbers ^IJCOBridgeReflected (UInt32/Parse "7"))
    (let [^IEnumerable_1 empty-source (Enumerable/Empty system.UInt32)
          ^IEnumerable_1 source (IEnumerable_1Implementation. (.getJCOInstance numbers))
          ^IEnumerable_1 filtered (Enumerable/OfType system.UInt32 source)]
      (check (zero? (Enumerable/Count empty-source)) "Empty")
      (check (= 1 (Enumerable/Count filtered)) "OfType")
      (check (= 1 (Enumerable/Count ^IEnumerable_1 (Enumerable/Cast system.UInt32 source))) "Cast"))))

(defn -main [& args]
  (JCOReflector/init (into-array String args))
  (try
    (test-returned-objects)
    (test-explicit-type-arguments)
    (Console/WriteLine "Exiting with success")
    (Environment/Exit 0)
    (catch Throwable tre
      (.printStackTrace tre)
      (System/exit -1))))
