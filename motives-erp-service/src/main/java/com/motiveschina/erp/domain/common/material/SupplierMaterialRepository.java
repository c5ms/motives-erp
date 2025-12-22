package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SupplierMaterialRepository extends DomainRepository<SupplierMaterial, Long> {
}
