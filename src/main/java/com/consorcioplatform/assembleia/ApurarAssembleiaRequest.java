package com.consorcioplatform.assembleia;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public record ApurarAssembleiaRequest(
        @NotNull @Min(1) Integer numero,
        @NotNull LocalDate dataAssembleia,
        @NotNull List<String> premiosLoteriaFederal) {
}
