package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalesOrderRepository extends DomainRepository<SalesOrder, Long> {

    // todo is this a good idea to query theme?
    @Query("SELECT s FROM SalesOrder s WHERE s.executionId IS NULL AND s.customer.id = :customerId AND s.status IN :statuses")
    List<SalesOrder> findOrdersForCustomer(@Param("customerId") Long customerId, @Param("statuses") List<SalesOrderStatus> statuses);
}

