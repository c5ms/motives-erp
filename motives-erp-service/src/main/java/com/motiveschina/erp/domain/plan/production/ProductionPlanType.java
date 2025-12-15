package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 生产计划类型
 * <p>
 * 标识生产计划的业务来源，用于区分不同业务场景下的生产计划。
 */
public enum ProductionPlanType implements DomainEnum {
    /**
     * 大货生产
     * <p>
     * 为销售订单生产成衣而产生的生产计划。
     */
    SALES_ORDER,
    /**
     * 其他生产
     * <p>
     * 其他业务场景产生的生产计划。
     */
    OTHERS,
}
