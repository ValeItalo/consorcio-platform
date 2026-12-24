package com.consorcioplatform.apuracao.dominio;

import java.util.List;
import java.util.regex.Pattern;

public class FormadorDeCotaSorteada {

    public static final int UNIVERSO_LOTERIA = 100_000;
    private static final int TAMANHO_MINIMO = 2;
    private static final int TAMANHO_MAXIMO = 9999;
    private static final int QUANTIDADE_PREMIOS = 5;
    private static final Pattern PADRAO_PREMIO = Pattern.compile("\\d{5}");

    public CotaSorteadaFormada formar(int tamanho, List<String> premios) {
        validarTamanho(tamanho);
        validarPremios(premios);

        int limiteFaixaJusta = (UNIVERSO_LOTERIA / tamanho) * tamanho;

        for (int i = 0; i < QUANTIDADE_PREMIOS; i++) {
            int valor = Integer.parseInt(premios.get(i));
            if (valor < limiteFaixaJusta) {
                return new CotaSorteadaFormada(
                        valor,
                        calcularCotaPorModulo(valor, tamanho),
                        i + 1,
                        limiteFaixaJusta
                );
            }
        }

        int valorFallback = Integer.parseInt(premios.get(QUANTIDADE_PREMIOS - 1));
        return new CotaSorteadaFormada(
                valorFallback,
                calcularCotaPorModulo(valorFallback, tamanho),
                QUANTIDADE_PREMIOS,
                limiteFaixaJusta
        );
    }

    private int calcularCotaPorModulo(int valor, int tamanho) {
        int resto = valor % tamanho;
        return resto == 0 ? tamanho : resto;
    }

    private void validarTamanho(int tamanho) {
        if (tamanho < TAMANHO_MINIMO || tamanho > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException(
                    "Tamanho do grupo deve estar entre " + TAMANHO_MINIMO + " e " + TAMANHO_MAXIMO);
        }
    }

    private void validarPremios(List<String> premios) {
        if (premios == null || premios.size() != QUANTIDADE_PREMIOS) {
            throw new IllegalArgumentException(
                    "Devem ser informados exatamente " + QUANTIDADE_PREMIOS + " prêmios da Loteria Federal");
        }
        for (String premio : premios) {
            if (premio == null || !PADRAO_PREMIO.matcher(premio).matches()) {
                throw new IllegalArgumentException(
                        "Cada prêmio deve conter exatamente 5 dígitos numéricos");
            }
        }
    }
}
