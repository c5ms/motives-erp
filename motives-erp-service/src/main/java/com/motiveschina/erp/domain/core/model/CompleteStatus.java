package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum CompleteStatus implements DomainEnum {
    /** 待完成 */
    PENDING,
    /** 进行中 */
    ONGOING,
    /** 已完成 */
    COMPLETED,
    /** 不需要 */
    NA;

    public Boolean isPending() {
        return this == PENDING;
    }

    public Boolean isOngoing() {
        return this == ONGOING;
    }

    public Boolean isCompleted() {
        return this == COMPLETED;
    }

    public Boolean isNa() {
        return this == NA;
    }

}
