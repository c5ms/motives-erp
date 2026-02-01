package com.motiveschina.erp.domain.production.request;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductionRequestRepository extends DomainRepository<ProductionRequest, Long> {

    Optional<ProductionRequest> findByBulkOrderId(@Param("bulkOrderId") Long bulkOrderId);

}
