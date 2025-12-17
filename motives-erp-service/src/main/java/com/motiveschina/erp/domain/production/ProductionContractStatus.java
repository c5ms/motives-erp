package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum ProductionContractStatus implements DomainEnum {
    /** 未作 */
    PENDING,
    /** 草稿 */
    DRAFT,
    /** 已提交 */
    SUBMITTED;
}
