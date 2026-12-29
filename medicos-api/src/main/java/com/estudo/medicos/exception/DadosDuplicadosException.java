package com.estudo.medicos.exception;

// Exceção lançada quando há dados duplicados
public class DadosDuplicadosException extends RuntimeException {

    // Construtor que recebe uma mensagem de erro
    public DadosDuplicadosException(String message) {
        super(message);
    } 
}
