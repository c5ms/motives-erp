package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.ClauseConverter;
import com.motiveschina.erp.application.model.dto.ClauseDto;
import com.motiveschina.erp.application.model.query.ClauseQuery;
import com.motiveschina.erp.domain.sys.clause.Clause;
import com.motiveschina.erp.domain.sys.clause.ClauseRepository;
import com.motiveschina.erp.domain.sys.clause.ClauseStatus;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClauseService {

    private final ClauseRepository clauseRepository;
    private final ClauseConverter clauseConverter;

    @Transactional(rollbackFor = Exception.class)
    public ClauseDto save(ClauseDto dto) {
        var clause = Optional.ofNullable(dto.getId())
            .map(clauseRepository::require)
            .orElseGet(Clause::new);

        clause.setName(dto.getName());
        clause.setType(dto.getType());
        clause.setContent(dto.getContent());

        clauseRepository.save(clause);
        return clauseConverter.toDto(clause);
    }

    @Transactional(rollbackFor = Exception.class)
    public ClauseDto submit(Long id) {
        var clause = clauseRepository.require(id);
        clause.submit();
        clauseRepository.save(clause);
        return clauseConverter.toDto(clause);
    }

    @Transactional(rollbackFor = Exception.class)
    public ClauseDto enable(Long id) {
        var clause = clauseRepository.require(id);
        clause.enable();
        clauseRepository.save(clause);
        return clauseConverter.toDto(clause);
    }

    @Transactional(rollbackFor = Exception.class)
    public ClauseDto disable(Long id) {
        var clause = clauseRepository.require(id);
        clause.disable();
        clauseRepository.save(clause);
        return clauseConverter.toDto(clause);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var clause = clauseRepository.require(id);
        AssertionUtils.must(clause.getStatus() == ClauseStatus.DRAFT, "只有草稿状态可以删除");
        clauseRepository.delete(clause);
    }

    @Transactional(readOnly = true)
    public Optional<ClauseDto> getById(Long id) {
        return clauseRepository.findById(id).map(clauseConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<ClauseDto> query(ClauseQuery query, Pageable pageable) {
        var spec = Specifications.query(Clause.class)
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get("name"), "%" + query.getName() + "%"))
            .and(Objects.nonNull(query.getType()), (root, q, b) -> b.equal(root.get("type"), query.getType()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .getSpec();
        return clauseRepository.findAll(spec, pageable).map(clauseConverter::toDto);
    }
}
