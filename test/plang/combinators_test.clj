(ns plang.combinators-test
  (:require [clojure.test :refer [deftest is testing]]
            [plang.combinators :as c]))

(deftest char-test
  (is (= [\p "ato"] ((c/p-char \p) "pato")))
  (is (= {:erro "esperava \\p" :pos 0} ((c/p-char \p) "gato")))
  (is (not (c/success? ((c/p-char \p) "")))))

(deftest string-test
  (is (= ["definir" " texto"] ((c/p-string "definir") "definir texto")))
  (is (= 0 (:pos ((c/p-string "abc") "ab"))))
  (is (= ["" "abc"] ((c/p-string "") "abc"))))

(deftest regex-test
  (is (= ["123" "abc"] ((c/p-regex #"[0-9]+") "123abc")))
  (is (not (c/success? ((c/p-regex #"[0-9]+") "abc123"))))
  (is (= ["ab" "c"] ((c/p-regex #"(a)(b)") "abc"))))

(deftest alternatives-test
  (is (= ["a" "bc"] ((c/p-or (c/p-string "a") (c/p-string "ab")) "abc")))
  (is (= ["ab" "c"] ((c/p-or (c/p-string "ab") (c/p-string "a")) "abc")))
  (is (= ["b" ""] ((c/p-or (c/p-string "a") (c/p-string "b")) "b")))
  (is (= ["ab" ""] ((c/p-or (c/p-seq (c/p-char \a) (c/p-char \x))
                            (c/p-string "ab")) "ab")))
  (is (= 2 (:pos ((c/p-or (c/p-seq (c/p-string "ab") (c/p-char \x))
                         (c/p-char \z)) "abc")))))

(deftest sequence-test
  (is (= [["a" "b"] "c"] ((c/p-seq (c/p-string "a") (c/p-string "b")) "abc")))
  (is (= {:erro "esperava \\b" :pos 1}
         ((c/p-seq (c/p-char \a) (c/p-char \b)) "ac")))
  (is (= [[] "abc"] ((c/p-seq) "abc"))))

(deftest many-test
  (is (= [[\p \p \p] "a"] ((c/p-many (c/p-char \p)) "pppa")))
  (is (= [[] "a"] ((c/p-many (c/p-char \p)) "a")))
  (is (= [[] ""] ((c/p-many (c/p-char \p)) "")))
  (is (= 3 (:pos ((c/p-many (c/p-seq (c/p-char \a) (c/p-char \b))) "abac"))))
  (is (true? (:fatal? ((c/p-many (c/p-string "")) "abc")))))

(deftest optional-test
  (is (= ["=" "10"] ((c/p-optional (c/p-string "=")) "=10")))
  (is (= [nil ";"] ((c/p-optional (c/p-string "=")) ";")))
  (is (= 1 (:pos ((c/p-optional (c/p-seq (c/p-char \=) (c/p-char \1))) "=x")))))

(deftest mapping-test
  (is (= [3 "abc"] ((c/p-map count (c/p-string "123")) "123abc")))
  (is (= [false "!"] ((c/p-map (constantly false) (c/p-string "falso")) "falso!")))
  (is (= [nil "!"] ((c/p-map (constantly nil) (c/p-string "falso")) "falso!")))
  (is (= 0 (:pos ((c/p-map count (c/p-string "123")) "abc")))))

(deftest many1-test
  (is (= [[\a \a] "b"] ((c/p-many1 (c/p-char \a)) "aab")))
  (is (= 0 (:pos ((c/p-many1 (c/p-char \a)) "b")))))

(deftest spaces-test
  (is (= [" \t\n" "pato"] (c/p-spaces " \t\npato")))
  (is (= ["" "pato"] (c/p-spaces "pato")))
  (is (= ["texto" "x"] ((c/p-token (c/p-string "texto")) "texto \n x"))))

(deftest keyword-test
  (is (= ["se" "("] ((c/p-keyword "se") "se(")))
  (is (not (c/success? ((c/p-keyword "se") "senao"))))
  (is (not (c/success? ((c/p-keyword "se") "secreto")))))

(deftest eof-test
  (is (= [nil ""] (c/p-eof "")))
  (is (= 0 (:pos (c/p-eof "x"))))
  (is (= ["a" ""] (c/parse-all (c/p-token (c/p-string "a")) "  a \n")))
  (is (= 4 (:pos (c/parse-all (c/p-token (c/p-string "a")) "  a x")))))
