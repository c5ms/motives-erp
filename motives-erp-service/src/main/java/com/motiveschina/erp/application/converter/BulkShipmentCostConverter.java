package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.BulkMaterialCostDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.ShipmentVo;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCost;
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

    public BulkShipmentCostDto toDto(BulkShipmentCost entity) {
        if (entity == null) return null;

        var dto = BeanUtil.copyProperties(entity, BulkShipmentCostDto.class);
        dto.setAction(actionManager.getPermission(entity));
        dto.setNo(Optional.ofNullable(entity.getNo()).map(Object::toString).orElse(null));
        dto.setStyleId(Optional.ofNullable(entity.getStyle()).map(Style::getId).orElse(null));
        dto.setCustomerId(Optional.ofNullable(entity.getCustomer()).map(Customer::getId).orElse(null));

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
        dto.setReceiptId(Optional.ofNullable(entity.getReceipt()).map(DomainRoot::getId).orElse(null));
        dto.setReceiptItemId(Optional.ofNullable(entity.getReceiptItem()).map(DomainRoot::getId).orElse(null));
        dto.setSupplierId(Optional.ofNullable(entity.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setFactoryId(Optional.ofNullable(entity.getFactory()).map(DomainRoot::getId).orElse(null));
        dto.setCompanyId(Optional.ofNullable(entity.getCompany()).map(DomainRoot::getId).orElse(null));
        dto.setCustomerId(Optional.ofNullable(entity.getCustomer()).map(DomainRoot::getId).orElse(null));
        dto.setStyleId(Optional.ofNullable(entity.getStyle()).map(DomainRoot::getId).orElse(null));
        dto.setSettlementId(Optional.ofNullable(entity.getSettlement()).map(DomainRoot::getId).orElse(null));
        if (entity.getBulkOrder() != null) {
            dto.setOrderId(entity.getBulkOrder().getId());
            dto.setOrder(BeanUtil.copyProperties(entity.getBulkOrder(), BulkOrderVo.class));
        }
        return dto;
    }

    public BulkShipmentDto toShipmentDto(BulkShipment entity) {
        if (entity == null) return null;

        var dto = BeanUtil.copyProperties(entity, BulkShipmentDto.class);
        dto.setIsCost(entity.getShipmentCost() != null);
        dto.setCostId(Optional.ofNullable(entity.getShipmentCost()).map(DomainRoot::getId).orElse(null));
        dto.setCostNo(Optional.ofNullable(entity.getShipmentCost()).map(c -> c.getNo().toString()).orElse(null));
        dto.setCostStatus(Optional.ofNullable(entity.getShipmentCost()).map(c -> c.getStatus() != null ? c.getStatus().name() : null).orElse(null));
        return dto;
    }
}
