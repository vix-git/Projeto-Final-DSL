(ns plang.test-runner
  (:require [clojure.test :as t]
            [plang.combinators-test]
            [plang.tokens-test]
            [plang.parser-test]
            [plang.type-checker-test]
            [plang.interpreter-test]))

(defn -main [& _]
  (let [{:keys [fail error]} (t/run-tests 'plang.combinators-test
                                          'plang.tokens-test
                                          'plang.parser-test
                                          'plang.type-checker-test
                                          'plang.interpreter-test)]
    (when (pos? (+ fail error))
      (System/exit 1))))
