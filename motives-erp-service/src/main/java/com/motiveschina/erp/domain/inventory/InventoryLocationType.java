package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InventoryLocationType implements DomainEnum {
    WAREHOUSE,
    FACTORY,
    SUPPLIER,
    DEPARTMENT;

}
