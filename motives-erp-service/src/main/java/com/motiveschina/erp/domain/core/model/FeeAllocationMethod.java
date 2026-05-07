package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 运输成本分摊方式
 */
public enum FeeAllocationMethod implements DomainEnum {
    /**
     * 按数量
     */
    QUANTITY,
    /**
     * 按毛重
     */
    GROSS_WEIGHT,
    /**
     * 按净重
     */
    NET_WEIGHT,
    /**
     * 按体积
     */
    VOLUME,
    /**
     * 按价值
     */
    VALUE
}