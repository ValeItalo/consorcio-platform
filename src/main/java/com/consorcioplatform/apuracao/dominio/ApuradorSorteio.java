package com.consorcioplatform.apuracao.dominio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ApuradorSorteio {

    public static final String VERSAO_REGRAS = "2";

    private final FormadorDeCotaSorteada formador;
    private final Map<TipoEstrategiaAproximacao, EstrategiaAproximacao> estrategias;

    public ApuradorSorteio() {
        this(new FormadorDeCotaSorteada(), estrategiasPadrao());
    }

    public ApuradorSorteio(
            FormadorDeCotaSorteada formador,
            Map<TipoEstrategiaAproximacao, EstrategiaAproximacao> estrategias) {
        this.formador = Objects.requireNonNull(formador, "Formador é obrigatório");
        this.estrategias = Map.copyOf(Objects.requireNonNull(estrategias, "Estratégias são obrigatórias"));
    }

    private static Map<TipoEstrategiaAproximacao, EstrategiaAproximacao> estrategiasPadrao() {
        Map<TipoEstrategiaAproximacao, EstrategiaAproximacao> mapa = new EnumMap<>(TipoEstrategiaAproximacao.class);
        mapa.put(TipoEstrategiaAproximacao.ALTERNADA_CIRCULAR, new AproximacaoAlternadaCircular());
        mapa.put(TipoEstrategiaAproximacao.ALTERNADA_CIMA_PRIMEIRO, new AproximacaoAlternadaCimaPrimeiro());
        mapa.put(TipoEstrategiaAproximacao.SUPERIOR_DEPOIS_INFERIOR, new AproximacaoSuperiorDepoisInferior());
        return mapa;
    }

    public ResultadoApuracao apurar(EntradaApuracao entrada) {
        Objects.requireNonNull(entrada, "Entrada da apuração é obrigatória");

        CotaSorteadaFormada formada = formador.formar(entrada.tamanho(), entrada.premios());

        if (entrada.fundoDisponivel().compareTo(entrada.valorCredito()) < 0) {
            return new ResultadoApuracao(
                    VERSAO_REGRAS,
                    TipoResultadoApuracao.SEM_CONTEMPLACAO,
                    MotivoSemContemplacao.FUNDO_INSUFICIENTE,
                    formada.numeroFormado(),
                    formada.cotaSorteada(),
                    formada.premioUtilizado(),
                    formada.limiteFaixaJusta(),
                    null,
                    null,
                    entrada.fundoDisponivel(),
                    entrada.fundoDisponivel(),
                    List.of()
            );
        }

        Map<Integer, CotaParticipante> cotasPorNumero = new HashMap<>(entrada.cotas().size());
        for (CotaParticipante cota : entrada.cotas()) {
            cotasPorNumero.put(cota.numero(), cota);
        }

        EstrategiaAproximacao estrategia = estrategias.get(entrada.estrategia());
        List<Integer> ordem = estrategia.ordemDeExame(formada.cotaSorteada(), entrada.tamanho());

        List<PassoApuracao> passos = new ArrayList<>();
        for (int numero : ordem) {
            CotaParticipante cota = cotasPorNumero.get(numero);
            if (cota == null) {
                passos.add(new PassoApuracao(numero, ResultadoPasso.PULADA, MotivoPulo.NAO_CADASTRADA));
                continue;
            }
            if (cota.contemplada()) {
                passos.add(new PassoApuracao(numero, ResultadoPasso.PULADA, MotivoPulo.JA_CONTEMPLADA));
                continue;
            }
            if (cota.situacao() == SituacaoCotaDominio.INADIMPLENTE) {
                passos.add(new PassoApuracao(numero, ResultadoPasso.PULADA, MotivoPulo.INADIMPLENTE));
                continue;
            }

            passos.add(new PassoApuracao(numero, ResultadoPasso.APTA, null));
            BigDecimal fundoRestante = entrada.fundoDisponivel().subtract(entrada.valorCredito());
            return new ResultadoApuracao(
                    VERSAO_REGRAS,
                    TipoResultadoApuracao.CONTEMPLADA,
                    null,
                    formada.numeroFormado(),
                    formada.cotaSorteada(),
                    formada.premioUtilizado(),
                    formada.limiteFaixaJusta(),
                    numero,
                    entrada.valorCredito(),
                    entrada.fundoDisponivel(),
                    fundoRestante,
                    passos
            );
        }

        return new ResultadoApuracao(
                VERSAO_REGRAS,
                TipoResultadoApuracao.SEM_CONTEMPLACAO,
                MotivoSemContemplacao.NENHUMA_COTA_APTA,
                formada.numeroFormado(),
                formada.cotaSorteada(),
                formada.premioUtilizado(),
                formada.limiteFaixaJusta(),
                null,
                null,
                entrada.fundoDisponivel(),
                entrada.fundoDisponivel(),
                passos
        );
    }
}
