package com.motiveschina.erp.domain.sample.inbound;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SampleGarmentInboundOrderRepository extends DomainRepository<SampleGarmentInboundOrder, Long> {
}