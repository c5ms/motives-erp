package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.FeeAllocationMethod;
import com.motiveschina.erp.domain.core.model.Money;
import com.motiveschina.erp.domain.shipment.logistics.LogisticsAcceptance;
import com.motiveschina.erp.domain.shipment.logistics.LogisticsFeeAllocation;
import com.motiveschina.erp.domain.shipment.logistics.LogisticsFeeAllocationRepository;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderRepository;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRate;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRateRepository;
import com.motiveschina.erp.framework.utils.AmountUtil;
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

/**
 * 运输成本分摊器
 * <p>
 * 负责：运输成本的分配和汇总写入
 * </p>
 *
 * <h3>触发场景</h3>
 * <ul>
 *   <li>物流受理运输成本分摊 → LogisticsAcceptanceService.allocateShippingCost()</li>
 * </ul>
 *
 * <h3>规则</h3>
 * <ul>
 *   <li>只写入运输成本字段，不计算价格</li>
 *   <li>价格计算在关务受理提交时统一处理</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class LogisticsFeeAllocator {

    private final LogisticsFeeAllocationRepository feeAllocationRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialShipmentRepository materialShipmentRepository;
    private final ShipmentOrderRepository shipmentOrderRepository;
    private final ExchangeRateRepository exchangeRateRepository;

    @Transactional(rollbackFor = Exception.class)
    public void allocateForBulkShipments(LogisticsAcceptance booking) {
        var shipments = bulkShipmentRepository.findByLogisticsAcceptanceId(booking.getId());
        if (shipments.isEmpty()) return;

        var fees = booking.getFees();

        // 规则：运输成本预计为空时，清除出运明细的运输成本字段
        if (fees == null || fees.isEmpty()) {
            for (var shipment : shipments) {
                shipment.setShippingCost(BigDecimal.ZERO);
                shipment.setShippingCostUsd(BigDecimal.ZERO);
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
        var usdRateOpt = exchangeRateRepository.findByYearAndMonthAndCurrency(ym.getYear(), ym.getMonthValue(), Money.USD);
        BigDecimal usdRate = usdRateOpt.map(ExchangeRate::getRate).orElse(null);

// 规则：运输成本分摊确认后，按出运明细汇总运输成本
        // 公式：运输成本（原币）= Σ(fee.expectedAmount × 权重 / 总权重），按出运明细汇总
        // 公式：运输成本（美元）= 运输成本（原币）÷ 汇率（若原币为美元则直接使用原金额）
        Map<Long, BigDecimal> shipmentCostMap = new HashMap<>();
        Map<Long, BigDecimal> shipmentCostUsdMap = new HashMap<>();
        List<LogisticsFeeAllocation> allocationsToSave = new ArrayList<>();

        for (var fee : fees) {
            if (fee.getExpectedAmount() == null || fee.getExpectedAmount().compareTo(BigDecimal.ZERO) == 0) continue;

            BigDecimal allocated = BigDecimal.ZERO;
            for (int i = 0; i < shipments.size(); i++) {
                var shipment = shipments.get(i);
                var weight = weights.get(i);

                BigDecimal share;
                if (i == shipments.size() - 1) {
                    share = AmountUtil.roundMoney(fee.getExpectedAmount().subtract(allocated));
                } else {
                    share = AmountUtil.roundMoney(AmountUtil.roundMoney(fee.getExpectedAmount()).multiply(weight)
                        .divide(totalWeight, DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP));
                    allocated = allocated.add(share);
                }

                // 创建分摊记录（批量保存）
                var allocation = new LogisticsFeeAllocation();
                allocation.setLogisticsAcceptance(booking);
                allocation.setLogisticsFee(fee);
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
                    shareUsd = AmountUtil.roundMoney(share.divide(usdRate, DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP));
                    shipmentCostUsdMap.merge(shipment.getId(), shareUsd, BigDecimal::add);
                }
                // 规则：汇率不可用时跳过美元金额汇总，原币金额正常汇总
            }
        }

        // 批量保存分摊记录
        feeAllocationRepository.saveAll(allocationsToSave);

        // 规则：写入出运明细的运输成本字段
        for (var shipment : shipments) {
            var cost = AmountUtil.roundMoney(shipmentCostMap.getOrDefault(shipment.getId(), BigDecimal.ZERO));
            var costUsd = AmountUtil.roundMoney(shipmentCostUsdMap.getOrDefault(shipment.getId(), BigDecimal.ZERO));
            shipment.setShippingCost(cost);
            shipment.setShippingCostUsd(costUsd);
        }
        bulkShipmentRepository.saveAll(shipments);
    }

    @Transactional(rollbackFor = Exception.class)
    public void allocateForMaterialShipments(LogisticsAcceptance booking) {
        var requestIds = shipmentOrderRepository.findByLogisticsAcceptanceId(booking.getId())
            .stream().map(ShipmentOrder::getId).filter(Objects::nonNull).toList();
        if (requestIds.isEmpty()) return;

        var shipments = materialShipmentRepository.findByShipmentOrderIdIn(requestIds);
        if (shipments.isEmpty()) return;

        var fees = booking.getFees();

        // 规则：运输成本预计为空时，清除出运明细的运输成本字段
        if (fees == null || fees.isEmpty()) {
            for (var shipment : shipments) {
                shipment.setAllocatedShippingCost(null);
                shipment.setAllocatedShippingCostUsd(null);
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
        var usdRateOpt = exchangeRateRepository.findByYearAndMonthAndCurrency(ym.getYear(), ym.getMonthValue(), Money.USD);
        BigDecimal usdRate = usdRateOpt.map(ExchangeRate::getRate).orElse(null);

// 规则：运输成本分摊确认后，按出运明细汇总运输成本
        // 公式：运输成本（原币）= Σ(fee.expectedAmount × 权重 / 总权重），按出运明细汇总
        // 公式：运输成本（美元）= 运输成本（原币）÷ 汇率（若原币为美元则直接使用原金额）
        Map<Long, BigDecimal> shipmentCostMap = new HashMap<>();
        Map<Long, BigDecimal> shipmentCostUsdMap = new HashMap<>();
        List<LogisticsFeeAllocation> allocationsToSave = new ArrayList<>();

        for (var fee : fees) {
            if (fee.getExpectedAmount() == null || fee.getExpectedAmount().compareTo(BigDecimal.ZERO) == 0) continue;

            BigDecimal allocated = BigDecimal.ZERO;
            for (int i = 0; i < shipments.size(); i++) {
                var shipment = shipments.get(i);
                var weight = weights.get(i);

                BigDecimal share;
                if (i == shipments.size() - 1) {
                    share = AmountUtil.roundMoney(fee.getExpectedAmount().subtract(allocated));
                } else {
                    share = AmountUtil.roundMoney(AmountUtil.roundMoney(fee.getExpectedAmount()).multiply(weight)
                        .divide(totalWeight, DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP));
                    allocated = allocated.add(share);
                }

                // 创建分摊记录（批量保存）
                var allocation = new LogisticsFeeAllocation();
                allocation.setLogisticsAcceptance(booking);
                allocation.setLogisticsFee(fee);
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
                    shareUsd = AmountUtil.roundMoney(share.divide(usdRate, DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP));
                    shipmentCostUsdMap.merge(shipment.getId(), shareUsd, BigDecimal::add);
                }
                // 规则：汇率不可用时跳过美元金额汇总，原币金额正常汇总
            }
        }

        // 批量保存分摊记录
        feeAllocationRepository.saveAll(allocationsToSave);

        // 规则：写入出运明细的运输成本字段
        for (var shipment : shipments) {
            var cost = AmountUtil.roundMoney(shipmentCostMap.getOrDefault(shipment.getId(), BigDecimal.ZERO));
            var costUsd = AmountUtil.roundMoney(shipmentCostUsdMap.getOrDefault(shipment.getId(), BigDecimal.ZERO));
            shipment.setAllocatedShippingCost(cost);
            shipment.setAllocatedShippingCostUsd(costUsd);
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
