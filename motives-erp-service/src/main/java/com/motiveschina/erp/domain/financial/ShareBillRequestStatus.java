package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 共享账单状态
 */
public enum ShareBillRequestStatus implements DomainEnum {
    /**
     * 草稿中
     */
    DRAFT,
    /**
     * 已提交
     */
    SUBMITTED
}
