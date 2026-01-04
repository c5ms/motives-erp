package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.DomainRepository;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends DomainRepository<Customer, Long> {
    @Query("SELECT c FROM Customer c WHERE c.code = :code AND (:id IS NULL OR c.id != :id)")
    Optional<Customer> findByIdNotEqualAndCode(@Param("id") Long id, @Param("code") String code);

    @Query("SELECT f FROM Customer f WHERE f.name = :name AND (:id IS NULL OR f.id != :id)")
    Optional<Customer> findByIdNotEqualAndName(@Param("id") Long id, @Param("name") String name);

    @Query("SELECT f FROM Customer f WHERE f.shortName = :shortName AND (:id IS NULL OR f.id != :id)")
    Optional<Customer> findByIdNotEqualAndShortName(@Param("id") Long id, @Param("shortName") String shortName);
}


