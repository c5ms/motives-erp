package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 共享账单收款方类型
 */
public enum ShareBillRequestPayeeType implements DomainEnum {
    /**
     * 货代公司
     */
    FORWARDER,
    /**
     * 三方公司
     */
    THIRD_COMPANY
}

