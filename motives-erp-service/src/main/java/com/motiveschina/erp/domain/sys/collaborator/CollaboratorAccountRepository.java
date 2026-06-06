package com.motiveschina.erp.domain.sys.collaborator;

import com.motiveschina.erp.domain.core.model.PartnerType;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CollaboratorAccountRepository extends DomainRepository<CollaboratorAccount, Long> {

    Optional<CollaboratorAccount> findByPartnerIdAndPartnerType(Long partnerId, PartnerType partnerType);

    Optional<CollaboratorAccount> findByUsername(String username);

    List<CollaboratorAccount> findByPartnerTypeAndPartnerIdIn(PartnerType partnerType, List<Long> partnerIds);
}
