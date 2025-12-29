package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InventoryStatus implements DomainEnum {
    NORMAL,
    PENDING,
    PARTIAL_PENDING,
    IN_PRODUCTION;

}
