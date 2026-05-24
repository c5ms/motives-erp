package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.FeeAllocationMethod;
import com.motiveschina.erp.domain.core.model.Money;
import com.motiveschina.erp.domain.shipment.exp.BulkShipment;
import com.motiveschina.erp.domain.shipment.exp.BulkShipmentRepository;
import com.motiveschina.erp.domain.shipment.exp.ExportOrder;
import com.motiveschina.erp.domain.shipment.exp.ExportOrderRepository;
import com.motiveschina.erp.domain.shipment.exp.MaterialExport;
import com.motiveschina.erp.domain.shipment.exp.MaterialExportRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFeeAllocation;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFeeAllocationRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFee;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFeeRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRate;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 出货单费用分摊器
 *
 * 触发场景：出口单点击"费用分摊"按钮
 *
 * 分摊规则：
 * - 按 feeAllocationMethod 计算权重
 * - 分摊金额 = 费用金额 × (明细权重 / 总权重)
 * - 最后一条明细 = 费用金额 - 已分摊金额（避免精度误差）
 */
@Component
@RequiredArgsConstructor
public class ShipmentFeeAllocator {

    private final ShipmentFeeRepository shipmentFeeRepository;
    private final ShipmentFeeAllocationRepository feeAllocationRepository;
    private final ExportOrderRepository exportOrderRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialExportRepository materialExportRepository;
    private final ExchangeRateRepository exchangeRateRepository;

    @Transactional(rollbackFor = Exception.class)
    public void allocate(ShipmentOrder shipmentOrder) {
        var fees = shipmentFeeRepository.findByShipmentOrderId(shipmentOrder.getId());

        if (fees == null || fees.isEmpty()) {
            clearShippingCosts(shipmentOrder.getId());
            return;
        }

        feeAllocationRepository.deleteByShipmentOrderId(shipmentOrder.getId());

        var exportOrders = exportOrderRepository.findByShipmentOrderId(shipmentOrder.getId());
        if (exportOrders.isEmpty()) return;

        List<BulkShipment> bulkShipments = collectBulkShipments(exportOrders);
        List<MaterialExport> materialExports = collectMaterialExports(exportOrders);

        var method = shipmentOrder.getFeeAllocationMethod();
        if (!bulkShipments.isEmpty()) {
            allocateForBulkShipments(shipmentOrder, fees, bulkShipments, method);
        }
        if (!materialExports.isEmpty()) {
            allocateForMaterialExports(shipmentOrder, fees, materialExports, method);
        }
    }

    private void allocateForBulkShipments(
            ShipmentOrder shipmentOrder,
            List<ShipmentFee> fees,
            List<BulkShipment> shipments,
            FeeAllocationMethod method) {
        var weights = shipments.stream()
            .map(s -> getBulkAllocationWeight(s, method))
            .toList();
        BigDecimal totalWeight = weights.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalWeight.compareTo(BigDecimal.ZERO) == 0) return;

        var usdRate = getUsdRate();

        Map<Long, BigDecimal> costMap = new HashMap<>();
        Map<Long, BigDecimal> costUsdMap = new HashMap<>();
        List<ShipmentFeeAllocation> allocations = new ArrayList<>();

        for (var fee : fees) {
            if (fee.getExpectedAmount() == null || fee.getExpectedAmount().compareTo(BigDecimal.ZERO) == 0) continue;

            BigDecimal allocated = BigDecimal.ZERO;
            for (int i = 0; i < shipments.size(); i++) {
                var shipment = shipments.get(i);
                var weight = weights.get(i);

                BigDecimal share;
                if (i == shipments.size() - 1) {
                    share = fee.getExpectedAmount().subtract(allocated).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                } else {
                    share = fee.getExpectedAmount().multiply(weight)
                        .divide(totalWeight, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                    allocated = allocated.add(share);
                }

                var allocation = new ShipmentFeeAllocation();
                allocation.setShipmentOrder(shipmentOrder);
                allocation.setShipmentFee(fee);
                allocation.setBulkShipment(shipment);
                allocation.setCurrency(fee.getCurrency());
                allocation.setAllocatedAmount(share);
                allocations.add(allocation);

                costMap.merge(shipment.getId(), share, BigDecimal::add);

                if (Money.isUsd(fee.getCurrency())) {
                    costUsdMap.merge(shipment.getId(), share, BigDecimal::add);
                } else if (usdRate != null && usdRate.compareTo(BigDecimal.ZERO) > 0) {
                    var shareUsd = share.divide(usdRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                    costUsdMap.merge(shipment.getId(), shareUsd, BigDecimal::add);
                }
            }
        }

        feeAllocationRepository.saveAll(allocations);

        for (var shipment : shipments) {
            var cost = costMap.getOrDefault(shipment.getId(), BigDecimal.ZERO);
            var costUsd = costUsdMap.getOrDefault(shipment.getId(), BigDecimal.ZERO);
            shipment.setShippingCost(cost);
            shipment.setShippingCostUsd(costUsd);
        }
        bulkShipmentRepository.saveAll(shipments);
    }

    private void allocateForMaterialExports(
            ShipmentOrder shipmentOrder,
            List<ShipmentFee> fees,
            List<MaterialExport> exports,
            FeeAllocationMethod method) {
        var weights = exports.stream()
            .map(e -> getMaterialAllocationWeight(e, method))
            .toList();
        BigDecimal totalWeight = weights.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalWeight.compareTo(BigDecimal.ZERO) == 0) return;

        var usdRate = getUsdRate();

        Map<Long, BigDecimal> costMap = new HashMap<>();
        Map<Long, BigDecimal> costUsdMap = new HashMap<>();
        List<ShipmentFeeAllocation> allocations = new ArrayList<>();

        for (var fee : fees) {
            if (fee.getExpectedAmount() == null || fee.getExpectedAmount().compareTo(BigDecimal.ZERO) == 0) continue;

            BigDecimal allocated = BigDecimal.ZERO;
            for (int i = 0; i < exports.size(); i++) {
                var export = exports.get(i);
                var weight = weights.get(i);

                BigDecimal share;
                if (i == exports.size() - 1) {
                    share = fee.getExpectedAmount().subtract(allocated).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                } else {
                    share = fee.getExpectedAmount().multiply(weight)
                        .divide(totalWeight, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                    allocated = allocated.add(share);
                }

                var allocation = new ShipmentFeeAllocation();
                allocation.setShipmentOrder(shipmentOrder);
                allocation.setShipmentFee(fee);
                allocation.setMaterialExport(export);
                allocation.setCurrency(fee.getCurrency());
                allocation.setAllocatedAmount(share);
                allocations.add(allocation);

                costMap.merge(export.getId(), share, BigDecimal::add);

                if (Money.isUsd(fee.getCurrency())) {
                    costUsdMap.merge(export.getId(), share, BigDecimal::add);
                } else if (usdRate != null && usdRate.compareTo(BigDecimal.ZERO) > 0) {
                    var shareUsd = share.divide(usdRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                    costUsdMap.merge(export.getId(), shareUsd, BigDecimal::add);
                }
            }
        }

        feeAllocationRepository.saveAll(allocations);

        for (var export : exports) {
            var cost = costMap.getOrDefault(export.getId(), BigDecimal.ZERO);
            var costUsd = costUsdMap.getOrDefault(export.getId(), BigDecimal.ZERO);
            export.setAllocatedShippingCost(cost);
            export.setAllocatedShippingCostUsd(costUsd);
        }
        materialExportRepository.saveAll(exports);
    }

    private void clearShippingCosts(Long shipmentOrderId) {
        var exportOrders = exportOrderRepository.findByShipmentOrderId(shipmentOrderId);
        if (exportOrders.isEmpty()) return;

        var bulkShipments = collectBulkShipments(exportOrders);
        for (var shipment : bulkShipments) {
            shipment.setShippingCost(BigDecimal.ZERO);
            shipment.setShippingCostUsd(BigDecimal.ZERO);
        }
        bulkShipmentRepository.saveAll(bulkShipments);

        var materialExports = collectMaterialExports(exportOrders);
        for (var export : materialExports) {
            export.setAllocatedShippingCost(BigDecimal.ZERO);
            export.setAllocatedShippingCostUsd(BigDecimal.ZERO);
        }
        materialExportRepository.saveAll(materialExports);
    }

    private List<BulkShipment> collectBulkShipments(List<ExportOrder> exportOrders) {
        List<BulkShipment> result = new ArrayList<>();
        for (var order : exportOrders) {
            result.addAll(bulkShipmentRepository.findByExportOrderId(order.getId()));
        }
        return result;
    }

    private List<MaterialExport> collectMaterialExports(List<ExportOrder> exportOrders) {
        List<MaterialExport> result = new ArrayList<>();
        for (var order : exportOrders) {
            result.addAll(materialExportRepository.findByExportOrderId(order.getId()));
        }
        return result;
    }

    private BigDecimal getUsdRate() {
        YearMonth ym = YearMonth.now();
        var usdRateOpt = exchangeRateRepository.findByYearAndMonthAndCurrency(ym.getYear(), ym.getMonthValue(), Money.USD);
        return usdRateOpt.map(ExchangeRate::getRate).orElse(null);
    }

    private BigDecimal getBulkAllocationWeight(BulkShipment shipment, FeeAllocationMethod method) {
        return switch (method) {
            case QUANTITY -> shipment.getShipQuantity() != null
                ? BigDecimal.valueOf(shipment.getShipQuantity()) : BigDecimal.ZERO;
            case GROSS_WEIGHT -> shipment.getTotalGrossWeight() != null
                ? shipment.getTotalGrossWeight() : BigDecimal.ZERO;
            case NET_WEIGHT -> shipment.getTotalNetWeight() != null
                ? shipment.getTotalNetWeight() : BigDecimal.ZERO;
            case VOLUME -> shipment.getTotalVolume() != null
                ? shipment.getTotalVolume() : BigDecimal.ZERO;
            case VALUE -> shipment.getTotalAmount() != null
                ? shipment.getTotalAmount() : BigDecimal.ZERO;
        };
    }

    private BigDecimal getMaterialAllocationWeight(MaterialExport export, FeeAllocationMethod method) {
        return switch (method) {
            case QUANTITY -> export.getExportQuantity() != null
                ? export.getExportQuantity() : BigDecimal.ZERO;
            case GROSS_WEIGHT -> export.getTotalGrossWeight() != null
                ? export.getTotalGrossWeight() : BigDecimal.ZERO;
            case NET_WEIGHT -> export.getTotalNetWeight() != null
                ? export.getTotalNetWeight() : BigDecimal.ZERO;
            case VOLUME -> export.getTotalVolume() != null
                ? export.getTotalVolume() : BigDecimal.ZERO;
            case VALUE -> export.getTotalAmount() != null
                ? export.getTotalAmount() : BigDecimal.ZERO;
        };
    }
}
