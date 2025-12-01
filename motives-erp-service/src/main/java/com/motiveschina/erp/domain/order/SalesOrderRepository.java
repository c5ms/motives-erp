package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalesOrderRepository extends DomainRepository<SalesOrder, Long> {

    @Query("SELECT s FROM SalesOrder s WHERE s.executionId IS NULL AND s.customer.id = :customerId AND s.status IN :statuses AND (:styleNo IS NULL OR s.styleNo = :styleNo)")
    List<SalesOrder> findOrdersForCustomer(@Param("customerId") Long customerId, @Param("styleNo") String styleNo, @Param("statuses") List<SalesOrderStatus> statuses);

    @Query("SELECT s FROM SalesOrder s WHERE s.executionId = :executionId")
    List<SalesOrder> findByExecutionId(@Param("executionId") Long executionId);
}

