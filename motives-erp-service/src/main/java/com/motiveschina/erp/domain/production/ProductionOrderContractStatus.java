package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum ProductionOrderContractStatus implements DomainEnum {
    /** 草稿 */
    DRAFT,
    /** 已提交 */
    SUBMITTED;
}
