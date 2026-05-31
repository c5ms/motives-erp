package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.GroupConverter;
import com.motiveschina.erp.application.model.dto.GroupDto;
import com.motiveschina.erp.application.model.dto.GroupUserDto;
import com.motiveschina.erp.application.model.query.AvailableUserQuery;
import com.motiveschina.erp.application.model.query.GroupQuery;
import com.motiveschina.erp.domain.sys.user.DingUser;
import com.motiveschina.erp.domain.sys.user.DingUserRepository;
import com.motiveschina.erp.domain.sys.user.Group;
import com.motiveschina.erp.domain.sys.user.GroupRepository;
import com.motiveschina.erp.domain.sys.user.UserGroup;
import com.motiveschina.erp.domain.sys.user.UserGroupRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupConverter groupConverter;
    private final UserGroupRepository userGroupRepository;
    private final DingUserRepository dingUserRepository;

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

    @Transactional(readOnly = true)
    public List<GroupUserDto> listUsers(Long groupId) {
        groupRepository.require(groupId);
        var userIds = userGroupRepository.findUserIdsByGroupId(groupId);
        if (userIds.isEmpty()) {
            return List.of();
        }
        return dingUserRepository.findAllById(userIds).stream()
            .map(this::toGroupUserDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<GroupUserDto> listAvailableUsers(AvailableUserQuery query) {
        groupRepository.require(query.getGroupId());
        var excludeUserIds = userGroupRepository.findUserIdsByGroupId(query.getGroupId());
        var spec = Specifications.query(DingUser.class)
            .and(excludeUserIds.isEmpty() ? null : (r, q, b) -> b.not(r.get(DingUser.Fields.id).in(excludeUserIds)))
            .and(StringUtils.isNotBlank(query.getKeyword()), (r, q, b) -> b.or(
                b.like(r.get(DingUser.Fields.name), "%" + query.getKeyword() + "%"),
                b.like(r.get(DingUser.Fields.jobNumber), "%" + query.getKeyword() + "%"),
                b.like(r.get(DingUser.Fields.mobile), "%" + query.getKeyword() + "%")
            ))
            .getSpec();
        return dingUserRepository.findAll(spec).stream()
            .map(this::toGroupUserDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void addUser(Long groupId, Long userId) {
        groupRepository.require(groupId);
        dingUserRepository.require(userId);
        AssertionUtils.must(
            !userGroupRepository.existsByGroupIdAndUserId(groupId, userId),
            "用户已在组中"
        );
        var userGroup = new UserGroup();
        userGroup.setGroupId(groupId);
        userGroup.setUserId(userId);
        userGroupRepository.save(userGroup);
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeUser(Long groupId, Long userId) {
        groupRepository.require(groupId);
        dingUserRepository.require(userId);
        userGroupRepository.deleteByGroupIdAndUserId(groupId, userId);
    }

    private GroupUserDto toGroupUserDto(DingUser user) {
        var dto = new GroupUserDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setJobNumber(user.getJobNumber());
        dto.setMobile(user.getMobile());
        dto.setEmail(user.getEmail());
        dto.setActive(user.getActive());
        return dto;
    }
}
