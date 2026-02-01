package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.PurchaseContractReceiveFactoryDto;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractReceiveFactory;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractReceiveFactoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseContractReceiveFactoryConverter {

    private final MaterialPurchaseContractReceiveFactoryRepository repository;

    public Optional<PurchaseContractReceiveFactoryDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return repository.findById(id).map(this::toDto);
    }

    public PurchaseContractReceiveFactoryDto toDto(MaterialPurchaseContractReceiveFactory receiveFactory) {
        if (receiveFactory == null) {
            return null;
        }

        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);

        return PurchaseContractReceiveFactoryDto.builder()
            .id(receiveFactory.getId())
            .version(receiveFactory.getVersion())
            .purchaseContractId(receiveFactory.getMaterialPurchaseContract() != null ? receiveFactory.getMaterialPurchaseContract().getId() : null)
            .factoryId(receiveFactory.getFactory() != null ? receiveFactory.getFactory().getId() : null)
            .factory(receiveFactory.getFactory() != null ? factoryConverter.toVo(receiveFactory.getFactory().getId()).orElse(null) : null)
            .contactName(receiveFactory.getContactName())
            .contactPhone(receiveFactory.getContactPhone())
            .address(receiveFactory.getAddress())
            .remark(receiveFactory.getRemark())
            .build();
    }

}
