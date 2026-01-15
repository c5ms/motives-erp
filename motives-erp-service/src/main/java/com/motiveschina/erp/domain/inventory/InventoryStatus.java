package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InventoryStatus implements DomainEnum {
    /**
     * 正常
     */
    NORMAL,
    /**
     * 出清
     */
    CLEARANCE;
}
