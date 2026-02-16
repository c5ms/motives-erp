package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ClauseDto;
import com.motiveschina.erp.application.model.vo.ClauseVo;
import com.motiveschina.erp.domain.sys.clause.Clause;
import com.motiveschina.erp.domain.sys.clause.ClauseRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClauseConverter {

    private final ClauseRepository clauseRepository;
    private final ModelMapper modelMapper;

    public ClauseDto toDto(Clause clause) {
        if (clause == null) return null;
        return modelMapper.map(clause, ClauseDto.class);
    }

    public ClauseVo toVo(Clause clause) {
        if (clause == null) return null;
        return modelMapper.map(clause, ClauseVo.class);
    }
}

