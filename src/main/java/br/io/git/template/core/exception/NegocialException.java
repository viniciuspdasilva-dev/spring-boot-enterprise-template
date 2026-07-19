package br.io.git.template.core.exception;

import org.springframework.http.HttpStatus;

public class NegocialException extends RuntimeException {
    private final HttpStatus status;

    public NegocialException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public NegocialException(String message) {
        super(message);
        this.status = HttpStatus.BAD_REQUEST; // Padrão 400 se nenhum for informado
    }

    public HttpStatus getStatus() {
        return status;
    }
}
