package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.PurchaseDeliveryNotesDto;
import com.motiveschina.erp.domain.purchasev2.PurchaseDeliveryNotes;
import com.motiveschina.erp.domain.purchasev2.PurchaseDeliveryNotesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseDeliveryNotesConverter {

    private final PurchaseDeliveryNotesRepository purchaseDeliveryNotesRepository;

    public Optional<PurchaseDeliveryNotesDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return purchaseDeliveryNotesRepository.findById(id).map(this::toDto);
    }

    public PurchaseDeliveryNotesDto toDto(PurchaseDeliveryNotes notes) {
        if (notes == null) {
            return null;
        }

        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var itemConverter = SpringUtil.getBean(PurchaseDeliveryNotesItemConverter.class);

        return PurchaseDeliveryNotesDto.builder()
            .id(notes.getId())
            .version(notes.getVersion())
            .purchaseContractId(notes.getPurchaseContract() != null ? notes.getPurchaseContract().getId() : null)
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

