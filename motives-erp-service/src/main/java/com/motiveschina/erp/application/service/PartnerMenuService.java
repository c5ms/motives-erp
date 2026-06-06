package com.motiveschina.erp.application.service;

import com.motiveschina.erp.domain.core.model.PartnerType;
import com.motiveschina.erp.domain.sys.collaborator.PartnerMenu;
import com.motiveschina.erp.domain.sys.collaborator.PartnerMenuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 合作方菜单授权服务。
 * 提供合作方（工厂/供应商）菜单授权的读写操作。
 */
@Service
@RequiredArgsConstructor
public class PartnerMenuService {

    private final PartnerMenuRepository partnerMenuRepository;

    @Transactional(rollbackFor = Exception.class)
    public void save(Long partnerId, PartnerType partnerType, List<Long> menuIds) {
        partnerMenuRepository.deleteByPartnerIdAndPartnerType(partnerId, partnerType);
        for (Long menuId : menuIds) {
            PartnerMenu pm = new PartnerMenu();
            pm.setPartnerId(partnerId);
            pm.setPartnerType(partnerType);
            pm.setMenuId(menuId);
            partnerMenuRepository.save(pm);
        }
    }

    @Transactional(readOnly = true)
    public List<Long> getMenuIdsByPartner(Long partnerId, PartnerType partnerType) {
        return partnerMenuRepository.findByPartnerIdAndPartnerType(partnerId, partnerType)
            .stream()
            .map(PartnerMenu::getMenuId)
            .toList();
    }
}
