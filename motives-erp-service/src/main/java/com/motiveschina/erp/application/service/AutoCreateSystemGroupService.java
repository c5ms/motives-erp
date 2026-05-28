package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.vo.DeptInfoVo;
import com.motiveschina.erp.domain.sys.group.SystemGroup;
import com.motiveschina.erp.domain.sys.group.SystemGroupRepository;
import com.motiveschina.erp.domain.sys.group.UserSystemGroup;
import com.motiveschina.erp.domain.sys.group.UserSystemGroupRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingDept;
import com.motiveschina.erp.domain.sys.user.identity.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.identity.DingUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AutoCreateSystemGroupService {

    private final SystemGroupRepository systemGroupRepository;
    private final UserSystemGroupRepository userSystemGroupRepository;
    private final DingUserRepository dingUserRepository;
    private final DingDeptRepository dingDeptRepository;

    @Transactional(rollbackFor = Exception.class)
    public void checkAndCreateSystemGroup(Long userId) {
        var dingUser = dingUserRepository.findById(userId).orElse(null);
        if (dingUser == null) return;

        var dingDeptIds = dingUser.getDingDeptIds();
        if (dingDeptIds == null || dingDeptIds.isEmpty()) {
            dingDeptIds = Collections.singletonList(dingUser.getDeptId());
        }

        var existingAuths = userSystemGroupRepository.findByUserId(userId);
        if (!existingAuths.isEmpty()) {
            return;
        }

        var validFrom = LocalDate.now();
        for (var deptId : dingDeptIds) {
            var existingGroup = findMatchingSystemGroup(deptId);
            if (existingGroup != null) {
                var userSystemGroup = new UserSystemGroup();
                userSystemGroup.setUserId(userId);
                userSystemGroup.setSystemGroupId(existingGroup.getId());
                userSystemGroup.setValidFrom(validFrom);
                userSystemGroup.setValidTo(null);
                userSystemGroupRepository.save(userSystemGroup);
            } else {
                var dingDept = dingDeptRepository.findByDeptId(deptId).orElse(null);
                var groupName = dingDept != null ? dingDept.getName() : "未知部门";

                var systemGroup = new SystemGroup();
                systemGroup.setCode("AUTO_" + deptId);
                systemGroup.setName(groupName);
                systemGroup.setDeptId(deptId);
                systemGroup.setCreatedBy(-1L);
                systemGroup.setAutoCreated(true);
                systemGroup.setActive(true);

                systemGroupRepository.save(systemGroup);

                var userSystemGroup = new UserSystemGroup();
                userSystemGroup.setUserId(userId);
                userSystemGroup.setSystemGroupId(systemGroup.getId());
                userSystemGroup.setValidFrom(validFrom);
                userSystemGroup.setValidTo(null);

                userSystemGroupRepository.save(userSystemGroup);
            }
        }
    }

    private SystemGroup findMatchingSystemGroup(Long deptId) {
        var allGroups = systemGroupRepository.findByActiveTrue();
        for (var group : allGroups) {
            if (Objects.equals(group.getDeptId(), deptId)) {
                return group;
            }
        }
        return null;
    }

    @Transactional(readOnly = true)
    public List<DeptInfoVo> getAccessibleDeptList(Long userId) {
        var userSystemGroups = userSystemGroupRepository.findByUserId(userId);

        if (userSystemGroups.isEmpty()) {
            var dingUser = dingUserRepository.findById(userId).orElse(null);
            if (dingUser == null) return Collections.emptyList();

            var dingDept = dingDeptRepository.findByDeptId(dingUser.getDeptId()).orElse(null);
            return Collections.singletonList(
                new DeptInfoVo(dingUser.getDeptId(), dingDept != null ? dingDept.getName() : "未知部门")
            );
        }

        return userSystemGroups.stream()
            .map(UserSystemGroup::getSystemGroupId)
            .map(systemGroupRepository::findById)
            .filter(java.util.Optional::isPresent)
            .map(java.util.Optional::get)
            .map(SystemGroup::getDeptId)
            .map(deptId -> {
                var dingDept = dingDeptRepository.findByDeptId(deptId).orElse(null);
                return new DeptInfoVo(deptId, dingDept != null ? dingDept.getName() : "未知部门");
            })
            .toList();
    }

    @Transactional(readOnly = true)
    public List<Long> getAccessibleDeptIds(Long userId) {
        var userSystemGroups = userSystemGroupRepository.findByUserId(userId);

        if (userSystemGroups.isEmpty()) {
            var dingUser = dingUserRepository.findById(userId).orElse(null);
            if (dingUser == null) return Collections.emptyList();

            var dingDeptIds = dingUser.getDingDeptIds();
            return dingDeptIds != null && !dingDeptIds.isEmpty() ? dingDeptIds : Collections.singletonList(dingUser.getDeptId());
        }

        return userSystemGroups.stream()
            .map(UserSystemGroup::getSystemGroupId)
            .map(systemGroupRepository::findById)
            .filter(java.util.Optional::isPresent)
            .map(java.util.Optional::get)
            .map(SystemGroup::getDeptId)
            .toList();
    }

    @Transactional(readOnly = true)
    public DeptInfoVo getCurrentDept(Long userId, Long currentDeptId) {
        var accessibleDeptList = getAccessibleDeptList(userId);

        if (accessibleDeptList.isEmpty()) return null;

        Long effectiveCurrentDeptId = currentDeptId;
        if (effectiveCurrentDeptId == null) {
            effectiveCurrentDeptId = accessibleDeptList.get(0).getDeptId();
        }

        final Long finalDeptId = effectiveCurrentDeptId;
        return accessibleDeptList.stream()
            .filter(dept -> dept.getDeptId().equals(finalDeptId))
            .findFirst()
            .orElse(accessibleDeptList.get(0));
    }

    @Transactional(readOnly = true)
    public boolean isValidDept(Long userId, Long deptId) {
        var accessibleDeptIds = getAccessibleDeptIds(userId);
        return accessibleDeptIds.contains(deptId);
    }
}
