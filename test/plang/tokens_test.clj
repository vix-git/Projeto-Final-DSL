(ns plang.tokens-test
  (:require [clojure.test :refer [deftest is]]
            [plang.combinators :as c]
            [plang.tokens :as t]))

(deftest keywords-test
  (is (= ["definir" "texto"] (t/C_DEF "definir texto")))
  (is (= ["senao" "{"] (t/C_SENAO "senao {")))
  (is (not (c/success? (t/C_SE "senao"))))
  (is (= ["falso" ";"] (t/BOOLEANO "falso;")))
  (is (not (c/success? (t/BOOLEANO "falso2")))))

(deftest literals-test
  (is (= ["123" ";"] (t/NUMERO "123;")))
  (is (not (c/success? (t/NUMERO "-1"))))
  (is (= ["\"casa azul\"" ";"] (t/STRING "\"casa azul\" ;")))
  (is (= ["\"\"" ""] (t/STRING "\"\"")))
  (is (not (c/success? (t/STRING "\"casa"))))
  (is (not (c/success? (t/STRING "\"a\nb\""))))
  (is (= ["'p'" ")"] (t/CONSOANTE "'p')")))
  (is (= ["'Z'" ""] (t/CONSOANTE "'Z'")))
  (is (not (c/success? (t/CONSOANTE "'a'"))))
  (is (not (c/success? (t/CONSOANTE "'pp'")))))

(deftest id-test
  (is (= ["palavra_2" "="] (t/ID "palavra_2 =")))
  (is (= ["secreto" ";"] (t/ID "secreto;")))
  (is (not (c/success? (t/ID "traduzir("))))
  (is (not (c/success? (t/ID "2palavra")))))

(deftest operators-test
  (is (= ["==" "0"] (t/OP_IGUAL "== 0")))
  (is (not (c/success? (t/ATRIB "== 0"))))
  (is (= ["=" "0"] (t/ATRIB "= 0")))
  (is (= ["!=" "3"] (t/OP_DIFERENTE "!= 3"))))

(deftest composition-test
  (let [declaration (c/p-seq t/C_DEF t/C_TEXT t/ID
                             t/ATRIB t/STRING t/D_PTVIRGULA)]
    (is (= [["definir" "texto" "palavra" "=" "\"casa\"" ";"] ""]
           (c/parse-all declaration "definir texto palavra = \"casa\";")))
    (is (= 30 (:pos (c/parse-all declaration "definir texto palavra = \"casa\""))))
    (is (= 24 (:pos (c/parse-all declaration "definir texto palavra = 123;"))))))
