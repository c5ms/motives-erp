package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 共享账单费用类型
 */
public enum ShareBillRequestFeeType implements DomainEnum {
    /**
     * 出口快递费
     */
    EXPORT_EXPRESS,
    /**
     * 国内快递费
     */
    DOMESTIC_EXPRESS,
    /**
     * 进口快递费
     */
    IMPORT_EXPRESS
}

