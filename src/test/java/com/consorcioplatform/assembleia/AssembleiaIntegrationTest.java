package com.consorcioplatform.assembleia;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class AssembleiaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void E11_grupoSemModalidadeSorteio_retorna422ENadaGravado() throws Exception {
        String grupoId = criarGrupo(500, "5000.00", "10000.00", "[\"LANCE_LIVRE\"]");

        mockMvc.perform(post("/api/grupos/{id}/assembleias", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoAssembleia(1, "2027-01-10",
                                "[\"54213\",\"87610\",\"02950\",\"11112\",\"99999\"]")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("MODALIDADE_NAO_PERMITIDA"));

        mockMvc.perform(get("/api/grupos/{id}/assembleias", grupoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void E12_assembleiaDuplicada_retorna409EMantemCotaEFundoInalterados() throws Exception {
        String grupoId = criarGrupo(500, "5000.00", "10000.00", "[\"SORTEIO\"]");
        criarCota(grupoId, 300, "Maria Fictícia");
        String corpo = corpoAssembleia(1, "2027-01-10",
                "[\"54213\",\"87610\",\"02950\",\"11112\",\"99999\"]");
        mockMvc.perform(post("/api/grupos/{id}/assembleias", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/grupos/{id}/assembleias", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ASSEMBLEIA_DUPLICADA"));

        mockMvc.perform(get("/api/grupos/{id}", grupoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fundoDisponivel").value(5000.00));
    }

    @Test
    void E13a_quatroPremios_retorna400PremiosInvalidos() throws Exception {
        String grupoId = criarGrupo(500, "5000.00", "10000.00", "[\"SORTEIO\"]");

        mockMvc.perform(post("/api/grupos/{id}/assembleias", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoAssembleia(1, "2027-01-10",
                                "[\"54213\",\"87610\",\"02950\",\"11112\"]")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PREMIOS_INVALIDOS"));
    }

    @Test
    void E13b_premioNaoNumerico_retorna400PremiosInvalidos() throws Exception {
        String grupoId = criarGrupo(500, "5000.00", "10000.00", "[\"SORTEIO\"]");

        mockMvc.perform(post("/api/grupos/{id}/assembleias", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoAssembleia(1, "2027-01-10",
                                "[\"12a45\",\"87610\",\"02950\",\"11112\",\"99999\"]")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PREMIOS_INVALIDOS"));
    }

    @Test
    void E15_quatroApuracoesSequenciaisEmGrupoDe3Cotas_contempla3DistintasE4aSemContemplacao() throws Exception {
        String grupoId = criarGrupo(3, "5000.00", "30000.00", "[\"SORTEIO\"]");
        criarCota(grupoId, 1, "Cota 1");
        criarCota(grupoId, 2, "Cota 2");
        criarCota(grupoId, 3, "Cota 3");
        String premios = "[\"54213\",\"87610\",\"02950\",\"11112\",\"99999\"]";

        Set<Integer> contempladas = new HashSet<>();
        for (int numero = 1; numero <= 3; numero++) {
            MvcResult res = mockMvc.perform(post("/api/grupos/{id}/assembleias", grupoId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(corpoAssembleia(numero, "2027-0" + numero + "-10", premios)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.resultado").value("CONTEMPLADA"))
                    .andReturn();
            JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
            contempladas.add(json.get("cotaContemplada").asInt());
        }

        assertThat(contempladas).containsExactlyInAnyOrder(1, 2, 3);

        mockMvc.perform(post("/api/grupos/{id}/assembleias", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoAssembleia(4, "2027-04-10", premios)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.resultado").value("SEM_CONTEMPLACAO"))
                .andExpect(jsonPath("$.motivo").value("NENHUMA_COTA_APTA"))
                .andExpect(jsonPath("$.fundoRestante").value(15000.00));

        mockMvc.perform(get("/api/grupos/{id}", grupoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fundoDisponivel").value(15000.00));
    }

    @Test
    void E16_apuracaoCompletaComPremiosFS1_atualizaCotaEFundoEGravaAuditoria() throws Exception {
        String grupoId = criarGrupo(500, "5000.00", "10000.00", "[\"SORTEIO\"]");
        criarCota(grupoId, 300, "Maria Fictícia");

        mockMvc.perform(post("/api/grupos/{id}/assembleias", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoAssembleia(1, "2027-01-10",
                                "[\"54300\",\"87610\",\"02950\",\"11112\",\"99999\"]")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.grupoId").value(grupoId))
                .andExpect(jsonPath("$.assembleia").value(1))
                .andExpect(jsonPath("$.dataAssembleia").value("2027-01-10"))
                .andExpect(jsonPath("$.apuradaEm").isNotEmpty())
                .andExpect(jsonPath("$.versaoRegras").value("2"))
                .andExpect(jsonPath("$.estrategia").value("ALTERNADA_CIMA_PRIMEIRO"))
                .andExpect(jsonPath("$.numeroFormado").value(54300))
                .andExpect(jsonPath("$.cotaSorteada").value(300))
                .andExpect(jsonPath("$.premioUtilizado").value(1))
                .andExpect(jsonPath("$.limiteFaixaJusta").value(100000))
                .andExpect(jsonPath("$.resultado").value("CONTEMPLADA"))
                .andExpect(jsonPath("$.motivo").value(nullValue()))
                .andExpect(jsonPath("$.cotaContemplada").value(300))
                .andExpect(jsonPath("$.creditoContemplado").value(5000.00))
                .andExpect(jsonPath("$.fundoAnterior").value(10000.00))
                .andExpect(jsonPath("$.fundoRestante").value(5000.00))
                .andExpect(jsonPath("$.passos", hasSize(1)))
                .andExpect(jsonPath("$.passos[0].cota").value(300))
                .andExpect(jsonPath("$.passos[0].resultado").value("APTA"))
                .andExpect(jsonPath("$.passos[0].motivo").value(nullValue()));

        mockMvc.perform(get("/api/grupos/{id}/cotas", grupoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numero").value(300))
                .andExpect(jsonPath("$[0].contemplada").value(true))
                .andExpect(jsonPath("$[0].contempladaNaAssembleia").value(1))
                .andExpect(jsonPath("$[0].creditoLiberado").value(false));

        mockMvc.perform(get("/api/grupos/{id}", grupoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fundoDisponivel").value(5000.00));

        mockMvc.perform(get("/api/grupos/{id}/assembleias/1", grupoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cotaContemplada").value(300));
    }

    @Test
    void E17_verificacaoNaVersaoAtual_reproduzResultadoCampoACampo() throws Exception {
        String grupoId = criarGrupo(500, "5000.00", "10000.00", "[\"SORTEIO\"]");
        criarCota(grupoId, 300, "Maria Fictícia");
        mockMvc.perform(post("/api/grupos/{id}/assembleias", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoAssembleia(1, "2027-01-10",
                                "[\"54213\",\"87610\",\"02950\",\"11112\",\"99999\"]")))
                .andExpect(status().isCreated());

        MvcResult result = mockMvc.perform(get("/api/grupos/{id}/assembleias/1/verificacao", grupoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reproduziu").value(true))
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(json.get("resultadoRecalculado")).isEqualTo(json.get("resultadoOriginal"));
    }

    @Test
    void E18_buscarAssembleiaInexistente_retorna404AssembleiaNaoEncontrada() throws Exception {
        String grupoId = criarGrupo(500, "5000.00", "10000.00", "[\"SORTEIO\"]");

        mockMvc.perform(get("/api/grupos/{id}/assembleias/99", grupoId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ASSEMBLEIA_NAO_ENCONTRADA"));
    }

    @Test
    void E19_duasRequisicoesSimultaneasMesmoGrupoENumero_uma201EOutra409EstadoConsistente() throws Exception {
        String grupoId = criarGrupo(500, "5000.00", "10000.00", "[\"SORTEIO\"]");
        criarCota(grupoId, 300, "Maria Fictícia");
        criarCota(grupoId, 301, "João Fictício");
        String corpo = corpoAssembleia(1, "2027-01-10",
                "[\"54213\",\"87610\",\"02950\",\"11112\",\"99999\"]");

        CountDownLatch pronta = new CountDownLatch(2);
        CountDownLatch largada = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);

        List<Future<MvcResult>> futures = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            futures.add(pool.submit(() -> {
                pronta.countDown();
                largada.await();
                return mockMvc.perform(post("/api/grupos/{id}/assembleias", grupoId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(corpo))
                        .andReturn();
            }));
        }
        pronta.await();
        largada.countDown();

        List<Integer> statuses = new ArrayList<>();
        List<String> codesConflito = new ArrayList<>();
        for (Future<MvcResult> f : futures) {
            MvcResult res = f.get();
            int st = res.getResponse().getStatus();
            statuses.add(st);
            if (st == 409) {
                JsonNode err = objectMapper.readTree(res.getResponse().getContentAsString());
                codesConflito.add(err.get("code").asText());
            }
        }
        pool.shutdown();

        assertThat(statuses).containsExactlyInAnyOrder(201, 409);
        assertThat(codesConflito).hasSize(1);
        assertThat(codesConflito.getFirst()).isIn("ASSEMBLEIA_DUPLICADA", "CONFLITO_CONCORRENCIA");

        mockMvc.perform(get("/api/grupos/{id}", grupoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fundoDisponivel").value(5000.00));

        MvcResult cotasRes = mockMvc.perform(get("/api/grupos/{id}/cotas", grupoId))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode cotas = objectMapper.readTree(cotasRes.getResponse().getContentAsString());
        long qtdContempladas = 0;
        for (JsonNode c : cotas) {
            if (c.get("contemplada").asBoolean()) {
                qtdContempladas++;
            }
        }
        assertThat(qtdContempladas).isEqualTo(1L);
    }

    @Test
    void E20_putPatchDeleteEmAssembleia_retornam405EMantemInalterada() throws Exception {
        String grupoId = criarGrupo(500, "5000.00", "10000.00", "[\"SORTEIO\"]");
        criarCota(grupoId, 300, "Maria Fictícia");
        mockMvc.perform(post("/api/grupos/{id}/assembleias", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoAssembleia(1, "2027-01-10",
                                "[\"54213\",\"87610\",\"02950\",\"11112\",\"99999\"]")))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/grupos/{id}/assembleias/1", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(patch("/api/grupos/{id}/assembleias/1", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(delete("/api/grupos/{id}/assembleias/1", grupoId))
                .andExpect(status().isMethodNotAllowed());

        mockMvc.perform(get("/api/grupos/{id}/assembleias/1", grupoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cotaContemplada").value(300));
    }

    @Test
    void E21_verificacaoComVersaoDeRegrasDiferente_naoRecalculaERetornaReproduziuNull() throws Exception {
        String grupoId = criarGrupo(500, "5000.00", "10000.00", "[\"SORTEIO\"]");
        Instant agora = Instant.parse("2027-01-10T14:30:00Z");
        jdbcTemplate.update("""
                INSERT INTO assembleia (
                    id, grupo_id, numero, data_assembleia, apurada_em,
                    versao_regras, premios_loteria_federal, entrada_json, resultado_json, criada_em
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                UUID.randomUUID(),
                UUID.fromString(grupoId),
                1,
                LocalDate.of(2027, 1, 10),
                agora,
                "0",
                "[\"54213\",\"87610\",\"02950\",\"11112\",\"99999\"]",
                "{}",
                "{}",
                agora
        );

        mockMvc.perform(get("/api/grupos/{id}/assembleias/1/verificacao", grupoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reproduziu").value(nullValue()))
                .andExpect(jsonPath("$.motivo").value("VERSAO_DE_REGRAS_DIFERENTE"))
                .andExpect(jsonPath("$.versaoGravada").value("0"))
                .andExpect(jsonPath("$.versaoAtual").value("2"));
    }

    private String criarGrupo(int tamanho, String credito, String fundo, String modalidadesJson) throws Exception {
        String corpo = """
                {
                  "nome": "Grupo F2 %d",
                  "tamanho": %d,
                  "valorCredito": %s,
                  "fundoDisponivel": %s,
                  "modalidadesPermitidas": %s
                }
                """.formatted(tamanho, tamanho, credito, fundo, modalidadesJson);
        MvcResult result = mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }

    private void criarCota(String grupoId, int numero, String nome) throws Exception {
        mockMvc.perform(post("/api/grupos/{id}/cotas", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "numero": %d, "consorciado": { "nome": "%s" } }
                                """.formatted(numero, nome)))
                .andExpect(status().isCreated());
    }

    private String corpoAssembleia(int numero, String data, String premiosJson) {
        return """
                {
                  "numero": %d,
                  "dataAssembleia": "%s",
                  "premiosLoteriaFederal": %s
                }
                """.formatted(numero, data, premiosJson);
    }
}
