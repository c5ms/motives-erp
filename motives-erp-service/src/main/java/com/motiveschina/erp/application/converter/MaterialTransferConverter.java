package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialTransferDto;
import com.motiveschina.erp.domain.material.transfer.MaterialTransfer;
import com.motiveschina.erp.domain.material.transfer.MaterialTransferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialTransferConverter {

    private final MaterialTransferRepository materialTransferRepository;

    public Optional<MaterialTransferDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialTransferRepository.findById(id).map(this::toDto);
    }

    public MaterialTransferDto toDto(MaterialTransfer transfer) {
        if (transfer == null) {
            return null;
        }
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        return MaterialTransferDto.builder()
            .id(transfer.getId())
            .requestId(transfer.getRequest() != null ? transfer.getRequest().getId() : null)
            .materialId(transfer.getMaterial() != null ? transfer.getMaterial().getId() : null)
            .material(materialConverter.toVo(transfer.getMaterial() != null ? transfer.getMaterial().getId() : null).orElse(null))
            .inventoryId(transfer.getInventoryId())
            .transferQty(transfer.getTransferQty())
            .effectiveQty(transfer.getEffectiveQty())
            .receivedQty(transfer.getReceivedQty())
            .deliveryDate(transfer.getDeliveryDate())
            .originalFactoryId(transfer.getOriginalFactory() != null ? transfer.getOriginalFactory().getId() : null)
            .originalFactory(transfer.getOriginalFactory() != null ? factoryConverter.toVo(transfer.getOriginalFactory().getId()).orElse(null) : null)
            .receiveFactoryId(transfer.getReceiveFactory() != null ? transfer.getReceiveFactory().getId() : null)
            .receiveFactory(transfer.getReceiveFactory() != null ? factoryConverter.toVo(transfer.getReceiveFactory().getId()).orElse(null) : null)
            .remark(transfer.getRemark())
            .build();
    }

}
