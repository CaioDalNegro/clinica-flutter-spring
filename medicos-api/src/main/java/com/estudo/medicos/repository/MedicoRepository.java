package com.estudo.medicos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.estudo.medicos.entity.Medico;

// Interface que define operações de acesso a dados para a entidade Medico
public interface MedicoRepository extends JpaRepository<Medico, Long> {
}
