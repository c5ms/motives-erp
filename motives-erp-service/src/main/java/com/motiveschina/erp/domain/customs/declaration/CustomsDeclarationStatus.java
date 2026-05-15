package com.motiveschina.erp.domain.customs.declaration;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum CustomsDeclarationStatus implements DomainEnum {
    DRAFT,
    EFFECTIVE;

    public Boolean isDraft() {
        return this == DRAFT;
    }

    public Boolean isEffective() {
        return this == EFFECTIVE;
    }
}