package com.motiveschina.erp.domain.plan;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialRequirementStatus implements DomainEnum {
    /** 待采购 */
    PENDING,
    /** 已撤销 */
    CANCELED,
    /** 采购中 */
    PURCHASING,
    /** 已采购 */
    COMPLETED,
    /** 不采购 */
    EXEMPT;
}
