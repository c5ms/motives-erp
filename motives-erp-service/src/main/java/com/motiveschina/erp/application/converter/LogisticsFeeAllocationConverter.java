package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.LogisticsFeeAllocationDto;
import com.motiveschina.erp.domain.shipment.logistics.LogisticsFee;
import com.motiveschina.erp.domain.shipment.logistics.LogisticsFeeAllocation;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LogisticsFeeAllocationConverter {

    public LogisticsFeeAllocationDto toDto(LogisticsFeeAllocation entity) {
        if (entity == null) return null;

        var dto = new LogisticsFeeAllocationDto();
        dto.setId(entity.getId());
        dto.setLogisticsAcceptanceId(entity.getLogisticsAcceptanceId());
        dto.setLogisticsFeeId(entity.getLogisticsFeeId());
        dto.setBulkShipmentId(entity.getBulkShipmentId());
        dto.setMaterialShipmentId(entity.getMaterialShipmentId());
        dto.setCurrency(entity.getCurrency());
        dto.setAllocatedAmount(entity.getAllocatedAmount());

        LogisticsFee fee = entity.getLogisticsFee();
        if (fee != null) {
            dto.setFeeType(fee.getFeeType());
            if (fee.getForwarder() != null) {
                dto.setForwarderName(fee.getForwarder().getShortName() != null
                    ? fee.getForwarder().getShortName()
                    : fee.getForwarder().getName());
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
}
