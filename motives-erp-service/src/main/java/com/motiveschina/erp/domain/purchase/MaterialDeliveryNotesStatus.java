package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialDeliveryNotesStatus implements DomainEnum {
    /** 草稿 */
    DRAFT,
    /** 生效 */
    EFFECTIVE,
    /** 作废 */
    CANCELLED;
}
