package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.motiveschina.erp.application.actions.ProductionSettlementAction;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentItemDto;
import com.motiveschina.erp.application.model.dto.OtherFeeDto;
import com.motiveschina.erp.application.model.vo.BulkCostVo;
import com.motiveschina.erp.application.model.dto.ProductionContractFeeDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementFeeDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.DeliveryBookingVo;
import com.motiveschina.erp.application.model.vo.DeliveryRequestVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ProductionContractVo;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.application.model.vo.SasNptsEmlHeadVo;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentItem;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeRepository;
import com.motiveschina.erp.application.converter.OtherFeeConverter;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFee;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFeeRepository;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlement;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementFee;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementFeeRepository;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ProductionSettlementConverter {

    private final BulkShipmentRepository shipmentRepository;
    private final ProductionSettlementFeeRepository feeRepository;
    private final ProductionContractFeeRepository contractFeeRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final DeliveryBookingRepository deliveryBookingRepository;
    private final ProductionReportRepository productionReportRepository;
    private final OtherFeeRepository otherFeeRepository;
    private final OtherFeeConverter otherFeeConverter;
    private final ActionManager actionManager;

    public ProductionSettlementDto toQueryResult(ProductionSettlement entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, ProductionSettlementDto.class,
            ProductionSettlement.Fields.productionContract,
            ProductionSettlement.Fields.productionFactory,
            ProductionSettlement.Fields.customer,
            ProductionSettlement.Fields.company,
            ProductionSettlement.Fields.paymentFactory,
            ProductionSettlement.Fields.settlementFees);

        dto.setProductionContractId(entity.getProductionContract() != null ? entity.getProductionContract().getId() : null);
        dto.setProductionContract(entity.getProductionContract() != null
            ? BeanUtil.copyProperties(entity.getProductionContract(), ProductionContractVo.class)
            : null);

        dto.setProductionFactoryId(Optional.ofNullable(entity.getProductionFactory())
            .map(DomainRoot::getId).orElse(null));
        dto.setProductionFactory(Optional.ofNullable(entity.getProductionFactory())
            .map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));

        dto.setCustomerId(Optional.ofNullable(entity.getCustomer())
            .map(DomainRoot::getId).orElse(null));
        dto.setCustomer(Optional.ofNullable(entity.getCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));

        dto.setCompanyId(Optional.ofNullable(entity.getCompany())
            .map(DomainRoot::getId).orElse(null));
        dto.setCompany(Optional.ofNullable(entity.getCompany())
            .map(c -> BeanUtil.copyProperties(c, CompanyVo.class)).orElse(null));

        dto.setPaymentFactoryId(Optional.ofNullable(entity.getPaymentFactory())
            .map(DomainRoot::getId).orElse(null));
        dto.setPaymentFactory(Optional.ofNullable(entity.getPaymentFactory())
            .map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));

        dto.setAction(actionManager.getPermission(entity, ProductionSettlementAction.class));

        return dto;
    }

    public ProductionSettlementDto toDto(ProductionSettlement entity) {
        return toDtoWithContractFees(entity, loadContractFees(entity));
    }

    public ProductionSettlementDto toDtoWithContractFees(ProductionSettlement entity, List<ProductionContractFee> contractFees) {
        var dto = toQueryResult(entity);

        var shipments = shipmentRepository.findBySettlementId(entity.getId());
        if (CollUtil.isNotEmpty(shipments)) {
            dto.setShipments(shipments.stream().map(this::toShipmentDto).toList());
        } else {
            dto.setShipments(Collections.emptyList());
        }

        var fees = feeRepository.findByProductionSettlement_Id(entity.getId());
        if (CollUtil.isNotEmpty(fees)) {
            dto.setSettlementFees(fees.stream().map(this::toSettlementFeeDto).toList());
        } else {
            dto.setSettlementFees(Collections.emptyList());
        }

        if (CollUtil.isNotEmpty(contractFees)) {
            dto.setContractFees(contractFees.stream().map(this::toContractFeeDto).toList());
        } else {
            dto.setContractFees(Collections.emptyList());
        }

        // 填充已关联费用列表
        if (CollUtil.isNotEmpty(entity.getOtherFeeIds())) {
            var otherFees = otherFeeRepository.findByProductionSettlementId(entity.getId());
            dto.setOtherFees(otherFees.stream().map(otherFeeConverter::toDto).toList());
        } else {
            dto.setOtherFees(Collections.emptyList());
        }

        return dto;
    }

    private List<ProductionContractFee> loadContractFees(ProductionSettlement entity) {
        if (entity.getProductionContract() == null) {
            return Collections.emptyList();
        }
        return contractFeeRepository.findByScheduleContractId(entity.getProductionContract().getId());
    }

    private ProductionContractFeeDto toContractFeeDto(ProductionContractFee entity) {
        var dto = new ProductionContractFeeDto();
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion());
        dto.setCreateAt(entity.getCreateAt());
        dto.setUpdateAt(entity.getUpdateAt());
        dto.setScheduleId(entity.getProductionSchedule() != null ? entity.getProductionSchedule().getId() : null);
        dto.setFeeType(entity.getFeeType());
        dto.setAmount(entity.getAmount());
        dto.setRemark(entity.getRemark());
        dto.setIsSettled(entity.getIsSettled());
        return dto;
    }

    private ProductionSettlementFeeDto toSettlementFeeDto(ProductionSettlementFee fee) {
        if (fee == null) return null;
        var dto = BeanUtil.copyProperties(fee, ProductionSettlementFeeDto.class);
        if (fee.getProductionSettlement() != null) {
            dto.setProductionSettlementId(fee.getProductionSettlement().getId());
        }
        if (fee.getShipment() != null) {
            dto.setShipmentId(fee.getShipment().getId());
            if (fee.getShipment().getNo() != null) {
                dto.setShipmentNo(fee.getShipment().getNo().toString());
            }
        }
        return dto;
    }

    private BulkShipmentDto toShipmentDto(BulkShipment shipment) {
        if (shipment == null) return null;
        var outbound = shipment.getOutboundFactory();
        var taking = shipment.getTakingFactory();
        var emlFactory = shipment.getEmlFactory();
        if (emlFactory == null && shipment.getEmlHead() != null) {
            emlFactory = shipment.getEmlHead().getFactory();
        }

        var dto = BeanUtil.copyProperties(shipment, BulkShipmentDto.class);
        dto.setOutboundFactoryId(outbound != null ? outbound.getId() : null);
        dto.setOutboundFactory(Optional.ofNullable(outbound).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setTakingFactoryId(taking != null ? taking.getId() : null);
        dto.setTakingFactory(Optional.ofNullable(taking).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setEmlFactoryId(emlFactory != null ? emlFactory.getId() : null);
        dto.setEmlFactory(Optional.ofNullable(emlFactory).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setDeliveryRequest(Optional.ofNullable(shipment.getDeliveryRequestId()).flatMap(deliveryRequestRepository::findById).map(d -> BeanUtil.copyProperties(d, DeliveryRequestVo.class)).orElse(null));
        dto.setDeliveryBooking(Optional.ofNullable(shipment.getDeliveryBookingId()).flatMap(deliveryBookingRepository::findById).map(d -> BeanUtil.copyProperties(d, DeliveryBookingVo.class)).orElse(null));

        var schedule = shipment.getProductionSchedule();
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

        if (shipment.getEmlHead() != null) {
            dto.setEmlHeadId(shipment.getEmlHead().getId());
            var emlVo = new SasNptsEmlHeadVo();
            emlVo.setId(shipment.getEmlHead().getId());
            emlVo.setEmlNo(shipment.getEmlHead().getEmlNo());
            emlVo.setEmlType(shipment.getEmlHead().getEmlType());
            emlVo.setBizopEtpsNm(shipment.getEmlHead().getBizopEtpsNm());
            dto.setEmlHead(emlVo);
        }

        dto.setEmlItemNo(shipment.getEmlItemNo());
        dto.setItemNo(shipment.getItemNo());

        var cost = shipment.getBulkCost();
        if (cost != null) {
            dto.setIsCost(shipment.getIsCost());
            var costVo = new BulkCostVo();
            costVo.setId(cost.getId());
            costVo.setNo(cost.getNo());
            costVo.setStatus(cost.getStatus());
            dto.setBulkCost(costVo);
        } else {
            dto.setIsCost(false);
            dto.setBulkCost(null);
        }

        if (shipment.getItems() != null) {
            dto.setItems(shipment.getItems().stream()
                .map(this::toShipmentItemDto)
                .collect(Collectors.toList()));
        }

        dto.setMaterialCostUsd(shipment.getMaterialCostUsd());
        dto.setProcessingCost(shipment.getProcessingCost());
        dto.setShippingCost(shipment.getShippingCost());
        dto.setTotalCostUsd(shipment.getTotalCostUsd());
        dto.setCurrency(shipment.getCurrency());

        return dto;
    }

    private BulkShipmentItemDto toShipmentItemDto(BulkShipmentItem item) {
        if (item == null) return null;
        var dto = BeanUtil.copyProperties(item, BulkShipmentItemDto.class);
        if (item.getBulkOrderItem() != null) {
            dto.setBulkOrderItemId(item.getBulkOrderItem().getId());
        }
        return dto;
    }
}
