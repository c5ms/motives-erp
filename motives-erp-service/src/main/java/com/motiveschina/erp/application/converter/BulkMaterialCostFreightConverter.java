package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkMaterialCostFreightDto;
import com.motiveschina.erp.domain.bulk.cost.BulkFreightCost;
import com.motiveschina.erp.domain.shipment.material.MaterialExport;
import com.motiveschina.erp.domain.shipment.brokerage.ExportOrderRepository;
import com.motiveschina.erp.domain.shipment.brokerage.ExportOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BulkMaterialCostFreightConverter {

    private final ExportOrderRepository exportOrderRepository;

    public BulkMaterialCostFreightDto toDto(BulkFreightCost entity) {
        if (entity == null) return null;

        var dto = new BulkMaterialCostFreightDto();
        dto.setId(entity.getId());
        dto.setMaterialCostId(entity.getMaterialCost() != null ? entity.getMaterialCost().getId() : null);
        dto.setMaterialExportId(entity.getMaterialExportId());
        dto.setLogisticsFeeId(entity.getLogisticsFeeId());
        dto.setFeeType(entity.getFeeType());
        dto.setCurrency(entity.getCurrency());
        dto.setAllocatedAmountOriginal(entity.getAllocatedAmountOriginal());
        dto.setAllocatedAmountUsd(entity.getAllocatedAmountUsd());
        dto.setPayerId(entity.getPayerId());

        MaterialExport shipment = entity.getMaterialExport();
        if (shipment != null) {
            if (shipment.getPurchaseOrder() != null && shipment.getPurchaseOrder().getNo() != null) {
                dto.setMaterialExportNo(shipment.getPurchaseOrder().getNo().toString());
            }

            Long exportOrderId = shipment.getExportOrderId();
            if (exportOrderId != null) {
                Optional<ExportOrder> requestOpt = exportOrderRepository.findById(exportOrderId);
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
