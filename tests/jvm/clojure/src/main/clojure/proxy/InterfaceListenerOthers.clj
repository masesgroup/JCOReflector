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

(ns proxy.InterfaceListenerOthers
  "The generated listeners of IEqualityComparer<T> and IDisposable (issue #496)."
  (:gen-class)
  (:require [generics.GenericSupport :as gs])
  (:import [org.mases.jcobridge.netreflection IJCOBridgeReflected JCOReflector NetString]
           [system Console Environment IDisposableImplementation IDisposableListener Int32]
           [system.collections.generic Dictionary_2 IEqualityComparer_1 IEqualityComparer_1Listener]))

(defn- check [condition ^String message]
  (when-not condition
    (throw (AssertionError. message))))

;; only .NET refers to the listener once this function returns
(defn- new-ignore-case-dictionary []
  (let [ignore-case (gs/new-generic IEqualityComparer_1Listener [NetString]
                                    {"EqualsGeneric" (fn [^NetString x ^NetString y]
                                                       (.equalsIgnoreCase ^String (.getValue x) (.getValue y)))
                                     "GetHashCode" (fn [^NetString value]
                                                     (.hashCode (.toLowerCase ^String (.getValue value) java.util.Locale/ROOT)))})]
    (gs/new-generic-with Dictionary_2 [NetString system.Int32] [IEqualityComparer_1] [ignore-case])))

;; .NET keeps the comparer and uses it after a Java garbage collection
(defn- test-equality-comparer []
  (let [^Dictionary_2 dict (new-ignore-case-dictionary)]
    (.Add dict ^IJCOBridgeReflected (NetString/valueOf "abc") ^IJCOBridgeReflected (Int32/valueOf 1))
    (System/gc)
    (Thread/sleep 500)
    (System/gc)
    (check (.ContainsKey dict ^IJCOBridgeReflected (NetString/valueOf "ABC")) "The Java comparer was not used")))

(defn- test-disposable []
  (let [calls (atom 0)]
    (with-open [listener ^java.lang.AutoCloseable (proxy [IDisposableListener] []
                                                    (Dispose [] (swap! calls inc) nil))]
      ;; the call goes through .NET
      (.Dispose (IDisposableImplementation. (.getJCOInstance ^IDisposableListener listener))))
    (check (= 1 @calls) (str "Expected 1 call of Dispose, got " @calls))))

(defn -main [& args]
  (JCOReflector/init (into-array String args))
  (try
    (test-equality-comparer)
    (test-disposable)
    (Console/WriteLine "Exiting with success")
    (Environment/Exit 0)
    (catch Throwable tre
      (.printStackTrace tre)
      (System/exit -1))))
