package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface InvoiceUsageDetailRepository extends DomainRepository<InvoiceUsageDetail, Long> {

    List<InvoiceUsageDetail> findAllByInvoiceIdIn(Collection<Long> invoiceIds);
}

