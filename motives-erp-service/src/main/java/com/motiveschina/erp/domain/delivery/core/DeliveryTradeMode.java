package com.motiveschina.erp.domain.delivery.core;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 报关模式
 */
public enum DeliveryTradeMode implements DomainEnum {
    IMPORT,
    EXPORT,
    NO_DECLARATION
}
