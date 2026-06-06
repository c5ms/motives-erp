package com.motiveschina.erp.domain.sys.collaborator;

import com.motiveschina.erp.domain.core.model.PartnerType;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 合作方-菜单授权仓库接口。
 * 提供合作方菜单关联的持久化操作。
 */
@Repository
public interface PartnerMenuRepository extends DomainRepository<PartnerMenu, Long> {

    List<PartnerMenu> findByPartnerIdAndPartnerType(Long partnerId, PartnerType partnerType);

    List<PartnerMenu> findByMenuId(Long menuId);

    Optional<PartnerMenu> findByPartnerIdAndPartnerTypeAndMenuId(Long partnerId, PartnerType partnerType, Long menuId);

    void deleteByPartnerIdAndPartnerType(Long partnerId, PartnerType partnerType);
}
