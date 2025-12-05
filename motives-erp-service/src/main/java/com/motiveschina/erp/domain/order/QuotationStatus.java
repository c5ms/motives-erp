package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum QuotationStatus implements DomainEnum {
    /** 草稿 */
    DRAFT,
    /** 已生效 */
    EFFECTIVE,
    /** 已失效 */
    DISABLED;
}
