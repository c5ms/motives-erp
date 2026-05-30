package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.DeptConverter;
import com.motiveschina.erp.application.model.dto.DeptDto;
import com.motiveschina.erp.application.model.query.DeptQuery;
import com.motiveschina.erp.domain.sys.user.Dept;
import com.motiveschina.erp.domain.sys.user.DeptRepository;
import com.motiveschina.erp.domain.sys.user.UserDeptRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.core.Specifications;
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
public class DeptService {

    private final DeptRepository deptRepository;
    private final DeptConverter deptConverter;
    private final UserDeptRepository userDeptRepository;

    @Transactional(rollbackFor = Exception.class)
    public DeptDto save(DeptDto dto) {
        var entity = Optional.ofNullable(dto.getId())
            .map(deptRepository::require)
            .orElseGet(Dept::new);

        validateCodeUnique(dto.getCode(), entity.getId());

        entity.setCode(dto.getCode());
        entity.setName(dto.getName());
        entity.setDeptId(dto.getDeptId());
        entity.setActive(dto.getActive() != null ? dto.getActive() : true);

        deptRepository.save(entity);
        return deptConverter.toDto(entity);
    }

    private void validateCodeUnique(String code, Long excludeId) {
        if (StringUtils.isBlank(code)) return;
        var existing = deptRepository.findByCode(code);
        AssertionUtils.must(
            existing.isEmpty() || Objects.equals(existing.get().getId(), excludeId),
            "部门编号已存在：" + code
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var entity = deptRepository.require(id);
        userDeptRepository.deleteByDeptId(id);
        deptRepository.delete(entity);
    }

    @Transactional(readOnly = true)
    public Optional<DeptDto> getById(Long id) {
        return deptRepository.findById(id).map(deptConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<DeptDto> query(DeptQuery query, Pageable pageable) {
        var spec = Specifications.query(Dept.class)
            .and(StringUtils.isNotBlank(query.getName()), (r, q, b) -> b.like(r.get(Dept.Fields.name), "%" + query.getName() + "%"))
            .and(Objects.nonNull(query.getActive()), (r, q, b) -> b.equal(r.get(Dept.Fields.active), query.getActive()))
            .getSpec();

        return deptRepository.findAll(spec, pageable).map(deptConverter::toDto);
    }

    @Transactional(readOnly = true)
    public java.util.List<DeptDto> listAllActive() {
        return deptRepository.findByActiveTrue().stream()
            .map(deptConverter::toDto)
            .toList();
    }
}
