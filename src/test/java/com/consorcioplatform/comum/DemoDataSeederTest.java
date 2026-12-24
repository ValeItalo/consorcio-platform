package com.consorcioplatform.comum;

import static org.assertj.core.api.Assertions.assertThat;

import com.consorcioplatform.cota.Cota;
import com.consorcioplatform.cota.CotaRepository;
import com.consorcioplatform.cota.SituacaoCota;
import com.consorcioplatform.grupo.Grupo;
import com.consorcioplatform.grupo.GrupoRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "app.demo.seed=true",
        "spring.datasource.url=jdbc:h2:mem:consorcio_seed_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class DemoDataSeederTest {

    @Autowired
    private GrupoRepository grupoRepository;

    @Autowired
    private CotaRepository cotaRepository;

    @Test
    void devePopularGrupoDemonstracaoCom10CotasESaldoInicial() {
        List<Grupo> grupos = grupoRepository.findAll();
        assertThat(grupos).hasSize(1);

        Grupo demo = grupos.getFirst();
        assertThat(demo.getTamanho()).isEqualTo(10);
        assertThat(demo.getValorCredito()).isEqualByComparingTo("5000.00");
        assertThat(demo.getFundoDisponivel()).isEqualByComparingTo("15000.00");

        List<Cota> cotas = cotaRepository.findByGrupoIdOrderByNumeroAsc(demo.getId());
        assertThat(cotas).hasSize(10);
        assertThat(cotas.stream().filter(c -> c.getSituacao() == SituacaoCota.INADIMPLENTE).count())
                .isEqualTo(2);
    }
}
