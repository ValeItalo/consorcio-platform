package com.consorcioplatform.apuracao.dominio;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ApuradorSorteioInvariantesTest {

    private final ApuradorSorteio apurador = new ApuradorSorteio();

    @Test
    void invariantes_milCenariosAleatoriosComSementeFixa() {
        // Given
        Random random = new Random(42L);
        TipoEstrategiaAproximacao[] estrategias = TipoEstrategiaAproximacao.values();

        for (int cenario = 0; cenario < 1000; cenario++) {
            int tamanho = 2 + random.nextInt(199);
            BigDecimal valorCredito = BigDecimal.valueOf(100 + random.nextInt(10000), 2);
            BigDecimal fundoDisponivel = BigDecimal.valueOf(random.nextInt(15000), 2);
            TipoEstrategiaAproximacao estrategia = estrategias[random.nextInt(estrategias.length)];

            List<String> premios = new ArrayList<>(5);
            for (int i = 0; i < 5; i++) {
                premios.add(String.format("%05d", random.nextInt(100000)));
            }

            List<CotaParticipante> cotas = new ArrayList<>();
            Map<Integer, CotaParticipante> porNumero = new HashMap<>();
            for (int n = 1; n <= tamanho; n++) {
                if (random.nextDouble() < 0.7) {
                    SituacaoCotaDominio situacao = random.nextBoolean()
                            ? SituacaoCotaDominio.ADIMPLENTE
                            : SituacaoCotaDominio.INADIMPLENTE;
                    boolean contemplada = random.nextDouble() < 0.4;
                    CotaParticipante cota = new CotaParticipante(n, situacao, contemplada);
                    cotas.add(cota);
                    porNumero.put(n, cota);
                }
            }

            EntradaApuracao entrada = new EntradaApuracao(
                    tamanho, valorCredito, fundoDisponivel, estrategia, premios, cotas);

            // When
            ResultadoApuracao resultado = apurador.apurar(entrada);
            ResultadoApuracao reexecucao = apurador.apurar(entrada);

            // Then
            assertThat(reexecucao).isEqualTo(resultado);
            assertThat(resultado.fundoRestante()).isGreaterThanOrEqualTo(BigDecimal.ZERO);

            if (resultado.resultado() == TipoResultadoApuracao.CONTEMPLADA) {
                assertThat(resultado.fundoRestante())
                        .isEqualByComparingTo(resultado.fundoAnterior().subtract(valorCredito));

                CotaParticipante cotaContemplada = porNumero.get(resultado.cotaContemplada());
                assertThat(cotaContemplada).isNotNull();
                assertThat(cotaContemplada.situacao()).isEqualTo(SituacaoCotaDominio.ADIMPLENTE);
                assertThat(cotaContemplada.contemplada()).isFalse();
            } else {
                assertThat(resultado.fundoRestante()).isEqualByComparingTo(resultado.fundoAnterior());
            }

            EstrategiaAproximacao implEstrategia = switch (estrategia) {
                case ALTERNADA_CIRCULAR -> new AproximacaoAlternadaCircular();
                case ALTERNADA_CIMA_PRIMEIRO -> new AproximacaoAlternadaCimaPrimeiro();
                case SUPERIOR_DEPOIS_INFERIOR -> new AproximacaoSuperiorDepoisInferior();
            };
            List<Integer> ordemEsperada = implEstrategia.ordemDeExame(resultado.cotaSorteada(), tamanho);
            List<Integer> cotasNosPassos = resultado.passos().stream().map(PassoApuracao::cota).toList();
            Set<Integer> cotasUnicas = new HashSet<>(cotasNosPassos);
            assertThat(cotasUnicas).hasSize(cotasNosPassos.size());
            assertThat(cotasNosPassos).isEqualTo(ordemEsperada.subList(0, cotasNosPassos.size()));

            if (resultado.motivo() == MotivoSemContemplacao.NENHUMA_COTA_APTA) {
                boolean algumaApta = cotas.stream()
                        .anyMatch(c -> c.situacao() == SituacaoCotaDominio.ADIMPLENTE && !c.contemplada());
                assertThat(algumaApta).isFalse();
                assertThat(cotasUnicas).hasSize(tamanho);
            }
        }
    }
}
