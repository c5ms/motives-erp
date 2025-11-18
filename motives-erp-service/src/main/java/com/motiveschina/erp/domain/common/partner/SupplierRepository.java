package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SupplierRepository extends DomainRepository<Supplier, Long> {

    Optional<Supplier> findSupplierBySupplierName(String supplierName);
}

