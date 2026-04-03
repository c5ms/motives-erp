package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleItemRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ShipmentManager {

    private final BulkShipmentRepository bulkShipmentRepository;
    private final ProductionScheduleItemRepository productionScheduleItemRepository;
    private final ProductionScheduleRepository productionScheduleRepository;

    public void recalculateDeliveredQuantity(ProductionSchedule schedule) {
        var shipments = bulkShipmentRepository.findByProductionScheduleIdAndStatus(
            schedule.getId(), BulkShipmentStatus.EFFECTIVE);
        
        for (var scheduleItem : schedule.getItems()) {
            scheduleItem.updateDeliveredQuantity(shipments);
        }
        
        productionScheduleItemRepository.saveAll(schedule.getItems());
        
        schedule.updateDeliveredQuantity();
        productionScheduleRepository.save(schedule);
    }
}