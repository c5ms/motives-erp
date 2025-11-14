package com.motiveschina.erp.domain.common.company;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyProfileRepository extends DomainRepository<CompanyProfile, Long> {
}

