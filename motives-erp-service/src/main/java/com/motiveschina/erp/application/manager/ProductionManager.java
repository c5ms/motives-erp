package com.motiveschina.erp.application.manager;

import com.motiveschina.erp.application.manager.contract.ProductionContractGenerator;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferSchedule;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleRepository;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleStatus;
import com.motiveschina.erp.domain.inventory.transfer.StockTransferOrder;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptStatus;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequest;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.schedule.*;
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

import static com.motiveschina.erp.domain.production.schedule.ProductionContractStatus.EFFECTIVE;
import static com.motiveschina.erp.domain.production.schedule.ProductionContractStatus.REVOKED;

/**
 * 生产业务协调器 职责：封装排产生命周期、合同关联、核料流程的核心业务逻辑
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
    private final MaterialTransferScheduleRepository materialTransferScheduleRepository;
    private final ProductionContractGenerator productionContractGenerator;
    private final ProductionContractRepository productionContractRepository;
    private final MaterialCalculator materialCalculator;

    // ==================== 排产申请 ====================

    /**
     * 同步订单排产进度（先计算 SKU 维度，再汇总订单维度）
     */
    public void syncOrderScheduleProgress(BulkOrder order) {
        var schedules = productionScheduleRepository.findByBulkOrderId(order.getId());

        // 1. 先计算 SKU 维度排产进度
        var allScheduleItems = schedules.stream()
            .filter(s -> s.getStatus() != ProductionScheduleStatus.TRANSFERRED)
            .flatMap(s -> s.getItems().stream())
            .toList();
        for (var orderItem : order.getItems()) {
            orderItem.updateScheduleProgress(allScheduleItems);
        }

        // 2. 再汇总订单维度排产进度
        order.updateScheduleProgress();

        bulkOrderRepository.save(order);
    }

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

    /**
     * 创建空白排产（拆分快捷入口）
     * <p>
     * 场景：排产拆分时创建空白排产，继承订单信息
     * <br>
     * 流程：校验原排产状态 → 创建空白排产 → 继承订单信息 → 初始化数量为0
     * </p>
     */
    public ProductionSchedule createEmptySchedule(Long scheduleId) {

        var originalSchedule = productionScheduleRepository.require(scheduleId);

        // 规则：仅 DRAFT 状态允许拆分（防止绕过调厂审批）
        AssertionUtils.must(originalSchedule.getStatus() == ProductionScheduleStatus.DRAFT,
            "排产已生效，不允许拆分。如需更换工厂请使用调厂功能");

        var bulkOrder = originalSchedule.getBulkOrder();

        var newSchedule = ProductionSchedule.create(bulkOrder);

        // 规则：拆分后排产数量设为0，工厂/交期/单价为空
        for (var item : newSchedule.getItems()) {
            item.setScheduleQty(0);
        }

        newSchedule.tidy();
        productionScheduleRepository.save(newSchedule);

        return newSchedule;
    }

    /**
     * 提交排产
     * <p>
     * 场景：排产提交生效时，校验必填字段并更新状态
     * <br>
     * 流程：校验状态 → 校验必填字段 → 更新状态 → 整理数据
     * </p>
     */
    public void submitSchedule(Long scheduleId) {
        var schedule = productionScheduleRepository.require(scheduleId);

        // 规则：只有 DRAFT 状态可以提交
        AssertionUtils.must(schedule.getStatus() == ProductionScheduleStatus.DRAFT, "只有草稿状态的排产可以提交");
        // 规则：必填字段校验：工厂、交期、单价、数量 > 0
        AssertionUtils.must(schedule.getFactory() != null, "请先设置排产工厂");
        AssertionUtils.must(schedule.getDeliveryDate() != null, "请先设置工厂交期");
        AssertionUtils.must(schedule.getUnitPrice() != null, "请先设置加工单价");
        AssertionUtils.must(schedule.getScheduleQty() != null && schedule.getScheduleQty() > 0, "请先设置排产数量");

        schedule.setStatus(ProductionScheduleStatus.EFFECTIVE);
        schedule.tidy();
        productionScheduleRepository.save(schedule);

        syncOrderScheduleProgress(schedule.getBulkOrder());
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
        var shipments = bulkShipmentRepository.findByProductionScheduleIdAndStatus(schedule.getId(),
            BulkShipmentStatus.EFFECTIVE);

        for (var scheduleItem : schedule.getItems()) {
            scheduleItem.updateDeliveredQuantity(shipments);
        }
        productionScheduleItemRepository.saveAll(schedule.getItems());

        schedule.updateDeliveredQuantity();

        schedule.setDeliveryStatus(CompleteStatus.PENDING);
        if (schedule.getDeliveredQty() != null && schedule.getDeliveredQty() > 0) {
            schedule.setDeliveryStatus(CompleteStatus.ONGOING);
        }

        if (bulkShipmentRepository.existsByProductionScheduleIdAndStatus(schedule.getId(),
            BulkShipmentStatus.EFFECTIVE)) {
            schedule.setDeliveryStatus(CompleteStatus.COMPLETED);
        }

        productionScheduleRepository.save(schedule);

        syncOrderDeliveryStatus(schedule.getBulkOrder());
    }

    /**
     * 同步订单发货状态 根据所有排产的发货状态计算订单的发货进度
     */
    public void syncOrderDeliveryStatus(BulkOrder order) {
        var allSchedules = productionScheduleRepository.findByBulkOrderId(order.getId());

        if (allSchedules.isEmpty()) {
            order.setDeliveryStatus(CompleteStatus.PENDING);
            bulkOrderRepository.save(order);
            return;
        }

        boolean allCompleted = allSchedules.stream().allMatch(s -> s.getDeliveryStatus() == CompleteStatus.COMPLETED);

        boolean anyOngoing = allSchedules.stream().anyMatch(s -> s.getDeliveryStatus() == CompleteStatus.ONGOING);

        if (allCompleted) {
            order.setDeliveryStatus(CompleteStatus.COMPLETED);
        } else if (anyOngoing) {
            order.setDeliveryStatus(CompleteStatus.ONGOING);
        } else {
            order.setDeliveryStatus(CompleteStatus.PENDING);
        }

        bulkOrderRepository.save(order);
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
     * 同步物料需求收到数量（采购收货）
     */
    public void syncMaterialRequestReceivedQty(MaterialPurchaseReceipt receipt) {
        if (receipt == null || receipt.getItems() == null || receipt.getItems().isEmpty()) {
            return;
        }
        var pmrIds = receipt.getItems().stream()
            .map(MaterialPurchaseReceiptItem::getProductionMaterialRequest)
            .filter(pmr -> pmr != null && pmr.getId() != null)
            .map(ProductionMaterialRequest::getId)
            .distinct().toList();
        syncMaterialRequestReceivedQtyByIds(pmrIds);
    }

    /**
     * 同步物料需求收到数量（调拨单）
     */
    public void syncMaterialRequestReceivedQty(StockTransferOrder order) {
        if (order == null || order.getId() == null) {
            return;
        }
        var pmrIds = materialTransferScheduleRepository.findByStockTransferOrder_Id(order.getId())
            .stream()
            .map(MaterialTransferSchedule::getProductionMaterialRequest)
            .filter(pmr -> pmr != null && pmr.getId() != null)
            .map(ProductionMaterialRequest::getId)
            .distinct().toList();
        syncMaterialRequestReceivedQtyByIds(pmrIds);
    }

    /**
     * 核心逻辑：汇总采购收货 + 调拨计划
     */
    private void syncMaterialRequestReceivedQtyByIds(List<Long> pmrIds) {
        for (var pmrId : pmrIds) {
            var request = productionMaterialRequestRepository.require(pmrId);

            var purchaseReceived = receiptItemRepository.findByProductionMaterialRequestId(pmrId)
                .stream()
                .filter(item -> item.getReceipt().getStatus() == MaterialPurchaseReceiptStatus.EFFECTIVE)
                .map(item -> item.getReceiveQty() != null ? item.getReceiveQty() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            var transferReceived = materialTransferScheduleRepository
                .findByProductionMaterialRequestIdAndTransferStatus(pmrId, MaterialTransferScheduleStatus.ORDER_EFFECTIVE)
                .stream()
                .map(s -> s.getEffectiveQty() != null ? s.getEffectiveQty() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            request.setReceivedQty(purchaseReceived.add(transferReceived));
            productionMaterialRequestRepository.save(request);
        }
    }

    // ==================== 调厂管理 ====================

    /**
     * 排产调厂，将原排产转移至新工厂
     * <p>
     * 场景：排产调厂时，将原排产转移至新工厂
     * <br>
     * 流程：校验无生产/发货记录 → 原排产状态变为已调厂 → 创建新排产
     * </p>
     */
    public ProductionSchedule transferSchedule(ProductionTransfer transfer, ProductionSchedule fromSchedule) {
        // 规则：已有生产记录不可全部调厂
        AssertionUtils.must(!productionReportRepository.existsByScheduleId(fromSchedule.getId()), "已有生产记录，不可全部调厂");
        // 规则：已有走货计划需先取消后调厂
        AssertionUtils.must(!bulkShipmentRepository.existsByProductionScheduleId(fromSchedule.getId()), "已有走货计划，请先取消后调厂");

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

        syncOrderScheduleProgress(fromSchedule.getBulkOrder());

        return newSchedule;
    }

    /**
     * 撤销调厂，恢复原排产状态
     * <p>
     * 场景：调厂撤销时，恢复原排产状态
     * <br>
     * 流程：校验新排产无生产数据/合同关联 → 删除新排产 → 恢复原排产状态
     * </p>
     */
    public void revokeScheduleTransfer(ProductionSchedule fromSchedule, ProductionSchedule toSchedule) {
        // 规则：新排产已有生产数据不可撤销
        AssertionUtils.must(productionReportRepository.findByScheduleId(toSchedule.getId()).isEmpty(),
            "新排产已有生产数据，不可撤销");
        // 规则：新排产已关联合同不可撤销
        AssertionUtils.must(toSchedule.getContract() == null, "新排产已关联合同，不可撤销");

        productionScheduleRepository.delete(toSchedule);

        fromSchedule.setStatus(ProductionScheduleStatus.EFFECTIVE);
        fromSchedule.tidy();
        productionScheduleRepository.save(fromSchedule);

        syncOrderScheduleProgress(fromSchedule.getBulkOrder());
    }

// ==================== 合同-排产关联 ====================

    /**
     * 加工合同生效（审批通过后）
     * <p>
     * 场景：加工合同审批通过后生效
     * <br>
     * 流程：状态流转 → 保存 → 生成合同文件 → 同步排产数据
     * </p>
     */
    public void effectiveContract(ProductionContract contract) {
        // 规则：仅审批中可生效
        contract.setStatus(EFFECTIVE);
        productionContractRepository.save(contract);
        generateContractFileIfPossible(contract);
        adjustContractForSchedules(contract);
    }

    /**
     * 加工合同撤销（生效后）
     * <p>
     * 场景：加工合同生效后撤销
     * <br>
     * 流程：状态流转 → 保存 → 同步排产数据
     * </p>
     */
    public void revokeContract(ProductionContract contract) {
        // 规则：仅已生效可撤销
        contract.setStatus(REVOKED);
        productionContractRepository.save(contract);
        adjustContractForSchedules(contract);
    }

    /**
     * 同步合同排产数据
     * <p>
     * 场景：合同生效/撤销时，同步排产关联数据
     * <br>
     * 流程：更新排产关联 → 重算合同金额
     * </p>
     */
    public void adjustContractForSchedules(ProductionContract contract) {
        var schedules = productionScheduleRepository.findByContractId(contract.getId());
        for (var schedule : schedules) {
            schedule.setContract(contract);
            schedule.tidy();
            productionScheduleRepository.save(schedule);
        }
        contract.tidy(schedules);
    }

    /**
     * 排产绑定加工合同
     * <p>
     * 场景：排产绑定加工合同时，设置合同和币种
     * <br>
     * 流程：设置合同和币种 → 重算排产数量和金额
     * </p>
     */
    public void bindScheduleToContract(ProductionSchedule schedule, ProductionContract contract, String currency) {
        schedule.setCurrency(currency);
        schedule.setContract(contract);
        schedule.tidy();
        productionScheduleRepository.save(schedule);
    }

    /**
     * 排产解除加工合同
     * <p>
     * 场景：排产解除加工合同时，清空合同关联
     * <br>
     * 流程：清空合同关联 → 重算排产数量和金额
     * </p>
     */
    public void unbindScheduleFromContract(ProductionSchedule schedule) {
        schedule.clearContract();
        schedule.tidy();
        productionScheduleRepository.save(schedule);
    }

    /**
     * 批量解除排产合同关联
     * <p>
     * 场景：合同撤销时，批量解除排产合同关联
     * <br>
     * 流程：清空所有排产的合同关联 → 重算排产数量和金额
     * </p>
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
     * <p>
     * 场景：排产核料时，计算理论消耗和余料
     * <br>
     * 流程：校验核料状态 → 查询物料需求 → 计算理论消耗/余料 → 更新核料状态
     * </p>
     */
    public void startMaterialReturn(ProductionSchedule schedule, ProductionMaterialReturn returnDoc) {
        // 规则：排产核料状态为待核料才可发起
        AssertionUtils.must(schedule.getStockStatus() == CompleteStatus.PENDING, "该排产已核料，不可再次发起");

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
