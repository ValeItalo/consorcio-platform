package com.consorcioplatform.cota;

import com.consorcioplatform.comum.ErroApiException;
import com.consorcioplatform.grupo.Grupo;
import com.consorcioplatform.grupo.GrupoService;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CotaService {

    private final GrupoService grupoService;
    private final CotaRepository cotaRepository;

    public CotaService(GrupoService grupoService, CotaRepository cotaRepository) {
        this.grupoService = grupoService;
        this.cotaRepository = cotaRepository;
    }

    @Transactional
    public CotaResponse criar(UUID grupoId, CriarCotaRequest request) {
        Grupo grupo = grupoService.carregarGrupo(grupoId);

        if (request.numero() > grupo.getTamanho()) {
            throw new ErroApiException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "NUMERO_COTA_FORA_DA_FAIXA",
                    "Número da cota " + request.numero() + " excede o tamanho do grupo (" + grupo.getTamanho() + ")");
        }

        if (cotaRepository.existsByGrupoIdAndNumero(grupoId, request.numero())) {
            throw new ErroApiException(
                    HttpStatus.CONFLICT,
                    "COTA_DUPLICADA",
                    "Já existe cota número " + request.numero() + " no grupo");
        }

        Cota cota = new Cota(
                UUID.randomUUID(),
                grupoId,
                request.numero(),
                new Consorciado(request.consorciado().nome(), request.consorciado().email())
        );

        try {
            return CotaResponse.de(cotaRepository.saveAndFlush(cota));
        } catch (DataIntegrityViolationException ex) {
            throw new ErroApiException(
                    HttpStatus.CONFLICT,
                    "COTA_DUPLICADA",
                    "Já existe cota número " + request.numero() + " no grupo");
        }
    }

    @Transactional(readOnly = true)
    public List<CotaResponse> listarPorGrupo(UUID grupoId) {
        grupoService.carregarGrupo(grupoId);
        return cotaRepository.findByGrupoIdOrderByNumeroAsc(grupoId).stream()
                .map(CotaResponse::de)
                .toList();
    }

    @Transactional
    public CotaResponse alterarSituacao(UUID grupoId, int numero, SituacaoCota novaSituacao) {
        grupoService.carregarGrupo(grupoId);
        Cota cota = cotaRepository.findByGrupoIdAndNumero(grupoId, numero)
                .orElseThrow(() -> new ErroApiException(
                        HttpStatus.NOT_FOUND,
                        "COTA_NAO_ENCONTRADA",
                        "Cota " + numero + " não encontrada no grupo"));
        cota.alterarSituacao(novaSituacao);
        return CotaResponse.de(cotaRepository.save(cota));
    }
}
