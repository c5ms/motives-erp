package com.motiveschina.erp.domain.financial.bill;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 物流账单分组类型（运费/税金）
 */
public enum LogisticsBillRequestEntryType implements DomainEnum {
    /**
     * 运费
     */
    FREIGHT,
    /**
     * 税金
     */
    TAX
}

