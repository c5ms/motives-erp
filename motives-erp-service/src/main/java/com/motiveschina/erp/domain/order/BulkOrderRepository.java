package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulkOrderRepository extends DomainRepository<BulkOrder, Long> {

    @Query("SELECT s FROM BulkOrder s WHERE s.bulkPlanId IS NULL AND s.customer.id = :customerId AND s.status IN :statuses AND (:styleNo IS NULL OR s.styleNo = :styleNo)")
    List<BulkOrder> findOrdersForCustomer(@Param("customerId") Long customerId, @Param("styleNo") String styleNo, @Param("statuses") List<BulkOrderStatus> statuses);

    @Query("SELECT s FROM BulkOrder s WHERE s.no = :no")
    java.util.Optional<BulkOrder> findByNo(@Param("no") No no);

}

