package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SampleGarmentSource implements DomainEnum {
    CUSTOMER_PROVIDED,
    SELF_MADE,
    OUTSOURCED
}
