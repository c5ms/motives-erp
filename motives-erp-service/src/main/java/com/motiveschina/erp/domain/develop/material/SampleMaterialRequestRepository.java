package com.motiveschina.erp.domain.develop.material;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;
import java.util.Optional;

public interface SampleMaterialRequestRepository extends DomainRepository<SampleMaterialRequest, Long> {

    List<SampleMaterialRequest> findBySampleOrderId(Long sampleOrderId);

    List<SampleMaterialRequest> findBySampleBomId(Long sampleBomId);

    Optional<SampleMaterialRequest> findBySampleBomIdAndStatusNot(Long sampleBomId, SampleMaterialRequestStatus status);

    List<SampleMaterialRequest> findByStatus(SampleMaterialRequestStatus status);
}