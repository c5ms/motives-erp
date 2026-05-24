package com.motiveschina.erp.domain.shipment.shipment;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShipmentFeeRepository extends DomainRepository<ShipmentFee, Long> {

    List<ShipmentFee> findByShipmentOrderId(Long shipmentOrderId);

    void deleteByShipmentOrderId(Long shipmentOrderId);
}
