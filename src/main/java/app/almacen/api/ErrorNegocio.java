package app.almacen.api;

import org.springframework.http.HttpStatus;

public class ErrorNegocio extends RuntimeException {
    private final HttpStatus status;

    public ErrorNegocio(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() { return status; }
}
