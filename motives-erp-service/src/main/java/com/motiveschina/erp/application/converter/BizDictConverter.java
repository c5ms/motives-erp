package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BizDictDto;
import com.motiveschina.erp.domain.sys.dictionary.BizDict;
import com.motiveschina.erp.domain.sys.dictionary.BizDictRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BizDictConverter {

    private final ModelMapper modelMapper;

    public BizDictDto toDto(BizDict bizDict) {
        if (bizDict == null) {
            return null;
        }
        return modelMapper.map(bizDict, BizDictDto.class);
    }
}

