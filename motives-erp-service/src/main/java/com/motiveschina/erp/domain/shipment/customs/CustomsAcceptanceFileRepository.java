package com.motiveschina.erp.domain.shipment.customs;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomsAcceptanceFileRepository extends DomainRepository<CustomsAcceptanceFile, Long>, JpaRepository<CustomsAcceptanceFile, Long> {
    List<CustomsAcceptanceFile> findByCustomsAcceptanceId(Long acceptanceId);
}
