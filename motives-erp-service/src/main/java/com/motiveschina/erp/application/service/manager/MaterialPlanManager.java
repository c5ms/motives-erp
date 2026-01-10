package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.order.*;
import com.motiveschina.erp.domain.plan.material.*;
import com.motiveschina.erp.domain.purchase.PurchaseContract;
import com.motiveschina.erp.domain.shared.utils.DomainUtils;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialPlanManager {

    private final BulkMaterialRepository bulkMaterialRepository;
    private final MaterialPlanRepository materialPlanRepository;
    private final MaterialScheduleRepository materialScheduleRepository;

    public void createFor(MaterialPreparation preparation) {
        var customer = preparation.getCustomer();
        var styleNo = preparation.getStyleNo();
        var items = preparation.getItems();

        if (items == null || items.isEmpty()) {
            return;
        }

        var allPlanItems = items.stream()
            .map(this::createPlanItem)
            .filter(Objects::nonNull)
            .filter(MaterialPlanItem::isActive)
            .toList();

        if (allPlanItems.isEmpty()) {
            return;
        }

        var itemGroup = allPlanItems.stream().collect(Collectors.groupingBy(MaterialPlanItem::buildGroupKey));
        var existingPlans = materialPlanRepository.findByPreparationId(preparation.getId());
        var invalidPlans = new HashSet<>(existingPlans);

        for (var entry : itemGroup.entrySet()) {
            var planItems = entry.getValue();
            var materialColor = entry.getKey().getMaterialColor();
            var materialSize = entry.getKey().getMaterialSize();
            var material = planItems.get(0).getMaterial();

            var purpose = switch (preparation.getPurpose()) {
                case CUSTOMER_REQUIRED -> MaterialPlanPurpose.PREPARE_FOR_CUSTOMER;
                case INTERNAL_REQUIRED -> MaterialPlanPurpose.PREPARE_FOR_INTERNAL;
            };

            var plan = existingPlans.stream()
                .filter(ep -> ep.getMaterial().hasTheSameId(material))
                .filter(ep -> ep.isMatchColorAndSize(materialColor, materialSize))
                .findFirst()
                .orElseGet(() -> MaterialPlan.create(material, materialColor, materialSize))
                .forMaterialPreparation(preparation.getId(), purpose)
                .setStyle(styleNo)
                .setCustomer(customer)
                .setItems(planItems);

            materialPlanRepository.save(plan);
            invalidPlans.remove(plan);
        }

        for (MaterialPlan plan : invalidPlans) {
            removeInvalidMaterialPlan(plan);
        }
    }

    public void createFor(BulkMaterial bulkMaterial, BulkOrder order) {
        var material = bulkMaterial.getMaterial();
        var customer = bulkMaterial.getPlan().getCustomer();
        var styleNo = bulkMaterial.getStyleNo();

        var allItems = order.getItems()
            .stream()
            .map(item -> createPlanItem(bulkMaterial, item))
            .filter(Objects::nonNull)
            .filter(MaterialPlanItem::isActive)
            .toList();

        if (allItems.isEmpty()) {
            var existingPlans = materialPlanRepository.findByBulkOrderIdAndBulkMaterialId(order.getId(), bulkMaterial.getId());
            for (MaterialPlan existingPlan : existingPlans) {
                removeInvalidMaterialPlan(existingPlan);
            }
            return;
        }

        var existingPlans = materialPlanRepository.findByBulkOrderIdAndBulkMaterialId(order.getId(), bulkMaterial.getId());
        var itemGroup = allItems.stream().collect(Collectors.groupingBy(MaterialPlanItem::buildGroupKey));
        var invalidPlans = new HashSet<>(existingPlans);

        for (var entry : itemGroup.entrySet()) {
            var items = entry.getValue();
            var materialColor = entry.getKey().getMaterialColor();
            var materialSize = entry.getKey().getMaterialSize();

            var plan = existingPlans.stream()
                .filter(ep -> ep.isMatchColorAndSize(materialColor, materialSize))
                .findFirst()
                .orElseGet(() -> MaterialPlan.create(material, materialColor, materialSize))
                .forBulkOrder(order.getId(), bulkMaterial.getId())
                .setStyle(styleNo)
                .setCustomer(customer)
                .setItems(items);

            materialPlanRepository.save(plan);
            invalidPlans.remove(plan);
        }

        for (MaterialPlan plan : invalidPlans) {
            removeInvalidMaterialPlan(plan);
        }

    }

    public void removeFor(MaterialPreparation preparation) {
        var plans = materialPlanRepository.findByPreparationId(preparation.getId());
        for (MaterialPlan plan : plans) {
            removeInvalidMaterialPlan(plan);
        }
    }

    public void removeFor(BulkOrder order) {
        var plans = materialPlanRepository.findByBulkOrderId(order.getId());
        for (MaterialPlan plan : plans) {
            removeInvalidMaterialPlan(plan);
        }
    }

    public void removeFor(BulkMaterial bulkMaterial) {
        var plans = materialPlanRepository.findByBulkMaterialId(bulkMaterial.getId());
        for (MaterialPlan plan : plans) {
            removeInvalidMaterialPlan(plan);
        }
    }

    public void createSchedule(MaterialSchedule schedule) {
        var plan = schedule.getPlan();
        AssertionUtils.must(plan.isEffective(), "物料计划已作废，不允许创建采购计划");

        materialScheduleRepository.save(schedule);

        var allSchedules = materialScheduleRepository.findByPlanId(plan.getId());
        plan.updateQuantity(allSchedules);
        materialPlanRepository.save(plan);

        this.pendingPurchase(plan);
        materialScheduleRepository.save(schedule);
    }

    public void deleteSchedule(MaterialSchedule schedule) {
        var plan = schedule.getPlan();
        materialScheduleRepository.delete(schedule);

        var allSchedules = materialScheduleRepository.findByPlanId(plan.getId());
        plan.updateQuantity(allSchedules);
        materialPlanRepository.save(plan);

        if (plan.isEmpty()) {
            removeInvalidMaterialPlan(plan);
            return;
        }

        this.pendingPurchase(plan);
    }

    public void signupContractForSchedule(MaterialSchedule schedule, PurchaseContract contract) {
        var scheduleStatus = switch (contract.getStatus()) {
            case DRAFT, REVOKED ,REVIEW , REFUSE-> MaterialScheduleStatus.CONTRACT_DRAFT;
            case EFFECTIVE -> MaterialScheduleStatus.CONTRACT_EFFECTIVE;
        };
        schedule.signupContract(contract.getId());
        schedule.setStatus(scheduleStatus);
        materialScheduleRepository.save(schedule);
    }

    public void completePurchase(MaterialPlan plan) {
        plan.completePurchase();
        materialPlanRepository.save(plan);

        if (null != plan.getBulkMaterialId()) {
            var plans = materialPlanRepository.findByBulkMaterialId(plan.getBulkMaterialId());
            var allCompleted = plans.stream().allMatch(MaterialPlan::isPurchaseCompleted);

            if (allCompleted) {
                var bomMaterial = bulkMaterialRepository.require(plan.getBulkMaterialId());
                bomMaterial.completePurchase();
                bulkMaterialRepository.save(bomMaterial);
            }
        }
    }

    public void pendingPurchase(MaterialPlan plan) {
        plan.pendingPurchase();
        materialPlanRepository.save(plan);

        if (null != plan.getBulkMaterialId()) {
            var bomMaterial = bulkMaterialRepository.require(plan.getBulkMaterialId());
            var scheduleCount = materialScheduleRepository.countByBulkMaterialId(plan.getBulkMaterialId());
            bomMaterial.pendingPurchase(scheduleCount);
            bulkMaterialRepository.save(bomMaterial);
        }

    }

    private MaterialPlanItem createPlanItem(BulkMaterial bulkMaterial, BulkOrderItem bulkOrderItem) {
        if (!bulkMaterial.canGenerateMaterialPlan()) {
            return null;
        }
        var orderQuantity = bulkOrderItem.getTotalQuantity();
        if (orderQuantity == null || orderQuantity <= 0) {
            return null;
        }
        var materialColor = bulkMaterial.getMaterialColorBy(bulkOrderItem).orElse(null);
        var materialSize = bulkMaterial.getMaterialSizeBy(bulkOrderItem).orElse(null);
        var materialConsumption = bulkMaterial.getConsumptionBy(bulkOrderItem);
        var materialLossRate = bulkMaterial.getLossRate() != null ? bulkMaterial.getLossRate() : BigDecimal.ZERO;
        var demandQty = DomainUtils.calculateDemandQuantity(orderQuantity, materialConsumption, materialLossRate);
        if (demandQty.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        var material = bulkMaterial.getMaterial();
        demandQty = demandQty.divide(material.getConversionRate(), 2, RoundingMode.HALF_UP);
        return MaterialPlanItem
            .create(material, materialColor, materialSize, demandQty)
            .setBulkOrderItemId(bulkOrderItem.getId())
            .setConsumptionAndLoss(materialConsumption, materialLossRate);
    }

    private MaterialPlanItem createPlanItem(MaterialPreparationItem item) {
        if (item.getMaterial() == null) {
            return null;
        }
        var quantity = item.getQuantity();
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        var material = item.getMaterial();
        var demandQty = quantity.divide(material.getConversionRate(), 2, RoundingMode.HALF_UP);
        return MaterialPlanItem
            .create(material, item.getColor(), item.getSize(), demandQty);
    }

    private void removeInvalidMaterialPlan(MaterialPlan plan) {
        if (plan.isNew()) {
            return;
        }
        if (plan.hasPurchaseAny()) {
            plan.clear();
            materialPlanRepository.save(plan);
        } else {
            materialPlanRepository.delete(plan);
        }
    }


}
