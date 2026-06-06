package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.FeeAllocationMethod;
import com.motiveschina.erp.domain.core.model.Money;
import com.motiveschina.erp.domain.shipment.exp.*;
import com.motiveschina.erp.domain.shipment.exp.MaterialShipment;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBooking;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFeeAllocation;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFeeAllocationRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFee;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFeeRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderRepository;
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
 * 订舱单费用分摊器
 *
 * 触发场景：订舱单点击"费用分摊"按钮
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
    private final ShipmentOrderRepository shipmentOrderRepository;
    private final ExportOrderRepository exportOrderRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialShipmentRepository materialShipmentRepository;
    private final ExchangeRateRepository exchangeRateRepository;

    @Transactional(rollbackFor = Exception.class)
    public void allocate(ShipmentBooking booking) {
        var fees = shipmentFeeRepository.findByBookingId(booking.getId());

        if (fees == null || fees.isEmpty()) {
            clearAllShippingCosts(booking);
            return;
        }

        var shipmentOrders = shipmentOrderRepository.findByBookingId(booking.getId());
        if (shipmentOrders.isEmpty()) return;

        var method = booking.getFeeAllocationMethod();

        for (var shipmentOrder : shipmentOrders) {
            feeAllocationRepository.deleteByShipmentOrderId(shipmentOrder.getId());

            // 1. 通过 ExportOrder 查询并分摊（完整路径）
            List<Long> allocatedBulkIds = new ArrayList<>();
            List<Long> allocatedMaterialIds = new ArrayList<>();
            
            var exportOrders = exportOrderRepository.findByShipmentOrderId(shipmentOrder.getId());
            for (var exportOrder : exportOrders) {
                List<BulkShipment> bulkShipments = bulkShipmentRepository.findByExportOrderId(exportOrder.getId());
                List<MaterialShipment> materialShipments = materialShipmentRepository.findByExportOrderId(exportOrder.getId());

                if (!bulkShipments.isEmpty()) {
                    allocateForBulkShipments(shipmentOrder.getId(), fees, bulkShipments, method);
                    allocatedBulkIds.addAll(bulkShipments.stream().map(BulkShipment::getId).toList());
                }
                if (!materialShipments.isEmpty()) {
                    allocateForMaterialShipments(shipmentOrder.getId(), fees, materialShipments, method);
                    allocatedMaterialIds.addAll(materialShipments.stream().map(MaterialShipment::getId).toList());
                }
            }

            // 2. 直接通过 ShipmentOrder 查询并分摊（直接路径）
            // 过滤掉已分摊的，避免重复
            List<BulkShipment> directBulkShipments = bulkShipmentRepository.findByShipmentOrderId(shipmentOrder.getId());
            var unallocatedBulkShipments = directBulkShipments.stream()
                .filter(b -> !allocatedBulkIds.contains(b.getId()))
                .toList();
            
            if (!unallocatedBulkShipments.isEmpty()) {
                allocateForBulkShipments(shipmentOrder.getId(), fees, unallocatedBulkShipments, method);
            }

            List<MaterialShipment> directMaterialShipments = materialShipmentRepository.findByShipmentOrderId(shipmentOrder.getId());
            var unallocatedMaterialShipments = directMaterialShipments.stream()
                .filter(m -> !allocatedMaterialIds.contains(m.getId()))
                .toList();
            
            if (!unallocatedMaterialShipments.isEmpty()) {
                allocateForMaterialShipments(shipmentOrder.getId(), fees, unallocatedMaterialShipments, method);
            }
        }
    }

    private void allocateForBulkShipments(
            Long shipmentOrderId,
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
                allocation.setShipmentOrderId(shipmentOrderId);
                allocation.setShipmentFee(fee);
                allocation.setShipmentFeeId(fee.getId());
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

    private void allocateForMaterialShipments(
            Long shipmentOrderId,
            List<ShipmentFee> fees,
            List<MaterialShipment> shipments,
            FeeAllocationMethod method) {
        var weights = shipments.stream()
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
                allocation.setShipmentOrderId(shipmentOrderId);
                allocation.setShipmentFee(fee);
                allocation.setShipmentFeeId(fee.getId());
                allocation.setMaterialShipment(shipment);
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
            shipment.setAllocatedShippingCost(cost);
            shipment.setAllocatedShippingCostUsd(costUsd);
        }
        materialShipmentRepository.saveAll(shipments);
    }

    private void clearAllShippingCosts(ShipmentBooking booking) {
        var shipmentOrders = shipmentOrderRepository.findByBookingId(booking.getId());
        for (var shipmentOrder : shipmentOrders) {
            // 1. 通过 ExportOrder 清理（完整路径）
            var exportOrders = exportOrderRepository.findByShipmentOrderId(shipmentOrder.getId());
            for (var exportOrder : exportOrders) {
                var bulkShipments = bulkShipmentRepository.findByExportOrderId(exportOrder.getId());
                for (var shipment : bulkShipments) {
                    shipment.setShippingCost(BigDecimal.ZERO);
                    shipment.setShippingCostUsd(BigDecimal.ZERO);
                }
                bulkShipmentRepository.saveAll(bulkShipments);

                var materialShipments = materialShipmentRepository.findByExportOrderId(exportOrder.getId());
                for (var shipment : materialShipments) {
                    shipment.setAllocatedShippingCost(BigDecimal.ZERO);
                    shipment.setAllocatedShippingCostUsd(BigDecimal.ZERO);
                }
                materialShipmentRepository.saveAll(materialShipments);
            }

            // 2. 直接通过 ShipmentOrder 清理（直接路径）
            var directBulkShipments = bulkShipmentRepository.findByShipmentOrderId(shipmentOrder.getId());
            for (var shipment : directBulkShipments) {
                shipment.setShippingCost(BigDecimal.ZERO);
                shipment.setShippingCostUsd(BigDecimal.ZERO);
            }
            bulkShipmentRepository.saveAll(directBulkShipments);

            var directMaterialShipments = materialShipmentRepository.findByShipmentOrderId(shipmentOrder.getId());
            for (var shipment : directMaterialShipments) {
                shipment.setAllocatedShippingCost(BigDecimal.ZERO);
                shipment.setAllocatedShippingCostUsd(BigDecimal.ZERO);
            }
            materialShipmentRepository.saveAll(directMaterialShipments);

            feeAllocationRepository.deleteByShipmentOrderId(shipmentOrder.getId());
        }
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

    private BigDecimal getMaterialAllocationWeight(MaterialShipment export, FeeAllocationMethod method) {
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
