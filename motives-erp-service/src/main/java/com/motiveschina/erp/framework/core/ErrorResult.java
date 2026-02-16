package com.motiveschina.erp.framework.core;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Getter
@Accessors(chain = true)
public class ErrorResult {

    private String error;
    private String message;

    public ErrorResult(String error, String message) {
        this.error = error;
        this.message = message;
    }

    public static ErrorResult of(String error, String message) {
        return new ErrorResult(error, message);
    }

    public static ErrorResult notFound(String message) {
        return new ErrorResult("NOT_FOUND", message);
    }

    public static ErrorResult forbidden(String message) {
        return new ErrorResult("FORBIDDEN", message);
    }

    public static ErrorResult badRequest(String message) {
        return new ErrorResult("BAD_REQUEST", message);
    }

    public static ErrorResult serverError(String message) {
        return new ErrorResult("SERVER_ERROR", message);
    }


}
