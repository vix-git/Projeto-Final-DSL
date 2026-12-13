(ns plang.interpreter
  (:require [plang.phonetics :as f]))

(defn- avaliar [env {:keys [no valor nome argumento consoante operador esquerda direita]}]
  (case no
    :literal valor
    :identificador (get env nome)
    :traduzir (f/traduzir (avaliar env argumento) (:valor consoante))
    :binaria (let [a (avaliar env esquerda)
                   b (avaliar env direita)]
               (case operador
                 "+" (if (number? a) (+ a b) (str a b))
                 "==" (= a b)
                 "!=" (not= a b)))))

(declare executar)

(defn- comandos [estado ast]
  (reduce (fn [atual cmd]
            (let [novo (executar atual cmd)]
              (if (:erro novo) (reduced novo) novo)))
          estado (:comandos ast)))

(defn- bloco [{:keys [ambiente locais] :as estado} ast]
  (let [final (comandos (assoc estado :locais #{}) ast)]
    (assoc final :locais locais
           :ambiente (merge (select-keys (:ambiente final) (keys ambiente))
                            (select-keys ambiente (:locais final))))))

(defn- executar [{:keys [ambiente entradas] :as estado}
                 {:keys [no nome expressao condicao entao senao corpo pos] :as cmd}]
  (case no
    :declaracao (-> estado
                    (update :locais conj nome)
                    (assoc-in [:ambiente nome] (when expressao (avaliar ambiente expressao))))
    :atribuicao (assoc-in estado [:ambiente nome] (avaliar ambiente expressao))
    :mostrar (update estado :saidas conj (avaliar ambiente expressao))
    :ler (if (string? (first entradas))
           (-> estado
               (assoc-in [:ambiente nome] (first entradas))
               (update :entradas subvec 1))
           (assoc estado :erro (if (empty? entradas) "Entrada esgotada" "ler espera texto") :pos pos))
    :se (bloco estado (if (avaliar ambiente condicao) entao senao))
    :enquanto (if (avaliar ambiente condicao)
                (let [novo (bloco estado corpo)]
                  (if (:erro novo) novo (recur novo cmd)))
                estado)))

(defn interpretar
  "Executa uma AST aprovada por (check ast {}). Entradas são textos em ordem de leitura."
  [ast entradas]
  (dissoc (comandos {:ambiente {} :locais #{} :entradas (vec entradas) :saidas []} ast)
          :locais))
