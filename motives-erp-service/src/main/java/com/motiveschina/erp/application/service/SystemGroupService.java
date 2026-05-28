package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SystemGroupConverter;
import com.motiveschina.erp.application.model.dto.SystemGroupDto;
import com.motiveschina.erp.application.model.query.SystemGroupQuery;
import com.motiveschina.erp.domain.sys.group.SystemGroup;
import com.motiveschina.erp.domain.sys.group.SystemGroupRepository;
import com.motiveschina.erp.domain.sys.group.UserSystemGroupRepository;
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
public class SystemGroupService {

    private final SystemGroupRepository systemGroupRepository;
    private final SystemGroupConverter systemGroupConverter;
    private final UserSystemGroupRepository userSystemGroupRepository;

    @Transactional(rollbackFor = Exception.class)
    public SystemGroupDto save(SystemGroupDto dto) {
        var entity = Optional.ofNullable(dto.getId())
            .map(systemGroupRepository::require)
            .orElseGet(SystemGroup::new);

        validateCodeUnique(dto.getCode(), entity.getId());

        entity.setCode(dto.getCode());
        entity.setName(dto.getName());
        entity.setDeptId(dto.getDeptId());
        entity.setAutoCreated(dto.getAutoCreated() != null ? dto.getAutoCreated() : false);
        entity.setActive(dto.getActive() != null ? dto.getActive() : true);

        systemGroupRepository.save(entity);
        return systemGroupConverter.toDto(entity);
    }

    private void validateCodeUnique(String code, Long excludeId) {
        if (StringUtils.isBlank(code)) return;
        var existing = systemGroupRepository.findByCode(code);
        AssertionUtils.must(
            existing.isEmpty() || Objects.equals(existing.get().getId(), excludeId),
            "架构编号已存在：" + code
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var entity = systemGroupRepository.require(id);
        userSystemGroupRepository.deleteBySystemGroupId(id);
        systemGroupRepository.delete(entity);
    }

    @Transactional(readOnly = true)
    public Optional<SystemGroupDto> getById(Long id) {
        return systemGroupRepository.findById(id).map(systemGroupConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<SystemGroupDto> query(SystemGroupQuery query, Pageable pageable) {
        var spec = Specifications.query(SystemGroup.class)
            .and(StringUtils.isNotBlank(query.getName()), (r, q, b) -> b.like(r.get(SystemGroup.Fields.name), "%" + query.getName() + "%"))
            .and(Objects.nonNull(query.getActive()), (r, q, b) -> b.equal(r.get(SystemGroup.Fields.active), query.getActive()))
            .and(Objects.nonNull(query.getAutoCreated()), (r, q, b) -> b.equal(r.get(SystemGroup.Fields.autoCreated), query.getAutoCreated()))
            .getSpec();

        return systemGroupRepository.findAll(spec, pageable).map(systemGroupConverter::toDto);
    }

    @Transactional(readOnly = true)
    public java.util.List<SystemGroupDto> listAllActive() {
        return systemGroupRepository.findByActiveTrue().stream()
            .map(systemGroupConverter::toDto)
            .toList();
    }
}
