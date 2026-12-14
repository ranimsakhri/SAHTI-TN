package tn.sahti.backend.exception;

import org.springframework.http.HttpStatus;

/**
 * Erreur métier renvoyée au client sous la forme { "code": "...", "message": "..." }.
 * Le mobile s'appuie sur "code" (ex. PREMIUM_REQUIRED) pour rediriger l'utilisateur.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public ApiException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }
}
