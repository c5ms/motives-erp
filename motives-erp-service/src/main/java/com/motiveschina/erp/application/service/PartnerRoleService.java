package com.motiveschina.erp.application.service;

import com.motiveschina.erp.domain.core.model.PartnerType;
import com.motiveschina.erp.domain.sys.collaborator.PartnerRole;
import com.motiveschina.erp.domain.sys.collaborator.PartnerRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 合作方角色授权服务。
 * 提供合作方（工厂/供应商）角色授权的读写操作。
 */
@Service
@RequiredArgsConstructor
public class PartnerRoleService {

    private final PartnerRoleRepository partnerRoleRepository;

    @Transactional(rollbackFor = Exception.class)
    public void save(Long partnerId, PartnerType partnerType, List<Long> roleIds) {
        // 1. 删除旧授权（@Modifying 立即执行）
        partnerRoleRepository.deleteByPartnerIdAndPartnerType(partnerId, partnerType);
        // 2. 保存新授权
        for (Long roleId : roleIds) {
            PartnerRole pr = new PartnerRole();
            pr.setPartnerId(partnerId);
            pr.setPartnerType(partnerType);
            pr.setRoleId(roleId);
            partnerRoleRepository.save(pr);
        }
    }

    @Transactional(readOnly = true)
    public List<Long> getRoleIdsByPartner(Long partnerId, PartnerType partnerType) {
        return partnerRoleRepository.findByPartnerIdAndPartnerType(partnerId, partnerType)
            .stream()
            .map(PartnerRole::getRoleId)
            .toList();
    }
}
