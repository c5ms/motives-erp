package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaterialPriceRepository extends DomainRepository<MaterialPrice, Long> {

    @Modifying
    @Query("UPDATE MaterialPrice p SET p.status = :status WHERE p.material.id = :materialId")
    void updateStatusByMaterialId(@Param("materialId") Long materialId, @Param("status") MaterialPriceStatus status);
}

