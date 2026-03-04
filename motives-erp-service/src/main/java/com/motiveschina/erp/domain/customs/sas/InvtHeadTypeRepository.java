package com.motiveschina.erp.domain.customs.sas;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InvtHeadTypeRepository extends DomainRepository<InvtHeadType, Long> {

    /**
     * 根据清单编号查找表头
     */
    java.util.Optional<InvtHeadType> findByBondInvtNo(String bondInvtNo);
}
