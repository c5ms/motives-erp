package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuotationRepository extends DomainRepository<Quotation, Long> {
    @Query("SELECT q FROM Quotation q WHERE q.customer.id = :customerId AND q.styleNo = :styleNo")
    List<Quotation> findByCustomerIdAndStyleNo(@Param("customerId") Long customerId, @Param("styleNo") String styleNo, Sort sort);
}

