package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptStatus;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionContract;
import com.motiveschina.erp.domain.production.schedule.ProductionContractGenerator;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleItemRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleStatus;
import com.motiveschina.erp.domain.production.transfer.ProductionTransfer;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 生产业务协调器
 * 职责：封装排产生命周期、合同关联、核料流程的核心业务逻辑
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductionManager {

    private final BulkOrderRepository bulkOrderRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final ProductionReportRepository productionReportRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionScheduleItemRepository productionScheduleItemRepository;
    private final ProductionMaterialRequestRepository productionMaterialRequestRepository;
    private final MaterialPurchaseReceiptItemRepository receiptItemRepository;
    private final ProductionContractGenerator productionContractGenerator;
    private final MaterialCalculator materialCalculator;

    // ==================== 排产申请 ====================

    /**
     * 为生效订单创建排产记录
     * 1. 检查订单是否生效
     * 2. 检查是否已存在排产
     * 3. 创建排产并初始化明细
     * 4. 更新订单生产状态为待排产
     */
    public void createScheduleForOrder(BulkOrder order) {
        if (!order.isEffective()) {
            return;
        }
        if (productionScheduleRepository.existsByBulkOrderId(order.getId())) {
            return;
        }
        var schedule = ProductionSchedule.create(order);
        schedule.tidy();
        productionScheduleRepository.save(schedule);

        order.setProductionStatus(CompleteStatus.PENDING);
        bulkOrderRepository.save(order);
    }

    // ==================== 生产报告 ====================

    /**
     * 提交生产报告，联动更新排产生产数量
     * 1. 保存生产报告
     * 2. 重算排产的已生产数量
     */
    public void submitProductionReport(ProductionReport report) {
        productionReportRepository.save(report);

        var schedule = report.getSchedule();
        var allReports = productionReportRepository.findByScheduleId(schedule.getId());
        schedule.updateProducedQuantity(allReports);
        productionScheduleRepository.save(schedule);
    }

    /**
     * 删除生产报告，联动回退排产生产数量
     * 1. 删除生产报告
     * 2. 重算排产的已生产数量
     */
    public void deleteProductionReport(ProductionReport report) {
        productionReportRepository.delete(report);

        var schedule = report.getSchedule();
        var allReports = productionReportRepository.findByScheduleId(schedule.getId());
        schedule.updateProducedQuantity(allReports);
        productionScheduleRepository.save(schedule);
    }

    // ==================== 发货状态 ====================

    /**
     * 同步发货状态，根据发货记录更新排产交付状态
     * 1. 查询发货记录关联的排产
     * 2. 重算每个排产的已交付数量
     * 3. 更新排产交付状态和订单状态
     */
    public void syncDeliveryStatus(DeliveryBooking booking) {
        for (BulkShipment bulkShipment : bulkShipmentRepository.findByDeliveryBookingId(booking.getId())) {
            var scheduleRef = bulkShipment.getProductionSchedule();
            if (scheduleRef == null) {
                continue;
            }
            var schedule = productionScheduleRepository.require(scheduleRef.getId());
            recalculateDeliveredQuantity(schedule);
        }
    }

    public void recalculateDeliveredQuantity(ProductionSchedule schedule) {
        var shipments = bulkShipmentRepository.findByProductionScheduleIdAndStatus(
            schedule.getId(), BulkShipmentStatus.EFFECTIVE);

        for (var scheduleItem : schedule.getItems()) {
            scheduleItem.updateDeliveredQuantity(shipments);
        }
        productionScheduleItemRepository.saveAll(schedule.getItems());

        schedule.updateDeliveredQuantity();

        schedule.setDeliveryStatus(CompleteStatus.PENDING);
        if (schedule.getDeliveredQty() != null && schedule.getDeliveredQty() > 0) {
            schedule.setDeliveryStatus(CompleteStatus.ONGOING);
        }

        if (bulkShipmentRepository.existsByProductionScheduleIdAndStatus(
            schedule.getId(), BulkShipmentStatus.EFFECTIVE)) {
            schedule.setDeliveryStatus(CompleteStatus.COMPLETED);

            var bulkOrder = schedule.getBulkOrder();
            bulkOrder.setStatus(BulkOrderStatus.DELIVERED);
            bulkOrderRepository.save(bulkOrder);
        }

        productionScheduleRepository.save(schedule);
    }

    // ==================== 合同文件 ====================

    /**
     * 生成加工合同文件（如果合同条款已设置）
     * 1. 检查合同条款是否存在
     * 2. 生成合同 PDF 文件
     */
    public void generateContractFileIfPossible(ProductionContract contract) {
        if (contract == null) {
            return;
        }
        if (contract.getCompany() == null) {
            return;
        }
        if (StringUtils.isBlank(contract.getClauseContent())) {
            return;
        }
        try {
            var sysFile = productionContractGenerator.generateContract(contract);
            contract.setContractFile(sysFile);
        } catch (Exception e) {
            throw BusinessException.of("合同生成失败", e.getMessage());
        }
    }

    // ==================== 物料收货 ====================

    /**
     * 同步物料需求收到数量（收货确认/取消后刷新）
     * 1. 查询关联的物料需求
     * 2. 汇总有效收货数量
     * 3. 更新物料需求收到数量
     */
    public void syncMaterialRequestReceivedQty(MaterialPurchaseReceipt receipt) {
        if (receipt == null || receipt.getItems() == null || receipt.getItems().isEmpty()) {
            return;
        }
        var requests = receipt.getItems().stream()
            .map(MaterialPurchaseReceiptItem::getProductionMaterialRequest)
            .filter(request -> request != null && request.getId() != null)
            .distinct()
            .toList();
        for (var request : requests) {
            var receivedQty = receiptItemRepository.findByProductionMaterialRequestId(request.getId()).stream()
                .filter(item -> item.getReceipt().getStatus() == MaterialPurchaseReceiptStatus.EFFECTIVE)
                .map(item -> item.getReceiveQty() != null ? item.getReceiveQty() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            request.setReceivedQty(receivedQty);
            productionMaterialRequestRepository.save(request);
        }
    }

    // ==================== 调厂管理 ====================

    /**
     * 排产调厂，将原排产转移至新工厂
     * 1. 验证无生产记录和发货记录
     * 2. 原排产状态变为已调厂
     * 3. 创建新排产（继承订单信息，设置新工厂/交期/单价）
     */
    public ProductionSchedule transferSchedule(ProductionTransfer transfer, ProductionSchedule fromSchedule) {
        AssertionUtils.must(!productionReportRepository.existsByScheduleId(fromSchedule.getId()),
            "已有生产记录，不可全部调厂");
        AssertionUtils.must(!bulkShipmentRepository.existsByProductionScheduleId(fromSchedule.getId()),
            "已有走货计划，请先取消后调厂");

        fromSchedule.setStatus(ProductionScheduleStatus.TRANSFERRED);
        fromSchedule.tidy();
        productionScheduleRepository.save(fromSchedule);

        var newSchedule = ProductionSchedule.create(fromSchedule.getBulkOrder());
        newSchedule.setFactory(transfer.getToFactory());
        newSchedule.setDeliveryDate(transfer.getDeliveryDate());
        newSchedule.setUnitPrice(transfer.getUnitPrice());
        newSchedule.setCurrency(transfer.getCurrency());
        newSchedule.setEmlHead(transfer.getEmlHead());
        productionScheduleRepository.save(newSchedule);

        return newSchedule;
    }

    /**
     * 撤销调厂，恢复原排产状态
     * 1. 验证新排产无生产数据和合同关联
     * 2. 删除新排产
     * 3. 恢复原排产状态
     */
    public void revokeScheduleTransfer(ProductionSchedule fromSchedule, ProductionSchedule toSchedule) {
        AssertionUtils.must(productionReportRepository.findByScheduleId(toSchedule.getId()).isEmpty(),
            "新排产已有生产数据，不可撤销");
        AssertionUtils.must(toSchedule.getContract() == null,
            "新排产已关联合同，不可撤销");

        productionScheduleRepository.delete(toSchedule);

        fromSchedule.setStatus(ProductionScheduleStatus.CONTRACT_EFFECTIVE);
        fromSchedule.tidy();
        productionScheduleRepository.save(fromSchedule);
    }

    // ==================== 合同-排产关联 ====================

    /**
     * 排产绑定加工合同
     * 1. 设置合同和币种
     * 2. 重算排产数量和金额
     */
    public void bindScheduleToContract(ProductionSchedule schedule, ProductionContract contract, String currency) {
        schedule.setCurrency(currency);
        schedule.setContract(contract);
        schedule.tidy();
        productionScheduleRepository.save(schedule);
    }

    /**
     * 排产解除加工合同
     * 1. 清空合同关联
     * 2. 重算排产数量和金额
     */
    public void unbindScheduleFromContract(ProductionSchedule schedule) {
        schedule.clearContract();
        schedule.tidy();
        productionScheduleRepository.save(schedule);
    }

    /**
     * 批量解除排产合同关联
     * 1. 清空所有排产的合同关联
     * 2. 重算排产数量和金额
     */
    public void clearSchedulesFromContract(List<ProductionSchedule> schedules) {
        for (var schedule : schedules) {
            schedule.clearContract();
            schedule.tidy();
        }
        productionScheduleRepository.saveAll(schedules);
    }

    // ==================== 核料流程 ====================

    /**
     * 发起核料流程，计算理论消耗和余料
     * 1. 验证排产核料状态为待核料
     * 2. 查询物料需求并计算理论消耗/余料
     * 3. 更新排产核料状态为核料中
     */
    public void startMaterialReturn(ProductionSchedule schedule, ProductionMaterialReturn returnDoc) {
        AssertionUtils.must(schedule.getStockStatus() == CompleteStatus.PENDING,
            "该排产已核料，不可再次发起");

        var requests = productionMaterialRequestRepository.findByScheduleId(schedule.getId());
        AssertionUtils.mustNot(requests.isEmpty(), "该排产无物料需求，无法核料");

        boolean hasValidRequest = false;
        for (var request : requests) {
            if (request.getReceivedQty() == null || request.getReceivedQty().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            hasValidRequest = true;
            request.setReturnDoc(returnDoc);
            var expectedConsumeQty = materialCalculator.calculateExpectedConsumeQty(request);
            request.setExpectedConsumeQty(expectedConsumeQty);
            request.setExpectedRemainQty(request.getReceivedQty().subtract(expectedConsumeQty).max(BigDecimal.ZERO));
        }
        AssertionUtils.must(hasValidRequest, "该排产无已收料物料，无法核料");

        productionMaterialRequestRepository.saveAll(requests);

        schedule.setStockStatus(CompleteStatus.ONGOING);
        productionScheduleRepository.save(schedule);
    }

    /**
     * 完成核料，更新排产核料状态为已完成
     */
    public void completeMaterialReturn(ProductionMaterialReturn returnDoc) {
        var schedule = productionScheduleRepository.require(returnDoc.getProductionScheduleId());
        schedule.setStockStatus(CompleteStatus.COMPLETED);
        productionScheduleRepository.save(schedule);
    }

    /**
     * 撤销核料，恢复排产核料状态为核料中
     */
    public void revokeMaterialReturn(ProductionMaterialReturn returnDoc) {
        var schedule = productionScheduleRepository.require(returnDoc.getProductionScheduleId());
        schedule.setStockStatus(CompleteStatus.ONGOING);
        productionScheduleRepository.save(schedule);
    }

    /**
     * 取消核料，清空物料需求核料数据并恢复状态
     * 1. 清空物料需求的核料关联和数据
     * 2. 恢复排产核料状态为待核料
     */
    public void cancelMaterialReturn(ProductionMaterialReturn returnDoc) {
        var requests = productionMaterialRequestRepository.findByReturnId(returnDoc.getId());
        for (var request : requests) {
            request.setReturnDoc(null);
            request.setActualRemainQty(null);
            request.setActualConsumeQty(null);
            request.setReturnTime(null);
            request.setReturnBy(null);
            request.setBusinessRemark(null);
            request.setFactoryRemark(null);
        }
        productionMaterialRequestRepository.saveAll(requests);

        var schedule = productionScheduleRepository.require(returnDoc.getProductionScheduleId());
        schedule.setStockStatus(CompleteStatus.PENDING);
        productionScheduleRepository.save(schedule);
    }
}
