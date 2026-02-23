package com.motiveschina.erp.domain.delivery.core;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 费用分摊方式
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
