package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PurchaseTaskRepository extends DomainRepository<PurchaseTask, Long> {

    Optional<PurchaseTask> findBySalesOrderMaterialId(@Param("salesOrderMaterialId") Long salesOrderMaterialId);

}
