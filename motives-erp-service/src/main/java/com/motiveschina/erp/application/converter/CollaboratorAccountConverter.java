package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CollaboratorAccountDto;
import com.motiveschina.erp.domain.sys.collaborator.CollaboratorAccount;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CollaboratorAccountConverter {

    private final ModelMapper modelMapper;

    public CollaboratorAccountDto toDto(CollaboratorAccount account) {
        if (account == null) return null;
        return modelMapper.map(account, CollaboratorAccountDto.class);
    }
}