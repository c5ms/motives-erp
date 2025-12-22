package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialPurchaseContractSummaryRepository extends DomainRepository<MaterialPurchaseContractSummary, Long> {

    @Query("SELECT s FROM MaterialPurchaseContractSummary s WHERE s.materialPurchaseContract.id = :contractId")
    List<MaterialPurchaseContractSummary> findByContractId(@Param("contractId") Long contractId);

    @Modifying
    @Query("DELETE FROM MaterialPurchaseContractSummary s WHERE s.materialPurchaseContract.id = :contractId")
    void deleteByContractId(@Param("contractId") Long contractId);

}

