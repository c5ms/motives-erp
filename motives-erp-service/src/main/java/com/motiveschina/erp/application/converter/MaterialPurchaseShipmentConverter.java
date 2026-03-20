package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseShipmentDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseScheduleVo;
import com.motiveschina.erp.application.model.vo.SasNptsEmlHeadVo;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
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
        var schedule = shipment.getPurchaseSchedule();
        var contract = Optional.ofNullable(shipment.getContract()).or(() -> Optional.ofNullable(schedule).map(MaterialPurchaseSchedule::getContract)).orElse(null);
        var dto = modelMapper.map(shipment, MaterialPurchaseShipmentDto.class)
            .setPurchaseScheduleId(schedule != null ? schedule.getId() : null)
            .setPurchaseSchedule(Optional.ofNullable(schedule).map(s -> modelMapper.map(s, MaterialPurchaseScheduleVo.class)).orElse(null))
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

        return dto;
    }
}
