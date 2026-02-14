package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface BulkShipmentRepository extends DomainRepository<BulkShipment, Long> {

    List<BulkShipment> findByDeliveryRequestId(Long deliveryRequestId);

    List<BulkShipment> findByDeliveryBookingId(Long deliveryBookingId);

    List<BulkShipment> findByCustomerAndStatus(Customer customer, BulkShipmentStatus bulkShipmentStatus);

    List<BulkShipment> findByStatus(BulkShipmentStatus status);

    @Modifying
    @Query("update BulkShipment b set b.status = ?2 where b.deliveryBookingId = ?1")
    void updateStatusByDeliveryBookingId(Long deliveryBookingId,BulkShipmentStatus status);

    @Query("select coalesce(sum(b.quantity), 0) from BulkShipment b where b.productionScheduleId = :scheduleId and b.status = :status")
    Integer sumQuantityByProductionScheduleIdAndStatus(@Param("scheduleId") Long scheduleId, @Param("status") BulkShipmentStatus status);

    @Query("select count(b) > 0 from BulkShipment b where b.productionScheduleId = ?1 and b.status = ?2 and b.isFinal = true")
    boolean existsByProductionScheduleIdAndStatus(Long productionScheduleId, BulkShipmentStatus status);

}
