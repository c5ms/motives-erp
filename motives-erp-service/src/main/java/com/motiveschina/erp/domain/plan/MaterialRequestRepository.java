package com.motiveschina.erp.domain.plan;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MaterialRequestRepository extends DomainRepository<MaterialRequest, Long> {

    Optional<MaterialRequest> findBySalesOrderMaterialId(@Param("salesOrderMaterialId") Long salesOrderMaterialId);

}
