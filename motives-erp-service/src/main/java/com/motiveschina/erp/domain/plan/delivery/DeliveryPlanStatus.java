package com.motiveschina.erp.domain.plan.delivery;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 出货计划状态
 */
public enum DeliveryPlanStatus implements DomainEnum {
    /**
     * 待出运
     */
    PENDING,
    /**
     * 已出运
     */
    COMPLETED,
}
