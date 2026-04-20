package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.BulkMaterialCostDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostDetailDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.CurrencyExchangeRateDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.ShipmentVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostDetail;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCost;
import com.motiveschina.erp.domain.bulk.cost.CurrencyExchangeRate;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BulkShipmentCostConverter {

    private final ActionManager actionManager;
    private final BulkMaterialCostFreightConverter bulkMaterialCostFreightConverter;

    public BulkShipmentCostDto toDto(BulkShipmentCost entity) {
        if (entity == null) return null;

        var dto = BeanUtil.copyProperties(entity, BulkShipmentCostDto.class);
        dto.setAction(actionManager.getPermission(entity));

        if (entity.getStyle() != null) {
            dto.setStyleId(entity.getStyle().getId());
            var styleVo = new StyleVo();
            styleVo.setId(entity.getStyle().getId());
            styleVo.setStyleNo(entity.getStyle().getStyleNo());
            styleVo.setStyleDescription(entity.getStyle().getStyleDescription());
            dto.setStyle(styleVo);
        }

        if (entity.getCustomer() != null) {
            dto.setCustomerId(entity.getCustomer().getId());
            var customerVo = new CustomerVo();
            customerVo.setId(entity.getCustomer().getId());
            customerVo.setShortName(entity.getCustomer().getShortName());
            customerVo.setName(entity.getCustomer().getName());
            dto.setCustomer(customerVo);
        }

        dto.setMaterialCost(entity.getMaterialCost());
        dto.setProcessingCost(entity.getProcessingCost());
        dto.setShippingCost(entity.getShippingCost());
        dto.setCommissionCost1(entity.getCommissionCost1());
        dto.setCommissionCost2(entity.getCommissionCost2());
        dto.setTotalCost(entity.getTotalCost());

        dto.setMaterialCostUsd(entity.getMaterialCostUsd());
        dto.setCoreCostUsd(entity.getCoreCostUsd());
        dto.setTotalCostUsd(entity.getTotalCostUsd());

        dto.setCustomsDeclarationDate(entity.getCustomsDeclarationDate());
        dto.setOtherCost(entity.getOtherCost());
        dto.setForeignExchangeAmount(entity.getForeignExchangeAmount());
        dto.setProfit(entity.getProfit());
        dto.setProfitRate(entity.getProfitRate());

        if (entity.getExchangeRates() != null) {
            dto.setExchangeRates(entity.getExchangeRates().stream()
                .map(this::toExchangeRateDto)
                .collect(Collectors.toList()));
        }

        dto.setStatus(entity.getStatus() != null ? entity.getStatus().name() : null);
        dto.setCreateAt(entity.getCreateAt());
        dto.setTotalShipQuantity(entity.getTotalShipQuantity());

        if (entity.getMaterialCosts() != null) {
            var shipmentItems = buildShipmentItems(entity.getMaterialCosts(), entity.getShippingCostDetails());
            dto.setShipments(shipmentItems);
        }

        return dto;
    }

    public CurrencyExchangeRateDto toExchangeRateDto(CurrencyExchangeRate entity) {
        if (entity == null) return null;

        var dto = new CurrencyExchangeRateDto();
        dto.setCurrency(entity.getCurrency());
        dto.setRate(entity.getRate());

        return dto;
    }

    private List<BulkShipmentDto> buildShipmentItems(List<BulkMaterialCost> materialCosts, List<BulkShipmentCostDetail> shippingCostDetails) {
        Map<Long, List<BulkMaterialCost>> groupedByShipment = materialCosts.stream()
            .filter(mc -> mc.getBulkShipmentId() != null)
            .collect(Collectors.groupingBy(mc -> mc.getBulkShipmentId()));

        Map<Long, BigDecimal> shippingCostUsdByShipment = new HashMap<>();
        if (shippingCostDetails != null) {
            shippingCostDetails.stream()
                .filter(d -> d.getBulkShipmentId() != null && d.getShippingCostUsd() != null)
                .forEach(d -> {
                    Long shipmentId = d.getBulkShipmentId();
                    shippingCostUsdByShipment.merge(shipmentId, d.getShippingCostUsd(), BigDecimal::add);
                });
        }

        List<BulkShipmentDto> items = new ArrayList<>();
        for (Map.Entry<Long, List<BulkMaterialCost>> entry : groupedByShipment.entrySet()) {
            var shipment = entry.getValue().get(0).getBulkShipment();
            var shipmentDto = toShipmentDto(shipment);

            shipmentDto.setShippingCostUsd(shippingCostUsdByShipment.getOrDefault(entry.getKey(), BigDecimal.ZERO));

            var mcDtos = entry.getValue().stream()
                .map(this::toMaterialCostDto)
                .collect(Collectors.toList());
            shipmentDto.setMaterialCosts(mcDtos);

            shipmentDto.setMaterialCostForCostView(mcDtos.stream()
                .map(BulkMaterialCostDto::getConsumeAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

            items.add(shipmentDto);
        }

        return items;
    }

    public BulkMaterialCostDto toMaterialCostDto(BulkMaterialCost entity) {
        if (entity == null) return null;

        var dto = BeanUtil.copyProperties(entity, BulkMaterialCostDto.class);
        if (entity.getBulkShipment() != null) {
            dto.setShipmentId(entity.getBulkShipment().getId());
            dto.setShipment(BeanUtil.copyProperties(entity.getBulkShipment(), ShipmentVo.class));
        }
        dto.setProductionScheduleId(Optional.ofNullable(entity.getProductionSchedule()).map(DomainRoot::getId).orElse(null));
        dto.setMaterialId(Optional.ofNullable(entity.getMaterial()).map(DomainRoot::getId).orElse(null));
        if (entity.getMaterial() != null) {
            dto.setMaterial(BeanUtil.copyProperties(entity.getMaterial(), MaterialVo.class));
        }
        dto.setReceiptId(Optional.ofNullable(entity.getReceipt()).map(DomainRoot::getId).orElse(null));
        dto.setReceiptItemId(Optional.ofNullable(entity.getReceiptItem()).map(DomainRoot::getId).orElse(null));
        dto.setSupplierId(Optional.ofNullable(entity.getSupplier()).map(DomainRoot::getId).orElse(null));
        if (entity.getSupplier() != null) {
            dto.setSupplier(BeanUtil.copyProperties(entity.getSupplier(), SupplierVo.class));
        }
        dto.setFactoryId(Optional.ofNullable(entity.getFactory()).map(DomainRoot::getId).orElse(null));
        if (entity.getFactory() != null) {
            dto.setFactory(BeanUtil.copyProperties(entity.getFactory(), FactoryVo.class));
        }
        dto.setCompanyId(Optional.ofNullable(entity.getCompany()).map(DomainRoot::getId).orElse(null));
        if (entity.getCompany() != null) {
            dto.setCompany(BeanUtil.copyProperties(entity.getCompany(), CompanyVo.class));
        }
        dto.setCustomerId(Optional.ofNullable(entity.getCustomer()).map(DomainRoot::getId).orElse(null));
        dto.setStyleId(Optional.ofNullable(entity.getStyle()).map(DomainRoot::getId).orElse(null));
        dto.setSettlementId(Optional.ofNullable(entity.getSettlement()).map(DomainRoot::getId).orElse(null));
        if (entity.getBulkOrder() != null) {
            dto.setOrderId(entity.getBulkOrder().getId());
            dto.setOrder(BeanUtil.copyProperties(entity.getBulkOrder(), BulkOrderVo.class));
        }

        // 出运费用分摊明细
        if (entity.getFreightCosts() != null && !entity.getFreightCosts().isEmpty()) {
            dto.setFreightCosts(entity.getFreightCosts().stream()
                .map(bulkMaterialCostFreightConverter::toDto)
                .toList());
        }
        dto.setTotalFreightCostUsd(entity.getTotalFreightCostUsd());

        return dto;
    }

    public BulkShipmentCostDetailDto toShippingCostDetailDto(BulkShipmentCostDetail entity) {
        if (entity == null) return null;

        var dto = BeanUtil.copyProperties(entity, BulkShipmentCostDetailDto.class);
        dto.setBulkShipmentId(entity.getBulkShipmentId());
        dto.setBulkOrderNo(Optional.ofNullable(entity.getBulkShipment())
            .map(s -> s.getBulkOrder())
            .map(o -> o.getNo())
            .map(n -> n.toString())
            .orElse(null));
        return dto;
    }

    public BulkShipmentDto toShipmentDto(BulkShipment entity) {
        if (entity == null) return null;

        var dto = BeanUtil.copyProperties(entity, BulkShipmentDto.class);
        dto.setIsCost(entity.getShipmentCost() != null);
        dto.setCostId(Optional.ofNullable(entity.getShipmentCost()).map(DomainRoot::getId).orElse(null));
        dto.setCostNo(Optional.ofNullable(entity.getShipmentCost()).map(c -> c.getNo().toString()).orElse(null));
        dto.setCostStatus(Optional.ofNullable(entity.getShipmentCost()).map(c -> c.getStatus() != null ? c.getStatus().name() : null).orElse(null));

        dto.setBulkOrder(Optional.ofNullable(entity.getBulkOrder())
            .map(o -> BeanUtil.copyProperties(o, BulkOrderVo.class))
            .orElse(null));

        dto.setUnitPrice(Optional.ofNullable(entity.getBulkOrder())
            .map(o -> o.getUnitPrice())
            .orElse(null));

        dto.setSettlementCompany(Optional.ofNullable(entity.getSettlementCompany())
            .map(c -> BeanUtil.copyProperties(c, CompanyVo.class))
            .orElse(null));
        dto.setPaymentFactory(Optional.ofNullable(entity.getPaymentFactory())
            .map(f -> BeanUtil.copyProperties(f, FactoryVo.class))
            .orElse(null));

        dto.setQuotedGp(Optional.ofNullable(entity.getBulkOrder())
            .map(o -> o.getQuotation())
            .map(q -> q.getGp())
            .orElse(null));

        dto.setBudgetGp(Optional.ofNullable(entity.getBulkOrder())
            .map(o -> o.getBudgetItem())
            .map(b -> b.getGp())
            .orElse(null));

        return dto;
    }
}
