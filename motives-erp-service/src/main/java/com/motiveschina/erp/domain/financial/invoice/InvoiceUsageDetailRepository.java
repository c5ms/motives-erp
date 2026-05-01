package com.motiveschina.erp.domain.financial.invoice;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface InvoiceUsageDetailRepository extends DomainRepository<InvoiceUsageDetail, Long> {

    List<InvoiceUsageDetail> findAllByInvoiceIdIn(Collection<Long> invoiceIds);

    @Query("""
        select d from InvoiceUsageDetail d
        join fetch d.matchItem m
        where m.materialPurchaseReceiptItemId in :receiptItemIds
        """)
    List<InvoiceUsageDetail> findAllByReceiptItemIds(@Param("receiptItemIds") Collection<Long> receiptItemIds);
}

