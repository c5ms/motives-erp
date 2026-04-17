package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.common.SystemConstants;
import com.motiveschina.erp.application.converter.BulkShipmentCostSummaryConverter;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostSummaryDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostSummaryItemDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostSummaryQueryResultDto;
import com.motiveschina.erp.application.model.query.BulkShipmentCostSummaryQuery;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostDetail;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostRepository;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostStatus;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummary;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryItem;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryRepository;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryCompanyCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryCompanyCost.CostType;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BulkShipmentCostSummaryService {

    private final BulkShipmentCostSummaryRepository summaryRepository;
    private final BulkShipmentCostRepository costRepository;
    private final BulkShipmentCostSummaryConverter converter;
    private final CompanyRepository companyRepository;

    @Transactional(readOnly = true)
    public Optional<BulkShipmentCostSummaryDto> getSummary(Long costId) {
        return summaryRepository.findByShipmentCostId(costId)
            .map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public BulkShipmentCostSummaryQueryResultDto query(BulkShipmentCostSummaryQuery query, Pageable pageable) {
        var spec = Specifications.query(BulkShipmentCost.class)
            .and(query.getCustomerId() != null,
                (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(query.getStyleId() != null,
                (root, q, b) -> b.equal(root.get("style").get("id"), query.getStyleId()))
            .and(query.getSubmitDateStart() != null,
                (root, q, b) -> b.greaterThanOrEqualTo(root.get("updateAt"), query.getSubmitDateStart().atStartOfDay()))
            .and(query.getSubmitDateEnd() != null,
                (root, q, b) -> b.lessThan(root.get("updateAt"), query.getSubmitDateEnd().plusDays(1).atStartOfDay()))
            .and((root, q, b) -> b.equal(root.get("status"), BulkShipmentCostStatus.EFFECTIVE))
            .getSpec();

        var costPage = costRepository.findAll(spec, pageable);
        var costIds = costPage.getContent().stream()
            .map(BulkShipmentCost::getId)
            .toList();

        var result = new BulkShipmentCostSummaryQueryResultDto();

        if (costIds.isEmpty()) {
            result.setPage(new PageImpl<>(java.util.List.of(), pageable, costPage.getTotalElements()));
            result.setCompanyNames(getAllCompanyNames());
            return result;
        }

        var summaries = summaryRepository.findAllById(
            costIds.stream()
                .map(cid -> summaryRepository.findByShipmentCostId(cid))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(BulkShipmentCostSummary::getId)
                .toList()
        );

        var costMap = costPage.getContent().stream()
            .collect(Collectors.toMap(BulkShipmentCost::getId, c -> c));

        var allItems = summaries.stream()
            .flatMap(s -> s.getItems().stream())
            .map(item -> toItemDto(item, costMap.get(item.getSummary().getShipmentCost().getId())))
            .toList();

        if (StringUtils.isNotBlank(query.getInvoiceNo())) {
            allItems = allItems.stream()
                .filter(item -> item.getInvoiceNo() != null && item.getInvoiceNo().contains(query.getInvoiceNo()))
                .toList();
        }

        if (StringUtils.isNotBlank(query.getOrderPo())) {
            allItems = allItems.stream()
                .filter(item -> item.getOrderPo() != null && item.getOrderPo().contains(query.getOrderPo()))
                .toList();
        }

        result.setPage(new PageImpl<>(allItems, pageable, costPage.getTotalElements()));
        result.setCompanyNames(getAllCompanyNames());
        return result;
    }

    private List<String> getAllCompanyNames() {
        return companyRepository.findAll().stream()
            .map(c -> c.getShortName() != null ? c.getShortName() : c.getName())
            .toList();
    }

    private BulkShipmentCostSummaryItemDto toItemDto(BulkShipmentCostSummaryItem item, BulkShipmentCost cost) {
        if (item == null) return null;

        var dto = new BulkShipmentCostSummaryItemDto();
        dto.setId(item.getId());

        if (cost != null) {
            dto.setCostId(cost.getId());
            dto.setCostNo(cost.getNo() != null ? cost.getNo().toString() : null);
            dto.setCustomerId(cost.getCustomer() != null ? cost.getCustomer().getId() : null);
            dto.setCustomerShortName(cost.getCustomer() != null ? cost.getCustomer().getShortName() : null);
            dto.setStyleId(cost.getStyle() != null ? cost.getStyle().getId() : null);
            dto.setStyleNo(cost.getStyle() != null ? cost.getStyle().getStyleNo() : null);

            var shipment = item.getShipment();
            var taxCostUsd = shipment != null && shipment.getCustomsTaxAmountUsd() != null
                ? shipment.getCustomsTaxAmountUsd() : BigDecimal.ZERO;
            var otherCostUsd = shipment != null && shipment.getAllocatedOtherCostUsd() != null
                ? shipment.getAllocatedOtherCostUsd() : BigDecimal.ZERO;
            var forexUsd = shipment != null && shipment.getTotalAmount() != null
                ? shipment.getTotalAmount() : BigDecimal.ZERO;

            dto.setTaxCostUsd(taxCostUsd);
            dto.setOtherCostUsd(otherCostUsd);
            dto.setForeignExchangeAmountUsd(forexUsd);
            dto.setCommissionCost1Usd(item.getCommissionCost1Usd());
            dto.setCommissionCost2Usd(item.getCommissionCost2Usd());

            var fabricAccessoryFreightUsd = shipment != null && shipment.getAllocatedFabricAccessoryExportFreightUsd() != null
                ? shipment.getAllocatedFabricAccessoryExportFreightUsd() : BigDecimal.ZERO;
            dto.setFabricAccessoryExportFreightUsd(fabricAccessoryFreightUsd);
        }

        dto.setShipmentId(item.getShipment() != null ? item.getShipment().getId() : null);
        dto.setInvoiceNo(item.getInvoiceNo());
        dto.setOrderPo(item.getOrderPo());
        dto.setShipDate(item.getShipDate());
        dto.setShipQuantity(item.getShipQuantity());
        dto.setExchangeRate(item.getExchangeRate());
        dto.setFabricCostUsd(item.getFabricCostUsd());
        dto.setFabricCostOriginal(item.getFabricCostOriginal());
        dto.setFabricCostOriginalWithoutTax(item.getFabricCostOriginalWithoutTax());
        dto.setFabricCostCurrency(item.getFabricCostCurrency());
        dto.setAccessoryCostUsd(item.getAccessoryCostUsd());
        dto.setAccessoryCostOriginal(item.getAccessoryCostOriginal());
        dto.setAccessoryCostOriginalWithoutTax(item.getAccessoryCostOriginalWithoutTax());
        dto.setAccessoryCostCurrency(item.getAccessoryCostCurrency());
        dto.setFabricCostRmb(item.getFabricCostRmb());
        dto.setAccessoryCostRmb(item.getAccessoryCostRmb());
        dto.setProcessingCostRmb(item.getProcessingCostRmb());
        dto.setProcessingCostUsd(item.getProcessingCostUsd());
        dto.setProcessingCostOriginal(item.getProcessingCostOriginal());
        dto.setProcessingCostOriginalWithoutTax(item.getProcessingCostOriginalWithoutTax());
        dto.setProcessingCostCurrency(item.getProcessingCostCurrency());
        dto.setProcessingCostWithTaxRmb(item.getProcessingCostWithTaxRmb());
        dto.setTotalUsdCost(item.getTotalUsdCost());
        dto.setTotalRmbCost(item.getTotalRmbCost());

        if (item.getShipment() != null) {
            dto.setEmlHead(item.getShipment().getEmlHead() != null
                ? item.getShipment().getEmlHead().getEmlNo() : null);
            if (item.getShipment().getProductionSchedule() != null
                && item.getShipment().getProductionSchedule().getFactory() != null) {
                var factory = item.getShipment().getProductionSchedule().getFactory();
                dto.setFactoryName(factory.getShortName() != null ? factory.getShortName() : factory.getName());
            }
        }

        var firstCompanyCost = item.getCompanyCosts().stream().findFirst();
        if (firstCompanyCost.isPresent()) {
            dto.setCompanyName(firstCompanyCost.get().getCompanyName());
        }

        var shippingCostUsd = BigDecimal.ZERO;
        if (cost != null && cost.getShippingCostDetails() != null) {
            shippingCostUsd = cost.getShippingCostDetails().stream()
                .filter(d -> d.getBulkShipment() != null
                    && item.getShipment() != null
                    && d.getBulkShipment().getId().equals(item.getShipment().getId()))
                .map(d -> d.getShippingCostUsd() != null ? d.getShippingCostUsd() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        dto.setShippingCostUsd(shippingCostUsd);

        if (cost != null && cost.getShippingCostDetails() != null) {
            var shipmentDetails = cost.getShippingCostDetails().stream()
                .filter(d -> d.getBulkShipment() != null
                    && item.getShipment() != null
                    && d.getBulkShipment().getId().equals(item.getShipment().getId()))
                .toList();

            BigDecimal domesticFreightRmb = BigDecimal.ZERO;
            BigDecimal foreignFreightUsd = BigDecimal.ZERO;
            BigDecimal originPortFeeRmb = BigDecimal.ZERO;
            BigDecimal originPortFeeUsd = BigDecimal.ZERO;
            BigDecimal destPortFeeRmb = BigDecimal.ZERO;
            BigDecimal destPortFeeUsd = BigDecimal.ZERO;

            for (var detail : shipmentDetails) {
                String cate = detail.getFeeTypeCate();
                boolean isRmb = SystemConstants.isRmbCurrency(detail.getCurrency());
                BigDecimal amount = isRmb
                    ? (detail.getShippingCostOriginal() != null ? detail.getShippingCostOriginal() : BigDecimal.ZERO)
                    : (detail.getShippingCostUsd() != null ? detail.getShippingCostUsd() : BigDecimal.ZERO);

                if (SystemConstants.FEE_TYPE_CATE_FREIGHT.equals(cate)) {
                    if (isRmb) domesticFreightRmb = domesticFreightRmb.add(amount);
                    else foreignFreightUsd = foreignFreightUsd.add(amount);
                } else if (SystemConstants.FEE_TYPE_CATE_ORIGIN_PORT.equals(cate)) {
                    if (isRmb) originPortFeeRmb = originPortFeeRmb.add(amount);
                    else originPortFeeUsd = originPortFeeUsd.add(amount);
                } else if (SystemConstants.FEE_TYPE_CATE_DEST_PORT.equals(cate)) {
                    if (isRmb) destPortFeeRmb = destPortFeeRmb.add(amount);
                    else destPortFeeUsd = destPortFeeUsd.add(amount);
                }
            }

            dto.setDomesticFreightRmb(domesticFreightRmb);
            dto.setForeignFreightUsd(foreignFreightUsd);
            dto.setOriginPortFeeRmb(originPortFeeRmb);
            dto.setOriginPortFeeUsd(originPortFeeUsd);
            dto.setDestPortFeeRmb(destPortFeeRmb);
            dto.setDestPortFeeUsd(destPortFeeUsd);

            var exchangeRate = item.getExchangeRate() != null && item.getExchangeRate().compareTo(BigDecimal.ZERO) > 0
                ? item.getExchangeRate() : BigDecimal.ONE;

            var companyCostsTotal = item.getCompanyCosts().stream()
                .filter(c -> c.getCostType() != CostType.SHIPPING)
                .map(c -> c.getAmountUsd() != null ? c.getAmountUsd() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            var commissionCost1 = dto.getCommissionCost1Usd() != null ? dto.getCommissionCost1Usd() : BigDecimal.ZERO;
            var commissionCost2 = dto.getCommissionCost2Usd() != null ? dto.getCommissionCost2Usd() : BigDecimal.ZERO;

            var originPortFeeRmbUsd = originPortFeeRmb.divide(exchangeRate, 2, RoundingMode.HALF_UP);
            var domesticFreightRmbUsd = domesticFreightRmb.divide(exchangeRate, 2, RoundingMode.HALF_UP);

            var forexUsd = dto.getForeignExchangeAmountUsd() != null ? dto.getForeignExchangeAmountUsd() : BigDecimal.ZERO;
            var totalCost = companyCostsTotal
                .add(commissionCost1)
                .add(commissionCost2)
                .add(dto.getTaxCostUsd() != null ? dto.getTaxCostUsd() : BigDecimal.ZERO)
                .add(foreignFreightUsd)
                .add(originPortFeeUsd)
                .add(destPortFeeUsd)
                .add(dto.getOtherCostUsd() != null ? dto.getOtherCostUsd() : BigDecimal.ZERO)
                .add(originPortFeeRmbUsd)
                .add(domesticFreightRmbUsd);

            dto.setProfitUsd(forexUsd.subtract(totalCost));

            if (forexUsd.compareTo(BigDecimal.ZERO) > 0) {
                dto.setProfitRate(dto.getProfitUsd()
                    .divide(forexUsd, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP));
            } else {
                dto.setProfitRate(BigDecimal.ZERO);
            }
        }

        dto.setCompanyCosts(item.getCompanyCosts().stream()
            .map(converter::toCompanyCostDto)
            .toList());

        return dto;
    }
}
