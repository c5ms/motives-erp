package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialPackingRepository extends DomainRepository<MaterialPacking, Long> {

    List<MaterialPacking> findByMaterialExportOrderId(Long materialExportOrderId);

    List<MaterialPacking> findByShipmentBookingId(Long bookingId);
}
