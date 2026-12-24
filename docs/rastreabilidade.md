# Matriz de Rastreabilidade — Fase 1

Mapeamento completo **Regra → Exemplo(s) → Teste(s) automatizado(s)** para todas as regras das specs F1 e F2 e todos os **41 IDs de exemplo** (`F1-E1`–`F1-E12`, `FS1`–`FS6`, `E1`–`E10b`, `E11`–`E21`).

---

## 1. Spec F1 — Cadastro de grupos e cotas (`docs/specs/f1-cadastro.md`)

| Regra F1 | Exemplo(s) | Classe e método(s) de teste |
|---|---|---|
| Modelo Grupo (criação, limites, padrão, Location) | F1-E1, F1-E2, F1-E3, F1-E4 | `CadastroGrupoECotaIntegrationTest`: `F1_E1_criarGrupoValido_retorna201ComEstrategiaPadraoELocation`, `F1_E2_criarGrupoComTamanho1_retorna400Validacao`, `F1_E3_criarGrupoComValorCreditoZero_retorna400Validacao`, `F1_E4_criarGrupoComModalidadesVazias_retorna400Validacao` |
| **R1.1** `tamanho` e `valorCredito` imutáveis | *(garantido por ausência de setters/endpoint de edição; `updatable = false` na entidade `Grupo`)* | `Grupo` (modelo imutável nos campos) |
| **R1.2** Número da cota entre 1 e `tamanho` | F1-E6, F1-E7, F1-E8, borda 9999 | `CadastroGrupoECotaIntegrationTest`: `F1_E6_criarCotaValida_retorna201ComPadroesCorretos`, `F1_E7_criarCotaAcimaDoTamanho_retorna422NumeroCotaForaDaFaixa`, `F1_E8_criarCotaZero_retorna400Validacao`, `bordaF1_grupoTamanho9999ECota9999_aceita` |
| **R1.3** Sem número duplicado no mesmo grupo | F1-E9 | `CadastroGrupoECotaIntegrationTest`: `F1_E9_criarCotaDuplicada_retorna409CotaDuplicada` |
| **R1.4** Cota nasce `ADIMPLENTE`, `contemplada = false`, `creditoLiberado = false` | F1-E6 | `CadastroGrupoECotaIntegrationTest`: `F1_E6_criarCotaValida_retorna201ComPadroesCorretos` |
| **R1.5** Alternar situação sem desfazer contemplação | F1-E10, borda inexistente | `CadastroGrupoECotaIntegrationTest`: `F1_E10_alterarSituacaoCotaParaInadimplente_mantemContempladaInalterada`, `bordaF1_patchSituacaoCotaInexistente_retorna404CotaNaoEncontrada` |
| **R1.6** Ajustar `fundoDisponivel` ≥ 0 | F1-E11, borda negativo | `CadastroGrupoECotaIntegrationTest`: `F1_E11_ajustarFundoDisponivel_retorna200ComNovoValor`, `bordaF1_patchFundoNegativo_retorna400Validacao` |
| **R1.7** Rejeitar valores monetários com > 2 casas decimais | F1-E5 | `CadastroGrupoECotaIntegrationTest`: `F1_E5_criarGrupoComValorCreditoTresCasasDecimais_retorna400Validacao`; `ApuradorSorteioTest`: `borda_valorCreditoComMaisDeDuasCasasDecimais_rejeitado` |
| **R1.8** Dados fictícios sem CPF; validação de e-mail | F1-E6, borda e-mail | `CadastroGrupoECotaIntegrationTest`: `F1_E6_criarCotaValida_retorna201ComPadroesCorretos`, `bordaF1_emailFormatoInvalido_retorna400Validacao` |
| Contrato API (404 grupo inexistente, listagem ordenada) | F1-E12, listagem | `CadastroGrupoECotaIntegrationTest`: `F1_E12_criarCotaEmGrupoInexistente_retorna404GrupoNaoEncontrado`, `bordaF1_listarCotasOrdenadasPorNumeroEListarGrupos` |

---

## 2. Spec F2 — Apuração por sorteio (`docs/specs/f2-sorteio.md`)

| Regra F2 | Exemplo(s) | Classe e método(s) de teste |
|---|---|---|
| **R1** Formação da cota sorteada e validação dos prêmios (D1, D3) | FS1, FS2, FS3, FS4, FS5, FS6, E13a, E13b, E16 | `FormadorDeCotaSorteadaTest`: `FS1_tamanho500_numeroDentroDaFaixa`, `FS2_tamanho500_numeroZeroMapeiaParaTamanho`, `FS3_tamanho500_numeroAcimaDoTamanhoAplicaModulo`, `FS4_tamanho500_numero501MapeiaPara1`, `FS5_tamanho1000_usaQuatroDigitosEAplicaModulo`, `FS6_tamanho99_usaDoisDigitos`, `rejeitaTamanhoForaDaFaixa`, `rejeitaPremiosInvalidos`; `AssembleiaIntegrationTest`: `E13a_quatroPremios_retorna400PremiosInvalidos`, `E13b_premioNaoNumerico_retorna400PremiosInvalidos`, `E16_apuracaoCompletaComPremiosFS1_atualizaCotaEFundoEGravaAuditoria` |
| **R2** Só participa cota cadastrada, adimplente e não contemplada (D6) | E1, E2, E3, E8, E9, E10a, E15 | `ApuradorSorteioTest`: `E1_...`, `E2_...`, `E3_...`, `E8_...`, `E9_...`, `E10a_...`, `borda_cotaContempladaEInadimplente_registraJaContemplada`; `AssembleiaIntegrationTest`: `E15_...` |
| **R3** Fundo verificado antes da busca (D7) | E4, E5, borda fundo 0 | `ApuradorSorteioTest`: `E4_fundoMenorQueCredito_semContemplacaoFundoInsuficiente`, `E5_fundoExatamenteIgualAoCredito_contemplaComFundoZero`, `borda_fundoZero_retornaFundoInsuficiente` |
| **R4** Aproximação sem dar a volta (`ALTERNADA_CIMA_PRIMEIRO` e `SUPERIOR_DEPOIS_INFERIOR`) (D4) | E2, E3, E6, E7, E8, E9, E10a, E10b | `ApuradorSorteioTest`: `E2_...`, `E3_...`, `E6_sorteadaNoTetoContemplada_ignoraAcimaEContemplaAbaixo`, `E7_sorteadaNoPisoContemplada_ignoraAbaixoEContemplaAcima`, `E8_...`, `E9_...`, `E10a_superiorDepoisInferior_avancaParaCimaAteEncontrarApta`, `E10b_superiorDepoisInferior_atingeTetoEVoltaParaInferior` |
| **R5** Primeira cota apta é contemplada; cada exame gera um passo (D2) | E1, E2, E3, E5, E6, E7, E9, E10a, E10b, E15, E16 | `ApuradorSorteioTest` (`E1`–`E10b`), `AssembleiaIntegrationTest` (`E15`, `E16`) |
| **R6** Consumo de `valorCredito` do fundo | E1, E4, E5, E8, E15, E16 | `ApuradorSorteioTest` (`E1`, `E4`, `E5`, `E8`), `AssembleiaIntegrationTest` (`E15`, `E16`) |
| **R7** Nenhuma cota apta → `SEM_CONTEMPLACAO` / `NENHUMA_COTA_APTA` | E8, E15 | `ApuradorSorteioTest`: `E8_nenhumaCotaApta_semContemplacaoComTodosOsPassos`; `AssembleiaIntegrationTest`: `E15_quatroApuracoesSequenciaisEmGrupoDe3Cotas_contempla3DistintasE4aSemContemplacao` |
| **R8** Reprodutibilidade e versão das regras (D13) | E14, E17, E21 | `ApuradorSorteioTest`: `E14_mesmaEntradaDuasVezes_produzResultadosIdenticos`; `AssembleiaIntegrationTest`: `E17_verificacaoNaVersaoAtual_reproduzResultadoCampoACampo`, `E21_verificacaoComVersaoDeRegrasDiferente_naoRecalculaERetornaReproduziuNull` |
| **R9** Nenhuma cota contemplada duas vezes; `creditoLiberado` permanece `false` | E2, E3, E15, E16 | `ApuradorSorteioTest` (`E2`, `E3`); `AssembleiaIntegrationTest` (`E15`, `E16`) |
| Modalidade `SORTEIO` obrigatória (D8) | E11 | `AssembleiaIntegrationTest`: `E11_grupoSemModalidadeSorteio_retorna422ENadaGravado` |
| Unicidade `(grupo, numero)` e concorrência (D12) | E12, E19 | `AssembleiaIntegrationTest`: `E12_assembleiaDuplicada_retorna409EMantemCotaEFundoInalterados`, `E19_duasRequisicoesSimultaneasMesmoGrupoENumero_uma201EOutra409EstadoConsistente` |
| Consulta inexistente e imutabilidade do registro | E18, E20 | `AssembleiaIntegrationTest`: `E18_buscarAssembleiaInexistente_retorna404AssembleiaNaoEncontrada`, `E20_putPatchDeleteEmAssembleia_retornam405EMantemInalterada` |

---

## 3. Testes Estruturais e de Propriedades

| Tipo | O que garante | Classe e método |
|---|---|---|
| Invariantes (Spec F2, seção 8) | 6 invariantes em 1000 cenários aleatórios (`Random(42)`) | `ApuradorSorteioInvariantesTest.invariantes_milCenariosAleatoriosComSementeFixa` |
| Pureza arquitetural (Regra 5) | `apuracao.dominio` sem Spring, Jakarta, Jackson, I/O ou `java.time` | `DominioPurezaArchTest.dominioNaoDeveDependerDeFrameworksOuIO` |
| Contexto Spring Boot | Boot completo com Flyway + JPA `validate` + H2 | `ConsorcioPlatformApplicationTests.contextLoads` |
