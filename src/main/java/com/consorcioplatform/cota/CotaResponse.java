package com.consorcioplatform.cota;

public record CotaResponse(
        int numero,
        ConsorciadoDto consorciado,
        SituacaoCota situacao,
        boolean contemplada,
        Integer contempladaNaAssembleia,
        boolean creditoLiberado) {

    public static CotaResponse de(Cota cota) {
        return new CotaResponse(
                cota.getNumero(),
                ConsorciadoDto.de(cota.getConsorciado()),
                cota.getSituacao(),
                cota.isContemplada(),
                cota.getContempladaNaAssembleia(),
                cota.isCreditoLiberado()
        );
    }
}
