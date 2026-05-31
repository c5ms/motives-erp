package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.UserDeptConverter;
import com.motiveschina.erp.application.model.dto.UserDeptDto;
import com.motiveschina.erp.domain.sys.user.UserGroup;
import com.motiveschina.erp.domain.sys.user.UserGroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户组 Service
 * <p>
 * 职责：用户组的 CRUD 操作
 * - set: 设置用户的组
 * - delete: 删除用户的组
 * - getByUserId: 查询用户的组
 * <p>
 * 判断标准：DTO 输入输出 + Repository CRUD + 事务控制
 */
@Service
@RequiredArgsConstructor
public class UserDeptService {

    private final UserGroupRepository userGroupRepository;
    private final UserDeptConverter userDeptConverter;

    @Transactional(rollbackFor = Exception.class)
    public UserDeptDto set(UserDeptDto dto) {
        var userId = dto.getUserId();
        var groupIds = dto.getGroupIds();

        userGroupRepository.deleteByUserId(userId);

        if (groupIds == null || groupIds.isEmpty()) {
            return null;
        }

        for (var groupId : groupIds) {
            var entity = new UserGroup();
            entity.setUserId(userId);
            entity.setGroupId(groupId);
            userGroupRepository.save(entity);
        }

        var entities = userGroupRepository.findByUserId(userId);
        return userDeptConverter.toDto(entities);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId) {
        userGroupRepository.deleteByUserId(userId);
    }

    @Transactional(readOnly = true)
    public UserDeptDto getByUserId(Long userId) {
        var entities = userGroupRepository.findByUserId(userId);
        if (entities.isEmpty()) return null;
        return userDeptConverter.toDto(entities);
    }
}
