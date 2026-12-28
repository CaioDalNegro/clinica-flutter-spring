package com.estudo.medicos.entity;

import com.estudo.medicos.enums.Especialidade;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity // Entidade que representa um médico no banco de dados
@Table(name = "medicos") // Tabela no banco de dados que armazena informações sobre médicos
public class Medico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome; // Nome do médico
    private String crm; // Conselho Regional de Medicina
    private String email; // Email do médico
    private String telefone; // Telefone do médico
    private boolean ativo; // Indica se o médico está ativo

    @Enumerated(EnumType.STRING)
    private Especialidade especialidade; // Especialidade do médico
    
    // Construtor padrão------------------------------------>
    public Medico() {
    }

    // Getters e Setters ----------------------------------->
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCrm() {
        return crm;
    }

    public void setCrm(String crm) {
        this.crm = crm;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public Especialidade getEspecialidade() {
        return especialidade;
    }
    
    public void setEspecialidade(Especialidade especialidade) {
        this.especialidade = especialidade;
    }
}
