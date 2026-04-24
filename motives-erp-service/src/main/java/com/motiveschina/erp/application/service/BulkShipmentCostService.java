package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BulkShipmentCostConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.CostCalculator;
import com.motiveschina.erp.application.manager.GarmentInvoiceCounterpartManager;
import com.motiveschina.erp.application.model.dto.BulkMaterialCostDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostDetailDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.OtherFeeSimpleDto;
import com.motiveschina.erp.application.model.query.BulkShipmentCostQuery;
import com.motiveschina.erp.application.model.command.BulkShipmentCostSaveCommand;
import com.motiveschina.erp.application.model.command.BulkShipmentCustomsTaxRateCommand;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCostFreight;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCostRepository;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostDetail;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostDetailRepository;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostOtherFee;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostOtherFeeRepository;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostRepository;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostStatus;
import com.motiveschina.erp.domain.bulk.cost.CurrencyExchangeRate;
import com.motiveschina.erp.domain.bulk.cost.FeeTypeCate;
import com.motiveschina.erp.domain.financial.OtherFee;
import com.motiveschina.erp.domain.financial.OtherFeeCostStatus;
import com.motiveschina.erp.domain.financial.OtherFeeRepository;
import com.motiveschina.erp.domain.financial.OtherFeeStatus;
import com.motiveschina.erp.domain.shared.model.PayeeType;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFee;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFeeAllocation;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFeeAllocationRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFeeRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.delivery.core.FeeAllocationMethod;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipmentRepository;
import com.motiveschina.erp.domain.shared.constants.Currency;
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
    private final DeliveryBookingFeeRepository deliveryBookingFeeRepository;
    private final DeliveryBookingFeeAllocationRepository feeAllocationRepository;
    private final MaterialPurchaseShipmentRepository materialPurchaseShipmentRepository;
    private final DictionaryReader dictionaryReader;
    private final OtherFeeRepository otherFeeRepository;
    private final BulkShipmentCostOtherFeeRepository costOtherFeeRepository;
    private final GarmentInvoiceCounterpartManager garmentInvoiceCounterpartManager;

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
        return shippingCostDetailRepository.findByShipmentCostIdWithPayer(costId)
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
        allocateMaterialFreightCosts(cost, allShipments);
        calculateMaterialExportCost(cost);
        generateShippingCostDetails(cost, allShipments);
        calculateUsdCosts(cost, allShipments);
        calculateForeignExchangeAmount(cost, allShipments);
        cost.calculateCommissionCosts();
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

        // 释放当前成本单占用的所有费用分摊，后续重新计算时会重新占用
        feeAllocationRepository.releaseByBulkShipmentCostId(costId);

        var shipments = shipmentRepository.findByShipmentCost_IdWithDetails(costId);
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

        for (var shipment : shipments) {
            garmentInvoiceCounterpartManager.autoCreateIfNeeded(shipment);
        }

        return converter.toDto(cost);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipmentCostDto revoke(Long id) {
        var cost = costRepository.findByIdForSummary(id)
            .orElseThrow(() -> BusinessException.of("成本单不存在"));

        AssertionUtils.must(cost.getStatus() == BulkShipmentCostStatus.EFFECTIVE, "只有生效可撤销");

        var shipments = shipmentRepository.findByShipmentCost_Id(id);
        for (var shipment : shipments) {
            garmentInvoiceCounterpartManager.checkAndDeleteDraftCounterpart(shipment);
        }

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

        // 释放占用的费用分摊
        feeAllocationRepository.releaseByBulkShipmentCostId(id);

        costRepository.delete(cost);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipmentCostDto updateCosts(BulkShipmentCostSaveCommand command) {
        AssertionUtils.must(command.getId() != null, "ID不能为空");

        var cost = costRepository.require(command.getId(), "成本单不存在");

        AssertionUtils.must(cost.getStatus() == BulkShipmentCostStatus.DRAFT, "只有草稿可编辑");

        cost.setCommissionRate1(command.getCommissionRate1());
        cost.setCommissionRate2(command.getCommissionRate2());
        cost.setCustomsDeclarationDate(command.getCustomsDeclarationDate());
        cost.setOtherCost(command.getOtherCost() != null ? command.getOtherCost() : BigDecimal.ZERO);
        cost.setMaterialExportCostUsd(command.getMaterialExportCostUsd() != null ? command.getMaterialExportCostUsd() : BigDecimal.ZERO);

        var shipments = shipmentRepository.findByShipmentCost_Id(command.getId());
        recalculateShippingCostDetailsUsd(cost);
        calculateUsdCosts(cost, shipments);
        cost.calculateCommissionCosts();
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

            shipment.tidy();
            shipmentRepository.save(shipment);
        }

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
                if (!Currency.USD.equals(currency)) {
                    currencies.add(currency);
                }
            }
        }

        for (var mc : cost.getMaterialCosts()) {
            if (mc.getCurrency() != null && !Currency.USD.equals(mc.getCurrency())) {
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
            if (fee.getCurrency() != null && !Currency.USD.equals(fee.getCurrency())) {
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
        cost.calculateCommissionCosts();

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

            if (Currency.USD.equals(currency)) {
                mc.setConsumeAmountUsd(amount);
            } else if (Currency.CNY.equals(currency)) {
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
                .map(BulkShipmentCostDetail::getShippingCostUsd)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            shipment.setShippingCostUsd(shippingCostUsd);

            var processingCurrency = shipment.getProductionSchedule() != null
                ? shipment.getProductionSchedule().getCurrency() : null;
            var processingCost = shipment.getProcessingCost() != null
                ? shipment.getProcessingCost() : BigDecimal.ZERO;

            BigDecimal processingCostUsd;
            if (Currency.USD.equals(processingCurrency)) {
                processingCostUsd = processingCost;
            } else if (Currency.CNY.equals(processingCurrency)) {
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

                if (Currency.USD.equals(currency)) {
                    rate = BigDecimal.ONE;
                    usdAmount = originalAmount;
                } else if (Currency.CNY.equals(currency)) {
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
            if (Currency.USD.equals(currency)) {
                rate = BigDecimal.ONE;
                usdAmount = originalAmount;
            } else if (Currency.CNY.equals(currency)) {
                usdAmount = rate.compareTo(BigDecimal.ZERO) > 0
                    ? originalAmount.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            } else {
                usdAmount = originalAmount.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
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

            if (fee.getCompany() != null) {
                detail.setPayer(fee.getCompany());
                detail.setPayerName(fee.getCompany().getShortName() != null
                    ? fee.getCompany().getShortName()
                    : fee.getCompany().getName());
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

        if (Currency.USD.equals(baseCurrency)) {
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

    private String getFeeTypeCate(String feeType) {
        if (StringUtils.isBlank(feeType)) return null;
        return dictionaryReader.getEntry(SystemConstants.DICTIONARY_FEE_TYPE, feeType)
            .map(entry -> entry.getAttribute("cate"))
            .orElse(null);
    }

    private FeeTypeCate getFeeTypeCateEnum(String feeType) {
        if (StringUtils.isBlank(feeType)) return null;
        var cate = dictionaryReader.getEntry(SystemConstants.DICTIONARY_FEE_TYPE, feeType)
            .map(entry -> entry.getAttribute("cate"))
            .orElse(null);
        if (StringUtils.isBlank(cate)) return null;
        try {
            return FeeTypeCate.valueOf(cate);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private void saveShipments(List<BulkShipment> shipments) {
        for (var shipment : shipments) {
            shipment.calculateTotalCostUsd();
            shipmentRepository.save(shipment);
        }
    }

    // 公式：FOB金额(USD) = 物料成本(USD) + 加工成本(USD) + 启运港费用(USD)
    // 公式：报关单价(USD) = FOB金额 / 出货数量
    // 公式：报关税金(USD) = 报关单价 × 报关税率 × 出货数量 / 100
    private void calculateFobAmounts(BulkShipmentCost cost, List<BulkShipment> shipments) {
        var shippingDetails = cost.getShippingCostDetails();
        if (shippingDetails == null || shipments.isEmpty()) return;

        var rateMap = cost.getRateMap();
        var cnyRate = rateMap.getOrDefault(Currency.CNY, BigDecimal.ONE);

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

    /**
     * 分摊物料出运费用到物料成本明细
     * <p>
     * 当物料出运产生船务费用（海运费、报关费、港杂费等）时，
     * 这些费用已通过 DeliveryBookingFeeAllocation 分摊到 MaterialPurchaseShipment。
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
    private void allocateMaterialFreightCosts(BulkShipmentCost cost, List<BulkShipment> shipments) {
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
        var receiptItemIds = cost.getMaterialCosts().stream()
            .map(mc -> mc.getReceiptItem() != null ? mc.getReceiptItem().getId() : null)
            .filter(Objects::nonNull)
            .distinct()
            .toList();

        if (receiptItemIds.isEmpty()) {
            return;
        }

        // 2. 查询这些 receiptItem 对应的物料出运单
        var materialShipments = materialPurchaseShipmentRepository.findByReceiptItem_IdIn(receiptItemIds);
        if (materialShipments.isEmpty()) {
            return;
        }

        var materialShipmentIds = materialShipments.stream()
            .map(MaterialPurchaseShipment::getId)
            .filter(Objects::nonNull)
            .toList();

        // 3. 查询物料出运的费用分摊（过滤已占用或已被当前成本单占用）
        var allocations = feeAllocationRepository.findByMaterialPurchaseShipmentIdInWithFeeAndNotUsed(materialShipmentIds, cost.getId());
        if (allocations.isEmpty()) {
            return;
        }

        // 4. 构建数据映射
        var shipmentMap = materialShipments.stream()
            .collect(Collectors.toMap(MaterialPurchaseShipment::getId, s -> s));

        var rateMap = cost.getRateMap();

        // 5. 按 receiptItem 分组物料出运单
        Map<Long, List<MaterialPurchaseShipment>> shipmentsByReceiptItem = materialShipments.stream()
            .filter(s -> s.getReceiptItem() != null)
            .collect(Collectors.groupingBy(s -> s.getReceiptItem().getId()));

        // 6. 按 materialShipmentId 分组费用分摊
        Map<Long, List<DeliveryBookingFeeAllocation>> allocationsByShipment = allocations.stream()
            .collect(Collectors.groupingBy(DeliveryBookingFeeAllocation::getMaterialPurchaseShipmentId));

        // 7. 按 receiptItem + feeType 分组物料成本明细
        Map<Long, List<BulkMaterialCost>> mcByReceiptItem = cost.getMaterialCosts().stream()
            .filter(mc -> mc.getReceiptItem() != null)
            .collect(Collectors.groupingBy(mc -> mc.getReceiptItem().getId()));

        // 8. 分摊计算（每条费用分摊记录单独处理，不合并）
        for (var entry : mcByReceiptItem.entrySet()) {
            var receiptItemId = entry.getKey();
            var materialCosts = entry.getValue();

            var relatedShipments = shipmentsByReceiptItem.get(receiptItemId);
            if (relatedShipments == null || relatedShipments.isEmpty()) {
                continue;
            }

            // 计算总出运数量
            BigDecimal totalShipmentQty = relatedShipments.stream()
                .map(MaterialPurchaseShipment::getShipQuantity)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (totalShipmentQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            // 判断是否包含末次出货
            boolean hasFinalShipment = materialCosts.stream()
                .anyMatch(mc -> mc.getBulkShipment() != null
                    && Boolean.TRUE.equals(mc.getBulkShipment().getIsFinal()));

            // 遍历每条费用分摊记录，单独进行二次分摊
            for (var shipment : relatedShipments) {
                var shipmentAllocations = allocationsByShipment.get(shipment.getId());
                if (shipmentAllocations == null) continue;

                for (var allocation : shipmentAllocations) {
                    var fee = allocation.getDeliveryBookingFee();
                    if (fee == null) continue;

                    var feeType = fee.getFeeType();
                    var sourceCurrency = allocation.getCurrency();
                    var totalFeeOriginal = allocation.getAllocatedAmount() != null
                        ? allocation.getAllocatedAmount() : BigDecimal.ZERO;

                    if (totalFeeOriginal.compareTo(BigDecimal.ZERO) <= 0) {
                        continue;
                    }

                    // 计算原币金额对应的美元金额
                    BigDecimal totalFeeUsd;
                    if (Currency.USD.equals(sourceCurrency)) {
                        totalFeeUsd = totalFeeOriginal;
                    } else {
                        var rate = rateMap.getOrDefault(sourceCurrency, BigDecimal.ONE);
                        if (rate.compareTo(BigDecimal.ZERO) > 0) {
                            totalFeeUsd = totalFeeOriginal.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                        } else {
                            totalFeeUsd = BigDecimal.ZERO;
                        }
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
                        if (Currency.USD.equals(sourceCurrency)) {
                            allocatedUsd = allocatedOriginal;
                        } else {
                            var rate = rateMap.getOrDefault(sourceCurrency, BigDecimal.ONE);
                            if (rate.compareTo(BigDecimal.ZERO) > 0) {
                                allocatedUsd = allocatedOriginal.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                            } else {
                                allocatedUsd = BigDecimal.ZERO;
                            }
                        }

                        // 创建费用明细
                        var freight = new BulkMaterialCostFreight();
                        freight.setMaterialCost(mc);
                        freight.setMaterialPurchaseShipment(allocation.getMaterialPurchaseShipment());
                        freight.setDeliveryBookingFeeId(allocation.getDeliveryBookingFeeId());
                        freight.setFeeType(feeType);
                        freight.setFeeTypeCate(getFeeTypeCateEnum(feeType));

                        freight.setCurrency(sourceCurrency);
                        freight.setAllocatedAmountOriginal(allocatedOriginal);
                        freight.setAllocatedAmountUsd(allocatedUsd);

                        if (fee.getCompany() != null) {
                            freight.setPayer(fee.getCompany());
                            freight.setPayerName(fee.getCompany().getShortName() != null
                                ? fee.getCompany().getShortName()
                                : fee.getCompany().getName());
                        }

                        mc.getFreightCosts().add(freight);
                    }
                }
            }
        }

        // 9. 设置费用分摊的占用标记
        if (!allocations.isEmpty()) {
            var usedAllocationIds = allocations.stream()
                .map(DeliveryBookingFeeAllocation::getId)
                .filter(Objects::nonNull)
                .toList();
            feeAllocationRepository.occupyByIds(usedAllocationIds, cost.getId());
        }
    }

    /**
     * 自动汇总物料出运费用分摊到物料出口费用
     * <p>
     * 将所有物料成本明细的出运费用分摊汇总，设置到 materialExportCostUsd 字段
     * </p>
     */
    private void calculateMaterialExportCost(BulkShipmentCost cost) {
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

    private BigDecimal convertToUsd(BigDecimal amount, String currency, Map<String, BigDecimal> rateMap) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        if (Currency.USD.equals(currency)) {
            return amount;
        }

        var rate = rateMap.getOrDefault(currency, BigDecimal.ONE);
        if (rate.compareTo(BigDecimal.ZERO) <= 0) {
            return amount;
        }

        return amount.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

    @Transactional(readOnly = true)
    public List<OtherFeeSimpleDto> listAvailableOtherFees(Long costId) {
        var cost = costRepository.require(costId);
        return otherFeeRepository.findAll().stream()
            .filter(f -> f.getStatus() == OtherFeeStatus.SUBMITTED)
            .filter(f -> f.getCostStatus() == null || f.getCostStatus() == OtherFeeCostStatus.NOT_INCLUDED)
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
    public BulkShipmentCostDto linkOtherFee(Long costId, Long otherFeeId) {
        var cost = costRepository.require(costId);
        AssertionUtils.must(cost.getStatus() == BulkShipmentCostStatus.DRAFT, "只有草稿可编辑");

        var otherFee = otherFeeRepository.require(otherFeeId);
        AssertionUtils.must(otherFee.getStatus() == OtherFeeStatus.SUBMITTED, "费用未提交，无法关联");
        AssertionUtils.must(otherFee.getCostStatus() == null || otherFee.getCostStatus() == OtherFeeCostStatus.NOT_INCLUDED,
            "费用已关联其他成本单");

        var amountUsd = calculateOtherFeeAmountUsd(otherFee, cost);

        var link = new BulkShipmentCostOtherFee();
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
    public BulkShipmentCostDto unlinkOtherFee(Long costId, Long otherFeeId) {
        var cost = costRepository.require(costId);
        AssertionUtils.must(cost.getStatus() == BulkShipmentCostStatus.DRAFT, "只有草稿可编辑");

        var link = costOtherFeeRepository.findByCostId(costId).stream()
            .filter(l -> l.getOtherFee().getId().equals(otherFeeId))
            .findFirst()
            .orElseThrow(() -> BusinessException.of("费用未关联此成本单"));

        var otherFee = link.getOtherFee();
        costOtherFeeRepository.delete(link);

        otherFee.setCostId(null);
        otherFee.setCostStatus(OtherFeeCostStatus.NOT_INCLUDED);
        otherFeeRepository.save(otherFee);

        recalculateOtherCostAndAllocate(cost);

        return converter.toDto(cost);
    }

    private void recalculateOtherCostAndAllocate(BulkShipmentCost cost) {
        var otherCost = calculateOtherFeeTotalUsd(cost.getId());
        cost.setOtherCost(otherCost);

        var shipments = shipmentRepository.findByShipmentCost_Id(cost.getId());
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

    private BigDecimal calculateOtherFeeAmountUsd(OtherFee otherFee, BulkShipmentCost cost) {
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
