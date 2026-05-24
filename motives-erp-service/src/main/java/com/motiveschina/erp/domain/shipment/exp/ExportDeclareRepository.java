package com.motiveschina.erp.domain.shipment.exp;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExportDeclareRepository extends DomainRepository<ExportDeclare, Long>, JpaRepository<ExportDeclare, Long> {
    List<ExportDeclare> findByExportOrderId(Long exportOrderId);
}
