package com.estudo.medicos.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

// Testa se a documentação da API é gerada corretamente
@SpringBootTest
@AutoConfigureMockMvc
class OpenApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Deve documentar os endpoints de médicos")
    void deveGerarDocumentacao() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.info.title").value("API de Médicos"))
            .andExpect(jsonPath("$.paths['/medicos'].post.responses['201']").exists())
            .andExpect(jsonPath("$.paths['/medicos'].get.responses['200']").exists())
            .andExpect(jsonPath("$.paths['/medicos/{id}'].get.responses['404']").exists())
            .andExpect(jsonPath("$.paths['/medicos/{id}'].put.responses['409']").exists())
            .andExpect(jsonPath("$.paths['/medicos/{id}'].delete.responses['204']").exists())
            .andExpect(jsonPath("$.paths['/medicos/{id}'].delete.responses['200']").doesNotExist());
    }
}
