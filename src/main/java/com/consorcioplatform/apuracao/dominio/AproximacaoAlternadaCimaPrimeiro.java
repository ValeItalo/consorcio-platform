package com.consorcioplatform.apuracao.dominio;

import java.util.ArrayList;
import java.util.List;

public class AproximacaoAlternadaCimaPrimeiro implements EstrategiaAproximacao {

    @Override
    public List<Integer> ordemDeExame(int cotaSorteada, int tamanho) {
        List<Integer> ordem = new ArrayList<>(tamanho);
        ordem.add(cotaSorteada);

        int maxDeslocamento = Math.max(tamanho - cotaSorteada, cotaSorteada - 1);
        for (int delta = 1; delta <= maxDeslocamento; delta++) {
            if (cotaSorteada + delta <= tamanho) {
                ordem.add(cotaSorteada + delta);
            }
            if (cotaSorteada - delta >= 1) {
                ordem.add(cotaSorteada - delta);
            }
        }
        return List.copyOf(ordem);
    }
}
