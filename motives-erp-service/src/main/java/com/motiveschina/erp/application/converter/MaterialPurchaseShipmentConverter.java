package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseShipmentDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractEntry;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialPurchaseShipmentConverter {

    private final ModelMapper modelMapper;
    private final BulkOrderRepository bulkOrderRepository;

    public MaterialPurchaseShipmentDto toDto(MaterialPurchaseShipment shipment) {
        if (shipment == null) return null;
        var receiptItem = shipment.getReceiptItem();
        var contract = Optional.ofNullable(shipment.getContract())
            .or(() -> Optional.ofNullable(receiptItem)
                .map(MaterialPurchaseReceiptItem::getContractEntry)
                .map(MaterialPurchaseContractEntry::getContract))
            .orElse(null);
        var dto = modelMapper.map(shipment, MaterialPurchaseShipmentDto.class)
            .setReceiptItemId(receiptItem != null ? receiptItem.getId() : null)
            .setReceiptItem(Optional.ofNullable(receiptItem).map(d -> {
                var vo = modelMapper.map(d, MaterialPurchaseReceiptItemVo.class);
                if (d.getReceipt() != null && d.getReceipt().getNo() != null) {
                    vo.setReceiptNo(d.getReceipt().getNo().toString());
                }
                return vo;
            }).orElse(null))
            .setContractId(contract != null ? contract.getId() : null)
            .setContract(Optional.ofNullable(contract).map(c -> modelMapper.map(c, MaterialPurchaseContractVo.class)).orElse(null))
            .setBulkOrder(Optional.ofNullable(shipment.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null));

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
        dto.setIncoterms(shipment.getIncoterms());
        dto.setCompany(Optional.ofNullable(contract).map(c -> c.getCompany() != null ? c.getCompany() : null).map(c -> modelMapper.map(c, CompanyVo.class)).orElse(null));
        dto.setItemNo(shipment.getItemNo());

        if (shipment.getCustomer() != null) {
            dto.setCustomer(modelMapper.map(shipment.getCustomer(), CustomerVo.class));
        }
        if (shipment.getStyle() != null) {
            dto.setStyle(modelMapper.map(shipment.getStyle(), StyleVo.class));
        }

        return dto;
    }
}
