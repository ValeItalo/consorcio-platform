package com.consorcioplatform.grupo;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class CadastroGrupoECotaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void F1_E1_criarGrupoValido_retorna201ComEstrategiaPadraoELocation() throws Exception {
        String corpo = """
                {
                  "nome": "Grupo Fictício 001",
                  "tamanho": 500,
                  "valorCredito": 5000.00,
                  "fundoDisponivel": 10000.00,
                  "modalidadesPermitidas": ["SORTEIO"]
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/grupos/")))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.nome").value("Grupo Fictício 001"))
                .andExpect(jsonPath("$.tamanho").value(500))
                .andExpect(jsonPath("$.valorCredito").value(5000.00))
                .andExpect(jsonPath("$.fundoDisponivel").value(10000.00))
                .andExpect(jsonPath("$.estrategiaAproximacao").value("ALTERNADA_CIMA_PRIMEIRO"))
                .andExpect(jsonPath("$.criadoEm").isNotEmpty())
                .andReturn();

        String location = result.getResponse().getHeader("Location");
        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Grupo Fictício 001"));
    }

    @Test
    void F1_E2_criarGrupoComTamanho1_retorna400Validacao() throws Exception {
        String corpo = """
                {
                  "nome": "Grupo Inválido",
                  "tamanho": 1,
                  "valorCredito": 5000.00,
                  "fundoDisponivel": 10000.00,
                  "modalidadesPermitidas": ["SORTEIO"]
                }
                """;

        mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDACAO"));
    }

    @Test
    void F1_E3_criarGrupoComValorCreditoZero_retorna400Validacao() throws Exception {
        String corpo = """
                {
                  "nome": "Grupo Crédito Zero",
                  "tamanho": 100,
                  "valorCredito": 0,
                  "fundoDisponivel": 10000.00,
                  "modalidadesPermitidas": ["SORTEIO"]
                }
                """;

        mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDACAO"));
    }

    @Test
    void F1_E4_criarGrupoComModalidadesVazias_retorna400Validacao() throws Exception {
        String corpo = """
                {
                  "nome": "Grupo Sem Modalidade",
                  "tamanho": 100,
                  "valorCredito": 5000.00,
                  "fundoDisponivel": 10000.00,
                  "modalidadesPermitidas": []
                }
                """;

        mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDACAO"));
    }

    @Test
    void F1_E5_criarGrupoComValorCreditoTresCasasDecimais_retorna400Validacao() throws Exception {
        String corpo = """
                {
                  "nome": "Grupo Escala Inválida",
                  "tamanho": 100,
                  "valorCredito": 5000.123,
                  "fundoDisponivel": 10000.00,
                  "modalidadesPermitidas": ["SORTEIO"]
                }
                """;

        mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDACAO"));
    }

    @Test
    void F1_E6_criarCotaValida_retorna201ComPadroesCorretos() throws Exception {
        String grupoId = criarGrupo(500);
        String corpoCota = """
                {
                  "numero": 300,
                  "consorciado": { "nome": "Maria Fictícia", "email": "maria@exemplo.test" }
                }
                """;

        mockMvc.perform(post("/api/grupos/{id}/cotas", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoCota))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numero").value(300))
                .andExpect(jsonPath("$.consorciado.nome").value("Maria Fictícia"))
                .andExpect(jsonPath("$.consorciado.email").value("maria@exemplo.test"))
                .andExpect(jsonPath("$.situacao").value("ADIMPLENTE"))
                .andExpect(jsonPath("$.contemplada").value(false))
                .andExpect(jsonPath("$.contempladaNaAssembleia").isEmpty())
                .andExpect(jsonPath("$.creditoLiberado").value(false));
    }

    @Test
    void F1_E7_criarCotaAcimaDoTamanho_retorna422NumeroCotaForaDaFaixa() throws Exception {
        String grupoId = criarGrupo(500);
        String corpoCota = """
                {
                  "numero": 501,
                  "consorciado": { "nome": "João Fictício" }
                }
                """;

        mockMvc.perform(post("/api/grupos/{id}/cotas", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoCota))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("NUMERO_COTA_FORA_DA_FAIXA"));
    }

    @Test
    void F1_E8_criarCotaZero_retorna400Validacao() throws Exception {
        String grupoId = criarGrupo(500);
        String corpoCota = """
                {
                  "numero": 0,
                  "consorciado": { "nome": "João Fictício" }
                }
                """;

        mockMvc.perform(post("/api/grupos/{id}/cotas", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoCota))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDACAO"));
    }

    @Test
    void F1_E9_criarCotaDuplicada_retorna409CotaDuplicada() throws Exception {
        String grupoId = criarGrupo(500);
        String corpoCota = """
                {
                  "numero": 300,
                  "consorciado": { "nome": "Maria Fictícia" }
                }
                """;
        mockMvc.perform(post("/api/grupos/{id}/cotas", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoCota))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/grupos/{id}/cotas", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoCota))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("COTA_DUPLICADA"));
    }

    @Test
    void F1_E10_alterarSituacaoCotaParaInadimplente_mantemContempladaInalterada() throws Exception {
        String grupoId = criarGrupo(500);
        mockMvc.perform(post("/api/grupos/{id}/cotas", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "numero": 300, "consorciado": { "nome": "Maria Fictícia" } }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/api/grupos/{id}/cotas/300/situacao", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "situacao": "INADIMPLENTE" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("INADIMPLENTE"))
                .andExpect(jsonPath("$.contemplada").value(false));
    }

    @Test
    void F1_E11_ajustarFundoDisponivel_retorna200ComNovoValor() throws Exception {
        String grupoId = criarGrupo(500);

        mockMvc.perform(patch("/api/grupos/{id}/fundo", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "fundoDisponivel": 7500.50 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fundoDisponivel").value(7500.50));
    }

    @Test
    void F1_E12_criarCotaEmGrupoInexistente_retorna404GrupoNaoEncontrado() throws Exception {
        UUID idInexistente = UUID.randomUUID();

        mockMvc.perform(post("/api/grupos/{id}/cotas", idInexistente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "numero": 1, "consorciado": { "nome": "Ana Fictícia" } }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("GRUPO_NAO_ENCONTRADO"));
    }

    @Test
    void bordaF1_patchFundoNegativo_retorna400Validacao() throws Exception {
        String grupoId = criarGrupo(500);

        mockMvc.perform(patch("/api/grupos/{id}/fundo", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "fundoDisponivel": -1.00 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDACAO"));
    }

    @Test
    void bordaF1_patchSituacaoCotaInexistente_retorna404CotaNaoEncontrada() throws Exception {
        String grupoId = criarGrupo(500);

        mockMvc.perform(patch("/api/grupos/{id}/cotas/99/situacao", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "situacao": "INADIMPLENTE" }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("COTA_NAO_ENCONTRADA"));
    }

    @Test
    void bordaF1_grupoTamanho9999ECota9999_aceita() throws Exception {
        String grupoId = criarGrupo(9999);

        mockMvc.perform(post("/api/grupos/{id}/cotas", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "numero": 9999, "consorciado": { "nome": "Carlos Fictício" } }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numero").value(9999));
    }

    @Test
    void bordaF1_emailFormatoInvalido_retorna400Validacao() throws Exception {
        String grupoId = criarGrupo(500);

        mockMvc.perform(post("/api/grupos/{id}/cotas", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "numero": 10, "consorciado": { "nome": "Carlos Fictício", "email": "invalido" } }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDACAO"));
    }

    @Test
    void bordaF1_listarCotasOrdenadasPorNumeroEListarGrupos() throws Exception {
        String grupoId = criarGrupo(500);
        mockMvc.perform(post("/api/grupos/{id}/cotas", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "numero": 300, "consorciado": { "nome": "Cota 300" } }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/grupos/{id}/cotas", grupoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "numero": 10, "consorciado": { "nome": "Cota 10" } }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/grupos/{id}/cotas", grupoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].numero").value(10))
                .andExpect(jsonPath("$[1].numero").value(300));

        mockMvc.perform(get("/api/grupos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    private String criarGrupo(int tamanho) throws Exception {
        String corpo = """
                {
                  "nome": "Grupo Teste %d",
                  "tamanho": %d,
                  "valorCredito": 5000.00,
                  "fundoDisponivel": 10000.00,
                  "modalidadesPermitidas": ["SORTEIO"]
                }
                """.formatted(tamanho, tamanho);
        MvcResult result = mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asText();
    }
}
