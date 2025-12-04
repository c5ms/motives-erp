package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SalesOrderType implements DomainEnum {
    /** 内销 */
    DOMESTIC,
    /** 外贸 */
    FOREIGN;
}
