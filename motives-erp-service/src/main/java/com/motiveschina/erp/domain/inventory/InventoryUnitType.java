package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InventoryUnitType implements DomainEnum {

    MATERIAL,

    GARMENT,

    SAMPLE_GARMENT
}
