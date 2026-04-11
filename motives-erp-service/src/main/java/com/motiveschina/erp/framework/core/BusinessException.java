package com.motiveschina.erp.framework.core;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    public final String error;

    public BusinessException(String error, String message) {
        super(message);
        this.error = error;
    }

    public static BusinessException of(String error, String message) {
        return new BusinessException(error, message);
    }

    public static BusinessException of(String message) {
        return new BusinessException("ERROR", message);
    }

    public static BusinessException notFound( String message) {
        return BusinessException.of("NOT_FOUND", message);
    }

}
