package com.estudo.medicos.dto;

import com.estudo.medicos.entity.Medico;
import com.estudo.medicos.enums.Especialidade;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// DTO para receber os dados de cadastro de um médico
public record MedicoRequestDTO(

    @NotBlank(message = "O nome é obrigatório.")
    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
    String nome,

    @NotBlank(message = "O CRM é obrigatório.")
    @Size(max = 20, message = "O CRM deve ter no máximo 20 caracteres.")
    String crm,

    @NotBlank(message = "O email é obrigatório.")
    @Email(message = "O email informado é inválido.")
    @Size(max = 150, message = "O email deve ter no máximo 150 caracteres.")
    String email,

    @Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres.")
    String telefone,

    @NotNull(message = "A especialidade é obrigatória.")
    Especialidade especialidade
) {

    // Converte os dados recebidos em entidade
    public Medico toEntity() {
        Medico medico = new Medico();
        medico.setNome(nome);
        medico.setCrm(crm);
        medico.setEmail(email);
        medico.setTelefone(telefone);
        medico.setEspecialidade(especialidade);
        return medico;
    }
}