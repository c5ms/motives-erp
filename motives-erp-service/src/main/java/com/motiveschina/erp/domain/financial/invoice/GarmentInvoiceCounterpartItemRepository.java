package com.motiveschina.erp.domain.financial.invoice;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;

public interface GarmentInvoiceCounterpartItemRepository extends DomainRepository<GarmentInvoiceCounterpartItem, Long> {

    List<GarmentInvoiceCounterpartItem> findByCounterpartId(Long counterpartId);
}
