# P-Lang — Parser em programação funcional

> Projeto final de Paradigmas de Linguagens de Programação · IFRN — Campus Pau dos Ferros · Tecnologia em Análise e Desenvolvimento de Sistemas

A P-Lang é uma linguagem específica de domínio (DSL) voltada à manipulação fonética de palavras, inspirada na Língua do P e em atividades de consciência fonológica. Nesta segunda fase, o objetivo é reimplementar a gramática da primeira fase (Lark/Python) em Clojure, construindo o parser por composição de funções, sem geradores automáticos de parser.

Este repositório, no estado documentado aqui, contém a **biblioteca de combinadores e os tokens da P-Lang (Pessoa 1)**. Os próximos integrantes devem reaproveitar esses módulos para construir o parser, a AST, o verificador de tipos e o interpretador (ou a alternativa aprovada pelo grupo).

## Sumário

- [1. Estado atual e divisão de responsabilidades](#1-estado-atual-e-divisão-de-responsabilidades)
- [2. A linguagem P-Lang](#2-a-linguagem-p-lang)
- [3. Estrutura do projeto](#3-estrutura-do-projeto)
- [4. Ambiente e execução](#4-ambiente-e-execução)
- [5. Testes automatizados e REPL](#5-testes-automatizados-e-repl)
- [6. Contrato dos parsers](#6-contrato-dos-parsers)
- [7. API de combinadores](#7-api-de-combinadores)
- [8. Tokens da P-Lang](#8-tokens-da-p-lang)
- [9. Guia para a Pessoa 2 — parser e AST](#9-guia-para-a-pessoa-2--parser-e-ast)
- [10. Guia para a Pessoa 3 — tipos e execução](#10-guia-para-a-pessoa-3--tipos-e-execução)
- [11. Guia para a Pessoa 4 — integração e relatório](#11-guia-para-a-pessoa-4--integração-e-relatório)
- [12. Decisões e limitações](#12-decisões-e-limitações)
- [13. Fluxo de colaboração e entrega](#13-fluxo-de-colaboração-e-entrega)

## 1. Estado atual e divisão de responsabilidades

| Módulo | Responsável | Situação nesta entrega |
| --- | --- | --- |
| Biblioteca de combinadores | Pessoa 1 | Implementado |
| Parsers dos tokens da P-Lang | Pessoa 1 | Implementado |
| Testes unitários da biblioteca e dos tokens | Pessoa 1 | 17 testes, 67 verificações; execução registrada sem falhas ou erros |
| Parser das regras EBNF e AST | Pessoa 2 | A desenvolver / integrar |
| Erros sintáticos do programa completo | Pessoa 2 | Biblioteca já oferece suporte a posições; falta integrar à gramática |
| Verificador de tipos | Pessoa 3 | A desenvolver / integrar |
| Interpretador, tradutor ou formatador | Pessoa 3 | A desenvolver / integrar; escolha a confirmar |
| Integração, testes gerais e relatório | Pessoa 4 | A desenvolver / integrar |

A execução registrada refere-se à biblioteca isolada, não ao parser completo. É necessário repetir os testes após integrar os demais módulos e confirmar a compatibilidade com o código Lark original.

Fluxo previsto:

```text
Código P-Lang (string)
        |
        v
Parser (Pessoa 2) -- utiliza combinadores e tokens da Pessoa 1
        |
        v
AST (árvore sintática abstrata)
        |
        v
Verificador de tipos (Pessoa 3)
        |
        v
Interpretador / tradutor / formatador (Pessoa 3)
        |
        v
Resultado

Pessoa 4: configuração, ponto de entrada, integração, testes e relatório.
```

A biblioteca não é um lexer que produz automaticamente uma lista de todos os tokens. Ela fornece funções que reconhecem elementos na entrada restante, conforme o parser da gramática solicita. Por isso, não é necessário criar uma etapa separada de tokenização para utilizá-la.

## 2. A linguagem P-Lang

Exemplo de programa P-Lang:

```text
definir texto palavra = "casa";
definir regra resultado = traduzir(palavra com 'p');
mostrar(resultado);
```

A linguagem permite declarações e atribuições, tipos explícitos, tradução fonética com uma consoante, entrada e saída, expressões aditivas, comparações, condições e repetições. A documentação da fase 1 exemplifica a transformação de `casa` em `capasapa`.

**Atenção:** esse código é P-Lang, não Clojure. Ainda não existe um interpretador completo nesta entrega. No REPL de Clojure, o código P-Lang deve ser passado como uma string a um parser. A tradução fonética não é responsabilidade dos combinadores.

## 3. Estrutura do projeto

Arquivos existentes no pacote inicial:

```text
plang-pessoa1/
├── deps.edn
├── README.md
├── src/
│   └── plang/
│       ├── combinators.clj       # Biblioteca genérica de parsers
│       └── tokens.clj            # Parsers dos tokens da P-Lang
└── test/
    └── plang/
        ├── combinators_test.clj  # Testes dos combinadores
        ├── tokens_test.clj       # Testes dos tokens
        └── test_runner.clj       # Executor dos testes pelo terminal
```

Estrutura sugerida para a continuação (nomes novos a combinar entre os integrantes):

```text
src/plang/
├── combinators.clj
├── tokens.clj
├── parser.clj
├── type_checker.clj
├── interpreter.clj              # Ou translator.clj / formatter.clj
└── core.clj

test/plang/
├── combinators_test.clj
├── tokens_test.clj
├── parser_test.clj
├── type_checker_test.clj
├── interpreter_test.clj          # Ajustar à alternativa escolhida
├── integration_test.clj
└── test_runner.clj
```

Em Clojure, namespaces com hífen normalmente correspondem a arquivos com sublinhado. Exemplo: `plang.type-checker` corresponde a `src/plang/type_checker.clj`.

## 4. Ambiente e execução

### Pré-requisitos

- JDK instalado e configurado (Java 17 ou 21 são opções para o ambiente deste projeto).
- Clojure. O `deps.edn` do pacote declara a versão 1.12.0.
- Git, se o grupo estiver usando um repositório remoto.
- Editor à escolha: IntelliJ IDEA com Cursive, VS Code com Calva ou terminal.

No Linux, abra o terminal na raiz do projeto (a pasta que contém `deps.edn`) e confira:

```bash
java -version
clojure -e '(clojure-version)'
```

Para a CLI oficial, `clojure -Sdescribe` também permite verificar a instalação. Consulte o [guia oficial de instalação do Clojure](https://clojure.org/guides/install_clojure) caso necessário. O pacote `clojure` distribuído pelo Ubuntu pode não oferecer os recursos `-M` e aliases da CLI oficial; nesse caso use os comandos com `CLASSPATH` apresentados abaixo. Não é necessário instalar os dois.

### Configuração no IntelliJ IDEA + Cursive

1. Instale e habilite o plugin Cursive no IntelliJ, caso ainda não esteja instalado.
2. Abra a pasta do projeto como projeto Clojure/Deps. Confirme que `src` e `test` estão disponíveis no classpath.
3. Em **File → Project Structure**, confira se existe um JDK configurado no projeto.
4. Atualize as dependências na janela **Clojure Deps** (os nomes podem variar conforme a versão do plugin).
5. Em **Run → Edit Configurations**, crie ou ajuste uma configuração de REPL local (nREPL), selecionando o módulo do projeto. Use o classpath do IntelliJ, se disponível, ou Deps com um alias de desenvolvimento sem `:main-opts`.
6. Inicie o REPL e verifique se é possível executar `(+ 1 2)` e obter `3`.

**Não use o alias `:test` para iniciar um REPL interativo:** ele chama o executor de testes, que termina após executá-los. Isso pode causar a mensagem `REPL startup failed: No nREPL connection details received`, mesmo quando todos os testes passam. Essa foi uma situação observada durante a configuração local; outras causas de falhas de REPL também são possíveis.

O `deps.edn` inicial contém o alias `:test`. Para separar desenvolvimento e testes, a seguinte configuração é sugerida (se o grupo ainda não adotou uma equivalente):

```clojure
{:paths ["src"]
 :deps {org.clojure/clojure {:mvn/version "1.12.0"}}
 :aliases {:dev  {:extra-paths ["test"]}
           :test {:extra-paths ["test"]
                  :main-opts ["-m" "plang.test-runner"]}}}
```

Use `:dev` para desenvolvimento, sincronize as dependências e mantenha `:test` para execução automatizada. Se aparecer o aviso `Use of :main-opts with -A is deprecated. Use -M instead`, use `-M:test` no terminal para executar os testes, não `-A:test`. Não sobrescreva configurações adicionais que o grupo já tenha criado.

## 5. Testes automatizados e REPL

### 5.1. Executar a suíte existente pelo terminal

Com a CLI oficial:

```bash
clojure -M:test
```

Com o pacote tradicional do Ubuntu, na raiz do projeto:

```bash
CLASSPATH=src:test clojure -m plang.test-runner
```

Resultado registrado na execução da Pessoa 1 (antes da inclusão de novos testes):

```text
Testing plang.combinators-test
Testing plang.tokens-test

Ran 17 tests containing 67 assertions.
0 failures, 0 errors.
```

O resultado representa 17 grupos de testes e 67 verificações individuais (`is`). A quantidade deve aumentar quando os demais módulos forem adicionados. O objetivo permanece **zero falhas e zero erros**.

### 5.2. Abrir um REPL

No IntelliJ, utilize o REPL local configurado anteriormente. Pelo terminal, com a CLI oficial:

```bash
clojure -M
```

Ou, se o alias `:dev` sugerido estiver configurado e for necessário carregar testes:

```bash
clojure -M:dev
```

Com o pacote tradicional do Ubuntu:

```bash
CLASSPATH=src:test clojure
```

Carregue os módulos no REPL:

```clojure
(require '[plang.combinators :as c]
         '[plang.tokens :as t])
```

O retorno `nil` de `require` é normal. Se modificar os arquivos, recarregue-os (ou reinicie o REPL):

```clojure
(require '[plang.combinators :as c] :reload)
(require '[plang.tokens :as t] :reload)
```

### 5.3. Testes manuais básicos

Execute cada expressão no REPL. Os comentários `;; =>` mostram o retorno esperado e não precisam ser digitados.

```clojure
((c/p-char \p) "pato")
;; => [\p "ato"]

((c/p-string "definir") "definir texto")
;; => ["definir" " texto"]

(t/C_DEF "definir texto")
;; => ["definir" "texto"]

(t/NUMERO "123;")
;; => ["123" ";"]

(t/CONSOANTE "'p')")
;; => ["'p'" ")"]

(t/STRING "\"casa\"")
;; => ["\"casa\"" ""]

((c/p-many (c/p-char \p)) "pppcasa")
;; => [[\p \p \p] "casa"]

((c/p-optional t/ATRIB) ";")
;; => [nil ";"]
```

### 5.4. Reconhecer uma instrução completa por composição

Este é um parser de exemplo para uma declaração simples; não é a gramática completa.

```clojure
(def exemplo-declaracao
  (c/p-seq t/C_DEF t/C_TEXT t/ID
           t/ATRIB t/STRING t/D_PTVIRGULA))

(c/parse-all exemplo-declaracao
             "definir texto palavra = \"casa\";")
;; => [["definir" "texto" "palavra" "=" "\"casa\"" ";"] ""]
```

O primeiro elemento do resultado é o vetor de valores reconhecidos. O segundo é a entrada restante. `""` indica que toda a entrada foi consumida.

Teste de falha sintática:

```clojure
(c/parse-all exemplo-declaracao
             "definir texto palavra = \"casa\"")
;; => {:erro "esperava \";\"" :pos 30}
```

A falta de ponto e vírgula é detectada na posição 30 (índice de base zero). Este é um erro do parser de exemplo, não uma execução do interpretador.

Teste de uma declaração que usa tradução:

```clojure
(c/parse-all
 (c/p-seq t/C_DEF t/C_REGRA t/ID t/ATRIB
          t/C_TRADUZIR t/LPAR t/STRING t/C_USA
          t/CONSOANTE t/RPAR t/D_PTVIRGULA)
 "definir regra resultado = traduzir(\"casa\" com 'p');")
;; => [["definir" "regra" "resultado" "=" "traduzir" "("
;;      "\"casa\"" "com" "'p'" ")" ";"] ""]
```

Essa composição reconhece a sequência. Ela não transforma `casa` nem verifica se os tipos são compatíveis.

### 5.5. Executar os testes dentro do REPL

Com `test` disponível no classpath:

```clojure
(require '[clojure.test :as ct]
         '[plang.combinators-test]
         '[plang.tokens-test])

(ct/run-tests 'plang.combinators-test 'plang.tokens-test)
```

Prefira `run-tests` no REPL, pois `plang.test-runner/-main` pode encerrar o processo em caso de falha.

### 5.6. Como interpretar problemas frequentes

| Sintoma | O que conferir |
| --- | --- |
| `Unable to resolve symbol: definir` | Código P-Lang digitado diretamente como se fosse Clojure. Passe-o entre aspas a um parser e escape as aspas internas com `\"`. |
| `Unable to resolve symbol: c/...` | Carregue o namespace com `require` e confirme o apelido `c`. |
| `Could not locate plang/...` | Confira a raiz do projeto, o classpath e os nomes dos arquivos/namespaces. |
| `No nREPL connection details received` | Confirme que a configuração de REPL não executa o alias de testes e que o processo nREPL foi iniciado. |
| `-M:test` não reconhecido | Confira se está usando a CLI oficial; use o comando `CLASSPATH` quando aplicável. |
| Resultado com entrada restante não vazia | O parser reconheceu somente um prefixo. Use `parse-all` no ponto de entrada completo. |
| Mapa `{:erro ... :pos ...}` | O parser recusou a entrada. Confira a mensagem e a posição. Esse retorno é esperado em testes negativos. |

## 6. Contrato dos parsers

Todas as funções que atuam como parsers recebem uma string com a entrada restante.

| Resultado | Significado |
| --- | --- |
| `[valor resto]` | Sucesso, inclusive quando `valor` é `nil` ou `false`. |
| `{:erro mensagem :pos posição}` | Falha. |
| `{:erro mensagem :pos posição :fatal? true}` | Falha especial que deve ser propagada (ex.: repetição sem consumo). |

**Nesta implementação, os parsers não retornam `nil` isolado em caso de falha.** Qualquer parser novo deve seguir esse mesmo contrato. Use `c/success?` para distinguir sucesso de erro, e `c/failure` para construir falhas. Não use apenas `if result`, porque mapas de erro também são verdadeiros em Clojure.

```clojure
(let [result (t/NUMERO "123;")]
  (if (c/success? result)
    (let [[value remaining] result]
      {:valor value :resto remaining})
    result))
;; => {:valor "123", :resto ";"}
```

### Posições dos erros

- Índices começam em zero e são relativos à string recebida pelo parser em questão.
- As posições usam unidades UTF-16, como `count` e `subs` de strings na JVM; para caracteres Unicode suplementares, isso pode divergir da contagem visual de caracteres.
- `p-seq` e `p-many` adicionam o comprimento já consumido. `parse-all` faz a posição final corresponder à entrada original, incluindo espaços iniciais.
- Primitivas como `p-string` e `p-regex` informam o início do token esperado, não necessariamente o primeiro caractere divergente dentro do token.
- O tratamento atual não recupera múltiplos erros sintáticos em uma única execução.

### Espaços e fim da entrada

Os tokens de `plang.tokens` já consomem espaços posteriores. Não remova espaços da string inteira, pois isso destruiria o conteúdo de literais como `"casa azul"` e alteraria posições de erros. `parse-all` consome espaços iniciais e exige que a entrada esteja completamente consumida. Utilize tokens que já consumam espaços posteriores ou trate esses espaços explicitamente antes do fim da entrada.

## 7. API de combinadores

Namespace: `plang.combinators`, normalmente importado como `c`.

Os sete combinadores obrigatórios estão marcados na tabela. Os demais são auxiliares implementados para facilitar a tradução da EBNF e a integração.

| Função | Uso | Comportamento |
| --- | --- | --- |
| `p-char` (obrigatório) | `(c/p-char \p)` | Reconhece um caractere e retorna esse caractere. |
| `p-string` (obrigatório) | `(c/p-string "abc")` | Reconhece uma string no início da entrada. |
| `p-or` (obrigatório) | `(c/p-or p1 p2)` | Escolhe a primeira alternativa bem-sucedida. |
| `p-seq` (obrigatório) | `(c/p-seq p1 p2)` | Encadeia parsers, acumulando valores em um vetor. |
| `p-many` (obrigatório) | `(c/p-many p)` | Reconhece zero ou mais ocorrências; retorna vetor. |
| `p-optional` (obrigatório) | `(c/p-optional p)` | Reconhece uma ocorrência opcional; retorna `nil` como valor se ausente. |
| `p-map` (obrigatório) | `(c/p-map f p)` | Aplica uma função ao valor reconhecido, preservando o restante. |
| `p-regex` | `(c/p-regex #"[0-9]+" "número")` | Reconhece regex no início da entrada, retornando o texto completo; descrição opcional. |
| `p-many1` | `(c/p-many1 p)` | Exige uma ou mais ocorrências; retorna vetor. |
| `p-spaces` | `(c/p-spaces entrada)` | Reconhece zero ou mais caracteres de espaço, tabulação e quebra de linha. |
| `p-token` | `(c/p-token p)` | Reconhece um elemento e consome os espaços posteriores. |
| `p-keyword` | `(c/p-keyword "se")` | Reconhece palavra-chave sem aceitar prefixo de identificador. Não consome espaços por conta própria. |
| `p-eof` | `(c/p-eof entrada)` | Exige entrada vazia; sucesso `[nil ""]`. |
| `parse-all` | `(c/parse-all p entrada)` | Trata espaços iniciais e exige fim da entrada; retorna `[valor ""]` ou erro. |
| `success?` | `(c/success? resultado)` | Verifica se o resultado é um vetor de sucesso. |
| `failure` | `(c/failure mensagem pos)` | Constrói um mapa de erro. |

A maioria dos combinadores é uma função que retorna outra função. Por exemplo, `(c/p-char \p)` cria um parser, enquanto `((c/p-char \p) "pato")` cria e executa esse parser. `p-spaces`, `p-eof` e os tokens já são parsers e recebem a entrada diretamente. `parse-all` recebe o parser e a entrada na mesma chamada.

### Escolha ordenada e composição

```clojure
((c/p-or (c/p-string "a") (c/p-string "ab")) "abc")
;; => ["a" "bc"]

((c/p-or (c/p-string "ab") (c/p-string "a")) "abc")
;; => ["ab" "c"]

((c/p-seq (c/p-string "a") (c/p-string "b")) "abc")
;; => [["a" "b"] "c"]

((c/p-map count (c/p-regex #"[0-9]+")) "123abc")
;; => [3 "abc"]
```

`p-or` tenta cada alternativa sobre a mesma entrada, mesmo se a anterior falhou após reconhecer parte dela. Quando todas falham, devolve o erro da posição mais distante; em empate, mantém o primeiro. Uma falha `:fatal? true` interrompe a escolha. Depois que uma alternativa tem sucesso, `p-or` não reconsidera essa escolha se um parser posterior falhar.

### Repetição e opcionalidade

Nesta biblioteca, uma falha normal na posição zero significa que não houve ocorrência; uma falha em posição positiva ou marcada como fatal é propagada por `p-many` e `p-optional`. Isso permite distinguir um elemento ausente de um elemento composto que começou, mas está incompleto.

```clojure
((c/p-many (c/p-char \a)) "bbb")
;; => [[] "bbb"]

((c/p-optional (c/p-seq t/ATRIB t/NUMERO)) "=x")
;; => {:erro "esperava número" :pos 1}

((c/p-optional (c/p-seq t/ATRIB t/NUMERO)) ";")
;; => [nil ";"]
```

**Não repita um parser capaz de ter sucesso sem consumir caracteres.** Por exemplo, `(c/p-many c/p-spaces)` pode produzir um erro `:fatal? true`. A biblioteca detecta esse caso para impedir repetição infinita. Prefira `p-spaces` diretamente ou repita uma regra que consuma ao menos um caractere a cada sucesso.

### Conceitos funcionais aplicados

- Pureza: os parsers trabalham sobre entradas explícitas e retornam valores, sem imprimir ou ler dados externos.
- Imutabilidade: a entrada original permanece intacta; a parte restante e os valores acumulados são retornados como novos dados.
- Alta ordem: `p-map`, `p-or`, `p-seq`, `p-many` e outros recebem/retornam funções.
- Composição: `p-many1` reaproveita `p-map`, `p-seq` e `p-many`; `p-token` combina um parser com `p-spaces`.
- Recursão: as funções auxiliares locais de `p-seq` e `p-many` usam `recur` em posição de cauda, sem laços imperativos.

`def` é usado no nível do namespace para definir parsers reutilizáveis, não dentro de funções. Não há `atom` nem gerador de parser na biblioteca. As impressões do executor de testes pertencem à borda do programa.

## 8. Tokens da P-Lang

Namespace: `plang.tokens`, normalmente importado como `t`.

Os nomes seguem a tabela de tokens da primeira fase. Cada token é um parser pronto para uso e retorna o **lexema original como string**, incluindo aspas de literais, seguido da entrada restante (sem os espaços posteriores ao token).

### Palavras-chave

| Token | Lexema |
| --- | --- |
| `t/C_DEF` | `definir` |
| `t/C_TEXT` | `texto` |
| `t/C_REGRA` | `regra` |
| `t/C_NUMERO` | `numero` |
| `t/C_BOOL` | `booleano` |
| `t/C_TRADUZIR` | `traduzir` |
| `t/C_USA` | `com` |
| `t/C_MOSTRAR` | `mostrar` |
| `t/C_LER` | `ler` |
| `t/C_SE` | `se` |
| `t/C_SENAO` | `senao` |
| `t/C_ENQUANTO` | `enquanto` |

### Literais e identificadores

| Token | Exemplos aceitos | Observação |
| --- | --- | --- |
| `t/BOOLEANO` | `verdadeiro`, `falso` | Retorna string, não `true` ou `false`. |
| `t/CONSOANTE` | `'p'`, `'g'`, `'Z'` | Uma consoante ASCII da lista original, entre aspas simples. |
| `t/NUMERO` | `0`, `123`, `007` | Dígitos ASCII, sem sinal; retorna string. |
| `t/STRING` | `"casa"`, `"casa azul"`, `""` | Aspas duplas; conteúdo não pode conter aspas duplas nem `\n`. Não há sintaxe de escapes implementada. |
| `t/ID` | `palavra`, `_x`, `contador2`, `secreto` | Letras ASCII, dígitos após o primeiro caractere e `_`; palavras reservadas completas são excluídas. |

### Operadores e delimitadores

| Token | Lexema |
| --- | --- |
| `t/ATRIB` | `=` (não aceita o início de `==`) |
| `t/OP_MAIS` | `+` |
| `t/OP_IGUAL` | `==` |
| `t/OP_DIFERENTE` | `!=` |
| `t/D_PTVIRGULA` | `;` |
| `t/LPAR` | `(` |
| `t/RPAR` | `)` |
| `t/LCHAVE` | `{` |
| `t/RCHAVE` | `}` |

O vetor `t/reserved` contém as palavras-chave e os literais booleanos reservados. Não altere a lista sem alinhar a mudança com a gramática e os testes.

## 9. Guia para a Pessoa 2 — parser e AST

### 9.1. Importar os módulos existentes

Crie `src/plang/parser.clj` com o namespace:

```clojure
(ns plang.parser
  (:require [plang.combinators :as c]
            [plang.tokens :as t]))
```

Não é necessário reimplementar o reconhecimento dos tokens nem usar Lark dentro do parser novo. Utilize a gramática original como referência para construir uma função por regra EBNF, começando pelo programa (`start` ou `programa`).

### 9.2. Traduzir as construções da EBNF

| Construção | Implementação |
| --- | --- |
| Literal `"definir"` | `t/C_DEF` (ou outro token correspondente) |
| Sequência `a b` | `(c/p-seq a b)` |
| Alternativa `a \| b` | `(c/p-or a b)` |
| Repetição `{ a }` / `a*` | `(c/p-many a)` |
| Uma ou mais ocorrências `a+` | `(c/p-many1 a)` |
| Opcional `[ a ]` / `a?` | `(c/p-optional a)` |
| Transformar valores em nó AST | `(c/p-map f parser)` |

As chaves literais `"{"` e `"}"` são os tokens de abertura e fechamento de bloco. Não confunda com as chaves EBNF, que indicam repetição.

### 9.3. Ordem de implementação sugerida

1. Tipos e literais; transformar lexemas em valores Clojure.
2. Identificadores, chamadas de tradução e fatores (incluindo expressões entre parênteses).
3. Termos, expressões aditivas e comparações.
4. Declaração, atribuição, mostrar e ler.
5. Blocos, condições e repetições.
6. Lista de comandos e parser de programa completo.
7. Casos válidos da fase 1, erros sintáticos e comparação da derivação original com a AST.

### 9.4. Exemplo: tipos e literais

Trecho didático para adaptar ao contrato de AST aprovado pelo grupo:

```clojure
(def tipo
  (c/p-map keyword
           (c/p-or t/C_TEXT t/C_REGRA t/C_NUMERO t/C_BOOL)))

;; (tipo "texto palavra") => [:texto "palavra"]

(def literal-texto
  (c/p-map
   (fn [lexema]
     {:no :literal
      :tipo :texto
      :valor (subs lexema 1 (dec (count lexema)))})
   t/STRING))

;; (literal-texto "\"casa\"")
;; => [{:no :literal :tipo :texto :valor "casa"} ""]
```

Sugestões de conversão para os outros literais: `bigint` para inteiros sem limitar ao tamanho de `long`, `(= lexema "verdadeiro")` para booleanos, `(nth lexema 1)` para consoantes. IDs podem permanecer strings. O formato final e os tipos de valores precisam ser acordados com a Pessoa 3. Se a transformação puder falhar (por exemplo, conversão numérica com limite), trate essa situação no parser; `p-map` não captura exceções de `f`.

### 9.5. Exemplo: declaração com inicialização opcional

A regra de declaração admite inicialização opcional. O exemplo abaixo depende de uma função `expressao` que ainda será implementada no namespace do parser.

```clojure
(declare expressao)

(defn declaracao [s]
  ((c/p-map
    (fn [[_ tipo-dado nome inicializacao _]]
      {:no :declaracao
       :tipo-dado tipo-dado
       :nome nome
       :expressao (when inicializacao (second inicializacao))})
    (c/p-seq t/C_DEF tipo t/ID
             (c/p-optional (c/p-seq t/ATRIB expressao))
             t/D_PTVIRGULA))
   s))
```

Este trecho é uma orientação para a implementação futura, não um módulo completo. A regra `expressao` deverá estar definida antes de executar `declaracao`. A inicialização ausente retorna `nil`; uma inicialização incompleta após `=` propaga o erro.

### 9.6. Recursão e alternativas

Algumas regras da P-Lang dependem umas das outras (expressões entre parênteses, tradução aninhada e blocos). Use `declare` para referências futuras e funções que recebem a entrada, em vez de chamar construtores recursivamente na definição de um `def`. Garanta que cada caminho recursivo consuma entrada antes de voltar à mesma regra.

Para a expressão aditiva, siga a forma já presente na gramática textual: um termo seguido de zero ou mais pares operador-termo. A estrutura pode ser construída com `p-seq`, `p-many` e `reduce` para gerar operações associadas à esquerda. Não introduza uma regra que invoque a si própria antes de consumir qualquer token.

Ao usar `p-or`, escolha a ordem conscientemente. A biblioteca trata palavras reservadas como não identificadores, mas o relatório ainda deve analisar o comportamento ordenado e uma regra da P-Lang. O teste de `"a"` versus `"ab"` da biblioteca demonstra o mecanismo; não prova, sozinho, que a gramática da P-Lang é ambígua. As Pessoas 2 e 4 devem conferir um caso real na gramática e no Lark original e documentar o resultado sem inventar ambiguidades.

### 9.7. Entrada pública do parser

Sugestão de interface para combinar com as Pessoas 3 e 4:

```clojure
;; Exemplo para depois de definir a regra comando:
(defn programa [s]
  ((c/p-map (fn [comandos]
              {:no :programa :comandos comandos})
            (c/p-many1 comando))
   s))

(defn parse [codigo]
  (c/parse-all programa codigo))
```

O ponto de entrada `parse` sugerido recebe o programa inteiro e retorna `[ast ""]` ou um mapa de erro. Não descarte a entrada restante manualmente. A lista de comandos exige pelo menos um comando segundo a EBNF original; a possibilidade de blocos vazios é uma decisão a validar separadamente.

### 9.8. Contrato sugerido de AST (a confirmar)

A Pessoa 1 não define a AST definitiva. As Pessoas 2 e 3 precisam acordar as chaves, os tipos dos valores, o formato de blocos e a representação das operações antes de trabalhar de forma independente.

Exemplo de uma proposta mínima:

```clojure
{:no :programa
 :comandos [{:no :declaracao
             :tipo-dado :texto
             :nome "palavra"
             :expressao {:no :literal :tipo :texto :valor "casa"}}
            {:no :declaracao
             :tipo-dado :regra
             :nome "resultado"
             :expressao {:no :traduzir
                         :argumento {:no :identificador :nome "palavra"}
                         :consoante \p}}
            {:no :mostrar
             :expressao {:no :identificador :nome "resultado"}}]}
```

Outros nós que precisam de representação: atribuição, ler, se/senao, enquanto, operador `+`, `==`, `!=` e blocos. Definam também o significado da ausência de inicialização e a necessidade de posições nos nós da AST para erros de tipo.

### 9.9. Testes do parser

Reaproveite os quatro grupos de exemplos da seção 7 do documento da primeira fase: declarações; entrada, saída e concatenação; condição e repetição; tradução aninhada. Adicione testes para a estrutura da AST, não apenas para sucesso/falha. Casos negativos sugeridos:

| Código / situação | Comportamento esperado |
| --- | --- |
| `definir texto palavra = "casa";` | Sucesso e AST de declaração. |
| `definir texto palavra;` | Sucesso, sem inicialização. |
| `definir texto palavra = "casa"` | Falha: falta `;`. |
| `mostrar("casa";` | Falha: falta `)`. |
| `mostrar(traduzir("casa" com 'a'));` | Falha: vogal não corresponde ao token CONSOANTE. |
| `mostrar("casa"); @` | Falha: caracteres restantes não podem ser ignorados. |
| `definir numero n = "casa";` | Sintaxe válida; a incompatibilidade é responsabilidade do verificador de tipos. |

Em `parser_test.clj`, use `clojure.test` e, para falhas, confira o mapa e a posição esperada. A posição precisa ser relativa ao programa completo ao usar `parse`.

## 10. Guia para a Pessoa 3 — tipos e execução

### 10.1. Verificador de tipos

Crie `src/plang/type_checker.clj` (`plang.type-checker`) e combine o formato da AST com a Pessoa 2. A assinatura solicitada pelo professor é `(check ast env)`, com uma lista de erros como resultado. O ambiente `env` deve representar os símbolos e seus tipos de forma imutável; funções auxiliares podem carregar um ambiente atualizado entre comandos sem modificar o original.

A matriz da fase 1 prevê, entre outras regras:

| Operação | Resultado previsto |
| --- | --- |
| Texto + Texto | Texto |
| Texto + Regra | Texto |
| Regra + Regra | Texto |
| Número + Número | Número |
| traduzir(Texto, Consoante) | Regra |
| traduzir(Regra, Consoante) | Regra |
| `==` e `!=` entre valores do mesmo tipo | Booleano |

A notação `traduzir(Tipo, Tipo)` da tabela representa a assinatura de tipos, não a sintaxe do código P-Lang, que usa `com` sem vírgula. A matriz não especifica todas as combinações possíveis; por exemplo, Regra + Texto não está explicitamente descrita. Confirme com o grupo as regras ausentes, o escopo dos blocos, o comportamento de variáveis sem inicialização e os tipos permitidos em condições, entrada e saída.

Sugestões de testes: declaração com tipo compatível, incompatibilidade entre número e texto, operação aditiva entre tipos incompatíveis, variável não declarada, comparações entre tipos diferentes e chamadas de tradução aninhada. Não confunda erros de tipo com erros de sintaxe.

### 10.2. Interpretador, tradutor ou formatador

O professor permite escolher uma dessas três alternativas. A divisão de tarefas inicialmente sugere o interpretador; confirme a decisão com o grupo.

Caso seja escolhido um interpretador, ele deve receber a AST já validada e realizar a execução funcionalmente. Um contrato possível seria `(interpretar ast env entradas)`, retornando um mapa com ambiente atualizado, saídas acumuladas, entradas restantes e, quando necessário, erros. Essa interface é uma proposta, não código existente.

Para manter a pureza, não use `println`, `read-line` ou alterações de estado dentro da lógica central. `mostrar` pode acrescentar um valor a um vetor de saídas, e `ler` pode consumir um elemento da coleção de entradas fornecida pela camada de integração. O ponto de entrada externo fará a interação real com o usuário. Repetições da própria P-Lang devem ser executadas com recursão ou composição funcional no código Clojure.

O algoritmo fonético deve ser especificado e testado com base nas regras originais da DSL: separação silábica, consoante utilizada, maiúsculas/minúsculas, palavras com acentos, espaços e traduções aninhadas. O exemplo `casa` → `capasapa` sozinho não define um algoritmo completo para todos os casos. Se houver limitações ou simplificações, documente-as.

## 11. Guia para a Pessoa 4 — integração e relatório

### 11.1. Integração

Crie `src/plang/core.clj` e coordene as interfaces. Sequência sugerida:

1. Receber o código P-Lang na borda do programa.
2. Chamar a função pública do parser.
3. Se houver erro sintático, devolver/apresentar a mensagem com posição e não continuar.
4. Em caso de sucesso, extrair a AST do vetor `[ast ""]`.
5. Chamar o verificador de tipos; se houver erros, não executar a AST.
6. Chamar o interpretador ou a alternativa escolhida somente para uma AST válida.
7. Apresentar os resultados na borda do programa.

Mantenha a lógica de processamento pura. A leitura de arquivos/terminal, a impressão e a saída do processo devem ficar na camada externa.

### 11.2. Ampliar a suíte de testes

O executor atual carrega apenas `plang.combinators-test` e `plang.tokens-test`. Adicionar um arquivo `*_test.clj` não faz com que ele seja executado automaticamente por esse executor.

Depois de criar todos os novos namespaces, acrescente-os ao `:require` e à chamada `run-tests` do arquivo `test/plang/test_runner.clj`. Exemplo de configuração futura (ajuste se escolher tradutor/formatador):

```clojure
(ns plang.test-runner
  (:require [clojure.test :as t]
            [plang.combinators-test]
            [plang.tokens-test]
            [plang.parser-test]
            [plang.type-checker-test]
            [plang.interpreter-test]
            [plang.integration-test]))

(defn -main [& _]
  (let [{:keys [fail error]}
        (t/run-tests 'plang.combinators-test
                     'plang.tokens-test
                     'plang.parser-test
                     'plang.type-checker-test
                     'plang.interpreter-test
                     'plang.integration-test)]
    (when (pos? (+ fail error))
      (System/exit 1))))
```

Não substitua o executor por esse exemplo antes de criar os respectivos arquivos. Caso contrário, o carregamento falhará por falta dos namespaces. Execute a suíte completa após cada integração.

### 11.3. Relatório (2 a 3 páginas)

O relatório solicitado deve comparar a implementação original em Lark e a implementação funcional, abordando:

- Escolha ordenada de alternativas e ambiguidade: analisar um caso da gramática e comparar o comportamento efetivo com o Lark.
- Recursão à esquerda: explicar por que a implementação direta em combinadores não termina e como a forma com repetição resolve o problema. A expressão aditiva da EBNF textual já está em forma de repetição; não afirmar que havia recursão à esquerda no código original sem verificá-lo.
- Tamanho e clareza: medir linhas de código em escopos comparáveis; discutir alterações da sintaxe e qualidade das mensagens de erro.
- Conceitos funcionais: exemplificar pureza, imutabilidade, alta ordem, composição e recursão presentes no código.
- Decisões de gramática, recursos implementados e limitações: registrar qualquer subconjunto adotado, se aplicável.
- Uso de IA: registrar de forma transparente o auxílio na geração inicial, explicação, revisão e documentação dos combinadores e testes. Cada integrante deve revisar e entender sua implementação. O professor permite IA desde que o uso seja justificado.

A entrega geral também prevê demonstração de um programa válido, erro sintático, erro de tipo e comparação entre a derivação de uma string e a AST produzida. Esses exemplos devem estar disponíveis nos testes do projeto; a organização da apresentação fica a cargo do grupo.

## 12. Decisões e limitações

A implementação da Pessoa 1 foi baseada no PDF **DSL Língua do P**, não no código executável original em Python/Lark. Antes de consolidar a gramática, solicitem o código original (`.py` e/ou `.lark`) e confrontem as decisões abaixo.

| Questão | Decisão atual / proposta |
| --- | --- |
| STRING (páginas 3 e 9) | A expressão regular segue a definição textual da página 9: não aceita `\n` dentro de literais. A tabela da página 3 é menos restritiva. Não há suporte específico a escapes ou aspas internas. |
| Bloco (páginas 7 e 8) | A página 7 apresenta lista de comandos obrigatória; a EBNF textual da página 8 permite lista opcional. Sugere-se seguir a versão textual e validar com o grupo. A decisão cabe ao parser, não aos tokens. |
| Palavras reservadas | A biblioteca impede palavras-chave e booleanos completos de serem IDs. A regra EBNF de ID não explicita essa restrição. Nomes como `texto2` e `secreto` são válidos. |
| Chamada `traduzir` | Seguir a EBNF, que usa `com` sem vírgula, em vez dos exemplos divergentes da matriz de tipos. |
| Atribuição e igualdade | `ATRIB` não aceita o prefixo de `==`, evitando a confusão com `OP_IGUAL`. |
| Identificadores e consoantes | Mantêm as listas de caracteres ASCII da fase 1. Não há expansão automática para letras acentuadas em IDs ou consoantes; textos podem conter caracteres acentuados. |
| Espaços | Tokens ignoram espaços, tabulações, `\r`, `\n` e `\f` posteriores. Não foi implementada sintaxe de comentários. |
| Posições de erros | Índices de base zero em UTF-16. Primitivas apontam o início do token que falhou; não há recuperação de vários erros sintáticos. |
| Correspondência de tokens | Os parsers individuais reconhecem prefixos; a validade de uma sequência completa depende das regras da gramática e de `parse-all`. |

O sucesso dos 67 casos de verificação existentes não garante a ausência de outros defeitos. Se a integração revelar um problema nos combinadores, adicione um teste que o reproduza, corrija a função e rode novamente toda a suíte. Mudanças no contrato devem ser comunicadas ao grupo.

## 13. Fluxo de colaboração e entrega

### O que a Pessoa 1 entrega

- `src/plang/combinators.clj` e `src/plang/tokens.clj`.
- `test/plang/combinators_test.clj` e `test/plang/tokens_test.clj`.
- `deps.edn` e `test/plang/test_runner.clj` da versão isolada, para conciliar com a configuração geral.
- Este `README.md`, incluindo o contrato dos parsers, decisões e guia de continuação.

### Checklist de continuação

- [x] Implementação dos sete combinadores obrigatórios.
- [x] Combinadores auxiliares e tokens da P-Lang.
- [x] Suporte básico a erros posicionais.
- [x] Testes unitários da biblioteca e dos tokens; execução registrada com sucesso.
- [ ] Conferir decisões com a gramática executável original do Lark.
- [ ] Acordar a representação da AST e as interfaces entre os módulos.
- [ ] Implementar e testar o parser completo.
- [ ] Implementar e testar o verificador de tipos.
- [ ] Definir, implementar e testar interpretador/tradutor/formatador.
- [ ] Integrar módulos, ampliar o executor de testes e validar o fluxo completo.
- [ ] Elaborar o relatório e registrar o uso de IA e as decisões de implementação.
- [ ] Preparar os exemplos de execução e a derivação comparada com a AST.

As marcações refletem a entrega isolada da Pessoa 1, e não o andamento atual dos demais integrantes. Atualizem este README conforme as interfaces definitivas e as etapas do projeto forem concluídas.

## Referências do projeto

- **Projeto Final – DSL**: enunciado da disciplina de Paradigmas de Linguagens de Programação, especialmente páginas 1–3 (contrato, combinadores, etapas e avaliação).
- **DSL Língua do P**: documentação da fase 1 da P-Lang, especialmente páginas 2–4 (tokens), 5–6 (tipos), 7–9 (EBNF) e 9–11 (derivação, exemplos e árvore Lark).
- [Documentação de Clojure](https://clojure.org/)
- [Documentação de Cursive](https://cursive-ide.com/userguide/)

---

**Resumo para os integrantes:** a biblioteca da Pessoa 1 é a base reutilizável do parser. Para continuar, utilizem `plang.combinators` e `plang.tokens`, respeitem o contrato de retorno, definam a AST em conjunto e mantenham os testes existentes passando durante a evolução do projeto.
