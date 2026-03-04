package com.motiveschina.erp.domain.bulk.technic;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
@Deprecated
public interface CraftBookRepository extends DomainRepository<CraftBook, Long> {
}
