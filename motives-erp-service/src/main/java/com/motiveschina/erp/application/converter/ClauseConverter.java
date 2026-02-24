package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ClauseDto;
import com.motiveschina.erp.domain.sys.clause.Clause;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ClauseConverter {

    private final ModelMapper modelMapper;

    public ClauseDto toDto(Clause clause) {
        if (clause == null) return null;
        return modelMapper.map(clause, ClauseDto.class);
    }

}

