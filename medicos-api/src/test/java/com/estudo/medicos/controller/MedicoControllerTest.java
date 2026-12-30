package com.estudo.medicos.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.estudo.medicos.entity.Medico;
import com.estudo.medicos.enums.Especialidade;
import com.estudo.medicos.exception.DadosDuplicadosException;
import com.estudo.medicos.exception.MedicoNaoEncontradoException;
import com.estudo.medicos.service.MedicoService;

// Testa a camada web (rotas, códigos HTTP e JSON) com o service simulado
@WebMvcTest(MedicoController.class)
class MedicoControllerTest {

    private static final String JSON_VALIDO = """
        {
          "nome": "Ana Souza",
          "crm": "CRM-1",
          "email": "ana@clinica.com",
          "telefone": "11999999999",
          "especialidade": "CARDIOLOGIA"
        }
        """;

    @Autowired
    private MockMvc mockMvc;                // Simula requisições HTTP

    @MockitoBean
    private MedicoService medicoService;    // Service simulado

    // Testa se o cadastro válido retorna 201 e os dados do médico criado
    @Test
    @DisplayName("POST válido deve retornar 201 com o médico criado")
    void deveCadastrar() throws Exception {
        when(medicoService.cadastrarMedico(any())).thenReturn(medico());

        mockMvc.perform(post("/medicos").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/medicos/1"))
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.crm").value("CRM-1"))
            .andExpect(jsonPath("$.ativo").value(true));
    }

    // Testa se o cadastro com dados duplicados retorna 409 Conflict
    @Test
    @DisplayName("POST com dados duplicados deve retornar 409")
    void deveRetornar409() throws Exception {
        when(medicoService.cadastrarMedico(any()))
            .thenThrow(new DadosDuplicadosException("CRM já cadastrado."));

        mockMvc.perform(post("/medicos").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.detail").value("CRM já cadastrado."));
    }

    // Testa se dados inválidos retornam 400 com a identificação dos campos incorretos
    @Test
    @DisplayName("POST inválido deve retornar 400 com os campos errados")
    void deveRetornar400ComCampos() throws Exception {
        String json = JSON_VALIDO.replace("Ana Souza", "").replace("ana@clinica.com", "abc");

        mockMvc.perform(post("/medicos").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.erros.nome").value("O nome é obrigatório."))
            .andExpect(jsonPath("$.erros.email").value("O email informado é inválido."));

        verifyNoInteractions(medicoService);
    }

    // Testa se uma especialidade inexistente retorna 400 Bad Request
    @Test
    @DisplayName("POST com especialidade inexistente deve retornar 400")
    void deveRetornar400ParaEspecialidadeInexistente() throws Exception {
        String json = JSON_VALIDO.replace("CARDIOLOGIA", "ASTROLOGIA");

        mockMvc.perform(post("/medicos").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.erros").doesNotExist());

        verifyNoInteractions(medicoService);
    }

    // Testa se a busca por um ID inexistente retorna 404 Not Found
    @Test
    @DisplayName("GET com ID inexistente deve retornar 404")
    void deveRetornar404() throws Exception {
        when(medicoService.buscarMedicoPorId(999L))
            .thenThrow(new MedicoNaoEncontradoException("Médico não encontrado."));

        mockMvc.perform(get("/medicos/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.detail").value("Médico não encontrado."));
    }

    // Testa se a exclusão retorna 204 e chama o método correspondente no service
    @Test
    @DisplayName("DELETE deve retornar 204 e chamar o service")
    void deveExcluir() throws Exception {
        mockMvc.perform(delete("/medicos/1"))
            .andExpect(status().isNoContent());

        verify(medicoService).excluirMedico(1L);
    }

    // Cria um médico de exemplo para utilizar nos testes do controller
    private Medico medico() {
        Medico medico = new Medico();
        medico.setId(1L);
        medico.setNome("Ana Souza");
        medico.setCrm("CRM-1");
        medico.setEmail("ana@clinica.com");
        medico.setTelefone("11999999999");
        medico.setEspecialidade(Especialidade.CARDIOLOGIA);
        return medico;
    }

    // Testa se a listagem retorna 200 e apresenta os médicos cadastrados
    @Test
    @DisplayName("GET deve retornar 200 com a lista de médicos")
    void deveListarMedicos() throws Exception {
        when(medicoService.listarMedicos())
            .thenReturn(List.of(medico()));

        mockMvc.perform(get("/medicos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].crm").value("CRM-1"));
    }

    // Testa se a atualização válida retorna 200 e os dados do médico atualizado
    @Test
    @DisplayName("PUT válido deve retornar 200 com o médico atualizado")
    void deveAtualizarMedico() throws Exception {
        when(medicoService.atualizarMedico(eq(1L), any()))
            .thenReturn(medico());

        mockMvc.perform(put("/medicos/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_VALIDO))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.crm").value("CRM-1"))
            .andExpect(jsonPath("$.nome").value("Ana Souza"));
    }
}