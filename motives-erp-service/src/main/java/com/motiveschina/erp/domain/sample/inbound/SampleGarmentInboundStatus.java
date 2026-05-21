package com.motiveschina.erp.domain.sample.inbound;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SampleGarmentInboundStatus implements DomainEnum {
    DRAFT,
    SUBMITTED,
    APPROVED,
    REJECTED,
    EXECUTED,
    CLOSED
}