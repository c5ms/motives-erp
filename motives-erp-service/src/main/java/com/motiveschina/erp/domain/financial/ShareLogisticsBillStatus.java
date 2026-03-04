package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 共享账单明细状态
 */
public enum ShareLogisticsBillStatus implements DomainEnum {
    /**
     * 未确认
     */
    UNCONFIRMED,
    /**
     * 已确认
     */
    CONFIRMED
}

