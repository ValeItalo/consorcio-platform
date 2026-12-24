package com.consorcioplatform.apuracao.dominio;

import java.util.List;
import java.util.regex.Pattern;

public class FormadorDeCotaSorteada {

    private static final int TAMANHO_MINIMO = 2;
    private static final int TAMANHO_MAXIMO = 9999;
    private static final int QUANTIDADE_PREMIOS = 5;
    private static final Pattern PADRAO_PREMIO = Pattern.compile("\\d{5}");

    public CotaSorteadaFormada formar(int tamanho, List<String> premios) {
        validarTamanho(tamanho);
        validarPremios(premios);

        int quantidadeDigitos = Integer.toString(tamanho).length();
        StringBuilder digitos = new StringBuilder(quantidadeDigitos);
        for (int i = 0; i < quantidadeDigitos; i++) {
            String premio = premios.get(i);
            digitos.append(premio.charAt(premio.length() - 1));
        }

        int numeroFormado = Integer.parseInt(digitos.toString());
        int cotaSorteada = numeroFormado == 0
                ? tamanho
                : ((numeroFormado - 1) % tamanho) + 1;

        return new CotaSorteadaFormada(numeroFormado, cotaSorteada);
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
