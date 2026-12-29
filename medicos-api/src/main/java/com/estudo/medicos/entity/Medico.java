package com.estudo.medicos.entity;

import com.estudo.medicos.enums.Especialidade;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity // Entidade que representa um médico no banco de dados
@Table(name = "medicos") // Tabela no banco de dados que armazena informações sobre médicos
@Getter
@Setter
public class Medico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome; // Nome do médico

    @Column(nullable = false, unique = true, length = 20)
    private String crm; // Conselho Regional de Medicina

    @Column(nullable = false, unique = true, length = 150)
    private String email; // Email do médico
    
    @Column(length = 20)
    private String telefone; // Telefone do médico

    @Column(nullable = false)
    private boolean ativo = true; // Indica se o médico está ativo

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Especialidade especialidade; // Especialidade do médico
    
    // Construtor padrão
    public Medico() {
    }
}
