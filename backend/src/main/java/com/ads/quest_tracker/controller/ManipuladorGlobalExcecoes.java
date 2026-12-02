package com.ads.quest_tracker.controller;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;

@RestControllerAdvice
public class ManipuladorGlobalExcecoes {

    public record RespostaErro(
            @JsonProperty("status") int status,
            @JsonProperty("error") String erro,
            @JsonProperty("message") String mensagem
    ) {}

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<RespostaErro> tratarNaoEncontrado(NoSuchElementException ex) {
        return construirResposta(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<RespostaErro> tratarConflito(IllegalStateException ex) {
        return construirResposta(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler({IllegalArgumentException.class, NullPointerException.class})
    public ResponseEntity<RespostaErro> tratarRequisicaoInvalida(RuntimeException ex) {
        String mensagem = ex.getMessage() != null && !ex.getMessage().isBlank()
                ? ex.getMessage()
                : "Requisição inválida.";
        return construirResposta(HttpStatus.BAD_REQUEST, mensagem);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RespostaErro> tratarCorpoIlegivel(HttpMessageNotReadableException ex) {
        return construirResposta(HttpStatus.BAD_REQUEST, "Corpo da requisição inválido ou malformado.");
    }

    private ResponseEntity<RespostaErro> construirResposta(HttpStatus status, String mensagem) {
        RespostaErro corpo = new RespostaErro(status.value(), status.getReasonPhrase(), mensagem);
        return ResponseEntity.status(status).body(corpo);
    }
}
