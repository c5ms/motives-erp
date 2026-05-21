package com.motiveschina.erp.domain.shipment.singwindow;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SasNptsEmlHeadRepository extends DomainRepository<SasNptsEmlHead, Long> {
    SasNptsEmlHead findByEmlNo(String emlNo);
}
