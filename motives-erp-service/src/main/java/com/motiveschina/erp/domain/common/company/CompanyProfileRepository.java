package com.motiveschina.erp.domain.common.company;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyProfileRepository extends DomainRepository<CompanyProfile, Long> {
}

