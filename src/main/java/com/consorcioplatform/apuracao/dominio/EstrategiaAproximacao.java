package com.consorcioplatform.apuracao.dominio;

import java.util.List;

public interface EstrategiaAproximacao {

    List<Integer> ordemDeExame(int cotaSorteada, int tamanho);
}
