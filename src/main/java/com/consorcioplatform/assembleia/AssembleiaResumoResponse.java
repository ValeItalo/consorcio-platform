package com.consorcioplatform.assembleia;

import com.consorcioplatform.apuracao.dominio.TipoResultadoApuracao;
import java.time.LocalDate;

public record AssembleiaResumoResponse(
        int assembleia,
        LocalDate dataAssembleia,
        TipoResultadoApuracao resultado,
        Integer cotaContemplada) {
}
