package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulkShipmentRepository extends DomainRepository<BulkShipment, Long> {

    List<BulkShipment> findByDeliveryRequestId(Long deliveryRequestId);

    List<BulkShipment> findByDeliveryBookingId(Long deliveryBookingId);

    List<BulkShipment> findByCusExpDecId(Long cusExpDecId);

    List<BulkShipment> findByDeliveringStatus(BulkShipmentDelivering status);

    // 找可用于报关委托的走货计划（REQUESTED 状态，未关联报关委托）
    @Query("SELECT s FROM BulkShipment s WHERE s.cusExpRequestId IS NULL")
    List<BulkShipment> findAvailableBulkShipmentsForCusExpRequest();

    // 找可用于订舱委托的走货计划（DRAFT 状态，指定客户的）
    @Query("SELECT s FROM BulkShipment s WHERE s.customer.id = :customerId")
    List<BulkShipment> findAvailableBulkShipmentsForDeliveryRequest(@Param("customerId") Long customerId);

    @Modifying
    @Query("update BulkShipment b set b.deliveringStatus = ?2 where b.deliveryBookingId = ?1")
    void updateStatusByDeliveryBookingId(Long deliveryBookingId, BulkShipmentDelivering status);

    @Query("select coalesce(sum(b.quantity), 0) from BulkShipment b where b.productionScheduleId = :scheduleId and b.deliveringStatus = :status")
    Integer sumQuantityByProductionScheduleIdAndStatus(@Param("scheduleId") Long scheduleId, @Param("status") BulkShipmentDelivering status);

    @Query("select count(b) > 0 from BulkShipment b where b.productionScheduleId = ?1 and b.deliveringStatus = ?2 and b.isFinal = true")
    boolean existsByProductionScheduleIdAndStatus(Long productionScheduleId, BulkShipmentDelivering status);

}
