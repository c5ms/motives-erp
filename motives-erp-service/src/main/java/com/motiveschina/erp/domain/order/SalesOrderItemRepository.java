package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesOrderItemRepository extends DomainRepository<SalesOrderItem, Long> {
    
}

