package com.motiveschina.erp.domain.financial.material;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MaterialInboundBizType implements DomainEnum {
    SETTLEMENT,
    BULK_SHIPMENT,
    MATERIAL_SHIPMENT,
    INTERNAL_TRANSFER
}
