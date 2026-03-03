package com.motiveschina.erp.domain.shared.model;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum CompleteStatus implements DomainEnum {
    PENDING,
    ONGOING,
    COMPLETED;

    public Boolean isPending() {
        return this == PENDING;
    }

    public Boolean isOngoing() {
        return this == ONGOING;
    }

    public Boolean isCompleted() {
        return this == COMPLETED;
    }

}
