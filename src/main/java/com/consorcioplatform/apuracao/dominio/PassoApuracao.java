package com.consorcioplatform.apuracao.dominio;

import java.util.Objects;

public record PassoApuracao(int cota, ResultadoPasso resultado, MotivoPulo motivo) {

    public PassoApuracao {
        Objects.requireNonNull(resultado, "Resultado do passo é obrigatório");
    }
}
