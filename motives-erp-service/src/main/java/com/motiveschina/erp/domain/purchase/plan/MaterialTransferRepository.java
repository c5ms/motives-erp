package com.motiveschina.erp.domain.purchase.plan;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialTransferRepository extends DomainRepository<MaterialTransfer, Long> {

    List<MaterialTransfer> findByPlanId(Long planId);

}
