package com.motiveschina.erp.domain.financial.invoice;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface InvoiceReceiptUsageDetailRepository extends DomainRepository<InvoiceReceiptUsageDetail, Long> {

    void deleteAllByInvoiceIdIn(Collection<Long> invoiceIds);

    List<InvoiceReceiptUsageDetail> findAllByInvoiceId(Long invoiceId);
}

