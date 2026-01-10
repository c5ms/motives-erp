package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface PurchaseContractRepository extends DomainRepository<PurchaseContract, Long> {

    PurchaseContract findByNo(String contractNo);
}

