package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.DeptConverter;
import com.motiveschina.erp.application.model.dto.DeptDto;
import com.motiveschina.erp.application.model.dto.DeptUserDto;
import com.motiveschina.erp.application.model.query.AvailableUserQuery;
import com.motiveschina.erp.application.model.query.DeptQuery;
import com.motiveschina.erp.domain.sys.user.User;
import com.motiveschina.erp.domain.sys.user.UserRepository;
import com.motiveschina.erp.domain.sys.user.Dept;
import com.motiveschina.erp.domain.sys.user.DeptRepository;
import com.motiveschina.erp.domain.sys.user.UserDept;
import com.motiveschina.erp.domain.sys.user.UserDeptRepository;
import com.motiveschina.erp.domain.sys.user.UserRole;
import com.motiveschina.erp.domain.sys.user.UserRoleRepository;
import com.motiveschina.erp.domain.sys.user.PurchaseResponsibility;
import com.motiveschina.erp.domain.sys.user.PurchaseResponsibilityRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DeptService {

    private final DeptRepository deptRepository;
    private final DeptConverter deptConverter;
    private final UserDeptRepository userDeptRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PurchaseResponsibilityRepository purchaseResponsibilityRepository;

    @Transactional(rollbackFor = Exception.class)
    public DeptDto save(DeptDto dto) {
        var entity = Optional.ofNullable(dto.getId())
            .map(deptRepository::require)
            .orElseGet(Dept::new);

        validateCodeUnique(dto.getDeptCode(), entity.getId());

        entity.setDeptCode(dto.getDeptCode());
        entity.setName(dto.getName());
        entity.setDingDeptId(dto.getDingDeptId());
        entity.setActive(dto.getActive() != null ? dto.getActive() : true);
        entity.setType(dto.getType());

        deptRepository.save(entity);
        return deptConverter.toDto(entity);
    }

    private void validateCodeUnique(String deptCode, Long excludeId) {
        if (StringUtils.isBlank(deptCode)) return;
        var existing = deptRepository.findByDeptCode(deptCode);
        AssertionUtils.must(
            existing.isEmpty() || Objects.equals(existing.get().getId(), excludeId),
            "部门编号已存在：" + deptCode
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
    public List<DeptDto> listAll() {
        return deptRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
            .map(deptConverter::toDto)
            .toList();
    }
    @Transactional(readOnly = true)
    public List<DeptDto> listAllActive() {
        return deptRepository.findByActiveTrue().stream()
            .map(deptConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<DeptUserDto> listUsers(Long deptId) {
        deptRepository.require(deptId);
        var userIds = userDeptRepository.findUserIdsByDeptId(deptId);
        if (userIds.isEmpty()) {
            return List.of();
        }
        return userRepository.findAllById(userIds).stream()
            .map(this::toDeptUserDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<DeptUserDto> listAvailableUsers(AvailableUserQuery query) {
        deptRepository.require(query.getDeptId());
        var excludeUserIds = userDeptRepository.findUserIdsByDeptId(query.getDeptId());
        var spec = Specifications.query(User.class)
            .and(excludeUserIds.isEmpty() ? null : (r, q, b) -> b.not(r.get(User.Fields.id).in(excludeUserIds)))
            .and(StringUtils.isNotBlank(query.getKeyword()), (r, q, b) -> b.or(
                b.like(r.get(User.Fields.name), "%" + query.getKeyword() + "%"),
                b.like(r.get(User.Fields.jobNumber), "%" + query.getKeyword() + "%"),
                b.like(r.get(User.Fields.mobile), "%" + query.getKeyword() + "%")
            ))
            .getSpec();
        return userRepository.findAll(spec).stream()
            .map(this::toDeptUserDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void addUser(Long deptId, Long userId) {
        deptRepository.require(deptId);
        userRepository.require(userId);
        AssertionUtils.must(
            !userDeptRepository.existsByDeptIdAndUserId(deptId, userId),
            "用户已在部门中"
        );
        var userDept = new UserDept();
        userDept.setDeptId(deptId);
        userDept.setUserId(userId);
        userDeptRepository.save(userDept);
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeUser(Long deptId, Long userId) {
        deptRepository.require(deptId);
        userRepository.require(userId);
        userDeptRepository.deleteByDeptIdAndUserId(deptId, userId);
        // 规则：移除用户时同步清除该用户在该部门的角色授权
        userRoleRepository.deleteByUserIdAndDeptId(userId, deptId);
        // 规则：移除用户时同步清除该用户在该部门的采购岗位授权
        purchaseResponsibilityRepository.deleteByUserIdAndDeptId(userId, deptId);
    }

    // 规则：设置在部门中的角色
    @Transactional(rollbackFor = Exception.class)
    public void setUserRoles(Long deptId, Long userId, List<Long> roleIds) {
        deptRepository.require(deptId);
        userRepository.require(userId);
        AssertionUtils.must(userDeptRepository.existsByDeptIdAndUserId(deptId, userId), "用户不在该部门中");
        userRoleRepository.deleteByUserIdAndDeptId(userId, deptId);
        userRoleRepository.flush();
        for (Long roleId : roleIds) {
            UserRole userRole = new UserRole();
            userRole.setUserId(userId);
            userRole.setDeptId(deptId);
            userRole.setRoleId(roleId);
            userRoleRepository.save(userRole);
        }
    }

    @Transactional(readOnly = true)
    public List<Long> getUserRoles(Long deptId, Long userId) {
        return userRoleRepository.findByUserIdAndDeptId(userId, deptId)
            .stream()
            .map(UserRole::getRoleId)
            .toList();
    }

    // 规则：设置在部门中的采购岗位
    @Transactional(rollbackFor = Exception.class)
    public void setUserPositions(Long deptId, Long userId, List<Long> positionIds) {
        deptRepository.require(deptId);
        userRepository.require(userId);
        AssertionUtils.must(userDeptRepository.existsByDeptIdAndUserId(deptId, userId), "用户不在该部门中");
        purchaseResponsibilityRepository.deleteByUserIdAndDeptId(userId, deptId);
        purchaseResponsibilityRepository.flush();
        for (Long positionId : positionIds) {
            PurchaseResponsibility responsibility = new PurchaseResponsibility();
            responsibility.setUserId(userId);
            responsibility.setDeptId(deptId);
            responsibility.setPositionId(positionId);
            purchaseResponsibilityRepository.save(responsibility);
        }
    }

    @Transactional(readOnly = true)
    public List<Long> getUserPositions(Long deptId, Long userId) {
        return purchaseResponsibilityRepository.findByUserIdAndDeptId(userId, deptId)
            .stream()
            .map(PurchaseResponsibility::getPositionId)
            .toList();
    }

    private DeptUserDto toDeptUserDto(User user) {
        var dto = new DeptUserDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setJobNumber(user.getJobNumber());
        dto.setMobile(user.getMobile());
        dto.setEmail(user.getEmail());
        dto.setActive(user.getActive());
        return dto;
    }
}
