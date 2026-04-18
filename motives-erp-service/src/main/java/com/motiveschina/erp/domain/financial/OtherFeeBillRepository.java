package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

/**
 * 其他费用单据数据访问接口
 */
@Repository
public interface OtherFeeBillRepository extends DomainRepository<OtherFeeBill, Long> {
}

