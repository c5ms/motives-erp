package com.motiveschina.erp.domain.develop.bom;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;

public interface SampleBomRepository extends DomainRepository<SampleBom, Long> {

    List<SampleBom> findBySampleOrderId(Long sampleOrderId);

    List<SampleBom> findBySampleOrderIdAndIsReadyTrue(Long sampleOrderId);

    void deleteBySampleOrderId(Long sampleOrderId);
}
