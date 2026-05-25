package com.motiveschina.erp.domain.sample.outbound;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SampleGarmentOutboundOrderRepository extends DomainRepository<SampleGarmentOutboundOrder, Long> {
}