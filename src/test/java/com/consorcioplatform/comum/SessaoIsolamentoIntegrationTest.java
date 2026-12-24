package com.consorcioplatform.comum;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class SessaoIsolamentoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void sessoesDiferentesDevemVerApenasSeusPropriosGrupos() throws Exception {
        String corpoA = """
                {
                  "nome": "Grupo Sessão A",
                  "tamanho": 10,
                  "valorCredito": 5000.00,
                  "fundoDisponivel": 10000.00,
                  "modalidadesPermitidas": ["SORTEIO"]
                }
                """;
        MvcResult criadoA = mockMvc.perform(post("/api/grupos")
                        .header("X-Session-Id", "sessao-a")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoA))
                .andExpect(status().isCreated())
                .andReturn();
        String grupoAId = objectMapper.readTree(criadoA.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/grupos").header("X-Session-Id", "sessao-a"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome").value("Grupo Sessão A"));

        mockMvc.perform(get("/api/grupos").header("X-Session-Id", "sessao-b"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/grupos/{id}", grupoAId).header("X-Session-Id", "sessao-b"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("GRUPO_NAO_ENCONTRADO"));
    }
}
