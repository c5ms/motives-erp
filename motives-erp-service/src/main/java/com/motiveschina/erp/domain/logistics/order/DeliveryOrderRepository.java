package com.motiveschina.erp.domain.logistics.order;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DeliveryOrderRepository extends DomainRepository<DeliveryOrder, Long> {

}
