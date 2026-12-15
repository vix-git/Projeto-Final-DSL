;; Execute a partir da raiz: CLASSPATH=src clojure scripts/demo_video.clj
;; Toda interação fica neste roteiro externo; os módulos continuam puros.
(require '[clojure.pprint :refer [pprint]]
         '[plang.combinators :as c]
         '[plang.parser :as p]
         '[plang.type-checker :as tc]
         '[plang.interpreter :as i])

(defn demonstrar [arquivo entradas]
  (let [codigo (slurp (str "examples/video/" arquivo ".plang") :encoding "UTF-8")
        resultado (p/parse codigo)]
    (println "\n===" arquivo "===")
    (print codigo)
    (if-not (c/success? resultado)
      (do (println "Parser: erro de sintaxe; análise de tipos e execução não realizadas.")
          (pprint resultado))
      (let [[ast _] resultado
            erros (tc/check ast {})]
        (println "Parser: sucesso; entrada completamente consumida.")
        (if (seq erros)
          (do (println "Verificador: erro de tipo; execução não realizada.")
              (pprint erros))
          (do (println "Verificador: [] (sem erros).")
              (println "Entradas fornecidas:" (pr-str entradas))
              (println "Resultado do interpretador:")
              (pprint (i/interpretar ast entradas))))))))

(demonstrar "01-valido" ["casa"])
(demonstrar "02-erro-sintaxe" [])
(demonstrar "03-erro-tipo" [])
(println "\n=== 04-derivacao: AST real ===")
(pprint (first (p/parse (slurp "examples/video/04-derivacao.plang" :encoding "UTF-8"))))
