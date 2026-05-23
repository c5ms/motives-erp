package com.motiveschina.erp.domain.shipment.exp;

import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.ExportProgress;
import com.motiveschina.erp.domain.core.model.CustomsType;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExportOrderRepository extends DomainRepository<ExportOrder, Long> {

    List<ExportOrder> findByCustomsAcceptanceId(Long customsAcceptanceId);

    @Query("SELECT r FROM ExportOrder r WHERE r.customer.id = :customerId AND r.customsAcceptanceId IS NULL AND r.exportProgress = :exportProgress AND r.status IN :statuses AND r.goodType = :goodType AND r.customsType = :customsType ORDER BY r.id ASC")
    List<ExportOrder> findAvailableRequestsForCustomsAcceptance(@Param("customerId") Long customerId, @Param("statuses") List<ExportOrderStatus> statuses, @Param("goodType") GoodType goodType, @Param("customsType") CustomsType customsType, @Param("exportProgress") ExportProgress exportProgress);

    List<ExportOrder> findByShipmentOrderId(Long shipmentOrderId);
}
