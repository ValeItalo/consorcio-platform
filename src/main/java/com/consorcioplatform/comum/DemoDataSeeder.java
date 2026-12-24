package com.consorcioplatform.comum;

import com.consorcioplatform.apuracao.dominio.TipoEstrategiaAproximacao;
import com.consorcioplatform.cota.Consorciado;
import com.consorcioplatform.cota.Cota;
import com.consorcioplatform.cota.CotaRepository;
import com.consorcioplatform.cota.SituacaoCota;
import com.consorcioplatform.grupo.Grupo;
import com.consorcioplatform.grupo.GrupoRepository;
import com.consorcioplatform.grupo.ModalidadeContemplacao;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DemoDataSeeder implements ApplicationRunner {

    private static final List<String[]> PARTICIPANTES_DEMO = List.of(
            new String[]{"Ana Paula Costa", "ana.costa@exemplo.com"},
            new String[]{"Bruno Henrique Lima", "bruno.lima@exemplo.com"},
            new String[]{"Carla Mendes Rocha", "carla.rocha@exemplo.com"},
            new String[]{"Diego Almeida Silva", "diego.silva@exemplo.com"},
            new String[]{"Eduarda Ferreira Nunes", "eduarda.nunes@exemplo.com"},
            new String[]{"Felipe Oliveira Santos", "felipe.santos@exemplo.com"},
            new String[]{"Gabriela Souza Martins", "gabriela.martins@exemplo.com"},
            new String[]{"Henrique Barbosa Dias", "henrique.dias@exemplo.com"},
            new String[]{"Isabela Ribeiro Gomes", "isabela.gomes@exemplo.com"},
            new String[]{"João Pedro Carvalho", "joao.carvalho@exemplo.com"}
    );

    private final GrupoRepository grupoRepository;
    private final CotaRepository cotaRepository;
    private final Clock clock;
    private final boolean seedHabilitado;

    public DemoDataSeeder(
            GrupoRepository grupoRepository,
            CotaRepository cotaRepository,
            Clock clock,
            @Value("${app.demo.seed:false}") boolean seedHabilitado) {
        this.grupoRepository = grupoRepository;
        this.cotaRepository = cotaRepository;
        this.clock = clock;
        this.seedHabilitado = seedHabilitado;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        garantirGrupoDemonstracao(SessaoContext.SESSAO_PADRAO);
    }

    @Transactional
    public void garantirGrupoDemonstracao(String sessaoId) {
        if (!seedHabilitado || grupoRepository.existsBySessaoId(sessaoId)) {
            return;
        }

        UUID grupoId = UUID.randomUUID();
        Grupo grupoDemo = new Grupo(
                grupoId,
                "Grupo Demonstração — 10 Cotas",
                10,
                new BigDecimal("5000.00"),
                new BigDecimal("15000.00"),
                Set.of(ModalidadeContemplacao.SORTEIO),
                TipoEstrategiaAproximacao.ALTERNADA_CIRCULAR,
                clock.instant(),
                sessaoId
        );
        grupoRepository.save(grupoDemo);

        for (int i = 0; i < PARTICIPANTES_DEMO.size(); i++) {
            int numero = i + 1;
            String[] dados = PARTICIPANTES_DEMO.get(i);
            Cota cota = new Cota(
                    UUID.randomUUID(),
                    grupoId,
                    numero,
                    new Consorciado(dados[0], dados[1])
            );
            if (numero == 4 || numero == 8) {
                cota.alterarSituacao(SituacaoCota.INADIMPLENTE);
            }
            cotaRepository.save(cota);
        }
    }
}
