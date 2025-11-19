package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ThirdPartyCompanyRepository extends DomainRepository<ThirdPartyCompany, Long> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    boolean existsByShortName(String shortName);

    boolean existsByShortNameAndIdNot(String shortName, Long id);
}


