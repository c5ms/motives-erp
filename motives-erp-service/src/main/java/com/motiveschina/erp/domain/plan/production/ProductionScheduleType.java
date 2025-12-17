package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 排产类型
 * <p>
 * 标识排产的方式，用于区分不同业务场景下的排产。
 */
public enum ProductionScheduleType implements DomainEnum {
    /**
     * 加工单
     * <p>
     * 通过加工单进行排产。
     */
    PRODUCTION_ORDER,
    /**
     * 成衣采购
     * <p>
     * 通过成衣采购单进行排产。
     */
    GARMENT_PURCHASE;
}
