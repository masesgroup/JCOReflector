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

(ns generics.DelegateLambdas
  "Delegates created from functions of the language."
  (:gen-class)
  (:require [generics.GenericSupport :as gs])
  (:import [org.mases.jcobridge.netreflection IJCOBridgeReflected JCOReflector]
           [system Action_1 Action_1$Lambda Comparison_1 Comparison_1$Lambda Console Environment Func_2 Func_2$Lambda Int32]
           [system.collections.generic IEnumerable_1 IEnumerable_1Implementation List_1]
           [system.linq Enumerable]))

(defn- check [condition ^String message]
  (when-not condition
    (throw (AssertionError. message))))

(defn- test-lambdas []
  (let [^List_1 lst (gs/new-generic List_1 [system.Int32])
        _ (doseq [i [1 2 3]]
            (.Add lst ^IJCOBridgeReflected (Int32/valueOf i)))
        ^Func_2 greater-than-one (Func_2/of Int32 system.Boolean
                                            (reify Func_2$Lambda
                                              (Invoke [_ value]
                                                (system.Boolean/valueOf (> (.getValue ^Int32 value) 1)))))
        ^IEnumerable_1 source (IEnumerable_1Implementation. (.getJCOInstance lst))
        total (Enumerable/Count ^IEnumerable_1 (Enumerable/Where source greater-than-one))]
    (check (= 2 total) (str "Func: " total))

    (.Sort lst ^Comparison_1 (Comparison_1/of Int32 (reify Comparison_1$Lambda
                                                      (Invoke [_ x y]
                                                        (Integer/compare (.getValue ^Int32 y) (.getValue ^Int32 x))))))
    (check (= 3 (.getValue ^Int32 (aget ^objects (.ToArray lst) 0))) "Comparison")

    (let [sum (atom 0)]
      (.ForEach lst ^Action_1 (Action_1/of Int32 (reify Action_1$Lambda
                                                   (Invoke [_ value]
                                                     (swap! sum + (.getValue ^Int32 value))))))
      (check (= 6 @sum) (str "Action: " @sum)))))

(defn -main [& args]
  (JCOReflector/init (into-array String args))
  (try
    (test-lambdas)
    (Console/WriteLine "Exiting with success")
    (Environment/Exit 0)
    (catch Throwable tre
      (.printStackTrace tre)
      (System/exit -1))))
