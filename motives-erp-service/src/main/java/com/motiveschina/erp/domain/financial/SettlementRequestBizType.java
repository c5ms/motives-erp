package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SettlementRequestBizType implements DomainEnum {
    /**
     * 面料结算
     */
    FABRIC_SETTLEMENT,
    /**
     * 辅料结算
     */
    ACCESSORY_SETTLEMENT,
    /**
     * 加工结算
     */
    PRODUCTION_SETTLEMENT,
    /**
     * 船务结算
     */
    DELIVERY_SETTLEMENT;

}
