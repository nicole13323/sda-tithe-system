package com.sda.tithe.exception;

import org.springframework.http.HttpStatus;

/** Carries a message CODE (e.g. PAYMENT_SUCCESS) that the React app translates. */
public class ApiException extends RuntimeException {
    private final HttpStatus status;
    private final String code;

    public ApiException(HttpStatus status, String code) {
        super(code);
        this.status = status;
        this.code = code;
    }
    public HttpStatus getStatus() { return status; }
    public String getCode() { return code; }
}
