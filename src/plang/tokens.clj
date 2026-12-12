(ns plang.tokens
  (:require [clojure.string :as str]
            [plang.combinators :as c]))

(def reserved
  ["definir" "texto" "regra" "numero" "booleano"
   "traduzir" "com" "mostrar" "ler" "se" "senao"
   "enquanto" "verdadeiro" "falso"])

(defn- kw [word]
  (c/p-token (c/p-keyword word)))

(defn- symbol-token [text]
  (c/p-token (c/p-string text)))

(def C_DEF (kw "definir"))
(def C_TEXT (kw "texto"))
(def C_REGRA (kw "regra"))
(def C_NUMERO (kw "numero"))
(def C_BOOL (kw "booleano"))
(def C_TRADUZIR (kw "traduzir"))
(def C_USA (kw "com"))
(def C_MOSTRAR (kw "mostrar"))
(def C_LER (kw "ler"))
(def C_SE (kw "se"))
(def C_SENAO (kw "senao"))
(def C_ENQUANTO (kw "enquanto"))

(def BOOLEANO
  (c/p-or (kw "verdadeiro") (kw "falso")))

(def CONSOANTE
  (c/p-token
    (c/p-regex #"'[bcdfghjklmnpqrstvwxyzBCDFGHJKLMNPQRSTVWXYZ]'" "consoante")))

(def NUMERO
  (c/p-token (c/p-regex #"[0-9]+" "número")))

(def STRING
  (c/p-token (c/p-regex #"\"[^\"\n]*\"" "texto entre aspas")))

(def ID
  (let [words (str/join "|" reserved)
        pattern (re-pattern
                  (str "(?!(?:" words ")(?![a-zA-Z0-9_]))"
                       "[a-zA-Z_][a-zA-Z0-9_]*"))]
    (c/p-token (c/p-regex pattern "identificador"))))

(def ATRIB
  (c/p-token (c/p-regex #"=(?!=)" "'='")))

(def OP_MAIS (symbol-token "+"))
(def OP_IGUAL (symbol-token "=="))
(def OP_DIFERENTE (symbol-token "!="))
(def D_PTVIRGULA (symbol-token ";"))
(def LPAR (symbol-token "("))
(def RPAR (symbol-token ")"))
(def LCHAVE (symbol-token "{"))
(def RCHAVE (symbol-token "}"))
