package com.motiveschina.erp.framework.core;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface DomainRepository<D, ID> extends JpaRepository<D, ID>, JpaSpecificationExecutor<D> {

    // todo 使用 com.motiveschina.erp.framework.core.DomainRepository.require(ID, java.lang.String)
    default D require(ID id) throws NotFoundException {
        return findById(id).orElseThrow(NotFoundException::empty);
    }

    default D require(ID id, String message) {
        return findById(id).orElseThrow(() -> NotFoundException.of(message));
    }
}
