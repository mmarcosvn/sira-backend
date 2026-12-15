package br.com.sira.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> tratarRegra(IllegalArgumentException ex) {
        return Map.of(
            "erro",
            ex.getMessage() == null ? "Dados informados inválidos." : ex.getMessage()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> tratarValidacao(MethodArgumentNotValidException ex) {

        String mensagem = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
            .distinct()
            .collect(Collectors.joining("; "));

        if (mensagem.isBlank()) {
            mensagem = "Dados informados são inválidos.";
        }

        return Map.of("erro", mensagem);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> tratarCorpoInvalido(HttpMessageNotReadableException ex) {
        return Map.of(
            "erro",
            "Corpo da requisição inválido ou com formato de data/hora incorreto."
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Map<String, String> tratarAcessoNegado(AccessDeniedException ex) {
        return Map.of(
            "erro",
            "Você não tem permissão para realizar esta ação."
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> tratarIntegridadeBanco(DataIntegrityViolationException ex) {
        return Map.of(
            "erro",
            "Não foi possível concluir a operação. Verifique se os dados já estão cadastrados ou relacionados a outros registros."
        );
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, String> tratarErroInterno(Exception ex) {
        return Map.of(
            "erro",
            "Ocorreu um erro interno no servidor. Tente novamente mais tarde."
        );
    }
}
