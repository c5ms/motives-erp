package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierRepository extends DomainRepository<Supplier, Long> {
    @Query("SELECT s FROM Supplier s WHERE s.name = :name AND (:id IS NULL OR s.id != :id)")
    Optional<Supplier> findByIdNotEqualAndName(@Param("id") Long id, @Param("name") String name);

    @Query("SELECT s FROM Supplier s WHERE s.shortName = :shortName AND (:id IS NULL OR s.id != :id)")
    Optional<Supplier> findByIdNotEqualAndShortName(@Param("id") Long id, @Param("shortName") String shortName);

}

