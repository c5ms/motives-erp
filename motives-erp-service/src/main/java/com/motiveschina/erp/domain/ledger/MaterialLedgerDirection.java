package com.motiveschina.erp.domain.ledger;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MaterialLedgerDirection implements DomainEnum {
    IN,
    OUT
}