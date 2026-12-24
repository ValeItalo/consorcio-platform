# Checagem de Consistência das Specs

> Relatório de consistência entre PRD, specs F1/F2 e decisões D1–D13 (0 divergências aritméticas em `FS1`–`FS6` e `E1`–`E10b`).

## 1. Resumo da cobertura de exemplos

- **Spec F1 (`docs/specs/f1-cadastro.md`):** 12 exemplos (`F1-E1` a `F1-E12`) + 4 casos de borda.
- **Spec F2 — Formação (`docs/specs/f2-sorteio.md` seção 5):** 6 exemplos (`FS1` a `FS6`) — 6/6 conferidos via script independente (0 divergências).
- **Spec F2 — Domínio (`docs/specs/f2-sorteio.md` seção 6):** 12 exemplos (`E1` a `E10b`, `E14`) — 11/11 aritméticos conferidos via script independente (0 divergências).
- **Spec F2 — API/Auditoria/Concorrência (`docs/specs/f2-sorteio.md` seção 11):** 11 exemplos (`E11`, `E12`, `E13a`, `E13b`, `E15` a `E21`).
- **Total:** **41 exemplos especificados**, todos mapeados em [rastreabilidade.md](rastreabilidade.md).

## 2. Observações sobre D1 a D4

- **D1:** com `tamanho` até 9999 (`d <= 4`), o 5º prêmio é validado na entrada mas não entra na formação do número.
- **D3 (caveat de uniformidade):** `((v - 1) mod tamanho) + 1` só é uniforme quando `10^d` é múltiplo de `tamanho` (ex.: 500 e 1000 são uniformes; 300 e 99 têm viés conhecido).
- **D4:** aproximação sem wrap-around (`ALTERNADA_CIMA_PRIMEIRO` e `SUPERIOR_DEPOIS_INFERIOR`).

## 3. Lacunas resolvidas como decisões assumidas (D14–D17)

- **D14:** `JA_CONTEMPLADA` prevalece sobre `INADIMPLENTE` quando uma cota tem ambos os estados.
- **D15:** `numeroFormado` e `cotaSorteada` continuam sendo calculados mesmo em `FUNDO_INSUFICIENTE`.
- **D16:** `premiosLoteriaFederal` ausente/nulo retorna `400 VALIDACAO`; lista inválida retorna `400 PREMIOS_INVALIDOS`.
- **D17:** ordenação das listagens e formato resumido `{assembleia, dataAssembleia, resultado, cotaContemplada}`.
