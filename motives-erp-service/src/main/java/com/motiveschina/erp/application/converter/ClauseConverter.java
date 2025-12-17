package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ClauseDto;
import com.motiveschina.erp.application.model.vo.ClauseVo;
import com.motiveschina.erp.domain.common.clause.Clause;
import com.motiveschina.erp.domain.common.clause.ClauseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClauseConverter {

    private final ClauseRepository clauseRepository;

    public Optional<ClauseDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return clauseRepository.findById(id).map(this::toDto);
    }

    public ClauseDto toDto(Clause clause) {
        if (clause == null) {
            return null;
        }
        return ClauseDto.builder()
            .id(clause.getId())
            .name(clause.getName())
            .type(clause.getType())
            .content(clause.getContent())
            .status(clause.getStatus())
            .build();
    }

    public ClauseVo toVo(Clause clause) {
        if (clause == null) {
            return null;
        }
        var vo = new ClauseVo();
        vo.setId(clause.getId());
        vo.setName(clause.getName());
        vo.setType(clause.getType());
        vo.setContent(clause.getContent());
        return vo;
    }
}

