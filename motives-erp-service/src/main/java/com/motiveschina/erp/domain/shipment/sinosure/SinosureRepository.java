package com.motiveschina.erp.domain.shipment.sinosure;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SinosureRepository extends DomainRepository<Sinosure, Long> {

    Optional<Sinosure> findByNo(OrderNo no);

    List<Sinosure> findByStatus(SinosureStatus status);
}