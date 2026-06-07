package com.motiveschina.erp.domain.shipment.commission;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExportOrderRepository extends DomainRepository<ExportOrder, Long> {

    List<ExportOrder> findByBulkShipmentOrderId(Long bulkShipmentOrderId);

    List<ExportOrder> findByMaterialExportOrderId(Long materialExportOrderId);
}
