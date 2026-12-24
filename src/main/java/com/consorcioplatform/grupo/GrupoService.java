package com.consorcioplatform.grupo;

import com.consorcioplatform.apuracao.dominio.TipoEstrategiaAproximacao;
import com.consorcioplatform.comum.ErroApiException;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GrupoService {

    private final GrupoRepository grupoRepository;
    private final Clock clock;

    public GrupoService(GrupoRepository grupoRepository, Clock clock) {
        this.grupoRepository = grupoRepository;
        this.clock = clock;
    }

    @Transactional
    public GrupoResponse criar(CriarGrupoRequest request) {
        TipoEstrategiaAproximacao estrategia = request.estrategiaAproximacao() != null
                ? request.estrategiaAproximacao()
                : TipoEstrategiaAproximacao.ALTERNADA_CIMA_PRIMEIRO;

        Grupo grupo = new Grupo(
                UUID.randomUUID(),
                request.nome(),
                request.tamanho(),
                request.valorCredito(),
                request.fundoDisponivel(),
                request.modalidadesPermitidas(),
                estrategia,
                clock.instant()
        );
        return GrupoResponse.de(grupoRepository.save(grupo));
    }

    @Transactional(readOnly = true)
    public GrupoResponse buscarPorId(UUID id) {
        return GrupoResponse.de(carregarGrupo(id));
    }

    @Transactional(readOnly = true)
    public List<GrupoResponse> listar() {
        return grupoRepository.findAllByOrderByCriadoEmAsc().stream()
                .map(GrupoResponse::de)
                .toList();
    }

    @Transactional
    public GrupoResponse atualizarFundo(UUID id, BigDecimal novoFundo) {
        Grupo grupo = carregarGrupo(id);
        grupo.atualizarFundoDisponivel(novoFundo);
        return GrupoResponse.de(grupoRepository.save(grupo));
    }

    public Grupo carregarGrupo(UUID id) {
        return grupoRepository.findById(id)
                .orElseThrow(() -> new ErroApiException(
                        HttpStatus.NOT_FOUND, "GRUPO_NAO_ENCONTRADO", "Grupo não encontrado: " + id));
    }
}
