package com.estudo.medicos.exception;

// Exceção lançada quando um médico não é encontrado
public class MedicoNaoEncontradoException extends RuntimeException {

    // Construtor que recebe uma mensagem de erro
    public MedicoNaoEncontradoException(String message) {
        super(message);
    }
}
