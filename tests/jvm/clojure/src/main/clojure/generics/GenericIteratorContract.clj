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
  (:require [netclj.GenericSupport :as gs]
            [netclj.NetClj :as netclj])
  (:import [system Console Environment]))

(defn- assert-equals [what expected actual]
  (when-not (= expected actual)
    (throw (AssertionError. (str what ": expected " expected ", was " actual)))))

(defn- new-list-of [n]
  (gs/new-list system.Object (repeatedly n #(system.Object.))))

(defn- drain
  "The number of the elements left in the iterator, with one hasNext for each next, as a Java for-each does."
  [^java.util.Iterator it]
  (loop [n 0]
    (if (.hasNext it)
      (do (.next it) (recur (inc n)))
      n)))

(defn- test-one-hasnext-for-each-next []
  (let [^java.util.Iterator it (.iterator ^Iterable (new-list-of 3))]
    (assert-equals "elements with one hasNext for each next" 3 (drain it))))

;; The contract of Iterator: hasNext does not move the iterator. Clojure builds a sequence with two
;; calls of hasNext before the first next (RT.chunkIteratorSeq), so an iterator whose hasNext advances
;; would lose the first element.
(defn- test-hasnext-does-not-move-the-iterator []
  (let [^java.util.Iterator it (.iterator ^Iterable (new-list-of 3))]
    (.hasNext it)
    (.hasNext it)
    (assert-equals "elements after two hasNext" 3 (drain it))))

(defn -main [& args]
  (netclj/init args)
  (try
    (test-one-hasnext-for-each-next)
    (test-hasnext-does-not-move-the-iterator)
    (Console/WriteLine "Exiting with success")
    (Environment/Exit 0)
    (catch Throwable tre
      (.printStackTrace tre)
      (System/exit -1))))
