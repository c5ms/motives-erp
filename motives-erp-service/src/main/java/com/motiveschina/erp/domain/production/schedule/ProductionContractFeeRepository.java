package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionContractFeeRepository extends DomainRepository<ProductionContractFee, Long> {

    @Query("SELECT f FROM ProductionContractFee f WHERE f.productionSchedule.contract.id = :contractId")
    List<ProductionContractFee> findByScheduleContractId(@Param("contractId") Long contractId);
}
