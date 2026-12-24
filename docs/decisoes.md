# Registro de decisões

Cada linha é uma decisão que complementa o PRD e as specs. Status:
**fechada** (decisão do dono do projeto ou consequência direta do PRD),
**assumida** (suposição a validar pelo dono do projeto), **proposta ao PRD** ou
**proposta à spec**.

> Somente o dono do projeto altera o status de uma decisão existente.
> D1 a D4 são suposições sobre regras de consórcio e devem ser confrontadas com
> a regra oficial antes da execução 2.

| ID | Decisão | Status |
|---|---|---|
| D1 | **Formação da cota sorteada:** o número vem dos 5 prêmios da Loteria Federal (cada prêmio com 5 dígitos). Sendo `d` a quantidade de dígitos de `tamanho` do grupo, o número formado concatena o **último dígito (unidade)** dos prêmios 1º até `d`-ésimo, nessa ordem. Ex.: tamanho 500 (3 dígitos) usa as unidades dos prêmios 1º, 2º e 3º. | assumida |
| D2 | **Uma cota contemplada por apuração** (por assembleia, na modalidade sorteio). | assumida |
| D3 | **Número fora da faixa:** se o número formado `v` for 0 ou maior que `tamanho`, a cota sorteada é `tamanho` quando `v = 0`, e `((v - 1) mod tamanho) + 1` nos demais casos. Sempre cai em 1..tamanho. **Caveat:** o módulo só distribui de forma uniforme quando a quantidade de números possíveis (10 elevado a `d`) é múltiplo de `tamanho` (ex.: 500 cotas com 3 dígitos: 1000 é múltiplo de 500; 300 cotas com 3 dígitos: não é). Não deve ser apresentado como regra neutra ou oficial. | assumida |
| D4 | **Aproximação sem "dar a volta":** nunca passa de `tamanho` para 1 nem de 1 para `tamanho`. Estratégia padrão `ALTERNADA_CIMA_PRIMEIRO` (sorteada, +1, -1, +2, -2...); segunda estratégia disponível `SUPERIOR_DEPOIS_INFERIOR`. Quando um lado acaba, segue-se só pelo outro. | assumida |
| D5 | O resultado da Loteria Federal é **entrada manual** da API (5 prêmios). Nenhuma consulta online. Garante apuração reproduzível. | fechada |
| D6 | Cota **não cadastrada** (sem consorciado) nunca participa; vira passo "pulada, NAO_CADASTRADA" no registro. | assumida |
| D7 | O **fundo é verificado antes** de procurar cota. Se `fundoDisponivel < valorCredito`, o resultado é `SEM_CONTEMPLACAO` com motivo `FUNDO_INSUFICIENTE` e nenhum passo de aproximação. | assumida |
| D8 | Grupo tem `modalidadesPermitidas` (SORTEIO, LANCE_LIVRE, LANCE_FIXO). Na Fase 1 só SORTEIO tem comportamento; apurar sorteio exige SORTEIO permitido. | fechada (princípio do PRD: modalidades parametrizáveis) |
| D9 | O fundo disponível é informado/ajustado manualmente pela administradora (o cálculo real do fundo está fora do escopo do PRD). | fechada |
| D10 | Sem autenticação nem autorização na PoC. | fechada |
| D11 | Consorciado: apenas `nome` (obrigatório) e `email` (opcional), sempre fictícios. Sem CPF. | fechada |
| D12 | Uma apuração por `(grupo, número da assembleia)`. Repetir retorna conflito. | fechada |
| D13 | Cada apuração grava a **versão das regras** (hoje `"1"`). A verificação de reprodutibilidade só recalcula quando a versão gravada é igual à versão atual do código. | fechada |
| D14 | **Precedência de motivo de pulo:** quando uma cota cadastrada está simultaneamente `contemplada = true` e `situacao = INADIMPLENTE` (possível via F1 R1.5), o motivo registrado no passo é `JA_CONTEMPLADA`, pois a contemplação é definitiva. | assumida |
| D15 | **Cálculo em `FUNDO_INSUFICIENTE`:** mesmo quando `fundoDisponivel < valorCredito`, os prêmios são validados e `numeroFormado` e `cotaSorteada` são calculados; apenas a busca/aproximação é pulada (`passos` vazio). | assumida |
| D16 | **Validação de `premiosLoteriaFederal` ausente ou nulo na API:** campo ausente ou `null` retorna `400 VALIDACAO`; lista presente porém com quantidade ≠ 5, item nulo, tamanho ≠ 5 ou caracteres não numéricos retorna `400 PREMIOS_INVALIDOS`. | assumida |
| D17 | **Listagens e ordenação:** `GET /grupos/{id}/assembleias` retorna itens resumidos `{assembleia, dataAssembleia, resultado, cotaContemplada}` ordenados por `assembleia` crescente; `GET /grupos` retorna ordenada por `criadoEm` crescente. | assumida |
| D18 | **Evolução para Regra v2 — Formação equiprovável da cota sorteada (varredura 1º ao 5º prêmio + descarte de faixa excluída):** para garantir 0% de viés em qualquer tamanho de grupo `N` (2 a 9999), define-se o limite justo `M = floor(100000 / N) * N`. Percorrem-se os prêmios de 5 dígitos (`00000` a `99999`) do 1º ao 5º; o primeiro prêmio com `valor < M` é aceito e gera `cotaSorteada = (valor % N == 0) ? N : (valor % N)`. Prêmios com `valor >= M` são descartados (faixa excluída). No caso extremo de todos os 5 prêmios caírem em `>= M`, aplica-se fallback determinístico no 5º prêmio. Evolui `VERSAO_REGRAS` para `"2"`. | fechada (decisão do dono do projeto) |
| D19 | **Aproximação circular (`ALTERNADA_CIRCULAR`):** adiciona estratégia alternada em anel (`sorteada`, `+1`, `-1`, `+2`, `-2` com wrap-around `tamanho -> 1` e `1 -> tamanho`) para eliminar efeito de ponta, mantendo `ALTERNADA_CIMA_PRIMEIRO` e `SUPERIOR_DEPOIS_INFERIOR` disponíveis (SOLID OCP). | fechada (decisão do dono do projeto) |
