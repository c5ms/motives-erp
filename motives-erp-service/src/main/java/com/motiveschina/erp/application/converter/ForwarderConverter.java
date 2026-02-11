package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ForwarderDto;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.domain.common.partner.Forwarder;
import com.motiveschina.erp.domain.common.partner.ForwarderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ForwarderConverter {

    private final ForwarderRepository forwarderRepository;

    public Optional<ForwarderDto> toDto(Long id) {
        if (null == id) return Optional.empty();
        return forwarderRepository.findById(id).map(this::toDto);
    }

    public ForwarderDto toDto(Forwarder forwarder) {
        if (forwarder == null) return null;
        return ForwarderDto.builder()
            .id(forwarder.getId())
            .version(forwarder.getVersion())
            .name(forwarder.getName())
            .nameEn(forwarder.getNameEn())
            .shortName(forwarder.getShortName())
            .country(forwarder.getCountry())
            .region(forwarder.getRegion())
            .legalRepresentative(forwarder.getLegalRepresentative())
            .registeredCapital(forwarder.getRegisteredCapital())
            .unifiedCode(forwarder.getUnifiedCode())
            .address(forwarder.getAddress())
            .addressEn(forwarder.getAddressEn())
            .phone(forwarder.getPhone())
            .fax(forwarder.getFax())
            .email(forwarder.getEmail())
            .contactName(forwarder.getContactName())
            .contactPhone(forwarder.getContactPhone())
            .contactEmail(forwarder.getContactEmail())
            .paymentTerm(forwarder.getPaymentTerm())
            .paymentMethod(forwarder.getPaymentMethod())
            .settlementCurrency(forwarder.getSettlementCurrency())
            .bank(forwarder.getBank())
            .bankAddress(forwarder.getBankAddress())
            .bankAccount(forwarder.getBankAccount())
            .swiftCode(forwarder.getSwiftCode())
            .remark(forwarder.getRemark())
            .status(forwarder.getStatus())
            .build();
    }

    public Optional<ForwarderVo> toVo(Long id) {
        if (id == null) return Optional.empty();
        return forwarderRepository.findById(id).map(this::toVo);
    }

    public ForwarderVo toVo(Forwarder forwarder) {
        if (forwarder == null) return null;
        return ForwarderVo.builder()
            .id(forwarder.getId())
            .name(forwarder.getName())
            .shortName(forwarder.getShortName())
            .build();
    }
}
