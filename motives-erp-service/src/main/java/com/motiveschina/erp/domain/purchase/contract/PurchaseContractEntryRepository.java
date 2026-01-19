package com.motiveschina.erp.domain.purchase.contract;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseContractEntryRepository extends DomainRepository<PurchaseContractEntry, Long> {

    @Query("SELECT s FROM PurchaseContractEntry s WHERE s.purchaseContract.id = :contractId")
    List<PurchaseContractEntry> findByContractId(@Param("contractId") Long contractId);

    @Modifying
    @Query("DELETE FROM PurchaseContractEntry s WHERE s.purchaseContract.id = :contractId")
    void deleteByContractId(@Param("contractId") Long contractId);

}

