# Spec F2: Apuração da contemplação por sorteio

> Origem: [PRD](../prd.md), feature F2
> Decisões relacionadas: D1 a D9, D12 e D13 em [decisoes.md](../decisoes.md)
> Metodologia: PRD → Spec → Testes (TDD) → Implementação

## 1. Objetivo e escopo

Apurar qual cota de um grupo é contemplada em uma assembleia, usando o resultado
da Loteria Federal e respeitando o fundo disponível do grupo, com registro de
auditoria completo e apuração reproduzível.

**Fora do escopo:** lance livre, lance fixo e desempate entre lances (Fase 2);
parcelas e extrato (Fase 3); consulta online à Loteria Federal (D5).

## 2. Entradas da apuração (domínio)

| Entrada | Descrição |
|---|---|
| tamanho | Quantidade de cotas do grupo (2 a 9999) |
| valorCredito | Crédito do grupo (BigDecimal, escala 2) |
| fundoDisponivel | Fundo do grupo na assembleia (BigDecimal, escala 2) |
| estrategia | `ALTERNADA_CIMA_PRIMEIRO` ou `SUPERIOR_DEPOIS_INFERIOR` |
| premios | Lista com os 5 prêmios da Loteria Federal, cada um com exatamente 5 dígitos numéricos (texto) |
| cotas | Lista de cotas **cadastradas**, cada uma com `numero`, `situacao` (adimplente/inadimplente) e `contemplada` |

## 3. Saídas (domínio)

- `versaoRegras`: versão das regras de apuração (constante do domínio, hoje `"1"`)
- `resultado`: `CONTEMPLADA` ou `SEM_CONTEMPLACAO`
- `motivo`: nulo, `FUNDO_INSUFICIENTE` ou `NENHUMA_COTA_APTA`
- `numeroFormado`, `cotaSorteada`, `cotaContemplada` (ou nulo)
- `creditoContemplado` (ou nulo), `fundoAnterior`, `fundoRestante`
- `passos`: lista ordenada de `{cota, resultado: APTA|PULADA, motivo: NAO_CADASTRADA|INADIMPLENTE|JA_CONTEMPLADA|nulo}`

## 4. Regras

- **R1.** A cota sorteada é derivada dos prêmios da Loteria Federal conforme D1 e D3 (seção 5).
- **R2.** Só participa cota **cadastrada**, **adimplente** e **ainda não contemplada** (D6).
- **R3.** O fundo é verificado **antes** da busca: se `fundoDisponivel < valorCredito`,
  o resultado é `SEM_CONTEMPLACAO` com motivo `FUNDO_INSUFICIENTE` e `passos` vazio (D7).
- **R4.** Se a cota sorteada não participa, aplica-se a aproximação da estratégia
  do grupo, sem dar a volta (D4):
  - `ALTERNADA_CIMA_PRIMEIRO`: sorteada, +1, -1, +2, -2... Números fora de 1..tamanho
    são ignorados (sem registrar passo); quando um lado acaba, segue-se pelo outro.
  - `SUPERIOR_DEPOIS_INFERIOR`: sorteada, +1, +2... até `tamanho`; depois -1, -2... até 1.
- **R5.** A primeira cota apta encontrada é contemplada (D2). Cada cota examinada
  gera um passo, na ordem do exame.
- **R6.** A contemplação consome `valorCredito` do fundo: `fundoRestante = fundoAnterior - valorCredito`.
  Sem contemplação, `fundoRestante = fundoAnterior`.
- **R7.** Se nenhuma cota é apta, o resultado é `SEM_CONTEMPLACAO` com motivo
  `NENHUMA_COTA_APTA` e o fundo não muda.
- **R8.** Mesma entrada e mesma versão das regras produzem sempre o mesmo
  resultado (reprodutibilidade). O domínio não usa relógio, aleatoriedade nem I/O.
- **R9.** Nenhuma cota é contemplada duas vezes. Contemplação não equivale a
  crédito liberado: `creditoLiberado` permanece `false`.

## 5. Formação da cota sorteada

Sendo `d` = quantidade de dígitos de `tamanho`:

1. `numeroFormado` = inteiro formado pelos **últimos dígitos (unidades)** dos
   prêmios 1º ao `d`-ésimo, concatenados nessa ordem.
2. `cotaSorteada` = `tamanho` se `numeroFormado` = 0; senão `((numeroFormado - 1) mod tamanho) + 1`.

> Nota: D1 e D3 são suposições (ver `decisoes.md`). O módulo só é uniforme
> quando 10 elevado a `d` é múltiplo de `tamanho`.

Validações: exatamente 5 prêmios; cada um com exatamente 5 caracteres numéricos;
`tamanho` entre 2 e 9999. Violação: `IllegalArgumentException` no domínio
(a API traduz para 400 `PREMIOS_INVALIDOS`).

| ID | tamanho | Prêmios (1º ao 5º) | numeroFormado | cotaSorteada |
|---|---|---|---|---|
| FS1 | 500 | 54213, 87610, 02950, 11112, 99999 | 300 | 300 |
| FS2 | 500 | 00000, 00000, 00000, 00000, 00000 | 0 | 500 |
| FS3 | 500 | 10007, 20003, 30002, 40009, 50001 | 732 | 232 |
| FS4 | 500 | 00005, 00000, 00001, 00000, 00000 | 501 | 1 |
| FS5 | 1000 | 00001, 00002, 00003, 00004, 00009 | 1234 | 234 |
| FS6 | 99 | 00009, 00009, 00001, 00001, 00001 | 99 | 99 |

## 6. Exemplos de apuração (domínio)

Cenário base, salvo indicação: grupo de 500 cotas, **todas cadastradas,
adimplentes e não contempladas**, crédito 5000.00, fundo 10000.00, estratégia
`ALTERNADA_CIMA_PRIMEIRO`. Nos exemplos, a `cotaSorteada` é dada diretamente.

| ID | Situação | Resultado esperado |
|---|---|---|
| E1 | Sorteada 300, apta | `CONTEMPLADA` 300; fundo restante 5000.00; passos: [300 APTA] |
| E2 | Sorteada 300, já contemplada; 301 apta | Contempla 301; passos: [300 PULADA JA_CONTEMPLADA, 301 APTA] |
| E3 | Sorteada 300 contemplada; 301 inadimplente; 299 apta | Contempla 299; passos: [300 PULADA JA_CONTEMPLADA, 301 PULADA INADIMPLENTE, 299 APTA] |
| E4 | Fundo 4000.00 (menor que o crédito) | `SEM_CONTEMPLACAO`, `FUNDO_INSUFICIENTE`; fundo continua 4000.00; passos vazios |
| E5 | Fundo exatamente 5000.00 | Contempla; fundo restante 0.00 |
| E6 | Sorteada 500 (última), contemplada | Contempla 499; passos: [500 PULADA JA_CONTEMPLADA, 499 APTA] (501 ignorada) |
| E7 | Sorteada 1, contemplada | Contempla 2; passos: [1 PULADA JA_CONTEMPLADA, 2 APTA] (0 ignorada) |
| E8 | Grupo de 5 cotas; 1, 2, 4 contempladas; 3 e 5 inadimplentes; sorteada 3 | `SEM_CONTEMPLACAO`, `NENHUMA_COTA_APTA`; fundo inalterado; passos na ordem 3, 4, 2, 5, 1, todos PULADA |
| E9 | Só as cotas 298 e 299 cadastradas (300 e 301 não); sorteada 300 | Contempla 299; passos: [300 PULADA NAO_CADASTRADA, 301 PULADA NAO_CADASTRADA, 299 APTA]; 298 não é examinada |
| E10a | Estratégia `SUPERIOR_DEPOIS_INFERIOR`; sorteada 300 contemplada; 301 inadimplente; 302 contemplada; 303 apta | Contempla 303; passos: 300, 301, 302 PULADA; 303 APTA |
| E10b | Estratégia `SUPERIOR_DEPOIS_INFERIOR`; sorteada 499 contemplada; 500 contemplada; 498 apta | Contempla 498; passos: 499, 500 PULADA; 498 APTA |
| E14 | Executar a mesma entrada duas vezes | Resultados idênticos (incluindo `versaoRegras` e passos) |

## 7. Casos de borda adicionais

- Prêmios com quantidade ≠ 5, prêmio com tamanho ≠ 5 dígitos ou caracteres não numéricos: rejeitados (R1).
- Crédito com mais de 2 casas decimais: rejeitado antes de chegar ao domínio.
- Fundo igual a 0: como o crédito é sempre > 0 (F1), o resultado é `FUNDO_INSUFICIENTE`.

## 8. Teste de invariantes (domínio)

Com `Random` de semente fixa (ex.: 42), gerar pelo menos 1000 cenários aleatórios
(tamanhos 2 a 200, cotas com situações e contemplações aleatórias, prêmios
aleatórios, ambas as estratégias) e verificar, para cada um:

1. Se `CONTEMPLADA`: a cota contemplada existe, é adimplente e não estava contemplada.
2. `fundoRestante = fundoAnterior - valorCredito` se contemplada; senão, igual ao anterior.
3. `fundoRestante ≥ 0`.
4. A ordem dos passos é a definida pela estratégia e não repete cota.
5. Reexecutar a mesma entrada dá o mesmo resultado.
6. Se `SEM_CONTEMPLACAO` por `NENHUMA_COTA_APTA`, nenhuma cota do grupo era apta
   (cadastrada, adimplente e não contemplada) e todos os números de 1 a `tamanho`
   foram examinados.

## 9. Contrato da API

Base: `/api`.

**`POST /grupos/{id}/assembleias`** — apura a assembleia.

```json
{
  "numero": 1,
  "dataAssembleia": "2027-01-10",
  "premiosLoteriaFederal": ["54213", "87610", "02950", "11112", "99999"]
}
```

Resposta `201`:

```json
{
  "grupoId": "…",
  "assembleia": 1,
  "dataAssembleia": "2027-01-10",
  "apuradaEm": "2027-01-10T14:30:00Z",
  "versaoRegras": "1",
  "premiosLoteriaFederal": ["54213", "87610", "02950", "11112", "99999"],
  "estrategia": "ALTERNADA_CIMA_PRIMEIRO",
  "numeroFormado": 300,
  "cotaSorteada": 300,
  "resultado": "CONTEMPLADA",
  "motivo": null,
  "cotaContemplada": 300,
  "creditoContemplado": 5000.00,
  "fundoAnterior": 10000.00,
  "fundoRestante": 5000.00,
  "passos": [ { "cota": 300, "resultado": "APTA", "motivo": null } ]
}
```

**`GET /grupos/{id}/assembleias`** — lista resumida (número, data, resultado, cota contemplada).

**`GET /grupos/{id}/assembleias/{numero}`** — mesmo corpo da resposta de apuração, lido do que foi gravado.

**`GET /grupos/{id}/assembleias/{numero}/verificacao`** — se a `versaoRegras`
gravada for igual à versão atual do código, reexecuta o domínio com a **entrada
gravada** (snapshot) e compara com o resultado gravado (todos os campos do
domínio; `apuradaEm` não entra na comparação):

```json
{ "reproduziu": true, "resultadoOriginal": { … }, "resultadoRecalculado": { … } }
```

Se a versão gravada for diferente da atual, **não recalcula**:

```json
{ "reproduziu": null, "motivo": "VERSAO_DE_REGRAS_DIFERENTE", "versaoGravada": "0", "versaoAtual": "1" }
```

Não existem `PUT`, `PATCH` nem `DELETE` em `/assembleias` (registro imutável): esses
métodos retornam 405.

Códigos de erro adicionais (`code`):

| HTTP | code | Quando |
|---|---|---|
| 400 | `VALIDACAO` | Campos ausentes, `numero` < 1, data inválida |
| 400 | `PREMIOS_INVALIDOS` | Lista ≠ 5 itens, item ≠ 5 dígitos ou não numérico |
| 404 | `GRUPO_NAO_ENCONTRADO` | Grupo inexistente |
| 404 | `ASSEMBLEIA_NAO_ENCONTRADA` | Assembleia inexistente |
| 409 | `ASSEMBLEIA_DUPLICADA` | Já existe apuração para `(grupo, numero)` (inclui violação da restrição única em requisições simultâneas) |
| 409 | `CONFLITO_CONCORRENCIA` | Falha de bloqueio otimista no grupo |
| 422 | `MODALIDADE_NAO_PERMITIDA` | Grupo não permite `SORTEIO` |

## 10. Persistência e auditoria

- Tabela `assembleia`: `id`, `grupo_id`, `numero`, `data_assembleia`,
  `apurada_em` (instante, vindo de um `Clock` injetado), `versao_regras`,
  `premios_loteria_federal` (resultado informado manualmente, original),
  `entrada_json` (snapshot completo da entrada do domínio: tamanho, crédito,
  fundo, estratégia, prêmios e **todas as cotas cadastradas com situação e
  contemplação no momento**), `resultado_json` (inclui os passos), `criada_em`.
  Restrição única `(grupo_id, numero)`.
- **Registro imutável:** a entidade `Assembleia` não tem setters, as colunas são
  `updatable = false` e não há endpoints de alteração ou exclusão.
- A apuração roda em **uma única transação**: carrega grupo e cotas, chama o
  domínio, grava a assembleia, atualiza a cota contemplada (`contemplada = true`,
  `contempladaNaAssembleia = numero`, `creditoLiberado` permanece `false`) e o
  `fundoDisponivel` do grupo.
- **Concorrência:** `Grupo` usa bloqueio otimista (`@Version`). A violação da
  restrição única `(grupo_id, numero)` e a falha de bloqueio otimista devem ser
  capturadas e traduzidas para 409 (`ASSEMBLEIA_DUPLICADA` e
  `CONFLITO_CONCORRENCIA`), com a transação revertida (nenhuma cota, fundo ou
  assembleia parcialmente gravados).
- `SEM_CONTEMPLACAO` também grava a assembleia (para auditoria) e não altera cota
  nem fundo.

## 11. Exemplos de API (viram testes de integração, nomeados pelo ID)

| ID | Dado / Quando | Então |
|---|---|---|
| E11 | Grupo cujas modalidades não incluem `SORTEIO`; POST assembleia | 422 `MODALIDADE_NAO_PERMITIDA`; nada gravado |
| E12 | Já existe assembleia 1; POST assembleia 1 de novo | 409 `ASSEMBLEIA_DUPLICADA`; cota e fundo inalterados |
| E13a | POST com 4 prêmios | 400 `PREMIOS_INVALIDOS` |
| E13b | POST com prêmio `"12a45"` | 400 `PREMIOS_INVALIDOS` |
| E15 | Grupo de 3 cotas (1, 2, 3 cadastradas), fundo 30000.00, crédito 5000.00; 4 apurações sequenciais (assembleias 1 a 4) | As 3 primeiras contemplam cotas **distintas**; a 4ª é `SEM_CONTEMPLACAO` com `NENHUMA_COTA_APTA`; fundo final 15000.00 |
| E16 | Grupo de 500 cotas com a cota 300 cadastrada (basta ela), crédito 5000.00, fundo 10000.00; POST assembleia com os prêmios do FS1 | 201 com o corpo do exemplo da seção 9; cota 300 passa a `contemplada` = true e `creditoLiberado` = false; fundo do grupo = 5000.00 |
| E17 | GET `/verificacao` de uma assembleia gravada na versão atual | `reproduziu` = true; `resultadoRecalculado` igual ao `resultadoOriginal`, comparados campo a campo |
| E18 | GET assembleia inexistente | 404 `ASSEMBLEIA_NAO_ENCONTRADA` |
| E19 | Duas requisições **simultâneas** (duas threads, mesma largada) para o mesmo `(grupo, numero)` | Exatamente uma responde 201 e a outra 409 (`ASSEMBLEIA_DUPLICADA` ou `CONFLITO_CONCORRENCIA`); nunca 500; estado final consistente: uma só cota contemplada e fundo reduzido uma única vez |
| E20 | PUT, PATCH e DELETE em `/grupos/{id}/assembleias/{numero}` | 405 em todos; assembleia inalterada |
| E21 | Assembleia gravada com `versao_regras` = "0" (inserida pelo teste); GET `/verificacao` | 200 com `reproduziu` = null e `motivo` = `VERSAO_DE_REGRAS_DIFERENTE`; nada recalculado |

## 12. Critérios de aceite

- Cada regra (R1 a R9) tem ao menos um exemplo coberto por teste.
- Todos os IDs de exemplo (FS1 a FS6, E1 a E21) existem como teste (nome do método começa com o ID).
- Decisões D1 a D4 implementadas como descritas, sem apresentá-las como regra oficial.
