package com.estudo.medicos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import com.estudo.medicos.entity.Medico;
import com.estudo.medicos.enums.Especialidade;
import com.estudo.medicos.exception.DadosDuplicadosException;
import com.estudo.medicos.exception.MedicoNaoEncontradoException;
import com.estudo.medicos.repository.MedicoRepository;

import jakarta.persistence.EntityManager;

// Testa o service com um banco H2 em memória; cada teste é desfeito ao final (rollback)
@DataJpaTest
@Import(MedicoService.class)
class MedicoServiceTest {

    // ID que não existe no banco, para testar exceções
    private static final Long ID_INEXISTENTE = 999_999L;

    @Autowired
    private MedicoService medicoService;        // Serviço que será testado

    @Autowired
    private MedicoRepository medicoRepository;  // Repositório para verificar o estado do banco após operações do service

    @Autowired
    private EntityManager entityManager;        // EntityManager para sincronizar com o banco e limpar o cache do JPA

    // Cadastro
    @Test
    @DisplayName("Deve cadastrar um médico com dados válidos")
    void deveCadastrarMedico() {
        Medico salvo = medicoService.cadastrarMedico(novoMedico("CRM-1", "ana@clinica.com"));
        sincronizarComBanco();

        Medico encontrado = medicoRepository.findById(salvo.getId()).orElseThrow();
        assertThat(encontrado.getCrm()).isEqualTo("CRM-1");
        assertThat(encontrado.getEmail()).isEqualTo("ana@clinica.com");
    }

    // Consulta de CRM duplicados
    @Test
    @DisplayName("Não deve cadastrar um médico com CRM já existente")
    void naoDeveCadastrarComCrmDuplicado() {
        salvar("CRM-1", "ana@clinica.com");

        assertThatThrownBy(() -> medicoService.cadastrarMedico(novoMedico("CRM-1", "bia@clinica.com")))
            .isInstanceOf(DadosDuplicadosException.class)
            .hasMessageContaining("CRM");

        assertThat(medicoRepository.count()).isEqualTo(1);
    }

    // Consulta de email duplicados
    @Test
    @DisplayName("Não deve cadastrar um médico com email já existente")
    void naoDeveCadastrarComEmailDuplicado() {
        salvar("CRM-1", "ana@clinica.com");

        assertThatThrownBy(() -> medicoService.cadastrarMedico(novoMedico("CRM-2", "ana@clinica.com")))
            .isInstanceOf(DadosDuplicadosException.class)
            .hasMessageContaining("email");

        assertThat(medicoRepository.count()).isEqualTo(1);
    }

    // Listagem e busca
    @Test
    @DisplayName("Deve listar todos os médicos")
    void deveListarMedicos() {
        salvar("CRM-1", "ana@clinica.com");
        salvar("CRM-2", "bia@clinica.com");

        assertThat(medicoService.listarMedicos())
            .extracting(Medico::getCrm)
            .containsExactlyInAnyOrder("CRM-1", "CRM-2");
    }

    // Busca por ID
    @Test
    @DisplayName("Deve buscar um médico pelo ID")
    void deveBuscarMedicoPorId() {
        Long id = salvar("CRM-1", "ana@clinica.com");

        assertThat(medicoService.buscarMedicoPorId(id).getCrm()).isEqualTo("CRM-1");
    }

    // Busca por ID inexistente
    @Test
    @DisplayName("Deve lançar exceção ao buscar um ID inexistente")
    void deveLancarExcecaoAoBuscarIdInexistente() {
        assertThatThrownBy(() -> medicoService.buscarMedicoPorId(ID_INEXISTENTE))
            .isInstanceOf(MedicoNaoEncontradoException.class)
            .hasMessageContaining(ID_INEXISTENTE.toString());
    }

    // Atualização
    @Test
    @DisplayName("Deve atualizar todos os dados do médico")
    void deveAtualizarMedico() {
        Long id = salvar("CRM-1", "ana@clinica.com");

        Medico dados = novoMedico("CRM-9", "nova@clinica.com");
        dados.setNome("Novo Nome");
        dados.setTelefone("11888888888");
        dados.setEspecialidade(Especialidade.PEDIATRIA);

        medicoService.atualizarMedico(id, dados);
        sincronizarComBanco();

        Medico atualizado = medicoRepository.findById(id).orElseThrow();
        assertThat(atualizado.getNome()).isEqualTo("Novo Nome");
        assertThat(atualizado.getCrm()).isEqualTo("CRM-9");
        assertThat(atualizado.getEmail()).isEqualTo("nova@clinica.com");
        assertThat(atualizado.getTelefone()).isEqualTo("11888888888");
        assertThat(atualizado.getEspecialidade()).isEqualTo(Especialidade.PEDIATRIA);
    }

    // Atualização mantendo o próprio CRM e email
    @Test
    @DisplayName("Deve permitir atualizar mantendo o próprio CRM e email")
    void deveAtualizarMantendoProprioCrmEEmail() {
        Long id = salvar("CRM-1", "ana@clinica.com");

        Medico dados = novoMedico("CRM-1", "ana@clinica.com");
        dados.setNome("Novo Nome");

        medicoService.atualizarMedico(id, dados);
        sincronizarComBanco();

        assertThat(medicoRepository.findById(id).orElseThrow().getNome()).isEqualTo("Novo Nome");
    }

    // Atualização com CRM ou email de outro médico
    @Test
    @DisplayName("Não deve atualizar com o CRM de outro médico")
    void naoDeveAtualizarComCrmDeOutroMedico() {
        salvar("CRM-1", "ana@clinica.com");
        Long id = salvar("CRM-2", "bia@clinica.com");

        assertThatThrownBy(() -> medicoService.atualizarMedico(id, novoMedico("CRM-1", "bia@clinica.com")))
            .isInstanceOf(DadosDuplicadosException.class)
            .hasMessageContaining("CRM");

        sincronizarComBanco();
        assertThat(medicoRepository.findById(id).orElseThrow().getCrm()).isEqualTo("CRM-2");
    }

    // Atualização com email de outro médico
    @Test
    @DisplayName("Não deve atualizar com o email de outro médico")
    void naoDeveAtualizarComEmailDeOutroMedico() {
        salvar("CRM-1", "ana@clinica.com");
        Long id = salvar("CRM-2", "bia@clinica.com");

        assertThatThrownBy(() -> medicoService.atualizarMedico(id, novoMedico("CRM-2", "ana@clinica.com")))
            .isInstanceOf(DadosDuplicadosException.class)
            .hasMessageContaining("email");

        sincronizarComBanco();
        assertThat(medicoRepository.findById(id).orElseThrow().getEmail()).isEqualTo("bia@clinica.com");
    }

    // Atualização com ID inexistente
    @Test
    @DisplayName("Deve lançar exceção ao atualizar um ID inexistente")
    void deveLancarExcecaoAoAtualizarIdInexistente() {
        assertThatThrownBy(() ->
                medicoService.atualizarMedico(ID_INEXISTENTE, novoMedico("CRM-1", "ana@clinica.com")))
            .isInstanceOf(MedicoNaoEncontradoException.class);
    }

    // Exclusão lógica
    @Test
    @DisplayName("Deve desativar o médico sem removê-lo do banco")
    void deveDesativarMedicoAoExcluir() {
        Long id = salvar("CRM-1", "ana@clinica.com");

        medicoService.excluirMedico(id);
        sincronizarComBanco();

        assertThat(medicoRepository.findById(id))
            .hasValueSatisfying(medico -> assertThat(medico.isAtivo()).isFalse());
    }

    // Exclusão lógica com ID inexistente
    @Test
    @DisplayName("Deve lançar exceção ao excluir um ID inexistente")
    void deveLancarExcecaoAoExcluirIdInexistente() {
        assertThatThrownBy(() -> medicoService.excluirMedico(ID_INEXISTENTE))
            .isInstanceOf(MedicoNaoEncontradoException.class);
    }

    // Cria um novo médico com os dados fornecidos
    private Medico novoMedico(String crm, String email) {
        Medico medico = new Medico();
        medico.setNome("Médico Teste");
        medico.setCrm(crm);
        medico.setEmail(email);
        medico.setTelefone("11999999999");
        medico.setEspecialidade(Especialidade.CARDIOLOGIA);
        medico.setAtivo(true);
        return medico;
    }

    // Testa que a exclusão lógica não é revertida ao atualizar o médico
    @Test
    @DisplayName("Não deve reativar um médico inativo ao atualizar")
    void naoDeveReativarMedicoAoAtualizar() {
        Long id = salvar("CRM-1", "ana@clinica.com");
        medicoService.excluirMedico(id);
        sincronizarComBanco();

        medicoService.atualizarMedico(id, novoMedico("CRM-1", "ana@clinica.com"));
        sincronizarComBanco();

        assertThat(medicoRepository.findById(id).orElseThrow().isAtivo()).isFalse();
    }

    // Testa que a listagem não retorna médicos inativos
    @Test
    @DisplayName("Não deve listar médicos inativos")
    void naoDeveListarMedicosInativos() {
        salvar("CRM-1", "ana@clinica.com");
        Long idInativo = salvar("CRM-2", "bia@clinica.com");
        medicoService.excluirMedico(idInativo);
        sincronizarComBanco();

        assertThat(medicoService.listarMedicos())
            .extracting(Medico::getCrm)
            .containsExactly("CRM-1");
    }

    // Salva direto pelo repositório, sem passar pelas regras do service
    private Long salvar(String crm, String email) {
        Long id = medicoRepository.save(novoMedico(crm, email)).getId();
        sincronizarComBanco();
        return id;
    }

    // Envia as alterações ao banco e limpa o cache do JPA, para a próxima leitura vir do banco
    private void sincronizarComBanco() {
        entityManager.flush();
        entityManager.clear();
    }
}
