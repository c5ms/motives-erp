package com.motiveschina.erp.domain.plan;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialRequestType implements DomainEnum {
    /**
     * 为销售订单
     */
    FOR_SALES_ORDER,
    /**
     * 为备料d单
     */
    FOR_MATERIAL_PREPARE_ORDER,
    /**
     * 为物料销售单
     */
    FOR_MATERIAL_SALES_ORDER,
    /**
     * 不然还能为了啥？
     */
    OTHERS,
}
