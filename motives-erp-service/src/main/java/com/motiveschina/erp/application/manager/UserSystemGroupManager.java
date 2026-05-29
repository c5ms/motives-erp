package com.motiveschina.erp.application.manager;

import com.motiveschina.erp.application.model.vo.SystemGroupInfoVo;
import com.motiveschina.erp.domain.sys.group.SystemGroup;
import com.motiveschina.erp.domain.sys.group.SystemGroupRepository;
import com.motiveschina.erp.domain.sys.group.UserSystemGroup;
import com.motiveschina.erp.domain.sys.group.UserSystemGroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户系统组织架构 Manager
 * <p>
 * 职责：封装用户系统组织架构的专门业务逻辑
 * - 查询用户可访问的系统组织架构编号集合
 * - 查询用户可访问的系统组织架构列表
 * - 获取用户当前系统组织架构
 * - 校验系统组织架构身份有效性
 * <p>
 * 判断标准：业务逻辑 + 可依赖外部数据（跨 Repository 查询）
 */
@Service
@RequiredArgsConstructor
public class UserSystemGroupManager {

    private final UserSystemGroupRepository userSystemGroupRepository;
    private final SystemGroupRepository systemGroupRepository;

    /**
     * 获取用户可访问的系统组织架构编号集合
     *
     * @param userId 用户ID
     * @return 系统组织架构编号集合
     */
    public Set<String> getCodes(Long userId) {
        var userSystemGroups = userSystemGroupRepository.findByUserId(userId);
        if (userSystemGroups.isEmpty()) {
            return Collections.emptySet();
        }

        return userSystemGroups.stream()
            .map(UserSystemGroup::getSystemGroupId)
            .flatMap(systemGroupId -> systemGroupRepository.findById(systemGroupId).stream())
            .map(SystemGroup::getCode)
            .collect(Collectors.toSet());
    }

    /**
     * 获取用户可访问的系统组织架构列表
     *
     * @param userId 用户ID
     * @return 系统组织架构信息列表
     */
    public List<SystemGroupInfoVo> getGroups(Long userId) {
        var userSystemGroups = userSystemGroupRepository.findByUserId(userId);
        if (userSystemGroups.isEmpty()) {
            return Collections.emptyList();
        }

        return userSystemGroups.stream()
            .map(UserSystemGroup::getSystemGroupId)
            .flatMap(systemGroupId -> systemGroupRepository.findById(systemGroupId).stream())
            .map(g -> new SystemGroupInfoVo(g.getCode(), g.getName()))
            .toList();
    }

    /**
     * 获取用户当前系统组织架构
     *
     * @param userId   用户ID
     * @param deptCode 系统组织架构编号（可选）
     * @return 当前系统组织架构信息
     */
    public SystemGroupInfoVo getCurrent(Long userId, String deptCode) {
        var groups = getGroups(userId);
        if (groups.isEmpty()) {
            return null;
        }

        if (deptCode == null) {
            return groups.get(0);
        }

        return groups.stream()
            .filter(g -> g.getCode().equals(deptCode))
            .findFirst()
            .orElse(groups.get(0));
    }

    /**
     * 校验系统组织架构身份有效性
     *
     * @param userId   用户ID
     * @param deptCode 系统组织架构编号
     * @return 是否有效
     */
    public boolean isValid(Long userId, String deptCode) {
        var codes = getCodes(userId);
        return codes.contains(deptCode);
    }
}