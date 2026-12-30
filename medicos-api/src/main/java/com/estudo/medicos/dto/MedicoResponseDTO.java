package com.estudo.medicos.dto;

import com.estudo.medicos.entity.Medico;
import com.estudo.medicos.enums.Especialidade;

// DTO com os dados do médico devolvidos pela API
public record MedicoResponseDTO(
    Long id,
    String nome,
    String crm,
    String email,
    String telefone,
    Especialidade especialidade,
    boolean ativo
) {

    // Converte a entidade em DTO de resposta
    public static MedicoResponseDTO fromEntity(Medico medico) {
        return new MedicoResponseDTO(
            medico.getId(),
            medico.getNome(),
            medico.getCrm(),
            medico.getEmail(),
            medico.getTelefone(),
            medico.getEspecialidade(),
            medico.isAtivo()
        );
    }
}