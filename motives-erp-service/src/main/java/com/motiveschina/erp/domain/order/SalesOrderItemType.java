package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SalesOrderItemType implements DomainEnum {
    /** 成品 */
    PRODUCT,
    /** 样品 */
    SAMPLE,
    /** 样衣 */
    DEMO;
}
