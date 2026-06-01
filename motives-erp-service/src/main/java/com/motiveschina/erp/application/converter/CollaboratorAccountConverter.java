package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CollaboratorAccountDto;
import com.motiveschina.erp.domain.core.model.PartnerType;
import com.motiveschina.erp.domain.sys.collaborator.CollaboratorAccount;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CollaboratorAccountConverter {

    private final ModelMapper modelMapper;
    private final FactoryRepository factoryRepository;
    private final SupplierRepository supplierRepository;

    public CollaboratorAccountDto toDto(CollaboratorAccount account) {
        if (account == null) return null;
        CollaboratorAccountDto dto = modelMapper.map(account, CollaboratorAccountDto.class);
        dto.setPartnerName(getPartnerName(account.getPartnerId(), account.getPartnerType()));
        return dto;
    }

    private String getPartnerName(Long partnerId, PartnerType partnerType) {
        if (partnerId == null || partnerType == null) return null;
        if (partnerType == PartnerType.FACTORY) {
            return factoryRepository.findById(partnerId).map(f -> f.getName()).orElse(null);
        } else if (partnerType == PartnerType.SUPPLIER) {
            return supplierRepository.findById(partnerId).map(s -> s.getName()).orElse(null);
        }
        return null;
    }
}