(ns plang.test-runner
  (:require [clojure.test :as t]
            [plang.combinators-test]
            [plang.tokens-test]))

(defn -main [& _]
  (let [{:keys [fail error]} (t/run-tests 'plang.combinators-test
                                          'plang.tokens-test)]
    (when (pos? (+ fail error))
      (System/exit 1))))
