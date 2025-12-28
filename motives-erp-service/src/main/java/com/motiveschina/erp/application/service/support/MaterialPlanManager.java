package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.order.SalesOrder;
import com.motiveschina.erp.domain.order.SalesOrderItem;
import com.motiveschina.erp.domain.order.SalesOrderMaterial;
import com.motiveschina.erp.domain.order.SalesOrderMaterialRepository;
import com.motiveschina.erp.domain.plan.material.*;
import com.motiveschina.erp.domain.purchase.PurchaseContract;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
    private final SalesOrderMaterialRepository salesOrderMaterialRepository;

    public void planFor(SalesOrderMaterial soMaterial, List<SalesOrder> orders) {
        orders.stream()
            .filter(SalesOrder::isEffective)
            .forEach(order -> planFor(soMaterial, order));
    }

    private void planFor(SalesOrderMaterial soMaterial, SalesOrder order) {
        var material = materialRepository.require(soMaterial.getMaterialId());
        var customer = soMaterial.getPlan().getCustomer();

        var items = new ArrayList<MaterialPlanItem>();
        if (soMaterial.isReadyForMrp()) {
            order.getItems().stream()
                .map(item -> createPlanItem(soMaterial, item))
                .filter(Objects::nonNull)
                .filter(item -> item.getQuantity().getDemandQty().compareTo(BigDecimal.ZERO) > 0)
                .forEach(items::add);
        }

        var plan = materialPlanRepository
            .findBySalesOrderIdAndSalesOrderMaterialId(order.getId(), soMaterial.getId())
            .orElseGet(MaterialPlan::empty)
            .withMaterial(material)
            .withSalesOrder(order.getId(), soMaterial.getId(), customer, soMaterial.getStyleNo())
            .mergeItems(items);

        if (plan.isEmpty()) {
            materialPlanRepository.delete(plan);
        } else {
            materialPlanRepository.save(plan);
        }
    }

    private MaterialPlanItem createPlanItem(SalesOrderMaterial soMaterial, SalesOrderItem salesOrderItem) {
        var orderQuantity = salesOrderItem.getTotalQuantity();
        if (orderQuantity == null || orderQuantity <= 0) {
            return null;
        }
        var materialColor = soMaterial.getMaterialColorBy(salesOrderItem).orElse(null);
        var materialSize = soMaterial.getMaterialSizeBy(salesOrderItem).orElse(null);
        var materialConsumption = soMaterial.getConsumptionBy(salesOrderItem);
        var materialLossRate = soMaterial.getLossRate() != null ? soMaterial.getLossRate() : BigDecimal.ZERO;
        var materialConfig = MaterialConfig.of(materialColor, materialSize, materialConsumption, materialLossRate);
        var demandQty = calculateDemandQuantity(orderQuantity, materialConsumption, materialLossRate);
        if (demandQty.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        var material = materialRepository.require(soMaterial.getMaterialId());
        return MaterialPlanItem.of(demandQty, materialConfig)
            .forSalesOrderItem(salesOrderItem.getId())
            .withMaterialCategory(material.getCategory());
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

        var soMaterial = salesOrderMaterialRepository.require(plan.getSalesOrderMaterialId());
        soMaterial.completePurchase();
        salesOrderMaterialRepository.save(soMaterial);
    }

    public void pendingPurchase(MaterialPlan plan) {
        plan.pendingPurchase();
        materialPlanRepository.save(plan);

        var soMaterial = salesOrderMaterialRepository.require(plan.getSalesOrderMaterialId());
        var scheduleCount = materialScheduleRepository.countBySalesOrderMaterialId(plan.getSalesOrderMaterialId());
        soMaterial.pendingPurchase(scheduleCount);
        salesOrderMaterialRepository.save(soMaterial);
    }

    public void contract(PurchaseContract contract) {
        if (contract.getItems() == null || contract.getItems().isEmpty()) {
            return;
        }
        var contractId = contract.getId();
        var contractNo = contract.getNo() != null ? contract.getNo().toString() : null;
        for (var item : contract.getItems()) {
            var scheduleId = item.getScheduleId();
            if (scheduleId == null) {
                continue;
            }
            var schedule = materialScheduleRepository.require(scheduleId);
            if (schedule.getContracted()) {
                continue;
            }
            schedule.signContract(contractId, contractNo);
            materialScheduleRepository.save(schedule);
        }
    }

    public void revokeContract(PurchaseContract contract) {
        if (contract.getItems() == null || contract.getItems().isEmpty()) {
            return;
        }
        for (var item : contract.getItems()) {
            var scheduleId = item.getScheduleId();
            if (scheduleId == null) {
                continue;
            }
            var schedule = materialScheduleRepository.require(scheduleId);
            if (!schedule.getId().equals(item.getScheduleId())) {
                continue;
            }
            schedule.releaseContract();
            materialScheduleRepository.save(schedule);
        }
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
