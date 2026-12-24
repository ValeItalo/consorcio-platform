package com.consorcioplatform.apuracao.dominio;

import java.util.Objects;

public record CotaParticipante(int numero, SituacaoCotaDominio situacao, boolean contemplada) {

    public CotaParticipante {
        if (numero < 1) {
            throw new IllegalArgumentException("Número da cota deve ser >= 1");
        }
        Objects.requireNonNull(situacao, "Situação da cota é obrigatória");
    }
}
