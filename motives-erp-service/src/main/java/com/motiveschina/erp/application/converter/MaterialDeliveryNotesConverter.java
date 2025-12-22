package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialDeliveryNotesDto;
import com.motiveschina.erp.domain.purchase.MaterialDeliveryNotes;
import com.motiveschina.erp.domain.purchase.MaterialDeliveryNotesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialDeliveryNotesConverter {

    private final MaterialDeliveryNotesRepository materialDeliveryNotesRepository;

    public Optional<MaterialDeliveryNotesDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialDeliveryNotesRepository.findById(id).map(this::toDto);
    }

    public MaterialDeliveryNotesDto toDto(MaterialDeliveryNotes notes) {
        if (notes == null) {
            return null;
        }

        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var materialPurchaseOrderConverter = SpringUtil.getBean(MaterialPurchaseOrderConverter.class);
        var itemConverter = SpringUtil.getBean(MaterialDeliveryNotesItemConverter.class);

        return MaterialDeliveryNotesDto.builder()
            .id(notes.getId())
            .version(notes.getVersion())
            .materialPurchaseOrderId(notes.getMaterialPurchaseOrder() != null ? notes.getMaterialPurchaseOrder().getId() : null)
            .materialPurchaseOrder(notes.getMaterialPurchaseOrder() != null ? materialPurchaseOrderConverter.toVo(notes.getMaterialPurchaseOrder().getId()).orElse(null) : null)
            .no(notes.getNo())
            .destinationType(notes.getDestinationType())
            .factoryId(notes.getFactory() != null ? notes.getFactory().getId() : null)
            .factory(notes.getFactory() != null ? factoryConverter.toVo(notes.getFactory().getId()).orElse(null) : null)
            .consignee(notes.getConsignee())
            .deliveryDate(notes.getDeliveryDate())
            .address(notes.getAddress())
            .tel(notes.getTel())
            .contact(notes.getContact())
            .items(itemConverter.toDtoList(notes.getItems()))
            .remark(notes.getRemark())
            .deliveryProgress(notes.getDeliveryProgress())
            .status(notes.getStatus())
            .build();
    }
}

