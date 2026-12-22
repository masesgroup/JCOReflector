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

(ns mscorlib.HelloNativeTypes
  (:gen-class)
  (:import [org.mases.jcobridge JCType]
           [org.mases.jcobridge.netreflection JCOReflector NetObject NetString NetType]
           [system Console Convert Environment Int16 Int32 Int64]
           [system.collections Queue]))

(defn- check [condition ^String message]
  (when-not condition
    (throw (AssertionError. message))))

(defn- test-static-members []
  (check (= 42 (Int32/Parse "42")) "Int32.Parse")
  (check (= 5000000000 (Int64/Parse "5000000000")) "Int64.Parse")
  (check (system.Boolean/Parse "True") "Boolean.Parse"))

(defn- test-value-wrappers []
  (check (= 5 (.getValue (Int32/valueOf 5))) "Int32 value")
  (check (neg? (.CompareTo (Int16/valueOf (short 1)) (short 2))) "Int16.CompareTo")
  (check (pos? (.CompareTo (system.Byte/valueOf (unchecked-byte 200)) (byte 1))) "System.Byte is unsigned")
  (check (.Equals (system.Double/valueOf Double/NaN) (double Double/NaN)) "NaN equals NaN in .NET")
  (check (.Equals (NetString/valueOf "abc") "abc") "NetString.Equals"))

(defn- test-wrappers-cross-the-bridge []
  (let [queue (Queue.)]
    (.Enqueue queue (Int32/valueOf 5))
    (.Enqueue queue (NetString/valueOf "abc"))
    (check (= 2 (.getCount queue)) "Queue count")
    ;; a different wrapper instance with the same value: the comparison happens in .NET
    (check (.Contains queue (Int32/valueOf 5)) "Int32 not found")
    (check (.Contains queue (NetString/valueOf "abc")) "String not found")
    (check (not (.Contains queue (Int64/valueOf 5))) "the value must reach .NET as Int32, not Int64")))

(defn- test-returned-as-net-object []
  (check (some? (.getJCOInstance (NetObject. (Int32/valueOf 5)))) "NetObject lost the value")
  (let [queue (Queue.)]
    (.Enqueue queue (Int32/valueOf 5))
    (.Enqueue queue (NetString/valueOf "abc"))
    (check (= 5 (.getValue (Int32/cast (.Dequeue queue)))) "Int32 dequeued")
    (check (= "abc" (.getValue (NetString/cast (.Dequeue queue)))) "String dequeued")))

;; .NET itself reads the value: it shows what the bridge created
(defn- test-dot-net-types []
  (check (= \a (system.Char/Parse "a")) "Char.Parse")
  (check (neg? (.CompareTo (system.Char/valueOf \a) (char \b))) "Char.CompareTo")
  (check (= 232 (Convert/ToInt32 (NetObject. (system.Char/valueOf \u00e8)))) "System.Char")
  (check (= 200 (Convert/ToInt32 (NetObject. (system.Byte/valueOf (unchecked-byte 200))))) "System.Byte above 127"))

;; a plain NetObject knows nothing but the value it holds
(defn- check-type [^NetObject wrapper ^JCType expected]
  (let [^JCType actual (.getJCOInstance (.GetType (NetObject. (.getJCOInstance wrapper))))]
    (check (NetType/IsAssignableFrom expected actual)
           (str "GetType of " (.getJCOClassName wrapper)))))

(defn- test-get-type []
  (check-type (Int32/valueOf 5) Int32/classType)
  (check-type (NetString/valueOf "abc") NetString/classType)
  (check-type (system.Byte/valueOf (unchecked-byte 200)) system.Byte/classType)
  (check-type (system.Char/valueOf \a) system.Char/classType)
  (check-type (system.Single/valueOf (float 1)) system.Single/classType))

(defn- test-float-is-rejected []
  (check (try
           (system.Float. (Float/valueOf (float 1)))
           false
           (catch UnsupportedOperationException _ true))
         "system.Float must be rejected"))

(defn -main [& args]
  (JCOReflector/init (into-array String args))
  (try
    (test-static-members)
    (test-value-wrappers)
    (test-wrappers-cross-the-bridge)
    (test-float-is-rejected)
    (test-returned-as-net-object)
    (test-dot-net-types)
    (test-get-type)
    (Console/WriteLine "Exiting with success")
    (Environment/Exit 0)
    (catch Throwable tre
      (.printStackTrace tre)
      (System/exit -1))))
