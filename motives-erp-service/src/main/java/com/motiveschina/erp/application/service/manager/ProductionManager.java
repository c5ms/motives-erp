package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.production.contract.ProductionContract;
import com.motiveschina.erp.domain.production.contract.ProductionContractGenerator;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnRepository;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.request.ProductionRequest;
import com.motiveschina.erp.domain.production.request.ProductionRequestRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 生产需求管理器
 * <p>
 * 负责在大货物料清单生效后自动生成对应的排产申请。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductionManager {

    private final ProductionRequestRepository productionRequestRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionReportRepository productionReportRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final ProductionMaterialReturnRepository productionMaterialReturnRepository;

    private final ProductionContractGenerator productionContractGenerator;

    /**
     * 为大货订单生产生产计划
     *
     * @param order 大货订单
     */
    public void planFor(BulkOrder order) {
        if (!order.isEffective()) {
            return;
        }

        // 计算订单总数量
        var totalDemand = order.getItems().stream()
            .mapToInt(item -> item.getTotalQuantity() != null ? item.getTotalQuantity() : 0)
            .sum();
        //todo 样品订单 是否也要计算进去？
        var plan = productionRequestRepository.findByBulkOrderId(order.getId())
            .orElseGet(ProductionRequest::create)
            .forBulkOrder(order.getCustomer(), order.getStyleNo(), order.getId())
            .pendingSchedule();

        var allSchedules = productionScheduleRepository.findByRequestId(plan.getId());
        plan.updateScheduleProgress(allSchedules, totalDemand);

        var allReports = productionReportRepository.findByPlanId(plan.getId());
        plan.updateProductionProgress(allReports, totalDemand);

        productionRequestRepository.save(plan);

        order.pendingSchedule();
        bulkOrderRepository.save(order);
    }

    /**
     * 完成排产
     *
     * @param plan 生产需求
     */
    public void completeSchedule(ProductionRequest plan) {
        plan.completeSchedule();
        productionRequestRepository.save(plan);

        var order = bulkOrderRepository.require(plan.getBulkOrderId());
        order.completeSchedule();
        bulkOrderRepository.save(order);
    }

    /**
     * 继续排产
     *
     * @param request 生产需求
     */
    public void pendingSchedule(ProductionRequest request) {
        request.pendingSchedule();
        productionRequestRepository.save(request);

        var order = bulkOrderRepository.require(request.getBulkOrderId());
        order.pendingSchedule();
        bulkOrderRepository.save(order);
    }

    /**
     * 完成生产
     *
     * @param request 生产需求
     */
    public void completeProduction(ProductionRequest request) {
        request.completeProduction();
        productionRequestRepository.save(request);
    }

    /**
     * 继续生产
     *
     * @param request 生产需求
     */
    public void pendingProduction(ProductionRequest request) {
        request.pendingProduction();
        productionRequestRepository.save(request);
    }

    /**
     * 做生产计划
     *
     * @param schedule 排产记录
     */
    public void createSchedule(ProductionSchedule schedule) {
        productionScheduleRepository.save(schedule);
        var plan = schedule.getRequest();
        var order = bulkOrderRepository.require(plan.getBulkOrderId());
        var totalDemand = order.getItems().stream()
            .mapToInt(item -> item.getTotalQuantity() != null ? item.getTotalQuantity() : 0)
            .sum();
        var allSchedules = productionScheduleRepository.findByRequestId(plan.getId());
        plan.updateScheduleProgress(allSchedules, totalDemand);
        productionRequestRepository.save(plan);
    }

    /**
     * 撤销生产计划
     *
     * @param schedule 排产记录
     */
    public void deleteSchedule(ProductionSchedule schedule) {
        var plan = schedule.getRequest();
        productionScheduleRepository.delete(schedule);
        var order = bulkOrderRepository.require(plan.getBulkOrderId());
        var totalDemand = order.getItems().stream()
            .mapToInt(item -> item.getTotalQuantity() != null ? item.getTotalQuantity() : 0)
            .sum();
        var allSchedules = productionScheduleRepository.findByRequestId(plan.getId());
        plan.updateScheduleProgress(allSchedules, totalDemand);
        productionRequestRepository.save(plan);
    }

    /**
     * 做生产日报
     *
     * @param report 生产日报
     */
    public void report(ProductionReport report) {
        productionReportRepository.save(report);
        var plan = report.getPlan();
        var order = bulkOrderRepository.require(plan.getBulkOrderId());
        var totalDemand = order.getItems().stream()
            .mapToInt(item -> item.getTotalQuantity() != null ? item.getTotalQuantity() : 0)
            .sum();
        var allReports = productionReportRepository.findByPlanId(plan.getId());
        plan.updateProductionProgress(allReports, totalDemand);
        productionRequestRepository.save(plan);
    }

    /**
     * 撤销生产日报
     *
     * @param report 生产日报
     */
    public void deleteReport(ProductionReport report) {
        var plan = report.getPlan();
        productionReportRepository.delete(report);
        var order = bulkOrderRepository.require(plan.getBulkOrderId());
        var totalDemand = order.getItems().stream()
            .mapToInt(item -> item.getTotalQuantity() != null ? item.getTotalQuantity() : 0)
            .sum();
        var allReports = productionReportRepository.findByPlanId(plan.getId());
        plan.updateProductionProgress(allReports, totalDemand);
        productionRequestRepository.save(plan);
    }

    public void delivery(DeliveryBooking booking) {
        for (BulkShipment bulkShipment : bulkShipmentRepository.findByDeliveryBookingId(booking.getId())) {
            var schedule = productionScheduleRepository.require(bulkShipment.getProductionScheduleId());

            var totalDelivered = bulkShipmentRepository.sumQuantityByProductionScheduleIdAndStatus(schedule.getId(), BulkShipmentStatus.COMPLETED);
            schedule.withDeliveredQty(totalDelivered);

            var hasFinished = bulkShipmentRepository.existsByProductionScheduleIdAndStatus(schedule.getId(), BulkShipmentStatus.COMPLETED);
            if (hasFinished) {
                schedule.markDelivered();
            } else {
                schedule.markUnDelivered();
            }
            productionScheduleRepository.save(schedule);
        }
    }

    public void deleteMaterialReturn(ProductionMaterialReturn returnDoc) {
        var scheduleId = returnDoc.getProductionScheduleId();
        productionMaterialReturnRepository.delete(returnDoc);
        var schedule = productionScheduleRepository.require(scheduleId);
        schedule.withStockStatus(CompleteStatus.ONGOING);
        productionScheduleRepository.save(schedule);
    }

    public void generateContractFileIfPossible(ProductionContract contract) throws Exception {
        if (contract.isCompleted()) {
            var sysFile = productionContractGenerator.generateContract(contract);
            contract.setContractFile(sysFile);
        }
    }
}
