package com.motiveschina.erp.domain.bulk.bom;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulkMaterialRepository extends DomainRepository<BulkMaterial, Long> {

    List<BulkMaterial> findByPlanIn(List<BulkPlan> plans);


}

