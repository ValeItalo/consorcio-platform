package com.consorcioplatform.apuracao.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class FormadorDeCotaSorteadaTest {

    private final FormadorDeCotaSorteada formador = new FormadorDeCotaSorteada();

    @Test
    void FS1_tamanho10_primeiroPremio89645MapeiaParaCota5() {
        // Given
        int tamanho = 10;
        List<String> premios = List.of("89645", "87610", "02950", "11112", "99999");

        // When
        CotaSorteadaFormada resultado = formador.formar(tamanho, premios);

        // Then
        assertThat(resultado.numeroFormado()).isEqualTo(89645);
        assertThat(resultado.cotaSorteada()).isEqualTo(5);
        assertThat(resultado.premioUtilizado()).isEqualTo(1);
        assertThat(resultado.limiteFaixaJusta()).isEqualTo(100_000);
    }

    @Test
    void FS2_tamanho500_numeroZeroMapeiaParaTamanho() {
        // Given
        int tamanho = 500;
        List<String> premios = List.of("00000", "00000", "00000", "00000", "00000");

        // When
        CotaSorteadaFormada resultado = formador.formar(tamanho, premios);

        // Then
        assertThat(resultado.numeroFormado()).isEqualTo(0);
        assertThat(resultado.cotaSorteada()).isEqualTo(500);
        assertThat(resultado.premioUtilizado()).isEqualTo(1);
    }

    @Test
    void FS3_tamanho500_restoDaDivisaoDoPrimeiroPremio() {
        // Given
        int tamanho = 500;
        List<String> premios = List.of("54213", "87610", "02950", "11112", "99999");

        // When
        CotaSorteadaFormada resultado = formador.formar(tamanho, premios);

        // Then
        assertThat(resultado.numeroFormado()).isEqualTo(54213);
        assertThat(resultado.cotaSorteada()).isEqualTo(213);
        assertThat(resultado.premioUtilizado()).isEqualTo(1);
    }

    @Test
    void FS4_tamanho500_multiploExatoMapeiaPara500E501Para1() {
        // Given
        CotaSorteadaFormada multiplo = formador.formar(500, List.of("01000", "00000", "00000", "00000", "00000"));
        CotaSorteadaFormada maisUm = formador.formar(500, List.of("00501", "00000", "00000", "00000", "00000"));

        // Then
        assertThat(multiplo.cotaSorteada()).isEqualTo(500);
        assertThat(maisUm.cotaSorteada()).isEqualTo(1);
    }

    @Test
    void FS5_tamanho300_descartaPrimeiroPremioNaFaixaExcluidaEUsaSegundoPremio() {
        // Given: limite justo para 300 cotas = floor(100000 / 300) * 300 = 99900 (99900..99999 descartados)
        int tamanho = 300;
        List<String> premios = List.of("99950", "12345", "00003", "00004", "00009");

        // When
        CotaSorteadaFormada resultado = formador.formar(tamanho, premios);

        // Then
        assertThat(resultado.limiteFaixaJusta()).isEqualTo(99_900);
        assertThat(resultado.premioUtilizado()).isEqualTo(2);
        assertThat(resultado.numeroFormado()).isEqualTo(12345);
        assertThat(resultado.cotaSorteada()).isEqualTo(45);
    }

    @Test
    void FS6_tamanho300_todosOs5PremiosNaFaixaExcluida_aplicaFallbackNoQuintoPremio() {
        // Given
        int tamanho = 300;
        List<String> premios = List.of("99900", "99910", "99920", "99930", "99945");

        // When
        CotaSorteadaFormada resultado = formador.formar(tamanho, premios);

        // Then
        assertThat(resultado.premioUtilizado()).isEqualTo(5);
        assertThat(resultado.numeroFormado()).isEqualTo(99945);
        assertThat(resultado.cotaSorteada()).isEqualTo(45);
    }

    @ParameterizedTest
    @ValueSource(ints = {7, 10, 99, 300, 500})
    void equiprobabilidade_todosOsBilhetesDaFaixaJustaDistribuemChancesExatamenteIguais(int tamanho) {
        // Given
        int limiteJusto = (FormadorDeCotaSorteada.UNIVERSO_LOTERIA / tamanho) * tamanho;
        int esperadosPorCota = limiteJusto / tamanho;
        int[] contagemPorCota = new int[tamanho + 1];

        // When: percorre todos os bilhetes aceitos na faixa justa (00000 .. limiteJusto - 1)
        for (int bilhete = 0; bilhete < limiteJusto; bilhete++) {
            String premio = String.format("%05d", bilhete);
            CotaSorteadaFormada res = formador.formar(tamanho, List.of(premio, "00000", "00000", "00000", "00000"));
            assertThat(res.premioUtilizado()).isEqualTo(1);
            contagemPorCota[res.cotaSorteada()]++;
        }

        // Then: todas as cotas de 1 a tamanho têm exatamente a mesma probabilidade (0% de viés)
        for (int cota = 1; cota <= tamanho; cota++) {
            assertThat(contagemPorCota[cota])
                    .as("Cota %d em grupo de %d deve ter exatamente %d bilhetes", cota, tamanho, esperadosPorCota)
                    .isEqualTo(esperadosPorCota);
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {-10, 0, 1, 10000})
    void rejeitaTamanhoForaDaFaixa(int tamanhoInvalido) {
        List<String> premios = List.of("12345", "12345", "12345", "12345", "12345");

        assertThatThrownBy(() -> formador.formar(tamanhoInvalido, premios))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @MethodSource("premiosInvalidos")
    void rejeitaPremiosInvalidos(List<String> premiosInvalidos) {
        assertThatThrownBy(() -> formador.formar(500, premiosInvalidos))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static Stream<Arguments> premiosInvalidos() {
        return Stream.of(
                Arguments.of((Object) null),
                Arguments.of(List.of()),
                Arguments.of(List.of("12345", "12345", "12345", "12345")),
                Arguments.of(List.of("12345", "12345", "12345", "12345", "12345", "12345")),
                Arguments.of(List.of("1234", "12345", "12345", "12345", "12345")),
                Arguments.of(List.of("123456", "12345", "12345", "12345", "12345")),
                Arguments.of(List.of("12a45", "12345", "12345", "12345", "12345")),
                Arguments.of(List.of("12 45", "12345", "12345", "12345", "12345")),
                Arguments.of(Arrays.asList("12345", null, "12345", "12345", "12345"))
        );
    }
}
