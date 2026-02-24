package com.motiveschina.erp.domain.sys.warehouse;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WarehouseRepository extends DomainRepository<Warehouse, Long> {

    @NotNull
    @EntityGraph(attributePaths = {Warehouse.Fields.factory, Warehouse.Fields.forwarder})
    Page<Warehouse> findAll(@Nullable Specification<Warehouse> spec, @NotNull Pageable pageable);

    @Query("SELECT w FROM Warehouse w WHERE w.name = :name AND (:id IS NULL OR w.id != :id)")
    Optional<Warehouse> findByIdNotEqualAndName(@Param("id") Long id, @Param("name") String name);

    @Query("SELECT w FROM Warehouse w WHERE w.shortName = :shortName AND (:id IS NULL OR w.id != :id)")
    Optional<Warehouse> findByIdNotEqualAndShortName(@Param("id") Long id, @Param("shortName") String shortName);
}
