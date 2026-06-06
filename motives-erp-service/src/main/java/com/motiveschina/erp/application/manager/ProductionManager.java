package com.motiveschina.erp.application.manager;

import com.motiveschina.erp.application.manager.contract.ProductionContractGenerator;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.production.material.MaterialConsumption;
import com.motiveschina.erp.domain.production.material.MaterialConsumptionRepository;
import com.motiveschina.erp.domain.shipment.exp.BulkShipment;
import com.motiveschina.erp.domain.shipment.exp.BulkShipmentRepository;
import com.motiveschina.erp.domain.shipment.exp.BulkShipmentStatus;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnStatus;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.schedule.*;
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
    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialConsumptionRepository materialConsumptionRepository;
    private final ProductionContractGenerator productionContractGenerator;
    private final ProductionContractRepository productionContractRepository;
    private final MaterialCalculator materialCalculator;

    // ==================== 排产申请 ====================

    /**
     * 为生效订单创建排产记录
     * 1. 检查订单是否生效
     * 2. 检查是否已存在排产
     * 3. 创建排产并初始化明细
     * 4. 设置双向关联
     * 5. 更新订单生产状态为待排产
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

        // 设置双向关联
        order.setProductionSchedule(schedule);
        bulkOrderRepository.save(order);
    }

    /**
     * 提交排产
     * <p>
     * 场景：排产提交生效时，校验必填字段并更新状态
     * <br>
     * 流程：校验状态 → 校验必填字段 → 更新状态 → 整理数据 → 同步订单生产工厂
     * </p>
     */
    public void submitSchedule(Long scheduleId) {
        var schedule = productionScheduleRepository.require(scheduleId);

        // 规则：只有 DRAFT 状态可以提交
        AssertionUtils.must(schedule.getStatus() == ProductionScheduleStatus.DRAFT, "只有草稿状态的排产可以提交");
        AssertionUtils.mustNotNull(schedule.getFactory(), "请先设置排产工厂");
        AssertionUtils.mustNotNull(schedule.getDeliveryDate(), "请先设置工厂交期");
        AssertionUtils.mustNotNull(schedule.getUnitPrice(), "请先设置加工单价");
        AssertionUtils.must(schedule.getScheduleQty() != null && schedule.getScheduleQty() > 0, "请先设置排产数量");

        schedule.setStatus(ProductionScheduleStatus.EFFECTIVE);
        schedule.tidy();
        productionScheduleRepository.save(schedule);

        // 同步订单的生产工厂
        var order = schedule.getBulkOrder();
        if (order != null) {
            order.setProductionFactory(schedule.getFactory());
            bulkOrderRepository.save(order);
        }
    }

    /**
     * 撤销排产
     * <p>
     * 场景：排产生效后撤销，回退状态并清除订单生产工厂
     * <br>
     * 流程：校验状态 → 回退状态 → 整理数据 → 清除订单生产工厂
     * </p>
     */
    public void revokeSchedule(Long scheduleId) {
        var schedule = productionScheduleRepository.require(scheduleId);

        // 规则：只有 EFFECTIVE 状态可以撤销
        AssertionUtils.must(schedule.getStatus() == ProductionScheduleStatus.EFFECTIVE, "只有生效状态的排产可以撤销");

        schedule.setStatus(ProductionScheduleStatus.DRAFT);
        schedule.tidy();
        productionScheduleRepository.save(schedule);

        // 清除订单的生产工厂
        var order = schedule.getBulkOrder();
        if (order != null) {
            order.setProductionFactory(null);
            bulkOrderRepository.save(order);
        }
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
        var allReports = productionReportRepository.findBySchedule_Id(schedule.getId());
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
        var allReports = productionReportRepository.findBySchedule_Id(schedule.getId());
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
    public void syncLogisticsStatus(ShipmentOrder acceptance) {
        for (BulkShipment bulkShipment : bulkShipmentRepository.findByShipmentOrderId(acceptance.getId())) {
            var scheduleRef = bulkShipment.getProductionSchedule();
            if (scheduleRef == null) {
                continue;
            }
            var schedule = productionScheduleRepository.require(scheduleRef.getId());
            recalculateDeliveredQuantity(schedule);
        }
    }

    public void recalculateDeliveredQuantity(ProductionSchedule schedule) {
        var shipments = bulkShipmentRepository.findByProductionScheduleIdAndStatus(schedule.getId(), BulkShipmentStatus.EFFECTIVE);

        var bulkOrder = schedule.getBulkOrder();
        if (bulkOrder != null) {
            for (var orderItem : bulkOrder.getItems()) {
                orderItem.updateDeliveredQuantity(shipments);
            }
            bulkOrderRepository.save(bulkOrder);
        }

        schedule.updateDeliveredQuantity();
        schedule.setIsShipped(bulkShipmentRepository.existsFinalShipmentCompleted(schedule.getId()));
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

    // ==================== 合同-排产关联 ====================

    /**
     * 加工合同生效（审批通过后）
     * <p>
     * 场景：加工合同审批通过后生效
     * <br>
     * 流程：状态流转 → 保存 → 生成合同文件 → 同步排产数据
     * </p>
     */
    public void submit(ProductionContract contract) {
        // 规则：合同状态流转 DRAFT/REVIEWING → EFFECTIVE
        contract.setStatus(EFFECTIVE);
        productionContractRepository.save(contract);
        generateContractFileIfPossible(contract);
        // 规则：合同生效后，关联的排产状态自动从 EFFECTIVE 转换为 CONTRACTED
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
    public void revoke(ProductionContract contract) {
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
     * 流程：更新排产关联 → 触发排产状态转换（通过 tidy() 方法） → 重算合同金额
     * </p>
     */
    public void adjustContractForSchedules(ProductionContract contract) {
        var schedules = productionScheduleRepository.findByContract_Id(contract.getId());
        for (var schedule : schedules) {
            schedule.setContract(contract);
            // 规则：tidy() 方法会根据合同状态自动处理排产状态转换
            // - 合同 EFFECTIVE → 排产 EFFECTIVE 转 CONTRACTED
            // - 合同 REVOKED/null → 排产 CONTRACTED 回退 EFFECTIVE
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
     * 发起核料流程，为走货创建物料消耗明细
     * <p>
     * 场景：每次走货后核料，计算理论消耗并创建消耗记录
     * <br>
     * 流程：查询物料需求 → 计算理论消耗/余料 → 创建 MaterialConsumption 行
     * </p>
     */
    public void startMaterialReturn(BulkShipment shipment, ProductionMaterialReturn returnDoc) {
        var schedule = shipment.getProductionSchedule();
        AssertionUtils.mustNotNull(schedule, "走货未关联排产");

        var requests = materialRequestRepository.findByProductionSchedule_Id(schedule.getId());

        if (!requests.isEmpty()) {
            boolean hasValidRequest = false;
            for (var request : requests) {
                if (request.getReceivedQty() == null || request.getReceivedQty().compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                hasValidRequest = true;

                // 公式：理论消耗 = Σ(shipmentItem.shipQuantity × productionConsumption)
                var expectedConsumeQty = materialCalculator.calculateExpectedConsumeQty(request, shipment);

                // 公式：累计理论剩余 = max(到料数量 - 累计理论消耗, 0)
                var historyConsumed = materialConsumptionRepository
                    .findByMaterialRequest_IdAndReturnDoc_Status(request.getId(), ProductionMaterialReturnStatus.COMPLETED)
                    .stream()
                    .map(c -> c.getExpectedConsumeQty() != null ? c.getExpectedConsumeQty() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                var expectedRemainQty = request.getReceivedQty()
                    .subtract(historyConsumed.add(expectedConsumeQty))
                    .max(BigDecimal.ZERO);

                var line = new MaterialConsumption();
                line.setReturnDoc(returnDoc);
                line.setMaterialRequest(request);
                line.setMaterial(request.getMaterial());
                line.setReceivedQty(request.getReceivedQty());
                line.setExpectedConsumeQty(expectedConsumeQty);
                line.setExpectedRemainQty(expectedRemainQty);
                line.setProductionConsumption(request.getBulkMaterial() != null
                    ? request.getBulkMaterial().getProductionConsumption() : null);
                materialConsumptionRepository.save(line);
            }
        }
    }

    /**
     * 完成核料，更新物料需求剩余和走货核料关联
     * <p>
     * 汇总更新：remainingQty = receivedQty - SUM(COMPLETED actualConsumeQty)
     * </p>
     */
    public void completeMaterialReturn(ProductionMaterialReturn returnDoc) {
        var lines = materialConsumptionRepository.findByReturnDoc_Id(returnDoc.getId());
        var requestIds = lines.stream()
            .filter(l -> l.getMaterialRequest() != null)
            .map(l -> l.getMaterialRequest().getId())
            .distinct()
            .toList();

        for (var requestId : requestIds) {
            recalculateRemaining(requestId);
        }

        // 关联走货
        if (returnDoc.getShipmentId() != null) {
            var shipment = bulkShipmentRepository.findById(returnDoc.getShipmentId()).orElse(null);
            if (shipment != null) {
                shipment.setMaterialReturnId(returnDoc.getId());
                bulkShipmentRepository.save(shipment);
            }
        }
    }

    /**
     * 撤销核料，重新汇总剩余并清除走货关联
     */
    public void revokeMaterialReturn(ProductionMaterialReturn returnDoc) {
        var lines = materialConsumptionRepository.findByReturnDoc_Id(returnDoc.getId());
        var requestIds = lines.stream()
            .filter(l -> l.getMaterialRequest() != null)
            .map(l -> l.getMaterialRequest().getId())
            .distinct()
            .toList();

        for (var requestId : requestIds) {
            recalculateRemaining(requestId);
        }

        if (returnDoc.getShipmentId() != null) {
            var shipment = bulkShipmentRepository.findById(returnDoc.getShipmentId()).orElse(null);
            if (shipment != null) {
                shipment.setMaterialReturnId(null);
                bulkShipmentRepository.save(shipment);
            }
        }
    }

    /**
     * 取消核料，删除消耗记录并重算剩余
     */
    public void cancelMaterialReturn(ProductionMaterialReturn returnDoc) {
        var lines = materialConsumptionRepository.findByReturnDoc_Id(returnDoc.getId());
        var requestIds = lines.stream()
            .filter(l -> l.getMaterialRequest() != null)
            .map(l -> l.getMaterialRequest().getId())
            .distinct()
            .toList();

        materialConsumptionRepository.deleteAll(lines);

        for (var requestId : requestIds) {
            recalculateRemaining(requestId);
        }
    }

    /**
     * 汇总重算 MaterialRequest.remainingQty
     * <p>
     * 公式：remainingQty = receivedQty - SUM(COMPLETED MaterialConsumption.actualConsumeQty)
     * </p>
     */
    public void recalculateRemaining(Long materialRequestId) {
        var request = materialRequestRepository.require(materialRequestId);
        var completedLines = materialConsumptionRepository
            .findByMaterialRequest_IdAndReturnDoc_Status(materialRequestId, ProductionMaterialReturnStatus.COMPLETED);

        var totalConsumed = completedLines.stream()
            .map(l -> l.getActualConsumeQty() != null ? l.getActualConsumeQty() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        request.setRemainingQty(request.getReceivedQty().subtract(totalConsumed).max(BigDecimal.ZERO));
        materialRequestRepository.save(request);
    }
}
