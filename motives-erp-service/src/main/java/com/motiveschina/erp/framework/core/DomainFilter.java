package com.motiveschina.erp.framework.core;

import org.springframework.data.jpa.domain.Specification;

public interface DomainFilter<D> {
    Specification<D> toSpec();
}
