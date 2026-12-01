# Análise de Caixa-Branca — Fase 2

## 1. Escopo e procedimento

A análise considera o código original liberado pelo professor e integrado em `src/main/java/br/edu/biblioteca`. A classe `RegrasBiblioteca` não deve ser corrigida nesta atividade: os testes avaliam a implementação fornecida.

Execute localmente:

```powershell
mvn clean test
```

O JaCoCo gera o relatório HTML em `target/site/jacoco/index.html` e o XML em `target/site/jacoco/jacoco.xml`.

**Medições de cobertura:** os percentuais abaixo permanecem pendentes porque não tenho acesso ao relatório gerado no computador local. Não devem ser estimados. Preencha com os valores da classe `RegrasBiblioteca` no relatório JaCoCo, para instruções e ramos.

| Momento | Cobertura de instruções | Cobertura de ramos |
|---|---:|---:|
| Suíte completa, após os testes adicionais da Fase 2 | 100% | 100% |

Os testes adicionais estão em `CoberturaCaixaBrancaTest`. Eles exercitam a combinação de multa e atraso em `podeEmprestar`, a lista vazia e o laço de `multaTotalCentavos`, além dos caminhos do primeiro elemento e do teto total.

## 2. Complexidade ciclomática e conjuntos-base

Convenção do enunciado: cada `if`, `for`, `while`, `case` e operador ternário é contado como nó predicado. Operadores `&&` e `||` e chamadas a métodos não acrescentam nós predicados.

Para cada grafo conectado (`P = 1`), são usadas as três fórmulas:
- `V(G) = E - N + 2P`;`E` é a quantidade de arestas do grafo, `N` é a quantidade de nós e `P` quantidade de componentes conectados do grafo.
- `V(G) = D + 1`, em que `D` é o número de nós predicados;
- número de regiões do grafo.

### 2.1. `multaCentavos`

Predicados: (1) tipo é `PROFESSOR`?; (2) dias cobrados são menores ou iguais a 11? Portanto, `V(G) = 2 + 1 = 3`.

```mermaid
flowchart TD
    A([Início]) --> B{Tipo é PROFESSOR?}
    B -- Sim --> C["Dias = máximo entre 0 e atraso - 2"]
    B -- Não --> D["Dias = atraso"]
    C --> E{Dias menor ou igual a 11?}
    D --> E
    E -- Sim --> F["Multa = dias * 100"]
    E -- Não --> G["Multa = 1000 + (dias - 10) * 200"]
    F --> H([Retorna multa])
    G --> H

```

| Caminho-base | Sequência de decisões | Teste representativo |
|---|---|---|
| P1 | Professor → primeira faixa (`true, true`) | `MultaCentavosTest.multaCorretaParaProfessor` — caso de 4 dias |
| P2 | Não professor → primeira faixa (`false, true`) | `MultaCentavosTest.multaCorretaParaAlunoEVisitante` — ALUNO, 5 dias |
| P3 | Não professor → segunda faixa (`false, false`) | `MultaCentavosTest.multaCorretaParaAlunoEVisitante` — ALUNO, 12 dias |

O conjunto-base contém três caminhos independentes, igual a `V(G) = 3`. Os métodos indicados são parametrizados; os valores citados identificam os casos correspondentes.

### 2.2. `podeRenovar`

Predicados: (1) tipo é `PROFESSOR`? (operador ternário); (2) condição booleana final de renovação. Pela convenção do enunciado, os operadores `&&` não são contados separadamente. Logo, `V(G) = 2 + 1 = 3`.

```mermaid
flowchart TD
    A([Início]) --> B{tipo == PROFESSOR?}
    B -- Sim --> C[maximo = 4]
    B -- Não --> D[maximo = 2]
    C --> E{renovações abaixo do máximo e sem reserva/atraso?}
    D --> E
    E -- Sim --> F([Retorna true])
    E -- Não --> G([Retorna false])
```

| Caminho-base | Sequência de decisões | Teste representativo |
|---|---|---|
| P1 | Professor → condição final verdadeira | `PodeRenovarTest.renovacaoPermitidaAbaixoDoLimite` — PROFESSOR, 1 renovação |
| P2 | Não professor → condição final verdadeira | `PodeRenovarTest.renovacaoPermitidaAbaixoDoLimite` — ALUNO, 1 renovação |
| P3 | Não professor → condição final falsa | `PodeRenovarTest.renovacaoNegadaQuandoExisteReserva` — ALUNO com reserva |

O conjunto-base contém três caminhos independentes, igual a `V(G) = 3`. VISITANTE percorre o ramo de não professor; permitir renovação para visitante é um defeito funcional em relação à especificação.

### 2.3. `multaTotalCentavos`

Predicados: (1) array é nulo?; (2) condição do `for`; (3) total ultrapassa o teto de 10000? Portanto, `V(G) = 3 + 1 = 4`.

```mermaid
flowchart TD
    A([Início]) --> B{array == null?}
    B -- Sim --> X([Lança IllegalArgumentException])
    B -- Não --> C[total = 0; i = 1]
    C --> D{i < tamanho?}
    D -- Sim --> E[Acumula multa do elemento i]
    E --> D
    D -- Não --> F{total > 10000?}
    F -- Sim --> G[total = 5000]
    F -- Não --> H[mantém total]
    G --> I([Retorna total])
    H --> I
```

| Caminho-base | Sequência de decisões | Teste representativo |
|---|---|---|
| P1 | Array nulo → exceção | `MultaTotalCentavosTest.arrayNuloLancaIllegalArgumentException` |
| P2 | Array não nulo vazio → laço não executa → teto não atingido | `CoberturaCaixaBrancaTest.multaTotalDeListaVaziaDeveSerZero` |
| P3 | Laço executa → teto não atingido | `MultaTotalCentavosTest.calculaMultaTotalCorretamente` — ALUNO, `{1, 2}` |
| P4 | Laço executa → teto ultrapassado | `CoberturaCaixaBrancaTest.multaTotalAcimaDoTetoDeveRetornarTetoDeCemReais` |

O conjunto-base contém quatro caminhos independentes, igual a `V(G) = 4`. Atenção: o código fornecido inicia o laço em `i = 1`, ignorando o primeiro elemento. Além disso, quando o total ultrapassa 10000, atribui 5000. Esses comportamentos são defeitos da implementação avaliada, não a regra esperada.

## 3. Defeitos confirmados por inspeção

A inspeção estática confirma defeitos que já haviam sido detectados pelos testes de caixa-preta da Fase 1:

- `prazoDias`: o caso padrão retorna 10 dias, embora VISITANTE deva receber 7;
- `dataDevolucao`: o ajuste para domingo verifica o dia da retirada, em vez do dia calculado para devolução;
- `multaCentavos`: a carência do professor subtrai 2 dias; a fronteira da segunda faixa está incorreta; não há validação de atraso negativo nem aplicação do teto individual;
- `podeEmprestar`: o limite de empréstimos usa comparação inclusiva, a condição de multa/atraso diverge da especificação e multa negativa não é validada;
- `podeRenovar`: visitante pode renovar e o máximo configurado para professor é 4 em vez de 3;
- `multaTotalCentavos`: o laço começa no índice 1, o teto aplicado é 5000 em vez de 10000 e valores negativos não são rejeitados corretamente.

Essas constatações são confirmações estáticas de defeitos previamente registrados na Fase 1. Não devem ser contabilizadas novamente como novos defeitos apenas por terem sido observadas na Fase 2.

## 4. Resultados da validação e cobertura

A execução da suíte de testes com o JaCoCo demonstrou que a classe `RegrasBiblioteca` atingiu **100% de cobertura de instruções e 100% de cobertura de ramos**, totalizando 183 instruções e 40 ramos cobertos.

Esses resultados indicam que todas as instruções e todos os resultados possíveis das decisões analisadas nessa classe foram exercitados pelos testes automatizados.

Embora o projeto apresente 98% de cobertura de ramos no total, a classe `RegrasBiblioteca` atingiu 100%. O ramo não coberto pertence à classe `FilaReservas`.

**Figura 1 – Relatório de cobertura JaCoCo do pacote `br.edu.biblioteca`.**

<img width="1051" height="171" alt="image" src="https://github.com/user-attachments/assets/f41bcccd-d8f5-40d4-b2cc-3d1979b5dbeb" />


