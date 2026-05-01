package com.motiveschina.erp.domain.financial.invoice;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InvoiceRepository extends DomainRepository<Invoice, Long> {

    Optional<Invoice> findByInvoiceNo(String invoiceNo);
}
