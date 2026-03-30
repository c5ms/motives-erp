package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.BulkMaterialCostDto;
import com.motiveschina.erp.application.model.dto.CurrencyExchangeRateDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCost;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.bulk.cost.CurrencyExchangeRate;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BulkShipmentCostConverter {

    private final ActionManager actionManager;

    public BulkShipmentCostDto toDto(BulkShipmentCost entity) {
        if (entity == null) return null;

        var dto = new BulkShipmentCostDto();

        dto.setId(entity.getId());
        dto.setNo(Optional.ofNullable(entity.getNo())
            .map(Object::toString).orElse(null));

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
        dto.setCustomsCost(entity.getCustomsCost());
        dto.setCommissionCost(entity.getCommissionCost());
        dto.setTotalCost(entity.getTotalCost());

        dto.setMaterialCostUsd(entity.getMaterialCostUsd());
        dto.setProcessingCostUsd(entity.getProcessingCostUsd());
        dto.setTotalCostUsd(entity.getTotalCostUsd());
        dto.setUnitCostUsd(entity.getUnitCostUsd());

        if (entity.getExchangeRates() != null) {
            dto.setExchangeRates(entity.getExchangeRates().stream()
                .map(this::toExchangeRateDto)
                .collect(Collectors.toList()));
        }

        dto.setStatus(entity.getStatus() != null ? entity.getStatus().name() : null);
        dto.setCreateAt(entity.getCreateAt());

        if (entity.getMaterialCosts() != null) {
            var shipmentItems = buildShipmentItems(entity.getMaterialCosts());
            dto.setShipments(shipmentItems);

            int totalQty = shipmentItems.stream()
                .mapToInt(si -> si.getShipQuantity() != null ? si.getShipQuantity() : 0)
                .sum();
            dto.setTotalShipQuantity(totalQty);

            if (totalQty > 0 && entity.getTotalCost() != null) {
                dto.setUnitCost(entity.getTotalCost().divide(BigDecimal.valueOf(totalQty), 2, RoundingMode.HALF_UP));
            }
        }

        return dto;
    }

    public CurrencyExchangeRateDto toExchangeRateDto(CurrencyExchangeRate entity) {
        if (entity == null) return null;

        var dto = new CurrencyExchangeRateDto();
        dto.setId(entity.getId());
        dto.setCurrency(entity.getCurrency());
        dto.setRate(entity.getRate());
        dto.setMaterialCostLocal(entity.getMaterialCostLocal());
        dto.setProcessingCostLocal(entity.getProcessingCostLocal());
        dto.setMaterialCostUsd(entity.getMaterialCostUsd());
        dto.setProcessingCostUsd(entity.getProcessingCostUsd());
        dto.setTotalCostLocal(entity.getTotalCostLocal());
        dto.setTotalCostUsd(entity.getTotalCostUsd());

        return dto;
    }

    private List<BulkShipmentDto> buildShipmentItems(List<BulkMaterialCost> materialCosts) {
        Map<Long, List<BulkMaterialCost>> groupedByShipment = materialCosts.stream()
            .filter(mc -> mc.getBulkShipment() != null)
            .collect(Collectors.groupingBy(mc -> mc.getBulkShipment().getId()));

        List<BulkShipmentDto> items = new ArrayList<>();
        for (Map.Entry<Long, List<BulkMaterialCost>> entry : groupedByShipment.entrySet()) {
            var shipment = entry.getValue().get(0).getBulkShipment();
            var shipmentDto = toShipmentDto(shipment);

            var mcDtos = entry.getValue().stream()
                .map(this::toMaterialCostDto)
                .collect(Collectors.toList());
            shipmentDto.setMaterialCosts(mcDtos);

            shipmentDto.setMaterialCostForCostView(mcDtos.stream()
                .map(BulkMaterialCostDto::getConsumeAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

            items.add(shipmentDto);
        }

        return items;
    }

    public BulkMaterialCostDto toMaterialCostDto(BulkMaterialCost entity) {
        if (entity == null) return null;

        var dto = new BulkMaterialCostDto();
        dto.setId(entity.getId());
        dto.setConsumeQty(entity.getConsumeQty());
        dto.setLedgerQty(entity.getLedgerQty());
        dto.setConversionRate(entity.getConversionRate());
        dto.setPurchaseUnit(entity.getPurchaseUnit());
        dto.setBaseUnit(entity.getBaseUnit());
        dto.setInvoiceUnitPrice(entity.getInvoiceUnitPrice());
        dto.setConsumeAmount(entity.getConsumeAmount());
        dto.setCurrency(entity.getCurrency());
        dto.setShipDate(entity.getShipDate());

        if (entity.getBulkShipment() != null) {
            dto.setShipmentId(entity.getBulkShipment().getId());
            var shipmentVo = new ShipmentVo();
            shipmentVo.setId(entity.getBulkShipment().getId());
            shipmentVo.setNo(entity.getBulkShipment().getNo());
            shipmentVo.setInvoiceNo(entity.getBulkShipment().getInvoiceNo());
            shipmentVo.setShipDate(entity.getBulkShipment().getShipDate());
            shipmentVo.setIsFinal(entity.getBulkShipment().getIsFinal());
            shipmentVo.setShipQuantity(entity.getBulkShipment().getShipQuantity());
            shipmentVo.setStatus(entity.getBulkShipment().getStatus());
            dto.setShipment(shipmentVo);
        }

        if (entity.getProductionSchedule() != null) {
            dto.setProductionScheduleId(entity.getProductionSchedule().getId());
            var scheduleVo = new ProductionScheduleVo();
            scheduleVo.setId(entity.getProductionSchedule().getId());
            dto.setProductionSchedule(scheduleVo);
        }

        if (entity.getFactory() != null) {
            dto.setFactoryId(entity.getFactory().getId());
            var factoryVo = new FactoryVo();
            factoryVo.setId(entity.getFactory().getId());
            factoryVo.setShortName(entity.getFactory().getShortName());
            factoryVo.setName(entity.getFactory().getName());
            dto.setFactory(factoryVo);
        }

        if (entity.getCompany() != null) {
            dto.setCompanyId(entity.getCompany().getId());
            var companyVo = new CompanyVo();
            companyVo.setId(entity.getCompany().getId());
            companyVo.setName(entity.getCompany().getName());
            dto.setCompany(companyVo);
        }

        if (entity.getCustomer() != null) {
            dto.setCustomerId(entity.getCustomer().getId());
            var customerVo = new CustomerVo();
            customerVo.setId(entity.getCustomer().getId());
            customerVo.setShortName(entity.getCustomer().getShortName());
            customerVo.setName(entity.getCustomer().getName());
            dto.setCustomer(customerVo);
        }

        if (entity.getStyle() != null) {
            dto.setStyleId(entity.getStyle().getId());
            var styleVo = new StyleVo();
            styleVo.setId(entity.getStyle().getId());
            styleVo.setStyleNo(entity.getStyle().getStyleNo());
            dto.setStyle(styleVo);
        }

        if (entity.getBulkOrder() != null) {
            dto.setOrderId(entity.getBulkOrder().getId());
            var orderVo = new BulkOrderVo();
            orderVo.setId(entity.getBulkOrder().getId());
            orderVo.setNo(entity.getBulkOrder().getNo());
            orderVo.setPo(entity.getBulkOrder().getPo());
            orderVo.setPoItem(entity.getBulkOrder().getPoItem());
            dto.setOrder(orderVo);
        }

        if (entity.getMaterial() != null) {
            dto.setMaterialId(entity.getMaterial().getId());
            var materialVo = new MaterialVo();
            materialVo.setId(entity.getMaterial().getId());
            materialVo.setCode(entity.getMaterial().getCode());
            materialVo.setInvoiceName(entity.getMaterial().getInvoiceName());
            materialVo.setCategory(entity.getMaterial().getCategory());
            materialVo.setPurchaseUnit(entity.getMaterial().getPurchaseUnit());
            dto.setMaterial(materialVo);
        }

        if (entity.getReceipt() != null) {
            dto.setReceiptId(entity.getReceipt().getId());
            var receiptVo = new MaterialPurchaseReceiptVo();
            receiptVo.setId(entity.getReceipt().getId());
            receiptVo.setNo(entity.getReceipt().getNo());
            dto.setReceipt(receiptVo);
        }

        if (entity.getReceiptItem() != null) {
            dto.setReceiptItemId(entity.getReceiptItem().getId());
        }

        if (entity.getSupplier() != null) {
            dto.setSupplierId(entity.getSupplier().getId());
            var supplierVo = new SupplierVo();
            supplierVo.setId(entity.getSupplier().getId());
            supplierVo.setShortName(entity.getSupplier().getShortName());
            supplierVo.setName(entity.getSupplier().getName());
            dto.setSupplier(supplierVo);
        }

        if (entity.getSettlement() != null) {
            dto.setSettlementId(entity.getSettlement().getId());
            var settlementVo = new MaterialPurchaseSettlementVo();
            settlementVo.setId(entity.getSettlement().getId());
            settlementVo.setNo(entity.getSettlement().getNo());
            dto.setSettlement(settlementVo);
        }

        return dto;
    }

    public BulkShipmentDto toShipmentDto(BulkShipment entity) {
        if (entity == null) return null;

        var dto = new BulkShipmentDto();
        dto.setId(entity.getId());
        dto.setNo(entity.getNo());
        dto.setInvoiceNo(entity.getInvoiceNo());
        dto.setShipQuantity(entity.getShipQuantity());
        dto.setShipDate(entity.getShipDate());
        dto.setIsFinal(entity.getIsFinal());
        dto.setIsCost(entity.getCost() != null);
        dto.setCostId(Optional.ofNullable(entity.getCost()).map(DomainRoot::getId).orElse(null));
        dto.setCostNo(Optional.ofNullable(entity.getCost()).map(c -> c.getNo().toString()).orElse(null));
        dto.setCostStatus(Optional.ofNullable(entity.getCost()).map(c -> c.getStatus() != null ? c.getStatus().name() : null).orElse(null));

        dto.setMaterialCost(entity.getMaterialCost());
        dto.setProcessingCost(entity.getProcessingCost());
        dto.setShippingCost(entity.getShippingCost());
        dto.setTotalCost(entity.getTotalCost());
        dto.setCurrency(entity.getCurrency());

        dto.setSettledQty(entity.getSettledQty());
        dto.setSettledUnitPrice(entity.getSettledUnitPrice());
        dto.setSettledAmount(entity.getSettledAmount());
        dto.setTotalFeeAmount(entity.getTotalFeeAmount());
        dto.setInvoiceUnitPrice(entity.getInvoiceUnitPrice());
        dto.setSettlementId(entity.getSettlementId());

        if (entity.getSettlementCompany() != null) {
            var companyVo = new CompanyVo();
            companyVo.setId(entity.getSettlementCompany().getId());
            companyVo.setName(entity.getSettlementCompany().getName());
            dto.setSettlementCompany(companyVo);
        }

        if (entity.getPaymentFactory() != null) {
            var factoryVo = new FactoryVo();
            factoryVo.setId(entity.getPaymentFactory().getId());
            factoryVo.setShortName(entity.getPaymentFactory().getShortName());
            factoryVo.setName(entity.getPaymentFactory().getName());
            dto.setPaymentFactory(factoryVo);
        }

        if (entity.getCustomer() != null) {
            dto.setCustomerId(entity.getCustomer().getId());
            var customerVo = new CustomerVo();
            customerVo.setId(entity.getCustomer().getId());
            customerVo.setShortName(entity.getCustomer().getShortName());
            customerVo.setName(entity.getCustomer().getName());
            dto.setCustomer(customerVo);
        }

        if (entity.getStyle() != null) {
            dto.setStyleId(entity.getStyle().getId());
            var styleVo = new StyleVo();
            styleVo.setId(entity.getStyle().getId());
            styleVo.setStyleNo(entity.getStyle().getStyleNo());
            styleVo.setStyleDescription(entity.getStyle().getStyleDescription());
            dto.setStyle(styleVo);
        }

        if (entity.getProductionSchedule() != null) {
            dto.setProductionScheduleId(entity.getProductionSchedule().getId());
            var scheduleVo = new com.motiveschina.erp.application.model.vo.ProductionScheduleVo();
            scheduleVo.setId(entity.getProductionSchedule().getId());
            scheduleVo.setUnitPrice(entity.getProductionSchedule().getUnitPrice());
            scheduleVo.setCurrency(entity.getProductionSchedule().getCurrency());
            if (entity.getProductionSchedule().getFactory() != null) {
                var factoryVo = new FactoryVo();
                factoryVo.setId(entity.getProductionSchedule().getFactory().getId());
                factoryVo.setShortName(entity.getProductionSchedule().getFactory().getShortName());
                factoryVo.setName(entity.getProductionSchedule().getFactory().getName());
                scheduleVo.setFactory(factoryVo);
            }
            if (entity.getProductionSchedule().getBulkOrder() != null) {
                var bulkOrder = entity.getProductionSchedule().getBulkOrder();
                scheduleVo.setBulkOrderId(bulkOrder.getId());
                var bulkOrderVo = new BulkOrderVo();
                bulkOrderVo.setId(bulkOrder.getId());
                bulkOrderVo.setNo(bulkOrder.getNo());
                bulkOrderVo.setPo(bulkOrder.getPo());
                bulkOrderVo.setPoItem(bulkOrder.getPoItem());
                bulkOrderVo.setColor(bulkOrder.getColor());
                scheduleVo.setBulkOrder(bulkOrderVo);
            }
            dto.setProductionSchedule(scheduleVo);
        }

        return dto;
    }
}
