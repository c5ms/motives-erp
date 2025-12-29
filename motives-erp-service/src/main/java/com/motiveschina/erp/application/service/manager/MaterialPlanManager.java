package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.common.material.SupplierMaterialPrice;
import com.motiveschina.erp.domain.common.material.SupplierMaterialRepository;
import com.motiveschina.erp.domain.order.BulkMaterial;
import com.motiveschina.erp.domain.order.BulkMaterialRepository;
import com.motiveschina.erp.domain.order.BulkOrder;
import com.motiveschina.erp.domain.order.BulkOrderItem;
import com.motiveschina.erp.domain.plan.material.*;
import com.motiveschina.erp.domain.purchase.PurchaseContract;
import com.motiveschina.erp.domain.purchase.PurchaseContractStatus;
import com.motiveschina.erp.domain.purchase.PurchaseContractSummary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialPlanManager {

    private final MaterialRepository materialRepository;
    private final MaterialPlanRepository materialPlanRepository;
    private final MaterialScheduleRepository materialScheduleRepository;
    private final BulkMaterialRepository bulkMaterialRepository;

    public void planFor(BulkMaterial bulkMaterial, List<BulkOrder> orders) {
        orders.stream()
            .filter(BulkOrder::isEffective)
            .forEach(order -> planFor(bulkMaterial, order));
    }

    private void planFor(BulkMaterial bulkMaterial, BulkOrder order) {
        var material = materialRepository.require(bulkMaterial.getMaterialId());
        var customer = bulkMaterial.getPlan().getCustomer();

        var items = new ArrayList<MaterialPlanItem>();
        if (bulkMaterial.isReadyForMrp()) {
            order.getItems().stream()
                .map(item -> createPlanItem(bulkMaterial, item))
                .filter(Objects::nonNull)
                .filter(item -> item.getQuantity().getDemandQty().compareTo(BigDecimal.ZERO) > 0)
                .forEach(items::add);
        }

        var plan = materialPlanRepository
            .findByBulkOrderIdAndBulkMaterialId(order.getId(), bulkMaterial.getId())
            .orElseGet(MaterialPlan::empty)
            .withMaterial(material)
            .withBulkOrder(order.getId(), bulkMaterial.getId(), customer, bulkMaterial.getStyleNo())
            .mergeItems(items);

        if (plan.isEmpty()) {
            materialPlanRepository.delete(plan);
        } else {
            materialPlanRepository.save(plan);
        }
    }

    private MaterialPlanItem createPlanItem(BulkMaterial bulkMaterial, BulkOrderItem bulkOrderItem) {
        var orderQuantity = bulkOrderItem.getTotalQuantity();
        if (orderQuantity == null || orderQuantity <= 0) {
            return null;
        }
        var materialColor = bulkMaterial.getMaterialColorBy(bulkOrderItem).orElse(null);
        var materialSize = bulkMaterial.getMaterialSizeBy(bulkOrderItem).orElse(null);
        var materialConsumption = bulkMaterial.getConsumptionBy(bulkOrderItem);
        var materialLossRate = bulkMaterial.getLossRate() != null ? bulkMaterial.getLossRate() : BigDecimal.ZERO;
        var materialConfig = MaterialConfig.of(materialColor, materialSize, materialConsumption, materialLossRate);
        var demandQty = calculateDemandQuantity(orderQuantity, materialConsumption, materialLossRate);
        if (demandQty.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        var material = materialRepository.require(bulkMaterial.getMaterialId());
        return MaterialPlanItem
            .of(material, materialConfig, demandQty)
            .withBulkOrderItemId(bulkOrderItem.getId());
    }

    public void schedule(MaterialSchedule schedule) {
        materialScheduleRepository.save(schedule);
        var plan = schedule.getPlan();

        var allSchedules = materialScheduleRepository.findByPlanId(plan.getId());
        plan.updateScheduleProgress(allSchedules);
        materialPlanRepository.save(plan);

        this.pendingPurchase(plan);
    }

    public void deleteSchedule(MaterialSchedule schedule) {
        var plan = schedule.getPlan();
        materialScheduleRepository.delete(schedule);
        var allSchedules = materialScheduleRepository.findByPlanId(plan.getId());
        plan.updateScheduleProgress(allSchedules);
        materialPlanRepository.save(plan);

        this.pendingPurchase(plan);
    }

    public void completePurchase(MaterialPlan plan) {
        plan.completePurchase();
        materialPlanRepository.save(plan);

        var bomMaterial = bulkMaterialRepository.require(plan.getBulkMaterialId());
        bomMaterial.completePurchase();
        bulkMaterialRepository.save(bomMaterial);
    }

    public void pendingPurchase(MaterialPlan plan) {
        plan.pendingPurchase();
        materialPlanRepository.save(plan);

        var bomMaterial = bulkMaterialRepository.require(plan.getBulkMaterialId());
        var scheduleCount = materialScheduleRepository.countByBulkMaterialId(plan.getBulkMaterialId());
        bomMaterial.pendingPurchase(scheduleCount);
        bulkMaterialRepository.save(bomMaterial);
    }

    private BigDecimal calculateDemandQuantity(Integer orderQuantity, BigDecimal consumption, BigDecimal lossRate) {
        if (consumption == null || consumption.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        var lossRateDecimal = lossRate != null ? lossRate.divide(BigDecimal.valueOf(100), RoundingMode.HALF_UP) : BigDecimal.ZERO;
        var baseQty = BigDecimal.valueOf(orderQuantity).multiply(consumption);
        var lossQty = BigDecimal.valueOf(orderQuantity).multiply(consumption).multiply(lossRateDecimal);
        return baseQty.add(lossQty);
    }

}
