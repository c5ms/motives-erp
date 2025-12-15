package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.FactoryContactDto;
import com.motiveschina.erp.application.model.dto.FactoryDto;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.common.partner.FactoryContact;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FactoryConverter {

    private final FactoryRepository factoryRepository;

    public Optional<FactoryDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return factoryRepository.findById(id).map(this::toDto);
    }

    public FactoryDto toDto(Factory factory) {
        if (factory == null) {
            return null;
        }
        List<FactoryContactDto> contactDtos = new ArrayList<>();
        if (factory.getContacts() != null) {
            for (FactoryContact contact : factory.getContacts()) {
                contactDtos.add(FactoryContactDto.builder()
                    .id(contact.getId())
                    .contactName(contact.getContactName())
                    .contactPhone(contact.getContactPhone())
                    .contactFax(contact.getContactFax())
                    .contactEmail(contact.getContactEmail())
                    .contactRemark(contact.getRemark())
                    .build());
            }
        }
        return FactoryDto.builder()
            .id(factory.getId())
            .version(factory.getVersion())
            .name(factory.getName())
            .nameEn(factory.getNameEn())
            .shortName(factory.getShortName())
            .address(factory.getAddress())
            .addressEn(factory.getAddressEn())
            .country(factory.getCountry())
            .region(factory.getRegion())
            .legalRepresentative(factory.getLegalRepresentative())
            .phone(factory.getPhone())
            .fax(factory.getFax())
            .email(factory.getEmail())
            .unifiedCode(factory.getUnifiedCode())
            .paymentMethod(factory.getPaymentMethod())
            .type(factory.getType())
            .cooperationDate(factory.getCooperationDate())
            .remark(factory.getRemark())
            .bank(factory.getBank())
            .bankAddress(factory.getBankAddress())
            .bankAccount(factory.getBankAccount())
            .swiftCode(factory.getSwiftCode())
            .isOversea(factory.getIsOversea())
            .importExportRight(factory.getImportExportRight())
            .paymentTerm(factory.getPaymentTerm())
            .status(factory.getStatus())
            .contacts(contactDtos)
            .build();
    }

    public Optional<com.motiveschina.erp.application.model.vo.FactoryVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return factoryRepository.findById(id).map(this::toVo);
    }

    public com.motiveschina.erp.application.model.vo.FactoryVo toVo(Factory factory) {
        if (factory == null) {
            return null;
        }
        return com.motiveschina.erp.application.model.vo.FactoryVo.builder()
            .id(factory.getId())
            .name(factory.getName())
            .shortName(factory.getShortName())
            .build();
    }
}

