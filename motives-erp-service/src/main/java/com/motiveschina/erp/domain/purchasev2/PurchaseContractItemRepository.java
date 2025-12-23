package com.motiveschina.erp.domain.purchasev2;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseContractItemRepository extends DomainRepository<PurchaseContractItem, Long> {

    @Query("SELECT i FROM PurchaseContractItem i WHERE i.contract.id = :contractId")
    List<PurchaseContractItem> findByContractId(@Param("contractId") Long contractId);

    @Modifying
    @Query("DELETE FROM PurchaseContractItem i WHERE i.contract.id = :contractId")
    void deleteByContractId(@Param("contractId") Long contractId);

}

