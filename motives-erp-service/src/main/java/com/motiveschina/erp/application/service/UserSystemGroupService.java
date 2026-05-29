package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.UserSystemGroupConverter;
import com.motiveschina.erp.application.model.dto.UserSystemGroupDto;
import com.motiveschina.erp.domain.sys.group.UserSystemGroup;
import com.motiveschina.erp.domain.sys.group.UserSystemGroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * 用户系统组织架构 Service
 * <p>
 * 职责：用户系统组织架构的 CRUD 操作
 * - set: 设置用户的系统组织架构
 * - delete: 删除用户的系统组织架构
 * - getByUserId: 查询用户的系统组织架构
 * <p>
 * 判断标准：DTO 输入输出 + Repository CRUD + 事务控制
 * <p>
 * 注意：查询逻辑已移至 UserSystemGroupManager，避免 Service 间循环依赖
 */
@Service
@RequiredArgsConstructor
public class UserSystemGroupService {

    private final UserSystemGroupRepository userSystemGroupRepository;
    private final UserSystemGroupConverter userSystemGroupConverter;

    @Transactional(rollbackFor = Exception.class)
    public UserSystemGroupDto set(UserSystemGroupDto dto) {
        var userId = dto.getUserId();
        var systemGroupIds = dto.getSystemGroupIds();
        var validFrom = dto.getValidFrom() != null ? dto.getValidFrom() : LocalDate.now();
        var validTo = dto.getValidTo();

        userSystemGroupRepository.deleteByUserId(userId);

        if (systemGroupIds == null || systemGroupIds.isEmpty()) {
            return null;
        }

        for (var systemGroupId : systemGroupIds) {
            var entity = new UserSystemGroup();
            entity.setUserId(userId);
            entity.setSystemGroupId(systemGroupId);
            entity.setValidFrom(validFrom);
            entity.setValidTo(validTo);
            userSystemGroupRepository.save(entity);
        }

        var entities = userSystemGroupRepository.findByUserId(userId);
        return userSystemGroupConverter.toDto(entities);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId) {
        userSystemGroupRepository.deleteByUserId(userId);
    }

    @Transactional(readOnly = true)
    public UserSystemGroupDto getByUserId(Long userId) {
        var entities = userSystemGroupRepository.findByUserId(userId);
        if (entities.isEmpty()) return null;
        return userSystemGroupConverter.toDto(entities);
    }
}