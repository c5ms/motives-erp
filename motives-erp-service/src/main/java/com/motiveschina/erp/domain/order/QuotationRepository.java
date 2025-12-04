package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuotationRepository extends DomainRepository<Quotation, Long> {
}

