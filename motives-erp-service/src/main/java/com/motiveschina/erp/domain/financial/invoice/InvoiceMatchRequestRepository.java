package com.motiveschina.erp.domain.financial.invoice;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InvoiceMatchRequestRepository extends DomainRepository<InvoiceMatchRequest, Long> {

}
