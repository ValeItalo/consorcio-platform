package com.consorcioplatform.apuracao.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ApuradorSorteioTest {

    private final ApuradorSorteio apurador = new ApuradorSorteio();

    @Test
    void E1_sorteadaApta_contemplaSorteada() {
        // Given
        EntradaApuracao entrada = entradaBase(500, "10000.00", TipoEstrategiaAproximacao.ALTERNADA_CIMA_PRIMEIRO,
                premiosParaCota500(300), todasAptas(500));

        // When
        ResultadoApuracao resultado = apurador.apurar(entrada);

        // Then
        assertThat(resultado.versaoRegras()).isEqualTo("2");
        assertThat(resultado.resultado()).isEqualTo(TipoResultadoApuracao.CONTEMPLADA);
        assertThat(resultado.motivo()).isNull();
        assertThat(resultado.cotaSorteada()).isEqualTo(300);
        assertThat(resultado.cotaContemplada()).isEqualTo(300);
        assertThat(resultado.creditoContemplado()).isEqualByComparingTo("5000.00");
        assertThat(resultado.fundoAnterior()).isEqualByComparingTo("10000.00");
        assertThat(resultado.fundoRestante()).isEqualByComparingTo("5000.00");
        assertThat(resultado.passos()).containsExactly(
                new PassoApuracao(300, ResultadoPasso.APTA, null)
        );
    }

    @Test
    void E2_sorteadaJaContemplada_contemplaProximaAcima() {
        // Given
        List<CotaParticipante> cotas = todasAptasComAlteracoes(500, Map.of(
                300, new CotaParticipante(300, SituacaoCotaDominio.ADIMPLENTE, true)
        ));
        EntradaApuracao entrada = entradaBase(500, "10000.00", TipoEstrategiaAproximacao.ALTERNADA_CIMA_PRIMEIRO,
                premiosParaCota500(300), cotas);

        // When
        ResultadoApuracao resultado = apurador.apurar(entrada);

        // Then
        assertThat(resultado.resultado()).isEqualTo(TipoResultadoApuracao.CONTEMPLADA);
        assertThat(resultado.cotaContemplada()).isEqualTo(301);
        assertThat(resultado.passos()).containsExactly(
                new PassoApuracao(300, ResultadoPasso.PULADA, MotivoPulo.JA_CONTEMPLADA),
                new PassoApuracao(301, ResultadoPasso.APTA, null)
        );
    }

    @Test
    void E3_sorteadaContempladaEProximaInadimplente_contemplaAbaixo() {
        // Given
        List<CotaParticipante> cotas = todasAptasComAlteracoes(500, Map.of(
                300, new CotaParticipante(300, SituacaoCotaDominio.ADIMPLENTE, true),
                301, new CotaParticipante(301, SituacaoCotaDominio.INADIMPLENTE, false)
        ));
        EntradaApuracao entrada = entradaBase(500, "10000.00", TipoEstrategiaAproximacao.ALTERNADA_CIMA_PRIMEIRO,
                premiosParaCota500(300), cotas);

        // When
        ResultadoApuracao resultado = apurador.apurar(entrada);

        // Then
        assertThat(resultado.resultado()).isEqualTo(TipoResultadoApuracao.CONTEMPLADA);
        assertThat(resultado.cotaContemplada()).isEqualTo(299);
        assertThat(resultado.passos()).containsExactly(
                new PassoApuracao(300, ResultadoPasso.PULADA, MotivoPulo.JA_CONTEMPLADA),
                new PassoApuracao(301, ResultadoPasso.PULADA, MotivoPulo.INADIMPLENTE),
                new PassoApuracao(299, ResultadoPasso.APTA, null)
        );
    }

    @Test
    void E4_fundoMenorQueCredito_semContemplacaoFundoInsuficiente() {
        // Given
        EntradaApuracao entrada = entradaBase(500, "4000.00", TipoEstrategiaAproximacao.ALTERNADA_CIMA_PRIMEIRO,
                premiosParaCota500(300), todasAptas(500));

        // When
        ResultadoApuracao resultado = apurador.apurar(entrada);

        // Then
        assertThat(resultado.resultado()).isEqualTo(TipoResultadoApuracao.SEM_CONTEMPLACAO);
        assertThat(resultado.motivo()).isEqualTo(MotivoSemContemplacao.FUNDO_INSUFICIENTE);
        assertThat(resultado.cotaContemplada()).isNull();
        assertThat(resultado.creditoContemplado()).isNull();
        assertThat(resultado.fundoAnterior()).isEqualByComparingTo("4000.00");
        assertThat(resultado.fundoRestante()).isEqualByComparingTo("4000.00");
        assertThat(resultado.passos()).isEmpty();
    }

    @Test
    void E5_fundoExatamenteIgualAoCredito_contemplaComFundoZero() {
        // Given
        EntradaApuracao entrada = entradaBase(500, "5000.00", TipoEstrategiaAproximacao.ALTERNADA_CIMA_PRIMEIRO,
                premiosParaCota500(300), todasAptas(500));

        // When
        ResultadoApuracao resultado = apurador.apurar(entrada);

        // Then
        assertThat(resultado.resultado()).isEqualTo(TipoResultadoApuracao.CONTEMPLADA);
        assertThat(resultado.cotaContemplada()).isEqualTo(300);
        assertThat(resultado.fundoRestante()).isEqualByComparingTo("0.00");
    }

    @Test
    void E6_sorteadaNoTetoContemplada_ignoraAcimaEContemplaAbaixo() {
        // Given
        List<CotaParticipante> cotas = todasAptasComAlteracoes(500, Map.of(
                500, new CotaParticipante(500, SituacaoCotaDominio.ADIMPLENTE, true)
        ));
        EntradaApuracao entrada = entradaBase(500, "10000.00", TipoEstrategiaAproximacao.ALTERNADA_CIMA_PRIMEIRO,
                premiosParaCota500(500), cotas);

        // When
        ResultadoApuracao resultado = apurador.apurar(entrada);

        // Then
        assertThat(resultado.resultado()).isEqualTo(TipoResultadoApuracao.CONTEMPLADA);
        assertThat(resultado.cotaContemplada()).isEqualTo(499);
        assertThat(resultado.passos()).containsExactly(
                new PassoApuracao(500, ResultadoPasso.PULADA, MotivoPulo.JA_CONTEMPLADA),
                new PassoApuracao(499, ResultadoPasso.APTA, null)
        );
    }

    @Test
    void E7_sorteadaNoPisoContemplada_ignoraAbaixoEContemplaAcima() {
        // Given
        List<CotaParticipante> cotas = todasAptasComAlteracoes(500, Map.of(
                1, new CotaParticipante(1, SituacaoCotaDominio.ADIMPLENTE, true)
        ));
        EntradaApuracao entrada = entradaBase(500, "10000.00", TipoEstrategiaAproximacao.ALTERNADA_CIMA_PRIMEIRO,
                premiosParaCota500(1), cotas);

        // When
        ResultadoApuracao resultado = apurador.apurar(entrada);

        // Then
        assertThat(resultado.resultado()).isEqualTo(TipoResultadoApuracao.CONTEMPLADA);
        assertThat(resultado.cotaContemplada()).isEqualTo(2);
        assertThat(resultado.passos()).containsExactly(
                new PassoApuracao(1, ResultadoPasso.PULADA, MotivoPulo.JA_CONTEMPLADA),
                new PassoApuracao(2, ResultadoPasso.APTA, null)
        );
    }

    @Test
    void E8_nenhumaCotaApta_semContemplacaoComTodosOsPassos() {
        // Given
        List<CotaParticipante> cotas = List.of(
                new CotaParticipante(1, SituacaoCotaDominio.ADIMPLENTE, true),
                new CotaParticipante(2, SituacaoCotaDominio.ADIMPLENTE, true),
                new CotaParticipante(3, SituacaoCotaDominio.INADIMPLENTE, false),
                new CotaParticipante(4, SituacaoCotaDominio.ADIMPLENTE, true),
                new CotaParticipante(5, SituacaoCotaDominio.INADIMPLENTE, false)
        );
        List<String> premiosPara3 = List.of("00003", "00000", "00000", "00000", "00000");
        EntradaApuracao entrada = entradaBase(5, "10000.00", TipoEstrategiaAproximacao.ALTERNADA_CIMA_PRIMEIRO,
                premiosPara3, cotas);

        // When
        ResultadoApuracao resultado = apurador.apurar(entrada);

        // Then
        assertThat(resultado.resultado()).isEqualTo(TipoResultadoApuracao.SEM_CONTEMPLACAO);
        assertThat(resultado.motivo()).isEqualTo(MotivoSemContemplacao.NENHUMA_COTA_APTA);
        assertThat(resultado.cotaContemplada()).isNull();
        assertThat(resultado.fundoRestante()).isEqualByComparingTo("10000.00");
        assertThat(resultado.passos()).containsExactly(
                new PassoApuracao(3, ResultadoPasso.PULADA, MotivoPulo.INADIMPLENTE),
                new PassoApuracao(4, ResultadoPasso.PULADA, MotivoPulo.JA_CONTEMPLADA),
                new PassoApuracao(2, ResultadoPasso.PULADA, MotivoPulo.JA_CONTEMPLADA),
                new PassoApuracao(5, ResultadoPasso.PULADA, MotivoPulo.INADIMPLENTE),
                new PassoApuracao(1, ResultadoPasso.PULADA, MotivoPulo.JA_CONTEMPLADA)
        );
    }

    @Test
    void E9_cotasNaoCadastradasPuladas_contemplaPrimeiraCadastradaApta() {
        // Given
        List<CotaParticipante> cotas = List.of(
                new CotaParticipante(298, SituacaoCotaDominio.ADIMPLENTE, false),
                new CotaParticipante(299, SituacaoCotaDominio.ADIMPLENTE, false)
        );
        EntradaApuracao entrada = entradaBase(500, "10000.00", TipoEstrategiaAproximacao.ALTERNADA_CIMA_PRIMEIRO,
                premiosParaCota500(300), cotas);

        // When
        ResultadoApuracao resultado = apurador.apurar(entrada);

        // Then
        assertThat(resultado.resultado()).isEqualTo(TipoResultadoApuracao.CONTEMPLADA);
        assertThat(resultado.cotaContemplada()).isEqualTo(299);
        assertThat(resultado.passos()).containsExactly(
                new PassoApuracao(300, ResultadoPasso.PULADA, MotivoPulo.NAO_CADASTRADA),
                new PassoApuracao(301, ResultadoPasso.PULADA, MotivoPulo.NAO_CADASTRADA),
                new PassoApuracao(299, ResultadoPasso.APTA, null)
        );
    }

    @Test
    void E10a_superiorDepoisInferior_avancaParaCimaAteEncontrarApta() {
        // Given
        List<CotaParticipante> cotas = todasAptasComAlteracoes(500, Map.of(
                300, new CotaParticipante(300, SituacaoCotaDominio.ADIMPLENTE, true),
                301, new CotaParticipante(301, SituacaoCotaDominio.INADIMPLENTE, false),
                302, new CotaParticipante(302, SituacaoCotaDominio.ADIMPLENTE, true)
        ));
        EntradaApuracao entrada = entradaBase(500, "10000.00", TipoEstrategiaAproximacao.SUPERIOR_DEPOIS_INFERIOR,
                premiosParaCota500(300), cotas);

        // When
        ResultadoApuracao resultado = apurador.apurar(entrada);

        // Then
        assertThat(resultado.resultado()).isEqualTo(TipoResultadoApuracao.CONTEMPLADA);
        assertThat(resultado.cotaContemplada()).isEqualTo(303);
        assertThat(resultado.passos()).containsExactly(
                new PassoApuracao(300, ResultadoPasso.PULADA, MotivoPulo.JA_CONTEMPLADA),
                new PassoApuracao(301, ResultadoPasso.PULADA, MotivoPulo.INADIMPLENTE),
                new PassoApuracao(302, ResultadoPasso.PULADA, MotivoPulo.JA_CONTEMPLADA),
                new PassoApuracao(303, ResultadoPasso.APTA, null)
        );
    }

    @Test
    void E10b_superiorDepoisInferior_atingeTetoEVoltaParaInferior() {
        // Given
        List<CotaParticipante> cotas = todasAptasComAlteracoes(500, Map.of(
                499, new CotaParticipante(499, SituacaoCotaDominio.ADIMPLENTE, true),
                500, new CotaParticipante(500, SituacaoCotaDominio.ADIMPLENTE, true)
        ));
        EntradaApuracao entrada = entradaBase(500, "10000.00", TipoEstrategiaAproximacao.SUPERIOR_DEPOIS_INFERIOR,
                premiosParaCota500(499), cotas);

        // When
        ResultadoApuracao resultado = apurador.apurar(entrada);

        // Then
        assertThat(resultado.resultado()).isEqualTo(TipoResultadoApuracao.CONTEMPLADA);
        assertThat(resultado.cotaContemplada()).isEqualTo(498);
        assertThat(resultado.passos()).containsExactly(
                new PassoApuracao(499, ResultadoPasso.PULADA, MotivoPulo.JA_CONTEMPLADA),
                new PassoApuracao(500, ResultadoPasso.PULADA, MotivoPulo.JA_CONTEMPLADA),
                new PassoApuracao(498, ResultadoPasso.APTA, null)
        );
    }

    @Test
    void E14_mesmaEntradaDuasVezes_produzResultadosIdenticos() {
        // Given
        List<CotaParticipante> cotas = todasAptasComAlteracoes(500, Map.of(
                300, new CotaParticipante(300, SituacaoCotaDominio.ADIMPLENTE, true),
                301, new CotaParticipante(301, SituacaoCotaDominio.INADIMPLENTE, false)
        ));
        EntradaApuracao entrada = entradaBase(500, "10000.00", TipoEstrategiaAproximacao.ALTERNADA_CIMA_PRIMEIRO,
                premiosParaCota500(300), cotas);

        // When
        ResultadoApuracao primeiro = apurador.apurar(entrada);
        ResultadoApuracao segundo = apurador.apurar(entrada);

        // Then
        assertThat(segundo).isEqualTo(primeiro);
        assertThat(segundo.versaoRegras()).isEqualTo(ApuradorSorteio.VERSAO_REGRAS);
        assertThat(segundo.passos()).containsExactlyElementsOf(primeiro.passos());
    }

    @Test
    void borda_fundoZero_retornaFundoInsuficiente() {
        // Given
        EntradaApuracao entrada = entradaBase(500, "0.00", TipoEstrategiaAproximacao.ALTERNADA_CIMA_PRIMEIRO,
                premiosParaCota500(300), todasAptas(500));

        // When
        ResultadoApuracao resultado = apurador.apurar(entrada);

        // Then
        assertThat(resultado.resultado()).isEqualTo(TipoResultadoApuracao.SEM_CONTEMPLACAO);
        assertThat(resultado.motivo()).isEqualTo(MotivoSemContemplacao.FUNDO_INSUFICIENTE);
        assertThat(resultado.fundoRestante()).isEqualByComparingTo("0.00");
        assertThat(resultado.passos()).isEmpty();
    }

    @Test
    void borda_valorCreditoComMaisDeDuasCasasDecimais_rejeitado() {
        // Given / When / Then
        assertThatThrownBy(() -> new EntradaApuracao(
                500,
                new BigDecimal("5000.123"),
                new BigDecimal("10000.00"),
                TipoEstrategiaAproximacao.ALTERNADA_CIMA_PRIMEIRO,
                premiosParaCota500(300),
                todasAptas(500)
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void borda_cotaContempladaEInadimplente_registraJaContemplada() {
        // Given
        List<CotaParticipante> cotas = todasAptasComAlteracoes(500, Map.of(
                300, new CotaParticipante(300, SituacaoCotaDominio.INADIMPLENTE, true)
        ));
        EntradaApuracao entrada = entradaBase(500, "10000.00", TipoEstrategiaAproximacao.ALTERNADA_CIMA_PRIMEIRO,
                premiosParaCota500(300), cotas);

        // When
        ResultadoApuracao resultado = apurador.apurar(entrada);

        // Then
        assertThat(resultado.passos().getFirst())
                .isEqualTo(new PassoApuracao(300, ResultadoPasso.PULADA, MotivoPulo.JA_CONTEMPLADA));
    }

    @Test
    void circular_sorteadaNoTeto10Contemplada_daAVoltaEContempla1() {
        // Given
        List<CotaParticipante> cotas = todasAptasComAlteracoes(10, Map.of(
                10, new CotaParticipante(10, SituacaoCotaDominio.ADIMPLENTE, true)
        ));
        EntradaApuracao entrada = entradaBase(10, "10000.00", TipoEstrategiaAproximacao.ALTERNADA_CIRCULAR,
                List.of("00010", "00000", "00000", "00000", "00000"), cotas);

        // When
        ResultadoApuracao resultado = apurador.apurar(entrada);

        // Then
        assertThat(resultado.cotaSorteada()).isEqualTo(10);
        assertThat(resultado.cotaContemplada()).isEqualTo(1);
        assertThat(resultado.passos()).containsExactly(
                new PassoApuracao(10, ResultadoPasso.PULADA, MotivoPulo.JA_CONTEMPLADA),
                new PassoApuracao(1, ResultadoPasso.APTA, null)
        );
    }

    @Test
    void circular_sorteada1E2Indisponiveis_daAVoltaEContempla10() {
        // Given
        List<CotaParticipante> cotas = todasAptasComAlteracoes(10, Map.of(
                1, new CotaParticipante(1, SituacaoCotaDominio.ADIMPLENTE, true),
                2, new CotaParticipante(2, SituacaoCotaDominio.INADIMPLENTE, false)
        ));
        EntradaApuracao entrada = entradaBase(10, "10000.00", TipoEstrategiaAproximacao.ALTERNADA_CIRCULAR,
                List.of("00001", "00000", "00000", "00000", "00000"), cotas);

        // When
        ResultadoApuracao resultado = apurador.apurar(entrada);

        // Then
        assertThat(resultado.cotaSorteada()).isEqualTo(1);
        assertThat(resultado.cotaContemplada()).isEqualTo(10);
        assertThat(resultado.passos()).containsExactly(
                new PassoApuracao(1, ResultadoPasso.PULADA, MotivoPulo.JA_CONTEMPLADA),
                new PassoApuracao(2, ResultadoPasso.PULADA, MotivoPulo.INADIMPLENTE),
                new PassoApuracao(10, ResultadoPasso.APTA, null)
        );
    }

    private static EntradaApuracao entradaBase(
            int tamanho,
            String fundoDisponivel,
            TipoEstrategiaAproximacao estrategia,
            List<String> premios,
            List<CotaParticipante> cotas) {
        return new EntradaApuracao(
                tamanho,
                new BigDecimal("5000.00"),
                new BigDecimal(fundoDisponivel),
                estrategia,
                premios,
                cotas
        );
    }

    private static List<String> premiosParaCota500(int cota) {
        String primeiro = String.format("%05d", cota == 500 ? 0 : cota);
        return List.of(primeiro, "00000", "00000", "00000", "00000");
    }

    private static List<CotaParticipante> todasAptas(int tamanho) {
        List<CotaParticipante> cotas = new ArrayList<>(tamanho);
        for (int i = 1; i <= tamanho; i++) {
            cotas.add(new CotaParticipante(i, SituacaoCotaDominio.ADIMPLENTE, false));
        }
        return cotas;
    }

    private static List<CotaParticipante> todasAptasComAlteracoes(
            int tamanho, Map<Integer, CotaParticipante> alteracoes) {
        List<CotaParticipante> cotas = new ArrayList<>(tamanho);
        for (int i = 1; i <= tamanho; i++) {
            cotas.add(alteracoes.getOrDefault(i, new CotaParticipante(i, SituacaoCotaDominio.ADIMPLENTE, false)));
        }
        return cotas;
    }
}
