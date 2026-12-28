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

(ns generics.GenericTypedProperties
  "Properties whose type is a type parameter of the class."
  (:gen-class)
  (:require [generics.GenericSupport :as gs])
  (:import [org.mases.jcobridge.netreflection IJCOBridgeReflected JCOReflector NetString]
           [system Console Environment Int32 UInt32]
           [system.collections.generic KeyValuePair_2 LinkedList_1 LinkedListNode_1]
           [system.threading.tasks Task Task_1]))

(defn- check [condition ^String message]
  (when-not condition
    (throw (AssertionError. message))))

(defn- test-task-result []
  (let [^Task_1 number (Task/FromResult (Int32/valueOf 5))
        ^Task_1 text (Task/FromResult (NetString/valueOf "abc"))]
    (check (= 5 (.getValue ^Int32 (.getResult number))) "Int32 result")
    (check (= "abc" (.getValue ^NetString (.getResult text))) "String result")))

(defn- test-key-value-pair []
  (let [^KeyValuePair_2 pair (gs/new-generic-with KeyValuePair_2 [NetString system.UInt32]
                                                  [IJCOBridgeReflected IJCOBridgeReflected]
                                                  [(NetString/valueOf "seven") (UInt32/Parse "7")])
        ^UInt32 value (.getValue pair) ; a .NET object
        ^UInt32 seven (UInt32/Parse "7")]
    (check (= "seven" (.getValue ^NetString (.getKey pair))) "Key")
    (check (zero? (.CompareTo value seven)) "Value")))

(defn- test-setter-and-null []
  (let [^LinkedList_1 lst (gs/new-generic LinkedList_1 [system.Int32])
        ^LinkedListNode_1 node (.AddLast lst ^IJCOBridgeReflected (Int32/valueOf 1)) ; created by .NET
        ^LinkedList_1 names (gs/new-generic LinkedList_1 [NetString])
        ^LinkedListNode_1 name-node (.AddLast names ^IJCOBridgeReflected (NetString/valueOf "abc"))]
    (check (= 1 (.getValue ^Int32 (.getValue node))) "Value of the node")
    (.setValue node (Int32/valueOf 9))
    (check (= 9 (.getValue ^Int32 (.getValue node))) "Value after the setter")
    (.setValue name-node nil)
    (check (nil? (.getValue name-node)) "A null value must stay null")))

(defn -main [& args]
  (JCOReflector/init (into-array String args))
  (try
    (test-task-result)
    (test-key-value-pair)
    (test-setter-and-null)
    (Console/WriteLine "Exiting with success")
    (Environment/Exit 0)
    (catch Throwable tre
      (.printStackTrace tre)
      (System/exit -1))))
