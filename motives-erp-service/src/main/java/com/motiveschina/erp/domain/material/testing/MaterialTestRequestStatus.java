package com.motiveschina.erp.domain.material.testing;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialTestRequestStatus implements DomainEnum {
    DRAFT,
    EFFECTIVE,
    ONGOING,
    COMPLETED,
    REVOKED
}