package com.motiveschina.erp.domain.common.partnerv2;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FactoryV2Repository extends DomainRepository<FactoryV2, Long> {
    @Query("SELECT f FROM FactoryV2 f WHERE f.name = :name AND (:id IS NULL OR f.id != :id)")
    Optional<FactoryV2> findByIdNotEqualAndName(@Param("id") Long id, @Param("name") String name);

    @Query("SELECT f FROM FactoryV2 f WHERE f.shortName = :shortName AND (:id IS NULL OR f.id != :id)")
    Optional<FactoryV2> findByIdNotEqualAndShortName(@Param("id") Long id, @Param("shortName") String shortName);
}
