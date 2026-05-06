package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.application.manager.PriceCalculator;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.FeeAllocationMethod;
import com.motiveschina.erp.domain.core.model.Money;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFee;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFeeAllocation;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFeeAllocationRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import com.motiveschina.erp.domain.sys.exchange.MonthlyExchangeRate;
import com.motiveschina.erp.domain.sys.exchange.MonthlyExchangeRateRepository;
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
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class DeliveryBookingFeeAllocator {

    private final DeliveryBookingFeeAllocationRepository feeAllocationRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialShipmentRepository materialShipmentRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final MonthlyExchangeRateRepository monthlyExchangeRateRepository;
    private final PriceCalculator priceCalculator;

    @Transactional(rollbackFor = Exception.class)
    public void allocateForBulkShipments(DeliveryBooking booking) {
        var shipments = bulkShipmentRepository.findByDeliveryBookingId(booking.getId());
        if (shipments.isEmpty()) return;

        var fees = booking.getFees();

        // 规则：费用预计为空时，清除出运明细的分摊费用字段并重新计算成本单价
        if (fees == null || fees.isEmpty()) {
            for (var shipment : shipments) {
                shipment.setShippingCost(BigDecimal.ZERO);
                shipment.setShippingCostUsd(BigDecimal.ZERO);
                priceCalculator.calculateBulkShipmentPricesWithStoredCostRate(shipment);
            }
            bulkShipmentRepository.saveAll(shipments);
            return;
        }

        var method = booking.getFeeAllocationMethod();
        var weights = shipments.stream()
            .map(s -> getBulkAllocationWeight(s, method))
            .toList();

        BigDecimal totalWeight = weights.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalWeight.compareTo(BigDecimal.ZERO) == 0) return;

        // 规则：获取当月汇率用于美元转换
        YearMonth ym = YearMonth.now();
        var usdRateOpt = monthlyExchangeRateRepository.findByYearAndMonthAndCurrency(ym.getYear(), ym.getMonthValue(), Money.USD);
        BigDecimal usdRate = usdRateOpt.map(MonthlyExchangeRate::getRate).orElse(null);

        // 规则：费用分摊确认后，按出运明细汇总分摊费用
        // 公式：分摊费用（原币）= Σ(fee.expectedAmount × 权重 / 总权重)，按出运明细汇总
        // 公式：分摊费用（美元）= 分摊费用（原币）÷ 汇率（若原币为美元则直接使用原金额）
        Map<Long, BigDecimal> shipmentCostMap = new HashMap<>();
        Map<Long, BigDecimal> shipmentCostUsdMap = new HashMap<>();
        List<DeliveryBookingFeeAllocation> allocationsToSave = new ArrayList<>();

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

                // 创建分摊记录（批量保存）
                var allocation = new DeliveryBookingFeeAllocation();
                allocation.setDeliveryBooking(booking);
                allocation.setDeliveryBookingFee(fee);
                allocation.setBulkShipment(shipment);
                allocation.setCurrency(fee.getCurrency());
                allocation.setAllocatedAmount(share);
                allocationsToSave.add(allocation);

                // 汇总原币金额到出运明细
                shipmentCostMap.merge(shipment.getId(), share, BigDecimal::add);

                // 转换为美元金额
                BigDecimal shareUsd;
                if (Money.isUsd(fee.getCurrency())) {
                    shareUsd = share;
                    shipmentCostUsdMap.merge(shipment.getId(), shareUsd, BigDecimal::add);
                } else if (usdRate != null && usdRate.compareTo(BigDecimal.ZERO) > 0) {
                    shareUsd = share.divide(usdRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                    shipmentCostUsdMap.merge(shipment.getId(), shareUsd, BigDecimal::add);
                }
                // 规则：汇率不可用时跳过美元金额汇总，原币金额正常汇总
            }
        }

        // 批量保存分摊记录
        feeAllocationRepository.saveAll(allocationsToSave);

        // 规则：写入出运明细的分摊费用字段，并使用已存储的成本率计算成本单价
        for (var shipment : shipments) {
            var cost = shipmentCostMap.getOrDefault(shipment.getId(), BigDecimal.ZERO);
            var costUsd = shipmentCostUsdMap.getOrDefault(shipment.getId(), BigDecimal.ZERO);
            shipment.setShippingCost(cost);
            shipment.setShippingCostUsd(costUsd);
            priceCalculator.calculateBulkShipmentPricesWithStoredCostRate(shipment);
        }
        bulkShipmentRepository.saveAll(shipments);
    }

    @Transactional(rollbackFor = Exception.class)
    public void allocateForMaterialShipments(DeliveryBooking booking) {
        var requestIds = deliveryRequestRepository.findByDeliveryBookingId(booking.getId())
            .stream().map(DeliveryRequest::getId).filter(Objects::nonNull).toList();
        if (requestIds.isEmpty()) return;

        var shipments = materialShipmentRepository.findByDeliveryRequestIdIn(requestIds);
        if (shipments.isEmpty()) return;

        var fees = booking.getFees();

        // 规则：费用预计为空时，清除出运明细的分摊费用字段并重新计算成本单价
        if (fees == null || fees.isEmpty()) {
            for (var shipment : shipments) {
                shipment.setAllocatedShippingCost(null);
                shipment.setAllocatedShippingCostUsd(null);
                priceCalculator.calculateMaterialPurchaseShipmentPricesWithStoredCostRate(shipment);
            }
            materialShipmentRepository.saveAll(shipments);
            return;
        }

        var method = booking.getFeeAllocationMethod();
        var weights = shipments.stream()
            .map(s -> getMaterialAllocationWeight(s, method))
            .toList();

        BigDecimal totalWeight = weights.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalWeight.compareTo(BigDecimal.ZERO) == 0) return;

        // 规则：获取当月汇率用于美元转换
        YearMonth ym = YearMonth.now();
        var usdRateOpt = monthlyExchangeRateRepository.findByYearAndMonthAndCurrency(ym.getYear(), ym.getMonthValue(), Money.USD);
        BigDecimal usdRate = usdRateOpt.map(MonthlyExchangeRate::getRate).orElse(null);

        // 规则：费用分摊确认后，按出运明细汇总分摊费用
        // 公式：分摊费用（原币）= Σ(fee.expectedAmount × 权重 / 总权重)，按出运明细汇总
        // 公式：分摊费用（美元）= 分摊费用（原币）÷ 汇率（若原币为美元则直接使用原金额）
        Map<Long, BigDecimal> shipmentCostMap = new HashMap<>();
        Map<Long, BigDecimal> shipmentCostUsdMap = new HashMap<>();
        List<DeliveryBookingFeeAllocation> allocationsToSave = new ArrayList<>();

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

                // 创建分摊记录（批量保存）
                var allocation = new DeliveryBookingFeeAllocation();
                allocation.setDeliveryBooking(booking);
                allocation.setDeliveryBookingFee(fee);
                allocation.setMaterialShipment(shipment);
                allocation.setCurrency(fee.getCurrency());
                allocation.setAllocatedAmount(share);
                allocationsToSave.add(allocation);

                // 汇总原币金额到出运明细
                shipmentCostMap.merge(shipment.getId(), share, BigDecimal::add);

                // 转换为美元金额
                BigDecimal shareUsd;
                if (Money.isUsd(fee.getCurrency())) {
                    shareUsd = share;
                    shipmentCostUsdMap.merge(shipment.getId(), shareUsd, BigDecimal::add);
                } else if (usdRate != null && usdRate.compareTo(BigDecimal.ZERO) > 0) {
                    shareUsd = share.divide(usdRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                    shipmentCostUsdMap.merge(shipment.getId(), shareUsd, BigDecimal::add);
                }
                // 规则：汇率不可用时跳过美元金额汇总，原币金额正常汇总
            }
        }

        // 批量保存分摊记录
        feeAllocationRepository.saveAll(allocationsToSave);

        // 规则：写入出运明细的分摊费用字段，并使用已存储的成本率计算成本单价
        for (var shipment : shipments) {
            var cost = shipmentCostMap.getOrDefault(shipment.getId(), BigDecimal.ZERO);
            var costUsd = shipmentCostUsdMap.getOrDefault(shipment.getId(), BigDecimal.ZERO);
            shipment.setAllocatedShippingCost(cost);
            shipment.setAllocatedShippingCostUsd(costUsd);
            priceCalculator.calculateMaterialPurchaseShipmentPricesWithStoredCostRate(shipment);
        }
        materialShipmentRepository.saveAll(shipments);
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
            default -> BigDecimal.ZERO;
        };
    }

    private BigDecimal getMaterialAllocationWeight(MaterialShipment shipment, FeeAllocationMethod method) {
        return switch (method) {
            case QUANTITY -> shipment.getShipQuantity() != null
                ? shipment.getShipQuantity() : BigDecimal.ZERO;
            case GROSS_WEIGHT -> shipment.getTotalGrossWeight() != null
                ? shipment.getTotalGrossWeight() : BigDecimal.ZERO;
            case NET_WEIGHT -> shipment.getTotalNetWeight() != null
                ? shipment.getTotalNetWeight() : BigDecimal.ZERO;
            case VOLUME -> shipment.getTotalVolume() != null
                ? shipment.getTotalVolume() : BigDecimal.ZERO;
            case VALUE -> shipment.getTotalAmount() != null
                ? shipment.getTotalAmount() : BigDecimal.ZERO;
            default -> BigDecimal.ZERO;
        };
    }
}