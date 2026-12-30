package com.estudo.medicos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.estudo.medicos.entity.Medico;

// Interface que define operações de acesso a dados para a entidade Medico
public interface MedicoRepository extends JpaRepository<Medico, Long> {

    Optional<Medico> findByCrm(String crm);                 // Busca um médico pelo CRM
    Optional<Medico> findByEmail(String email);             // Busca um médico pelo email
    boolean existsByCrm(String crm);                        // Verifica se já existe um médico com o CRM informado
    boolean existsByEmail(String email);                    // Verifica se já existe um médico com o email informado
    boolean existsByCrmAndIdNot(String crm, Long id);       // Verifica se outro médico possui o CRM informado
    boolean existsByEmailAndIdNot(String email, Long id);   // Verifica se outro médico possui o email informado
    List<Medico> findByAtivoTrue();                         // Busca apenas os médicos ativos
}
