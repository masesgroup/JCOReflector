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

(ns generics.GenericNativeTypeArguments
  (:gen-class)
  (:require [generics.GenericSupport :as gs])
  (:import [org.mases.jcobridge.netreflection IJCOBridgeReflected JCOReflector NetString]
           [system Console Environment Int32]
           [system.collections.generic List_1 Dictionary_2]))

(defn- check [condition ^String message]
  (when-not condition
    (throw (AssertionError. message))))

;; The arguments are hinted as IJCOBridgeReflected, so that the generic overloads are chosen.
(defn- test-int32-list []
  (let [^List_1 lst (gs/new-generic List_1 [Int32])]
    (.Add lst ^IJCOBridgeReflected (Int32/valueOf 5))
    (.Add lst ^IJCOBridgeReflected (Int32/valueOf 7))
    (check (= 2 (.getCount lst)) "Expected 2 elements")
    (check (.Contains lst ^IJCOBridgeReflected (Int32/valueOf 7)) "Contains")
    (check (= 1 (.IndexOf lst ^IJCOBridgeReflected (Int32/valueOf 7))) "IndexOf")))

(defn- test-string-list []
  (let [^List_1 lst (gs/new-generic List_1 [NetString])]
    (.Add lst ^IJCOBridgeReflected (NetString/valueOf "abc"))
    (check (.Contains lst ^IJCOBridgeReflected (NetString/valueOf "abc")) "Contains")))

(defn- test-dictionary []
  (let [^Dictionary_2 dict (gs/new-generic Dictionary_2 [NetString Int32])
        k (NetString/valueOf "one")
        v (Int32/valueOf 1)]
    (.Add dict ^IJCOBridgeReflected k ^IJCOBridgeReflected v)
    (check (.ContainsKey dict ^IJCOBridgeReflected k) "ContainsKey")
    (check (.ContainsValue dict ^IJCOBridgeReflected v) "ContainsValue")))

(defn- test-read-back []
  (let [^List_1 numbers (gs/new-generic List_1 [Int32])
        ^List_1 names (gs/new-generic List_1 [NetString])]
    (.Add numbers ^IJCOBridgeReflected (Int32/valueOf 42))
    (check (= 42 (.getValue ^Int32 (aget ^objects (.ToArray numbers) 0))) "Int32 read back")
    (.Add names ^IJCOBridgeReflected (NetString/valueOf "abc"))
    (check (= "abc" (.getValue ^NetString (aget ^objects (.ToArray names) 0))) "String read back")))

(defn -main [& args]
  (JCOReflector/init (into-array String args))
  (try
    (test-int32-list)
    (test-string-list)
    (test-dictionary)
    (test-read-back)
    (Console/WriteLine "Exiting with success")
    (Environment/Exit 0)
    (catch Throwable tre
      (.printStackTrace tre)
      (System/exit -1))))
