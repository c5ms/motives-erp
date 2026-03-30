package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionContractFeeRepository extends DomainRepository<ProductionContractFee, Long> {

    List<ProductionContractFee> findByScheduleContractId(Long contractId);
}