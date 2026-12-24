# Relatório de Execução — Consórcio Platform (Fase 1 + MVP Angular)

## Resumo Consolidado

Projeto reconstruído fora do OneDrive em `C:\dev\consorcio-platform` a partir do repositório GitHub (`ValeItalo/consorcio-platform`), contendo:

- **Documentação SDD:** PRD, glossário, registro de decisões (`D1`–`D17`), aprovações, specs F1 e F2, checagem de consistência e matriz de rastreabilidade.
- **Backend Java 21 + Spring Boot 3.4.5:**
  - Domínio puro em `com.consorcioplatform.apuracao.dominio` (sem Spring/JPA/Jackson/I/O, verificado via ArchUnit).
  - F1 (grupos e cotas) e F2 (apuração por sorteio, snapshots imutáveis, verificação de reprodutibilidade e controle de concorrência com `@Version` + unique constraint).
  - Migrações Flyway (`V1`, `V2`), banco H2 em memória, erros em `ProblemDetail` (RFC 7807) com `code`, CI GitHub Actions e JaCoCo `0.8.13`.
- **Front-end Angular 19 (`frontend/`):**
  - Standalone components + signals, proxy `/api`, gestão de grupos, cotas, apuração de sorteio com trilha passo a passo e auditoria de reprodutibilidade.

## Versões escolhidas

- Java 21 (`maven.compiler.release=21`)
- Spring Boot `3.4.5`
- Maven Wrapper `3.9.9`
- ArchUnit `1.4.0`
- JaCoCo `0.8.13`
- Angular `19.2`
