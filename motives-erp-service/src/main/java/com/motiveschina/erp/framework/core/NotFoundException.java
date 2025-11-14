package com.motiveschina.erp.framework.core;

public class NotFoundException extends RuntimeException {

    private NotFoundException(String message) {
        super(message);
    }

    public static NotFoundException empty() {
        return new NotFoundException("No required principal can be found");
    }

    public static NotFoundException of(String message) {
        return new NotFoundException(message);
    }

    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}
