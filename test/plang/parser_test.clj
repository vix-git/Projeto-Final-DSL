(ns plang.parser-test
  (:require [clojure.test :refer [deftest is testing]]
            [clojure.walk :as walk]
            [plang.combinators :as c]
            [plang.parser :as p]))

(defn- ast [codigo]
  (first (p/parse codigo)))

(defn- expressao [codigo]
  (:expressao (first (:comandos (ast (str "mostrar(" codigo ");"))))))

(defn- sem-posicoes [arvore]
  (walk/postwalk #(if (map? %) (dissoc % :pos) %) arvore))

(def exemplos-fase1
  ["definir texto palavra = \"casa\";
    definir regra codificada = traduzir(palavra com 'p');
    definir numero tentativas = 3;
    definir booleano acertou = falso;"
   "definir texto resposta;
    ler(resposta);
    mostrar(\"Tradução: \" + traduzir(resposta com 'g'));"
   "definir numero contador = 0;
    enquanto (contador != 3) {
      se (contador == 0) {
        mostrar(traduzir(\"casa\" com 'p'));
      } senao {
        mostrar(\"Outra rodada\");
      }
      contador = contador + 1;
    }"
   "definir regra dupla = traduzir(traduzir(\"bola\" com 'p') com 'z');
    mostrar(dupla);"])

(deftest exemplos-originais-test
  (doseq [[codigo quantidade] (map vector exemplos-fase1 [4 3 2 2])]
    (let [resultado (p/parse codigo)]
      (is (c/success? resultado))
      (is (= "" (second resultado)))
      (is (= quantidade (count (:comandos (first resultado))))))))

(deftest literais-test
  (doseq [[codigo tipo valor] [["\"casa azul\"" :texto "casa azul"]
                              ["\"\"" :texto ""]
                              ["\"ação 😀\"" :texto "ação 😀"]
                              ["'Z'" :consoante \Z]
                              ["0" :numero 0N]
                              ["007" :numero 7N]
                              ["999999999999999999999999999999" :numero
                               999999999999999999999999999999N]
                              ["verdadeiro" :booleano true]
                              ["falso" :booleano false]]]
    (is (= {:no :literal :tipo tipo :valor valor :pos 8} (expressao codigo)))))

(deftest declaracoes-test
  (doseq [tipo ["texto" "regra" "numero" "booleano"]]
    (is (= {:no :declaracao :tipo-dado (keyword tipo) :nome "x" :expressao nil :pos 0}
           (first (:comandos (ast (str "definir " tipo " x;")))))))
  (is (= {:no :programa :pos 0
          :comandos [{:no :declaracao :tipo-dado :texto :nome "palavra" :pos 0
                      :expressao {:no :literal :tipo :texto :valor "casa" :pos 24}}]}
         (ast "definir texto palavra = \"casa\";"))))

(deftest comandos-simples-test
  (is (= [{:no :atribuicao :nome "x" :expressao {:no :literal :tipo :numero :valor 1N}}
          {:no :ler :nome "x"}
          {:no :mostrar :expressao {:no :identificador :nome "x"}}]
         (:comandos (sem-posicoes (ast "x = 1; ler(x); mostrar(x);"))))))

(deftest adicao-associativa-test
  (is (= {:no :binaria :operador "+"
          :esquerda {:no :binaria :operador "+"
                     :esquerda {:no :literal :tipo :numero :valor 1N}
                     :direita {:no :literal :tipo :numero :valor 2N}}
          :direita {:no :literal :tipo :numero :valor 3N}}
         (sem-posicoes (expressao "1 + 2 + 3")))))

(deftest precedencia-e-parenteses-test
  (doseq [operador ["==" "!="]]
    (let [expr (expressao (str "1 + 2 " operador " 3 + 4"))]
      (is (= operador (:operador expr)))
      (is (= "+" (get-in expr [:esquerda :operador])))
      (is (= "+" (get-in expr [:direita :operador])))))
  (let [expr (expressao "1 + (2 + 3)")]
    (is (= 1N (get-in expr [:esquerda :valor])))
    (is (= "+" (get-in expr [:direita :operador]))))
  (is (= :binaria (:no (expressao "(1 == 2) == falso")))))

(deftest traducao-test
  (let [expr (expressao "traduzir(traduzir(\"bola\" com 'p') com 'z')")]
    (is (= {:no :traduzir
            :argumento {:no :traduzir
                        :argumento {:no :literal :tipo :texto :valor "bola"}
                        :consoante {:no :literal :tipo :consoante :valor \p}}
            :consoante {:no :literal :tipo :consoante :valor \z}}
           (sem-posicoes expr))))
  (is (= {:no :identificador :nome "palavra"}
         (sem-posicoes (:argumento (expressao "traduzir(palavra com 'p')"))))))

(deftest blocos-e-controle-test
  (is (= {:no :se :condicao {:no :literal :tipo :booleano :valor true}
          :entao {:no :bloco :comandos []} :senao nil}
         (sem-posicoes (first (:comandos (ast "se (verdadeiro) {}"))))))
  (is (= {:no :bloco :comandos []}
         (sem-posicoes (:senao (first (:comandos (ast "se (falso) {} senao {}")))))))
  (let [cmd (first (:comandos (ast "enquanto (verdadeiro) { se (falso) {} senao { ler(x); } }")))]
    (is (= :enquanto (:no cmd)))
    (is (= :bloco (get-in cmd [:corpo :no])))
    (is (= :se (get-in cmd [:corpo :comandos 0 :no])))
    (is (= :ler (get-in cmd [:corpo :comandos 0 :senao :comandos 0 :no])))))

(deftest posicoes-absolutas-test
  (let [codigo " \n mostrar(\"😀\");\n se (falso) { ler(x); } senao {}"
        arvore (ast codigo)
        [mostrar condicional] (:comandos arvore)]
    (is (= 3 (:pos arvore) (:pos mostrar)))
    (is (= (.indexOf codigo "\"😀\"") (get-in mostrar [:expressao :pos])))
    (is (= (.indexOf codigo "se (") (:pos condicional)))
    (is (= (.indexOf codigo "falso") (get-in condicional [:condicao :pos])))
    (is (= (.indexOf codigo "{ ler") (get-in condicional [:entao :pos])))
    (is (= (.indexOf codigo "ler") (get-in condicional [:entao :comandos 0 :pos])))
    (is (= (.lastIndexOf codigo "{") (get-in condicional [:senao :pos]))))
  (let [codigo "mostrar(traduzir(\"casa\" com 'p') + x == falso);"
        expr (:expressao (first (:comandos (ast codigo))))]
    (is (= 8 (:pos expr) (get-in expr [:esquerda :pos])
           (get-in expr [:esquerda :esquerda :pos])))
    (is (= (.indexOf codigo "'p'") (get-in expr [:esquerda :esquerda :consoante :pos])))
    (is (= (.indexOf codigo "x") (get-in expr [:esquerda :direita :pos]))))
  (doseq [codigo exemplos-fase1
          valor (tree-seq coll? seq (ast codigo))
          :when (and (map? valor) (:no valor))]
    (is (and (integer? (:pos valor)) (<= 0 (:pos valor)) (< (:pos valor) (count codigo))))))

(deftest erros-posicionais-test
  (doseq [[codigo esperado pos]
          [["definir texto palavra = \"casa\"" "esperava \";\"" 30]
           ["mostrar(\"casa\";" "esperava \")\"" 14]
           ["se (verdadeiro) {" "esperava \"}\"" 17]
           ["mostrar(\"casa\"); @" "esperava fim da entrada" 17]
           [" \n mostrar(\"😀\");\n ler(x;" "esperava \")\"" 24]
           ["se (falso) {} senao" "esperava \"{\"" 19]]]
    (testing codigo
      (is (= {:erro esperado :pos pos} (p/parse codigo))))))

(deftest construcoes-incompletas-test
  (doseq [[codigo marcador] [["definir texto x = ;" ";"]
                             ["mostrar(1 + );" ")"]
                             ["mostrar(1 == );" ")"]
                             ["mostrar(traduzir(\"x\" com ));" "))"]
                             ["se (falso) {} senao mostrar(1);" "mostrar"]
                             ["mostrar(1); definir numero x = ;" ";"]]]
    (testing codigo
      (let [resultado (p/parse codigo)]
        (is (not (c/success? resultado)))
        (is (= (.lastIndexOf codigo marcador) (:pos resultado)))))))

(deftest sintaxes-invalidas-test
  (doseq [codigo ["" " \n\t" "{}" "mostrar(1 == 2 == 3);"
                  "mostrar(traduzir(\"casa\" com 'a'));"
                  "mostrar(traduzir(\"casa\", com 'p'));"
                  "mostrar(traduzir(1 com 'p'));"
                  "mostrar(traduzir(verdadeiro com 'p'));"
                  "mostrar(traduzir((\"casa\") com 'p'));"
                  "mostrar(traduzir(\"a\" + \"b\" com 'p'));"
                  "definir texto se;" "ler(1);" "x == 1;"
                  "mostrar(-1);" "mostrar(\"a\nb\");" "senao {}"]]
    (testing codigo
      (let [resultado (p/parse codigo)]
        (is (not (c/success? resultado)))
        (is (string? (:erro resultado)))
        (is (<= 0 (:pos resultado) (count codigo)))))))

(deftest sintaxe-independente-de-tipos-test
  (doseq [codigo ["definir numero n = \"casa\";"
                  "mostrar(nao_declarada);" "x = verdadeiro + 1;"
                  "se (42) {}" "mostrar('p' != 1);"
                  "definir texto x; definir numero x;"]]
    (is (c/success? (p/parse codigo)))))

(deftest espacos-e-isolamento-test
  (is (= :programa (:no (ast "\t\r\n\fmostrar ( \"casa azul\" ) ; \n"))))
  (is (= "casa azul" (:valor (expressao "\"casa azul\""))))
  (is (= 8 (:pos (expressao "x"))))
  (p/parse "                    mostrar(1);")
  (is (= 8 (:pos (expressao "x")))))
