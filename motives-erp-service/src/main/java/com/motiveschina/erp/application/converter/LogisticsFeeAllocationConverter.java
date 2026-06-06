package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.LogisticsFeeAllocationDto;
import com.motiveschina.erp.domain.shipment.exp.MaterialShipment;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFee;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFeeAllocation;
import com.motiveschina.erp.domain.shipment.exp.BulkShipment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class LogisticsFeeAllocationConverter {

    public LogisticsFeeAllocationDto toDto(ShipmentFeeAllocation entity) {
        if (entity == null) return null;

        var dto = new LogisticsFeeAllocationDto();
        dto.setId(entity.getId());
        dto.setLogisticsAcceptanceId(entity.getShipmentOrderId());
        dto.setLogisticsFeeId(entity.getShipmentFeeId());
        dto.setBulkShipmentId(entity.getBulkShipmentId());
        dto.setMaterialShipmentId(entity.getMaterialShipmentId());
        dto.setCurrency(entity.getCurrency());
        dto.setAllocatedAmount(entity.getAllocatedAmount());

        ShipmentFee fee = entity.getShipmentFee();
        if (fee != null) {
            dto.setFeeType(fee.getFeeType());
            if (fee.getForwarder() != null) {
                dto.setForwarderName(fee.getForwarder().getShortName() != null
                    ? fee.getForwarder().getShortName()
                    : fee.getForwarder().getName());
            }
            if (fee.getCompany() != null) {
                dto.setPayerName(fee.getCompany().getShortName() != null
                    ? fee.getCompany().getShortName()
                    : fee.getCompany().getName());
            }
        }

        BulkShipment shipment = entity.getBulkShipment();
        if (shipment != null) {
            dto.setInvoiceNo(shipment.getInvoiceNo());
        }

        MaterialShipment materialShipment = entity.getMaterialShipment();
        if (materialShipment != null) {
            if (materialShipment.getPurchaseOrder() != null && materialShipment.getPurchaseOrder().getNo() != null) {
                dto.setInvoiceNo(materialShipment.getPurchaseOrder().getNo().toString());
            }
        }

        return dto;
    }

    public List<LogisticsFeeAllocationDto> toDtoList(List<ShipmentFeeAllocation> entities) {
        if (entities == null || entities.isEmpty()) return Collections.emptyList();
        return entities.stream()
            .map(this::toDto)
            .toList();
    }
}
