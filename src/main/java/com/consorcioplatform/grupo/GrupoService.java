package com.consorcioplatform.grupo;

import com.consorcioplatform.apuracao.dominio.TipoEstrategiaAproximacao;
import com.consorcioplatform.comum.DemoDataSeeder;
import com.consorcioplatform.comum.ErroApiException;
import com.consorcioplatform.comum.SessaoContext;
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
    private final DemoDataSeeder demoDataSeeder;
    private final Clock clock;

    public GrupoService(
            GrupoRepository grupoRepository,
            DemoDataSeeder demoDataSeeder,
            Clock clock) {
        this.grupoRepository = grupoRepository;
        this.demoDataSeeder = demoDataSeeder;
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
                clock.instant(),
                SessaoContext.getSessaoId()
        );
        return GrupoResponse.de(grupoRepository.save(grupo));
    }

    @Transactional(readOnly = true)
    public GrupoResponse buscarPorId(UUID id) {
        return GrupoResponse.de(carregarGrupo(id));
    }

    @Transactional
    public List<GrupoResponse> listar() {
        String sessaoId = SessaoContext.getSessaoId();
        demoDataSeeder.garantirGrupoDemonstracao(sessaoId);
        return grupoRepository.findBySessaoIdOrderByCriadoEmAsc(sessaoId).stream()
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
        return grupoRepository.findByIdAndSessaoId(id, SessaoContext.getSessaoId())
                .orElseThrow(() -> new ErroApiException(
                        HttpStatus.NOT_FOUND, "GRUPO_NAO_ENCONTRADO", "Grupo não encontrado: " + id));
    }
}
