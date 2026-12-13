(ns plang.interpreter-test
  (:require [clojure.test :refer [deftest is]]
            [plang.parser :as p]
            [plang.type-checker :as tc]
            [plang.interpreter :refer [interpretar]]
            [plang.phonetics :refer [traduzir]]))

(defn- executar [codigo entradas]
  (let [resultado (p/parse codigo)
        ast (first resultado)]
    (when (and (is (vector? resultado) (pr-str resultado))
               (is (empty? (tc/check ast {}))))
      (interpretar ast entradas))))

(deftest exemplos
  (let [exemplo (fn [nome entradas]
                  (executar (slurp (str "examples/" nome ".plang")) entradas))]
    (is (= {"palavra" "casa" "codificada" "capasapa" "tentativas" 3 "acertou" false}
           (:ambiente (exemplo "01-declaracoes" []))))
    (is (= {:ambiente {"resposta" "casa"} :entradas ["extra"] :saidas ["Tradução: cagasaga"]}
           (exemplo "02-entrada-saida-concatenacao" ["casa" "extra"])))
    (is (= ["capasapa" "Outra rodada" "Outra rodada"]
           (:saidas (exemplo "03-condicao-repeticao" []))))
    (is (= ["bozopozolazapaza"] (:saidas (exemplo "04-traducao-aninhada" []))))))

(deftest fonetica
  (is (= "CAPA" (traduzir "CA" \p)))
  (is (= "CAPASAPA, bopolapa!" (traduzir "CASA, bola!" \P)))
  (is (= "pãopão capafépé" (traduzir "pão café" \p)))
  (is (= "" (traduzir "" \g))))

(deftest escopos
  (is (= {:ambiente {"x" 1 "y" 3} :saidas [false 1 3 true] :entradas []}
         (executar "definir numero x = 1; definir numero y;
                    se (verdadeiro) { definir booleano x = falso; mostrar(x); y = 1 + 2; }
                    senao { y = 0; } mostrar(x); mostrar(y); mostrar(x != y);" [])))
  (is (= [5000] (:saidas (executar "definir numero x = 0;
                   enquanto (x != 5000) { x = x + 1; } mostrar(x);" [])))))

(deftest falha-de-entrada
  (doseq [entradas [[] [123]]]
    (let [resultado (executar "definir texto x; enquanto (verdadeiro) { ler(x); } mostrar(1);" entradas)]
      (is (string? (:erro resultado)))
      (is (= 41 (:pos resultado)))
      (is (empty? (:saidas resultado))))))
