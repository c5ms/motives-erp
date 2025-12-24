package com.motiveschina.erp.domain.purchasev2;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseDeliveryNotesRepository extends DomainRepository<PurchaseDeliveryNotes, Long> {

    @Query("SELECT n FROM PurchaseDeliveryNotes n WHERE n.purchaseContract.id = :contractId")
    List<PurchaseDeliveryNotes> findByContractId(@Param("contractId") Long contractId);
}

