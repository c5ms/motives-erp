package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SupplierMaterialRepository extends DomainRepository<SupplierMaterial, Long> {
    @Query("SELECT sm FROM SupplierMaterial sm WHERE sm.supplierId = :supplierId AND sm.supplierProductNo = :supplierProductNo AND (:id IS NULL OR sm.id != :id)")
    Optional<SupplierMaterial> findBySupplierIdAndSupplierProductNo(@Param("supplierId") Long supplierId, @Param("supplierProductNo") String supplierProductNo, @Param("id") Long id);
}
