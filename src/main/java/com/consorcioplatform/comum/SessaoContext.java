package com.consorcioplatform.comum;

public final class SessaoContext {

    public static final String SESSAO_PADRAO = "default";
    private static final ThreadLocal<String> ATUAL = ThreadLocal.withInitial(() -> SESSAO_PADRAO);

    private SessaoContext() {
    }

    public static String getSessaoId() {
        return ATUAL.get();
    }

    public static void setSessaoId(String sessaoId) {
        ATUAL.set(sessaoId == null || sessaoId.isBlank() ? SESSAO_PADRAO : sessaoId);
    }

    public static void limpar() {
        ATUAL.remove();
    }
}
