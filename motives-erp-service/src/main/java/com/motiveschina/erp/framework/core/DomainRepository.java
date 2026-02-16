package com.motiveschina.erp.framework.core;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface DomainRepository<D, ID> extends JpaRepository<D, ID>, JpaSpecificationExecutor<D> {

    default D require(ID id) throws NotFoundException {
        return findById(id).orElseThrow(NotFoundException::empty);
    }
}
