package com.motiveschina.erp.domain.financial.invoice;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvoiceMatchRequestItemRepository extends DomainRepository<InvoiceMatchRequestItem, Long> {

    @Query("""
        select i from InvoiceMatchRequestItem i
        join fetch i.request r
        where i.materialPurchaseSettlementId = :settlementId
        """)
    List<InvoiceMatchRequestItem> findAllByMaterialPurchaseSettlementId(@Param("settlementId") Long settlementId);
}

