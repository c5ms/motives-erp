package com.motiveschina.erp.domain.sys.company;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyRepository extends DomainRepository<Company, Long> {
}

