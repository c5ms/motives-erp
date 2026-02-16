package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiverDto;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseReceiver;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseReceiverConverter {

    private final FactoryRepository factoryRepository;
    private final ModelMapper modelMapper;

    public MaterialPurchaseReceiverDto toDto(MaterialPurchaseReceiver receiver) {
        if (receiver == null) return null;
        return modelMapper.map(receiver, MaterialPurchaseReceiverDto.class)
            .setFactory(Optional.ofNullable(receiver.getFactoryId()).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null));
    }

    public MaterialPurchaseReceiver fromDto(MaterialPurchaseReceiverDto dto) {
        if (dto == null) {
            return null;
        }
        var receiver = new MaterialPurchaseReceiver();
        receiver.setFactoryId(dto.getFactoryId());
        receiver.setContactName(dto.getContactName());
        receiver.setContactPhone(dto.getContactPhone());
        receiver.setAddress(dto.getAddress());
        receiver.setRemark(dto.getRemark());
        return receiver;
    }

}
