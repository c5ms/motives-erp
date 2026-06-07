package com.motiveschina.erp.domain.shipment.singwindow;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SasInvtHeadRepository extends DomainRepository<SasInvtHead, Long> {

    /**
     * 根据清单编号查找表头
     */
    java.util.Optional<SasInvtHead> findByBondInvtNo(String bondInvtNo);
}
