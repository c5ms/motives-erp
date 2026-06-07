package com.motiveschina.erp.domain.shipment.bulk;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkShipmentStatus implements DomainEnum {
    DRAFT,      // 草稿中（数据填写未完成）
    EFFECTIVE,  // 已确认（用户确认数据可执行）
}
