package com.motiveschina.erp.domain.shipment.commission;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 运输委托单仓储
 * 定位：数据访问层
 */
@Repository
public interface TransportOrderRepository extends DomainRepository<TransportOrder, Long> {

    Optional<TransportOrder> findByNo(OrderNo no);

    List<TransportOrder> findByStatus(TransportOrderStatus status);

    @EntityGraph(attributePaths = {"company", "customer", "approvedBy"})
    Optional<TransportOrder> findById(Long id);
}
