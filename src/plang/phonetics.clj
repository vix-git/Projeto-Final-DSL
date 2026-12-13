(ns plang.phonetics
  (:require [clojure.string :as str]))

(def ^:private nucleo #"[aeiouáàâãéêíóôõúüAEIOUÁÀÂÃÉÊÍÓÔÕÚÜ]+")

(defn traduzir
  "Repete cada grupo vocálico após a consoante, acompanhando a caixa da vogal."
  [texto consoante]
  (str/replace texto nucleo
               (fn [vogais]
                 (let [caixa (if (Character/isUpperCase ^char (first vogais))
                               str/upper-case str/lower-case)]
                   (str vogais (caixa (str consoante)) vogais)))))
