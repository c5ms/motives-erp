package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionContractRepository extends DomainRepository<ProductionContract, Long> {

    List<ProductionContract> findByStatus(ProductionContractStatus status);

    @Query("SELECT c FROM ProductionContract c WHERE c.status = :status")
    List<ProductionContract> findEffectiveContractsForAdvancePayment(@Param("status") ProductionContractStatus status);
}
