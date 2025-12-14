package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialPlanStatus implements DomainEnum {
    /**
     * 待完成
     */
    PENDING,
    /**
     * 已完成
     */
    COMPLETED;
}

