package com.motiveschina.erp.domain.plan.delivery;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 出货计划类型
 * <p>
 * 标识出货计划的业务来源，用于区分不同业务场景下的出货计划。
 */
public enum DeliveryPlanType implements DomainEnum {
    /**
     * 销售订单
     * <p>
     * 为销售订单而产生的出货计划。
     */
    SALES_ORDER,
    /**
     * 其他出货
     * <p>
     * 其他业务场景产生的出货计划。
     */
    OTHERS,
}
