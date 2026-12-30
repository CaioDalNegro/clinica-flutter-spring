package com.estudo.medicos.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Converte as exceções da aplicação em respostas HTTP
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Médico não encontrado: 404 Not Found
    @ExceptionHandler(MedicoNaoEncontradoException.class)
    public ProblemDetail tratarNaoEncontrado(MedicoNaoEncontradoException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // CRM ou email já cadastrado: 409 Conflict
    @ExceptionHandler(DadosDuplicadosException.class)
    public ProblemDetail tratarDadosDuplicados(DadosDuplicadosException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    // Dados reprovados pelo @Valid: 400 Bad Request
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail tratarValidacao(MethodArgumentNotValidException ex) {
        Map<String, String> erros = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
            .forEach(erro -> erros.putIfAbsent(erro.getField(), erro.getDefaultMessage()));

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST, "Um ou mais campos são inválidos.");
        problema.setProperty("erros", erros);
        return problema;
    }
}