package com.consorcioplatform.grupo;

import com.consorcioplatform.apuracao.dominio.TipoEstrategiaAproximacao;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record GrupoResponse(
        UUID id,
        String nome,
        int tamanho,
        BigDecimal valorCredito,
        BigDecimal fundoDisponivel,
        Set<ModalidadeContemplacao> modalidadesPermitidas,
        TipoEstrategiaAproximacao estrategiaAproximacao,
        Instant criadoEm) {

    public static GrupoResponse de(Grupo grupo) {
        return new GrupoResponse(
                grupo.getId(),
                grupo.getNome(),
                grupo.getTamanho(),
                grupo.getValorCredito(),
                grupo.getFundoDisponivel(),
                grupo.getModalidadesPermitidas(),
                grupo.getEstrategiaAproximacao(),
                grupo.getCriadoEm()
        );
    }
}
