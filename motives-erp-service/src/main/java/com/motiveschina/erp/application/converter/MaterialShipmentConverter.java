package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialShipmentDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderEntry;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.shipment.exp.MaterialShipment;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialShipmentConverter {

    private final ModelMapper modelMapper;
    private final BulkOrderRepository bulkOrderRepository;
    private final ShipmentOrderRepository shipmentOrderRepository;

    public MaterialShipmentDto toDto(MaterialShipment shipment) {
        if (shipment == null) return null;
        var receiptItem = shipment.getMaterialBatch();
        var contract = Optional.ofNullable(shipment.getPurchaseOrder())
            .or(() -> Optional.ofNullable(receiptItem)
                .map(MaterialBatch::getPurchaseOrderEntry)
                .map(PurchaseOrderEntry::getPurchaseOrder))
            .orElse(null);
        var dto = modelMapper.map(shipment, MaterialShipmentDto.class)
            .setMaterialBatchId(receiptItem != null ? receiptItem.getId() : null)
            .setMaterialBatch(Optional.ofNullable(receiptItem).map(d -> {
                var vo = modelMapper.map(d, MaterialBatchVo.class);
                if (d.getMaterialReceipt() != null && d.getMaterialReceipt().getNo() != null) {
                    vo.setMaterialReceiptNo(d.getMaterialReceipt().getNo().toString());
                }
                return vo;
            }).orElse(null))
            .setContractId(contract != null ? contract.getId() : null)
            .setPurchaseOrder(Optional.ofNullable(contract).map(c -> modelMapper.map(c, PurchaseOrderVo.class)).orElse(null))
            .setBulkOrderId(shipment.getBulkOrder() != null ? shipment.getBulkOrder().getId() : null)
            .setBulkOrder(Optional.ofNullable(shipment.getBulkOrder()).map(o -> {
                var vo = modelMapper.map(o, BulkOrderVo.class);
                vo.setNo(o.getNo());
                return vo;
            }).orElse(null))
            .setBulkOrderNo(shipment.getBulkOrder() != null && shipment.getBulkOrder().getNo() != null
                ? shipment.getBulkOrder().getNo().toString() : null)
            .setShipmentOrderId(shipment.getShipmentOrderId())
            .setShipmentOrder(Optional.ofNullable(shipment.getShipmentOrderId())
                .flatMap(shipmentOrderRepository::findById)
                .map(this::toShipmentOrderVo)
                .orElse(null));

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
        dto.setSplitLabel(shipment.getSplitLabel());
        dto.setCompany(Optional.ofNullable(shipment.getCompany())
            .or(() -> Optional.ofNullable(receiptItem).map(MaterialBatch::getCompany))
            .or(() -> Optional.ofNullable(contract).map(c -> c.getCompany()))
            .map(c -> modelMapper.map(c, CompanyVo.class))
            .orElse(null));
        dto.setItemNo(shipment.getItemNo());

        if (shipment.getCustomer() != null) {
            dto.setCustomer(modelMapper.map(shipment.getCustomer(), CustomerVo.class));
        }
        if (shipment.getStyle() != null) {
            dto.setStyle(modelMapper.map(shipment.getStyle(), StyleVo.class));
        }
        if (shipment.getReceiveFactory() != null) {
            dto.setReceiveFactory(modelMapper.map(shipment.getReceiveFactory(), FactoryVo.class));
        }

        dto.setContractUnitPrice(shipment.getContractUnitPrice());
        dto.setSettledUnitPrice(shipment.getSettledUnitPrice());
        dto.setExchangeRate(shipment.getExchangeRate());
        dto.setCustomsUnitPrice(shipment.getCustomsUnitPrice());
        dto.setClearanceUnitPrice(shipment.getClearanceUnitPrice());
        dto.setCostUnitPrice(shipment.getCostUnitPrice());
        dto.setCostRate(shipment.getCostRate());
        dto.setPurchaseCurrency(Optional.ofNullable(shipment.getPurchaseCurrency())
            .or(() -> Optional.ofNullable(receiptItem).map(MaterialBatch::getPurchaseCurrency))
            .or(() -> Optional.ofNullable(contract).map(PurchaseOrder::getCurrency))
            .orElse(null));

        var material = shipment.getMaterial();
        if (material != null) {
            var materialVo = modelMapper.map(material, MaterialVo.class);
            materialVo.setHsCode(material.getHsCode());
            materialVo.setGdsModelDesc(material.getGdsModelDesc());
            materialVo.setCustomsUnit(material.getCustomsUnit());
            dto.setMaterial(materialVo);
            dto.setBrand(material.getGdsModelDesc());
            dto.setInlandOrigin(material.getDomesticSource());
        } else {
            dto.setBrand(shipment.getBrand());
            dto.setInlandOrigin(shipment.getInlandOrigin());
        }

        return dto;
    }

    private ShipmentOrderVo toShipmentOrderVo(ShipmentOrder shipmentOrder) {
        var vo = new ShipmentOrderVo();
        vo.setId(shipmentOrder.getId());
        vo.setNo(shipmentOrder.getNo() != null ? shipmentOrder.getNo().toString() : null);
        vo.setLoadingNo(shipmentOrder.getLoadingNo());
        vo.setGoodType(shipmentOrder.getGoodType());
        vo.setInvoiceNo(shipmentOrder.getInvoiceNo());
        vo.setStatus(shipmentOrder.getStatus());
        return vo;
    }
}
