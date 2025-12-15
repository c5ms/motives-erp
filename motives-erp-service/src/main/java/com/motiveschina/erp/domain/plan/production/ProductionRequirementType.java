package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 生产需求类型
 */
public enum ProductionRequirementType implements DomainEnum {
    /**
     * 大货成衣
     */
    BULK_PRODUCT,
    /**
     * 大货样品
     */
    BULK_SAMPLE,
    /**
     * 开发样品
     */
    DEVELOP_SAMPLE;
}
