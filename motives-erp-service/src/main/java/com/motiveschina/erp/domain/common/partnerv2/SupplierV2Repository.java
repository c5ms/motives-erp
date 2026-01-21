package com.motiveschina.erp.domain.common.partnerv2;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SupplierV2Repository extends DomainRepository<SupplierV2, Long> {
    @Query("SELECT s FROM SupplierV2 s WHERE s.name = :name AND (:id IS NULL OR s.id != :id)")
    Optional<SupplierV2> findByIdNotEqualAndName(@Param("id") Long id, @Param("name") String name);

    @Query("SELECT s FROM SupplierV2 s WHERE s.shortName = :shortName AND (:id IS NULL OR s.id != :id)")
    Optional<SupplierV2> findByIdNotEqualAndShortName(@Param("id") Long id, @Param("shortName") String shortName);
}
