package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialPurchaseContractEntryRepository extends DomainRepository<MaterialPurchaseContractEntry, Long>, JpaRepository<MaterialPurchaseContractEntry, Long> {

    List<MaterialPurchaseContractEntry> findByContractId(Long contractId);
}

