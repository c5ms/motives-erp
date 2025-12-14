package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 物料计划类型
 * <p>
 * 标识物料需求的业务来源，用于区分不同业务场景下的物料计划。
 */
public enum MaterialPlanType implements DomainEnum {
    /**
     * 大货生产需求
     * <p>
     * 为销售订单生产成衣而产生的物料需求。
     */
    SALES_ORDER,
    /**
     * 备料需求
     * <p>
     * 为提前备料而产生的物料需求。
     */
    MATERIAL_PREPARATION,
    /**
     * 物料销售需求
     * <p>
     * 为物料销售业务而产生的物料需求。
     */
    MATERIAL_SALES,
    /**
     * 其他需求
     * <p>
     * 其他业务场景产生的物料需求。
     */
    OTHERS,
}

