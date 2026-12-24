package com.consorcioplatform.apuracao.dominio;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public record ResultadoApuracao(
        String versaoRegras,
        TipoResultadoApuracao resultado,
        MotivoSemContemplacao motivo,
        int numeroFormado,
        int cotaSorteada,
        int premioUtilizado,
        int limiteFaixaJusta,
        Integer cotaContemplada,
        BigDecimal creditoContemplado,
        BigDecimal fundoAnterior,
        BigDecimal fundoRestante,
        List<PassoApuracao> passos) {

    public ResultadoApuracao {
        Objects.requireNonNull(versaoRegras, "Versão das regras é obrigatória");
        Objects.requireNonNull(resultado, "Resultado da apuração é obrigatório");
        Objects.requireNonNull(fundoAnterior, "Fundo anterior é obrigatório");
        Objects.requireNonNull(fundoRestante, "Fundo restante é obrigatório");
        passos = passos == null ? List.of() : List.copyOf(passos);
    }
}
