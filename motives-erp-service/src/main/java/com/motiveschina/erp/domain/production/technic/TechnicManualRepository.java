package com.motiveschina.erp.domain.production.technic;

import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TechnicManualRepository extends DomainRepository<TechnicManual, Long> {

    Optional<TechnicManual> findByNo(No no);

}
