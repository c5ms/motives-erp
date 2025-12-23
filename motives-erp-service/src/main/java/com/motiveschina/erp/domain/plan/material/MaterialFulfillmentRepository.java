package com.motiveschina.erp.domain.plan.material;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaterialFulfillmentRepository extends JpaRepository<MaterialFulfillment, Long> {
    int countBySalesOrderMaterialId(Long salesOrderMaterialId);

    List<MaterialFulfillment> findAllByPurchaseOrderId(Long purchaseOrderId);
}
