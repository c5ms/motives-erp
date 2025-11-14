package com.motiveschina.erp.framework.core;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Getter
@Accessors(chain = true)
public class Problem {

    private String error;
    private String message;

    public Problem(String error, String message) {
        this.error = error;
        this.message = message;
    }

    public static Problem of(String error, String message) {
        return new Problem(error, message);
    }

    public static Problem notFound(String message) {
        return new Problem("NOT_FOUND", message);
    }

    public static Problem forbidden(String message) {
        return new Problem("FOR_BIDDEN", message);
    }

    public static Problem badRequest(String message) {
        return new Problem("BAD_REQUEST", message);
    }

    public static Problem serverError(String message) {
        return new Problem("SERVER_ERROR", message);
    }


}
