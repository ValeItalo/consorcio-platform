package com.consorcioplatform.grupo;

import com.consorcioplatform.apuracao.dominio.TipoEstrategiaAproximacao;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Set;

public record CriarGrupoRequest(
        @NotBlank @Size(min = 1, max = 100) String nome,
        @NotNull @Min(2) @Max(9999) Integer tamanho,
        @NotNull @DecimalMin(value = "0.01") @Digits(integer = 15, fraction = 2) BigDecimal valorCredito,
        @NotNull @DecimalMin(value = "0.00") @Digits(integer = 15, fraction = 2) BigDecimal fundoDisponivel,
        @NotEmpty Set<@NotNull ModalidadeContemplacao> modalidadesPermitidas,
        TipoEstrategiaAproximacao estrategiaAproximacao) {
}
