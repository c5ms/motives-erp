package com.motiveschina.erp.domain.bulk.vas;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VasBomRepository extends DomainRepository<VasBom, Long> {
}