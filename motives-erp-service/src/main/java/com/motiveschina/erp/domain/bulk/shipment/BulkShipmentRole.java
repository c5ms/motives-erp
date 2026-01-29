package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkShipmentRole implements DomainEnum {
    /**
     * 我司
     */
    OUR_SELF,
    /**
     * 供应商
     */
    SUPPLIER,
    /**
     * 加工厂
     */
    FACTORY,
    /**
     *  客户
     */
    CUSTOMER,
    /**
     * 银行
     */
    BANK;
}
