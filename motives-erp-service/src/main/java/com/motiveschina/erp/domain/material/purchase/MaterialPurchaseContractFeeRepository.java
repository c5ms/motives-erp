package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialPurchaseContractFeeRepository extends DomainRepository<MaterialPurchaseContractFee, Long> {

    List<MaterialPurchaseContractFee> findByContractId(Long contractId);

    List<MaterialPurchaseContractFee> findByContractIdAndIsSettledFalse(Long contractId);
}