package com.motiveschina.erp.domain.customs.export;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CusExpRequestRepository extends DomainRepository<CusExpRequest, Long> {

    List<CusExpRequest> findByCusExpDecId(Long cusExpDecId);

    List<CusExpRequest> findByCusExpDecIdIsNullAndStatus(CusExpRequestStatus status, Sort sort);
}
