package com.motiveschina.erp.domain.purchasev2;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOtherFeeRepository extends DomainRepository<PurchaseOtherFee, Long> {

    @Query("SELECT f FROM PurchaseOtherFee f WHERE f.purchaseContract.id = :contractId")
    List<PurchaseOtherFee> findByContractId(@Param("contractId") Long contractId);

}

