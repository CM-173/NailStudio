package com.example.nailstudio.exception;

import org.springframework.http.HttpStatus;

/**
 * 业务异常：可选携带 HTTP 状态码，默认 400（请求不合法 / 业务规则不满足）
 */
public class BusinessException extends RuntimeException {
    private final HttpStatus status;

    public BusinessException(String message) {
        this(message, HttpStatus.BAD_REQUEST);
    }

    public BusinessException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
