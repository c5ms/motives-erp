package com.motiveschina.erp.domain.bulk.bom;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkPlanMaterialStatus implements DomainEnum {
    /** 待提交 */
    PENDING,
    /** 已提交 */
    SUBMITTED;
}
