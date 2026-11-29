# Projeto de Teste de Software — Sistema de Biblioteca

Repositório com a suíte de testes de caixa-preta (Fase 1), a análise de caixa-branca (Fase 2) e a implementação TDD da fila de reservas (Fase 3).

## Equipe
- Diego Amorim Vidal
- André Queiroz Medeiros
- Antonio Carlos Ferreira de Souza

## Requisitos
- JDK 17 ou superior
- Apache Maven 3.8 ou superior

## Estrutura
- `src/main/java/br/edu/biblioteca/RegrasBiblioteca.java`: código-fonte fornecido pelo professor, mantido sem correções.
- `src/main/java/br/edu/biblioteca/TipoUsuario.java`: enum de tipos de usuário.
- `src/main/java/br/edu/biblioteca/FilaReservas.java`: classe desenvolvida por TDD na Fase 3.
- `src/test/java/br/edu/biblioteca/`: testes das três fases, incluindo `FilaReservasTest` e `CoberturaCaixaBrancaTest`.
- `PLANO-DE-TESTES.md`: partições de equivalência, valores-limite e rastreabilidade da Fase 1.
- `DEFEITOS.md`: registro das 67 falhas da Fase 1 e confirmação estática na Fase 2.
- `CAIXA-BRANCA.md`: grafos, complexidade ciclomática, caminhos-base e tabela para medições JaCoCo.
- `USO-DE-IA.md`: registro do apoio de IA e da revisão humana nas três fases.

## Como executar
Na raiz do repositório:

```bash
mvn clean test
```

O relatório JaCoCo é gerado em `target/site/jacoco/index.html`.

Para executar apenas os testes da fila:

```bash
mvn -Dtest=FilaReservasTest test
```

**Atenção:** os testes de `RegrasBiblioteca` são derivados da especificação. Como o código-fonte entregue pelo professor contém defeitos conhecidos, algumas falhas são esperadas e não devem ser corrigidas alterando a classe sob teste. A configuração do Surefire mantém `testFailureIgnore=true`, mas isso não significa que todos os testes passaram.

## Histórico TDD
Os commits da Fase 3 usam os prefixos `[red]`, `[green]` e `[refactor]` para distinguir teste primeiro, implementação mínima e refatoração.
