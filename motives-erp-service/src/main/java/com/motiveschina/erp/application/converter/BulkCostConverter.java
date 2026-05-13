package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.BulkMaterialCostDto;
import com.motiveschina.erp.application.model.dto.BulkMaterialCostFreightDto;
import com.motiveschina.erp.application.model.dto.BulkCostDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostDetailDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.CurrencyExchangeRateDto;
import com.motiveschina.erp.application.model.vo.BulkCostVo;
import com.motiveschina.erp.application.model.dto.OtherFeeSimpleDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.DeliveryBookingVo;
import com.motiveschina.erp.application.model.vo.DeliveryRequestVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialReceiptVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.BulkShipmentVo;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.bulk.cost.*;
import com.motiveschina.erp.domain.bulk.cost.BulkFreightCost;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.financial.otherfee.OtherFee;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.Money;
import com.motiveschina.erp.domain.core.model.PayeeType;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BulkCostConverter {

    private final ActionManager actionManager;
    private final BulkOtherCostRepository costOtherFeeRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final DeliveryBookingRepository deliveryBookingRepository;
    private final ProductionReportRepository productionReportRepository;

    public BulkCostDto toDto(BulkCost entity) {
        if (entity == null) return null;

        var dto = BeanUtil.copyProperties(entity, BulkCostDto.class);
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

        dto.setShippingCost(entity.getShippingCost());
        dto.setCommissionCost1(entity.getCommissionCost1());
        dto.setCommissionCost2(entity.getCommissionCost2());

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

        // 填充其他费用明细
        var otherFeeLinks = costOtherFeeRepository.findByCostId(entity.getId());
        if (!otherFeeLinks.isEmpty()) {
            dto.setOtherFeeDetails(otherFeeLinks.stream()
                .map(this::toOtherFeeSimpleDto)
                .toList());
        }

        return dto;
    }

    private OtherFeeSimpleDto toOtherFeeSimpleDto(BulkOtherCost link) {
        var otherFee = link.getOtherFee();
        var dto = new OtherFeeSimpleDto();
        dto.setId(otherFee.getId());
        dto.setNo(otherFee.getNo() != null ? otherFee.getNo().toString() : null);
        dto.setFeeType(otherFee.getFeeType());
        dto.setAmount(otherFee.getAmount());
        dto.setCurrency(otherFee.getCurrency());
        dto.setAmountUsd(link.getAmountUsd());
        dto.setRemark(otherFee.getRemark());
        if (otherFee.getPayerCompany() != null) {
            dto.setPayerCompanyId(otherFee.getPayerCompany().getId());
            dto.setPayerCompanyName(otherFee.getPayerCompany().getShortName() != null
                ? otherFee.getPayerCompany().getShortName()
                : otherFee.getPayerCompany().getName());
        }
        dto.setPayeeType(otherFee.getPayeeType());
        dto.setPayeeId(getPayeeId(otherFee));
        dto.setPayeeName(getPayeeName(otherFee));
        return dto;
    }

    private Long getPayeeId(OtherFee fee) {
        if (fee.getPayeeType() == PayeeType.SUPPLIER) return fee.getSupplier() != null ? fee.getSupplier().getId() : null;
        if (fee.getPayeeType() == PayeeType.FACTORY) return fee.getFactory() != null ? fee.getFactory().getId() : null;
        if (fee.getPayeeType() == PayeeType.CUSTOMER) return fee.getCustomer() != null ? fee.getCustomer().getId() : null;
        if (fee.getPayeeType() == PayeeType.FORWARDER) return fee.getForwarder() != null ? fee.getForwarder().getId() : null;
        if (fee.getPayeeType() == PayeeType.THIRD_COMPANY) return fee.getThirdPartyCompany() != null ? fee.getThirdPartyCompany().getId() : null;
        return null;
    }

    private String getPayeeName(OtherFee fee) {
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

    public CurrencyExchangeRateDto toExchangeRateDto(BulkCostExchangeRate entity) {
        if (entity == null) return null;

        var dto = new CurrencyExchangeRateDto();
        dto.setCurrency(entity.getCurrency());
        dto.setRate(entity.getRate());

        return dto;
    }

    private List<BulkShipmentDto> buildShipmentItems(List<BulkMaterialCost> materialCosts, List<BulkShipmentCost> shippingCostDetails) {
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
        dto.setBulkShipmentCostId(Optional.ofNullable(entity.getBulkCost()).map(DomainRoot::getId).orElse(null));
        if (entity.getBulkShipment() != null) {
            dto.setBulkShipmentId(entity.getBulkShipment().getId());
            dto.setBulkShipment(BeanUtil.copyProperties(entity.getBulkShipment(), BulkShipmentVo.class));
        }
        dto.setProductionScheduleId(Optional.ofNullable(entity.getProductionSchedule()).map(DomainRoot::getId).orElse(null));
        dto.setMaterialId(Optional.ofNullable(entity.getMaterial()).map(DomainRoot::getId).orElse(null));
        if (entity.getMaterial() != null) {
            dto.setMaterial(BeanUtil.copyProperties(entity.getMaterial(), MaterialVo.class));
        }
        dto.setMaterialReceiptId(Optional.ofNullable(entity.getMaterialReceipt()).map(DomainRoot::getId).orElse(null));
        if (entity.getMaterialReceipt() != null) {
            dto.setMaterialReceipt(BeanUtil.copyProperties(entity.getMaterialReceipt(), MaterialReceiptVo.class));
        }
        dto.setMaterialBatchId(Optional.ofNullable(entity.getMaterialBatch()).map(DomainRoot::getId).orElse(null));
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
        dto.setPurchaseSettlementId(Optional.ofNullable(entity.getPurchaseSettlement()).map(DomainRoot::getId).orElse(null));
        dto.setPurchaseOrderId(Optional.ofNullable(entity.getPurchaseOrder()).map(DomainRoot::getId).orElse(null));
        dto.setPurchaseOrderNo(entity.getPurchaseOrderNo());
        if (entity.getBulkOrder() != null) {
            dto.setBulkOrderId(entity.getBulkOrder().getId());
            dto.setBulkOrder(BeanUtil.copyProperties(entity.getBulkOrder(), BulkOrderVo.class));
        }

        // 出运运输成本分摊明细
        if (entity.getFreightCosts() != null && !entity.getFreightCosts().isEmpty()) {
            dto.setFreightCosts(entity.getFreightCosts().stream()
                .map(this::toFreightCostDto)
                .toList());
        }
        dto.setTotalFreightCostUsd(entity.getTotalFreightCostUsd());

        // 计算去税金额（人民币）
        BigDecimal consumeAmountWithoutTax = calculateAmountWithoutTax(
            entity.getConsumeAmount(), entity.getCurrency(), entity.getTaxRate());
        dto.setConsumeAmountWithoutTax(consumeAmountWithoutTax);

        return dto;
    }

    public BulkShipmentCostDetailDto toShippingCostDetailDto(BulkShipmentCost entity) {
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
        dto.setIsCost(entity.getBulkCost() != null);
        
        var cost = entity.getBulkCost();
        if (cost != null) {
            var costVo = new BulkCostVo();
            costVo.setId(cost.getId());
            costVo.setNo(cost.getNo());
            costVo.setStatus(cost.getStatus());
            dto.setBulkCost(costVo);
        } else {
            dto.setBulkCost(null);
        }

        var outbound = entity.getOutboundFactory();
        var taking = entity.getTakingFactory();
        var emlFactory = entity.getEmlFactory();
        if (emlFactory == null && entity.getEmlHead() != null) {
            emlFactory = entity.getEmlHead().getFactory();
        }

        dto.setOutboundFactoryId(outbound != null ? outbound.getId() : null);
        dto.setOutboundFactory(Optional.ofNullable(outbound).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setTakingFactoryId(taking != null ? taking.getId() : null);
        dto.setTakingFactory(Optional.ofNullable(taking).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setEmlFactoryId(emlFactory != null ? emlFactory.getId() : null);
        dto.setEmlFactory(Optional.ofNullable(emlFactory).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));

        dto.setDeliveryRequest(Optional.ofNullable(entity.getDeliveryRequestId())
            .flatMap(deliveryRequestRepository::findById)
            .map(d -> BeanUtil.copyProperties(d, DeliveryRequestVo.class))
            .orElse(null));
        dto.setDeliveryBooking(Optional.ofNullable(entity.getDeliveryBookingId())
            .flatMap(deliveryBookingRepository::findById)
            .map(d -> BeanUtil.copyProperties(d, DeliveryBookingVo.class))
            .orElse(null));

        var schedule = entity.getProductionSchedule();
        if (schedule != null) {
            dto.setProductionScheduleId(schedule.getId());
            var scheduleVo = BeanUtil.copyProperties(schedule, ProductionScheduleVo.class);
            var producedQty = productionReportRepository.findBySchedule_Id(schedule.getId()).stream()
                .mapToInt(report -> report.getPackagingQuantity() != null ? report.getPackagingQuantity() : 0)
                .sum();
            scheduleVo.setProducedQty(producedQty);
            if (CollectionUtils.isNotEmpty(schedule.getItems())) {
                var deliveredSum = schedule.getItems().stream()
                    .mapToInt(i -> i.getDeliveredQty() != null ? i.getDeliveredQty() : 0)
                    .sum();
                scheduleVo.setDeliveredQty(deliveredSum);
            }
            dto.setProductionSchedule(scheduleVo);
            if (schedule.getContract() != null && schedule.getContract().getCompany() != null) {
                dto.setCompany(BeanUtil.copyProperties(schedule.getContract().getCompany(), CompanyVo.class));
            }
        }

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

        dto.setForexExchangeAmount(entity.getForexExchangeAmount());

        return dto;
    }

    private BigDecimal calculateAmountWithoutTax(BigDecimal amount, String currency, BigDecimal taxRate) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        if (!Money.isRmb(currency)) return amount;

        if (taxRate != null && taxRate.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal divisor = BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
            return amount.divide(divisor, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        }
        return amount;
    }

    private BulkMaterialCostFreightDto toFreightCostDto(BulkFreightCost entity) {
        if (entity == null) return null;

        var dto = new BulkMaterialCostFreightDto();
        dto.setId(entity.getId());
        dto.setMaterialCostId(entity.getMaterialCost() != null ? entity.getMaterialCost().getId() : null);
        dto.setMaterialShipmentId(entity.getMaterialShipmentId());
        dto.setDeliveryBookingFeeId(entity.getDeliveryBookingFeeId());
        dto.setFeeType(entity.getFeeType());
        dto.setCurrency(entity.getCurrency());
        dto.setAllocatedAmountOriginal(entity.getAllocatedAmountOriginal());
        dto.setAllocatedAmountUsd(entity.getAllocatedAmountUsd());
        dto.setPayerId(entity.getPayerId());

        MaterialShipment shipment = entity.getMaterialShipment();
        if (shipment != null) {
            if (shipment.getPurchaseOrder() != null && shipment.getPurchaseOrder().getNo() != null) {
                dto.setMaterialShipmentNo(shipment.getPurchaseOrder().getNo().toString());
            }

            Long deliveryRequestId = shipment.getDeliveryRequestId();
            if (deliveryRequestId != null) {
                var requestOpt = deliveryRequestRepository.findById(deliveryRequestId);
                if (requestOpt.isPresent()) {
                    DeliveryRequest request = requestOpt.get();
                    Long deliveryBookingId = request.getDeliveryBookingId();
                    if (deliveryBookingId != null) {
                        var bookingOpt = deliveryBookingRepository.findById(deliveryBookingId);
                        if (bookingOpt.isPresent() && bookingOpt.get().getNo() != null) {
                            dto.setDeliveryBookingNo(bookingOpt.get().getNo().toString());
                        }
                    }
                }
            }

            if (shipment.getMaterialBatch() != null && shipment.getMaterialBatch().getMaterialReceipt() != null) {
                var receipt = shipment.getMaterialBatch().getMaterialReceipt();
                if (receipt.getNo() != null) {
                    dto.setMaterialReceiptNo(receipt.getNo().toString());
                }
            }
        }

        return dto;
    }
}
