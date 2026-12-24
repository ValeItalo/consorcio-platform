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
    void FS1_tamanho500_numeroDentroDaFaixa() {
        // Given
        int tamanho = 500;
        List<String> premios = List.of("54213", "87610", "02950", "11112", "99999");

        // When
        CotaSorteadaFormada resultado = formador.formar(tamanho, premios);

        // Then
        assertThat(resultado.numeroFormado()).isEqualTo(300);
        assertThat(resultado.cotaSorteada()).isEqualTo(300);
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
    }

    @Test
    void FS3_tamanho500_numeroAcimaDoTamanhoAplicaModulo() {
        // Given
        int tamanho = 500;
        List<String> premios = List.of("10007", "20003", "30002", "40009", "50001");

        // When
        CotaSorteadaFormada resultado = formador.formar(tamanho, premios);

        // Then
        assertThat(resultado.numeroFormado()).isEqualTo(732);
        assertThat(resultado.cotaSorteada()).isEqualTo(232);
    }

    @Test
    void FS4_tamanho500_numero501MapeiaPara1() {
        // Given
        int tamanho = 500;
        List<String> premios = List.of("00005", "00000", "00001", "00000", "00000");

        // When
        CotaSorteadaFormada resultado = formador.formar(tamanho, premios);

        // Then
        assertThat(resultado.numeroFormado()).isEqualTo(501);
        assertThat(resultado.cotaSorteada()).isEqualTo(1);
    }

    @Test
    void FS5_tamanho1000_usaQuatroDigitosEAplicaModulo() {
        // Given
        int tamanho = 1000;
        List<String> premios = List.of("00001", "00002", "00003", "00004", "00009");

        // When
        CotaSorteadaFormada resultado = formador.formar(tamanho, premios);

        // Then
        assertThat(resultado.numeroFormado()).isEqualTo(1234);
        assertThat(resultado.cotaSorteada()).isEqualTo(234);
    }

    @Test
    void FS6_tamanho99_usaDoisDigitos() {
        // Given
        int tamanho = 99;
        List<String> premios = List.of("00009", "00009", "00001", "00001", "00001");

        // When
        CotaSorteadaFormada resultado = formador.formar(tamanho, premios);

        // Then
        assertThat(resultado.numeroFormado()).isEqualTo(99);
        assertThat(resultado.cotaSorteada()).isEqualTo(99);
    }

    @ParameterizedTest
    @ValueSource(ints = {-10, 0, 1, 10000})
    void rejeitaTamanhoForaDaFaixa(int tamanhoInvalido) {
        // Given
        List<String> premios = List.of("12345", "12345", "12345", "12345", "12345");

        // When / Then
        assertThatThrownBy(() -> formador.formar(tamanhoInvalido, premios))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @MethodSource("premiosInvalidos")
    void rejeitaPremiosInvalidos(List<String> premiosInvalidos) {
        // Given / When / Then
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
