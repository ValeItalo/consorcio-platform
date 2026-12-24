package com.consorcioplatform.assembleia;

import com.consorcioplatform.apuracao.dominio.MotivoSemContemplacao;
import com.consorcioplatform.apuracao.dominio.PassoApuracao;
import com.consorcioplatform.apuracao.dominio.ResultadoApuracao;
import com.consorcioplatform.apuracao.dominio.TipoEstrategiaAproximacao;
import com.consorcioplatform.apuracao.dominio.TipoResultadoApuracao;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record AssembleiaResponse(
        UUID grupoId,
        int assembleia,
        LocalDate dataAssembleia,
        Instant apuradaEm,
        String versaoRegras,
        List<String> premiosLoteriaFederal,
        TipoEstrategiaAproximacao estrategia,
        int numeroFormado,
        int cotaSorteada,
        int premioUtilizado,
        int limiteFaixaJusta,
        TipoResultadoApuracao resultado,
        MotivoSemContemplacao motivo,
        Integer cotaContemplada,
        BigDecimal creditoContemplado,
        BigDecimal fundoAnterior,
        BigDecimal fundoRestante,
        List<PassoApuracao> passos) {

    public static AssembleiaResponse de(
            Assembleia entity,
            List<String> premios,
            TipoEstrategiaAproximacao estrategia,
            ResultadoApuracao res) {
        return new AssembleiaResponse(
                entity.getGrupoId(),
                entity.getNumero(),
                entity.getDataAssembleia(),
                entity.getApuradaEm(),
                res.versaoRegras(),
                premios,
                estrategia,
                res.numeroFormado(),
                res.cotaSorteada(),
                res.premioUtilizado(),
                res.limiteFaixaJusta(),
                res.resultado(),
                res.motivo(),
                res.cotaContemplada(),
                res.creditoContemplado(),
                res.fundoAnterior(),
                res.fundoRestante(),
                res.passos()
        );
    }
}
