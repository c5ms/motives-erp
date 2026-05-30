package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.UserDeptConverter;
import com.motiveschina.erp.application.model.dto.UserDeptDto;
import com.motiveschina.erp.domain.sys.user.UserDept;
import com.motiveschina.erp.domain.sys.user.UserDeptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * 用户部门 Service
 * <p>
 * 职责：用户部门的 CRUD 操作
 * - set: 设置用户的部门
 * - delete: 删除用户的部门
 * - getByUserId: 查询用户的部门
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
        var deptIds = dto.getDeptIds();
        var validFrom = dto.getValidFrom() != null ? dto.getValidFrom() : LocalDate.now();
        var validTo = dto.getValidTo();

        userDeptRepository.deleteByUserId(userId);

        if (deptIds == null || deptIds.isEmpty()) {
            return null;
        }

        for (var deptId : deptIds) {
            var entity = new UserDept();
            entity.setUserId(userId);
            entity.setDeptId(deptId);
            entity.setValidFrom(validFrom);
            entity.setValidTo(validTo);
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
