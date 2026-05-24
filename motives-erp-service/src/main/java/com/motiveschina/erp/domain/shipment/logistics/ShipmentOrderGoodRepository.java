package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShipmentOrderGoodRepository extends DomainRepository<ShipmentOrderGood, Long> {

    List<ShipmentOrderGood> findByShipmentOrderId(Long shipmentOrderId);
}
