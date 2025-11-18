package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ThirdPartyCompanyRepository extends DomainRepository<ThirdPartyCompany, Long> {

    boolean existsByFullName(String fullName);

    boolean existsByFullNameAndIdNot(String fullName, Long id);
}


