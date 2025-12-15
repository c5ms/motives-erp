package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialRequirementStatus implements DomainEnum {
    /**
     * 待完成
     */
    PENDING,
    /**
     * 已撤销
     */
    CANCELED,
    /**
     * 已满足
     */
    COMPLETED,
    /**
     * 不需要
     */
    EXEMPT;

}

