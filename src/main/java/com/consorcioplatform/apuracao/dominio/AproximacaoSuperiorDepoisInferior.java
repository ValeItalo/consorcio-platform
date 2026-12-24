package com.consorcioplatform.apuracao.dominio;

import java.util.ArrayList;
import java.util.List;

public class AproximacaoSuperiorDepoisInferior implements EstrategiaAproximacao {

    @Override
    public List<Integer> ordemDeExame(int cotaSorteada, int tamanho) {
        List<Integer> ordem = new ArrayList<>(tamanho);
        for (int numero = cotaSorteada; numero <= tamanho; numero++) {
            ordem.add(numero);
        }
        for (int numero = cotaSorteada - 1; numero >= 1; numero--) {
            ordem.add(numero);
        }
        return List.copyOf(ordem);
    }
}
