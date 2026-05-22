package com.motiveschina.erp.domain.shipment.order;

import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.ShipmentProgress;
import com.motiveschina.erp.domain.core.model.CustomsProgress;
import com.motiveschina.erp.domain.core.model.CustomsType;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExportOrderRepository extends DomainRepository<ExportOrder, Long> {

    List<ExportOrder> findByLogisticsAcceptanceId(Long logisticsAcceptanceId);

    List<ExportOrder> findByCustomsAcceptanceId(Long customsAcceptanceId);

    @Query("SELECT r FROM ExportOrder r WHERE r.customer.id = :customerId AND r.logisticsAcceptanceId IS NULL AND r.shipmentProgress = :shipmentProgress AND r.status IN :statuses AND r.goodType = :goodType ORDER BY r.id ASC")
    List<ExportOrder> findAvailableRequestsForBooking(@Param("customerId") Long customerId, @Param("statuses") List<ExportOrderStatus> statuses, @Param("goodType") GoodType goodType, @Param("shipmentProgress") ShipmentProgress shipmentProgress);

    @Query("SELECT r FROM ExportOrder r WHERE r.customer.id = :customerId AND r.customsAcceptanceId IS NULL AND r.customsProgress = :customsProgress AND r.status IN :statuses AND r.goodType = :goodType AND r.customsType = :customsType ORDER BY r.id ASC")
    List<ExportOrder> findAvailableRequestsForCustomsAcceptance(@Param("customerId") Long customerId, @Param("statuses") List<ExportOrderStatus> statuses, @Param("goodType") GoodType goodType, @Param("customsType") CustomsType customsType, @Param("customsProgress") CustomsProgress customsProgress);
}
