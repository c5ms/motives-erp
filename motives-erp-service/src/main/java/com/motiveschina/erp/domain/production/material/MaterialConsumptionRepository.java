package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;

public interface MaterialConsumptionRepository extends DomainRepository<MaterialConsumption, Long> {

    List<MaterialConsumption> findByReturnDoc_Id(Long returnId);

    List<MaterialConsumption> findByMaterialRequest_IdAndReturnDoc_Status(Long materialRequestId, ProductionMaterialReturnStatus status);
}
