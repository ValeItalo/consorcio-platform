package com.consorcioplatform.assembleia;

import com.consorcioplatform.apuracao.dominio.ResultadoApuracao;

public sealed interface VerificacaoAssembleiaResponse
        permits VerificacaoAssembleiaResponse.Executada, VerificacaoAssembleiaResponse.Ignorada {

    record Executada(
            Boolean reproduziu,
            ResultadoApuracao resultadoOriginal,
            ResultadoApuracao resultadoRecalculado) implements VerificacaoAssembleiaResponse {
    }

    record Ignorada(
            Boolean reproduziu,
            String motivo,
            String versaoGravada,
            String versaoAtual) implements VerificacaoAssembleiaResponse {
    }
}
