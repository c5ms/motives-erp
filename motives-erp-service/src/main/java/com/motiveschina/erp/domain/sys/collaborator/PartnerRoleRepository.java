package com.motiveschina.erp.domain.sys.collaborator;

import com.motiveschina.erp.domain.core.model.PartnerType;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 合作方-角色授权仓库接口。
 * 提供合作方角色关联的持久化操作。
 */
@Repository
public interface PartnerRoleRepository extends DomainRepository<PartnerRole, Long> {

    List<PartnerRole> findByPartnerIdAndPartnerType(Long partnerId, PartnerType partnerType);

    List<PartnerRole> findByRoleId(Long roleId);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM PartnerRole pr WHERE pr.partnerId = :partnerId AND pr.partnerType = :partnerType")
    void deleteByPartnerIdAndPartnerType(@Param("partnerId") Long partnerId, @Param("partnerType") PartnerType partnerType);
}
