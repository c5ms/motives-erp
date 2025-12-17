package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 加工单类型
 * <p>
 * 标识加工单的业务来源，用于区分不同业务场景下的加工单。
 */
public enum ProductionOrderType implements DomainEnum {
    /**
     * 大货订单
     * <p>
     * 为销售订单生产成衣而产生的加工单。
     */
    SALES_ORDER;
}
