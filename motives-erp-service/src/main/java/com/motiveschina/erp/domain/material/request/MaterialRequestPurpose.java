package com.motiveschina.erp.domain.material.request;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialRequestPurpose implements DomainEnum {

    //  大货采购
    PURCHASE_FOR_BULK,

    //  客户备料
    PREPARE_FOR_CUSTOMER,

    //  自主备料
    PREPARE_FOR_INTERNAL,

    //  物料销售，未开发
    PURCHASE_FOR_SALE;
}
