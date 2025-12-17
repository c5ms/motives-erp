package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SettlementOrderStatus implements DomainEnum {
    /** 未完成 */
    DRAFT,
    /** 已完成 */
    EFFECTIVE;
}
