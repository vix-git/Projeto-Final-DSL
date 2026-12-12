(ns plang.parser
  "Parser funcional da P-Lang. ASTs têm posições absolutas; erros internos,
  posições relativas, deslocadas exclusivamente pelos combinadores."
  (:require [plang.combinators :as c]
            [plang.tokens :as t]))

(declare expressao chamada-traduzir comando lista-comandos bloco)

(defn- regra [f contexto]
  (fn [s] (f contexto s)))

(defn- posicao [contexto s]
  (- (:tamanho-fonte contexto) (count s)))

(defn- no [contexto construir parser s]
  ((c/p-map #(assoc (construir %) :pos (posicao contexto s)) parser) s))

(defn tipo [_ s]
  ((c/p-map keyword (c/p-or t/C_TEXT t/C_REGRA t/C_NUMERO t/C_BOOL)) s))

(defn- literal-de [contexto tipo-dado converter token s]
  (no contexto #(hash-map :no :literal :tipo tipo-dado :valor (converter %)) token s))

(defn literal-texto [contexto s]
  (literal-de contexto :texto #(subs % 1 (dec (count %))) t/STRING s))

(defn literal-consoante [contexto s]
  (literal-de contexto :consoante #(nth % 1) t/CONSOANTE s))

(defn literal-numero [contexto s]
  (literal-de contexto :numero bigint t/NUMERO s))

(defn literal-booleano [contexto s]
  (literal-de contexto :booleano #(= % "verdadeiro") t/BOOLEANO s))

(defn literal [contexto s]
  ((apply c/p-or (map #(regra % contexto)
                     [literal-texto literal-consoante literal-numero literal-booleano])) s))

(defn identificador [contexto s]
  (no contexto #(hash-map :no :identificador :nome %) t/ID s))

(defn argumento-texto [contexto s]
  ((c/p-or (regra literal-texto contexto)
           (regra identificador contexto)
           (regra chamada-traduzir contexto)) s))

(defn chamada-traduzir [contexto s]
  (no contexto
      (fn [[_ _ argumento _ consoante _]]
        {:no :traduzir :argumento argumento :consoante consoante})
      (c/p-seq t/C_TRADUZIR t/LPAR (regra argumento-texto contexto)
               t/C_USA (regra literal-consoante contexto) t/RPAR) s))

(defn fator [contexto s]
  ((c/p-or (regra literal contexto)
           (regra identificador contexto)
           (regra chamada-traduzir contexto)
           (c/p-map second (c/p-seq t/LPAR (regra expressao contexto) t/RPAR))) s))

(defn termo [contexto s]
  (fator contexto s))

(defn- binaria [operador esquerda direita pos]
  {:no :binaria :operador operador :esquerda esquerda :direita direita :pos pos})

(defn expressao-aditiva [contexto s]
  ((c/p-map
    (fn [[primeiro pares]]
      (reduce (fn [esquerda [operador direita]]
                (binaria operador esquerda direita (posicao contexto s)))
              primeiro pares))
    (c/p-seq (regra termo contexto)
             (c/p-many (c/p-seq t/OP_MAIS (regra termo contexto))))) s))

(defn expressao [contexto s]
  ((c/p-map
    (fn [[esquerda comparacao]]
      (if comparacao
        (binaria (first comparacao) esquerda (second comparacao) (posicao contexto s))
        esquerda))
    (c/p-seq (regra expressao-aditiva contexto)
             (c/p-optional
              (c/p-seq (c/p-or t/OP_IGUAL t/OP_DIFERENTE)
                       (regra expressao-aditiva contexto))))) s))

(defn declaracao [contexto s]
  (no contexto
      (fn [[_ tipo-dado nome inicializacao _]]
        {:no :declaracao :tipo-dado tipo-dado :nome nome
         :expressao (when inicializacao (second inicializacao))})
      (c/p-seq t/C_DEF (regra tipo contexto) t/ID
               (c/p-optional (c/p-seq t/ATRIB (regra expressao contexto)))
               t/D_PTVIRGULA) s))

(defn atribuicao [contexto s]
  (no contexto
      (fn [[nome _ valor _]] {:no :atribuicao :nome nome :expressao valor})
      (c/p-seq t/ID t/ATRIB (regra expressao contexto) t/D_PTVIRGULA) s))

(defn comando-mostrar [contexto s]
  (no contexto
      (fn [[_ _ valor _ _]] {:no :mostrar :expressao valor})
      (c/p-seq t/C_MOSTRAR t/LPAR (regra expressao contexto) t/RPAR t/D_PTVIRGULA) s))

(defn comando-ler [contexto s]
  (no contexto
      (fn [[_ _ nome _ _]] {:no :ler :nome nome})
      (c/p-seq t/C_LER t/LPAR t/ID t/RPAR t/D_PTVIRGULA) s))

(defn bloco [contexto s]
  (no contexto
      (fn [[_ comandos _]] {:no :bloco :comandos comandos})
      (c/p-seq t/LCHAVE (c/p-many (regra comando contexto)) t/RCHAVE) s))

(defn comando-se [contexto s]
  (no contexto
      (fn [[_ _ condicao _ entao alternativa]]
        {:no :se :condicao condicao :entao entao
         :senao (when alternativa (second alternativa))})
      (c/p-seq t/C_SE t/LPAR (regra expressao contexto) t/RPAR (regra bloco contexto)
               (c/p-optional (c/p-seq t/C_SENAO (regra bloco contexto)))) s))

(defn comando-enquanto [contexto s]
  (no contexto
      (fn [[_ _ condicao _ corpo]] {:no :enquanto :condicao condicao :corpo corpo})
      (c/p-seq t/C_ENQUANTO t/LPAR (regra expressao contexto) t/RPAR
               (regra bloco contexto)) s))

(defn comando [contexto s]
  ((apply c/p-or (map #(regra % contexto)
                     [declaracao atribuicao comando-se comando-enquanto
                      comando-mostrar comando-ler])) s))

(defn lista-comandos [contexto s]
  ((c/p-many1 (regra comando contexto)) s))

(defn programa [contexto s]
  (no contexto #(hash-map :no :programa :comandos %) (regra lista-comandos contexto) s))

(defn parse
  "Recebe código completo e retorna [ast \"\"] ou {:erro mensagem :pos indice}.
  O contexto é local e imutável; nenhuma verificação semântica é executada."
  [codigo]
  (c/parse-all (regra programa {:tamanho-fonte (count codigo)}) codigo))
