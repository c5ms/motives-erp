package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends DomainRepository<Customer, Long> {
    @Query("SELECT c FROM Customer c WHERE c.code = :code AND (:id IS NULL OR c.id != :id)")
    Optional<Customer> findByIdNotEqualAndCode(@Param("id") Long id, @Param("code") String code);
}


