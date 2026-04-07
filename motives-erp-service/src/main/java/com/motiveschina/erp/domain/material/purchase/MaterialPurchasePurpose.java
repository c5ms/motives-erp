package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 采购目的 - 为了什么目标而采购
 */
public enum MaterialPurchasePurpose implements DomainEnum {

    /** 大货采购 - 为了大货生产而采购 */
    BULK,

    /** 备料采购 - 为了储备而采购 */
    PREPARE
}
