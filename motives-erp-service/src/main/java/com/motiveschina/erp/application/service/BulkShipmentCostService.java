package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BulkShipmentCostConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.CostCalculator;
import com.motiveschina.erp.application.model.dto.BulkMaterialCostDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostDetailDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.query.BulkShipmentCostQuery;
import com.motiveschina.erp.application.model.command.BulkShipmentCostSaveCommand;
import com.motiveschina.erp.application.model.command.BulkShipmentCustomsTaxRateCommand;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCostRepository;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostDetail;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostDetailRepository;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostRepository;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostStatus;
import com.motiveschina.erp.domain.bulk.cost.CurrencyExchangeRate;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFee;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFeeAllocationRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFeeRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.delivery.core.FeeAllocationMethod;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.application.common.SystemConstants;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRateList;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRateProvider;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.dict.DictionaryReader;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BulkShipmentCostService {

    private final BulkShipmentCostRepository costRepository;
    private final BulkShipmentRepository shipmentRepository;
    private final BulkMaterialCostRepository materialCostRepository;
    private final BulkShipmentCostDetailRepository shippingCostDetailRepository;
    private final CostCalculator costCalculator;
    private final BulkShipmentCostConverter converter;
    private final CustomerRepository customerRepository;
    private final StyleRepository styleRepository;
    private final ExchangeRateProvider exchangeRateProvider;
    private final DeliveryBookingRepository deliveryBookingRepository;
    private final DeliveryBookingFeeRepository deliveryBookingFeeRepository;
    private final DeliveryBookingFeeAllocationRepository feeAllocationRepository;
    private final DictionaryReader dictionaryReader;

    @Transactional(readOnly = true)
    public Page<BulkShipmentCostDto> query(BulkShipmentCostQuery query, Pageable pageable) {
        var spec = Specifications.query(BulkShipmentCost.class)
            .and(query.getCustomerId() != null,
                (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(query.getStyleId() != null,
                (root, q, b) -> b.equal(root.get("style").get("id"), query.getStyleId()))
            .and(StringUtils.isNotBlank(query.getStatus()),
                (root, q, b) -> b.equal(root.get("status"), BulkShipmentCostStatus.valueOf(query.getStatus())))
            .and(query.getCreateAtStart() != null,
                (root, q, b) -> b.greaterThanOrEqualTo(root.get("createAt"), query.getCreateAtStart().atStartOfDay()))
            .and(query.getCreateAtEnd() != null,
                (root, q, b) -> b.lessThan(root.get("createAt"), query.getCreateAtEnd().plusDays(1).atStartOfDay()))
            .getSpec();
        return costRepository.findAll(spec, pageable).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<BulkShipmentCostDto> getById(Long id) {
        return costRepository.findByIdWithDetails(id).map(converter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipmentCostDto create(Long customerId, Long styleId) {
        AssertionUtils.must(customerId != null, "客户ID不能为空");
        AssertionUtils.must(styleId != null, "款式ID不能为空");

        var customer = customerRepository.getReferenceById(customerId);
        var style = styleRepository.getReferenceById(styleId);

        var cost = new BulkShipmentCost();
        cost.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_COST));
        cost.setCustomer(customer);
        cost.setStyle(style);
        cost.setStatus(BulkShipmentCostStatus.DRAFT);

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
        return shipmentRepository.findByShipmentCost_IdWithDetails(costId)
            .stream()
            .map(converter::toShipmentDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkMaterialCostDto> listMaterialCosts(Long costId) {
        return materialCostRepository.findByShipmentCostIdWithDetails(costId)
            .stream()
            .map(converter::toMaterialCostDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentCostDetailDto> listShippingCostDetails(Long costId) {
        return shippingCostDetailRepository.findByShipmentCostId(costId)
            .stream()
            .map(converter::toShippingCostDetailDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipmentCostDto addShipments(Long costId, List<Long> shipmentIds) {
        AssertionUtils.must(costId != null, "成本单ID不能为空");
        AssertionUtils.must(shipmentIds != null && !shipmentIds.isEmpty(), "出货单ID列表不能为空");

        var cost = costRepository.require(costId, "成本单不存在");

        AssertionUtils.must(cost.getStatus() == BulkShipmentCostStatus.DRAFT, "只有草稿状态可添加出货单");

        var shipments = shipmentRepository.findAllById(shipmentIds);
        AssertionUtils.must(shipments.size() == shipmentIds.size(), "部分出货单不存在");

        var existingShipments = shipmentRepository.findByShipmentCost_Id(costId);
        validateCurrencyConsistency(existingShipments, shipments);

        for (var shipment : shipments) {
            AssertionUtils.must(shipment.getStatus() == BulkShipmentStatus.EFFECTIVE, "出货单未走货，不可加入成本单: " + shipment.getId());
            AssertionUtils.must(shipment.getShipmentCost() == null, "出货单已关联其他成本单: " + shipment.getId());
            AssertionUtils.must(
                shipment.getCustomer() != null &&
                shipment.getCustomer().getId().equals(cost.getCustomer().getId()),
                "出货单客户不匹配: " + shipment.getId()
            );
            AssertionUtils.must(
                shipment.getStyle() != null &&
                shipment.getStyle().getId().equals(cost.getStyle().getId()),
                "出货单款式不匹配: " + shipment.getId()
            );
            AssertionUtils.must(Boolean.TRUE.equals(shipment.getIsSettled()),
                "出货单尚未完成加工费结算: " + shipment.getNo()
            );

            shipment.setShipmentCost(cost);
            shipment.setIsCost(true);

            var materialCosts = costCalculator.calculateMaterialCosts(shipment);

            for (var mc : materialCosts) {
                mc.setBulkShipment(shipment);
                mc.setBulkShipmentId(shipment.getId());
                mc.setShipDate(shipment.getShipDate());
                cost.addMaterialCost(mc);
            }

            shipmentRepository.save(shipment);
        }

        var allShipments = shipmentRepository.findByShipmentCost_IdWithDetails(costId);
        collectCurrencies(cost, allShipments);
        generateShippingCostDetails(cost, allShipments);
        calculateUsdCosts(cost, allShipments);
        calculateForeignExchangeAmount(cost, allShipments);
        cost.calculateTotalShipQuantity(allShipments);
        cost.calculateProfit();
        cost.allocateCostsToShipments(allShipments);
        saveShipments(allShipments);
        costRepository.save(cost);

        return converter.toDto(cost);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipmentCostDto removeShipment(Long costId, Long shipmentId) {
        AssertionUtils.must(costId != null, "成本单ID不能为空");
        AssertionUtils.must(shipmentId != null, "出货单ID不能为空");

        var cost = costRepository.require(costId, "成本单不存在");

        AssertionUtils.must(cost.getStatus() == BulkShipmentCostStatus.DRAFT, "只有草稿状态可移除出货单");

        var shipment = shipmentRepository.require(shipmentId, "出货单不存在");

        AssertionUtils.must(shipment.getShipmentCost() != null && costId.equals(shipment.getShipmentCost().getId()), "出货单不属于该成本单");

        shipment.setShipmentCost(null);
        shipment.setIsCost(false);
        shipment.setMaterialCostUsd(BigDecimal.ZERO);
        shipment.setTotalCostUsd(BigDecimal.ZERO);
        shipment.setCommissionCost1Usd(BigDecimal.ZERO);
        shipment.setCommissionCost2Usd(BigDecimal.ZERO);
        shipment.setAllocatedTaxCostUsd(BigDecimal.ZERO);
        shipment.setAllocatedOtherCostUsd(BigDecimal.ZERO);
        shipmentRepository.save(shipment);

        cost.getMaterialCosts().removeIf(mc ->
            mc.getBulkShipment() != null && shipmentId.equals(mc.getBulkShipment().getId())
        );

        cost.getShippingCostDetails().removeIf(d ->
            d.getBulkShipment() != null && shipmentId.equals(d.getBulkShipment().getId())
        );

        var shipments = shipmentRepository.findByShipmentCost_IdWithDetails(costId);
        collectCurrencies(cost, shipments);
        generateShippingCostDetails(cost, shipments);
        calculateUsdCosts(cost, shipments);
        calculateForeignExchangeAmount(cost, shipments);
        cost.calculateTotalShipQuantity(shipments);
        cost.calculateProfit();
        cost.allocateCostsToShipments(shipments);
        saveShipments(shipments);
        costRepository.save(cost);

        return converter.toDto(cost);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipmentCostDto submit(Long id) {
        var cost = costRepository.findByIdForSummary(id)
            .orElseThrow(() -> BusinessException.of("成本单不存在"));

        AssertionUtils.must(cost.getStatus() == BulkShipmentCostStatus.DRAFT, "只有草稿可提交");
        AssertionUtils.must(!cost.getMaterialCosts().isEmpty(), "请先添加出货单");
        AssertionUtils.must(cost.getExchangeRates().isEmpty() || cost.hasAllExchangeRates(), "请输入所有币种的汇率");

        for (var mc : cost.getMaterialCosts()) {
            if (mc.getBulkShipment() != null) {
                costCalculator.applyShipmentCost(
                    List.of(mc),
                    mc.getBulkShipment().getShipDate()
                );
            }
        }

        var shipments = shipmentRepository.findByShipmentCost_IdWithDetails(id);
        calculateFobAmounts(cost, shipments);
        saveShipments(shipments);

        cost.setStatus(BulkShipmentCostStatus.EFFECTIVE);
        costRepository.save(cost);

        costCalculator.generateSummary(cost);

        return converter.toDto(cost);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipmentCostDto revoke(Long id) {
        var cost = costRepository.findByIdForSummary(id)
            .orElseThrow(() -> BusinessException.of("成本单不存在"));

        AssertionUtils.must(cost.getStatus() == BulkShipmentCostStatus.EFFECTIVE, "只有生效可撤销");

        costCalculator.revokeShipmentCost(cost.getMaterialCosts());

        costCalculator.deleteSummary(cost.getId());

        cost.setStatus(BulkShipmentCostStatus.DRAFT);
        costRepository.save(cost);

        return converter.toDto(cost);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (id == null) return;

        var cost = costRepository.findById(id).orElse(null);
        if (cost == null) return;

        AssertionUtils.must(cost.getStatus() == BulkShipmentCostStatus.DRAFT, "仅草稿状态可删除");

        var shipments = shipmentRepository.findByShipmentCost_Id(id);
        for (var shipment : shipments) {
            shipment.setShipmentCost(null);
            shipment.setIsCost(false);
            shipment.setMaterialCostUsd(BigDecimal.ZERO);
            shipment.setTotalCostUsd(BigDecimal.ZERO);
            shipmentRepository.save(shipment);
        }

        for (var mc : cost.getMaterialCosts()) {
            mc.setBulkShipment(null);
        }

        costRepository.delete(cost);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipmentCostDto updateCosts(BulkShipmentCostSaveCommand command) {
        AssertionUtils.must(command.getId() != null, "ID不能为空");

        var cost = costRepository.require(command.getId(), "成本单不存在");

        AssertionUtils.must(cost.getStatus() == BulkShipmentCostStatus.DRAFT, "只有草稿可编辑");

        cost.setCommissionCost1(command.getCommissionCost1() != null ? command.getCommissionCost1() : BigDecimal.ZERO);
        cost.setCommissionCost2(command.getCommissionCost2() != null ? command.getCommissionCost2() : BigDecimal.ZERO);
        cost.setTaxCostUsd(command.getTaxCostUsd() != null ? command.getTaxCostUsd() : BigDecimal.ZERO);
        cost.setCustomsDeclarationDate(command.getCustomsDeclarationDate());
        cost.setOtherCost(command.getOtherCost() != null ? command.getOtherCost() : BigDecimal.ZERO);
        cost.setFabricAccessoryExportFreightUsd(command.getFabricAccessoryExportFreightUsd() != null ? command.getFabricAccessoryExportFreightUsd() : BigDecimal.ZERO);

        var shipments = shipmentRepository.findByShipmentCost_Id(command.getId());
        recalculateShippingCostDetailsUsd(cost);
        calculateUsdCosts(cost, shipments);
        cost.calculateUsdTotals();
        cost.calculateProfit();
        cost.allocateCostsToShipments(shipments);
        calculateFobAmounts(cost, shipments);
        saveShipments(shipments);

        costRepository.save(cost);

        return converter.toDto(cost);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipmentCostDto updateCustomsTaxRates(Long costId, List<BulkShipmentCustomsTaxRateCommand> commands) {
        AssertionUtils.must(costId != null, "成本单ID不能为空");
        AssertionUtils.must(commands != null && !commands.isEmpty(), "报关税率数据不能为空");

        var cost = costRepository.require(costId, "成本单不存在");
        AssertionUtils.must(cost.getStatus() == BulkShipmentCostStatus.DRAFT, "只有草稿可编辑");

        var shipments = shipmentRepository.findByShipmentCost_Id(costId);
        Map<Long, BulkShipment> shipmentMap = shipments.stream()
            .collect(Collectors.toMap(BulkShipment::getId, s -> s));

        for (var cmd : commands) {
            var shipment = shipmentMap.get(cmd.getShipmentId());
            if (shipment != null && cmd.getCustomsTaxRate() != null) {
                shipment.setCustomsTaxRate(cmd.getCustomsTaxRate());
            }
        }

        calculateFobAmounts(cost, shipments);
        saveShipments(shipments);
        cost.calculateProfit();
        costRepository.save(cost);

        return converter.toDto(cost);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipmentCostDto recalculate(Long costId) {
        AssertionUtils.must(costId != null, "成本单ID不能为空");

        var cost = costRepository.require(costId, "成本单不存在");

        AssertionUtils.must(cost.getStatus() == BulkShipmentCostStatus.DRAFT, "只有草稿状态可重新计算");

        var shipments = shipmentRepository.findByShipmentCost_IdWithDetails(costId);

        cost.getMaterialCosts().clear();
        cost.getShippingCostDetails().clear();

        for (var shipment : shipments) {
            var materialCosts = costCalculator.calculateMaterialCosts(shipment);

            for (var mc : materialCosts) {
                mc.setBulkShipment(shipment);
                mc.setBulkShipmentId(shipment.getId());
                mc.setShipDate(shipment.getShipDate());
                cost.addMaterialCost(mc);
            }

            shipmentRepository.save(shipment);
        }

        collectCurrencies(cost, shipments);
        generateShippingCostDetails(cost, shipments);
        calculateUsdCosts(cost, shipments);
        calculateForeignExchangeAmount(cost, shipments);
        cost.calculateTotalShipQuantity(shipments);
        cost.calculateProfit();
        cost.allocateCostsToShipments(shipments);
        calculateFobAmounts(cost, shipments);
        saveShipments(shipments);
        costRepository.save(cost);

        return costRepository.findByIdWithDetails(costId)
            .map(converter::toDto)
            .orElse(null);
    }

    private void collectCurrencies(BulkShipmentCost cost, List<BulkShipment> shipments) {
        Set<String> currencies = new HashSet<>();

        for (var shipment : shipments) {
            if (shipment.getProductionSchedule() != null && shipment.getProductionSchedule().getCurrency() != null) {
                var currency = shipment.getProductionSchedule().getCurrency();
                if (!SystemConstants.CURRENCY_USD.equals(currency)) {
                    currencies.add(currency);
                }
            }
        }

        for (var mc : cost.getMaterialCosts()) {
            if (mc.getCurrency() != null && !SystemConstants.CURRENCY_USD.equals(mc.getCurrency())) {
                currencies.add(mc.getCurrency());
            }
        }

        collectBookingFeeCurrencies(currencies, shipments);

        var exchangeRates = cost.getExchangeRates();
        if (exchangeRates != null) {
            exchangeRates.clear();
        } else {
            cost.setExchangeRates(new ArrayList<>());
        }
        if (!currencies.isEmpty()) {
            ExchangeRateList rates = exchangeRateProvider.findAll(YearMonth.now(), currencies);
            for (var currency : currencies) {
                var er = cost.findOrCreateExchangeRate(currency);
                er.setRate(rates.get(currency).orElse(null));
            }
        }
    }

    private void collectBookingFeeCurrencies(Set<String> currencies, List<BulkShipment> shipments) {
        Set<Long> bookingIds = shipments.stream()
            .map(BulkShipment::getDeliveryBookingId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        if (bookingIds.isEmpty()) {
            return;
        }

        var fees = deliveryBookingFeeRepository.findByDeliveryBookingIdIn(new ArrayList<>(bookingIds));
        for (var fee : fees) {
            if (fee.getCurrency() != null && !SystemConstants.CURRENCY_USD.equals(fee.getCurrency())) {
                currencies.add(fee.getCurrency());
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipmentCostDto updateExchangeRates(Long costId, List<CurrencyExchangeRate> rates) {
        AssertionUtils.must(costId != null, "成本单ID不能为空");
        AssertionUtils.must(rates != null && !rates.isEmpty(), "汇率列表不能为空");

        var cost = costRepository.require(costId, "成本单不存在");
        AssertionUtils.must(cost.getStatus() == BulkShipmentCostStatus.DRAFT, "只有草稿状态可编辑汇率");

        for (var rate : rates) {
            if (rate.getCurrency() != null && rate.getRate() != null) {
                cost.updateExchangeRate(rate.getCurrency(), rate.getRate());
            }
        }

        var shipments = shipmentRepository.findByShipmentCost_IdWithDetails(costId);
        recalculateShippingCostDetailsUsd(cost);
        calculateUsdCosts(cost, shipments);
        calculateForeignExchangeAmount(cost, shipments);

        cost.calculateTotalShipQuantity(shipments);
        cost.calculateProfit();

        costRepository.save(cost);
        return converter.toDto(cost);
    }

    private void calculateUsdCosts(BulkShipmentCost cost, List<BulkShipment> shipments) {
        Map<String, BigDecimal> rateMap = cost.getRateMap();

        for (var mc : cost.getMaterialCosts()) {
            var currency = mc.getCurrency();
            var amount = mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO;

            if (SystemConstants.CURRENCY_USD.equals(currency)) {
                mc.setConsumeAmountUsd(amount);
            } else if (SystemConstants.CURRENCY_CNY.equals(currency)) {
                var taxRate = mc.getTaxRate() != null ? mc.getTaxRate() : BigDecimal.ZERO;
                var rate = rateMap.get(currency);
                if (rate != null && rate.compareTo(BigDecimal.ZERO) > 0) {
                    if (taxRate.compareTo(BigDecimal.ZERO) > 0) {
                        BigDecimal divisor = BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
                        mc.setConsumeAmountUsd(amount.divide(divisor.multiply(rate), 2, RoundingMode.HALF_UP));
                    } else {
                        mc.setConsumeAmountUsd(amount.divide(rate, 2, RoundingMode.HALF_UP));
                    }
                } else {
                    mc.setConsumeAmountUsd(BigDecimal.ZERO);
                }
            } else {
                var rate = rateMap.get(currency);
                if (rate != null && rate.compareTo(BigDecimal.ZERO) > 0) {
                    mc.setConsumeAmountUsd(amount.divide(rate, 2, RoundingMode.HALF_UP));
                } else {
                    mc.setConsumeAmountUsd(BigDecimal.ZERO);
                }
            }
        }

        for (var shipment : shipments) {
            var materialCostUsd = cost.getMaterialCosts().stream()
                .filter(mc -> mc.getBulkShipmentId() != null && mc.getBulkShipmentId().equals(shipment.getId()))
                .map(BulkMaterialCost::getConsumeAmountUsd)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            shipment.setMaterialCostUsd(materialCostUsd);

            var shippingCostUsd = cost.getShippingCostDetails().stream()
                .filter(d -> d.getBulkShipmentId() != null && d.getBulkShipmentId().equals(shipment.getId()))
                .map(BulkShipmentCostDetail::getShippingCostUsd)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            shipment.setShippingCostUsd(shippingCostUsd);

            var processingCurrency = shipment.getProductionSchedule() != null 
                ? shipment.getProductionSchedule().getCurrency() : null;
            var processingCost = shipment.getProcessingCost() != null 
                ? shipment.getProcessingCost() : BigDecimal.ZERO;
            
            BigDecimal processingCostUsd;
            if (SystemConstants.CURRENCY_USD.equals(processingCurrency)) {
                processingCostUsd = processingCost;
            } else if (SystemConstants.CURRENCY_CNY.equals(processingCurrency)) {
                var taxRate = shipment.getProductionSchedule() != null 
                    && shipment.getProductionSchedule().getContract() != null 
                    ? shipment.getProductionSchedule().getContract().getTaxRate() : BigDecimal.ZERO;
                var rate = rateMap.get(processingCurrency);
                if (rate != null && rate.compareTo(BigDecimal.ZERO) > 0) {
                    if (taxRate.compareTo(BigDecimal.ZERO) > 0) {
                        BigDecimal divisor = BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
                        processingCostUsd = processingCost.divide(divisor.multiply(rate), 2, RoundingMode.HALF_UP);
                    } else {
                        processingCostUsd = processingCost.divide(rate, 2, RoundingMode.HALF_UP);
                    }
                } else {
                    processingCostUsd = BigDecimal.ZERO;
                }
            } else if (processingCurrency != null) {
                var rate = rateMap.get(processingCurrency);
                processingCostUsd = rate != null && rate.compareTo(BigDecimal.ZERO) > 0 
                    ? processingCost.divide(rate, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            } else {
                processingCostUsd = BigDecimal.ZERO;
            }
            shipment.setProcessingCostUsd(processingCostUsd);

            shipment.calculateTotalCostUsd();
            shipmentRepository.save(shipment);
        }

        var totalProcessingCostUsd = shipments.stream()
            .map(BulkShipment::getProcessingCostUsd)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        cost.setProcessingCostUsd(totalProcessingCostUsd);

        cost.calculateUsdTotals();
    }

    private void recalculateShippingCostDetailsUsd(BulkShipmentCost cost) {
        Map<String, BigDecimal> rateMap = cost.getRateMap();

        for (var detail : cost.getShippingCostDetails()) {
            if (detail.getCurrency() != null && detail.getShippingCostOriginal() != null) {
                String currency = detail.getCurrency();
                BigDecimal originalAmount = detail.getShippingCostOriginal();
                BigDecimal rate = rateMap.getOrDefault(currency, BigDecimal.ONE);
                BigDecimal usdAmount;

                if (SystemConstants.CURRENCY_USD.equals(currency)) {
                    rate = BigDecimal.ONE;
                    usdAmount = originalAmount;
                } else if (SystemConstants.CURRENCY_CNY.equals(currency)) {
                    usdAmount = rate.compareTo(BigDecimal.ZERO) > 0
                        ? originalAmount.divide(rate, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
                } else {
                    usdAmount = originalAmount.divide(rate, 2, RoundingMode.HALF_UP);
                }

                detail.setRate(rate);
                detail.setShippingCostUsd(usdAmount);
            }
        }

        BigDecimal totalShippingCost = cost.getShippingCostDetails().stream()
            .map(BulkShipmentCostDetail::getShippingCostUsd)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        cost.setShippingCost(totalShippingCost);
    }

private void generateShippingCostDetails(BulkShipmentCost cost, List<BulkShipment> shipments) {
        cost.getShippingCostDetails().clear();

        Map<String, BigDecimal> rateMap = cost.getRateMap();

        List<Long> shipmentIds = shipments.stream()
            .map(BulkShipment::getId)
            .filter(Objects::nonNull)
            .toList();

        if (shipmentIds.isEmpty()) return;

        var allocations = feeAllocationRepository.findByBulkShipmentIdInWithDetails(shipmentIds);

        if (allocations.isEmpty()) return;

        Map<Long, DeliveryBookingFee> feeMap = new HashMap<>();
        Map<Long, DeliveryBooking> bookingMap = new HashMap<>();

        for (var allocation : allocations) {
            var fee = allocation.getDeliveryBookingFee();
            if (fee != null && !feeMap.containsKey(fee.getId())) {
                feeMap.put(fee.getId(), fee);
            }
            var booking = allocation.getDeliveryBooking();
            if (booking != null && !bookingMap.containsKey(booking.getId())) {
                bookingMap.put(booking.getId(), booking);
            }
        }

        Map<Long, BulkShipment> shipmentMap = shipments.stream()
            .collect(Collectors.toMap(BulkShipment::getId, s -> s));

        for (var allocation : allocations) {
            var shipment = shipmentMap.get(allocation.getBulkShipmentId());
            var fee = feeMap.get(allocation.getDeliveryBookingFeeId());
            var booking = bookingMap.get(allocation.getDeliveryBookingId());

            if (shipment == null || fee == null || booking == null) continue;

            String currency = allocation.getCurrency();
            BigDecimal originalAmount = allocation.getAllocatedAmount();

            BigDecimal rate = rateMap.getOrDefault(currency, BigDecimal.ONE);
            BigDecimal usdAmount;
            if (SystemConstants.CURRENCY_USD.equals(currency)) {
                rate = BigDecimal.ONE;
                usdAmount = originalAmount;
            } else if (SystemConstants.CURRENCY_CNY.equals(currency)) {
                usdAmount = rate.compareTo(BigDecimal.ZERO) > 0
                    ? originalAmount.divide(rate, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            } else {
                usdAmount = originalAmount.divide(rate, 2, RoundingMode.HALF_UP);
            }

            var detail = new BulkShipmentCostDetail();
            detail.setShipmentCost(cost);
            detail.setBulkShipment(shipment);
            detail.setBulkShipmentId(shipment.getId());
            detail.setBookingId(booking.getId());
            detail.setBookingNo(booking.getNo() != null ? booking.getNo().toString() : null);
            detail.setDeliveryBookingFeeId(fee.getId());
            detail.setFeeType(fee.getFeeType());
            detail.setFeeTypeCate(getFeeTypeCate(fee.getFeeType()));
            if (fee.getForwarder() != null) {
                detail.setForwarderName(fee.getForwarder().getShortName() != null
                    ? fee.getForwarder().getShortName()
                    : fee.getForwarder().getName());
            }
            detail.setInvoiceNo(shipment.getInvoiceNo());
            detail.setShipDate(shipment.getShipDate());
            detail.setShipQuantity(shipment.getShipQuantity());
            detail.setCurrency(currency);
            detail.setShippingCostOriginal(originalAmount);
            detail.setRate(rate);
            detail.setShippingCostUsd(usdAmount);

            if (fee.getSettlement() != null && fee.getSettlement().getPayer() != null) {
                detail.setPayer(fee.getSettlement().getPayer());
                detail.setPayerName(fee.getSettlement().getPayer().getShortName() != null
                    ? fee.getSettlement().getPayer().getShortName()
                    : fee.getSettlement().getPayer().getName());
            }

            cost.getShippingCostDetails().add(detail);
        }

        BigDecimal totalShippingCost = cost.getShippingCostDetails().stream()
            .map(BulkShipmentCostDetail::getShippingCostUsd)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        cost.setShippingCost(totalShippingCost);
    }

private BigDecimal getAllocationWeight(BulkShipment shipment, FeeAllocationMethod method) {
        if (method == null) {
            method = FeeAllocationMethod.QUANTITY;
        }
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

    private BigDecimal getShipmentTaxRate(BulkShipment shipment) {
        if (shipment == null) return BigDecimal.ZERO;
        if (shipment.getProductionSchedule() == null) return BigDecimal.ZERO;
        if (shipment.getProductionSchedule().getContract() == null) return BigDecimal.ZERO;
        return shipment.getProductionSchedule().getContract().getTaxRate() != null
            ? shipment.getProductionSchedule().getContract().getTaxRate() : BigDecimal.ZERO;
    }

    private void calculateForeignExchangeAmount(BulkShipmentCost cost, List<BulkShipment> shipments) {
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

        BigDecimal totalOriginalAmount = shipments.stream()
            .filter(s -> s.getTotalAmount() != null)
            .map(BulkShipment::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, BigDecimal> rateMap = cost.getRateMap();

        if (SystemConstants.CURRENCY_USD.equals(baseCurrency)) {
            cost.setForeignExchangeAmount(totalOriginalAmount);
        } else {
            var rate = rateMap.get(baseCurrency);
            if (rate != null && rate.compareTo(BigDecimal.ZERO) > 0) {
                cost.setForeignExchangeAmount(totalOriginalAmount.divide(rate, 2, RoundingMode.HALF_UP));
            } else {
                cost.setForeignExchangeAmount(BigDecimal.ZERO);
            }
        }
    }

    private String getFeeTypeCate(String feeType) {
        if (StringUtils.isBlank(feeType)) return null;
        return dictionaryReader.getEntry(SystemConstants.DICTIONARY_FEE_TYPE, feeType)
            .map(entry -> entry.getAttribute("cate"))
            .orElse(null);
    }

    private void saveShipments(List<BulkShipment> shipments) {
        for (var shipment : shipments) {
            shipment.calculateTotalCostUsd();
            shipmentRepository.save(shipment);
        }
    }

    private void calculateFobAmounts(BulkShipmentCost cost, List<BulkShipment> shipments) {
        var shippingDetails = cost.getShippingCostDetails();
        if (shippingDetails == null || shipments.isEmpty()) return;

        var rateMap = cost.getRateMap();
        var cnyRate = rateMap.getOrDefault(SystemConstants.CURRENCY_CNY, BigDecimal.ONE);

        Map<Long, List<BulkShipmentCostDetail>> detailsByShipment = shippingDetails.stream()
            .filter(d -> d.getBulkShipmentId() != null)
            .collect(Collectors.groupingBy(BulkShipmentCostDetail::getBulkShipmentId));

        for (var shipment : shipments) {
            var materialCostUsd = shipment.getMaterialCostUsd() != null ? shipment.getMaterialCostUsd() : BigDecimal.ZERO;
            var processingCostUsd = shipment.getProcessingCostUsd() != null ? shipment.getProcessingCostUsd() : BigDecimal.ZERO;

            var shipmentDetails = detailsByShipment.getOrDefault(shipment.getId(), List.of());
            var originPortFeeUsd = shipmentDetails.stream()
                .filter(d -> SystemConstants.FEE_TYPE_CATE_ORIGIN_PORT.equals(d.getFeeTypeCate()))
                .map(d -> d.getShippingCostUsd() != null ? d.getShippingCostUsd() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            var fobAmountUsd = materialCostUsd.add(processingCostUsd).add(originPortFeeUsd);
            shipment.setFobAmountUsd(fobAmountUsd);

            var shipQuantity = shipment.getShipQuantity() != null && shipment.getShipQuantity() > 0
                ? BigDecimal.valueOf(shipment.getShipQuantity()) : BigDecimal.ONE;
            var customsUnitPrice = fobAmountUsd.divide(shipQuantity, 4, RoundingMode.HALF_UP);
            shipment.setCustomsUnitPrice(customsUnitPrice);

            var customsTaxRate = shipment.getCustomsTaxRate() != null ? shipment.getCustomsTaxRate() : BigDecimal.ZERO;
            var customsTaxAmountUsd = customsUnitPrice.multiply(customsTaxRate)
                .multiply(shipQuantity)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            shipment.setCustomsTaxAmountUsd(customsTaxAmountUsd);
        }

        var totalCustomsTaxUsd = shipments.stream()
            .map(s -> s.getCustomsTaxAmountUsd() != null ? s.getCustomsTaxAmountUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        cost.setTaxCostUsd(totalCustomsTaxUsd);
    }
}
