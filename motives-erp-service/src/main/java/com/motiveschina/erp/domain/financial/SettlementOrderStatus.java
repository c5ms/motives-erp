package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SettlementOrderStatus implements DomainEnum {
    /** 草稿 */
    DRAFT,
    /** 已生效 */
    EFFECTIVE;
}
