package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BizDictDto;
import com.motiveschina.erp.domain.common.dictionary.BizDict;
import com.motiveschina.erp.domain.common.dictionary.BizDictRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BizDictConverter {

    private final BizDictRepository bizDictRepository;

    public Optional<BizDictDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return bizDictRepository.findById(id).map(this::toDto);
    }

    public BizDictDto toDto(BizDict bizDict) {
        if (bizDict == null) {
            return null;
        }
        return BizDictDto.builder()
            .id(bizDict.getId())
            .dictionary(bizDict.getDictionary())
            .code(bizDict.getCode())
            .label(bizDict.getLabel())
            .description(bizDict.getDescription())
            .extension(bizDict.getExtension())
            .status(bizDict.getStatus())
            .build();
    }
}

