package com.motiveschina.erp.domain.bulk.technic;

import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BulkTechnicRepository extends DomainRepository<BulkTechnic, Long> {

    Optional<BulkTechnic> findByNo(OrderNo no);

}
