package com.consorcioplatform.apuracao.dominio;

public record CotaSorteadaFormada(
        int numeroFormado,
        int cotaSorteada,
        int premioUtilizado,
        int limiteFaixaJusta) {
}
