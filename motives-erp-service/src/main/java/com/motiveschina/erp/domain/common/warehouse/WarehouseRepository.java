package com.motiveschina.erp.domain.common.warehouse;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WarehouseRepository extends DomainRepository<Warehouse, Long> {
    @Query("SELECT w FROM Warehouse w WHERE w.name = :name AND (:id IS NULL OR w.id != :id)")
    Optional<Warehouse> findByIdNotEqualAndName(@Param("id") Long id, @Param("name") String name);

    @Query("SELECT w FROM Warehouse w WHERE w.shortName = :shortName AND (:id IS NULL OR w.id != :id)")
    Optional<Warehouse> findByIdNotEqualAndShortName(@Param("id") Long id, @Param("shortName") String shortName);
}
