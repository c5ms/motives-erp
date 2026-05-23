package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkMaterialCostFreightDto;
import com.motiveschina.erp.domain.bulk.cost.BulkFreightCost;
import com.motiveschina.erp.domain.shipment.logistics.LogisticsAcceptanceRepository;
import com.motiveschina.erp.domain.shipment.exp.ExportOrder;
import com.motiveschina.erp.domain.shipment.exp.ExportOrderRepository;
import com.motiveschina.erp.domain.shipment.exp.MaterialShipment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BulkMaterialCostFreightConverter {

    private final ExportOrderRepository shipmentOrderRepository;
    private final LogisticsAcceptanceRepository logisticsAcceptanceRepository;

    public BulkMaterialCostFreightDto toDto(BulkFreightCost entity) {
        if (entity == null) return null;

        var dto = new BulkMaterialCostFreightDto();
        dto.setId(entity.getId());
        dto.setMaterialCostId(entity.getMaterialCost() != null ? entity.getMaterialCost().getId() : null);
        dto.setMaterialShipmentId(entity.getMaterialShipmentId());
        dto.setLogisticsFeeId(entity.getLogisticsFeeId());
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

            Long exportOrderId = shipment.getExportOrderId();
            if (exportOrderId != null) {
                Optional<ExportOrder> requestOpt = shipmentOrderRepository.findById(exportOrderId);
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
