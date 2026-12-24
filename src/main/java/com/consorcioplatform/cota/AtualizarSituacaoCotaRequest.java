package com.consorcioplatform.cota;

import jakarta.validation.constraints.NotNull;

public record AtualizarSituacaoCotaRequest(@NotNull SituacaoCota situacao) {
}
