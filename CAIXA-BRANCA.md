# Análise de Caixa-Branca — Fase 2

## 1. Escopo e procedimento

A análise considera o código original liberado em `atualizacao-fase2`, integrado em `src/main/java/br/edu/biblioteca`. Conforme o LEIAME da atualização, `RegrasBiblioteca` foi mantida sem correções: os testes avaliam o comportamento da implementação, inclusive seus defeitos.

O `pom.xml` foi atualizado com JaCoCo 0.8.12. Para gerar o relatório local:

```bash
mvn clean test
```

O relatório HTML é gerado em `target/site/jacoco/index.html`.

**Medições:** não foi possível executar Maven/JaCoCo no ambiente em que esta alteração foi preparada (Maven não está instalado e o ambiente não conseguiu acessar o GitHub para clonar o repositório). Por isso, os percentuais de cobertura antes/depois não são informados aqui como se tivessem sido medidos. Após executar `mvn clean test`, preencher a tabela com os valores apresentados pelo JaCoCo para `RegrasBiblioteca`.

| Momento | Cobertura de instruções | Cobertura de ramos |
|---|---:|---:|
| Suíte da Fase 1, antes dos testes adicionais | Pendente de medição | Pendente de medição |
| Suíte completa, após testes da Fase 2 | Pendente de medição | Pendente de medição |

Testes adicionais de cobertura: `CoberturaCaixaBrancaTest`. Eles exercitam a condição combinada de multa e atraso em `podeEmprestar`, os caminhos de lista vazia/um elemento e o ramo de teto de `multaTotalCentavos`.

## 2. Complexidade ciclomática e conjuntos-base

Convenção do enunciado: cada `if`, `for`, `while`, `case` e operador ternário é um nó predicado. Operadores `&&` e `||` e chamadas a outros métodos não acrescentam nós predicados.

A fórmula geral é (V(G)=E-N+2P), com (P=1) para cada grafo conectado. Também se usa (V(G)=D+1), em que (D) é o número de nós predicados, e a contagem de regiões do grafo.

### 2.1. `multaCentavos`

Predicados: (1) tipo é PROFESSOR?; (2) dias cobrados são menores ou iguais a 11? Portanto, (V(G)=2+1=3).

```mermaid
flowchart TD
    A([Início]) --> B{tipo == PROFESSOR?}
    B -- Sim --> C[dias = max(0, atraso - 2)]
    B -- Não --> D[dias = atraso]
    C --> E{dias <= 11?}
    D --> E
    E -- Sim --> F[multa = dias * 100]
    E -- Não --> G[multa = 1000 + (dias - 10) * 200]
    F --> H([Retorna multa])
    G --> H
```

| Caminho | Sequência | Caso de teste representativo |
|---|---|---|
| P1 | Professor → primeira faixa | `MultaCentavosTest.multaCorretaParaProfessor` (4 dias) |
| P2 | Professor → segunda faixa | `MultaCentavosTest.multaCorretaParaProfessor` (14 dias) |
| P3 | Não professor → primeira faixa | `MultaCentavosTest.multaCorretaParaAlunoEVisitante` (5 dias) |

### 2.2. `podeRenovar`

Predicados: (1) tipo é PROFESSOR? (operador ternário); (2) condição booleana de renovação `renovacoesFeitas < maximo && !possuiReserva && !emAtraso`. Pela convenção da disciplina, os operadores `&&` não são contados separadamente. Logo, (V(G)=2+1=3).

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

| Caminho | Sequência | Caso de teste representativo |
|---|---|---|
| P1 | Professor → condição final verdadeira | `PodeRenovarTest.renovacaoPermitidaAbaixoDoLimite` (PROFESSOR, 1) |
| P2 | Não professor → condição final verdadeira | `PodeRenovarTest.renovacaoPermitidaAbaixoDoLimite` (ALUNO, 1) |
| P3 | Não professor → condição final falsa | `PodeRenovarTest.renovacaoNegadaQuandoExisteReserva` (ALUNO) |

Observação: a classe VISITANTE percorre o caminho de não professor e evidencia defeito funcional: a implementação atual permite sua renovação em certas entradas, embora a especificação proíba.

### 2.3. `multaTotalCentavos`

Predicados: (1) array é nulo?; (2) condição do `for`; (3) total ultrapassa o teto? Portanto, (V(G)=3+1=4).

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
    F -- Não --> H[ mantém total ]
    G --> I([Retorna total])
    H --> I
```

| Caminho | Sequência | Caso de teste representativo |
|---|---|---|
| P1 | Array nulo → exceção | `MultaTotalCentavosTest.arrayNuloLancaIllegalArgumentException` |
| P2 | Array vazio → laço não entra → teto não atingido | `CoberturaCaixaBrancaTest.multaTotalDeListaVaziaDeveSerZero` |
| P3 | Laço executa → teto não atingido | `CoberturaCaixaBrancaTest.multaTotalDeUmEmprestimoDeveIncluirPrimeiroElemento` (também evidencia o índice inicial incorreto) |
| P4 | Laço executa → teto ultrapassado | `CoberturaCaixaBrancaTest.multaTotalAcimaDoTetoDeveRetornarTetoDeCemReais` |

## 3. Observações sobre os caminhos e defeitos

A análise estática do código confirma defeitos já revelados pela suíte de caixa-preta, entre eles: início do laço de `multaTotalCentavos` no índice 1, atribuição de 5000 quando o teto total deveria ser 10000, limite de renovação de professor igual a 4 e ausência de algumas validações previstas no Anexo A. Esses defeitos não foram corrigidos, conforme orientação expressa do professor.

## 4. Pendências de validação

- Executar `mvn clean test` em ambiente com JDK 17+ e Maven.
- Conferir os percentuais reais de instruções e ramos no relatório JaCoCo e preencher a tabela da seção 1.
- Confirmar no relatório se todos os ramos de `RegrasBiblioteca` foram cobertos; caso reste algum ramo, registrar aqui a justificativa específica.
- Conferir o número de falhas de testes contra o código liberado e atualizar `DEFEITOS.md` somente com falhas novas desta fase, sem duplicar registros da Fase 1.
