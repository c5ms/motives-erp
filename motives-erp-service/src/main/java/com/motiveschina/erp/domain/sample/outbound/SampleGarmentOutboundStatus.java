package com.motiveschina.erp.domain.sample.outbound;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SampleGarmentOutboundStatus implements DomainEnum {
    DRAFT,
    SUBMITTED,
    APPROVED,
    REJECTED,
    EXECUTED,
    RECEIVED,
    CLOSED
}