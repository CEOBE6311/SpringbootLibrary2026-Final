package com.library.common;

public class BusinessException extends RuntimeException {

    private final int status;
    private final int code;

    public BusinessException(String message) {
        this(400, 1001, message);
    }

    public BusinessException(int status, int code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public int getStatus() {
        return status;
    }

    public int getCode() {
        return code;
    }
}
