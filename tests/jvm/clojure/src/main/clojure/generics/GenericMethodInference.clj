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

(ns generics.GenericMethodInference
  "Static generic methods whose type arguments .NET has to infer (issue #509)."
  (:gen-class)
  (:require [generics.GenericSupport :as gs])
  (:import [org.mases.jcobridge.netreflection IJCOBridgeReflected JCOReflector]
           [system Console Environment Func_2 Int32 UInt32]
           [system.collections.generic IEnumerable_1 IEnumerable_1Implementation List_1]
           [system.linq Enumerable]))

(defn- check [condition ^String message]
  (when-not condition
    (throw (AssertionError. message))))

(defn- test-where-and-select []
  (let [^List_1 lst (gs/new-generic List_1 [system.UInt32])
        _ (doseq [^String number ["1" "2" "3"]]
            (.Add lst ^IJCOBridgeReflected (UInt32/Parse number)))
        ^IEnumerable_1 source (IEnumerable_1Implementation. (.getJCOInstance lst))
        ^UInt32 one (UInt32/Parse "1")
        ^Func_2 greater-than-one (gs/new-generic Func_2 [system.UInt32 system.Boolean]
                                                 {"Invoke" (fn [^UInt32 value]
                                                             (system.Boolean/valueOf (pos? (.CompareTo value one))))})
        ^Func_2 to-ten (gs/new-generic Func_2 [system.UInt32 system.Int32]
                                       {"Invoke" (fn [_] (Int32/valueOf 10))})
        ^IEnumerable_1 filtered (Enumerable/Where source greater-than-one)
        ^IEnumerable_1 selected (Enumerable/Select source to-ten)]
    (check (= 2 (Enumerable/Count filtered)) "Where: expected 2 elements")
    (check (Enumerable/Contains selected ^IJCOBridgeReflected (Int32/valueOf 10)) "Select: the selector was not used")))

(defn -main [& args]
  (JCOReflector/init (into-array String args))
  (try
    (test-where-and-select)
    (Console/WriteLine "Exiting with success")
    (Environment/Exit 0)
    (catch Throwable tre
      (.printStackTrace tre)
      (System/exit -1))))
