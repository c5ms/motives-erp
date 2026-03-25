package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InvoiceRepository extends DomainRepository<Invoice, Long> {

    @Query("select distinct i from Invoice i left join fetch i.items where i.id = :id")
    Optional<Invoice> findWithItemsById(@Param("id") Long id);

    Optional<Invoice> findByInvoiceNo(String invoiceNo);
}
