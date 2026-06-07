package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialPackingRepository extends DomainRepository<MaterialPacking, Long> {

    List<MaterialPacking> findByShipmentOrderId(Long shipmentOrderId);

    List<MaterialPacking> findByMaterialExportOrderId(Long materialExportOrderId);

    List<MaterialPacking> findByShipmentBookingId(Long bookingId);

    List<MaterialPacking> findByShipmentOrderIdIn(List<Long> orderIds);
}
