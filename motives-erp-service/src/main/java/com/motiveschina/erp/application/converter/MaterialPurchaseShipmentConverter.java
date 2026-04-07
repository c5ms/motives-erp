package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseShipmentDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialPurchaseShipmentConverter {

    private final BulkOrderRepository bulkOrderRepository;

    public MaterialPurchaseShipmentDto toDto(MaterialPurchaseShipment shipment) {
        if (shipment == null) return null;
        var receiptItem = shipment.getReceiptItem();
        var contract = Optional.ofNullable(shipment.getContract())
            .or(() -> Optional.ofNullable(receiptItem)
                .map(i -> i.getContractEntry())
                .map(e -> e.getContract()))
            .orElse(null);
        var dto = BeanUtil.copyProperties(shipment, MaterialPurchaseShipmentDto.class);
        dto.setReceiptItemId(receiptItem != null ? receiptItem.getId() : null);
        dto.setReceiptItem(Optional.ofNullable(receiptItem).map(d -> BeanUtil.copyProperties(d, MaterialPurchaseReceiptItemVo.class)).orElse(null));
        dto.setContractId(contract != null ? contract.getId() : null);
        dto.setContract(Optional.ofNullable(contract).map(c -> BeanUtil.copyProperties(c, MaterialPurchaseContractVo.class)).orElse(null));
        dto.setBulkOrder(Optional.ofNullable(shipment.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> BeanUtil.copyProperties(o, BulkOrderVo.class)).orElse(null));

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
        dto.setCompany(Optional.ofNullable(contract).map(c -> c.getCompany() != null ? c.getCompany() : null).map(c -> BeanUtil.copyProperties(c, CompanyVo.class)).orElse(null));
        dto.setItemNo(shipment.getItemNo());

        return dto;
    }
}
