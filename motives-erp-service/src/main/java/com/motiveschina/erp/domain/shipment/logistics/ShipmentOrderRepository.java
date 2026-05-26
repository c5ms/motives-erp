package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShipmentOrderRepository extends DomainRepository<ShipmentOrder, Long> {

    Optional<ShipmentOrder> findByNo(OrderNo no);

    List<ShipmentOrder> findByCustomerId(Long customerId);

    @EntityGraph(attributePaths = {"customer"})
    Optional<ShipmentOrder> findById(Long id);

    List<ShipmentOrder> findByBookingId(Long bookingId);

    List<ShipmentOrder> findByBookingIdIn(List<Long> bookingIds);
}
