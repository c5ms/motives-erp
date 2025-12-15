package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialDeliveryNotesDeliveryStatus implements DomainEnum {
    /** 未发出 */
    NOT_SENT,
    /** 已发出 */
    SENT,
    /** 已签收 */
    RECEIVED;
}
