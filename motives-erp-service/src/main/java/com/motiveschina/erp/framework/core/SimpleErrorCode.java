package com.motiveschina.erp.framework.core;

import lombok.Data;

@Data
public class SimpleErrorCode implements ErrorCode {

    public final String error;
    public final String message;

    private SimpleErrorCode(String error, String message) {
        this.error = error;
        this.message = message;
    }

    public static SimpleErrorCode of(String error, String message) {
        return new SimpleErrorCode(error, message);
    }

    public SimpleErrorCode message(String message) {
        return new SimpleErrorCode(error, message);
    }

}
