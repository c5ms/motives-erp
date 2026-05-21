package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LogisticsFeeRepository extends DomainRepository<LogisticsFee, Long> {

    List<LogisticsFee> findByLogisticsAcceptanceId(Long acceptanceId);

    List<LogisticsFee> findByLogisticsAcceptanceIdIn(List<Long> acceptanceIds);
}
