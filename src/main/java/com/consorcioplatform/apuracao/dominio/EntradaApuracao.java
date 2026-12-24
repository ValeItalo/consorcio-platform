package com.consorcioplatform.apuracao.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

public record EntradaApuracao(
        int tamanho,
        BigDecimal valorCredito,
        BigDecimal fundoDisponivel,
        TipoEstrategiaAproximacao estrategia,
        List<String> premios,
        List<CotaParticipante> cotas) {

    public EntradaApuracao {
        valorCredito = normalizarMonetarioPositivo(valorCredito, "valorCredito");
        fundoDisponivel = normalizarMonetarioNaoNegativo(fundoDisponivel, "fundoDisponivel");
        Objects.requireNonNull(estrategia, "Estratégia de aproximação é obrigatória");
        premios = premios == null ? null : List.copyOf(premios);
        cotas = cotas == null ? List.of() : List.copyOf(cotas);
    }

    private static BigDecimal normalizarMonetarioPositivo(BigDecimal valor, String campo) {
        BigDecimal normalizado = validarEscala(valor, campo);
        if (normalizado.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(campo + " deve ser maior que zero");
        }
        return normalizado;
    }

    private static BigDecimal normalizarMonetarioNaoNegativo(BigDecimal valor, String campo) {
        BigDecimal normalizado = validarEscala(valor, campo);
        if (normalizado.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(campo + " não pode ser negativo");
        }
        return normalizado;
    }

    private static BigDecimal validarEscala(BigDecimal valor, String campo) {
        Objects.requireNonNull(valor, campo + " é obrigatório");
        BigDecimal semZeros = valor.stripTrailingZeros();
        if (semZeros.scale() > 2) {
            throw new IllegalArgumentException(campo + " não pode ter mais de 2 casas decimais");
        }
        return valor.setScale(2, RoundingMode.UNNECESSARY);
    }
}
