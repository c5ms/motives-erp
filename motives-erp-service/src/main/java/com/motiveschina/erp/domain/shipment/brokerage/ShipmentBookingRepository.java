package com.motiveschina.erp.domain.shipment.commission;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 出运订舱单仓储
 * 定位：数据访问层
 */
@Repository
public interface ShipmentBookingRepository extends DomainRepository<ShipmentBooking, Long> {

    Optional<ShipmentBooking> findByNo(OrderNo no);

    List<ShipmentBooking> findByStatus(ShipmentBookingStatus status);

    @EntityGraph(attributePaths = {"company", "consigneeCustomer", "consigneeFactory"})
    Optional<ShipmentBooking> findById(Long id);
}
