package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalesOrderRepository extends DomainRepository<SalesOrder, Long> {

    @Query("SELECT s FROM SalesOrder s WHERE s.executionId IS NULL AND s.customer.id = :customerId")
    List<SalesOrder> findAvailableOrdersByCustomerId(@Param("customerId") Long customerId);
}

