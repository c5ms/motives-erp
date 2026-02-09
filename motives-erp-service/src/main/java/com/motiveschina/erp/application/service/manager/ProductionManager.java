package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.application.service.support.ProductionStockOrderItemRebuilder;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentDeliveryStatus;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentItem;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.logistics.order.DeliveryOrder;
import com.motiveschina.erp.domain.logistics.order.DeliveryOrderItem;
import com.motiveschina.erp.domain.production.material.ProductionStockOrder;
import com.motiveschina.erp.domain.production.material.ProductionStockOrderRepository;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.request.ProductionRequest;
import com.motiveschina.erp.domain.production.request.ProductionRequestRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleMaterialRemainStatus;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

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
    private final FactoryRepository factoryRepository;
    private final ProductionStockOrderRepository productionStockOrderRepository;
    private final ProductionStockOrderItemRebuilder productionStockOrderItemRebuilder;
    private final BulkShipmentRepository bulkShipmentRepository;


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


    /**
     * 从大货出运单生成生产核料单。
     * 按客户+工厂+款号分组，相同客户+工厂+款号的出运明细合并到一个核料单；
     * 核料排产以出运明细为主，每条出运明细对应一条核料排产（含出运数量），理论消耗按出运数量计算。
     */
    public List<ProductionStockOrder> generateMaterialRemains(BulkShipment shipment) {
        var customer = shipment.getCustomer();
        if (customer == null || customer.getId() == null) {
            return List.of();
        }

        // 按 客户+工厂+款号 分组出运明细（同一客户+工厂+款号合并为一个核料单）
        String customerId = String.valueOf(customer.getId());
        var groupedItems = shipment.getItems().stream()
            .filter(item -> item.getFactory() != null && item.getBulkOrder() != null)
            .filter(item -> item.getBulkOrder().getStyleNo() != null && !item.getBulkOrder().getStyleNo().isBlank())
            .collect(Collectors.groupingBy(
                item -> customerId + "_" + item.getFactory().getId() + "_" + item.getBulkOrder().getStyleNo(),
                LinkedHashMap::new,
                Collectors.toList()
            ));

        List<ProductionStockOrder> createdOrders = new ArrayList<>();
        List<ProductionSchedule> updateSchedules = new ArrayList<>();

        for (var entry : groupedItems.entrySet()) {
            var items = entry.getValue();
            if (items.isEmpty()) {
                continue;
            }
            var firstItem = items.get(0);
            var factory = factoryRepository.require(firstItem.getFactory().getId());
            var styleNo = firstItem.getBulkOrder().getStyleNo();

            var remain = ProductionStockOrder.create(factory, customer, styleNo);
            remain.withBulkShipmentId(shipment.getId());

            var scheduleIds = items.stream()
                .map(BulkShipmentItem::getProductionScheduleId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
            var scheduleMap = productionScheduleRepository.findAllById(scheduleIds).stream()
                .collect(Collectors.toMap(ProductionSchedule::getId, Function.identity()));

            for (BulkShipmentItem item : items) {
                if (item.getProductionScheduleId() == null) {
                    continue;
                }
                var schedule = scheduleMap.get(item.getProductionScheduleId());
                if (schedule == null) {
                    continue;
                }
                remain.addProductionScheduleWithShipment(schedule, item.getId(), item.getQuantity());
                if (schedule.getMaterialRemainderStatus() == ProductionScheduleMaterialRemainStatus.PENDING) {
                    schedule.withMaterialRemainderStatus(ProductionScheduleMaterialRemainStatus.DRAFT);
                    updateSchedules.add(schedule);
                }
            }

            remain = productionStockOrderRepository.save(remain);
            productionStockOrderItemRebuilder.rebuildItems(remain);
            remain = productionStockOrderRepository.save(remain);
            createdOrders.add(remain);
        }

        if (!updateSchedules.isEmpty()) {
            productionScheduleRepository.saveAll(updateSchedules);
        }
        return createdOrders;
    }

    /**
     * 更新大货出运单走货状态
     */
    public void updateShipmentDeliveryStatus(DeliveryOrder deliveryOrder, BulkShipmentDeliveryStatus status) {
        var bulkShipmentIds = deliveryOrder.getItems().stream().map(DeliveryOrderItem::getBulkShipmentId).toList();
        var bulkShipments = bulkShipmentRepository.findAllById(bulkShipmentIds);
        bulkShipments.forEach(shipment -> {
            shipment.setDeliveryStatus(status);
        });
        bulkShipmentRepository.saveAll(bulkShipments);
    }
}
