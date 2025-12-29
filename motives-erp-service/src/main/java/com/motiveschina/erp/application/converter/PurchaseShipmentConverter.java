package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.PurchaseShipmentDto;
import com.motiveschina.erp.application.model.dto.PurchaseShipmentItemDto;
import com.motiveschina.erp.domain.purchase.PurchaseShipment;
import com.motiveschina.erp.domain.purchase.PurchaseShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseShipmentConverter {

    private final PurchaseShipmentRepository purchaseShipmentRepository;
    private final PurchaseShipmentItemConverter purchaseShipmentItemConverter;

    public Optional<PurchaseShipmentDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return purchaseShipmentRepository.findById(id).map(this::toDto);
    }

    public PurchaseShipmentDto toDto(PurchaseShipment shipment) {
        if (shipment == null) {
            return null;
        }

        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);

        List<PurchaseShipmentItemDto> items = shipment.getItems() != null
            ? shipment.getItems().stream().map(purchaseShipmentItemConverter::toDto).toList()
            : Collections.emptyList();

        return PurchaseShipmentDto.builder()
            .id(shipment.getId())
            .version(shipment.getVersion())
            .purchaseContractId(shipment.getPurchaseContract() != null ? shipment.getPurchaseContract().getId() : null)
            .no(shipment.getNo() != null ? shipment.getNo().toString() : null)
            .destinationType(shipment.getDestinationType() != null ? shipment.getDestinationType().name() : null)
            .factoryId(shipment.getFactory() != null ? shipment.getFactory().getId() : null)
            .factory(factoryConverter.toVo(shipment.getFactory() != null ? shipment.getFactory().getId() : null).orElse(null))
            .shipmentDate(shipment.getShipmentDate())
            .address(shipment.getAddress())
            .tel(shipment.getTel())
            .contact(shipment.getContact())
            .remark(shipment.getRemark())
            .items(items)
            .progress(shipment.getProgress() != null ? shipment.getProgress().name() : null)
            .createAt(shipment.getCreateAt())
            .updateAt(shipment.getUpdateAt())
            .build();
    }
}

