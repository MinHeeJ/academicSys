package kr.ac.knue.common.api;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {
    private final HttpStatus status;
    private final String code;
    private final String canonicalId;

    public BusinessException(HttpStatus status, String code, String message, String canonicalId) {
        super(message);
        this.status = status;
        this.code = code;
        this.canonicalId = canonicalId;
    }

    public HttpStatus status() {
        return status;
    }

    public String code() {
        return code;
    }

    public String canonicalId() {
        return canonicalId;
    }
}
