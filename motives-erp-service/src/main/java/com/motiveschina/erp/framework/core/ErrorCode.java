package com.motiveschina.erp.framework.core;


public interface ErrorCode {

    String getError();

    String getMessage();

    ErrorCode message(String message);

    default BusinessException toException() {
        return BusinessException.of(getError(), getMessage());
    }

}
