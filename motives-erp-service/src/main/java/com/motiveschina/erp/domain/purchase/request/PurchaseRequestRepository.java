package com.motiveschina.erp.domain.purchase.request;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PurchaseRequestRepository extends DomainRepository<PurchaseRequest, Long> {

    @Query("select m from PurchaseRequest m where m.no = :no")
    Optional<PurchaseRequest> findByNo(@Param("no") OrderNo no);
}
