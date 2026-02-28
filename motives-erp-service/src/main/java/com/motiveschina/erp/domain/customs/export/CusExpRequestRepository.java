package com.motiveschina.erp.domain.customs.export;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CusExpRequestRepository extends DomainRepository<CusExpRequest, Long> {

    List<CusExpRequest> findByCusExpDecId(Long cusExpDecId);

    // 找可用于报关委托的报关申请（EFFECTIVE 状态，未关联委托的）
    @Query("SELECT r FROM CusExpRequest r WHERE r.cusExpDecId IS NULL AND r.status = 'EFFECTIVE' ORDER BY r.id ASC")
    List<CusExpRequest> findAvailableForCusExpDec();
}
