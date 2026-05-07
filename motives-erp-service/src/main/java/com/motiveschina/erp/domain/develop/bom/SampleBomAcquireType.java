package com.motiveschina.erp.domain.develop.bom;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 样品BOM物料来源类型
 */
public enum SampleBomAcquireType implements DomainEnum {
    /**
     * 我司采购
     */
    SELF_PURCHASE,
    /**
     * 客户提供
     */
    CUSTOMER_PROVIDED
}