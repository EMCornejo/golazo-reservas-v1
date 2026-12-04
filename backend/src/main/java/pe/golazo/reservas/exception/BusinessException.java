package pe.golazo.reservas.exception;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {
    private final HttpStatus status;

    public BusinessException(String message) { this(HttpStatus.BAD_REQUEST, message); }
    public BusinessException(HttpStatus status, String message) { super(message); this.status = status; }
    public HttpStatus getStatus() { return status; }

    public static BusinessException notFound(String msg) { return new BusinessException(HttpStatus.NOT_FOUND, msg); }
    public static BusinessException conflict(String msg) { return new BusinessException(HttpStatus.CONFLICT, msg); }
    public static BusinessException forbidden(String msg) { return new BusinessException(HttpStatus.FORBIDDEN, msg); }
}
