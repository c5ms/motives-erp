package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseShipmentRepository extends DomainRepository<PurchaseShipment, Long> {

    @Query("SELECT n FROM PurchaseShipment n WHERE n.purchaseContract.id = :contractId")
    List<PurchaseShipment> findByContractId(@Param("contractId") Long contractId);
}

