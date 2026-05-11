package com.motiveschina.erp.domain.inventory.sample;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SampleGarmentBorrowRecordType implements DomainEnum {
    RETURN,
    LOST
}