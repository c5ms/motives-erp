package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.GroupConverter;
import com.motiveschina.erp.application.model.dto.GroupDto;
import com.motiveschina.erp.application.model.query.GroupQuery;
import com.motiveschina.erp.domain.sys.user.Group;
import com.motiveschina.erp.domain.sys.user.GroupRepository;
import com.motiveschina.erp.domain.sys.user.UserGroupRepository;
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
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupConverter groupConverter;
    private final UserGroupRepository userGroupRepository;

    @Transactional(rollbackFor = Exception.class)
    public GroupDto save(GroupDto dto) {
        var entity = Optional.ofNullable(dto.getId())
            .map(groupRepository::require)
            .orElseGet(Group::new);

        validateCodeUnique(dto.getDeptCode(), entity.getId());

        entity.setDeptCode(dto.getDeptCode());
        entity.setName(dto.getName());
        entity.setDingDeptId(dto.getDingDeptId());
        entity.setActive(dto.getActive() != null ? dto.getActive() : true);

        groupRepository.save(entity);
        return groupConverter.toDto(entity);
    }

    private void validateCodeUnique(String deptCode, Long excludeId) {
        if (StringUtils.isBlank(deptCode)) return;
        var existing = groupRepository.findByDeptCode(deptCode);
        AssertionUtils.must(
            existing.isEmpty() || Objects.equals(existing.get().getId(), excludeId),
            "组编号已存在：" + deptCode
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var entity = groupRepository.require(id);
        userGroupRepository.deleteByGroupId(id);
        groupRepository.delete(entity);
    }

    @Transactional(readOnly = true)
    public Optional<GroupDto> getById(Long id) {
        return groupRepository.findById(id).map(groupConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<GroupDto> query(GroupQuery query, Pageable pageable) {
        var spec = Specifications.query(Group.class)
            .and(StringUtils.isNotBlank(query.getName()), (r, q, b) -> b.like(r.get(Group.Fields.name), "%" + query.getName() + "%"))
            .and(Objects.nonNull(query.getActive()), (r, q, b) -> b.equal(r.get(Group.Fields.active), query.getActive()))
            .getSpec();

        return groupRepository.findAll(spec, pageable).map(groupConverter::toDto);
    }

    @Transactional(readOnly = true)
    public java.util.List<GroupDto> listAllActive() {
        return groupRepository.findByActiveTrue().stream()
            .map(groupConverter::toDto)
            .toList();
    }
}
