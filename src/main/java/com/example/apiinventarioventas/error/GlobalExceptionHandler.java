package com.example.apiinventarioventas.error;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ProblemDetail problem(HttpStatus status, String message) {
        return ProblemDetail.forStatusAndDetail(status, message);
    }

    @ExceptionHandler(ApiException.class)
    public ProblemDetail business(ApiException e) {
        var problem = problem(e.getStatus(), e.getMessage());
        if (e.getStatus() == HttpStatus.BAD_REQUEST)
            problem.setProperty("errors", Map.of("items", e.getMessage()));
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validation(MethodArgumentNotValidException e) {
        var problem = problem(HttpStatus.BAD_REQUEST, "Datos inválidos");
        var fields = new LinkedHashMap<String, String>();
        e.getBindingResult().getFieldErrors().forEach(f -> fields.put(f.getField(), f.getDefaultMessage()));
        problem.setProperty("errors", fields);
        return problem;
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail parameters(HandlerMethodValidationException e) {
        var problem = problem(HttpStatus.BAD_REQUEST, "Parámetros inválidos");
        var fields = new LinkedHashMap<String, String>();
        e.getParameterValidationResults().forEach(r -> r.getResolvableErrors()
                .forEach(x -> fields.put(r.getMethodParameter().getParameterName(), x.getDefaultMessage())));
        problem.setProperty("errors", fields);
        return problem;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail type(MethodArgumentTypeMismatchException e) {
        var problem = problem(HttpStatus.BAD_REQUEST, "Parámetro inválido");
        problem.setProperty("errors", Map.of(e.getName(), "Tipo incorrecto"));
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail json() {
        var problem = problem(HttpStatus.BAD_REQUEST, "JSON inválido");
        problem.setProperty("errors", Map.of("body", "Formato incorrecto"));
        return problem;
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ProblemDetail lock() {

        return problem(HttpStatus.CONFLICT, "Conflicto de acceso al inventario; reintente");
    }

    @ExceptionHandler(org.springframework.web.ErrorResponseException.class)
    public ProblemDetail httpError(org.springframework.web.ErrorResponseException e) {

        return e.getBody();
    }

    @ExceptionHandler(org.springframework.web.servlet.NoHandlerFoundException.class)
    public ProblemDetail missingRoute() {

        return problem(HttpStatus.NOT_FOUND, "Ruta inexistente");
    }

    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public ProblemDetail missingResource() {

        return problem(HttpStatus.NOT_FOUND, "Recurso inexistente");
    }

    @ExceptionHandler(org.springframework.web.HttpRequestMethodNotSupportedException.class)
    public ProblemDetail method() {

        return problem(HttpStatus.METHOD_NOT_ALLOWED, "Método no permitido");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail unexpected(Exception e) {
        log.error("Error inesperado", e);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
    }
}
