(ns plang.type-checker-test
  (:require [clojure.test :refer [deftest is are]]
            [plang.parser :as p]
            [plang.type-checker :refer [check]]))

(defn- erros [codigo]
  (let [resultado (p/parse codigo)]
    (is (vector? resultado) (pr-str resultado))
    (check (first resultado) {})))

(deftest matriz
  (are [codigo] (empty? (erros codigo))
    "definir numero x = 1 + 2;"
    "definir texto x = \"a\" + \"b\";"
    "definir regra r = traduzir(\"a\" com 'p'); definir texto x = r + r;"
    "definir booleano b = 'p' != 'z'; mostrar(b == falso);"
    "definir texto x; ler(x); mostrar(x);")
  (are [codigo] (= 1 (count (erros codigo)))
    "definir numero n = \"casa\";"
    "definir numero n = 1; n = falso;"
    "definir numero n = 1; mostrar(traduzir(n com 'p'));"
    "mostrar(10 == \"10\");"
    "mostrar(10 + \"texto\");"
    "mostrar(traduzir(\"a\" com 'p') + \"b\");"
    "mostrar(verdadeiro + falso);"
    "se (1) {}"
    "enquanto (\"a\") {}"
    "definir numero n; ler(n);"
    "ler(x);"
    "x = 1;"
    "definir texto x; definir numero x;"))

(deftest diagnosticos
  (let [resultado (erros "mostrar(x + y); mostrar(z);")]
    (is (= [8 12 24] (map :pos resultado)))
    (is (every? #(re-find #"não declarada" (:erro %)) resultado)))
  (is (empty? (check (first (p/parse "mostrar(x + 1);")) {"x" :numero}))))

(deftest escopo-e-inicializacao
  (are [codigo] (= 1 (count (erros codigo)))
    "definir numero x; mostrar(x);"
    "se (verdadeiro) { definir numero x = 1; } mostrar(x);"
    "definir numero x; se (verdadeiro) { x = 1; } mostrar(x);"
    "definir numero x; enquanto (falso) { x = 1; } mostrar(x);"
    "definir numero x; se (falso) { definir numero x = 1; } senao { x = 2; } mostrar(x);")
  (is (empty? (erros "definir numero x; se (verdadeiro) { x = 1; } senao { x = 2; } mostrar(x);"))))
