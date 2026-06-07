package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BulkShipmentOrderRepository extends DomainRepository<BulkShipmentOrder, Long> {

    Optional<BulkShipmentOrder> findByNo(OrderNo no);

    @EntityGraph(attributePaths = {"company", "overseasBuyerCompany", "customer", "outboundFactory", "booking"})
    Optional<BulkShipmentOrder> findById(Long id);

    @EntityGraph(attributePaths = {"company", "overseasBuyerCompany", "customer", "outboundFactory"})
    List<BulkShipmentOrder> findByBookingId(Long bookingId);

    List<BulkShipmentOrder> findByBookingIdIn(List<Long> bookingIds);
}
