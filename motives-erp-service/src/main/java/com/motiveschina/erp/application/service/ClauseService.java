package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ClauseDto;
import com.motiveschina.erp.application.model.query.ClauseQuery;
import com.motiveschina.erp.domain.common.clause.Clause;
import com.motiveschina.erp.domain.common.clause.ClauseFilter;
import com.motiveschina.erp.domain.common.clause.ClauseRepository;
import com.motiveschina.erp.domain.common.clause.ClauseStatus;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClauseService {

    private final ClauseRepository clauseRepository;

    @Transactional(rollbackFor = Exception.class)
    public Clause save(ClauseDto dto) {
        var clause = Optional.ofNullable(dto.getId())
            .map(clauseRepository::require)
            .orElseGet(Clause::new);

        clause.setName(dto.getName());
        clause.setType(dto.getType());
        clause.setContent(dto.getContent());

        clauseRepository.save(clause);
        return clause;
    }

    @Transactional(rollbackFor = Exception.class)
    public Clause submit(Long id) {
        var clause = clauseRepository.require(id);
        clause.submit();
        clauseRepository.save(clause);
        return clause;
    }

    @Transactional(rollbackFor = Exception.class)
    public Clause enable(Long id) {
        var clause = clauseRepository.require(id);
        clause.enable();
        clauseRepository.save(clause);
        return clause;
    }

    @Transactional(rollbackFor = Exception.class)
    public Clause disable(Long id) {
        var clause = clauseRepository.require(id);
        clause.disable();
        clauseRepository.save(clause);
        return clause;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var clause = clauseRepository.require(id);
        AssertionUtils.must(clause.getStatus() == ClauseStatus.DRAFT, Clause.INVALID_STATUS);
        clauseRepository.delete(clause);
    }

    @Transactional(readOnly = true)
    public Page<Clause> query(ClauseQuery query, Pageable pageable) {
        var filter = ClauseFilter.builder()
            .name(query.getName())
            .type(query.getType())
            .status(query.getStatus())
            .build();
        return clauseRepository.query(filter, pageable);
    }
}

