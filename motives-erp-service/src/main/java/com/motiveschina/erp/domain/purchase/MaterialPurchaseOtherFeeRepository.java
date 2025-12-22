package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialPurchaseOtherFeeRepository extends DomainRepository<MaterialPurchaseOtherFee, Long> {

    @Query("SELECT f FROM MaterialPurchaseOtherFee f WHERE f.materialPurchaseOrder.id = :orderId")
    List<MaterialPurchaseOtherFee> findByOrderId(@Param("orderId") Long orderId);

}

