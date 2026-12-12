(ns plang.combinators
  (:require [clojure.string :as str]))

(defn failure [message pos]
  {:erro message :pos pos})

(defn success? [result]
  (vector? result))

(defn- shift-error [result offset]
  (update result :pos + offset))

(defn p-char [c]
  (fn [s]
    (if (= (first s) c)
      [c (subs s 1)]
      (failure (str "esperava " (pr-str c)) 0))))

(defn p-string [text]
  (fn [s]
    (if (str/starts-with? s text)
      [text (subs s (count text))]
      (failure (str "esperava " (pr-str text)) 0))))

(defn p-regex
  ([pattern] (p-regex pattern (str pattern)))
  ([pattern label]
   (let [anchored (re-pattern (str "\\A(?:" pattern ")"))]
     (fn [s]
       (if-let [match (re-find anchored s)]
         (let [value (if (vector? match) (first match) match)]
           [value (subs s (count value))])
         (failure (str "esperava " label) 0))))))

(defn p-or [& parsers]
  (fn [s]
    (or
      (reduce (fn [best p]
                (let [result (p s)]
                  (cond
                    (success? result) (reduced result)
                    (:fatal? result) (reduced result)
                    (or (nil? best) (> (:pos result) (:pos best))) result
                    :else best)))
              nil parsers)
      (failure "nenhuma alternativa reconhecida" 0))))

(defn p-seq [& parsers]
  (fn [s]
    (letfn [(step [ps values remaining]
              (if (empty? ps)
                [values remaining]
                (let [result ((first ps) remaining)]
                  (if (success? result)
                    (let [[value rest-input] result]
                      (recur (rest ps) (conj values value) rest-input))
                    (shift-error result (- (count s) (count remaining)))))))]
      (step parsers [] s))))

(defn p-many [p]
  (fn [s]
    (letfn [(step [values remaining]
              (let [result (p remaining)
                    offset (- (count s) (count remaining))]
                (cond
                  (success? result)
                  (let [[value rest-input] result]
                    (if (= remaining rest-input)
                      (assoc (failure "p-many: parser sem consumo" offset)
                             :fatal? true)
                      (recur (conj values value) rest-input)))

                  (or (:fatal? result) (pos? (:pos result)))
                  (shift-error result offset)

                  :else [values remaining])))]
      (step [] s))))

(defn p-optional [p]
  (fn [s]
    (let [result (p s)]
      (if (or (success? result) (:fatal? result) (pos? (:pos result)))
        result
        [nil s]))))

(defn p-map [f p]
  (fn [s]
    (let [result (p s)]
      (if (success? result)
        (let [[value remaining] result]
          [(f value) remaining])
        result))))

(defn p-many1 [p]
  (p-map (fn [[head tail]] (into [head] tail))
         (p-seq p (p-many p))))

(def p-spaces
  (p-regex #"[ \t\r\n\f]*" "espaços"))

(defn p-token [p]
  (p-map first (p-seq p p-spaces)))

(defn p-keyword [word]
  (p-regex
    (re-pattern (str (java.util.regex.Pattern/quote word)
                     "(?![a-zA-Z0-9_])"))
    (pr-str word)))

(defn p-eof [s]
  (if (empty? s)
    [nil s]
    (failure "esperava fim da entrada" 0)))

(defn parse-all [p s]
  ((p-map second (p-seq p-spaces p p-eof)) s))
