package com.motiveschina.erp.domain.logistics.order;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShipmentOrderRepository extends DomainRepository<ShipmentOrder, Long> {

}
