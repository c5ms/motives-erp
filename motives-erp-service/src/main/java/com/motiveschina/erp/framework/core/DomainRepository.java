package com.motiveschina.erp.framework.core;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;
import java.util.Optional;

@NoRepositoryBean
public interface DomainRepository<D, ID> extends JpaRepository<D, ID>, JpaSpecificationExecutor<D> {

    default D require(ID id) throws NotFoundException {
        return findById(id).orElseThrow(NotFoundException::empty);
    }

    default D require(DomainFilter<D> filter) throws NotFoundException {
        return findOne(filter.toSpec()).orElseThrow(NotFoundException::empty);
    }

    default Optional<D> queryOne(DomainFilter<D> filter) {
        return findOne(filter.toSpec());
    }

    default List<D> query(DomainFilter<D> filter) {
        return findAll(filter.toSpec());
    }

    default Page<D> query(DomainFilter<D> filter, Pageable pageable) {
        return findAll(filter.toSpec(), pageable);
    }

    default List<D> query(DomainFilter<D> filter, Sort sort) {
        return findAll(filter.toSpec(), sort);
    }
}
