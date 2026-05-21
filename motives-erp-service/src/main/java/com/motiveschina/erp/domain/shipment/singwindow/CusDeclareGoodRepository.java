package com.motiveschina.erp.domain.shipment.singwindow;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;

public interface CusDeclareGoodRepository extends DomainRepository<CusDeclareGood, Long> {

    List<CusDeclareGood> findByCusDeclareHead(CusDeclareHead head);
}
