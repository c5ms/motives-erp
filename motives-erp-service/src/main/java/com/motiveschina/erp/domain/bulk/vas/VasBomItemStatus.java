package com.motiveschina.erp.domain.bulk.vas;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum VasBomItemStatus implements DomainEnum {
    DRAFT,
    CONFIRMED,
    CANCELED
}