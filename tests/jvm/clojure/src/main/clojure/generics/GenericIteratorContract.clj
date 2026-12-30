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

(ns generics.GenericIteratorContract
  (:gen-class)
  (:require [generics.GenericSupport :as gs])
  (:import [org.mases.jcobridge.netreflection IJCOBridgeReflected JCOReflector]
           [system Console Environment]
           [system.collections.generic HashSet_1 List_1]))

(defn- assert-equals [what expected actual]
  (when-not (= expected actual)
    (throw (AssertionError. (str what ": expected " expected ", was " actual)))))

;; The element is bound to a local and the hint is put on the local: javac picks Add(T), while Clojure
;; sees only the erased overloads and would choose the explicit-interface Add(...) that throws
;; UnsupportedOperationException (a hint on the constructor call itself is ignored by the compiler).
(defn- new-list-of ^List_1 [n]
  (let [^List_1 lst (gs/new-generic List_1 [system.Object])]
    (dotimes [_ n]
      (let [o (system.Object.)]
        (.Add lst ^IJCOBridgeReflected o)))
    lst))

(defn- new-hash-set-of ^HashSet_1 [n]
  (let [^HashSet_1 hs (gs/new-generic HashSet_1 [system.Object])]
    (dotimes [_ n]
      (let [o (system.Object.)]
        (.Add hs ^IJCOBridgeReflected o)))
    hs))

(defn- drain
  "The number of the elements left in the iterator, with one hasNext for each next, as a Java for-each does."
  [^java.util.Iterator it]
  (loop [n 0]
    (if (.hasNext it)
      (do (.next it) (recur (inc n)))
      n)))

(defn- iterator-of ^java.util.Iterator [coll]
  (.iterator ^Iterable coll))

;; The loop of a for-each: one hasNext for each next.
(defn- test-one-hasnext-for-each-next []
  (assert-equals "elements of a list" 3 (drain (iterator-of (new-list-of 3))))
  (assert-equals "elements of a hash set" 3 (drain (iterator-of (new-hash-set-of 3)))))

;; The contract of Iterator: hasNext does not move the iterator. Clojure builds a sequence with two
;; calls of hasNext before the first next (RT.chunkIteratorSeq).
(defn- test-hasnext-does-not-move-the-iterator []
  (let [it (iterator-of (new-list-of 3))]
    (.hasNext it)
    (.hasNext it)
    (assert-equals "elements of a list after two hasNext" 3 (drain it)))
  (let [it (iterator-of (new-hash-set-of 3))]
    (.hasNext it)
    (.hasNext it)
    (assert-equals "elements of a hash set after two hasNext" 3 (drain it))))

;; What the Clojure sequences do: a hasNext as a check for emptiness, then the usual loop.
(defn- test-emptiness-check-before-the-loop []
  (let [it (iterator-of (new-list-of 3))]
    (when-not (.hasNext it)
      (throw (AssertionError. "The list is not empty")))
    (assert-equals "elements after the emptiness check" 3 (drain it))))

;; next must work also without a hasNext before it.
(defn- test-next-without-hasnext []
  (let [it (iterator-of (new-list-of 3))]
    (dotimes [_ 3] (.next it))
    (assert-equals "hasNext after the last next" false (.hasNext it))))

;; The end is stable: hasNext keeps answering false, and an empty collection has no elements.
(defn- test-end-of-the-iteration []
  (let [it (iterator-of (new-list-of 1))]
    (assert-equals "elements of a list with one element" 1 (drain it))
    (assert-equals "first hasNext at the end" false (.hasNext it))
    (assert-equals "second hasNext at the end" false (.hasNext it)))
  (let [it (iterator-of (new-list-of 0))]
    (assert-equals "hasNext of an empty list" false (.hasNext it))
    (assert-equals "second hasNext of an empty list" false (.hasNext it))))

;; The user-visible effect: the Clojure sequences on the collections keep all the elements.
(defn- test-clojure-sequences-keep-all-the-elements []
  (let [lst (new-list-of 3)]
    (assert-equals "count of seq" 3 (count (seq lst)))
    (assert-equals "into a vector" 3 (count (into [] lst)))
    (assert-equals "map" 3 (count (map identity lst)))
    (let [n (atom 0)]
      (doseq [_ lst] (swap! n inc))
      (assert-equals "doseq" 3 @n)))
  (assert-equals "hash set" 3 (count (seq (new-hash-set-of 3)))))

(defn -main [& args]
  (JCOReflector/init (into-array String args))
  (try
    (test-one-hasnext-for-each-next)
    (test-hasnext-does-not-move-the-iterator)
    (test-emptiness-check-before-the-loop)
    (test-next-without-hasnext)
    (test-end-of-the-iteration)
    (test-clojure-sequences-keep-all-the-elements)
    (Console/WriteLine "Exiting with success")
    (Environment/Exit 0)
    (catch Throwable tre
      (.printStackTrace tre)
      (System/exit -1))))
