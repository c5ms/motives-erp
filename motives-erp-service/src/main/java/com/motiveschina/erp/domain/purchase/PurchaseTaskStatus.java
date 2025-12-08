package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PurchaseTaskStatus implements DomainEnum {
    /** 草稿 */
    PENDING,
    /** 已提交 */
    COMPLETED;
}
