package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.UserDeptConverter;
import com.motiveschina.erp.application.model.dto.UserDeptDto;
import com.motiveschina.erp.domain.sys.user.UserDept;
import com.motiveschina.erp.domain.sys.user.UserDeptRepository;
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

    private final UserDeptRepository userDeptRepository;
    private final UserDeptConverter userDeptConverter;

    @Transactional(rollbackFor = Exception.class)
    public UserDeptDto set(UserDeptDto dto) {
        var userId = dto.getUserId();
        var groupIds = dto.getGroupIds();

        userDeptRepository.deleteByUserId(userId);

        if (groupIds == null || groupIds.isEmpty()) {
            return null;
        }

        for (var groupId : groupIds) {
            var entity = new UserDept();
            entity.setUserId(userId);
            entity.setGroupId(groupId);
            userDeptRepository.save(entity);
        }

        var entities = userDeptRepository.findByUserId(userId);
        return userDeptConverter.toDto(entities);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId) {
        userDeptRepository.deleteByUserId(userId);
    }

    @Transactional(readOnly = true)
    public UserDeptDto getByUserId(Long userId) {
        var entities = userDeptRepository.findByUserId(userId);
        if (entities.isEmpty()) return null;
        return userDeptConverter.toDto(entities);
    }
}