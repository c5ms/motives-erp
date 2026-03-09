package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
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

        // 检查是否已存在排产，不存在则创建空白排产计划
        var existingSchedules = productionScheduleRepository.findByBulkOrderId(order.getId());
        if (existingSchedules.isEmpty()) {
            var schedule = ProductionSchedule.create(order);
            productionScheduleRepository.save(schedule);
        }

        var allSchedules = productionScheduleRepository.findByBulkOrderId(order.getId());
        order.updateScheduleProgress(allSchedules);

        var allReports = productionReportRepository.findByBulkOrderId(order.getId());
        order.updateProductionProgress(allReports);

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
        var order = report.getBulkOrder();
        var allReports = productionReportRepository.findByBulkOrderId(order.getId());
        order.updateProductionProgress(allReports);

        var schedule = report.getSchedule();
        if (schedule != null) {
            schedule.updateProducedQuantity(allReports);
            productionScheduleRepository.save(schedule);
        }

        bulkOrderRepository.save(order);
    }

    /**
     * 撤销生产日报
     *
     * @param report 生产日报
     */
    public void deleteReport(ProductionReport report) {
        var order = report.getBulkOrder();
        productionReportRepository.delete(report);
        var allReports = productionReportRepository.findByBulkOrderId(order.getId());
        order.updateProductionProgress(allReports);

        var schedule = report.getSchedule();
        if (schedule != null) {
            schedule.updateProducedQuantity(allReports);
            productionScheduleRepository.save(schedule);
        }

        bulkOrderRepository.save(order);
    }

    public void delivery(DeliveryBooking booking) {
        for (BulkShipment bulkShipment : bulkShipmentRepository.findByDeliveryBookingId(booking.getId())) {
            var schedule = productionScheduleRepository.require(bulkShipment.getProductionScheduleId());

            var totalDelivered = bulkShipmentRepository.sumQuantityByProductionScheduleIdAndStatus(schedule.getId(), BulkShipmentStatus.SHIPPED);
            schedule.setDeliveredQty(totalDelivered);

            // 判断走货状态：有走货数量就是走货中，有最后一次走货就是走货完成
            var hasAnyShipment = totalDelivered != null && totalDelivered > 0;
            var hasFinalShipment = bulkShipmentRepository.existsByProductionScheduleIdAndStatus(schedule.getId(), BulkShipmentStatus.SHIPPED);

            schedule.setDeliveryStatus(CompleteStatus.PENDING);
            if (hasAnyShipment) {
                schedule.setDeliveryStatus(CompleteStatus.ONGOING);
            }
            if (hasFinalShipment) {
                schedule.setDeliveryStatus(CompleteStatus.COMPLETED);
            }

            productionScheduleRepository.save(schedule);
        }
    }

    public void generateContractFileIfPossible(ProductionContract contract) throws Exception {
        if (contract.isCompleted()) {
            var sysFile = productionContractGenerator.generateContract(contract);
            contract.setContractFile(sysFile);
        }
    }
}
