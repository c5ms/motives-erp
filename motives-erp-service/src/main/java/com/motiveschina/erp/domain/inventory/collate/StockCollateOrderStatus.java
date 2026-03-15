package com.motiveschina.erp.domain.inventory.collate;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum StockCollateOrderStatus implements DomainEnum {
    DRAFT,
    ONGOING,
    REVIEW,
    REFUSE,
    COMPLETED;
}
