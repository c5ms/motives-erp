package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PurchaseSettlementType implements DomainEnum {
    /** 加工结算 */
    FACTORY_SETTLEMENT,
    /** 面料结算 */
    FABRIC_SETTLEMENT,
    /** 辅料结算 */
    ACCESSORY_SETTLEMENT,
    /** 船务结算 */
    SHIPPING_SETTLEMENT,

}
