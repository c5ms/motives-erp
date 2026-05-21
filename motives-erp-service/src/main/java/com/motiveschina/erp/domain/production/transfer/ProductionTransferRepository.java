package com.motiveschina.erp.domain.production.transfer;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

/**
 * 调厂申请 Repository
 */
@Repository
public interface ProductionTransferRepository extends DomainRepository<ProductionTransfer, Long> {

    @EntityGraph(attributePaths = {
        "fromSchedule",
        "toSchedule",
        "bulkOrder",
        "style",
        "fromFactory",
        "toFactory"
    })
    Page<ProductionTransfer> findAll(Specification<ProductionTransfer> spec, Pageable pageable);
}
