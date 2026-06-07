package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.LogisticsFeeAllocationDto;
import com.motiveschina.erp.domain.shipment.material.MaterialExport;
import com.motiveschina.erp.domain.shipment.brokerage.ShipmentFee;
import com.motiveschina.erp.domain.shipment.brokerage.ShipmentFeeAllocation;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipment;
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
        dto.setLogisticsAcceptanceId(entity.getBulkShipmentOrderId());
        dto.setLogisticsFeeId(entity.getShipmentFeeId());
        dto.setBulkShipmentId(entity.getBulkShipmentId());
        dto.setMaterialExportId(entity.getMaterialExportId());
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

        MaterialExport materialExport = entity.getMaterialExport();
        if (materialExport != null) {
            if (materialExport.getPurchaseOrder() != null && materialExport.getPurchaseOrder().getNo() != null) {
                dto.setInvoiceNo(materialExport.getPurchaseOrder().getNo().toString());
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
