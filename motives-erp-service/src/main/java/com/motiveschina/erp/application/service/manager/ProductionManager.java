package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionContract;
import com.motiveschina.erp.domain.production.schedule.ProductionContractGenerator;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 生产需求管理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductionManager {

    private final BulkOrderRepository bulkOrderRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final ProductionReportRepository productionReportRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionContractGenerator productionContractGenerator;

    /**
     * 为大货订单生产生产计划
     *
     * @param order 大货订单
     */
    public void request(BulkOrder order) {
        if (!order.isEffective()) {
            return;
        }

        var schedule = productionScheduleRepository.findByBulkOrderId(order.getId()).orElse(ProductionSchedule.create(order));
        schedule.tidy();
        productionScheduleRepository.save(schedule);

        order.setProductionScheduleId(schedule.getId());
        order.setProductionStatus(CompleteStatus.PENDING);
        bulkOrderRepository.save(order);
    }

    /**
     * 做生产日报
     *
     * @param report 生产日报
     */
    public void report(ProductionReport report) {
        productionReportRepository.save(report);

        var schedule = report.getSchedule();
        var allReports = productionReportRepository.findByScheduleId(schedule.getId());
        schedule.updateProducedQuantity(allReports);
        productionScheduleRepository.save(schedule);
    }

    /**
     * 撤销生产日报
     *
     * @param report 生产日报
     */
    public void deleteReport(ProductionReport report) {
        productionReportRepository.delete(report);

        var schedule = report.getSchedule();
        var allReports = productionReportRepository.findByScheduleId(schedule.getId());
        schedule.updateProducedQuantity(allReports);
        productionScheduleRepository.save(schedule);
    }

    public void delivery(DeliveryBooking booking) {
        for (BulkShipment bulkShipment : bulkShipmentRepository.findByDeliveryBookingId(booking.getId())) {
            var scheduleRef = bulkShipment.getProductionSchedule();
            if (scheduleRef == null) continue;
            var schedule = productionScheduleRepository.require(scheduleRef.getId());

            var totalDelivered = bulkShipmentRepository.sumQuantityByProductionScheduleIdAndStatus(schedule.getId(), BulkShipmentStatus.SHIPPED);
            schedule.setDeliveredQty(totalDelivered);

            // 判断走货状态：有走货数量就是走货中，有最后一次走货就是走货完成
            var hasAnyShipment = totalDelivered != null && totalDelivered > 0;
            var hasFinalShipment = bulkShipmentRepository.existsByProductionScheduleIdAndStatus(schedule.getId(), BulkShipmentStatus.SHIPPED);

            schedule.setDeliveryStatus(CompleteStatus.PENDING);
            if (hasAnyShipment) {
                schedule.setDeliveryStatus(CompleteStatus.ONGOING);
            }

            // 订单状态更新
            var bulkOrder = schedule.getBulkOrder();
            bulkOrder.setStatus(BulkOrderStatus.EFFECTIVE);
            if (hasFinalShipment) {
                schedule.setDeliveryStatus(CompleteStatus.COMPLETED);
                bulkOrder.setStatus(BulkOrderStatus.DELIVERED);
                bulkOrderRepository.save(bulkOrder);
            }

            productionScheduleRepository.save(schedule);
        }
    }

    public void generateContractFileIfPossible(ProductionContract contract) throws Exception {
        if (contract.getClause() != null || (contract.getClauseContent() != null && !contract.getClauseContent().isBlank())) {
            var sysFile = productionContractGenerator.generateContract(contract);
            contract.setContractFile(sysFile);
        }
    }
}
