package com.motiveschina.erp.domain.purchasev2;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseContractSummaryRepository extends DomainRepository<PurchaseContractSummary, Long> {

    @Query("SELECT s FROM PurchaseContractSummary s WHERE s.purchaseContract.id = :contractId")
    List<PurchaseContractSummary> findByContractId(@Param("contractId") Long contractId);

    @Modifying
    @Query("DELETE FROM PurchaseContractSummary s WHERE s.purchaseContract.id = :contractId")
    void deleteByContractId(@Param("contractId") Long contractId);

}

