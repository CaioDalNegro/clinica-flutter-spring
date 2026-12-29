package com.estudo.medicos.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.estudo.medicos.entity.Medico;
import com.estudo.medicos.repository.MedicoRepository;

@Service
public class MedicoService {

    // Dependência responsável pelo acesso aos dados dos médicos
    private final MedicoRepository medicoRepository;

    // Construtor que recebe o repositório de médicos como parâmetro
    public MedicoService(MedicoRepository medicoRepository) {
        this.medicoRepository = medicoRepository;
    }

    // Método para cadastrar um novo médico no banco de dados
    public Medico cadastrarMedico(Medico medico) {
        // Lógica para cadastrar um médico no banco de dados
        return medicoRepository.save(medico);
    }

    // Método para listar todos os médicos cadastrados no banco de dados
    public List<Medico> listarMedicos() {
        return medicoRepository.findAll();
    }

    // Método para buscar um médico pelo seu ID
    public Optional<Medico> buscarMedicoPorId(Long id) {
        return medicoRepository.findById(id);
    }

    // Método para atualizar as informações de um médico existente
    public Medico atualizarMedico(Long id, Medico medicoAtualizado) {

        // Verifica se o médico com o ID fornecido existe no banco de dados
        Optional<Medico> medicoExistente = medicoRepository.findById(id);

        // Se o médico existir, atualiza suas informações e salva no banco de dados
        if (medicoExistente.isPresent()) {

            Medico medico = medicoExistente.get();                          // Obtém o médico existente do Optional
            medico.setNome(medicoAtualizado.getNome());                     // Atualiza o nome do médico
            medico.setCrm(medicoAtualizado.getCrm());                       // Atualiza o CRM do médico
            medico.setEmail(medicoAtualizado.getEmail());                   // Atualiza o email do médico
            medico.setTelefone(medicoAtualizado.getTelefone());             // Atualiza o telefone do médico
            medico.setEspecialidade(medicoAtualizado.getEspecialidade());   // Atualiza a especialidade do médico
            medico.setAtivo(medicoAtualizado.isAtivo());                    // Atualiza o status de ativo do médico

            return medicoRepository.save(medico);                           // Atualize outros campos conforme necessário
        } else {
            throw new RuntimeException("Médico não encontrado com o ID: " + id);
        }
    }

    // Método para excluir um médico pelo seu ID
    public void excluirMedico(Long id) {
        
        // Verifica se o médico com o ID fornecido existe no banco de dados
        Optional<Medico> medicoExistente = medicoRepository.findById(id);

        // Se o médico existir, exclui-o do banco de dados
        if (medicoExistente.isPresent()) {
            medicoRepository.deleteById(id);
        } else {
            throw new RuntimeException("Médico não encontrado com o ID: " + id);
        }
    }
}
