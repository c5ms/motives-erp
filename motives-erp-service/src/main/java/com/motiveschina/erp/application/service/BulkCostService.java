package com.motiveschina.erp.application.service;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.converter.BulkCostConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.CostManager;
import com.motiveschina.erp.application.manager.GarmentInvoiceCounterpartManager;
import com.motiveschina.erp.application.manager.ProfitManager;
import com.motiveschina.erp.application.model.command.BulkCostSaveCommand;
import com.motiveschina.erp.application.model.command.BulkShipmentTariffRateCommand;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.query.BulkCostQuery;
import com.motiveschina.erp.domain.bulk.cost.*;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.shipment.logistics.*;
import com.motiveschina.erp.domain.financial.otherfee.OtherFee;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeCostStatus;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeRepository;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeSettlementFeeStatus;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeStatus;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.Money;
import com.motiveschina.erp.domain.core.model.PayeeType;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRateList;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRateProvider;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BulkCostService {

    private final BulkCostRepository costRepository;
    private final BulkShipmentRepository shipmentRepository;
    private final BulkMaterialCostRepository materialCostRepository;
    private final BulkShipmentCostRepository shippingCostDetailRepository;
    private final CostManager costManager;
    private final BulkCostConverter converter;
    private final CustomerRepository customerRepository;
    private final StyleRepository styleRepository;
    private final ExchangeRateProvider exchangeRateProvider;
    private final LogisticsFeeRepository logisticsFeeRepository;
    private final LogisticsFeeAllocationRepository feeAllocationRepository;
    private final MaterialShipmentRepository materialShipmentRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final OtherFeeRepository otherFeeRepository;
    private final BulkOtherCostRepository costOtherFeeRepository;
    private final GarmentInvoiceCounterpartManager garmentInvoiceCounterpartManager;
    private final ProfitManager profitManager;

    @Transactional(readOnly = true)
    public Page<BulkCostDto> query(BulkCostQuery query, Pageable pageable) {
        var spec = Specifications.query(BulkCost.class)
            .and(query.getCustomerId() != null,
                (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(query.getStyleId() != null,
                (root, q, b) -> b.equal(root.get("style").get("id"), query.getStyleId()))
            .and(StringUtils.isNotBlank(query.getStatus()),
                (root, q, b) -> b.equal(root.get("status"), BulkCostStatus.valueOf(query.getStatus())))
            .and(query.getCreateAtStart() != null,
                (root, q, b) -> b.greaterThanOrEqualTo(root.get("createAt"), query.getCreateAtStart().atStartOfDay()))
            .and(query.getCreateAtEnd() != null,
                (root, q, b) -> b.lessThan(root.get("createAt"), query.getCreateAtEnd().plusDays(1).atStartOfDay()))
            .getSpec();
        return costRepository.findAll(spec, pageable).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<BulkCostDto> getById(Long id) {
        return costRepository.findByIdWithDetails(id).map(converter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkCostDto create(Long customerId, Long styleId) {
        AssertionUtils.must(customerId != null, "客户ID不能为空");
        AssertionUtils.must(styleId != null, "款式ID不能为空");

        var customer = customerRepository.getReferenceById(customerId);
        var style = styleRepository.getReferenceById(styleId);

        var cost = new BulkCost();
        cost.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_COST));
        cost.setCustomer(customer);
        cost.setStyle(style);
        cost.setStatus(BulkCostStatus.DRAFT);

        costRepository.save(cost);
        return converter.toDto(cost);
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listAvailableShipments(Long customerId, Long styleId) {
        return shipmentRepository.findAvailableForCost(customerId, styleId)
            .stream()
            .map(converter::toShipmentDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBoundShipments(Long costId) {
        return shipmentRepository.findByBulkCost_IdWithDetails(costId)
            .stream()
            .map(converter::toShipmentDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkMaterialCostDto> listMaterialCosts(Long costId) {
        return materialCostRepository.findByBulkCost_IdWithDetails(costId)
            .stream()
            .map(converter::toMaterialCostDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentCostDetailDto> listShippingCostDetails(Long costId) {
        return shippingCostDetailRepository.findByBulkCost_IdWithPayer(costId)
            .stream()
            .map(converter::toShippingCostDetailDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkCostDto addShipments(Long costId, List<Long> shipmentIds) {
        AssertionUtils.must(costId != null, "成本单ID不能为空");
        AssertionUtils.must(shipmentIds != null && !shipmentIds.isEmpty(), "出货单ID列表不能为空");

        var cost = costRepository.require(costId, "成本单不存在");
        var shipments = shipmentRepository.findAllById(shipmentIds);
        AssertionUtils.must(shipments.size() == shipmentIds.size(), "部分出货单不存在");

        processAddShipments(cost, shipments);

        costRepository.save(cost);
        return converter.toDto(cost);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkCostDto removeShipment(Long costId, Long shipmentId) {
        AssertionUtils.must(costId != null, "成本单ID不能为空");
        AssertionUtils.must(shipmentId != null, "出货单ID不能为空");

        var cost = costRepository.require(costId);
        var shipment = shipmentRepository.require(shipmentId);
        AssertionUtils.must(cost.getStatus() == BulkCostStatus.DRAFT, "只有草稿状态可移除出货单");
        AssertionUtils.must(shipment.getBulkCost() != null && costId.equals(shipment.getBulkCost().getId()), "出货单不属于该成本单");

        processRemoveShipment(cost, shipmentId);

        costRepository.save(cost);
        return converter.toDto(cost);
    }

    /**
     * 提交成本单
     * <p>
     * 规则：成本单提交时生成成本账，从物料成本按公司+币种+成本类型分组汇总
     * </p>
     * <p>
     * 注意：利润账生成逻辑已迁移至关务受理提交环节触发，此处不再调用
     * </p>
     */
    @Transactional(rollbackFor = Exception.class)
    public BulkCostDto submit(Long id) {
        AssertionUtils.must(id != null, "ID不能为空");

        var cost = costRepository.findByIdForSummary(id).orElseThrow(() -> BusinessException.of("成本单不存在"));
        AssertionUtils.must(cost.getStatus() == BulkCostStatus.DRAFT, "只有草稿可提交");
        AssertionUtils.must(!cost.getMaterialCosts().isEmpty(), "请先添加出货单");
        AssertionUtils.must(cost.getExchangeRates().isEmpty() || cost.hasAllExchangeRates(), "请输入所有币种的汇率");

        var shipments = shipmentRepository.findByBulkCost_IdWithDetails(id);
        calculateFobAmounts(cost, shipments);
        saveShipments(shipments);

        cost.setStatus(BulkCostStatus.EFFECTIVE);
        costManager.submitBulkCost(cost);

        for (var shipment : shipments) {
            garmentInvoiceCounterpartManager.autoCreateIfNeeded(shipment);
        }

        costRepository.save(cost);
        return converter.toDto(cost);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkCostDto revoke(Long id) {
        AssertionUtils.must(id != null, "ID不能为空");

        var cost = costRepository.findByIdForSummary(id).orElseThrow(() -> BusinessException.of("成本单不存在"));
        AssertionUtils.must(cost.getStatus() == BulkCostStatus.EFFECTIVE, "只有生效可撤销");

        var shipments = shipmentRepository.findByBulkCost_Id(id);
        for (var shipment : shipments) {
            garmentInvoiceCounterpartManager.checkAndDeleteDraftCounterpart(shipment);
        }

        costManager.revokeBulkCost(cost);
        for (var shipment : shipments) {
            profitManager.revokeProfitLedgers(shipment);
        }

        cost.setStatus(BulkCostStatus.DRAFT);
        costRepository.save(cost);
        return converter.toDto(cost);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (id == null) return;

        var cost = costRepository.findById(id).orElse(null);
        if (cost == null) return;

        AssertionUtils.must(cost.getStatus() == BulkCostStatus.DRAFT, "仅草稿状态可删除");

        var shipments = shipmentRepository.findByBulkCost_Id(id);
        for (var shipment : shipments) {
            shipment.setBulkCost(null);
            shipment.setIsCost(false);
            shipment.setMaterialCostUsd(BigDecimal.ZERO);
            shipment.setTotalCostUsd(BigDecimal.ZERO);
        }
        shipmentRepository.saveAll(shipments);

        for (var mc : cost.getMaterialCosts()) {
            mc.setBulkShipment(null);
        }

        // 释放占用的运输成本分摊
        feeAllocationRepository.releaseByBulkShipmentCostId(id);

        costRepository.delete(cost);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkCostDto updateCosts(BulkCostSaveCommand command) {
        AssertionUtils.must(command.getId() != null, "ID不能为空");

        var cost = costRepository.require(command.getId(), "成本单不存在");
        AssertionUtils.must(cost.getStatus() == BulkCostStatus.DRAFT, "只有草稿可编辑");

        cost.setCommissionRate1(command.getCommissionRate1());
        cost.setCommissionRate2(command.getCommissionRate2());
        cost.setCustomsAcceptanceDate(command.getCustomsAcceptanceDate());
        cost.setOtherCost(command.getOtherCost() != null ? command.getOtherCost() : BigDecimal.ZERO);
        cost.setMaterialExportCostUsd(command.getMaterialExportCostUsd() != null ? command.getMaterialExportCostUsd() : BigDecimal.ZERO);

        var shipments = shipmentRepository.findByBulkCost_Id(command.getId());
        processUpdateCosts(cost, shipments);

        costRepository.save(cost);
        return converter.toDto(cost);
    }

    /**
     * 更新成本计算流程
     */
    private void processUpdateCosts(BulkCost cost, List<BulkShipment> shipments) {
        recalculateShippingCostDetailsUsd(cost);
        calculateUsdCosts(cost, shipments);
        cost.calculateCommissionCosts();
        cost.calculateUsdTotals();
        cost.calculateProfit();
        cost.allocateCostsToShipments(shipments);
        calculateFobAmounts(cost, shipments);
        saveShipments(shipments);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkCostDto updateTariffRates(Long costId, List<BulkShipmentTariffRateCommand> commands) {
        AssertionUtils.must(costId != null, "成本单ID不能为空");
        AssertionUtils.must(commands != null && !commands.isEmpty(), "关税税率数据不能为空");

        var cost = costRepository.require(costId, "成本单不存在");
        AssertionUtils.must(cost.getStatus() == BulkCostStatus.DRAFT, "只有草稿可编辑");

        var shipments = shipmentRepository.findByBulkCost_Id(costId);
        processUpdateTariffRates(cost, shipments, commands);

        costRepository.save(cost);
        return converter.toDto(cost);
    }

    private void processUpdateTariffRates(BulkCost cost, List<BulkShipment> shipments, List<BulkShipmentTariffRateCommand> commands) {
        Map<Long, BulkShipment> shipmentMap = shipments.stream().collect(Collectors.toMap(BulkShipment::getId, s -> s));

        for (var cmd : commands) {
            var shipment = shipmentMap.get(cmd.getShipmentId());
            if (shipment != null && cmd.getTariffRate() != null) {
                shipment.setTariffRate(cmd.getTariffRate());
            }
        }

        calculateFobAmounts(cost, shipments);
        saveShipments(shipments);
        cost.calculateProfit();
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkCostDto recalculate(Long costId) {
        AssertionUtils.must(costId != null, "成本单ID不能为空");

        var cost = costRepository.require(costId, "成本单不存在");
        AssertionUtils.must(cost.getStatus() == BulkCostStatus.DRAFT, "只有草稿状态可重新计算");

        var shipments = shipmentRepository.findByBulkCost_IdWithDetails(costId);
        processRecalculate(cost, shipments);

        costRepository.save(cost);
        return costRepository.findByIdWithDetails(costId).map(converter::toDto).orElse(null);
    }

    // ==================== Private：流程封装层 ====================
    // 职责：业务流程步骤封装，被公共入口调用

    /**
     * 添加出货单流程封装
     * <p>
     * 流程：校验 → 关联 → FIFO → 分摊 → USD → 利润
     * </p>
     */
    private void processAddShipments(BulkCost cost, List<BulkShipment> shipments) {
        var existingShipments = shipmentRepository.findByBulkCost_Id(cost.getId());
        validateAddShipments(cost, existingShipments, shipments);
        addShipmentsToCost(cost, shipments);
        processCalculateAllCosts(cost, shipmentRepository.findByBulkCost_IdWithDetails(cost.getId()));
    }

    /**
     * 移除出货单流程封装
     */
    private void processRemoveShipment(BulkCost cost, Long shipmentId) {
        var shipment = shipmentRepository.require(shipmentId);

        shipment.setBulkCost(null);
        shipment.setIsCost(false);
        shipment.setMaterialCostUsd(BigDecimal.ZERO);
        shipment.setTotalCostUsd(BigDecimal.ZERO);
        shipment.setCommissionCost1Usd(BigDecimal.ZERO);
        shipment.setCommissionCost2Usd(BigDecimal.ZERO);
        shipment.setAllocatedTaxCostUsd(BigDecimal.ZERO);
        shipment.setAllocatedOtherCostUsd(BigDecimal.ZERO);
        shipmentRepository.save(shipment);

        cost.getMaterialCosts().removeIf(mc -> mc.getBulkShipment() != null && shipmentId.equals(mc.getBulkShipment().getId()));
        cost.getShippingCostDetails().removeIf(d -> d.getBulkShipment() != null && shipmentId.equals(d.getBulkShipment().getId()));

        feeAllocationRepository.releaseByBulkShipmentCostId(cost.getId());

        var remainingShipments = shipmentRepository.findByBulkCost_IdWithDetails(cost.getId());
        processCalculateAllCosts(cost, remainingShipments);
    }

    /**
     * 重算流程封装
     */
    private void processRecalculate(BulkCost cost, List<BulkShipment> shipments) {
        cost.getMaterialCosts().clear();
        cost.getShippingCostDetails().clear();

        for (var shipment : shipments) {
            var materialCosts = costManager.calculateMaterialCosts(shipment);
            for (var mc : materialCosts) {
                mc.setBulkShipment(shipment);
                mc.setBulkShipmentId(shipment.getId());
                mc.setShipDate(shipment.getShipDate());
                cost.addMaterialCost(mc);
            }
            shipment.tidy();
            shipmentRepository.save(shipment);
        }

        processCalculateAllCosts(cost, shipments);
        calculateFobAmounts(cost, shipments);
    }

    /**
     * 成本计算流程封装
     */
    private void processCalculateAllCosts(BulkCost cost, List<BulkShipment> shipments) {
        collectCurrencies(cost, shipments);
        allocateMaterialFreightCosts(cost, shipments);
        calculateMaterialExportCost(cost);
        generateShippingCostDetails(cost, shipments);
        calculateUsdCosts(cost, shipments);
        calculateForeignExchangeAmount(cost, shipments);
        cost.calculateCommissionCosts();
        cost.calculateTotalShipQuantity(shipments);
        cost.calculateProfit();
        cost.allocateCostsToShipments(shipments);
        saveShipments(shipments);
    }

    // ==================== Private：业务校验层 ====================
    // 职责：业务规则校验

    /**
     * 添加出货单校验
     */
    private void validateAddShipments(BulkCost cost, List<BulkShipment> existingShipments, List<BulkShipment> newShipments) {
        AssertionUtils.must(cost.getStatus() == BulkCostStatus.DRAFT, "只有草稿状态可添加出货单");
        validateCurrencyConsistency(existingShipments, newShipments);

        for (var shipment : newShipments) {
            AssertionUtils.must(shipment.getStatus() == BulkShipmentStatus.EFFECTIVE, "出货单未确认，不可加入成本单: " + shipment.getId());
            AssertionUtils.must(Boolean.TRUE.equals(shipment.getIsShipped()), "出货单未走货，不可加入成本单: " + shipment.getId());
            AssertionUtils.must(shipment.getBulkCost() == null, "出货单已关联其他成本单: " + shipment.getId());
            AssertionUtils.must(shipment.getCustomer() != null && shipment.getCustomer().getId().equals(cost.getCustomer().getId()), "出货单客户不匹配: " + shipment.getId());
            AssertionUtils.must(shipment.getStyle() != null && shipment.getStyle().getId().equals(cost.getStyle().getId()), "出货单款式不匹配: " + shipment.getId());
            AssertionUtils.must(Boolean.TRUE.equals(shipment.getIsSettled()), "出货单尚未完成加工费结算: " + shipment.getNo());
        }
    }

    // ==================== Private：关联操作层 ====================
    // 职责：实体关联操作

    /**
     * 关联出货单到成本单
     */
    private void addShipmentsToCost(BulkCost cost, List<BulkShipment> shipments) {
        for (var shipment : shipments) {
            shipment.setBulkCost(cost);
            shipment.setIsCost(true);

            var materialCosts = costManager.calculateMaterialCosts(shipment);
            for (var mc : materialCosts) {
                mc.setBulkShipment(shipment);
                mc.setBulkShipmentId(shipment.getId());
                mc.setShipDate(shipment.getShipDate());
                cost.addMaterialCost(mc);
            }
            shipmentRepository.save(shipment);
        }
    }

    // ==================== Private：技术辅助层 ====================
    // 职责：技术性汇总（汇率收集、费用汇总）

    private void collectCurrencies(BulkCost cost, List<BulkShipment> shipments) {
        Set<String> currencies = new HashSet<>();

        for (var shipment : shipments) {
            if (shipment.getProductionSchedule() != null && shipment.getProductionSchedule().getCurrency() != null) {
                var currency = shipment.getProductionSchedule().getCurrency();
                if (!Money.USD.equals(currency)) {
                    currencies.add(currency);
                }
            }
        }

        for (var mc : cost.getMaterialCosts()) {
            if (mc.getCurrency() != null && !Money.USD.equals(mc.getCurrency())) {
                currencies.add(mc.getCurrency());
            }
        }

        collectBookingFeeCurrencies(currencies, shipments);

        var exchangeRates = cost.getExchangeRates();
        if (exchangeRates == null) {
            exchangeRates = new ArrayList<>();
            cost.setExchangeRates(exchangeRates);
        }

        Set<String> existingCurrencies = exchangeRates.stream()
            .map(BulkCostExchangeRate::getCurrency)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        Set<String> newCurrencies = currencies.stream()
            .filter(c -> !existingCurrencies.contains(c))
            .collect(Collectors.toSet());

        if (!newCurrencies.isEmpty()) {
            ExchangeRateList rates = exchangeRateProvider.get(LocalDate.now(), newCurrencies);
            for (var currency : newCurrencies) {
                var er = cost.findOrCreateExchangeRate(currency);
                er.setRate(rates.get(currency).orElse(null));
            }
        }
    }

    private void collectBookingFeeCurrencies(Set<String> currencies, List<BulkShipment> shipments) {
        Set<Long> acceptanceIds = shipments.stream()
            .map(BulkShipment::getLogisticsAcceptanceId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        if (acceptanceIds.isEmpty()) {
            return;
        }

        var fees = logisticsFeeRepository.findByLogisticsAcceptanceIdIn(new ArrayList<>(acceptanceIds));
        for (var fee : fees) {
            if (fee.getCurrency() != null && !Money.USD.equals(fee.getCurrency())) {
                currencies.add(fee.getCurrency());
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkCostDto updateExchangeRates(Long costId, List<BulkCostExchangeRate> rates) {
        AssertionUtils.must(costId != null, "成本单ID不能为空");
        AssertionUtils.must(rates != null && !rates.isEmpty(), "汇率列表不能为空");

        var cost = costRepository.require(costId, "成本单不存在");
        AssertionUtils.must(cost.getStatus() == BulkCostStatus.DRAFT, "只有草稿状态可编辑汇率");

        processUpdateExchangeRates(cost, rates);

        costRepository.save(cost);
        return converter.toDto(cost);
    }

    /**
     * 更新汇率流程
     */
    private void processUpdateExchangeRates(BulkCost cost, List<BulkCostExchangeRate> rates) {
        for (var rate : rates) {
            if (rate.getCurrency() != null && rate.getRate() != null) {
                cost.updateExchangeRate(rate.getCurrency(), rate.getRate());
            }
        }

        var shipments = shipmentRepository.findByBulkCost_IdWithDetails(cost.getId());
        recalculateShippingCostDetailsUsd(cost);
        calculateUsdCosts(cost, shipments);
        calculateForeignExchangeAmount(cost, shipments);
        cost.calculateCommissionCosts();
        cost.calculateTotalShipQuantity(shipments);
        cost.calculateProfit();
    }

    private void calculateUsdCosts(BulkCost cost, List<BulkShipment> shipments) {
        Map<String, BigDecimal> rateMap = cost.getRateMap();

        for (var mc : cost.getMaterialCosts()) {
            var currency = mc.getCurrency();
            var amount = mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO;

            if (Money.USD.equals(currency)) {
                mc.setConsumeAmountUsd(amount);
            } else if (Money.CNY.equals(currency)) {
                var taxRate = mc.getTaxRate() != null ? mc.getTaxRate() : BigDecimal.ZERO;
                var rate = rateMap.get(currency);
                if (rate != null && rate.compareTo(BigDecimal.ZERO) > 0) {
                    if (taxRate.compareTo(BigDecimal.ZERO) > 0) {
                        BigDecimal divisor = BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
                        mc.setConsumeAmountUsd(amount.divide(divisor.multiply(rate), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP));
                    } else {
                        mc.setConsumeAmountUsd(amount.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP));
                    }
                } else {
                    mc.setConsumeAmountUsd(BigDecimal.ZERO);
                }
            } else {
                var rate = rateMap.get(currency);
                if (rate != null && rate.compareTo(BigDecimal.ZERO) > 0) {
                    mc.setConsumeAmountUsd(amount.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP));
                } else {
                    mc.setConsumeAmountUsd(BigDecimal.ZERO);
                }
            }
        }

        for (var shipment : shipments) {
            var materialCostUsd = cost.getMaterialCosts().stream()
                .filter(mc -> mc.getBulkShipmentId() != null && mc.getBulkShipmentId().equals(shipment.getId()))
                .map(mc -> {
                    var consume = mc.getConsumeAmountUsd() != null ? mc.getConsumeAmountUsd() : BigDecimal.ZERO;
                    var freight = mc.getTotalFreightCostUsd();
                    return consume.add(freight);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            shipment.setMaterialCostUsd(materialCostUsd);

            var shippingCostUsd = cost.getShippingCostDetails().stream()
                .filter(d -> d.getBulkShipmentId() != null && d.getBulkShipmentId().equals(shipment.getId()))
                .map(BulkShipmentCost::getShippingCostUsd)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            shipment.setShippingCostUsd(shippingCostUsd);

            var processingCurrency = shipment.getProductionSchedule() != null
                ? shipment.getProductionSchedule().getCurrency() : null;
            var processingCost = shipment.getProcessingCost() != null
                ? shipment.getProcessingCost() : BigDecimal.ZERO;

            BigDecimal processingCostUsd;
            if (Money.USD.equals(processingCurrency)) {
                processingCostUsd = processingCost;
            } else if (Money.CNY.equals(processingCurrency)) {
                var taxRate = shipment.getProductionSchedule() != null
                              && shipment.getProductionSchedule().getContract() != null
                    ? shipment.getProductionSchedule().getContract().getTaxRate() : BigDecimal.ZERO;
                var rate = rateMap.get(processingCurrency);
                if (rate != null && rate.compareTo(BigDecimal.ZERO) > 0) {
                    if (taxRate.compareTo(BigDecimal.ZERO) > 0) {
                        BigDecimal divisor = BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
                        processingCostUsd = processingCost.divide(divisor.multiply(rate), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                    } else {
                        processingCostUsd = processingCost.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                    }
                } else {
                    processingCostUsd = BigDecimal.ZERO;
                }
            } else if (processingCurrency != null) {
                var rate = rateMap.get(processingCurrency);
                processingCostUsd = rate != null && rate.compareTo(BigDecimal.ZERO) > 0
                    ? processingCost.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            } else {
                processingCostUsd = BigDecimal.ZERO;
            }
            shipment.setProcessingCostUsd(processingCostUsd);

            shipment.calculateTotalCostUsd();
        }
        shipmentRepository.saveAll(shipments);

        var totalProcessingCostUsd = shipments.stream()
            .map(BulkShipment::getProcessingCostUsd)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        cost.setProcessingCostUsd(totalProcessingCostUsd);

        cost.calculateUsdTotals();
    }

    private void recalculateShippingCostDetailsUsd(BulkCost cost) {
        Map<String, BigDecimal> rateMap = cost.getRateMap();

        for (var detail : cost.getShippingCostDetails()) {
            if (detail.getCurrency() != null && detail.getShippingCostOriginal() != null) {
                String currency = detail.getCurrency();
                BigDecimal originalAmount = detail.getShippingCostOriginal();
                BigDecimal rate = rateMap.getOrDefault(currency, BigDecimal.ONE);
                BigDecimal usdAmount;

                if (Money.USD.equals(currency)) {
                    rate = BigDecimal.ONE;
                    usdAmount = originalAmount;
                } else if (Money.CNY.equals(currency)) {
                    usdAmount = rate.compareTo(BigDecimal.ZERO) > 0
                        ? originalAmount.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP) : BigDecimal.ZERO;
                } else {
                    usdAmount = originalAmount.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                }

                detail.setRate(rate);
                detail.setShippingCostUsd(usdAmount);
            }
        }

        BigDecimal totalShippingCost = cost.getShippingCostDetails().stream()
            .map(BulkShipmentCost::getShippingCostUsd)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        cost.setShippingCost(totalShippingCost);
    }

    private void generateShippingCostDetails(BulkCost cost, List<BulkShipment> shipments) {
        cost.getShippingCostDetails().clear();

        Map<String, BigDecimal> rateMap = cost.getRateMap();

        List<Long> shipmentIds = shipments.stream()
            .map(BulkShipment::getId)
            .filter(Objects::nonNull)
            .toList();

        if (shipmentIds.isEmpty()) return;

        var allocations = feeAllocationRepository.findByBulkShipmentIdInWithDetails(shipmentIds);

        if (allocations.isEmpty()) return;

        Map<Long, LogisticsFee> feeMap = new HashMap<>();
        Map<Long, LogisticsAcceptance> bookingMap = new HashMap<>();

        for (var allocation : allocations) {
            var fee = allocation.getLogisticsFee();
            if (fee != null && !feeMap.containsKey(fee.getId())) {
                feeMap.put(fee.getId(), fee);
            }
            var booking = allocation.getLogisticsAcceptance();
            if (booking != null && !bookingMap.containsKey(booking.getId())) {
                bookingMap.put(booking.getId(), booking);
            }
        }

        Map<Long, BulkShipment> shipmentMap = shipments.stream()
            .collect(Collectors.toMap(BulkShipment::getId, s -> s));

        for (var allocation : allocations) {
            var shipment = shipmentMap.get(allocation.getBulkShipmentId());
            var fee = feeMap.get(allocation.getLogisticsFeeId());
            var booking = bookingMap.get(allocation.getLogisticsAcceptanceId());

            if (shipment == null || fee == null || booking == null) continue;

            String currency = allocation.getCurrency();
            BigDecimal originalAmount = allocation.getAllocatedAmount();

            BigDecimal rate = rateMap.getOrDefault(currency, BigDecimal.ONE);
            BigDecimal usdAmount;
            if (Money.USD.equals(currency)) {
                rate = BigDecimal.ONE;
                usdAmount = originalAmount;
            } else if (Money.CNY.equals(currency)) {
                usdAmount = rate.compareTo(BigDecimal.ZERO) > 0
                    ? originalAmount.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            } else {
                usdAmount = originalAmount.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            }

            var detail = new BulkShipmentCost();
            detail.setBulkCost(cost);
            detail.setBulkShipment(shipment);
            detail.setBulkShipmentId(shipment.getId());
            detail.setAcceptanceId(booking.getId());
            detail.setAcceptanceNo(booking.getNo() != null ? booking.getNo().toString() : null);
            detail.setLogisticsFeeId(fee.getId());
            detail.setFeeType(fee.getFeeType());
            if (fee.getForwarder() != null) {
                detail.setForwarder(fee.getForwarder());
            }
            detail.setInvoiceNo(shipment.getInvoiceNo());
            detail.setShipDate(shipment.getShipDate());
            detail.setShipQuantity(shipment.getShipQuantity());
            detail.setCurrency(currency);
            detail.setShippingCostOriginal(originalAmount);
            detail.setRate(rate);
            detail.setShippingCostUsd(usdAmount);

            if (fee.getCompany() != null) {
                detail.setPayer(fee.getCompany());
            }

            cost.getShippingCostDetails().add(detail);
        }

        BigDecimal totalShippingCost = cost.getShippingCostDetails().stream()
            .map(BulkShipmentCost::getShippingCostUsd)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        cost.setShippingCost(totalShippingCost);
    }

    private void validateCurrencyConsistency(List<BulkShipment> existingShipments, List<BulkShipment> newShipments) {
        String baseCurrency = null;

        if (!existingShipments.isEmpty()) {
            baseCurrency = existingShipments.stream()
                .map(this::getShipmentCurrency)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
        }

        if (baseCurrency == null && !newShipments.isEmpty()) {
            baseCurrency = newShipments.stream()
                .map(this::getShipmentCurrency)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
        }

        if (baseCurrency == null) {
            return;
        }

        for (var shipment : newShipments) {
            var shipmentCurrency = getShipmentCurrency(shipment);
            AssertionUtils.must(
                shipmentCurrency != null && shipmentCurrency.equals(baseCurrency),
                "出货单币种不一致，成本单只允许添加相同币种的出货单。当前币种: " + baseCurrency + ", 出货单币种: " + shipmentCurrency
            );
        }

        for (var shipment : existingShipments) {
            var shipmentCurrency = getShipmentCurrency(shipment);
            if (shipmentCurrency != null) {
                AssertionUtils.must(
                    shipmentCurrency.equals(baseCurrency),
                    "出货单币种不一致，成本单只允许添加相同币种的出货单。当前币种: " + baseCurrency + ", 出货单币种: " + shipmentCurrency
                );
            }
        }
    }

    private String getShipmentCurrency(BulkShipment shipment) {
        if (shipment.getCurrency() != null) {
            return shipment.getCurrency();
        }
        if (shipment.getBulkOrder() != null) {
            return shipment.getBulkOrder().getCurrency();
        }
        return null;
    }

    /**
     * 计算收汇金额
     * <p>
     * 公式：收汇金额 = Σ(shippingUnitPrice × shipQuantity)
     * <br>
     * 规则：shippingUnitPrice 为海外卖给客户的售价（实际收汇单价）
     * <br>
     * 规则：非USD币种需汇率转换
     * </p>
     */
    private void calculateForeignExchangeAmount(BulkCost cost, List<BulkShipment> shipments) {
        if (shipments.isEmpty()) {
            cost.setForeignExchangeAmount(BigDecimal.ZERO);
            return;
        }

        String baseCurrency = shipments.stream()
            .map(this::getShipmentCurrency)
            .filter(Objects::nonNull)
            .findFirst()
            .orElse(null);

        if (baseCurrency == null) {
            cost.setForeignExchangeAmount(BigDecimal.ZERO);
            return;
        }

        // 公式：收汇金额 = Σ(shippingUnitPrice × shipQuantity)
        BigDecimal totalOriginalAmount = shipments.stream()
            .filter(s -> s.getShippingUnitPrice() != null && s.getShipQuantity() != null && s.getShipQuantity() > 0)
            .map(s -> s.getShippingUnitPrice().multiply(BigDecimal.valueOf(s.getShipQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, BigDecimal> rateMap = cost.getRateMap();

        if (Money.USD.equals(baseCurrency)) {
            cost.setForeignExchangeAmount(totalOriginalAmount);
        } else {
            var rate = rateMap.get(baseCurrency);
            if (rate != null && rate.compareTo(BigDecimal.ZERO) > 0) {
                cost.setForeignExchangeAmount(totalOriginalAmount.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP));
            } else {
                cost.setForeignExchangeAmount(BigDecimal.ZERO);
            }
        }
    }

    private void saveShipments(List<BulkShipment> shipments) {
        for (var shipment : shipments) {
            shipment.calculateTotalCostUsd();
        }
        shipmentRepository.saveAll(shipments);
    }

    // 公式：FOB金额(USD) = 物料成本(USD) + 加工成本(USD)
    // 规则：报关单价使用出运订舱计算的值，不再重新计算
    // 公式：报关税金(USD) = 报关单价 × 报关税率 × 出货数量（报关单价为空时跳过）
    private void calculateFobAmounts(BulkCost cost, List<BulkShipment> shipments) {
        if (shipments.isEmpty()) return;

        for (var shipment : shipments) {
            var materialCostUsd = shipment.getMaterialCostUsd() != null ? shipment.getMaterialCostUsd() : BigDecimal.ZERO;
            var processingCostUsd = shipment.getProcessingCostUsd() != null ? shipment.getProcessingCostUsd() : BigDecimal.ZERO;

            // 公式：FOB金额(USD) = 物料成本(USD) + 加工成本(USD)
            var fobAmountUsd = materialCostUsd.add(processingCostUsd);
            shipment.setFobAmountUsd(fobAmountUsd);

            // 规则：报关单价使用出运订舱计算的值，不再重新计算
            var customsUnitPrice = shipment.getCustomsUnitPrice();

            // 公式：报关税金(USD) = 报关单价 × 报关税率 × 出货数量
            // 规则：报关单价为空时跳过计算
            if (customsUnitPrice != null && NumberUtil.isGreater(customsUnitPrice, BigDecimal.ZERO)) {
                var shipQuantity = shipment.getShipQuantity() != null && shipment.getShipQuantity() > 0
                    ? BigDecimal.valueOf(shipment.getShipQuantity()) : null;
                if (shipQuantity != null) {
                    var tariffRate = shipment.getTariffRate() != null ? shipment.getTariffRate() : BigDecimal.ZERO;
                    var tariffAmount = customsUnitPrice.multiply(tariffRate)
                        .multiply(shipQuantity)
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                    shipment.setTariffAmount(tariffAmount);
                }
            }
        }

        var totalCustomsTaxUsd = shipments.stream()
            .map(s -> s.getTariffAmount() != null ? s.getTariffAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        cost.setTaxCostUsd(totalCustomsTaxUsd);
    }

    /**
     * 分摊物料出运费用到物料成本明细
     * <p>
     * 当物料出运产生船务费用（海运费、报关费、港杂费等）时，
     * 这些费用已通过 LogisticsFeeAllocation 分摊到 MaterialShipment。
     * 大货出货时，物料消耗成本通过 BulkMaterialCost 记录（FIFO算法）。
     * 本方法将出运费用继续分摊到 BulkMaterialCost，作为物料成本的一部分。
     * </p>
     *
     * <h3>分摊规则</h3>
     * <ul>
     *   <li>规则：分摊金额 = 物料出运费用 × (本次消耗数量 / 物料出运总数量)</li>
     *   <li>规则：末次出货或最后一条明细取剩余金额（尾差处理）</li>
     *   <li>规则：按费用类型分别存储明细</li>
     * </ul>
     */
    private void allocateMaterialFreightCosts(BulkCost cost, List<BulkShipment> shipments) {
        if (cost.getMaterialCosts() == null || cost.getMaterialCosts().isEmpty()) {
            return;
        }

        // 清除所有物料成本的旧运费分摊
        for (var mc : cost.getMaterialCosts()) {
            if (mc.getFreightCosts() != null) {
                mc.getFreightCosts().clear();
            }
        }

        // 1. 收集所有物料成本明细的 receiptItem
        var materialBatchIds = cost.getMaterialCosts().stream()
            .map(mc -> mc.getMaterialBatch() != null ? mc.getMaterialBatch().getId() : null)
            .filter(Objects::nonNull)
            .distinct()
            .toList();

        if (materialBatchIds.isEmpty()) {
            return;
        }

        // 2. 查询这些 receiptItem 对应的物料出运单
        var materialShipments = materialShipmentRepository.findByMaterialBatch_IdIn(materialBatchIds);
        if (materialShipments.isEmpty()) {
            return;
        }

        var materialShipmentIds = materialShipments.stream()
            .map(MaterialShipment::getId)
            .filter(Objects::nonNull)
            .toList();

        // 3. 查询物料出运的运输成本分摊（过滤已占用或已被当前成本单占用）
        var allocations = feeAllocationRepository.findByMaterialShipmentIdInWithFeeAndNotUsed(materialShipmentIds, cost.getId());
        if (allocations.isEmpty()) {
            return;
        }

        // 4. 构建数据映射
        var shipmentMap = materialShipments.stream()
            .collect(Collectors.toMap(MaterialShipment::getId, s -> s));

        var rateMap = cost.getRateMap();

        // 5. 按 receiptItem 分组物料出运单
        Map<Long, List<MaterialShipment>> shipmentsByReceiptItem = materialShipments.stream()
            .filter(s -> s.getMaterialBatch() != null)
            .collect(Collectors.groupingBy(s -> s.getMaterialBatch().getId()));

        // 6. 按 materialShipmentId 分组运输成本分摊
        Map<Long, List<LogisticsFeeAllocation>> allocationsByShipment = allocations.stream()
            .collect(Collectors.groupingBy(LogisticsFeeAllocation::getMaterialShipmentId));

        // 7. 按 receiptItem + feeType 分组物料成本明细
        Map<Long, List<BulkMaterialCost>> mcByReceiptItem = cost.getMaterialCosts().stream()
            .filter(mc -> mc.getMaterialBatch() != null)
            .collect(Collectors.groupingBy(mc -> mc.getMaterialBatch().getId()));

        // 8. 分摊计算（每条运输成本分摊记录单独处理，不合并）
        for (var entry : mcByReceiptItem.entrySet()) {
            var receiptItemId = entry.getKey();
            var materialCosts = entry.getValue();

            var relatedShipments = shipmentsByReceiptItem.get(receiptItemId);
            if (relatedShipments == null || relatedShipments.isEmpty()) {
                continue;
            }

            // 计算总出运数量
            BigDecimal totalShipmentQty = relatedShipments.stream()
                .map(MaterialShipment::getShipQuantity)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (totalShipmentQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            // 判断是否包含末次出货
            boolean hasFinalShipment = materialCosts.stream()
                .anyMatch(mc -> mc.getBulkShipment() != null
                                && Boolean.TRUE.equals(mc.getBulkShipment().getIsFinal()));

            // 遍历每条运输成本分摊记录，单独进行二次分摊
            for (var shipment : relatedShipments) {
                var shipmentAllocations = allocationsByShipment.get(shipment.getId());
                if (shipmentAllocations == null) continue;

                for (var allocation : shipmentAllocations) {
                    var fee = allocation.getLogisticsFee();
                    if (fee == null) continue;

                    var feeType = fee.getFeeType();
                    var sourceCurrency = allocation.getCurrency();
                    var totalFeeOriginal = allocation.getAllocatedAmount() != null
                        ? allocation.getAllocatedAmount() : BigDecimal.ZERO;

                    if (totalFeeOriginal.compareTo(BigDecimal.ZERO) <= 0) {
                        continue;
                    }


                    BigDecimal allocatedOriginalSum = BigDecimal.ZERO;

                    for (int i = 0; i < materialCosts.size(); i++) {
                        var mc = materialCosts.get(i);
                        var isFinal = mc.getBulkShipment() != null
                                      && Boolean.TRUE.equals(mc.getBulkShipment().getIsFinal());

                        BigDecimal consumeLedgerQty = mc.getLedgerQty() != null ? mc.getLedgerQty() : BigDecimal.ZERO;
                        BigDecimal allocatedOriginal;

                        if (hasFinalShipment && isFinal) {
                            // 末次出货：取剩余原币金额
                            allocatedOriginal = totalFeeOriginal.subtract(allocatedOriginalSum).max(BigDecimal.ZERO);
                        } else if (i == materialCosts.size() - 1) {
                            // 最后一条（普通模式）：取剩余原币金额
                            allocatedOriginal = totalFeeOriginal.subtract(allocatedOriginalSum).max(BigDecimal.ZERO);
                        } else {
                            // 按比例计算原币金额
                            BigDecimal ratio = consumeLedgerQty.divide(totalShipmentQty, 6, RoundingMode.HALF_UP);
                            allocatedOriginal = totalFeeOriginal.multiply(ratio).setScale(2, RoundingMode.HALF_UP);
                            allocatedOriginalSum = allocatedOriginalSum.add(allocatedOriginal);
                        }

                        // 从原币金额转换美元金额
                        BigDecimal allocatedUsd;
                        BigDecimal rate = rateMap.getOrDefault(sourceCurrency, BigDecimal.ONE);
                        if (Money.USD.equals(sourceCurrency)) {
                            allocatedUsd = allocatedOriginal;
                        } else {
                            if (rate.compareTo(BigDecimal.ZERO) > 0) {
                                allocatedUsd = allocatedOriginal.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                            } else {
                                allocatedUsd = BigDecimal.ZERO;
                            }
                        }

                        // 创建费用明细
                        var freight = new BulkFreightCost();
                        freight.setMaterialCost(mc);
                        freight.setMaterialShipment(allocation.getMaterialShipment());
                        freight.setLogisticsFeeId(allocation.getLogisticsFeeId());
                        freight.setFeeType(feeType);

                        freight.setCurrency(sourceCurrency);
                        freight.setAllocatedAmountOriginal(allocatedOriginal);
                        freight.setAllocatedAmountUsd(allocatedUsd);
                        freight.setRate(rate);

                        freight.setShipQuantity(shipment.getShipQuantity() != null
                            ? shipment.getShipQuantity().intValue() : null);
                        freight.setShipDate(mc.getBulkShipment() != null
                            ? mc.getBulkShipment().getShipDate() : null);

                        if (fee.getCompany() != null) {
                            freight.setPayer(fee.getCompany());
                        }

                        if (fee.getForwarder() != null) {
                            freight.setForwarder(fee.getForwarder());
                        }

                        mc.getFreightCosts().add(freight);
                    }
                }
            }
        }

        // 9. 设置运输成本分摊的占用标记
        if (!allocations.isEmpty()) {
            var usedAllocationIds = allocations.stream()
                .map(LogisticsFeeAllocation::getId)
                .filter(Objects::nonNull)
                .toList();
            feeAllocationRepository.occupyByIds(usedAllocationIds, cost.getId());
        }
    }

/**
     * 自动汇总物料出运运输成本分摊到物料出口成本
     *
     * 将所有物料成本明细的出运运输成本分摊汇总，设置到 materialExportCostUsd 字段
     * </p>
     */
    private void calculateMaterialExportCost(BulkCost cost) {
        if (cost.getMaterialCosts() == null || cost.getMaterialCosts().isEmpty()) {
            cost.setMaterialExportCostUsd(BigDecimal.ZERO);
            return;
        }

        BigDecimal totalFreightUsd = cost.getMaterialCosts().stream()
            .map(BulkMaterialCost::getTotalFreightCostUsd)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        cost.setMaterialExportCostUsd(totalFreightUsd);
    }

    @Transactional(readOnly = true)
    public List<OtherFeeSimpleDto> listAvailableOtherFees(Long costId) {
        var cost = costRepository.require(costId);
        return otherFeeRepository.findAll().stream()
            .filter(f -> f.getStatus() == OtherFeeStatus.SUBMITTED)
            .filter(f -> f.getCostStatus() == null || f.getCostStatus() == OtherFeeCostStatus.NOT_ASSOCIATED)
            .filter(f -> f.getSettlementFeeStatus() == OtherFeeSettlementFeeStatus.NOT_ASSOCIATED)
            .map(f -> {
                var dto = new OtherFeeSimpleDto();
                dto.setId(f.getId());
                dto.setNo(f.getNo() != null ? f.getNo().toString() : null);
                dto.setFeeType(f.getFeeType());
                dto.setAmount(f.getAmount());
                dto.setCurrency(f.getCurrency());
                dto.setRemark(f.getRemark());
                if (f.getPayerCompany() != null) {
                    dto.setPayerCompanyId(f.getPayerCompany().getId());
                    dto.setPayerCompanyName(f.getPayerCompany().getShortName() != null
                        ? f.getPayerCompany().getShortName()
                        : f.getPayerCompany().getName());
                }
                dto.setPayeeType(f.getPayeeType());
                dto.setPayeeId(getPayeeIdFromOtherFee(f));
                dto.setPayeeName(getPayeeNameFromOtherFee(f));
                return dto;
            })
            .toList();
    }

    private Long getPayeeIdFromOtherFee(OtherFee fee) {
        if (fee.getPayeeType() == PayeeType.SUPPLIER) return fee.getSupplier() != null ? fee.getSupplier().getId() : null;
        if (fee.getPayeeType() == PayeeType.FACTORY) return fee.getFactory() != null ? fee.getFactory().getId() : null;
        if (fee.getPayeeType() == PayeeType.CUSTOMER) return fee.getCustomer() != null ? fee.getCustomer().getId() : null;
        if (fee.getPayeeType() == PayeeType.FORWARDER) return fee.getForwarder() != null ? fee.getForwarder().getId() : null;
        if (fee.getPayeeType() == PayeeType.THIRD_COMPANY) return fee.getThirdPartyCompany() != null ? fee.getThirdPartyCompany().getId() : null;
        return null;
    }

    private String getPayeeNameFromOtherFee(OtherFee fee) {
        if (fee.getPayeeType() == PayeeType.SUPPLIER && fee.getSupplier() != null) {
            return fee.getSupplier().getShortName() != null ? fee.getSupplier().getShortName() : fee.getSupplier().getName();
        }
        if (fee.getPayeeType() == PayeeType.FACTORY && fee.getFactory() != null) {
            return fee.getFactory().getShortName() != null ? fee.getFactory().getShortName() : fee.getFactory().getName();
        }
        if (fee.getPayeeType() == PayeeType.CUSTOMER && fee.getCustomer() != null) {
            return fee.getCustomer().getShortName() != null ? fee.getCustomer().getShortName() : fee.getCustomer().getName();
        }
        if (fee.getPayeeType() == PayeeType.FORWARDER && fee.getForwarder() != null) {
            return fee.getForwarder().getShortName() != null ? fee.getForwarder().getShortName() : fee.getForwarder().getName();
        }
        if (fee.getPayeeType() == PayeeType.THIRD_COMPANY && fee.getThirdPartyCompany() != null) {
            return fee.getThirdPartyCompany().getShortName() != null ? fee.getThirdPartyCompany().getShortName() : fee.getThirdPartyCompany().getName();
        }
        return null;
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkCostDto linkOtherFee(Long costId, Long otherFeeId) {
        var cost = costRepository.require(costId);
        AssertionUtils.must(cost.getStatus() == BulkCostStatus.DRAFT, "只有草稿可编辑");

        var otherFee = otherFeeRepository.require(otherFeeId);
        AssertionUtils.must(otherFee.getStatus() == OtherFeeStatus.SUBMITTED, "费用未提交，无法关联");
        AssertionUtils.must(otherFee.getCostStatus() == null || otherFee.getCostStatus() == OtherFeeCostStatus.NOT_ASSOCIATED,
            "费用已关联其他成本单");
        String settlementName = otherFee.getPayeeType() == PayeeType.SUPPLIER ? "采购结算"
            : otherFee.getPayeeType() == PayeeType.FACTORY ? "加工结算"
            : "结算";
        AssertionUtils.must(otherFee.getSettlementFeeStatus() == OtherFeeSettlementFeeStatus.NOT_ASSOCIATED,
            "费用已关联" + settlementName + "，不可添加到成本");

        var amountUsd = calculateOtherFeeAmountUsd(otherFee, cost);

        var link = new BulkOtherCost();
        link.setCost(cost);
        link.setOtherFee(otherFee);
        link.setAmountUsd(amountUsd);
        costOtherFeeRepository.save(link);

        otherFee.setCostId(cost.getId());
        otherFee.setCostStatus(OtherFeeCostStatus.IN_PROGRESS);
        otherFeeRepository.save(otherFee);

        recalculateOtherCostAndAllocate(cost);

        return converter.toDto(cost);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkCostDto unlinkOtherFee(Long costId, Long otherFeeId) {
        var cost = costRepository.require(costId);
        AssertionUtils.must(cost.getStatus() == BulkCostStatus.DRAFT, "只有草稿可编辑");

        var link = costOtherFeeRepository.findByCostId(costId).stream()
            .filter(l -> l.getOtherFee().getId().equals(otherFeeId))
            .findFirst()
            .orElseThrow(() -> BusinessException.of("费用未关联此成本单"));

        var otherFee = link.getOtherFee();
        costOtherFeeRepository.delete(link);

        otherFee.setCostId(null);
        otherFee.setCostStatus(OtherFeeCostStatus.NOT_ASSOCIATED);
        otherFeeRepository.save(otherFee);

        recalculateOtherCostAndAllocate(cost);

        return converter.toDto(cost);
    }

    private void recalculateOtherCostAndAllocate(BulkCost cost) {
        var otherCost = calculateOtherFeeTotalUsd(cost.getId());
        cost.setOtherCost(otherCost);

        var shipments = shipmentRepository.findByBulkCost_Id(cost.getId());
        cost.allocateCostsToShipments(shipments);
        cost.calculateUsdTotals();
        cost.calculateProfit();

        costRepository.save(cost);
        shipmentRepository.saveAll(shipments);
    }

    private BigDecimal calculateOtherFeeTotalUsd(Long costId) {
        var links = costOtherFeeRepository.findByCostId(costId);
        if (links.isEmpty()) return BigDecimal.ZERO;

        return links.stream()
            .map(link -> link.getAmountUsd() != null ? link.getAmountUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateOtherFeeAmountUsd(OtherFee otherFee, BulkCost cost) {
        var amount = otherFee.getAmount() != null ? otherFee.getAmount() : BigDecimal.ZERO;
        var currency = otherFee.getCurrency();

        if ("USD".equals(currency)) {
            return amount.setScale(3, RoundingMode.HALF_UP);
        }

        var rateMap = cost.getRateMap();
        var rate = rateMap.get(currency);
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw BusinessException.of("未找到币种[" + currency + "]的汇率，请先配置汇率列表");
        }

        return amount.divide(rate, 8, RoundingMode.HALF_UP).setScale(3, RoundingMode.HALF_UP);
    }
}
