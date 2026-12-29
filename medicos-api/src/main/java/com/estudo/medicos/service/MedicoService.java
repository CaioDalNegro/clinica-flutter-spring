package com.estudo.medicos.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.estudo.medicos.entity.Medico;
import com.estudo.medicos.exception.DadosDuplicadosException;
import com.estudo.medicos.exception.MedicoNaoEncontradoException;
import com.estudo.medicos.repository.MedicoRepository;

import jakarta.transaction.Transactional;

@Service
public class MedicoService {

    // Dependência responsável pelo acesso aos dados dos médicos
    private final MedicoRepository medicoRepository;

    // Construtor que recebe o repositório de médicos como parâmetro
    public MedicoService(MedicoRepository medicoRepository) {
        this.medicoRepository = medicoRepository;
    }

    // Cadastra um novo médico
    @Transactional
    public Medico cadastrarMedico(Medico medico) {

        // Verifica se o CRM já está cadastrado
        if (medicoRepository.existsByCrm(medico.getCrm())) {
            throw new DadosDuplicadosException(
                "Já existe um médico cadastrado com este CRM."
            );
        }

        // Verifica se o email já está cadastrado
        if (medicoRepository.existsByEmail(medico.getEmail())) {
            throw new DadosDuplicadosException(
                "Já existe um médico cadastrado com este email."
            );
        }

        return medicoRepository.save(medico);
    }

    // Método para listar todos os médicos cadastrados no banco de dados
    public List<Medico> listarMedicos() {
        return medicoRepository.findAll();
    }

    // Busca um médico pelo ID
    public Medico buscarMedicoPorId(Long id) {
        return medicoRepository.findById(id)
            .orElseThrow(() ->
                new MedicoNaoEncontradoException(
                    "Médico não encontrado com o ID: " + id
                )
            );
    }

    // Atualiza as informações de um médico
    @Transactional
    public Medico atualizarMedico(Long id, Medico medicoAtualizado) {

        // Busca o médico existente
        Medico medico = buscarMedicoPorId(id);

        // Verifica se outro médico possui o CRM informado
        if (medicoRepository.existsByCrmAndIdNot(
                medicoAtualizado.getCrm(), id)) {

            throw new DadosDuplicadosException(
                "O CRM informado já pertence a outro médico."
            );
        }

        // Verifica se outro médico possui o email informado
        if (medicoRepository.existsByEmailAndIdNot(
                medicoAtualizado.getEmail(), id)) {

            throw new DadosDuplicadosException(
                "O email informado já pertence a outro médico."
            );
        }

        // Atualiza as informações do médico
        medico.setNome(medicoAtualizado.getNome());
        medico.setCrm(medicoAtualizado.getCrm());
        medico.setEmail(medicoAtualizado.getEmail());
        medico.setTelefone(medicoAtualizado.getTelefone());
        medico.setEspecialidade(medicoAtualizado.getEspecialidade());
        medico.setAtivo(medicoAtualizado.isAtivo());

        return medicoRepository.save(medico);
    }

    // Realiza a exclusão lógica de um médico
    @Transactional
    public void excluirMedico(Long id) {

        // Busca o médico existente
        Medico medico = buscarMedicoPorId(id);

        // Desativa o cadastro sem remover do banco de dados
        medico.setAtivo(false);

        medicoRepository.save(medico);
    }
}
