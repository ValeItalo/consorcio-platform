package com.consorcioplatform.cota;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConsorciadoDto(
        @NotBlank @Size(min = 1, max = 120) String nome,
        @Email String email) {

    public static ConsorciadoDto de(Consorciado consorciado) {
        return new ConsorciadoDto(consorciado.getNome(), consorciado.getEmail());
    }
}
