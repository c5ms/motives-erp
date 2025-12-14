package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.service.support.MaterialPlanManager;
import com.motiveschina.erp.domain.plan.delivery.DeliveryPlanRepository;
import com.motiveschina.erp.domain.plan.delivery.DeliveryRequirement;
import com.motiveschina.erp.domain.plan.material.MaterialPlanRepository;
import com.motiveschina.erp.domain.plan.material.MaterialRequirement;
import com.motiveschina.erp.domain.plan.production.ProductionPlanRepository;
import com.motiveschina.erp.domain.plan.production.ProductionRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DevTestService {

    private final MaterialPlanManager materialPlanManager;
    private final MaterialPlanRepository materialPlanRepository;
    private final ProductionPlanRepository productionPlanRepository;
    private final DeliveryPlanRepository deliveryPlanRepository;

    @Transactional(rollbackFor = Exception.class)
    public String randomFulfill(Long planId) {
        var plan = materialPlanRepository.findById(planId).orElse(null);
        if (plan == null) {
            return "物料计划不存在";
        }

        var requirements = plan.getRequirements();
        if (requirements == null || requirements.isEmpty()) {
            return "该物料计划没有物料需求";
        }

        var availableRequirements = requirements.stream()
            .filter(req -> req.isPendingAny() && req.isActive())
            .collect(Collectors.toList());

        if (availableRequirements.isEmpty()) {
            return "没有待满足的物料需求";
        }

        var random = new Random();
        var fulfillCount = Math.min(availableRequirements.size(), random.nextInt(availableRequirements.size()) + 1);
        var selectedRequirements = new ArrayList<MaterialRequirement>();

        for (int i = 0; i < fulfillCount; i++) {
            var index = random.nextInt(availableRequirements.size());
            selectedRequirements.add(availableRequirements.remove(index));
        }

        var result = new StringBuilder();
        result.append("随机满足了 ").append(selectedRequirements.size()).append(" 个物料需求：\n");

        for (var requirement : selectedRequirements) {
            var pendingQty = requirement.getQuantity().getPendingQty();
            BigDecimal fulfillQty;

            if (pendingQty.compareTo(BigDecimal.valueOf(50)) < 0) {
                fulfillQty = pendingQty;
            } else {
                fulfillQty = pendingQty.multiply(BigDecimal.valueOf(0.3 + random.nextDouble() * 0.7))
                    .setScale(2, RoundingMode.HALF_UP);

                if (fulfillQty.compareTo(pendingQty) > 0) {
                    fulfillQty = pendingQty;
                }
            }

            if (fulfillQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            var purchaseOrderId = 1000L + random.nextInt(9000);
            var purchaseOrderItemId = 10000L + random.nextInt(90000);

            materialPlanManager.purchaseFor(plan.getId(), requirement.getId(), fulfillQty, purchaseOrderId, purchaseOrderItemId);

            result.append(String.format("- 物料: %s, 需求ID: %d, 满足数量: %s, 采购单ID: %d\n",
                plan.getMaterial() != null && plan.getMaterial().getName() != null ? plan.getMaterial().getName() : "未知",
                requirement.getId(),
                fulfillQty,
                purchaseOrderId));
        }

        return result.toString();
    }

    @Transactional(rollbackFor = Exception.class)
    public String randomSchedule(Long planId) {
        var plan = productionPlanRepository.findById(planId).orElse(null);
        if (plan == null) {
            return "生产计划不存在";
        }

        var items = plan.getItems();
        if (items == null || items.isEmpty()) {
            return "该生产计划没有生产需求";
        }

        var availableItems = items.stream()
            .filter(item -> item.getProgress().getSchedulePending() > 0)
            .collect(Collectors.toList());

        if (availableItems.isEmpty()) {
            return "没有待排产的需求";
        }

        var random = new Random();
        var scheduleCount = Math.min(availableItems.size(), random.nextInt(availableItems.size()) + 1);
        var selectedItems = new ArrayList<ProductionRequirement>();

        for (int i = 0; i < scheduleCount; i++) {
            var index = random.nextInt(availableItems.size());
            selectedItems.add(availableItems.remove(index));
        }

        var result = new StringBuilder();
        result.append("随机排产了 ").append(selectedItems.size()).append(" 个任务：\n");

        for (var item : selectedItems) {
            var schedulePending = item.getProgress().getSchedulePending();
            BigDecimal scheduleQty;

            if (schedulePending < 50) {
                scheduleQty = BigDecimal.valueOf(schedulePending);
            } else {
                scheduleQty = BigDecimal.valueOf(schedulePending * (0.3 + random.nextDouble() * 0.7))
                    .setScale(2, RoundingMode.HALF_UP);

                if (scheduleQty.compareTo(BigDecimal.valueOf(schedulePending)) > 0) {
                    scheduleQty = BigDecimal.valueOf(schedulePending);
                }
            }

            item.schedule(scheduleQty);

            result.append(String.format("- 任务ID: %d,  排产数量: %s\n",
                item.getId(),
                scheduleQty));
        }

        plan.tidyQty();
        productionPlanRepository.save(plan);

        return result.toString();
    }

    @Transactional(rollbackFor = Exception.class)
    public String randomReport(Long planId) {
        var plan = productionPlanRepository.findById(planId).orElse(null);
        if (plan == null) {
            return "生产计划不存在";
        }

        var items = plan.getItems();
        if (items == null || items.isEmpty()) {
            return "该生产计划没有生产需求";
        }

        var availableItems = items.stream()
            .filter(item -> item.getProgress().getProductionPending() > 0)
            .collect(Collectors.toList());

        if (availableItems.isEmpty()) {
            return "没有待报工的需求";
        }

        var random = new Random();
        var reportCount = Math.min(availableItems.size(), random.nextInt(availableItems.size()) + 1);
        var selectedItems = new ArrayList<ProductionRequirement>();

        for (int i = 0; i < reportCount; i++) {
            var index = random.nextInt(availableItems.size());
            selectedItems.add(availableItems.remove(index));
        }

        var result = new StringBuilder();
        result.append("随机报工了 ").append(selectedItems.size()).append(" 个任务：\n");

        for (var item : selectedItems) {
            var productionPending = item.getProgress().getProductionPending();
            BigDecimal reportQty;

            if (productionPending < 50) {
                reportQty = BigDecimal.valueOf(productionPending);
            } else {
                reportQty = BigDecimal.valueOf(productionPending * (0.3 + random.nextDouble() * 0.7))
                    .setScale(2, RoundingMode.HALF_UP);

                if (reportQty.compareTo(BigDecimal.valueOf(productionPending)) > 0) {
                    reportQty = BigDecimal.valueOf(productionPending);
                }
            }

            var reportDate = LocalDate.now().minusDays(random.nextInt(7));
            item.report(reportQty, reportDate);

            result.append(String.format("- 任务ID: %d,  报工数量: %s, 报工日期: %s\n",
                item.getId(),
                reportQty,
                reportDate));
        }

        plan.tidyQty();
        productionPlanRepository.save(plan);

        return result.toString();
    }

    @Transactional(rollbackFor = Exception.class)
    public String randomDeliverySchedule(Long planId) {
        var plan = deliveryPlanRepository.findById(planId).orElse(null);
        if (plan == null) {
            return "出货计划不存在";
        }

        var items = plan.getItems();
        if (items == null || items.isEmpty()) {
            return "该出货计划没有出货需求";
        }

        var availableItems = items.stream()
            .filter(item -> item.getProgress().getDeliveryPending() > 0)
            .collect(Collectors.toList());

        if (availableItems.isEmpty()) {
            return "没有待出货的需求";
        }

        var random = new Random();
        var scheduleCount = Math.min(availableItems.size(), random.nextInt(availableItems.size()) + 1);
        var selectedItems = new ArrayList<DeliveryRequirement>();

        for (int i = 0; i < scheduleCount; i++) {
            var index = random.nextInt(availableItems.size());
            selectedItems.add(availableItems.remove(index));
        }

        var result = new StringBuilder();
        result.append("随机出货了 ").append(selectedItems.size()).append(" 个任务：\n");

        for (var item : selectedItems) {
            var deliveryPending = item.getProgress().getDeliveryPending();
            BigDecimal deliveryQty;

            if (deliveryPending < 50) {
                deliveryQty = BigDecimal.valueOf(deliveryPending);
            } else {
                deliveryQty = BigDecimal.valueOf(deliveryPending * (0.3 + random.nextDouble() * 0.7))
                    .setScale(2, RoundingMode.HALF_UP);

                if (deliveryQty.compareTo(BigDecimal.valueOf(deliveryPending)) > 0) {
                    deliveryQty = BigDecimal.valueOf(deliveryPending);
                }
            }

            item.schedule(deliveryQty);

            result.append(String.format("- 任务ID: %d,  出货数量: %s\n",
                item.getId(),
                deliveryQty));
        }

        plan.tidyQty();
        deliveryPlanRepository.save(plan);

        return result.toString();
    }
}
