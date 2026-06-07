package com.motiveschina.erp.domain.shipment.singlewindow;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 核注清单料件、成品标识（与前端展示一致：BULK=成品，MATERIAL=料件）
 */
public enum SasInvtHeadListType implements DomainEnum {
    /**
     * 成品
     */
    BULK,
    /**
     * 料件
     */
    MATERIAL
}
