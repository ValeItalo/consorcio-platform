package com.consorcioplatform.cota;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CriarCotaRequest(
        @NotNull @Min(1) Integer numero,
        @NotNull @Valid ConsorciadoDto consorciado) {
}
