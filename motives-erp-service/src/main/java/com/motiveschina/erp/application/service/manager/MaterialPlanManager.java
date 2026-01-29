package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.material.MaterialPreparation;
import com.motiveschina.erp.domain.material.MaterialPreparationItem;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.purchase.contract.PurchaseContract;
import com.motiveschina.erp.domain.purchase.plan.*;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialPlanManager {

    private final BulkMaterialRepository bulkMaterialRepository;
    private final MaterialPlanRepository materialPlanRepository;
    private final MaterialScheduleRepository materialScheduleRepository;
    private final MaterialTransferRepository materialTransferRepository;
    private final MaterialRepository materialRepository;

    public void requestFor(MaterialPreparation preparation) {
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
            var material = planItems.get(0).getMaterial();

            var purpose = switch (preparation.getPurpose()) {
                case CUSTOMER_REQUIRED -> MaterialPlanPurpose.PREPARE_FOR_CUSTOMER;
                case INTERNAL_REQUIRED -> MaterialPlanPurpose.PREPARE_FOR_INTERNAL;
            };

            var plan = existingPlans.stream()
                .filter(ep -> ep.getMaterial().hasTheSameId(material))
                .findFirst()
                .orElseGet(() -> MaterialPlan.create(material))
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

    public void requestFor(BulkMaterial bulkMaterial, BulkOrder order) {
        var bulkPlan = bulkMaterial.getBom().getBulkBom();
        var customer = bulkPlan.getCustomer();
        var styleNo = bulkPlan.getStyleNo();

        var allItems = order.getItems()
            .stream()
            .map(item -> createPlanItem(bulkMaterial, item))
            .filter(Optional::isPresent)
            .map(Optional::get)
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
            var planMaterial = items.get(0).getMaterial();

            var plan = existingPlans.stream()
                .filter(ep -> ep.getMaterial().hasTheSameId(planMaterial))
                .findFirst()
                .orElseGet(() -> MaterialPlan.create(planMaterial))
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
        //save位置只有放在这里,下面查询汇算物料计划才能包含在内
        materialScheduleRepository.save(schedule);
        var allSchedules = materialScheduleRepository.findByPlanId(plan.getId());
        plan.updateQuantity(allSchedules);
        materialPlanRepository.save(plan);

        this.pendingPurchase(plan);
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

    public void signupContract(MaterialSchedule schedule, PurchaseContract contract) {
        var scheduleStatus = switch (contract.getStatus()) {
            case DRAFT, REVOKED, REVIEW, REFUSE -> MaterialScheduleStatus.CONTRACT_DRAFT;
            case EFFECTIVE -> MaterialScheduleStatus.CONTRACT_EFFECTIVE;
        };
        schedule.signupContract(contract.getId());
        schedule.setStatus(scheduleStatus);
        materialScheduleRepository.save(schedule);

        var plan = schedule.getPlan();

        var allSchedules = materialScheduleRepository.findByPlanId(plan.getId());
        plan.updateQuantity(allSchedules);
        materialPlanRepository.save(plan);

    }

    public void completePurchase(MaterialPlan plan) {
        plan.completePurchase();
        materialPlanRepository.save(plan);

        if (null != plan.getBulkMaterialId()) {
            var plans = materialPlanRepository.findByBulkMaterialId(plan.getBulkMaterialId());
            var allCompleted = plans.stream().allMatch(MaterialPlan::isCompleted);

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

    public void createTransfer(MaterialTransfer transfer) {
        var plan = transfer.getPlan();
        //必须先执行,否则下面的allTransfers查询不到
         materialTransferRepository.save(transfer);
        var allTransfers = materialTransferRepository.findByPlanId(plan.getId());
        plan.updateTransferQuantity(allTransfers);
        materialPlanRepository.save(plan);

        this.pendingPurchase(plan);
    }

    public void deleteTransfer(MaterialTransfer transfer) {
        var plan = transfer.getPlan();
        materialTransferRepository.delete(transfer);

        var allTransfers = materialTransferRepository.findByPlanId(plan.getId());
        plan.updateTransferQuantity(allTransfers);
        materialPlanRepository.save(plan);

        if (plan.isEmpty()) {
            removeInvalidMaterialPlan(plan);
            return;
        }

        this.pendingPurchase(plan);
    }

    private Optional<MaterialPlanItem> createPlanItem(BulkMaterial bulkMaterial, BulkOrderItem bulkOrderItem) {
        if (!bulkMaterial.canGenerateMaterialPlan()) {
            return Optional.empty();
        }
        return this.getActuallyMaterial(bulkMaterial, bulkOrderItem).map(actuallyMaterial -> {
            var orderQuantity = bulkOrderItem.getTotalQuantity();
            if (orderQuantity == null || orderQuantity <= 0) {
                return null;
            }

            var materialConsumption = actuallyMaterial.consumption();
            var demandQty = materialConsumption.multiply(BigDecimal.valueOf(orderQuantity));
            if (demandQty.compareTo(BigDecimal.ZERO) <= 0) {
                return null;
            }

            return MaterialPlanItem
                .create(actuallyMaterial.material(), demandQty)
                .setBulkOrderItemId(bulkOrderItem.getId())
                .setConsumption(materialConsumption);
        });
    }

    public Optional<ActuallyMaterial> getActuallyMaterial(BulkMaterial bulkMaterial, BulkOrderItem bulkOrderItem) {
        var bom = bulkMaterial.getBom();
        Material material;

        if (bulkMaterial.isSkuBased()) {
            var itemSku = bom.createSku(bulkOrderItem);
            if (itemSku.isEmpty()) {
                return Optional.empty();
            }
            var materialId = bulkMaterial.getMaterialBySku(itemSku.getCode());
            if (materialId.isEmpty()) {
                return Optional.empty();
            }
            material = materialRepository.require(materialId.get());
        } else {
            material = bulkMaterial.getMaterial();
        }

        if (material == null){
            return Optional.empty();
        }

        var materialConsumption = bulkMaterial.getConsumptionBy(bulkOrderItem.getSize());

        var actuallyMaterial = new ActuallyMaterial(material, materialConsumption);
        return Optional.of(actuallyMaterial);
    }

    private MaterialPlanItem createPlanItem(MaterialPreparationItem item) {
        if (item.getMaterial() == null) {
            return null;
        }
        var demandQty = item.getQuantity();
        if (demandQty == null || demandQty.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        var material = item.getMaterial();
        return MaterialPlanItem
            .create(material, demandQty);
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

    public record ActuallyMaterial(Material material, BigDecimal consumption) {

    }

}
