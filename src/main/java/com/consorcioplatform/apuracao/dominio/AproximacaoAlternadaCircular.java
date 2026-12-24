package com.consorcioplatform.apuracao.dominio;

import java.util.ArrayList;
import java.util.List;

public class AproximacaoAlternadaCircular implements EstrategiaAproximacao {

    @Override
    public List<Integer> ordemDeExame(int cotaSorteada, int tamanho) {
        List<Integer> ordem = new ArrayList<>(tamanho);
        boolean[] visitadas = new boolean[tamanho + 1];

        ordem.add(cotaSorteada);
        visitadas[cotaSorteada] = true;

        for (int delta = 1; ordem.size() < tamanho; delta++) {
            int acima = ((cotaSorteada - 1 + delta) % tamanho) + 1;
            if (!visitadas[acima]) {
                ordem.add(acima);
                visitadas[acima] = true;
            }

            if (ordem.size() < tamanho) {
                int abaixo = ((cotaSorteada - 1 - (delta % tamanho) + tamanho) % tamanho) + 1;
                if (!visitadas[abaixo]) {
                    ordem.add(abaixo);
                    visitadas[abaixo] = true;
                }
            }
        }
        return List.copyOf(ordem);
    }
}
