# P-Lang — Parser em programação funcional

Projeto final de Paradigmas de Linguagens de Programação · IFRN — Campus Pau dos Ferros · Tecnologia em Análise e Desenvolvimento de Sistemas.

A P-Lang é uma DSL de manipulação fonética inspirada na Língua do P. Esta segunda fase reimplementa a gramática da primeira fase em Clojure, por composição de funções, sem gerador de parser.

```text
Código P-Lang → Parser → AST → Verificador de tipos → Interpretador/tradutor/formatador
               Pessoas 1 e 2        Pessoa 3                  Pessoa 3

Pessoa 4: ponto de entrada, integração geral, relatório e apresentação.
```

## Estado atual

| Responsável | Entrega | Estado |
| --- | --- | --- |
| Pessoa 1 | Combinadores, tokens e testes unitários | Implementado |
| Pessoa 2 | Parser completo, AST e erros sintáticos posicionais | Implementado |
| Pessoa 2 | Testes da gramática, estrutura da AST e posições | Implementado |
| Pessoa 3 | Verificador `(check ast env)` e execução/transformação | Pendente |
| Pessoa 4 | CLI, integração geral, relatório e demonstração | Pendente |
| Grupo | Conferência com o código Python/Lark original | Pendente: código não disponível neste repositório |

Não há execução fonética nem verificação semântica nesta entrega. O parser reconhece a sintaxe e produz dados para a etapa seguinte.

## Ambiente e testes

O `deps.edn` declara Clojure 1.12.0 e os aliases `:dev` e `:test`. É necessário um JDK compatível, por exemplo Java 17 ou 21.

Com a CLI oficial:

```bash
clojure -M:test
clojure -M:dev
```

Com o pacote tradicional do Ubuntu (ambiente utilizado na validação):

```bash
CLASSPATH=src:test clojure -m plang.test-runner
CLASSPATH=src:test clojure
```

O primeiro comando executa os testes; o segundo abre o REPL. Não use o alias `:test` para iniciar o REPL do Cursive: ele executa o test runner e termina. Configure um REPL local com `src` e `test` no classpath ou use o alias `:dev`.

A suíte inclui os testes da pessoa 1 e `plang.parser-test`. Novos namespaces de teste precisam ser adicionados explicitamente ao `test_runner.clj`.

Validação desta entrega: **31 testes, 251 verificações, zero falhas e zero erros**, executados com `CLASSPATH=src:test clojure -m plang.test-runner`.

## Estrutura

```text
src/plang/
  combinators.clj       # Pessoa 1: biblioteca genérica
  tokens.clj            # Pessoa 1: elementos léxicos
  parser.clj            # Pessoa 2: regras EBNF e construção da AST

test/plang/
  combinators_test.clj
  tokens_test.clj
  parser_test.clj
  test_runner.clj
```

Próximos módulos previstos: `type_checker.clj` (`plang.type-checker`), `interpreter.clj` ou alternativa escolhida e `core.clj` para interação externa.

## Base da pessoa 1 — resumo

`plang.combinators` fornece parsers puros que recebem a entrada restante e retornam:

- Sucesso: `[valor resto]`, inclusive para valores `nil` e `false`.
- Falha: `{:erro mensagem :pos indice}`.
- Falha fatal: o mesmo mapa acrescido de `:fatal? true`.

Use `success?` para distinguir os resultados; mapas de erro também são verdadeiros em Clojure.

| Combinador | Uso |
| --- | --- |
| `p-char`, `p-string`, `p-regex` | Reconhecimento de primitivas |
| `p-seq`, `p-or` | Sequência e escolha ordenada |
| `p-many`, `p-many1` | Zero ou mais / uma ou mais ocorrências |
| `p-optional` | Elemento opcional |
| `p-map` | Transformação do valor reconhecido |
| `p-spaces`, `p-token`, `p-keyword` | Espaços e palavras-chave com limite de identificador |
| `p-eof`, `parse-all` | Consumo completo da entrada |
| `failure`, `success?` | Construção de falhas e inspeção do resultado |

`p-or` escolhe a primeira alternativa bem-sucedida. Se todas falham, preserva o erro mais distante; em empate, o primeiro. Uma falha fatal interrompe a escolha. `p-many` e `p-optional` propagam falhas em posição positiva ou fatais, preservando erros de construções iniciadas e incompletas. Repetir um parser que tem sucesso sem consumir entrada gera falha fatal.

`plang.tokens` oferece os tokens da gramática: palavras-chave, `ID`, `STRING`, `NUMERO`, `BOOLEANO`, `CONSOANTE`, operadores e delimitadores. Eles retornam o lexema original como string e consomem espaços posteriores. `ID` exclui palavras reservadas completas; nomes como `secreto` e `texto2` são válidos. `ATRIB` não aceita o prefixo de `==`.

A biblioteca não produz uma lista de tokens: cada regra solicita diretamente o token necessário. A entrega original da pessoa 1 tinha 17 testes e 67 verificações, preservados na suíte atual.

## Decisões consolidadas da gramática

O contrato de AST abaixo foi aprovado para a continuação. A referência sintática é a EBNF textual do PDF da primeira fase; diferenças com outras partes do documento ficam registradas aqui.

| Questão | Decisão adotada |
| --- | --- |
| Programa | Exige pelo menos um comando; entrada vazia ou contendo apenas espaços é inválida. |
| Bloco | Pode ser vazio, seguindo a EBNF textual da página 8. A tabela da página 7 exige comandos e diverge dessa versão. |
| Tradução | `traduzir(argumento com 'p')`, sem vírgula. Exemplos com vírgula na matriz de tipos não definem a sintaxe. |
| Argumento da tradução | Somente `STRING`, `ID` ou outra chamada de tradução. Não aceita número, booleano, concatenação ou agrupamento diretamente nesse argumento. |
| Expressões | `+` tem precedência maior que `==` e `!=`; adições associam à esquerda. |
| Comparações | Uma comparação por nível de expressão. `a == b == c` é inválido; agrupamentos como `(a == b) == falso` são sintaticamente possíveis. |
| Declarações | Os quatro tipos declarados são `texto`, `regra`, `numero` e `booleano`; inicialização é opcional. Consoante é um tipo literal. |
| Strings | Seguem o token existente: sem aspas internas e sem `\n` literal. Não há processamento de escapes. Espaços e acentos são preservados. |
| Identificadores e consoantes | Mantêm as listas ASCII da fase 1 e a exclusão de palavras reservadas implementada pela pessoa 1. |
| Espaços | São ignorados entre elementos: espaço, tabulação, `\r`, `\n` e `\f`. Não há comentários. |
| Sintaxe e semântica | Tipos incompatíveis, nomes não declarados e condições não booleanas não são rejeitados pelo parser. |
| Consumo | O ponto de entrada exige fim da entrada; caracteres restantes causam erro. |

A conferência dessas decisões com o `.py`/`.lark` original continua pendente. Não se afirma equivalência executável com o Lark apenas com base no PDF.

## Exemplos originais para teste manual

Os quatro programas válidos da seção 7 do documento original estão em `examples/`:

| Arquivo | Conteúdo |
| --- | --- |
| `01-declaracoes.plang` | Declarações dos quatro tipos |
| `02-entrada-saida-concatenacao.plang` | Entrada, saída e concatenação |
| `03-condicao-repeticao.plang` | Condição, alternativa e repetição |
| `04-traducao-aninhada.plang` | Duas camadas de tradução |

Abra o REPL na raiz do projeto e gere uma AST:

```clojure
(require '[plang.parser :as p]
         '[clojure.pprint :refer [pprint]])

(pprint (p/parse (slurp "examples/01-declaracoes.plang" :encoding "UTF-8")))
```

Para inspecionar os quatro resultados:

```clojure
(doseq [arquivo ["01-declaracoes.plang"
                 "02-entrada-saida-concatenacao.plang"
                 "03-condicao-repeticao.plang"
                 "04-traducao-aninhada.plang"]]
  (println arquivo)
  (pprint (p/parse (slurp (str "examples/" arquivo) :encoding "UTF-8"))))
```

Cada resultado deve ser `[ast ""]`. A leitura e a impressão desses comandos ficam na borda, fora do parser. Nesta fase, `ler`, `mostrar` e `traduzir` são reconhecidos na AST; não executam interação ou tradução.

## API do parser

```clojure
(require '[plang.parser :as p]
         '[plang.combinators :as c])

(p/parse "definir texto palavra = \"casa\";")
;; => [{:no :programa :pos 0
;;      :comandos [{:no :declaracao :pos 0
;;                  :tipo-dado :texto :nome "palavra"
;;                  :expressao {:no :literal :pos 24
;;                              :tipo :texto :valor "casa"}}]} ""]

(p/parse "definir texto palavra = \"casa\"")
;; => {:erro "esperava \";\"" :pos 30}
```

`parse` é a entrada pública para consumidores: recebe uma string e retorna `[ast ""]` ou erro. Usa `parse-all` e não lança exceção para erros sintáticos de uma string de entrada.

As regras de baixo nível recebem `[contexto entrada-restante]`, com `contexto` igual a `{:tamanho-fonte (count codigo-original)}`. O adaptador privado `regra` fecha esse contexto imutável e entrega aos combinadores funções de um argumento. Consumidores devem preferir `parse`, que configura contexto, espaços iniciais e fim da entrada.

Há uma função por regra: `programa`, `lista-comandos`, `comando`, `bloco`, `tipo`, `declaracao`, `atribuicao`, `comando-se`, `comando-enquanto`, `comando-mostrar`, `comando-ler`, `expressao`, `expressao-aditiva`, `termo`, `fator`, `chamada-traduzir`, `argumento-texto` e `literal`.

As referências recursivas usam `declare` e funções. A regra aditiva reconhece termo seguido de pares operador-termo e aplica `reduce`, evitando recursão à esquerda. A lógica não usa estado mutável nem interação com terminal/arquivos.

## Contrato aprovado da AST

Todos os nós são mapas imutáveis com `:no` e `:pos`. Filhos são nós; coleções de comandos são vetores na ordem do código.

| `:no` | Campos específicos |
| --- | --- |
| `:programa` | `:comandos` — vetor não vazio |
| `:bloco` | `:comandos` — vetor, possivelmente vazio |
| `:literal` | `:tipo`, `:valor` |
| `:identificador` | `:nome` — string |
| `:declaracao` | `:tipo-dado`, `:nome`, `:expressao` — nó ou `nil` |
| `:atribuicao` | `:nome`, `:expressao` |
| `:mostrar` | `:expressao` |
| `:ler` | `:nome` |
| `:traduzir` | `:argumento`, `:consoante` — ambos nós; consoante é um literal |
| `:binaria` | `:operador` — `"+"`, `"=="` ou `"!="`; `:esquerda`, `:direita` |
| `:se` | `:condicao`, `:entao` — bloco; `:senao` — bloco ou `nil` |
| `:enquanto` | `:condicao`, `:corpo` — bloco |

Valores literais:

| `:tipo` | Valor Clojure |
| --- | --- |
| `:texto` | String sem as aspas delimitadoras |
| `:numero` | Inteiro `bigint`, inclusive para `007` e valores maiores que `long` |
| `:booleano` | `true` ou `false` |
| `:consoante` | Caractere, por exemplo `\p` |

`:regra` é um tipo declarado e um resultado semântico de tradução; não há literal de regra. O parser não adiciona tipos inferidos aos nós de operações. Os tipos serão calculados pela pessoa 3.

Ausência de inicialização e ausência de `senao` são representadas explicitamente por `nil`. Um bloco presente e vazio tem `:comandos []`. `false` é um valor literal válido e não significa ausência.

Não são gerados nós para pontuação, `termo` ou agrupamento. Parênteses determinam a estrutura; `1 + (2 + 3)` tem uma operação à direita, enquanto `1 + 2 + 3` tem uma operação à esquerda.

### Posições de nós e erros

- `:pos` é um índice absoluto de base zero na string original, em unidades UTF-16 da JVM. Emojis podem ocupar duas unidades.
- Nos nós, indica o início da construção. Programa começa no primeiro comando; bloco começa em `{`; literal inclui a aspa inicial. Uma operação binária começa no início da expressão que a constitui.
- Agrupamentos não têm nó próprio: `(x)` devolve o identificador na posição de `x`. Uma operação externa como `(x) + y` começa no `(`.
- O contexto imutável permite calcular posições de nós pela diferença entre o tamanho original e o da entrada restante. Essas posições não são deslocadas pelos combinadores.
- Falhas internas continuam relativas à entrada recebida por cada regra. `p-seq`, `p-many` e `parse-all` deslocam o erro até a posição absoluta final, incluindo espaços iniciais.
- Primitivas indicam o início do token esperado. É reportado um erro por execução, sem recuperação de múltiplos erros.

## Cobertura de testes

`parser_test.clj` verifica:

- Os quatro programas válidos da fase 1: declarações; entrada/saída e concatenação; condição/repetição; tradução aninhada.
- Estrutura e campos da AST, conversão de literais, números grandes e booleano falso.
- Precedência, associação à esquerda e alteração do agrupamento por parênteses.
- Todos os comandos, declarações sem inicialização, blocos vazios e controle aninhado.
- Posições absolutas de nós e erros, inclusive com espaços iniciais, múltiplas linhas e caracteres suplementares.
- Construções iniciadas e incompletas após `=`, `+`, comparação, `com` e `senao`.
- Restrições de tradução, palavras reservadas, delimitadores ausentes, programa vazio e entrada restante.
- Aceitação sintática de programas que a próxima fase deverá rejeitar semanticamente.

## Continuação pela pessoa 3

O consumidor deve testar `c/success?` antes de extrair a AST:

```clojure
(let [resultado (p/parse codigo)]
  (if (c/success? resultado)
    (let [[ast _] resultado]
      (check ast {}))
    resultado))
```

`check` ainda será implementada em `plang.type-checker`, com a assinatura exigida `(check ast env)` e uma lista de erros como resultado. O ambiente deve permanecer imutável; auxiliares podem carregar ambientes atualizados entre comandos.

A AST fornece o tipo declarado, os valores literais, os nomes e os filhos de cada operação. O verificador deve tratar incompatibilidades, variáveis não declaradas, condições e regras de operações. Pode usar `:pos` nos diagnósticos. Por exemplo, `definir numero n = "casa";` deve passar no parser e falhar no verificador.

Decisões semânticas que ainda precisam ser registradas pela pessoa 3/grupo:

- Escopo de blocos, sombreamento e redeclaração.
- Uso de variáveis sem inicialização e comportamento de `ler`.
- Combinações não especificadas na matriz, como Regra + Texto.
- Tipos permitidos em condições, entrada e saída.
- Escolha entre interpretador, tradutor ou formatador e seu contrato público.
- Algoritmo fonético: sílabas, acentos, caixa, espaços e tradução aninhada.

Se houver interpretador, manter a lógica pura: receber entradas como dados e retornar ambiente, saídas e entradas restantes. Leitura, impressão e interação real ficam na borda, sob integração da pessoa 4.

## Integração e entrega final

A pessoa 4 deve implementar a entrada externa e ligar parser, verificador e execução. Não verificar tipos após falha sintática, nem executar após falha semântica. Os namespaces novos precisam ser registrados no executor de testes apenas quando existirem.

O relatório de 2 a 3 páginas deve abordar composição funcional, imutabilidade, escolha ordenada, recursão à esquerda, clareza e tamanho do código, qualidade dos erros, decisões da gramática e uso de IA. A implementação recebeu auxílio de IA para análise, elaboração, documentação e testes; o grupo deve revisar e justificar esse uso.

A escolha ordenada de `p-or` está demonstrada nos testes da biblioteca. Não inventar ambiguidade da DSL: a análise de um caso real e a comparação com Lark dependem da conferência do código original.

Para comparar a derivação original com a AST, usar:

```text
definir regra res = traduzir("casa" com 'p');
```

A AST correspondente tem programa → declaração (`:tipo-dado :regra`, `:nome "res"`) → tradução → literal de texto `"casa"` e literal de consoante `\p`. Tokens e regras intermediárias da árvore de análise não aparecem na AST.

A demonstração final deve incluir um programa válido, um erro de sintaxe e um erro de tipo, além da derivação comparada com a AST. A execução completa depende dos módulos ainda pendentes.

## Referências

- **Projeto Final – DSL**: orientações da fase 2, combinadores, requisitos funcionais e avaliação.
- **DSL Língua do P**: documentação da fase 1, tokens, tipos, EBNF, exemplos e derivação.
- [Clojure](https://clojure.org/).
