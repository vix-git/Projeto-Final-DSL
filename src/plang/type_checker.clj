(ns plang.type-checker)

(def ^:private adicao
  {[:numero :numero] :numero
   [:texto :texto] :texto
   [:texto :regra] :texto
   [:regra :regra] :texto})

(defn- erro [no mensagem]
  {:erro mensagem :pos (:pos no)})

(defn- desconhecida [no]
  (erro no (str "Variável não declarada: " (:nome no))))

(defn- inferir
  "Retorna [tipo erros]. Um tipo desconhecido evita erros em cascata."
  [env {:keys [no nome argumento operador esquerda direita] :as expr}]
  (case no
    :literal [(:tipo expr) []]
    :identificador
    (if-let [v (get env nome)]
      (if (:inicializada? v)
        [(:tipo v) []]
        [nil [(erro expr (str "Variável sem inicialização: " nome))]])
      [nil [(desconhecida expr)]])

    :traduzir
    ;; A gramática já exige uma consoante literal após "com".
    (let [[tipo erros] (inferir env argumento)]
      (cond
        (nil? tipo) [nil erros]
        (#{:texto :regra} tipo) [:regra []]
        :else [nil [(erro argumento (str "traduzir espera texto ou regra, recebeu " (name tipo)))]]))

    :binaria
    (let [[a erros-a] (inferir env esquerda)
          [b erros-b] (inferir env direita)
          resultado (case operador
                      "+" (adicao [a b])
                      ("==" "!=") (when (= a b) :booleano))]
      (cond
        (or (nil? a) (nil? b)) [nil (into erros-a erros-b)]
        resultado [resultado []]
        :else [nil [(erro expr (str "Operação incompatível: " (name a) " " operador " " (name b)))]]))))

(declare verificar)

(defn- bloco [env ast]
  (let [{interno :env :keys [locais erros]}
        (reduce verificar {:env env :locais #{} :erros []} (:comandos ast))]
    ;; Restaura nomes sombreados e preserva atribuições a variáveis externas.
    [(merge (select-keys interno (keys env)) (select-keys env locais)) erros]))

(defn- controle [{:keys [env] :as estado} {:keys [no condicao entao senao corpo]}]
  (let [[tipo erros] (inferir env condicao)
        erros (cond-> erros
                (and tipo (not= tipo :booleano))
                (conj (erro condicao "A condição deve ser booleana")))
        [a erros-a] (bloco env (if (= no :se) entao corpo))
        [b erros-b] (bloco env senao)
        ;; O laço pode executar zero vezes. Sem senao, b é o ambiente original.
        garantidas (merge-with (fn [x y] (if (:inicializada? x) y x)) a b)]
    (-> estado
        (assoc :env garantidas)
        (update :erros into (concat erros erros-a erros-b)))))

(defn- verificar [{:keys [env locais] :as estado}
                  {:keys [no nome tipo-dado expressao] :as cmd}]
  (if (#{:se :enquanto} no)
    (controle estado cmd)
    (let [declaracao? (= no :declaracao)
          esperado (or tipo-dado (get-in env [nome :tipo]))
          [tipo erros] (case no
                         :ler [:texto []]
                         (if expressao (inferir env expressao) [nil []]))
          problema (cond
                     (and declaracao? (locais nome))
                     (erro cmd (str "Variável já declarada: " nome))
                     (and nome (nil? esperado)) (desconhecida cmd)
                     (and esperado tipo (not= esperado tipo))
                     (erro cmd (str nome " espera " (name esperado) ", recebeu " (name tipo))))
          estado (update estado :erros into (cond-> erros problema (conj problema)))]
      (cond
        (and declaracao? (not (locais nome)))
        (-> estado
            (update :locais conj nome)
            (assoc-in [:env nome] {:tipo esperado :inicializada? (some? expressao)}))

        (and nome tipo (nil? problema))
        (assoc-in estado [:env nome :inicializada?] true)

        :else estado))))

(defn check
  "Verifica o programa. env associa nomes a tipos de variáveis já inicializadas."
  [ast env]
  (let [inicial (into {} (map (fn [[nome tipo]] [nome {:tipo tipo :inicializada? true}]) env))]
    (:erros (reduce verificar {:env inicial :locais (set (keys env)) :erros []}
                    (:comandos ast)))))
